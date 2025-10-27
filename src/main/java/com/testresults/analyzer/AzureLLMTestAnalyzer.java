package com.testresults.analyzer;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class AzureLLMTestAnalyzer {

    private static final String TESTNG_RESULTS_PATH = "target/surefire-reports/testng-results.xml";
    private static final String AZURE_OPENAI_ENDPOINT = "https://kssmartmail-9381-resource.cognitiveservices.azure.com/openai/deployments/gpt-35-turbo/chat/completions?api-version=2025-01-01-preview";
    private static final String AZURE_OPENAI_KEY = "";

    public static void main(String[] args) throws Exception {
        Map<String, Object> testSummary = parseTestngResults(TESTNG_RESULTS_PATH);
        String prompt = "Analyze this test automation summary and give insights:\n" + new ObjectMapper().writeValueAsString(testSummary);
        String analysis = getAnalysisFromLLM(prompt);

        System.out.println("=== AI Analysis ===");
        System.out.println(analysis);
    }

    public static Map<String, Object> parseTestngResults(String filePath) throws Exception {
        Map<String, Object> summary = new HashMap<>();
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(filePath));

        Element root = doc.getDocumentElement();
        summary.put("total", root.getAttribute("total"));
        summary.put("passed", root.getAttribute("passed"));
        summary.put("failed", root.getAttribute("failed"));
        summary.put("skipped", root.getAttribute("skipped"));

        List<Map<String, String>> failures = new ArrayList<>();
        NodeList testMethods = doc.getElementsByTagName("test-method");
        for (int i = 0; i < testMethods.getLength(); i++) {
            Element method = (Element) testMethods.item(i);
            if ("FAIL".equals(method.getAttribute("status"))) {
                Map<String, String> failure = new HashMap<>();
                failure.put("name", method.getAttribute("name"));
                failure.put("duration", method.getAttribute("duration-ms") + "ms");
                failure.put("class", ((Element) method.getParentNode()).getAttribute("name"));
                failures.add(failure);
            }
        }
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
