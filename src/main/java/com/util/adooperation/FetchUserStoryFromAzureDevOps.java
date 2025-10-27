package com.util.adooperation;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;

import com.ksb.config.reader.PropertyReader;
import com.ksb.util.ScannerProvider;

import java.util.Base64;
import java.util.Scanner;

public class FetchUserStoryFromAzureDevOps {

    // 🔁 Change these constants to your values
    private static final String ORGANIZATION = PropertyReader.get("ado.organization.name");     // e.g. contoso
    private static final String PROJECT = PropertyReader.get("ado.project.name");     // e.g. CarPortal
    private static final String PAT = PropertyReader.get("ado.pat.value");   // PAT from Azure DevOps
    public static String userStoryfromADO;
    public static String featueFileName;
    public static String getUserStoryfromADO() {
        Scanner scanner = ScannerProvider.getScanner();
        /*
        System.out.println("👋 Hola! Welcome to TestGenie.AI - your Virtual AI Assistant for test automation.");
        System.out.println("I can help you generate Gherkin test scenarios from your user stories and also generate Selenium blue print step definition file.");
        System.out.println();
        */
        System.out.print("Enter your Azure DevOps User Story ID: ");
        int storyId = scanner.nextInt();
        
        System.out.println("Fetching User Story details from Azure Devops with user Story ID : "+storyId);

        // Build API URL
        String url = String.format("https://dev.azure.com/%s/%s/_apis/wit/workitems/%d?api-version=7.0",
                ORGANIZATION, PROJECT, storyId);

        // Encode PAT in Base64
        String auth = Base64.getEncoder().encodeToString((":" + PAT).getBytes());

        // Make API call
        Response response = RestAssured.given()
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/json")
                .get(url);

        if (response.getStatusCode() == 200) {
//        	System.out.println(response.asPrettyString());
        	System.out.println("Succesfully able to connect with Azure Devops");
            JSONObject json = new JSONObject(response.getBody().asString());
            JSONObject fields = json.getJSONObject("fields");

            String title = fields.optString("System.Title", "No Title");
            featueFileName=FeatureFileNamer.generateFileName(title);
            String description = fields.optString("System.Description", "No Description");
            String acceptanceCriteria = fields.optString("Microsoft.VSTS.Common.AcceptanceCriteria", "");
/*
            System.out.println("\nTitle: " + title);
            System.out.println("Description: " + description);
            System.out.println("Acceptance criteria : " + acceptanceCriteria);
            */
            
            userStoryfromADO="\nTitle: " + title+"Description: " + description +"Acceptance criteria : " + acceptanceCriteria;
           
  if(!userStoryfromADO.isEmpty() && userStoryfromADO.length()>0 ) {
	  System.out.println("Successfully fetched the user story details from Azure Devops");
  }
            // You can now send title + description as prompt to OpenAI
        } else {
            System.err.println("❌ Failed to fetch user story. Status: " + response.getStatusCode());
            System.err.println(response.getBody().asPrettyString());
        
        }
        return userStoryfromADO;
    }
    
    
    public static void main(String[] args) {
    	getUserStoryfromADO();
	}
    
}
