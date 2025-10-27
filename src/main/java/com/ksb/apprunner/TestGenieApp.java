package com.ksb.apprunner;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;

import com.automation.script.generator.ScenarioCodeGenerator;
import com.ksb.TestCaseGenerator.TestCaseGeneratorLLMCLient;
import com.ksb.bugs.analytics.AzureOpenAIBugClient;
import com.ksb.config.reader.PropertyReader;
import com.ksb.util.ScannerProvider;
import com.util.adooperation.AzureDevOpsTestUploader;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class TestGenieApp {



    private static String stepDefPath;

     static final Scanner scanner = ScannerProvider.getScanner();

    public static void main(String[] args) throws IOException {
    	
        System.out.println("👋 Hola! Welcome to TestGenie - your Virtual AI Assistant for Testing Needs");
        while (true) {
            System.out.println("\nChoose an operation:");
            System.out.println("1. Generate Gherkin Test Cases");
            System.out.println("2. Upload Test Cases to Azure DevOps");
            System.out.println("3. Generate Selenium Step Definitions");
            System.out.println("4. Bug Analysis");
            System.out.println("5. Test Execution Report Analysis (Coming soon)");
            System.out.println("6. Exit");

            System.out.print("Enter choice (1-6): ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                	TestCaseGeneratorLLMCLient.generateTestCasesFlow();
                    break;
                case "2":
                	uploadTestCasesToADO();
                    break;
                case "3":
                    generateStepDefinitions();
                    break;
                case "4":
                	AzureOpenAIBugClient.performBugAnalytics();
                    break;
                case "5":
                    System.out.println("🚧 Test Execution Report Analysis is under development.");
                    break;
                case "6":
                    System.out.println("👋 Exiting TestGenie. Thank you!");
                    return;
                default:
                    System.out.println("❌ Invalid choice. Please enter a number from 1 to 6.");
            }
        }
    }


    private static void postGenerationOptions() throws IOException {
        System.out.print("📤 Upload test case to Azure DevOps? (yes/no): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
        	uploadTestCasesToADO();
        }

        System.out.print("🧪 Generate Step Definition file now? (yes/no): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
            generateStepDefinitions();
        }
    }

    private static void uploadTestCasesToADO() {
        try {
        	String inputFilePath = null;
        	String inputFileName = null; 
        	System.out.print("📁 Enter the feature file name (e.g., login.feature)  for which Test cases needs to be uploaded:");
	          inputFileName = scanner.nextLine().trim().toLowerCase();	         
	         
	         if (isValidFeatureFileName(inputFileName)) {
	        	  inputFilePath= PropertyReader.get("sol.featurefile.path") + inputFileName; 
	        	  
	        	  if(!validateIfFeatureFileExists(inputFilePath)) {
	        		  System.out.print("📁 Feature file with the given name and path "+inputFilePath+" does not exists. Please try again.");
	        			System.out.print("📁 Enter the feature file name (e.g., login.feature)  for which Test cases needs to be uploaded:");
	      	            inputFileName = scanner.nextLine().trim().toLowerCase();	  
	      	          if (isValidFeatureFileName(inputFileName)) {
	    	        	  inputFilePath= PropertyReader.get("sol.featurefile.path") + inputFileName; 
	    	        	  if(!validateIfFeatureFileExists(inputFilePath)) {
	    	        		  System.out.println("📁 Feature file with the given name and path "+inputFilePath+" does not exists. Exiting");
	    	        		  return;
	    	        	  }
	    	        	  }else {
	    	        		  System.out.println("❌ Invalid file name. It must end with '.feature' and not contain spaces or special characters.Exiting.");
	    	        		  return;
	    	        	  }
	        	  }
	         } else {
	             System.out.println("❌ Invalid file name. It must end with '.feature' and not contain spaces or special characters.Please try again");
	             
	             System.out.print("📁 Enter the feature file name (e.g., login.feature)  for which Test cases needs to be uploaded:");
		         inputFileName = scanner.nextLine().trim().toLowerCase();	
		         if (isValidFeatureFileName(inputFileName)) {
		        	  inputFilePath= PropertyReader.get("sol.featurefile.path") + inputFileName;
		        	  if(!validateIfFeatureFileExists(inputFilePath)) {
    	        		  System.out.println("📁 Feature file with the given name/path "+inputFilePath+" does not exists. Exiting");
    	        		  return;
    	        	  }
		        	  
		         }else {
		        	 System.out.println("❌ Invalid file name. It must end with '.feature' and not contain spaces or special characters.Exiting.");
	        		  return;
		         }
	         
	        
	         } 
	         AzureDevOpsTestUploader.uploadTestCasestoAzureDevops(inputFilePath);
             System.out.println("✅ Test cases uploaded to Azure DevOps.");
          
        } catch (Exception e) {
            System.err.println("❌ Upload failed: " + e.getMessage());
        }
    }
    
    private static boolean validateIfFeatureFileExists(String filePath) {
    	 File featureFile = new File(filePath);
		 if (!featureFile.exists()) {
//		     System.out.println("⚠ Feature file doe not exists: " + fileBaseName);
		     return false;
		 }else {
			 return true;
		 }
    }

    private static void generateStepDefinitions() {
    	
    	try {
        	String inputFilePath = null;
        	String inputFileName = null; 
        	System.out.print("📁 Enter the feature file name (e.g., login.feature)  for which Test cases needs to be uploaded:");
	          inputFileName = scanner.nextLine().trim().toLowerCase();	         
	         
	         if (isValidFeatureFileName(inputFileName)) {
	        	  inputFilePath= PropertyReader.get("sol.featurefile.path") + inputFileName; 
	        	  
	        	  if(!validateIfFeatureFileExists(inputFilePath)) {
	        		  System.out.print("📁 Feature file with the given name and path "+inputFilePath+" does not exists. Please try again.");
	        			System.out.print("📁 Enter the feature file name (e.g., login.feature)for which Selenium code needs to be generated :");
	      	            inputFileName = scanner.nextLine().trim().toLowerCase();	  
	      	          if (isValidFeatureFileName(inputFileName)) {
	    	        	  inputFilePath= PropertyReader.get("sol.featurefile.path") + inputFileName; 
	    	        	  if(!validateIfFeatureFileExists(inputFilePath)) {
	    	        		  System.out.println("📁 Feature file with the given name and path "+inputFilePath+" does not exists. Exiting");
	    	        		  return;
	    	        	  }
	    	        	  }else {
	    	        		  System.out.println("❌ Invalid file name. It must end with '.feature' and not contain spaces or special characters.Exiting.");
	    	        		  return;
	    	        	  }
	        	  }
	         } else {
	             System.out.println("❌ Invalid file name. It must end with '.feature' and not contain spaces or special characters.Please try again");
	             
	             System.out.print("📁 Enter the feature file name (e.g., login.feature)  for which Selenium code needs to be generated:");
		         inputFileName = scanner.nextLine().trim().toLowerCase();	
		         if (isValidFeatureFileName(inputFileName)) {
		        	  inputFilePath= PropertyReader.get("sol.featurefile.path") + inputFileName;
		        	  if(!validateIfFeatureFileExists(inputFilePath)) {
    	        		  System.out.println("📁 Feature file with the given name/path "+inputFilePath+" does not exists. Exiting");
    	        		  return;
    	        	  }
		        	  
		         }else {
		        	 System.out.println("❌ Invalid file name. It must end with '.feature' and not contain spaces or special characters.Exiting.");
	        		  return;
		         }
	         
	        
	         }
	         String inputFileBaseName=extractBaseName(inputFileName);
	         
	         stepDefPath = PropertyReader.get("sol.stepdef.path") + inputFileBaseName + ".java";

	         ScenarioCodeGenerator.generateSTepDefinitionFile(inputFilePath, stepDefPath, inputFileBaseName);
	         System.out.println("✅ Step Definition file created: " + stepDefPath);
          
        } catch (Exception e) {
        	System.err.println("❌ Failed to generate step definitions: " + e.getMessage());
        } 	
    	
 
    }
    
    public static String extractBaseName(String fileName) {
        if (fileName != null && fileName.toLowerCase().endsWith(".feature")) {
            return fileName.substring(0, fileName.length() - ".feature".length());
        } else {
            throw new IllegalArgumentException("❌ Invalid feature file name: " + fileName);
        }
    }

    private static String extractGherkinFromBlock(String content) {
        Matcher matcher = Pattern.compile("```gherkin\\s*(.*?)\\s*```", Pattern.DOTALL).matcher(content);
        return matcher.find() ? matcher.group(1).trim() : content.trim();
    }

    private static String stripHtmlTags(String input) {
        if (input == null) return "";
        return input.replaceAll("(?i)<br\\s*/?>", "\n")
                    .replaceAll("(?i)</?(p|div|span)>", "\n")
                    .replaceAll("<[^>]+>", "")
                    .replaceAll("&nbsp;", " ")
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\r", "")
                    .replace("\n", "\\n")
                    .trim();
    }
    private static boolean isValidFeatureFileName(String fileName) {
        // Regex explanation:
        // ^         → start of string
        // [\\w-]+   → one or more word characters (a-zA-Z0-9_) or hyphen
        // \\.feature → literal ".feature" extension
        // $         → end of string
        return fileName.matches("^[\\w-]+\\.feature$");
    }
}
