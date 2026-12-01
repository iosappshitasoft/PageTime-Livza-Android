package com.app.pagetime.zego.pkbattle;

import com.app.pagetime.utils.Constants;
import com.app.pagetime.zego.AppCenter;

/**
 * Same role as Chobi {@code ZEGOSDKKeyCenter} — AppID / AppSign for Express + ZIM.
 */
public final class ZEGOSDKKeyCenter {

    public static long appID = Constants.ZEGOCLOUD_APP_ID;
    /** Optional; Page Time primarily uses Token04 via server secret. */
    public static String appSign = AppCenter.appSign != null ? AppCenter.appSign : "";

    private ZEGOSDKKeyCenter() {
    }
}
