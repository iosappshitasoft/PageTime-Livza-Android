package com.cashgate.chobi.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ProfileRequest {

    @SerializedName("user_id")
    private String userId;
    @SerializedName("name")
    private String name;
    @SerializedName("call_type")
    private String callType;
    @SerializedName("paypal_id")
    private String payPalId;
    @SerializedName("profile_id")
    private String profileId;

    @SerializedName("stream_name")
    private String stream_name;

    @SerializedName("lang")
    private String lang;

    @SerializedName("privacy_age")
    private String privacyAge;
    @SerializedName("privacy_contactme")
    private String privacyContactMe;
    @SerializedName("show_notification")
    private String showNotification;
    @SerializedName("chat_notification")
    private String chatNotification;
    @SerializedName("follow_notification")
    private String followNotification;
    @SerializedName("interest_notification")
    private String interestNotification;
    @SerializedName("bio")
    private String bio;

    @SerializedName("user_name")
    private String user_name;

    @SerializedName("message_privacy")
    private String message_privacy;

    @SerializedName("comment_privacy")
    private String comment_privacy;

    @SerializedName("phoneNumber")
    private String phoneNumber;

    @SerializedName("user_email")
    private String user_email;

    @SerializedName("hide_my_ranking")
    private String  hide_my_ranking;

    @SerializedName("user_name_updated_on")
    private String  user_name_updated_on;
    @SerializedName("insta_id")
    private String insta_id;

    @SerializedName("facebook_id")
    private String facebook_id;


    @SerializedName("hide_my_level")
    private String hide_my_level;

    @SerializedName("allow_livestream")
    private String allow_livestream;

    @SerializedName("hide_my_ranking_hour")
     private String hide_my_ranking_hour;

    @SerializedName("hide_my_ranking_week")
    private String hide_my_ranking_week;

    @SerializedName("hide_my_ranking_month")
    private String hide_my_ranking_month;

    @SerializedName("hide_my_ranking_daily")
    private String hide_my_ranking_daily;

    @SerializedName("time_zone")
    private String time_zone;

    @SerializedName("hide_leaderboard_hourly")
    private String hide_leaderboard_hourly;

    @SerializedName("hide_leaderboard_weekly")
    private String hide_leaderboard_weekly;

    @SerializedName("hide_leaderboard_monthly")
    private String hide_leaderboard_monthly;

    @SerializedName("bank_account_title")
    private String account_no;

    @SerializedName("iban_no")
    private String iban_no;

    @SerializedName("bank_name")
    private String bank_name;
    @SerializedName("bio_link")
    private String bioLink;
    @SerializedName("snapchat_id")
    private String snapchatLink;
    @SerializedName("isprofilemoderator")
    @Expose
    public String isprofilemoderator;
    @SerializedName("isusermoderator")
    @Expose
    public String isusermoderator;

    public String getIskickout() {
        return iskickout;
    }

    public void setIskickout(String iskickout) {
        this.iskickout = iskickout;
    }

    @SerializedName("iskickout")
    @Expose
    public String iskickout;

    public String getIsusermoderator() {
        return isusermoderator;
    }

    public void setIsusermoderator(String isusermoderator) {
        this.isusermoderator = isusermoderator;
    }

    public String getIsprofilemoderator() {
        return isprofilemoderator;
    }

    public void setIsprofilemoderator(String isprofilemoderator) {
        this.isprofilemoderator = isprofilemoderator;
    }
    @SerializedName("hide_leaderboard_daily")
    @Expose
    private String hide_leaderboard_daily;

    @SerializedName("binance_address")
    private String binance_address;

    public String getBank_address() {
        return bank_address;
    }

    public void setBank_address(String bank_address) {
        this.bank_address = bank_address;
    }

    @SerializedName("bank_address")
    private String bank_address;

    public String getBioLink() {
        return bioLink;
    }

    public void setBioLink(String bioLink) {
        this.bioLink = bioLink;
    }

    public String getSnapchatLink() {
        return snapchatLink;
    }

    public void setSnapchatLink(String snapchatLink) {
        this.snapchatLink = snapchatLink;
    }

    public String getBinance_address() {
        return binance_address;
    }

    public String getHide_leaderboard_daily() {
        return hide_leaderboard_daily;
    }

    public void setHide_leaderboard_daily(String hide_leaderboard_daily) {
        this.hide_leaderboard_daily = hide_leaderboard_daily;
    }

    public void setBinance_address(String binance_address) {
        this.binance_address = binance_address;
    }

    public String getUser_email() {
        return user_email;
    }

    public void setUser_email(String user_email) {
        this.user_email = user_email;
    }

    public String getHide_my_ranking() {
        return hide_my_ranking;
    }

    public String getAccount_no() {
        return account_no;
    }

    public void setAccount_no(String account_no) {
        this.account_no = account_no;
    }

    public String getIban_no() {
        return iban_no;
    }

    public void setIban_no(String iban_no) {
        this.iban_no = iban_no;
    }

    public String getBank_name() {
        return bank_name;
    }

    public void setBank_name(String bank_name) {
        this.bank_name = bank_name;
    }

    public String getStream_name() {
        return stream_name;
    }

    public void setStream_name(String stream_name) {
        this.stream_name = stream_name;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String getHide_leaderboard_hourly() {
        return hide_leaderboard_hourly;
    }

    public void setHide_leaderboard_hourly(String hide_leaderboard_hourly) {
        this.hide_leaderboard_hourly = hide_leaderboard_hourly;
    }

    public String getHide_leaderboard_weekly() {
        return hide_leaderboard_weekly;
    }

    public void setHide_leaderboard_weekly(String hide_leaderboard_weekly) {
        this.hide_leaderboard_weekly = hide_leaderboard_weekly;
    }

    public String getHide_leaderboard_monthly() {
        return hide_leaderboard_monthly;
    }

    public void setHide_leaderboard_monthly(String hide_leaderboard_monthly) {
        this.hide_leaderboard_monthly = hide_leaderboard_monthly;
    }
    public String getTime_zone() {
        return time_zone;
    }

    public void setTime_zone(String time_zone) {
        this.time_zone = time_zone;
    }

    public String getAllow_livestream() {
        return allow_livestream;
    }

    public void setAllow_livestream(String allow_livestream) {
        this.allow_livestream = allow_livestream;
    }

    public String getHide_my_ranking_hour() {
        return hide_my_ranking_hour;
    }

    public void setHide_my_ranking_hour(String hide_my_ranking_hour) {
        this.hide_my_ranking_hour = hide_my_ranking_hour;
    }

    public String getHide_my_ranking_week() {
        return hide_my_ranking_week;
    }

    public void setHide_my_ranking_week(String hide_my_ranking_week) {
        this.hide_my_ranking_week = hide_my_ranking_week;
    }

    public String getHide_my_ranking_month() {
        return hide_my_ranking_month;
    }

    public void setHide_my_ranking_month(String hide_my_ranking_month) {
        this.hide_my_ranking_month = hide_my_ranking_month;
    }


    public String getHide_my_ranking_daily() {
        return hide_my_ranking_daily;
    }

    public void setHide_my_ranking_daily(String hide_my_ranking_daily) {
        this.hide_my_ranking_daily = hide_my_ranking_daily;
    }

    public String getHide_my_level() {
        return hide_my_level;
    }

    public void setHide_my_level(String hide_my_level) {
        this.hide_my_level = hide_my_level;
    }
    public String getInsta_id() {
        return insta_id;
    }

    public void setInsta_id(String insta_id) {
        this.insta_id = insta_id;
    }

    public String getFacebook_id() {
        return facebook_id;
    }

    public void setFacebook_id(String facebook_id) {
        this.facebook_id = facebook_id;
    }

    public String getUser_name_updated_on() {
        return user_name_updated_on;
    }

    public void setUser_name_updated_on(String user_name_updated_on) {
        this.user_name_updated_on = user_name_updated_on;
    }

    public String isHide_my_ranking() {
        return hide_my_ranking;
    }

    public void setHide_my_ranking(String hide_my_ranking) {
        this.hide_my_ranking = hide_my_ranking;
    }

    public String getEmail() {
        return user_email;
    }

    public void setEmail(String user_email) {
        this.user_email = user_email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getComment_privacy() {
        return comment_privacy;
    }

    public void setComment_privacy(String comment_privacy) {
        this.comment_privacy = comment_privacy;
    }

    public String getMessage_privacy() {
        return message_privacy;
    }

    public void setMessage_privacy(String message_privacy) {
        this.message_privacy = message_privacy;
    }

    @SerializedName("message_privacy")


    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPayPalId() {
        return payPalId;
    }

    public void setPayPalId(String payPalId) {
        this.payPalId = payPalId;
    }

    public String getProfileId() {
        return profileId;
    }

    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }

    public String getPrivacyAge() {
        return privacyAge;
    }

    public void setPrivacyAge(String privacyAge) {
        this.privacyAge = privacyAge;
    }

    public String getPrivacyContactMe() {
        return privacyContactMe;
    }

    public void setPrivacyContactMe(String privacyContactMe) {
        this.privacyContactMe = privacyContactMe;
    }

    public String getShowNotification() {
        return showNotification;
    }

    public void setShowNotification(String showNotification) {
        this.showNotification = showNotification;
    }

    public String getChatNotification() {
        return chatNotification;
    }

    public void setChatNotification(String chatNotification) {
        this.chatNotification = chatNotification;
    }

    public String getFollowNotification() {
        return followNotification;
    }

    public void setFollowNotification(String followNotification) {
        this.followNotification = followNotification;
    }

    public String getCallType() {
        return callType;
    }

    public void setCallType(String callType) {
        this.callType = callType;
    }


    public String getInterestNotification() {
        return interestNotification;
    }

    public void setInterestNotification(String interestNotification) {
        this.interestNotification = interestNotification;
    }
}
