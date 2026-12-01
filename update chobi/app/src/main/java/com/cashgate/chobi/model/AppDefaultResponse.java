
package com.cashgate.chobi.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

public class AppDefaultResponse {

    @SerializedName("hide_leaderboard_hourly")
    private String hide_leaderboard_hourly;

    @SerializedName("hide_leaderboard_weekly")
    private String hide_leaderboard_weekly;

    @SerializedName("hide_leaderboard_daily")
    @Expose
    private String hide_leaderboard_daily;

    @SerializedName("forceupdate")
    private String forceUpdate;

    public String getForceUpdate() {
        return forceUpdate;
    }

    public void setForceUpdate(String forceUpdate) {
        this.forceUpdate = forceUpdate;
    }

    public String getHide_leaderboard_daily() {
        return hide_leaderboard_daily;
    }

    public void setHide_leaderboard_daily(String hide_leaderboard_daily) {
        this.hide_leaderboard_daily = hide_leaderboard_daily;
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
    @SerializedName("freegems")
    private Long freeGems;
    @SerializedName("gifts")
    private List<Gift> gifts;
    @SerializedName("gifts_details")
    private GiftsDetails giftsDetails;
    @SerializedName("prime_details")
    private PrimeDetails primeDetails;
    @SerializedName("reports")
    private List<Report> reports;
    @SerializedName("user_reports")
    private List<Report> userReports;

    @SerializedName("battle_durations_array")
    private List<Map<String,String>> battle_durations;

    @SerializedName("livestream_reports")
    private List<Report> livestream_reports;


    @SerializedName("STATUS")
    private String status;
    @SerializedName("is_wallet")
    private String is_wallet;
    @SerializedName("is_livestream")
    private String is_livestream;
    @SerializedName("message")
    private String message;
    /*@SerializedName("locations")
    private List<String> locations;*/


    @SerializedName("membership_packages")
    private List<MembershipPackages> membershipPackages;




    @SerializedName("filter_gems")
    private FilterGems filterGems;
    @SerializedName("filter_options")
    private FilterOptions filterOptions;
    @SerializedName("invite_credits")
    private Long inviteCredits;
    @SerializedName("google_ads_client")
    private String googleAdsClient;
    @SerializedName("show_ads")
    private String showAds;
    @SerializedName("video_ads")
    private String videoAds;
    @SerializedName("contact_email")
    private String contactEmail;
    @SerializedName("welcome_message")
    private String welcomeMessage;
    @SerializedName("post_popup_text")
    private String postAuthorizeMessage;
    @SerializedName("show_money_conversion")
    private String showMoneyConversion;
    @SerializedName("schedule_video_ads")
    private Long videoAdsDuration;
    @SerializedName("video_ads_client")
    private String videoAdsClient;
    @SerializedName("max_sound_duration")
    private String maxSoundDuration;
    @SerializedName("max_video_duration")
    private int maxVideoDuration;
    @SerializedName("interest_categories")
    private List<String> audioCategory;
    @SerializedName("gallery_upload")
    private boolean galleryUpload;
    @SerializedName("download_video")
    private boolean downloadVideo;
    @SerializedName("upload_sound")
    private boolean uploadSound;




    @SerializedName("api_key")
    private String api_key;

    @SerializedName("video_calls")
    private Long videoCalls;

    @SerializedName("stream_connection_info")
    private StreamConnectionInfo streamConnectionInfo;

    @SerializedName("paypal_connect_url")
    private String paypal_connect_url;

    @SerializedName("minimum_cash_value")
    private String minimum_cash_value;

    @SerializedName("minimum_cash_withdraw_amount")
    private String minimum_cash_withdraw_amount;

    @SerializedName("with_drawl")
    private String with_drawl;

    @SerializedName("minimum_followers_count_livestream")
    private String live_allow_count;
    @SerializedName("username_updation_days_limit")
    private int username_updation_days_limit;
    @SerializedName("minimum_days_for_nongifting_users")
    private int minimum_days_for_nongifting_users;


    public int getMinimum_days_for_nongifting_users() {
        return minimum_days_for_nongifting_users;
    }

    public void setMinimum_days_for_nongifting_users(int minimum_days_for_nongifting_users) {
        this.minimum_days_for_nongifting_users = minimum_days_for_nongifting_users;
    }

    public String getMedia_url() {
        return media_url;
    }

    public void setMedia_url(String media_url) {
        this.media_url = media_url;
    }

    @SerializedName("media_url")
    private String media_url;

    public int getUsername_updation_days_limit() {
        return username_updation_days_limit;
    }

    public void setUsername_updation_days_limit(int username_updation_days_limit) {
        this.username_updation_days_limit = username_updation_days_limit;
    }

    @SerializedName("aws_pinpoint_status")


    private String aws_pinpoint_status;
    public String getAws_pinpoint_status() {
        return aws_pinpoint_status;
    }

    public void setAws_pinpoint_status(String aws_pinpoint_status) {
        this.aws_pinpoint_status = aws_pinpoint_status;
    }

    public String getLive_allow_count() {
        return live_allow_count;
    }

    public void setLive_allow_count(String live_allow_count) {
        this.live_allow_count = live_allow_count;
    }

    public String getWith_drawl() {
        return with_drawl;
    }

    public void setWith_drawl(String with_drawl) {
        this.with_drawl = with_drawl;
    }

    public List<Map<String,String>> getBattle_durations() {
        return battle_durations;
    }

    public void setBattle_durations(List<Map<String,String>> battle_durations) {
        this.battle_durations = battle_durations;
    }

    public String getMinimum_cash_withdraw_amount() {
        return minimum_cash_withdraw_amount;
    }

    public void setMinimum_cash_withdraw_amount(String minimum_cash_withdraw_amount) {
        this.minimum_cash_withdraw_amount = minimum_cash_withdraw_amount;
    }

    public String getIs_wallet() {
        return is_wallet;
    }

    public void setIs_wallet(String is_wallet) {
        this.is_wallet = is_wallet;
    }

    public String getIs_livestream() {
        return is_livestream;
    }

    public void setIs_livestream(String is_livestream) {
        this.is_livestream = is_livestream;
    }

    public String getMinimum_cash_value() {
        return minimum_cash_value;
    }

    public void setMinimum_cash_value(String minimum_cash_value) {
        this.minimum_cash_value = minimum_cash_value;
    }
    @SerializedName("two_x_duration")
    @Expose
    private Integer twoXDuration;
    @SerializedName("three_x_duration")
    @Expose
    private Integer threeXDuration;

    public Integer getTwoXDuration() {
        return twoXDuration;
    }

    public void setTwoXDuration(Integer twoXDuration) {
        this.twoXDuration = twoXDuration;
    }

    public Integer getThreeXDuration() {
        return threeXDuration;
    }

    public void setThreeXDuration(Integer threeXDuration) {
        this.threeXDuration = threeXDuration;
    }
    public String getApi_key() {
        return api_key;
    }

    public void setApi_key(String api_key) {
        this.api_key = api_key;
    }
    public Long getFreeGems() {
        return freeGems;
    }

    public void setFreeGems(Long freeGems) {
        this.freeGems = freeGems;
    }

    public List<Gift> getGifts() {
        return gifts;
    }

    public void setGifts(List<Gift> gifts) {
        this.gifts = gifts;
    }

    public GiftsDetails getGiftsDetails() {
        return giftsDetails;
    }

    public void setGiftsDetails(GiftsDetails giftsDetails) {
        this.giftsDetails = giftsDetails;
    }

    public PrimeDetails getPrimeDetails() {
        return primeDetails;
    }

    public void setPrimeDetails(PrimeDetails primeDetails) {
        this.primeDetails = primeDetails;
    }

    public List<Report> getReports() {
        return reports;
    }

    public void setReports(List<Report> reports) {
        this.reports = reports;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /*public List<String> getLocations() {
        return locations;
    }

    public void setLocations(List<String> locations) {
        this.locations = locations;
    }*/

    public List<MembershipPackages> getMembershipPackages() {
        return membershipPackages;
    }

    public void setMembershipPackages(List<MembershipPackages> membershipPackages) {
        this.membershipPackages = membershipPackages;
    }

    public FilterGems getFilterGems() {
        return filterGems;
    }

    public void setFilterGems(FilterGems filterGems) {
        this.filterGems = filterGems;
    }

    public FilterOptions getFilterOptions() {
        return filterOptions;
    }

    public void setFilterOptions(FilterOptions filterOptions) {
        this.filterOptions = filterOptions;
    }

    public Long getInviteCredits() {
        return inviteCredits;
    }

    public void setInviteCredits(Long inviteCredits) {
        this.inviteCredits = inviteCredits;
    }

    public String getGoogleAdsClient() {
        return googleAdsClient;
    }

    public void setGoogleAdsClient(String googleAdsClient) {
        this.googleAdsClient = googleAdsClient;
    }

    public String getShowAds() {
        return showAds;
    }

    public void setShowAds(String showAds) {
        this.showAds = showAds;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getWelcomeMessage() {
        return welcomeMessage;
    }

    public void setWelcomeMessage(String welcomeMessage) {
        this.welcomeMessage = welcomeMessage;
    }

    public String getPostAuthorizeMessage() {
        return postAuthorizeMessage;
    }

    public void setPostAuthorizeMessage(String postAuthorizeMessage) {
        this.postAuthorizeMessage = postAuthorizeMessage;
    }

    public String getVideoAds() {
        return videoAds;
    }

    public void setVideoAds(String videoAds) {
        this.videoAds = videoAds;
    }

    public String getShowMoneyConversion() {
        return showMoneyConversion;
    }

    public void setShowMoneyConversion(String showMoneyConversion) {
        this.showMoneyConversion = showMoneyConversion;
    }

    public String getVideoAdsClient() {
        return videoAdsClient;
    }

    public void setVideoAdsClient(String videoAdsClient) {
        this.videoAdsClient = videoAdsClient;
    }

    public Long getVideoAdsDuration() {
        return videoAdsDuration;
    }

    public void setVideoAdsDuration(Long videoAdsDuration) {
        this.videoAdsDuration = videoAdsDuration;
    }

    public Long getVideoCalls() {
        return videoCalls;
    }

    public void setVideoCalls(Long videoCalls) {
        this.videoCalls = videoCalls;
    }

    public StreamConnectionInfo getStreamConnectionInfo() {
        return streamConnectionInfo;
    }

    public void setStreamConnectionInfo(StreamConnectionInfo streamConnectionInfo) {
        this.streamConnectionInfo = streamConnectionInfo;
    }

    public String getMaxSoundDuration() {
        return maxSoundDuration;
    }

    public void setMaxSoundDuration(String maxSoundDuration) {
        this.maxSoundDuration = maxSoundDuration;
    }

    public int getMaxVideoDuration() {
        return maxVideoDuration;
    }

    public void setMaxVideoDuration(int maxVideoDuration) {
        this.maxVideoDuration = maxVideoDuration;
    }

    public List<String> getAudioCategory() {
        return audioCategory;
    }

    public void setAudioCategory(List<String> audioCategory) {
        this.audioCategory = audioCategory;
    }

    public List<Report> getUserReports() {
        return userReports;
    }

    public void setUserReports(List<Report> userReports) {
        this.userReports = userReports;
    }
    public List<Report> getLivestream_reports() {
        return livestream_reports;
    }

    public void setLivestream_reports(List<Report> livestream_reports) {
        this.livestream_reports = livestream_reports;
    }

    public boolean isGalleryUpload() {
        return galleryUpload;
    }

    public void setGalleryUpload(boolean galleryUpload) {
        this.galleryUpload = galleryUpload;
    }

    public boolean isDownloadVideo() {
        return downloadVideo;
    }

    public void setDownloadVideo(boolean downloadVideo) {
        this.downloadVideo = downloadVideo;
    }

    public boolean isUploadSound() {
        return uploadSound;
    }

    public void setUploadSound(boolean uploadSound) {
        this.uploadSound = uploadSound;
    }

    public String getPaypal_connect_url() {
        return paypal_connect_url;
    }

    public void setPaypal_connect_url(String paypal_connect_url) {
        this.paypal_connect_url = paypal_connect_url;
    }

    public class StreamConnectionInfo {
        @SerializedName("base_url")
        private String streamBaseUrl;
        @SerializedName("api_url")
        private String streamApiUrl;
        @SerializedName("websocket_url")
        private String webSocketUrl;
        @SerializedName("vod_url")
        private String streamVodUrl;

        public String getStreamBaseUrl() {
            return streamBaseUrl;
        }

        public void setStreamBaseUrl(String streamBaseUrl) {
            this.streamBaseUrl = streamBaseUrl;
        }

        public String getStreamApiUrl() {
            return streamApiUrl;
        }

        public void setStreamApiUrl(String streamApiUrl) {
            this.streamApiUrl = streamApiUrl;
        }

        public String getWebSocketUrl() {
            return webSocketUrl;
        }

        public void setWebSocketUrl(String webSocketUrl) {
            this.webSocketUrl = webSocketUrl;
        }

        public String getStreamVodUrl() {
            return streamVodUrl;
        }

        public void setStreamVodUrl(String streamVodUrl) {
            this.streamVodUrl = streamVodUrl;
        }

    }
}
