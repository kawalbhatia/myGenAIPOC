package com.ksb.util;

import java.util.Scanner;

public class ScannerProvider {
    private static final Scanner SCANNER = null;

    private ScannerProvider() {} // prevent instantiation

    public static Scanner getScanner() {
    	if(SCANNER!=null) {
    		return SCANNER;
    	}else {
    		return new Scanner(System.in);
    	}
        
    }
}

