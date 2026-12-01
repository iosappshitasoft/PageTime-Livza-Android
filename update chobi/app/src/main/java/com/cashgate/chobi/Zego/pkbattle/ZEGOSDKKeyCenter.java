package com.cashgate.chobi.Zego.pkbattle;

import android.content.Context;

import com.cashgate.chobi.BuildConfig;
//import com.cashgate.chobi.Security.SecurityUtils;
import com.cashgate.chobi.utils.ConfigUtils;

public class ZEGOSDKKeyCenter {
/*

    public static long appID = 1281278208;
    public static String appSign = "7968feb51f725137f745b294e4688e98267bd1c003b65f0ab371fcf093b84a1e";
*/

  /*  public static long appID = 993788054;
    public static String appSign = SecurityUtils.INSTANCE.zegoAppSign();*/

    public static long appID;
    public static String appSign;

    public static void init(Context context) {
        appID = ConfigUtils.getAppId(context);
        appSign = ConfigUtils.getAppSignin(context);
    }
}
