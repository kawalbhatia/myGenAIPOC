package com.util.adooperation;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;

import com.automation.script.generator.ScenarioCodeGenerator;
import com.ksb.config.reader.PromptLoader;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class TestGenie {

	private static final String API_URL = "https://kssmartmail-9381-resource.cognitiveservices.azure.com/openai/deployments/gpt-35-turbo/chat/completions?api-version=2025-01-01-preview";
    private static final String API_KEY = "";
    public static String payload;
    public static String updateReason ;
    public static String userStory;
    public static String  fileBaseName;
    public static String  directory;
    public static String  filePath;
    public static String  stepDefPath;
    public static String tcGenerationPrompt;
    
    public static Scanner scanner;
    public static void main(String[] args) throws IOException {
        userStory = stripHtmlTags(FetchUserStoryFromAzureDevOps.getUserStoryfromADO());
        tcGenerationPrompt=PromptLoader.getPrompt("TestCaseGenerationPrompt");
        
       fileBaseName = FetchUserStoryFromAzureDevOps.featueFileName;
         directory = "src/test/resources/featurefile/";
         filePath = directory + fileBaseName + ".feature";
         stepDefPath="src/test/java/stepdefinitions/" + fileBaseName + ".java";
        File featureFile = new File(filePath);
        scanner=new Scanner(System.in);
        if (featureFile.exists()) {
        
       

        System.out.println("⚠Feature file with name "+fileBaseName+" already exists.");
        System.out.println("Do you want to replace existing feature file with new scenarios? (yes/no): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();
        
        if(!confirmation.equals("yes")) {      

        	System.out.println("❌ Operation cancelled. File not replaced.");
            scanner.close();
            return; // Exit the program

           
            }else {       	
        	 
        	System.out.println("✅ File will be overwritten.");
             
             System.out.print("Please provide reason/improvement breifly to replace (or type 'None' to regenerate): ");
             updateReason = scanner.nextLine().trim();
             System.out.println("Update reason is: " + updateReason);
             System.out.println("✅ Regenerating feature file: " + fileBaseName);
        	
                   }     
        		                    
                
    } else {
                System.out.println("✅ Creating new feature file: " + fileBaseName);
            }

        
        String updatePrompt;
        if (updateReason!=null && !updateReason.equalsIgnoreCase("none") && !updateReason.isEmpty()) {
        	updatePrompt =updateReason;
        	
        }else {
        	updatePrompt="";
        }
        
      //  String systemPrompt = "You are a QA expert that writes test scenarios in Gherkin format.Please include all possible scenarios that should be tested and also include E2E scenarios.Include negative edge case scenarios as well.";

        // Create API payload
        payload = "{\n" +
                "  \"messages\": [\n" +
                "    {\"role\": \"system\", \"content\": \"" + tcGenerationPrompt +
                updatePrompt+"\"},\n" +
                "    {\"role\": \"user\", \"content\": \"" +"user story:"+ userStory.replace("\"", "\\\"") + "\"}\n" +
                "  ],\n" +
                "  \"temperature\": 0.3,\n" +
                "  \"max_tokens\": 4000,\n" +
                "  \"top_p\": 1,\n" +
                "  \"frequency_penalty\": 0,\n" +
                "  \"presence_penalty\": 0\n" +
                "}";
        
//        System.out.println("Payload is=>"+payload);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .body(payload)
                .post(API_URL);
        
//        System.out.println("Resposne is=>"+response.asString());

        if (response.getStatusCode() != 200) {
            System.err.println("❌ Error while generating feature file: " + response.getStatusCode());
            System.err.println(response.asPrettyString());
            return;
        }

        JSONObject jsonResponse = new JSONObject(response.getBody().asString());
        String messageContent = jsonResponse
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");
//        System.out.println("messagecontent is=>"+messageContent);

        String featureText = extractGherkinFromBlock(messageContent);
//        System.out.println("featureText is=>"+featureText);

        try (FileWriter writer = new FileWriter(featureFile)) {
            writer.write(featureText);
            writer.flush(); // Optional but safe
            System.out.println("✅ Feature file saved to: " + featureFile.getPath());
            
            System.out.print("👀 Please review the feature file and cofirm it is ok or you want to regenerate with improvements? (ok/regenerate): ");
            String reviewChoice = scanner.nextLine().trim().toLowerCase();

            if ("regenerate".equals(reviewChoice)) {
               
                regenarateFeatureFile(); // Your method to regenerate
                testCaseUploadAndStepDefFlow();
            }else if("ok".equals(reviewChoice)) {
            	testCaseUploadAndStepDefFlow();
            	
            	 
            }else {
            	System.out.println("Wrong choice ! Please try again later");
            }
        }catch(Exception e) {
        	System.out.println("Exception occured while writing in feature file:"+e.toString());
        
        }

        scanner.close();
    }
    
    public static void testCaseUploadAndStepDefFlow() throws IOException {
    	

    	System.out.print("📤 Would you like to upload the test case to Azure DevOps? (yes/no): ");
    	
    	// kawal please check here
        String uploadChoice = scanner.nextLine().trim().toLowerCase();

        if ("yes".equals(uploadChoice)) {
       	 AzureDevOpsTestUploader.uploadTestCasestoAzureDevops(filePath); // Your method to upload
        }
        
        System.out.print("🧪 Would you like to generate the Step Definition file now? (yes/no): ");
        String stepDefChoice = scanner.nextLine().trim().toLowerCase();

        if ("yes".equals(stepDefChoice)) {
//        	System.out.println("file path is=>"+filePath);
//        	System.out.println("step definition path is=>"+stepDefPath);
        	System.out.print("✅ Please wait! Generating step Definition file.....: ");
       	 ScenarioCodeGenerator.generateSTepDefinitionFile(filePath,stepDefPath,fileBaseName); // Your method to generate Selenium script
        } else {
            System.out.println("👋 Exiting... Thank you for using TestGenie!");
        }
    }

    private static String extractGherkinFromBlock(String messageContent) {
        Pattern pattern = Pattern.compile("```gherkin\\s*(.*?)\\s*```", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(messageContent);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return messageContent.trim(); // Fallback
    }

    public static String stripHtmlTags(String input) {
        if (input == null) return "";

        input = input.replaceAll("(?i)<br\\s*/?>", "\n");
        input = input.replaceAll("(?i)</?(p|div|span)>", "\n");
        input = input.replaceAll("<[^>]+>", "");
        input = input.replaceAll("&nbsp;", " ");
        input = input.replace("\\", "\\\\")
                     .replace("\"", "\\\"")
                     .replace("\r", "")
                     .replace("\n", "\\n");

        return input.trim();
    }
    
    public static void regenarateFeatureFile() throws IOException {
    	
    	String fileBaseName = FetchUserStoryFromAzureDevOps.featueFileName;
        String directory = "src/test/resources/featurefile/";
        String filePath = directory + fileBaseName + ".feature";
        File featureFile = new File(filePath);
        Scanner scanner = new Scanner(System.in);
          
             	 
        	System.out.println("✅ Alright ! File will be overwritten.");
             
             System.out.print("Please provide reason/improvement breifly to replace (or type 'None' to regenerate): ");
             updateReason = scanner.nextLine().trim();
             System.out.println("Update reason is: " + updateReason);
             System.out.println("✅ Regenerating feature file: " + fileBaseName);
        	
        
        String updatePrompt;
        if (updateReason!=null && !updateReason.equalsIgnoreCase("none") && !updateReason.isEmpty()) {
        	updatePrompt =updateReason;
        	
        }else {
        	updatePrompt="";
        }

       // String systemPrompt = "You are a QA bot that writes test scenarios in Gherkin format.Please include all possible scenarios that should be tested.Please include E2E scenario. Also include negative edge case scenarios.";

        // Create API payload
        payload = "{\n" +
                "  \"messages\": [\n" +
                "    {\"role\": \"system\", \"content\": \"" + tcGenerationPrompt +
                updatePrompt+"\"},\n" +
                "    {\"role\": \"user\", \"content\": \"" +"user story:"+ userStory.replace("\"", "\\\"") + "\"}\n" +
                "  ],\n" +
                "  \"temperature\": 0.3,\n" +
                "  \"max_tokens\": 4000,\n" +
                "  \"top_p\": 1,\n" +
                "  \"frequency_penalty\": 0,\n" +
                "  \"presence_penalty\": 0\n" +
                "}";

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .body(payload)
                .log().all()
                .post(API_URL);

        if (response.getStatusCode() != 200) {
            System.err.println("❌ Error while regenrating Feature file: " + response.getStatusCode());
            System.err.println(response.asPrettyString());
            return;
        }

        JSONObject jsonResponse = new JSONObject(response.getBody().asString());
        String messageContent = jsonResponse
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");

        String featureText = extractGherkinFromBlock(messageContent);

        try (FileWriter writer = new FileWriter(featureFile)) {
            writer.write(featureText);
            writer.flush();
            System.out.println("✅ Feature file regenrated and saved to: " + featureFile.getPath());
        }

//        scanner.close();

    	
    }
}
