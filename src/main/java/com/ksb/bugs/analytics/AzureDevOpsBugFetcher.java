package com.ksb.bugs.analytics;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ksb.config.reader.PropertyReader;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class AzureDevOpsBugFetcher {
    private static final String BASE_URI = "https://dev.azure.com/";
     private static final String ORGANIZATION = PropertyReader.get("ado.organization.name");     // e.g. contoso
	 private static final String PROJECT = PropertyReader.get("ado.project.name");     // e.g. CarPortal
	private static final String PAT_TOKEN = PropertyReader.get("ado.pat.value");   // PAT from Azure DevOps

    public static String fetchBugData() {
        String wiqlQuery = "{ \"query\": \"SELECT [System.Id], [System.Title], [System.State], [System.WorkItemType], [System.Parent] FROM WorkItems WHERE [System.WorkItemType] = 'Bug'\" }";

        Response response = RestAssured.given()
                .baseUri(BASE_URI)
//                .basePath("/" + PROJECT + "/_apis/wit/wiql?api-version=6.1-preview.2")
                .header("Authorization", "Basic " + Base64.getEncoder().encodeToString((":" + PAT_TOKEN).getBytes()))
                .header("Content-Type", "application/json")
                .body(wiqlQuery)
                .post(ORGANIZATION +"/" + PROJECT + "/_apis/wit/wiql?api-version=6.1-preview.2");

        String responseJson = response.getBody().asString();
//        System.out.println(responseJson);
        // Optionally parse & extract more details
        return responseJson;
    }
    
    public static void main(String[] args) {
//    	System.out.println(fetchBugWorkItemIds());
    	 List<Integer> bugIds = fetchBugWorkItemIds();
    	 System.out.println("BugIDs are ->"+bugIds);
    	 List<Map<String, Object>> bugs = fetchBugDetails(bugIds);
    	 System.out.println("=== BUG SUMMARY ===");
         for (Map<String, Object> bug : bugs) {
             int id = (int) bug.get("id");
             Map<String, Object> fields = (Map<String, Object>) bug.get("fields");

             String title = (String) fields.getOrDefault("System.Title", "N/A");
             String state = (String) fields.getOrDefault("System.State", "N/A");
             Integer priority = (Integer) fields.getOrDefault("Microsoft.VSTS.Common.Priority", null);

             // Get parent work item (Feature/Epic) from relations
             String parentTitle = getParentTitle(bug);

             System.out.println("Bug ID: " + id);
             System.out.println("Title: " + title);
             System.out.println("State: " + state);
             System.out.println("Priority: " + (priority != null ? priority : "N/A"));
             System.out.println("Parent Feature/Epic: " + parentTitle);
             System.out.println("-------------------------------------------------");
         }
    	
	}
    
    // Step 1: Run WIQL to get Bug work item IDs
    static List<Integer> fetchBugWorkItemIds() {
        String wiql = "{ \"query\": \"SELECT [System.Id] FROM WorkItems WHERE [System.WorkItemType] = 'Bug'\" }";

        Response response = RestAssured.given()
                .baseUri(BASE_URI)
//                .basePath("/" + PROJECT + "/_apis/wit/wiql?api-version=6.1-preview.2")
                .header("Authorization", "Basic " + Base64.getEncoder().encodeToString((":" + PAT_TOKEN).getBytes()))
                .header("Content-Type", "application/json")
                .body(wiql)
                .post(ORGANIZATION +"/" + PROJECT + "/_apis/wit/wiql?api-version=7.0");

        String responseJson = response.getBody().asString();
//        System.out.println(responseJson);

//        if (response.statusCode() != 200) {
//            throw new RuntimeException("Failed to fetch WIQL: " + response.asPrettyString());
//        }

        List<Map<String, Object>> workItems = response.jsonPath().getList("workItems");

        return workItems.stream()
                .map(item -> (Integer) item.get("id"))
                .collect(Collectors.toList());
    }

    // Step 2: Fetch bug details from list of IDs
    static List<Map<String, Object>> fetchBugDetails(List<Integer> ids) {
        List<Map<String, Object>> results = new ArrayList<>();
        int batchSize = 200;

        for (int i = 0; i < ids.size(); i += batchSize) {
            List<Integer> batch = ids.subList(i, Math.min(i + batchSize, ids.size()));
            String idCsv = batch.stream().map(Object::toString).collect(Collectors.joining(","));

            Response response = RestAssured.given()
                    .baseUri(BASE_URI + ORGANIZATION)
                    .basePath("/_apis/wit/workitems")
                    .queryParam("ids", idCsv)
                    .queryParam("$expand", "relations")
                    .queryParam("api-version", "7.0")
                    .header("Authorization", "Basic " + getAuthToken())
                    .get();

            if (response.statusCode() != 200) {
                System.err.println("Failed to fetch bug details: " + response.asPrettyString());
                continue;
            }

            List<Map<String, Object>> batchItems = response.jsonPath().getList("value");
            results.addAll(batchItems);
        }

        return results;
    }

    // Step 3: Get parent Feature or Epic title from relations
    static String getParentTitle(Map<String, Object> workItem) {
        List<Map<String, Object>> relations = (List<Map<String, Object>>) workItem.get("relations");
        if (relations == null) return "N/A";

        for (Map<String, Object> rel : relations) {
            if ("System.LinkTypes.Hierarchy-Reverse".equals(rel.get("rel"))) {
                String url = (String) rel.get("url");
                return fetchTitleFromWorkItemUrl(url);
            }
        }

        return "N/A";
    }

    // Step 4: Fetch work item title (for parent)
    private static String fetchTitleFromWorkItemUrl(String url) {
        Response response = RestAssured.given()
                .header("Authorization", "Basic " + getAuthToken())
                .queryParam("api-version", "7.0")
                .get(url);

        if (response.statusCode() == 200) {
            return response.jsonPath().getString("fields.'System.Title'");
        } else {
            return "Failed to fetch";
        }
    }
    private static String getAuthToken() {
        return Base64.getEncoder().encodeToString((":" + PAT_TOKEN).getBytes());

    }
    
    public static List<String> prepareBugSummaries(List<Map<String, Object>> bugs) {
        List<String> summaries = new ArrayList<>();

        for (Map<String, Object> bug : bugs) {
            int id = (int) bug.get("id");
            Map<String, Object> fields = (Map<String, Object>) bug.get("fields");

            String title = (String) fields.getOrDefault("System.Title", "N/A");
            String state = (String) fields.getOrDefault("System.State", "N/A");
            Integer priority = (Integer) fields.getOrDefault("Microsoft.VSTS.Common.Priority", -1);
            String priorityStr = (priority != -1) ? String.valueOf(priority) : "N/A";

            // Optional: Fetch parent feature/epic title
            String parentTitle = getParentTitle(bug); // already defined in your class

            String summary = String.format(
                    "Bug ID: %d | Title: %s | State: %s | Priority: %s | Parent: %s",
                    id, title, state, priorityStr, parentTitle
            );

            summaries.add(summary);
        }

        return summaries;
    }

}

