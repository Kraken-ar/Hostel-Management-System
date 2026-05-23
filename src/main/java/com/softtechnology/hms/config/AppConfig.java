package com.softtechnology.hms.config;

import java.io.File;

public final class AppConfig {

    public static final String APP_NAME = "SoftTechnology Hotel Management System";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_COMPANY = "SoftTechnology";

    // Database
    public static final String DB_DIR = System.getProperty("user.home") + File.separator + ".softtechnology-hms";
    public static final String DB_NAME = "hms.db";
    public static final String DB_PATH = DB_DIR + File.separator + DB_NAME;
    public static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    // Formatting
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String DISPLAY_DATE_FORMAT = "MMM dd, yyyy";
    public static final String DISPLAY_DATETIME_FORMAT = "MMM dd, yyyy HH:mm";

    // Finance
    public static final double TAX_RATE = 0.10;
    public static final String CURRENCY_SYMBOL = "$";
    public static final String CURRENCY_CODE = "USD";

    // UI
    public static final int SIDEBAR_WIDTH = 220;
    public static final int DEFAULT_PAGE_SIZE = 50;

    // Session
    public static final int SESSION_TIMEOUT_MINUTES = 480;

    // Hotel defaults
    public static final String HOTEL_NAME = "Grand Horizon Hotel";
    public static final String HOTEL_ADDRESS = "123 Main Street, City, Country";
    public static final String HOTEL_PHONE = "+1 (555) 000-0000";
    public static final String HOTEL_EMAIL = "info@grandhorizon.com";

    private AppConfig() {}
}
