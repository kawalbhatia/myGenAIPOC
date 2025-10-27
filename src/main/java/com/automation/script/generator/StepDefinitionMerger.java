package com.automation.script.generator;

import java.util.*;


public class StepDefinitionMerger {
    private final Set<String> importLines = new TreeSet<>();
    private final Set<String> methodSignatures = new HashSet<>();
    private final StringBuilder methodBodies = new StringBuilder();

    private boolean usesDriver = false;

    public void addLLMGeneratedScenario(String llmResponse) {
        String cleaned = llmResponse
                .replaceAll("(?s)```java\\s*", "")
                .replaceAll("```", "")
                .trim();

        // Extract import lines
        String[] lines = cleaned.split("\\r?\\n");
        for (String line : lines) {
            if (line.startsWith("import ")) {
                importLines.add(line.trim());
            }
        }

        // Remove import lines and class wrappers
        List<String> contentLines = new ArrayList<>();
        boolean insideClass = false;
        int braceBalance = 0;

        for (String line : lines) {
            line = line.trim();

            // Skip import lines
            if (line.startsWith("import ")) continue;

            // Detect class start
            if (line.matches("public\\s+class\\s+\\w+\\s*\\{?")) {
                insideClass = true;
                braceBalance = line.contains("{") ? 1 : 0;
                continue;
            }

            if (insideClass) {
                // Track braces to find class end
                braceBalance += countOccurrences(line, '{') - countOccurrences(line, '}');

                if (braceBalance <= 0) {
                    insideClass = false;
                    continue;
                }

                contentLines.add(line);
            } else {
                contentLines.add(line);
            }
        }

        // Now contentLines only have methods (and fields) without class wrappers
        String methodSection = String.join("\n", contentLines).trim();
        String[] methodBlocks = methodSection.split("(?=\\s*@(?:Given|When|Then|And|But|After|Before))");

        for (String method : methodBlocks) {
            String trimmed = method.trim();

            // Skip @Before and @After methods
            if (trimmed.startsWith("@Before") || trimmed.startsWith("@After")) {
                continue;
            }

            if (trimmed.contains("driver")) {
                usesDriver = true;
            }

            String signature = extractMethodSignature(method);
            if (!signature.isEmpty() && methodSignatures.add(signature)) {
                methodBodies.append("\n").append(trimmed).append("\n");
            }
        }
    }

    private int countOccurrences(String str, char ch) {
        int count = 0;
        for (char c : str.toCharArray()) {
            if (c == ch) count++;
        }
        return count;
    }

    private String extractMethodSignature(String methodBlock) {
        String[] lines = methodBlock.split("\\r?\\n");
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("public") || line.startsWith("private") || line.startsWith("protected")) {
                return line.replaceAll("\\s*\\{.*", "");
            }
        }
        return "";
    }

    public String getMergedText(String className) {
        StringBuilder merged = new StringBuilder();
        merged.append("package stepdefinitions;\n\n");

        for (String imp : importLines) {
            merged.append(imp).append("\n");
        }

        // Add WebDriver import if driver is used
        if (usesDriver) {
            merged.append("import org.openqa.selenium.WebDriver;\n");
        }

        merged.append("\npublic class ").append(className).append(" {\n");

        if (usesDriver) {
            merged.append("    WebDriver driver;\n\n");
        }

        merged.append(methodBodies);
        merged.append("}\n");

        return merged.toString();
    }
}


