package com.ksb.TestCaseGenerator;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;

import com.ksb.config.reader.PropertyReader;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class TestCaseGeneratorLLMModel {
	
	public static String callLLMToGenerateTestCases(String tcGenerationPrompt,String userStory,String updatePrompt) {
		
		String API_KEY=PropertyReader.get("llm.api.key");
		String API_URL=PropertyReader.get("llm.api.url");

        String fullPrompt = tcGenerationPrompt + " " + updatePrompt;

        String payload = "{\n" +
                "  \"messages\": [\n" +
                "    {\"role\": \"system\", \"content\": \"" + fullPrompt + "\"},\n" +
                "    {\"role\": \"user\", \"content\": \"user story: " + userStory.replace("\"", "\\\"") + "\"}\n" +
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
                .post(API_URL);

        if (response.getStatusCode() != 200) {
            throw new RuntimeException("❌ LLM Error: " + response.asPrettyString());
        }

        JSONObject json = new JSONObject(response.getBody().asString());
        String content = json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");

        return extractGherkinFromBlock(content);
    }
	private static String extractGherkinFromBlock(String content) {
        Matcher matcher = Pattern.compile("```gherkin\\s*(.*?)\\s*```", Pattern.DOTALL).matcher(content);
        return matcher.find() ? matcher.group(1).trim() : content.trim();
    }
	
	public static void main(String[] args) {
		
		callLLMToGenerateTestCases("hello","bye","ieeihd");
		
	}

}
