package com.automation.script.generator;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

public class LLMClientCodeGenerator {

    private final String endpointUrl;
    private final String apiKey;

    public LLMClientCodeGenerator(String endpointUrl, String apiKey) {
        this.endpointUrl = endpointUrl;
        this.apiKey = apiKey;
    }

    /**
     * Sends prompt text to the LLM API and returns generated text response.
     * Adjust JSON structure per your API contract.
     */
    public String generateFromPrompt(String prompt) {
        String requestBody = buildRequestBody(prompt);

        Response response = RestAssured.given()
            .header("Content-Type", "application/json")
            .header("api-key", apiKey)
            .body(requestBody)
            .post(endpointUrl);
//        System.out.println("Response is"+response.asString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("LLM API call failed: " + response.asString());
        }

        return extractGeneratedText(response.asString());
    }

    private String buildRequestBody(String prompt) {
        // Example for Chat Completion style request to Azure OpenAI GPT-3.5 Turbo
        JSONObject body = new JSONObject();
        JSONArray messages = new JSONArray();

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);

        messages.put(userMessage);

        body.put("messages", messages);
        body.put("max_tokens", 4000);
        body.put("temperature", 0.2);
        body.put("top_p", 1);
        body.put("frequency_penalty", 0);
        body.put("presence_penalty", 0);
        

        return body.toString();
    }

    private String extractGeneratedText(String jsonResponse) {
        JSONObject json = new JSONObject(jsonResponse);
        JSONArray choices = json.getJSONArray("choices");
        if (choices.length() > 0) {
            JSONObject firstChoice = choices.getJSONObject(0);
            JSONObject message = firstChoice.getJSONObject("message");
            
                      	    
            return message.getString("content").replaceAll("(?s)```java\\s*", "")  // remove ```java
            	    .replaceAll("```", "")              // remove closing ```
            	    .trim();
        }
        throw new RuntimeException("No generated content found in API response");
    }
}
