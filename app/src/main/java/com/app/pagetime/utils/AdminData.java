package com.app.pagetime.utils;


import com.app.pagetime.model.AppDefaultResponse;
import com.app.pagetime.model.FilterGems;
import com.app.pagetime.model.FilterOptions;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.Gift;
import com.app.pagetime.model.GiftsDetails;
import com.app.pagetime.model.MembershipPackages;
import com.app.pagetime.model.PrimeDetails;
import com.app.pagetime.model.Report;

import java.util.ArrayList;
import java.util.List;

public class AdminData {
    public static final String TAG = AdminData.class.getSimpleName();
    public static Long freeGems = 0L;
    public static List<Report> reportList = new ArrayList<>();
    public static PrimeDetails primeDetails = new PrimeDetails();
    public static GiftsDetails giftsDetails = new GiftsDetails();
    public static List<Gift> giftList = new ArrayList<>();
    public static List<String> locationList = new ArrayList<>();
    public static List<MembershipPackages> membershipList = new ArrayList<>();
    public static String contactEmail = "";
    public static FilterGems filterGems = new FilterGems();
    public static FilterOptions filterOptions = new FilterOptions();
    public static String showAds = "1";
    public static Long inviteCredits;
    public static String googleAdsId = "";
    public static String welcomeMessage = "";
    public static String showVideoAd = "1";
    public static String showMoneyConversion = "0";
    public static String videoAdsClient = "";
    public static long videoAdsDuration = 5;
    public static long videoCallsGems = 0;
    public static AppDefaultResponse.StreamConnectionInfo streamDetails = null;

    public static String conversiongems=null;
    public static String conversioncash=null;


    public static void applyLocations(String selectAllLabel, List<String> locations) {
        locationList = new ArrayList<>();
        locationList.add(selectAllLabel);
        if (locations != null) {
            locationList.addAll(locations);
        }
    }

    public static void applyFilterConfig(FilterGems gems, FilterOptions options) {
        if (gems != null) {
            filterGems = gems;
        }
        if (options != null) {
            filterOptions = options;
        }
    }

    public static boolean hasLocationFilterData() {
        return locationList != null && locationList.size() > 1;
    }

    public static void resetData() {
        freeGems = 0L;
        giftList = new ArrayList<>();
        giftsDetails = new GiftsDetails();
        primeDetails = new PrimeDetails();
        reportList = new ArrayList<>();
        /*Add first item as Select all location filter*/
        locationList = new ArrayList<>();
        membershipList = new ArrayList<>();
        filterGems = new FilterGems();
        filterOptions = new FilterOptions();
        showAds = "1";
        showVideoAd = "1";
        inviteCredits = 0L;
        googleAdsId = null;
        showMoneyConversion = "0";
        videoAdsClient = "";
        videoAdsDuration = 5;
        videoCallsGems = 0;
        streamDetails = null;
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
