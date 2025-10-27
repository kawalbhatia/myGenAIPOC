package com.ksb.util;

public class TextUtils {

    // Utility method to clean HTML tags
    public static String stripHtmlTags(String input) {
        if (input == null) return "";
        return input.replaceAll("(?i)<br\\s*/?>", "\n")
                    .replaceAll("(?i)</?(p|div|span)>", "\n")
                    .replaceAll("<[^>]+>", "")
                    .replaceAll("&nbsp;", " ")
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\r", "")
                    .replace("\n", "\\n")
                    .trim();
    }

    // You can add more utility methods here
}
