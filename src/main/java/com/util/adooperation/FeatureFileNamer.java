package com.util.adooperation;

public class FeatureFileNamer {

    public static String sanitizeTitle(String title) {
        // Remove special characters and limit length
    	
    	String transformed = title
    		    .toLowerCase()
    		    .replaceAll("[^a-z0-9\\s]", "")
    		    .replaceAll("\\s+", "_")
    		    .replaceAll("_+", "_");

    		return transformed.substring(0, Math.min(50, transformed.length()));
    }

    public static String generateFileName(String title) {
        String cleanTitle = sanitizeTitle(title);
//        String fileName = workItemId + "_" + cleanTitle + ".feature";
        String fileName = cleanTitle;
      
            return fileName;
        
    }
}

