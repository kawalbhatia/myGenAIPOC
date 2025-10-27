package com.automation.script.generator;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

import com.ksb.config.reader.PropertyReader;
import com.ksb.util.ScannerProvider;

public class ScenarioCodeGenerator {

    private final FeatureFileReader featureFileReader;
    private final LLMClientCodeGenerator llmClient;
//    private final UniqueTextMerger textMerger;
    private final StepDefinitionMerger stepDefinitionMerger;  // Changed here

    public ScenarioCodeGenerator(FeatureFileReader featureFileReader, LLMClientCodeGenerator llmClient, StepDefinitionMerger stepDefinitionMerger) {
        this.featureFileReader = featureFileReader;
        this.llmClient = llmClient;
//        this.textMerger = textMerger;
        this.stepDefinitionMerger = stepDefinitionMerger;  // Changed here
    }

    /**
     * Processes feature file, calls LLM with each scenario, and outputs merged text file.
     * @param featureFilePath Path to input feature file
     * @param outputFilePath Path to output file for merged generated text
     * @throws IOException if file IO fails
     */
    public void generateCodeFromFeature(String featureFilePath, String outputFilePath,String stepdefinitionclass) throws IOException {
        List<Scenario> scenarios = featureFileReader.readScenarios(featureFilePath);
//        System.out.println("scenario size is:"+scenarios.size());

        for (int i = 0; i < scenarios.size(); i++) {
            String title = scenarios.get(i).getTitle();
            List<String> steps=scenarios.get(i).getSteps();
//            System.out.println("Processing scenario " + (i + 1) + " of " + scenarios.size());
//            System.out.println("Number of steps are:"+steps.size());
//            System.out.println("Scenario type is"+scenarios.get(i).getType());
//            System.out.println("Scenario title is"+title);
//            System.out.println(steps.toString());
//            System.out.println("Examples are"+scenarios.get(i).getExamples());
//            System.out.println("scenario is:"+scenario);

            // Customize your prompt based on scenario
//            String prompt = "Generate code (step definition, or any code) for the following scenario:\n\n" + scenario;
            String prompt = 
            	    "You are a Java Selenium expert.\n" +
            	    "Generate step definition methods with proper Cucumber annotations (@Given, @When, @Then) " +
            	    "for the following Gherkin scenario steps.\n" +
            	    "For each step, generate Selenium WebDriver code inside the method using appropriate locators.\n" +
            	    "Include necessary import statements.\n" +
            	    "Scenario:\n" + scenarios.get(i).getType()+": "+title+steps.toString();

            String generated = llmClient.generateFromPrompt(prompt);

            stepDefinitionMerger.addLLMGeneratedScenario(generated);
        }

        String mergedResult = stepDefinitionMerger.getMergedText(stepdefinitionclass);
        Files.write(Paths.get(outputFilePath), mergedResult.getBytes());
         System.out.println("Successfully generated Step Definition file at: " + outputFilePath);
//         System.out.println("👋 Exiting... Thank you for using TestGenie!");
    }

    public static void main(String[] args) throws IOException {
//        if (args.length < 3) {
//            System.err.println("Usage: java ScenarioCodeGenerator <featureFilePath> <outputFilePath> <apiKey>");
//            return;
//        }

        String featureFilePath = "src/test/resources/featurefile/CarInventory.feature";
        String outputFilePath = "src/test/java/stepdefinitions/CarInventory.java";
        String apiKey = "";
        String stepdefinitionclass="CarInventory";
        // Your existing logic here, using these variables
//        System.out.println("Feature file: " + featureFilePath);
//        System.out.println("Output file: " + outputFilePath);
//        System.out.println("API Key: " + apiKey);
        String endpointUrl = "https://kssmartmail-9381-resource.cognitiveservices.azure.com/openai/deployments/gpt-35-turbo/chat/completions?api-version=2025-01-01-preview";

        FeatureFileReader reader = new FeatureFileReader();
        LLMClientCodeGenerator client = new LLMClientCodeGenerator(endpointUrl, apiKey);
        StepDefinitionMerger merger = new StepDefinitionMerger(); // Use the new class here

        ScenarioCodeGenerator generator = new ScenarioCodeGenerator(reader, client, merger);
        generator.generateCodeFromFeature(featureFilePath, outputFilePath,stepdefinitionclass);
    }
    
    public static void generateSTepDefinitionFile(String featureFilePath,String outputFilePath,String stepdefclass) throws IOException {

        String API_KEY=PropertyReader.get("llm.api.key");
		String API_URL=PropertyReader.get("llm.api.url");
        FeatureFileReader reader = new FeatureFileReader();
        LLMClientCodeGenerator client = new LLMClientCodeGenerator(API_URL, API_KEY);
        StepDefinitionMerger merger = new StepDefinitionMerger(); // Use the new class here
        Scanner scanner = ScannerProvider.getScanner();
        File stepDefinitionFile = new File(outputFilePath);
		 if (stepDefinitionFile.exists()) {
		     System.out.println("⚠ Step Definition file already exists: " + stepdefclass+".java");
		     System.out.print("Do you want to overwrite it? (yes/no): ");
		     String input = scanner.nextLine().trim().toLowerCase();
		     if (input.equals("yes") || input.equals("y")) {
		    	 System.out.println("✅ Regenerating step Definition file: " + stepdefclass+".java");
		        
		     }else {
		    	 System.out.println("❌ Operation cancelled.");
		         return;
		    	 
		     }
		    
		 } else {
		     System.out.println("✅ Creating new step Definition file: " + stepdefclass+".java");
		     
		 }


        ScenarioCodeGenerator generator = new ScenarioCodeGenerator(reader, client, merger);
        generator.generateCodeFromFeature(featureFilePath, outputFilePath,stepdefclass);
    	
    	
    }
}

