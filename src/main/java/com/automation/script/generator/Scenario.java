package com.automation.script.generator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Scenario {
    private String type; // "Scenario" or "Scenario Outline"
    private String title;
    private List<String> steps;
    private List<Map<String, String>> examples; // Only for Scenario Outline

    // Add appropriate constructor, getters, setters
    public Scenario(String type, String title, List<String> steps, List<Map<String, String>> examples) {
        this.type = type;
        this.title = title;
        this.steps = steps;
        this.examples = examples;
    }

    public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public List<String> getSteps() {
		return steps;
	}

	public void setSteps(List<String> steps) {
		this.steps = steps;
	}

	public List<Map<String, String>> getExamples() {
		return examples;
	}

	public void setExamples(List<Map<String, String>> examples) {
		this.examples = examples;
	}

	public Scenario(String type, String title, List<String> steps) {
        this(type, title, steps, new ArrayList<>());
    }
}


