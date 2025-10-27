package com.ksb.config.reader;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class PropertyReader {
    private static final Properties mergedProperties = new Properties();

    static {
        // Load properties from config/ directory inside test/resources
//    	
//    	File file = new File("src/test/resources/config/ado.properties");
//    	System.out.println("📁 Exists: " + file.exists());
//    	System.out.println("📁 Absolute Path: " + file.getAbsolutePath());
        loadProperties("\\src\\test\\resources\\config\\ado.properties");
        loadProperties("\\src\\test\\resources\\config\\llm.properties");
        loadProperties("\\src\\test\\resources\\config\\ado.properties");
        loadProperties("\\src\\test\\resources\\config\\solution.properties");
    }

    private static void loadProperties(String filePath) {
    	try {
    	 FileInputStream input = new FileInputStream(
                 System.getProperty("user.dir") + filePath);
            if (input == null) {
                System.out.println("⚠ Could not find file: " + filePath);
                return;
            }
            Properties props = new Properties();
            props.load(input);
            mergedProperties.putAll(props);
        } catch (IOException e) {
            System.err.println("❌ Error reading file: " + filePath + " - " + e.getMessage());
        }
    }

    public static String get(String key) {
        return mergedProperties.getProperty(key);
    }
}

