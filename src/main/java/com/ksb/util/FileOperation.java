package com.ksb.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FileOperation {
	
	 public static void writeToFile(String path, String content) {
	        try (FileWriter writer = new FileWriter(new File(path))) {
	            writer.write(content);
	            writer.flush();
	            System.out.println("✅ Feature file saved to: " + path);
	        } catch (IOException e) {
	            System.err.println("❌ Error writing to file: " + e.getMessage());
	        }
	    }

}
