package com.cashgate.chobi.utils;


import com.cashgate.chobi.model.AppDefaultResponse;
import com.cashgate.chobi.model.FilterGems;
import com.cashgate.chobi.model.FilterOptions;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.Gift;
import com.cashgate.chobi.model.GiftsDetails;
import com.cashgate.chobi.model.MembershipPackages;
import com.cashgate.chobi.model.PrimeDetails;
import com.cashgate.chobi.model.Report;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminData {
    public static final String TAG = AdminData.class.getSimpleName();
    public static String aws_pinpoint_status = "";
    public static int LIVE_ALLOW_COUNT = 500;
    public static Long freeGems = 0L;
    public static List<Report> reportList = new ArrayList<>();
    public static List<Report> userReportList = new ArrayList<>();
    public static List<Report> livestream_reports = new ArrayList<>();
    public static PrimeDetails primeDetails = new PrimeDetails();
    public static GiftsDetails giftsDetails = new GiftsDetails();
    public static List<Gift> giftList = new ArrayList<>();
    public static List<Gift> live_giftList = new ArrayList<>();
    public static List<String> locationList = new ArrayList<>();
    public static List<String> fiftyPlus_colors = new ArrayList<>();
    public static List<MembershipPackages> membershipList = new ArrayList<>();
    public static String contactEmail = "";
    public static FilterGems filterGems = new FilterGems();
    public static FilterOptions filterOptions = new FilterOptions();
    public static String showAds = "1";
    public static String max_sound_duration = "60";
    public static String is_livestream="1";
    public static String is_wallet="1";
    public static int max_video_duration = 60;

    public static int two_x_duration = 0;
    public static int three_x_duration = 0;
    public static int two_x_duration_gapseconds = 0;
    public static int three_x_duration_gapseconds = 0;

    public static int profile_name_update_day_limit = 15;
    public static int last_gifted_date_limit = 30;

    public static List<Map<String,String>> battle_durations=new ArrayList<>();
    public static Long inviteCredits;
    public static String welcomeMessage = "";
    public static String showVideoAd = "1";
    public static Double animation_time = 2.50;
    public static String paypalConnectUrl = "";


    public static String api_key = "";
    public static String showMoneyConversion = "0";
    public static String minimumCashValue = "0";
    public static String minimum_cash_withdraw_amount = "0";
    public static long videoAdsDuration = 5;
    public static List<String> audioCategory = new ArrayList<>();
    public static String postAuthorizeMessage = "";
    public static boolean galleryUpload = false;
    public static boolean downloadVideo = false;
    public static boolean uploadSound = false;

    public static String withDrawl = "manual";

    public static String mediaURL = "https://d309eu4wskznyx.cloudfront.net/";
    public static String mediaURLHost = "https://d36kcz44cqmsz1.cloudfront.net/img/accounts/";

    /*dev : https://chobilive.s3.me-central-1.amazonaws.com/
    stage :  https://chobiliveprod.s3.me-central-1.amazonaws.com/
    production : https://d309eu4wskznyx.cloudfront.net/*/

    public static AppDefaultResponse.StreamConnectionInfo streamDetails = null;

    public static void resetData() {
        freeGems = 0L;
        giftList = new ArrayList<>();
        live_giftList = new ArrayList<>();
        giftsDetails = new GiftsDetails();
        primeDetails = new PrimeDetails();
        reportList = new ArrayList<>();
        /*Add first item as Select all location filter*/
        locationList = new ArrayList<>();
        membershipList = new ArrayList<>();
        battle_durations = new ArrayList<>();
        filterGems = new FilterGems();
        filterOptions = new FilterOptions();
        showAds = "1";
        showVideoAd = "1";
        inviteCredits = 0L;
        showMoneyConversion = "0";
        videoAdsDuration = 5;
        audioCategory = new ArrayList<>();
        postAuthorizeMessage = "";
        galleryUpload = false;
        downloadVideo = false;
        uploadSound = false;
        streamDetails = null;
        two_x_duration = 0;
        three_x_duration = 0;
        two_x_duration_gapseconds = 0;
        three_x_duration_gapseconds = 0;
        paypalConnectUrl = "";
        minimumCashValue = "";
        minimum_cash_withdraw_amount = "";
        withDrawl = "manual";
        is_wallet="0";
        is_livestream="0";
        aws_pinpoint_status = "";
    }

    public static boolean isAdEnabled() {
        boolean isAdEnabled = true;
        if (showAds.equals("1")) {
            if (GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                isAdEnabled = false;
            }
        } else {
            isAdEnabled = false;
        }
        return isAdEnabled;
    }
}
