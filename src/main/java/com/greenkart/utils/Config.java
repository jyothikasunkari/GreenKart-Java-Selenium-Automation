package com.greenkart.utils;

/** Central place for runtime configuration (override with -Dkey=value). */
public final class Config {
    private Config() { }

    public static final String BASE_URL =
            System.getProperty("baseUrl", "https://rahulshettyacademy.com/seleniumPractise/#/");
    public static final boolean HEADLESS =
            Boolean.parseBoolean(System.getProperty("headless", "true"));
    public static final int TIMEOUT_SECONDS =
            Integer.parseInt(System.getProperty("timeout", "10"));
}
