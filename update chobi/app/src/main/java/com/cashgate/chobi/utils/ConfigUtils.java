package com.cashgate.chobi.utils;

import android.content.Context;
import android.util.Log;

import com.cashgate.chobi.R;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;import android.content.Context;
import android.util.Log;
import java.io.InputStream;
import java.util.Properties;

public class ConfigUtils {
    private static final String TAG = "ConfigUtils";
    private static Properties properties = new Properties();
    private static boolean isLoaded = false;

    // Load properties from res/raw/config.properties
    public static void loadProperties(Context context) {
        if (isLoaded) return; // Avoid loading multiple times

        try {
            InputStream inputStream = context.getResources().openRawResource(R.raw.config);
            properties.load(inputStream);
            inputStream.close();
            isLoaded = true;
        } catch (Exception e) {
            Log.e(TAG, "Error loading config.properties: " + e.getMessage());
            throw new RuntimeException("Failed to load config.properties");
        }
    }

    // Get APP_SIGNIN key
    public static String getAppSignin(Context context) {
        loadProperties(context); // Ensure properties are loaded
        String value = properties.getProperty("APP_SIGNIN");
        if (value == null || value.isEmpty()) {
            throw new RuntimeException("APP_SIGNIN is required");
        }
        return value;
    }

    // Get APP_ID key as integer
    public static int getAppId(Context context) {
        loadProperties(context); // Ensure properties are loaded
        String value = properties.getProperty("APP_ID");
        if (value == null || value.isEmpty()) {
            throw new RuntimeException("APP_ID is required");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("APP_ID must be a valid integer");
        }
    }
}
