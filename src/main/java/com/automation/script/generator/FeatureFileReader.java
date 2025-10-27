package com.automation.script.generator;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FeatureFileReader {

    /**
     * Reads feature file and returns List of Scenario objects.
     */
    public List<Scenario> readScenarios(String featureFilePath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(featureFilePath)));
        return parseScenarios(content);
    }

    /**
     * Parse feature text into Scenario objects
     */
    private List<Scenario> parseScenarios(String featureText) {
        List<Scenario> scenarios = new ArrayList<>();

        // Only keep everything after the first real "Scenario:"
        int firstScenarioIndex = featureText.indexOf("Scenario:");
        if (firstScenarioIndex == -1) {
            firstScenarioIndex = featureText.indexOf("Scenario Outline:");
        }

        if (firstScenarioIndex == -1) return scenarios;

        featureText = featureText.substring(firstScenarioIndex);

        // Split scenarios correctly
        String[] parts = featureText.split("(?m)(?=^\\s*Scenario(?: Outline)?:\\s)");
//        System.out.println("Number of parts are:" + parts.length);

        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;

            String[] lines = trimmed.split("\\r?\\n");
            if (lines.length == 0) continue;

            String headerLine = lines[0].trim();
            String type = headerLine.startsWith("Scenario Outline:") ? "Scenario Outline" : "Scenario";
            String title = headerLine.replaceFirst("Scenario(?: Outline)?:", "").trim();

            List<String> steps = new ArrayList<>();
            List<Map<String, String>> examples = new ArrayList<>();

            boolean inExamples = false;
            List<String> headers = new ArrayList<>();

            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                if (line.equalsIgnoreCase("Examples:")) {
                    inExamples = true;
                    continue;
                }

                if (!inExamples && line.matches("^(Given|When|Then|And|But)\\b.*")) {
                    steps.add(line);
                } else if (inExamples) {
                    if (line.startsWith("|")) {
                        String[] cells = line.split("\\|");
                        List<String> values = new ArrayList<>();
                        for (String cell : cells) {
                            String value = cell.trim();
                            if (!value.isEmpty()) values.add(value);
                        }

                        if (headers.isEmpty()) {
                            headers = values;
                        } else {
                            Map<String, String> exampleRow = new LinkedHashMap<>();
                            for (int j = 0; j < headers.size() && j < values.size(); j++) {
                                exampleRow.put(headers.get(j), values.get(j));
                            }
                            examples.add(exampleRow);
                        }
                    }
                }
            }

            scenarios.add(new Scenario(type, title, steps, examples));
        }

        return scenarios;
    }


}
