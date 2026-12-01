
package com.cashgate.chobi.model;

import androidx.annotation.Nullable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class ProfileResponse implements Serializable {


    public String getMin_max_withdraw() {
        return min_max_withdraw;
    }

    public void setMin_max_withdraw(String min_max_withdraw) {
        this.min_max_withdraw = min_max_withdraw;
    }

    public String getWithdraw_72hr() {
        return withdraw_72hr;
    }

    public void setWithdraw_72hr(String withdraw_72hr) {
        this.withdraw_72hr = withdraw_72hr;
    }

    @SerializedName("text_color")
    @Expose
    private String text_color;

    @SerializedName("available_cash")
    @Expose
    private double available_cash;
    @SerializedName("min_max_withdraw")
    @Expose
    private String min_max_withdraw;
    @SerializedName("is_curent_viewer")
    @Expose
    private String is_curent_viewer;


    public String getIs_curent_viewer() {
        return is_curent_viewer;
    }

    public void setIs_curent_viewer(String is_curent_viewer) {
        this.is_curent_viewer = is_curent_viewer;
    }

    public double getLockin_cash() {
        return lockin_cash;
    }

    public void setLockin_cash(double lockin_cash) {
        this.lockin_cash = lockin_cash;
    }

    public double getAvailable_cash() {
        return available_cash;
    }

    public void setAvailable_cash(double available_cash) {
        this.available_cash = available_cash;
    }

    public String getBank_address() {
        return bank_address;
    }

    public void setBank_address(String bank_address) {
        this.bank_address = bank_address;
    }

    @SerializedName("bank_address")
    private String bank_address;
    @SerializedName("lockin_cash")
    @Expose
    private double lockin_cash;
    @SerializedName("withdraw_72hr")
    @Expose
    private String withdraw_72hr;
    @SerializedName("gem_restrict")
    @Expose
    private Integer gem_restrict;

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

    @SerializedName("game_earnings")
    @Expose
    public Double game_earnings;

    public Double getGame_earnings() {
        return game_earnings;
    }

    public void setGame_earnings(Double game_earnings) {
        this.game_earnings = game_earnings;
    }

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

    public Integer getGem_restrict() {
        return gem_restrict;
    }

    public void setGem_restrict(Integer gem_restrict) {
        this.gem_restrict = gem_restrict;
    }

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("blocked_by_me")
    @Expose
    private String blockedByMe;
    @SerializedName("blocked_me")
    @Expose
    private String blockedMe;
    @SerializedName("user_id")
    @Expose
    private String userId;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("user_name")
    @Expose
    private String userName;
    @SerializedName("age")
    @Expose
    private Integer age;
    @SerializedName("dob")
    @Expose
    private String dob;

    @SerializedName("gender")
    @Expose
    private String gender;
    @SerializedName("user_image")
    @Expose
    private String userImage;
    @SerializedName("paypal_id")
    @Expose
    private String paypalId;
    @SerializedName("followers")
    @Expose
    private Integer followers;
    @SerializedName("followings")
    @Expose
    private Integer followings;
    @SerializedName("follow")
    @Expose
    private String follow;
    @SerializedName("available_gems")
    @Expose
    private String availableGems;
    @SerializedName("videos_count")
    @Expose
    private Integer videosCount;
    @SerializedName("available_gifts")
    @Expose
    private Integer availableGifts;
    @SerializedName("gift_earnings")
    @Expose
    private Double giftEarnings;
    @SerializedName("premium_member")
    @Expose
    private String premiumMember;
    @SerializedName("premium_expiry_date")
    @Expose
    private String premiumExpiryDate;
    @SerializedName("show_notification")
    @Expose
    private Boolean showNotification;
    @SerializedName("chat_notification")
    @Expose
    private Boolean chatNotification;
    @SerializedName("created_at")
    @Expose
    private String createdAt;
    @SerializedName("coinexchange_cashamount")
    @Expose
    private double coinexchange_cashamount;
    @SerializedName("exchange_coin_count")
    @Expose
    private String coin_count_for_exchange;
    @SerializedName("follow_notification")
    @Expose
    private Boolean followNotification;

    @SerializedName("is_crown")
    @Expose
    private Boolean is_crown;

    @SerializedName("crown_url")
    @Expose
    private String is_crown_url;

    public String getIs_crown_url() {
        return is_crown_url;
    }

    public void setIs_crown_url(String is_crown_url) {
        this.is_crown_url = is_crown_url;
    }

    @SerializedName("referal_link")
    @Expose
    private String referalLink;
    @SerializedName("bio")
    @Expose
    private String bio;
    @SerializedName("likes")
    @Expose
    private Integer likes;
    @SerializedName("interest_name")
    @Expose
    private String interestList;
    @SerializedName("comment_privacy")
    @Expose
    private String commentPrivacy;
    @SerializedName("message_privacy")
    @Expose
    private String messagePrivacy;
    @SerializedName("is_user_can_message")
    @Expose
    private Boolean isUserCanMessage;

    @SerializedName("money_price_value")
    @Expose
    private double moneyPriceValue;

    @SerializedName("deleted_status")
    @Expose
    private String deleted_status;

    @SerializedName("activate_status")
    @Expose
    private String activate_status;


    @SerializedName("isreport")
    @Expose
    private Boolean isReport;

    @SerializedName("money_currency_symbol")
    @Expose
    private String moneyCurrencySymbol;

    @SerializedName("idDocumentFilename")
    @Expose
    private String idDocumentFilename;

    @SerializedName("isPhoneVerified")
    @Expose
    private boolean isPhoneVerified;

    @SerializedName("isEmailVerified")
    @Expose
    private boolean isEmailVerified;

    @SerializedName("isPhotoVerified")
    @Expose
    private boolean isPhotoVerified;

    @SerializedName("isIDVerified")
    @Expose
    private boolean isIDVerified;

    @SerializedName("isProfileVerified")
    @Expose
    private boolean isProfileVerified;
    @SerializedName("verified_user")
    @Expose
    private String verified_user;

    @SerializedName("phoneNumber")
    @Expose
    private String phoneNumber;

    @SerializedName("debited_amount_for_24hr")
    @Expose
    private double debited_amount_for_24hr;

    @SerializedName("pk_gift_earnings_amount")
    @Expose
    private String pk_remaining_gift_earnings;

    @SerializedName("maximum_withdraw_amount_per_24hr")
    @Expose
    private String maximum_withdraw_amount_per_24hr;

    @SerializedName("phonenumbermessage")
    @Expose
    private String phonenumbermessage;

    @SerializedName("acct_mailid")
    @Expose
    private String acct_mailid;

    @SerializedName("coin_purchase_count")
    @Expose
    private int coin_purchase_count;

    @SerializedName("hide_my_ranking")
    private String hide_my_ranking;

    @SerializedName("user_name_updated_on")
    private String user_name_updated_on;
    @SerializedName("insta_id")
    private String insta_id;

    @SerializedName("facebook_id")
    private String facebook_id;


    /*@SerializedName("level_limit")
    private int level_limit;*/
    @SerializedName("level_limit")
    private Long level_limit;
  /*  @SerializedName("level_goal")
    private int level_goal;*/

    @SerializedName("level_goal")
    @Expose
    private Long level_goal;

    @SerializedName("level")
    private int level;

    @SerializedName("previous_crown_rank")
    private String previous_crown_rank;

    @SerializedName("current_crown_rank")
    private String current_crown_rank;

    @SerializedName("hide_my_level")
    private String hide_my_level;

    @SerializedName("last_gifted_date")
    private String last_gifted_date;

    @SerializedName("allow_livestream")
    @Expose
    private String allow_livestream;

    @SerializedName("hide_my_ranking_hour")
    @Expose
    private String hide_my_ranking_hour;

    @SerializedName("hide_my_ranking_week")
    @Expose
    private String hide_my_ranking_week;

    @SerializedName("hide_my_ranking_month")
    @Expose
    private String hide_my_ranking_month;

    @SerializedName("hide_my_ranking_daily")
    @Expose
    private String hide_my_ranking_daily;

    @SerializedName("time_zone")
    @Expose
    private String time_zone;

    public String getTime_zone() {
        return time_zone;
    }

    @SerializedName("hide_leaderboard_hourly")
    @Expose
    private String hide_leaderboard_hourly;

    @SerializedName("hide_leaderboard_weekly")
    @Expose
    private String hide_leaderboard_weekly;

    public String getLive_user_type() {
        return live_user_type;
    }

    public void setLive_user_type(String live_user_type) {
        this.live_user_type = live_user_type;
    }

    @SerializedName("live_user_type")
    @Expose
    private String live_user_type;

    @SerializedName("hide_leaderboard_monthly")
    @Expose
    private String hide_leaderboard_monthly;

    @SerializedName("hide_joy_option")
    @Expose
    private String isHide_joy_option;
    @SerializedName("commentblock")
    @Expose
    private String commentBlock;
    @SerializedName("streamblock")
    @Expose
    private String streamBlock;

    public String getIsHide_joy_option() {
        return isHide_joy_option;
    }

    public void setIsHide_joy_option(String isHide_joy_option) {
        this.isHide_joy_option = isHide_joy_option;
    }

    public String getCurrent_crown_rank() {
        return current_crown_rank;
    }

    public void setCurrent_crown_rank(String current_crown_rank) {
        this.current_crown_rank = current_crown_rank;
    }

    public String getText_color() {
        return text_color;
    }

    public void setText_color(String text_color) {
        this.text_color = text_color;
    }

    public String getHide_leaderboard_daily() {
        return hide_leaderboard_daily;
    }

    public void setHide_leaderboard_daily(String hide_leaderboard_daily) {
        this.hide_leaderboard_daily = hide_leaderboard_daily;
    }

    public Boolean getIs_crown() {
        return is_crown;
    }

    public void setIs_crown(Boolean is_crown) {
        this.is_crown = is_crown;
    }

    @SerializedName("hide_leaderboard_daily")
    @Expose
    private String hide_leaderboard_daily;


    @SerializedName("is_pk_challenge_meet_in_cond")
    @Expose
    private String is_pk_challenge_meet_in_cond;

    @SerializedName("is_daily_challenge_meet_in_cond")
    @Expose
    private String is_daily_challenge_meet_in_cond;

    @SerializedName("is_stream_days_meet_in_cond")
    @Expose
    private String is_stream_days_meet_in_cond;

    @SerializedName("is_stream_duration_meet_in_cond")
    @Expose
    private String is_stream_duration_meet_in_cond;

    @SerializedName("stream_days_money_withdrawal")
    @Expose
    private String stream_days_money_withdrawal;

    @SerializedName("stream_duration_money_withdrawal")
    @Expose
    private String stream_duration_money_withdrawal;

    @SerializedName("daily_pk_challenges_money_withdrawal")
    @Expose
    private String daily_pk_challenges_money_withdrawal;

    @SerializedName("pk_challenges_money_withdrawal")
    @Expose
    private String pk_challenges_money_withdrawal;

    @SerializedName("minimum_cash_withdraw_limit")
    @Expose
    private String minimum_withdraw_limit;

    @SerializedName("withdraw_condition")
    @Expose
    private String withdraw_condition;

    //    @SerializedName("account_no")
    @SerializedName("bank_account_title")
    private String account_no;

    @SerializedName("iban_no")
    private String iban_no;

    @SerializedName("bank_name")
    private String bank_name;

    @SerializedName("binance_address")
    private String binance_address;

    @SerializedName("bio_link")
    private String bioLink;
    @SerializedName("snapchat_id")
    private String snapchatLink;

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

    public void setBinance_address(String binance_address) {
        this.binance_address = binance_address;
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

    public String getWithdraw_condition() {
        return withdraw_condition;
    }

    public void setWithdraw_condition(String withdraw_condition) {
        this.withdraw_condition = withdraw_condition;
    }


    public String getStream_days_money_withdrawal() {
        return stream_days_money_withdrawal;
    }

    public void setStream_days_money_withdrawal(String stream_days_money_withdrawal) {
        this.stream_days_money_withdrawal = stream_days_money_withdrawal;
    }

    public String getStream_duration_money_withdrawal() {
        return stream_duration_money_withdrawal;
    }

    public void setStream_duration_money_withdrawal(String stream_duration_money_withdrawal) {
        this.stream_duration_money_withdrawal = stream_duration_money_withdrawal;
    }

    public String getDaily_pk_challenges_money_withdrawal() {
        return daily_pk_challenges_money_withdrawal;
    }

    public void setDaily_pk_challenges_money_withdrawal(String daily_pk_challenges_money_withdrawal) {
        this.daily_pk_challenges_money_withdrawal = daily_pk_challenges_money_withdrawal;
    }

    public String getPk_challenges_money_withdrawal() {
        return pk_challenges_money_withdrawal;
    }

    public void setPk_challenges_money_withdrawal(String pk_challenges_money_withdrawal) {
        this.pk_challenges_money_withdrawal = pk_challenges_money_withdrawal;
    }

    public String getMinimum_withdraw_limit() {
        return minimum_withdraw_limit;
    }

    public void setMinimum_withdraw_limit(String minimum_withdraw_limit) {
        this.minimum_withdraw_limit = minimum_withdraw_limit;
    }


    public String getIs_pk_challenge_meet_in_cond() {
        return is_pk_challenge_meet_in_cond;
    }

    public void setIs_pk_challenge_meet_in_cond(String is_pk_challenge_meet_in_cond) {
        this.is_pk_challenge_meet_in_cond = is_pk_challenge_meet_in_cond;
    }

    public String getIs_daily_challenge_meet_in_cond() {
        return is_daily_challenge_meet_in_cond;
    }

    public void setIs_daily_challenge_meet_in_cond(String is_daily_challenge_meet_in_cond) {
        this.is_daily_challenge_meet_in_cond = is_daily_challenge_meet_in_cond;
    }

    public String getIs_stream_days_meet_in_cond() {
        return is_stream_days_meet_in_cond;
    }

    public void setIs_stream_days_meet_in_cond(String is_stream_days_meet_in_cond) {
        this.is_stream_days_meet_in_cond = is_stream_days_meet_in_cond;
    }

    public String getIs_stream_duration_meet_in_cond() {
        return is_stream_duration_meet_in_cond;
    }

    public void setIs_stream_duration_meet_in_cond(String is_stream_duration_meet_in_cond) {
        this.is_stream_duration_meet_in_cond = is_stream_duration_meet_in_cond;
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

    public String getLast_gifted_date() {
        return last_gifted_date;
    }

    public void setLast_gifted_date(String last_gifted_date) {
        this.last_gifted_date = last_gifted_date;
    }

    public String getHide_my_level() {
        return hide_my_level;
    }

    public void setHide_my_level(String hide_my_level) {
        this.hide_my_level = hide_my_level;
    }

    public String getPrevious_crown_rank() {
        return previous_crown_rank;
    }

    public void setPrevious_crown_rank(String previous_crown_rank) {
        this.previous_crown_rank = previous_crown_rank;
    }
  /*  public int getLevel_limit() {
        return level_limit;
    }

    public void setLevel_limit(int level_limit) {
        this.level_limit = level_limit;
    }*/

    public long getLevel_limit() {
        return level_limit;
    }

    public void setLevel_limit(long level_limit) {
        this.level_limit = level_limit;
    }
/*
    public int getLevel_goal() {
        return level_goal;
    }

    public void setLevel_goal(int level_goal) {
        this.level_goal = level_goal;
    }*/


    public Long getLevel_goal() {
        return level_goal;
    }

    public void setLevel_goal(long level_goal) {
        this.level_goal = level_goal;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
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

    public int getCoin_purchase_count() {
        return coin_purchase_count;
    }

    public void setCoin_purchase_count(int coin_purchase_count) {
        this.coin_purchase_count = coin_purchase_count;
    }

    public double getCoinexchange_cashamount() {
        float roundedValue = (float) (Math.floor(coinexchange_cashamount * 100) / 100); // Rounds down to two decimal places

        return coinexchange_cashamount;
    }

    public void setCoinexchange_cashamount(double moneyPriceValue) {
        this.coinexchange_cashamount = moneyPriceValue;
    }

    public String getCoin_count_for_exchange() {
        return coin_count_for_exchange;
    }

    public void setCoin_count_for_exchange(String coin_count_for_exchange) {
        this.coin_count_for_exchange = coin_count_for_exchange;
    }

    public String getPk_remaining_gift_earnings() {
        return pk_remaining_gift_earnings;
    }

    public void setPk_remaining_gift_earnings(String pk_remaining_gift_earnings) {
        this.pk_remaining_gift_earnings = pk_remaining_gift_earnings;
    }

    public String getAcct_mailid() {
        return acct_mailid;
    }

    public void setAcct_mailid(String acct_mailid) {
        this.acct_mailid = acct_mailid;
    }


    public String getPhonenumbermessage() {
        return phonenumbermessage;
    }

    public void setPhonenumbermessage(String phonenumbermessage) {
        this.phonenumbermessage = phonenumbermessage;
    }

    public double getDebited_amount_for_24hr() {
        return debited_amount_for_24hr;
    }

    public void setDebited_amount_for_24hr(double debited_amount_for_24hr) {
        this.debited_amount_for_24hr = debited_amount_for_24hr;
    }

    public String getMaximum_withdraw_amount_per_24hr() {
        return maximum_withdraw_amount_per_24hr;
    }

    public void setMaximum_withdraw_amount_per_24hr(String maximum_withdraw_amount_per_24hr) {
        this.maximum_withdraw_amount_per_24hr = maximum_withdraw_amount_per_24hr;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isPhoneVerified() {
        return isPhoneVerified;
    }

    public void setPhoneVerified(boolean phoneVerified) {
        isPhoneVerified = phoneVerified;
    }

    public boolean isEmailVerified() {
        return isEmailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        isEmailVerified = emailVerified;
    }

    public boolean isPhotoVerified() {
        return isPhotoVerified;
    }

    public void setPhotoVerified(boolean photoVerified) {
        isPhotoVerified = photoVerified;
    }

    public boolean isIDVerified() {
        return isIDVerified;
    }

    public void setIDVerified(boolean IDVerified) {
        isIDVerified = IDVerified;
    }

    public String getHide_my_ranking() {
        return hide_my_ranking;
    }

    public String getVerified_user() {
        return verified_user;
    }

    public void setVerified_user(String verified_user) {
        this.verified_user = verified_user;
    }

    public boolean isProfileVerified() {
        return isProfileVerified;
    }

    public void setProfileVerified(boolean profileVerified) {
        isProfileVerified = profileVerified;
    }

    public String getIdDocumentFilename() {
        return idDocumentFilename;
    }

    public void setIdDocumentFilename(String idDocumentFilename) {
        this.idDocumentFilename = idDocumentFilename;
    }

    public String getMoneyCurrencySymbol() {
        return moneyCurrencySymbol;
    }

    public void setMoneyCurrencySymbol(String moneyCurrencySymbol) {
        this.moneyCurrencySymbol = moneyCurrencySymbol;
    }

    public double getMoneyPriceValue() {
        float roundedValue = (float) (Math.floor(moneyPriceValue * 100) / 100); // Rounds down to two decimal places

        return moneyPriceValue;
    }

    public void setMoneyPriceValue(double moneyPriceValue) {
        this.moneyPriceValue = moneyPriceValue;
    }

    public Boolean getReport() {
        return isReport;
    }

    public void setReport(Boolean report) {
        isReport = report;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBlockedByMe() {
        return blockedByMe;
    }

    public void setBlockedByMe(String blockedByMe) {
        this.blockedByMe = blockedByMe;
    }

    public String getBlockedMe() {
        return blockedMe;
    }

    public void setBlockedMe(String blockedMe) {
        this.blockedMe = blockedMe;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCommentBlock() {
        return commentBlock;
    }

    public void setCommentBlock(String commentBlock) {
        this.commentBlock = commentBlock;
    }

    public String getStreamBlock() {
        return streamBlock;
    }

    public void setStreamBlock(String streamBlock) {
        this.streamBlock = streamBlock;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDeleted_status() {
        return deleted_status;
    }

    public void setDeleted_status(String deleted_status) {
        this.deleted_status = deleted_status;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public String getPaypalId() {
        return paypalId;
    }

    public void setPaypalId(String paypalId) {
        this.paypalId = paypalId;
    }

    public Integer getFollowers() {
        return followers;
    }

    public void setFollowers(Integer followers) {
        this.followers = followers;
    }

    public Integer getFollowings() {
        return followings;
    }

    public void setFollowings(Integer followings) {
        this.followings = followings;
    }

    public String getFollow() {
        return follow;
    }

    public void setFollow(String follow) {
        this.follow = follow;
    }

    public String getActivate_status() {
        return activate_status;
    }

    public void setActivate_status(String activate_status) {
        this.activate_status = activate_status;
    }

/*    public Integer getAvailableGems() {
        return availableGems;
    }

    public void setAvailableGems(Integer availableGems) {
        this.availableGems = availableGems;
    }*/

    public String getAvailableGems() {
        return availableGems;
    }

    public void setAvailableGems(String availableGems) {
        this.availableGems = availableGems;
    }

    public Integer getVideosCount() {
        return videosCount;
    }

    public void setVideosCount(Integer videosCount) {
        this.videosCount = videosCount;
    }

    public Integer getAvailableGifts() {
        return availableGifts;
    }

    public void setAvailableGifts(Integer availableGifts) {
        this.availableGifts = availableGifts;
    }

    public Double getGiftEarnings() {
        return giftEarnings;
    }

    public void setGiftEarnings(Double giftEarnings) {
        this.giftEarnings = giftEarnings;
    }

    public String getPremiumMember() {
        return premiumMember;
    }

    public void setPremiumMember(String premiumMember) {
        this.premiumMember = premiumMember;
    }

    public String getPremiumExpiryDate() {
        return premiumExpiryDate;
    }

    public void setPremiumExpiryDate(String premiumExpiryDate) {
        this.premiumExpiryDate = premiumExpiryDate;
    }

    public Boolean getShowNotification() {
        return showNotification;
    }

    public void setShowNotification(Boolean showNotification) {
        this.showNotification = showNotification;
    }

    public Boolean getChatNotification() {
        return chatNotification;
    }

    public void setChatNotification(Boolean chatNotification) {
        this.chatNotification = chatNotification;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getFollowNotification() {
        return followNotification;
    }

    public void setFollowNotification(Boolean followNotification) {
        this.followNotification = followNotification;
    }

    public String getReferalLink() {
        return referalLink;
    }

    public void setReferalLink(String referalLink) {
        this.referalLink = referalLink;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Integer getLikes() {
        return likes;
    }

    public void setLikes(Integer likes) {
        this.likes = likes;
    }

    public String getInterestList() {
        return interestList;
    }

    public void setInterestList(String interestList) {
        this.interestList = interestList;
    }

    public String getCommentPrivacy() {
        return commentPrivacy;
    }

    public void setCommentPrivacy(String commentPrivacy) {
        this.commentPrivacy = commentPrivacy;
    }

    public String getMessagePrivacy() {
        return messagePrivacy;
    }

    public void setMessagePrivacy(String messagePrivacy) {
        this.messagePrivacy = messagePrivacy;
    }

    public Boolean getUserCanMessage() {
        return isUserCanMessage;
    }

    public void setUserCanMessage(Boolean userCanMessage) {
        isUserCanMessage = userCanMessage;
    }

    @Override
    public boolean equals(@Nullable Object object) {
        boolean result = false;
        if (object != null && object.getClass() == getClass()) {
            ProfileResponse method = (ProfileResponse) object;
            if (this.getUserId() != null &&
                    this.userId.equals(method.getUserId())) {
                result = true;
            }
        }
        return result;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 7 * hash + this.userId.hashCode();
        return hash;
    }
}