package com.example.lab6_20221957.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private static final SimpleDateFormat MONTH_FORMAT = new SimpleDateFormat("MMMM yyyy", new Locale("es", "ES"));
    private static final SimpleDateFormat MONTH_SHORT_FORMAT = new SimpleDateFormat("MMM", new Locale("es", "ES"));
    
    public static String formatDate(Date date) {
        if (date == null) return "";
        return DATE_FORMAT.format(date);
    }
    
    public static String formatMonth(Date date) {
        if (date == null) return "";
        return MONTH_FORMAT.format(date);
    }
    
    public static String formatMonthShort(Date date) {
        if (date == null) return "";
        String month = MONTH_SHORT_FORMAT.format(date);
        return month.substring(0, 1).toUpperCase() + month.substring(1);
    }
    
    public static int getMonth(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM", Locale.getDefault());
        return Integer.parseInt(sdf.format(date));
    }
    
    public static int getYear(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy", Locale.getDefault());
        return Integer.parseInt(sdf.format(date));
    }
}

