package com.util.adooperation;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.codec.binary.Base64;

import com.ksb.config.reader.PropertyReader;

import io.cucumber.gherkin.GherkinParser;
import io.cucumber.messages.types.Envelope;
import io.cucumber.messages.types.Feature;
import io.cucumber.messages.types.FeatureChild;
import io.cucumber.messages.types.GherkinDocument;
import io.cucumber.messages.types.Scenario;
import io.cucumber.messages.types.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public class AzureDevOpsTestUploader {

    // Azure DevOps Constants
	 private static final String ORGANIZATION = PropertyReader.get("ado.organization.name");     // e.g. contoso
	 private static final String PROJECT = PropertyReader.get("ado.project.name");     // e.g. CarPortal
	private static final String PAT = PropertyReader.get("ado.pat.value");   // PAT from Azure DevOps
    private static final String TEST_PLAN_ID = "123";
    private static final String TEST_SUITE_ID = "456";
//    private static final String PAT = "your-pat-token"; // Use env variable in production

    private static final String FEATURE_FILE_PATH = "src/test/resources/featurefile/explore_and_inquire_about_a_vehicle.feature";

    public static void main(String[] args) throws IOException {
        // Read feature file
        String content = new String(Files.readAllBytes(Paths.get(FEATURE_FILE_PATH)));
//        System.out.println("feature content"+content);

        // Parse using Gherkin
        GherkinParser parser =  GherkinParser.builder().build();
        List<Envelope> envelopes = parser.parse(Path.of("src/test/resources/featurefile/explore_and_inquire_about_a_vehicle.feature"))
                .collect(Collectors.toList());

        List<GherkinDocument> docs = envelopes.stream()
                .flatMap(envelope -> envelope.getGherkinDocument().stream())  // unwrap Optional safely
                .collect(Collectors.toList());

        

        for (GherkinDocument doc : docs) {
            if (doc.getFeature().isEmpty()) continue;

            Feature feature = doc.getFeature().get();
            for (FeatureChild child : feature.getChildren()) {
                if (child.getScenario().isPresent()) {
                    Scenario scenario = child.getScenario().get();

                    String title = scenario.getName();
                    StringBuilder stepsText = new StringBuilder();
                    for (Step step : scenario.getSteps()) {
                        stepsText.append(step.getKeyword()).append(" ").append(step.getText()).append("\n");
                    }
//   System.out.println("title is=>"+title);
//   System.out.println("steps is=>"+stepsText.toString());
   
   String escapedSteps = stepsText.toString()
		    .replace("\"", "\\\"")  // escape quotes
		    .replace("\n", "\\n");  // escape newlines for JSON
   
                    uploadScenarioAsTestCaseToAzure(title, escapedSteps);
                   
                }
            }
        }
    }

    private static void uploadScenarioAsTestCaseToAzure(String title, String steps) {
        String auth = Base64.encodeBase64String((":" + PAT).getBytes());
//        System.out.println("auth is:"+auth);
//        String url = String.format(
//                "https://dev.azure.com/%s/%s/_apis/wit/workitems/$Test%20Case?api-version=7.1-preview.3",
//                ORGANIZATION, PROJECT);
//        
        String url="https://dev.azure.com/kawalexp/GenAIProject/_apis/wit/workitems/$Test Case?api-version=7.1-preview.3";
        
//        System.out.println("URL: " + url);
//        String escapedTitle = title.replace("\"", "\\\"");
//        String escapedSteps = steps.replace("\"", "\\\"");

        // JSON Patch format body (array of operations)
        String body = "[\n" +
                "  {\n" +
                "    \"op\": \"add\",\n" +
                "    \"path\": \"/fields/System.Title\",\n" +
                "    \"value\": \"" + title + "\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"op\": \"add\",\n" +
                "    \"path\": \"/fields/Microsoft.VSTS.TCM.Steps\",\n" +
                "    \"value\": \"<steps><step><parameterizedString>" + steps + "</parameterizedString><parameterizedString>Expected: Application responds as per the described steps</parameterizedString></step></steps>\"\n" +
                "  }\n" +
                "]";
        
//        System.out.println("BODY: " + body);
        Response response = RestAssured.given()
        	    .header("Authorization", "Basic " + auth)
        	    .header("Content-Type", "application/json-patch+json")
        	    .body(body)
//        	    .log().all()
        	    .post(url);
        
//        System.out.println("Response is=>"+response.asString());

        if (response.statusCode() == 200 || response.statusCode() == 201) {
            System.out.println("✅ Uploaded test case: " + title);
        } else {
            System.err.println("❌ Failed to upload: " + title + " Status: " + response.statusCode());
            System.err.println(response.prettyPrint());
        }
    }

    private static String escapeJson(String input) {
        return input.replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");
    }
    
    public static void uploadTestCasestoAzureDevops(String filepath) throws IOException {
    	
    	// Read feature file
        String content = new String(Files.readAllBytes(Paths.get(filepath)));
//        System.out.println("feature content"+content);

        // Parse using Gherkin
        GherkinParser parser =  GherkinParser.builder().build();
        List<Envelope> envelopes = parser.parse(Path.of(filepath))
                .collect(Collectors.toList());

        List<GherkinDocument> docs = envelopes.stream()
                .flatMap(envelope -> envelope.getGherkinDocument().stream())  // unwrap Optional safely
                .collect(Collectors.toList());

        

        for (GherkinDocument doc : docs) {
            if (doc.getFeature().isEmpty()) continue;

            Feature feature = doc.getFeature().get();
            for (FeatureChild child : feature.getChildren()) {
                if (child.getScenario().isPresent()) {
                    Scenario scenario = child.getScenario().get();

                    String title = scenario.getName();
                    StringBuilder stepsText = new StringBuilder();
                    for (Step step : scenario.getSteps()) {
                        stepsText.append(step.getKeyword()).append(" ").append(step.getText()).append("\n");
                    }
//   System.out.println("title is=>"+title);
//   System.out.println("steps is=>"+stepsText.toString());
   
   String escapedSteps = stepsText.toString()
		    .replace("\"", "\\\"")  // escape quotes
		    .replace("\n", "\\n");  // escape newlines for JSON
   
   String escapedTitle = title.toString()
		    .replace("\"", "\\\"")  // escape quotes
		    .replace("\n", "\\n");  // escape newlines for JSON
  
   
                    uploadScenarioAsTestCaseToAzure(escapedTitle, escapedSteps);
                   
                }
            }
        }
    	
    }
}
