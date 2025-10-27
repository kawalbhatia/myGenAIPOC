package com.ksb.bugs.analytics;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ksb.config.reader.PropertyReader;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class AzureOpenAIBugClient {
	private static final String OPENAI_ENDPOINT = PropertyReader.get("llm.api.url");
    private static final String API_KEY = PropertyReader.get("llm.api.key");
	
	 public static String callOpenAI(String bugChunk) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", "You are a bug analyst AI. Analyze the given bug data and provide insights like trends, blockers, priority focus areas."),
                Map.of("role", "user", "content", bugChunk)
        ));
        requestBody.put("temperature", 0.2);
        requestBody.put("max_tokens", 1000);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("api-key", API_KEY)
                .body(requestBody)
                .post(OPENAI_ENDPOINT);

        return response.jsonPath().getString("choices[0].message.content");
    }
    
    public static List<String> chunkBugData(List<String> bugEntries, int maxChunkSize) {
        List<String> chunks = new ArrayList<>();
        StringBuilder currentChunk = new StringBuilder();

        for (String entry : bugEntries) {
            // If adding the next entry exceeds the max limit, start a new chunk
            if (currentChunk.length() + entry.length() + 1 > maxChunkSize) {
                chunks.add(currentChunk.toString().trim());
                currentChunk = new StringBuilder();
            }

            currentChunk.append(entry).append("\n");
        }

        // Add the last remaining chunk if any
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }
    public static String consolidateInsights(List<String> partialInsights) {
        StringBuilder finalPrompt = new StringBuilder();

        finalPrompt.append("Below are partial insights generated from analyzing bug data in separate batches.\n");
        finalPrompt.append("Please consolidate these into a single summary covering:\n");
        finalPrompt.append("- Overall trends\n");
        finalPrompt.append("- Top recurring issues\n");
        finalPrompt.append("- Severity or priority distribution\n");
        finalPrompt.append("- Any blockers or anomalies\n");
        finalPrompt.append("- Actionable recommendations\n\n");

        for (int i = 0; i < partialInsights.size(); i++) {
            finalPrompt.append("Insight ").append(i + 1).append(":\n");
            finalPrompt.append(partialInsights.get(i)).append("\n\n");
        }

        return callOpenAI(finalPrompt.toString());
    }

public static void performBugAnalytics() {
	System.out.println("Fetching bugs from ADO");
	 List<Integer> bugIds = AzureDevOpsBugFetcher.fetchBugWorkItemIds();
//	 System.out.println("BugIDs are ->"+bugIds);
	 List<Map<String, Object>> bugs = AzureDevOpsBugFetcher.fetchBugDetails(bugIds);
	 System.out.println("completed fetching bug details and started analytics through LLM");
//	 System.out.println("=== BUG SUMMARY ===");
	 StringBuilder bugLog = new StringBuilder();
     for (Map<String, Object> bug : bugs) {
         int id = (int) bug.get("id");
         Map<String, Object> fields = (Map<String, Object>) bug.get("fields");

         String title = (String) fields.getOrDefault("System.Title", "N/A");
         String state = (String) fields.getOrDefault("System.State", "N/A");
         Integer priority = (Integer) fields.getOrDefault("Microsoft.VSTS.Common.Priority", null);

         // Get parent work item (Feature/Epic) from relations
         String parentTitle = AzureDevOpsBugFetcher.getParentTitle(bug);
         
         bugLog.append(formatBug(id,title,state,priority,parentTitle));
         /*
         System.out.println("Bug ID: " + id);
         System.out.println("Title: " + title);
         System.out.println("State: " + state);
         System.out.println("Priority: " + (priority != null ? priority : "N/A"));
         System.out.println("Parent Feature/Epic: " + parentTitle);
         System.out.println("-------------------------------------------------");
         */
         
     }
     List<String> bugSummaries=AzureDevOpsBugFetcher.prepareBugSummaries(bugs);
     List<String> chunks = chunkBugData(bugSummaries, 12000); // Adjust chunk size per LLM token limit
//     System.out.println(chunks.size());
     
     String analytics = null;

     for (int i = 0; i < chunks.size(); i++) {
//         System.out.println("===== Chunk " + (i + 1) + " =====");
//         System.out.println(chunks.get(i));
          analytics=callOpenAI(chunks.get(i));
//         System.out.println("Analytics on bug data=>"+analytics);
     }
     
     writeToFile("bug-details.txt",bugLog,analytics);
     /*
     List<String> chunks = chunkBugData(bugSummaries, 10);
     System.out.println(chunks.size());

     List<String> partialInsights = new ArrayList<>();
     for (String chunk : chunks) {
         String insight = callOpenAI(chunk);
         partialInsights.add(insight);
     }
     
     String analyticsCombined=consolidateInsights(partialInsights);
     System.out.println("Analytics on bug data=>"+analyticsCombined);
     */
	
}
    
    public static void main(String[] args) {
    	 List<Integer> bugIds = AzureDevOpsBugFetcher.fetchBugWorkItemIds();
//    	 System.out.println("BugIDs are ->"+bugIds);
    	 List<Map<String, Object>> bugs = AzureDevOpsBugFetcher.fetchBugDetails(bugIds);
//    	 System.out.println("=== BUG SUMMARY ===");
    	 StringBuilder bugLog = new StringBuilder();
         for (Map<String, Object> bug : bugs) {
             int id = (int) bug.get("id");
             Map<String, Object> fields = (Map<String, Object>) bug.get("fields");

             String title = (String) fields.getOrDefault("System.Title", "N/A");
             String state = (String) fields.getOrDefault("System.State", "N/A");
             Integer priority = (Integer) fields.getOrDefault("Microsoft.VSTS.Common.Priority", null);

             // Get parent work item (Feature/Epic) from relations
             String parentTitle = AzureDevOpsBugFetcher.getParentTitle(bug);
             
             bugLog.append(formatBug(id,title,state,priority,parentTitle));
             /*
             System.out.println("Bug ID: " + id);
             System.out.println("Title: " + title);
             System.out.println("State: " + state);
             System.out.println("Priority: " + (priority != null ? priority : "N/A"));
             System.out.println("Parent Feature/Epic: " + parentTitle);
             System.out.println("-------------------------------------------------");
             */
             
         }
         List<String> bugSummaries=AzureDevOpsBugFetcher.prepareBugSummaries(bugs);
         List<String> chunks = chunkBugData(bugSummaries, 12000); // Adjust chunk size per LLM token limit
//         System.out.println(chunks.size());
         
         String analytics = null;

         for (int i = 0; i < chunks.size(); i++) {
//             System.out.println("===== Chunk " + (i + 1) + " =====");
//             System.out.println(chunks.get(i));
              analytics=callOpenAI(chunks.get(i));
//             System.out.println("Analytics on bug data=>"+analytics);
         }
         
         writeToFile("bug-details.txt",bugLog,analytics);
         /*
         List<String> chunks = chunkBugData(bugSummaries, 10);
         System.out.println(chunks.size());

         List<String> partialInsights = new ArrayList<>();
         for (String chunk : chunks) {
             String insight = callOpenAI(chunk);
             partialInsights.add(insight);
         }
         
         String analyticsCombined=consolidateInsights(partialInsights);
         System.out.println("Analytics on bug data=>"+analyticsCombined);
         */
	}
    
    public static void writeToFile(String filePath,StringBuilder bugLog, String content) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
        	writer.write("*************************Bug Summary*************************");
        	writer.write("\n");
        	writer.write(bugLog.toString());
        	writer.write("\n");
            writer.write("📊 LLM-Generated Bug Analytics\n");
            writer.write("🕒 Generated On: " + LocalDateTime.now() + "\n\n");
            writer.write(content);
            System.out.println("✅ Analytics successfully written to: " + filePath);
        } catch (IOException e) {
            System.err.println("❌ Error writing analytics to file: " + e.getMessage());
        }
    }
    
    private static String formatBug(int id, String title, String state, int priority, String parentTitle) {
        return new StringBuilder()
                .append("Bug ID: ").append(String.valueOf(id)).append("\n")
                .append("Title: ").append(title).append("\n")
                .append("State: ").append(state).append("\n")
                .append("Priority: ").append(String.valueOf(priority) != null ? String.valueOf(priority) : "N/A").append("\n")
                .append("Parent Feature/Epic: ").append(parentTitle).append("\n")
                .append("-------------------------------------------------\n")
                .toString();
    }

}
