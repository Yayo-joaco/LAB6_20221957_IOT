package com.example.lab6_20221957.utils;

import android.text.TextUtils;
import android.util.Patterns;

public class ValidationUtils {
    
    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }
    
    public static boolean isValidLicensePlate(String plate) {
        // Formato típico de placa peruana: ABC-123 o ABC-1234
        return !TextUtils.isEmpty(plate) && plate.matches("^[A-Z]{3}-\\d{3,4}$");
    }
    
    public static boolean isValidYear(int year) {
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        return year >= 1900 && year <= currentYear + 1;
    }
    
    public static String generateRandomId(int length) {
        String chars = "0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }
}

