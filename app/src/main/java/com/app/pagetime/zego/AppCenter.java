package com.app.pagetime.zego;

import com.app.pagetime.utils.Constants;

/**
 * ZEGOCLOUD credentials hub (same role as Chobi AppCenter).
 * Values come from {@link Constants} so Page Time keeps a single config source.
 */
public final class AppCenter {

    public static long appID = Constants.ZEGOCLOUD_APP_ID;
    public static String appSign = "";
    public static String serverSecret = Constants.ZEGOCLOUD_SERVER_SECRET;
    public static String serverUrl = Constants.ZEGOCLOUD_SERVERURL;

    private AppCenter() {
    }
}
