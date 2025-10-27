package com.ksb.config.reader;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PromptLoader {

    private static final String FILE_NAME = "prompts.properties";
    private static Properties properties = new Properties();

    static {
        try (InputStream input = PromptLoader.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (input == null) {
                throw new RuntimeException("Unable to find " + FILE_NAME);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Error loading properties file: " + FILE_NAME, e);
        }
    }

    public static String getPrompt(String key) {
        return properties.getProperty(key);
    }

    // Example usage
    public static void main(String[] args) {
        String TestCaseGenerationPrompt = PromptLoader.getPrompt("TestCaseGenerationPrompt");
        System.out.println("Prompt: " + TestCaseGenerationPrompt);
    }
}

