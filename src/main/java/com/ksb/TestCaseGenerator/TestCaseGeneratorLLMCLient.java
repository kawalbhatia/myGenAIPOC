package com.ksb.TestCaseGenerator;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

import com.automation.script.generator.ScenarioCodeGenerator;
import com.ksb.config.reader.PromptLoader;
import com.ksb.config.reader.PropertyReader;
import com.ksb.util.FileOperation;
import com.ksb.util.ScannerProvider;
import com.ksb.util.TextUtils;
import com.util.adooperation.AzureDevOpsTestUploader;
import com.util.adooperation.FetchUserStoryFromAzureDevOps;

public class TestCaseGeneratorLLMCLient {
	
    private static String userStory;
    private static String fileBaseName;
    private static String filePath;
    private static String stepDefPath;
    private static String updateReason;
    private static String tcGenerationPrompt;
	
	 public static void generateTestCasesFlow() throws IOException {
		 
		 Scanner scanner = ScannerProvider.getScanner();
		 userStory = TextUtils.stripHtmlTags(FetchUserStoryFromAzureDevOps.getUserStoryfromADO());
		 tcGenerationPrompt = PromptLoader.getPrompt("TestCaseGenerationPrompt");
		 fileBaseName = FetchUserStoryFromAzureDevOps.featueFileName;
		 filePath = PropertyReader.get("sol.featurefile.path") + fileBaseName + ".feature";
		 stepDefPath = PropertyReader.get("sol.stepdef.path") + fileBaseName + ".java";

		 File featureFile = new File(filePath);
		 if (featureFile.exists()) {
		     System.out.println("⚠ Feature file already exists: " + fileBaseName);
		     System.out.print("Do you want to overwrite it? (yes/no): ");
		     if (!scanner.nextLine().trim().equalsIgnoreCase("yes")) {
		         System.out.println("❌ Operation cancelled.");
		         return;
		     }
		     System.out.print("Reason for regeneration (or type 'None'): ");
		     updateReason = scanner.nextLine().trim();
		 } else {
		     System.out.println("✅ Creating new feature file: " + fileBaseName);
		     updateReason = "";
		 }

		 boolean isApproved = false;
		 while (!isApproved) {
		     // 🔁 Generate or regenerate feature file
		     String featureText = TestCaseGeneratorLLMModel.callLLMToGenerateTestCases(tcGenerationPrompt,userStory,updateReason);
		     FileOperation.writeToFile(filePath, featureText);

		     // 👀 Review by user
		     System.out.print("👀 Is the feature file okay or do you want to regenerate? (ok/regenerate): ");
		     String decision = scanner.nextLine().trim().toLowerCase();

		     if (decision.equals("ok") || decision.equals("yes")) {
		         isApproved = true;
		         System.out.println("✅ Feature file approved.");
		         System.out.print("📤 Would you like to upload the test case to Azure DevOps? (yes/no): ");
		         String uploadChoice = scanner.nextLine().trim().toLowerCase();
		         if ("yes".equals(uploadChoice)) {
		           	 AzureDevOpsTestUploader.uploadTestCasestoAzureDevops(filePath); // Your method to upload
		            }
		            
		            System.out.print("🧪 Would you like to generate the Step Definition file now? (yes/no): ");
		            String stepDefChoice = scanner.nextLine().trim().toLowerCase();

		            if ("yes".equals(stepDefChoice)) {
//		            	System.out.println("file path is=>"+filePath);
//		            	System.out.println("step definition path is=>"+stepDefPath);
		            	System.out.print("✅ Please wait! Generating step Definition file.....: ");
		           	 ScenarioCodeGenerator.generateSTepDefinitionFile(filePath,stepDefPath,fileBaseName); // Your method to generate Selenium script
		            }
		         // postGenerationOptions(); // Uncomment if needed
		     } else if (decision.equals("regenerate") || decision.startsWith("regen")) {
		         System.out.println("📝 Please provide reason/improvement briefly to regenerate (or type 'None'): ");
		         String regenerateInut=scanner.nextLine().trim();
		         if(regenerateInut!=null || !regenerateInut.isEmpty()) {
				         if(regenerateInut.toLowerCase().equals("none")) {
				        	 updateReason = ""; 
				         }else {
				        	 updateReason=regenerateInut;
				         }
		         
		         }else {
		        	 updateReason = ""; 
		         }
		         
		          // Update the prompt for next round
		     } else {
		         System.out.println("❌ Invalid input. Please type 'ok' or 'regenerate'.");
		     }
		 }


	 }}
