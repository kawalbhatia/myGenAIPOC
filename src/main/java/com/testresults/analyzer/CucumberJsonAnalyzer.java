package com.testresults.analyzer;

import java.io.File;
import java.util.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class CucumberJsonAnalyzer {

    private static final String JSON_REPORT_PATH = "target/cucumber-report/cucumber.json";
    private static final String AZURE_OPENAI_ENDPOINT = "https://kssmartmail-9381-resource.cognitiveservices.azure.com/openai/deployments/gpt-35-turbo/chat/completions?api-version=2025-01-01-preview";
    private static final String AZURE_OPENAI_KEY = "";  // replace with actual

    public static void main(String[] args) throws Exception {
        Map<String, Object> testSummary = parseCucumberJsonReport(JSON_REPORT_PATH);
        String prompt = "Analyze this Cucumber test automation summary and provide key insights:\n" + new ObjectMapper().writeValueAsString(testSummary);
        String analysis = getAnalysisFromLLM(prompt);

        System.out.println("=== AI Analysis ===");
        System.out.println(analysis);
    }

    public static Map<String, Object> parseCucumberJsonReport(String filePath) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        List<Map<String, Object>> features = mapper.readValue(
        	    new File(filePath), 
        	    new TypeReference<List<Map<String, Object>>>() {}
        	);
        
        int total = 0, passed = 0, failed = 0, skipped = 0;
        List<Map<String, String>> failures = new ArrayList<>();

        for (Map<String, Object> feature : features) {
            List<Map<String, Object>> scenarios = (List<Map<String, Object>>) feature.get("elements");

            for (Map<String, Object> scenario : scenarios) {
                String scenarioName = (String) scenario.get("name");
                List<Map<String, Object>> steps = (List<Map<String, Object>>) scenario.get("steps");

                boolean hasFailed = false;
                boolean allSkipped = true;
                for (Map<String, Object> step : steps) {
                    Map<String, Object> result = (Map<String, Object>) step.get("result");
                    String status = (String) result.get("status");

                    if ("failed".equalsIgnoreCase(status)) {
                        hasFailed = true;
                        allSkipped = false;
                        break;
                    } else if ("passed".equalsIgnoreCase(status)) {
                        allSkipped = false;
                    }
                }

                total++;
                if (hasFailed) {
                    failed++;
                    Map<String, String> failure = new HashMap<>();
                    failure.put("name", scenarioName);
                    failure.put("feature", (String) feature.get("name"));
                    failures.add(failure);
                } else if (allSkipped) {
                    skipped++;
                } else {
                    passed++;
                }
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", total);
        summary.put("passed", passed);
        summary.put("failed", failed);
        summary.put("skipped", skipped);
        summary.put("failures", failures);
        return summary;
    }

    public static String getAnalysisFromLLM(String prompt) throws Exception {
        Map<String, Object> requestBody = Map.of(
            "messages", List.of(
                Map.of("role", "system", "content", "You are a test automation expert."),
                Map.of("role", "user", "content", prompt)
            ),
            "temperature", 0.7
        );

        ObjectMapper mapper = new ObjectMapper();

        Response response = RestAssured
            .given()
                .header("Content-Type", "application/json")
                .header("api-key", AZURE_OPENAI_KEY)
                .body(mapper.writeValueAsString(requestBody))
            .when()
                .post(AZURE_OPENAI_ENDPOINT)
            .then()
                .statusCode(200)
                .extract().response();

        Map<String, Object> result = mapper.readValue(response.getBody().asString(), Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) result.get("choices");
        Map<String, String> message = (Map<String, String>) choices.get(0).get("message");

        return message.get("content");
    }
}
