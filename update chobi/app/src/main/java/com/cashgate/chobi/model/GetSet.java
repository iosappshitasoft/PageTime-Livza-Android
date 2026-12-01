package com.cashgate.chobi.model;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;

public class GetSet {
    private static boolean isLogged = false;
    private static String userId = null;
    private static String name = null;
    private static String userName = null;
    private static String authToken = null;
    private static String refreshToken = null;
    private static Float gems = null;
    private static String Password = null;
    private static String userImage = "";
    private static String dob = null;
    private static String age = null;
    private static String loginId = null;
    private static String gender = null;
    private static String bio = null;
    private static String bioLink = null;
    private static String loginType = null;
    private static Long gifts = 0L;
    private static Long videos = 0L;
    private static Long videosHistory = 0L;
    private static String followersCount = "0";
    private static String followingCount = "0";
    private static int friendsCount = 0;
    private static int interestsCount = 0;
    private static int unlocksLeft = 0;
    private static String location = null;
    private static String premiumMember = "false";
    private static String premiumExpiry = null;
    private static boolean filterApplied;
    private static boolean locationApplied;
    private static String filterLocation = null;
    private static String filterMinAge = null;
    private static String filterMaxAge = null;
    private static String filterGender = null;
    private static String filterGems = null;
    private static String cameraGems = null;
    private static String privacyAge = null;
    private static String privacyContactMe = null;
    private static String showNotification = null;
    private static String chatNotification = null;
    private static String followNotification = null;
    private static boolean interestNotification;
    private static String giftEarnings = "0.0";
    private static String availableGems = "0.0";
    private static String referalLink = null;
    private static String createdAt = null;
    private static String max_sound_duration = null;
    private static int max_video_duration = 30;

    private static String idDocumentFilename = null;
    private static String user_name_updated_on = null;

    private static boolean isPhoneVerified = false;
    private static boolean isEmailVerified = false;
    private static boolean isPhotoVerified = false;
    private static boolean isIDVerified = false;
    private static boolean isProfileVerified = false;
    private static String verified_user = "0";
    public static String singleLivePublisherImage = "";
    private static String textcolor = "0";

    private static String hostImage = "";
    private static String crown_url = "";

    public static String getCrown_url() {
        return crown_url;
    }

    public static void setCrown_url(String crown_url) {
        GetSet.crown_url = crown_url;
    }

    public static String getHostImage() {
        return hostImage;
    }

    public static void setHostImage(String hostImage) {
        GetSet.hostImage = hostImage;
    }

    public static String getTextcolor() {
        return textcolor;
    }

    public static void setTextcolor(String textcolor) {
        GetSet.textcolor = textcolor;
    }

    public static String getSingleLivePublisherImage() {
        return singleLivePublisherImage;
    }

    public static void setSingleLivePublisherImage(String singleLivePublisherImage) {
        GetSet.singleLivePublisherImage = singleLivePublisherImage;
    }

    private static String text_colorCode = null;

    private static String phoneNumber = "";

    private static String email = "";

    private static double debitedAmountFor24Hour = 0.0;

    private static String maximumWithDrawlAmountFor24Hour = "0";

    private static String currencySymbol = "";

    private static String instaId="";
    private static String facebookId="";
    private static String snapchatId="";
    private static long coinPurchaseCount = 0;

    public static boolean hide_my_rank = false;

    public static int level = 1;

    public static boolean hide_my_level = false;

    public static String last_gifted_date = "";
    public static String account_no = "";
    public static String iban_no = "";
    public static String bank_name = "";
    public static String Is_crown_url = "";

    public static String getText_colorCode() {
        return text_colorCode;
    }

    public static void setText_colorCode(String text_colorCode) {
        GetSet.text_colorCode = text_colorCode;
    }

    public static String getIs_crown_url() {
        return Is_crown_url;
    }

    public static void setIs_crown_url(String is_crown_url) {
        Is_crown_url = is_crown_url;
    }

    public static String getBank_address() {
        return bank_address;
    }

    public static void setBank_address(String bank_address) {
        GetSet.bank_address = bank_address;
    }

    public static String bank_address = "";
    public static String binance_address = "";

    public static boolean hide_my_rank_hourly = false;

    public static boolean hide_my_rank_weekly = false;

    public static boolean hide_my_rank_monthly = false;

    public static boolean hide_my_rank_daily = false;

    public static String getSnapchatId() {
        return snapchatId;
    }

    public static void setSnapchatId(String snapchatId) {
        GetSet.snapchatId = snapchatId;
    }

    public static String getBinance_address() {
        return binance_address;
    }

    public static void setBinance_address(String binance_address) {
        GetSet.binance_address = binance_address;
    }

    public static String getAccount_no() {
        return account_no;
    }

    public static void setAccount_no(String account_no) {
        GetSet.account_no = account_no;
    }

    public static String getIban_no() {
        return iban_no;
    }

    public static void setIban_no(String iban_no) {
        GetSet.iban_no = iban_no;
    }

    public static String getBank_name() {
        return bank_name;
    }

    public static void setBank_name(String bank_name) {
        GetSet.bank_name = bank_name;
    }

    public static boolean isHide_joy_option() {
        return hide_joy_option;
    }

    public static void setHide_joy_option(boolean hide_joy_option) {
        GetSet.hide_joy_option = hide_joy_option;
    }

    public static void setHide_joy_option(String hide_joy_option) {
        if(hide_joy_option.equals("true")){
            GetSet.hide_joy_option = true;
        }else{
            GetSet.hide_joy_option = false;
        }
    }
    public static boolean hide_joy_option = false;
    public static boolean isHide_my_rank_daily() {
        return hide_my_rank_daily;
    }

    public static void setHide_my_rank_daily(boolean hide_my_rank_daily) {
        GetSet.hide_my_rank_daily = hide_my_rank_daily;
    }

    public static boolean isHide_my_rank_hourly() {
        return hide_my_rank_hourly;
    }

    public static void setHide_my_rank_hourly(boolean hide_my_rank_hourly) {
        GetSet.hide_my_rank_hourly = hide_my_rank_hourly;
    }

    public static boolean isHide_my_rank_weekly() {
        return hide_my_rank_weekly;
    }

    public static void setHide_my_rank_weekly(boolean hide_my_rank_weekly) {
        GetSet.hide_my_rank_weekly = hide_my_rank_weekly;
    }

    public static boolean isHide_my_rank_monthly() {
        return hide_my_rank_monthly;
    }

    public static void setHide_my_rank_monthly(boolean hide_my_rank_monthly) {
        GetSet.hide_my_rank_monthly = hide_my_rank_monthly;
    }

    public static String getLast_gifted_date() {
        return last_gifted_date;
    }

    public static void setLast_gifted_date(String last_gifted_date) {
        GetSet.last_gifted_date = last_gifted_date;
    }

    public static boolean isHide_my_level() {
        return hide_my_level;
    }

    public static void setHide_my_level(boolean hide_my_level) {
        GetSet.hide_my_level = hide_my_level;
    }

    public static int getLevel() {
        return level;
    }

    public static void setLevel(int level) {
        GetSet.level = level;
    }

    public static String getInstaId() {
        return instaId;
    }

    public static void setInstaId(String instaId) {
        GetSet.instaId = instaId;
    }

    public static String getFacebookId() {
        return facebookId;
    }

    public static void setFacebookId(String facebookId) {
        GetSet.facebookId = facebookId;
    }

    public static String getUser_name_updated_on() {
        return user_name_updated_on;
    }

    public static void setUser_name_updated_on(String user_name_updated_on) {
        GetSet.user_name_updated_on = user_name_updated_on;
    }

    public static String getVerified_user() {
        return verified_user;
    }

    public static void setVerified_user(String verified_user) {
        GetSet.verified_user = verified_user;
    }

    public static boolean isHide_my_rank() {
        return hide_my_rank;
    }

    public static void setHide_my_rank(boolean hide_my_rank) {
        GetSet.hide_my_rank = hide_my_rank;
    }

    public static long getCoinPurchaseCount() {
        return coinPurchaseCount;
    }

    public static void setCoinPurchaseCount(long coinPurchaseCount) {
        GetSet.coinPurchaseCount = coinPurchaseCount;
    }

    public static String getCurrencySymbol() {
        return currencySymbol;
    }

    public static void setCurrencySymbol(String currencySymbol) {
        GetSet.currencySymbol = currencySymbol;
    }

    public static String getAvailableGems() {
        return availableGems;
    }

    public static void setAvailableGems(String availableGems) {
        GetSet.availableGems = availableGems;
    }

    public static double getDebitedAmountFor24Hour() {
        return debitedAmountFor24Hour;
    }

    public static void setDebitedAmountFor24Hour(double debitedAmountFor24Hour) {
        GetSet.debitedAmountFor24Hour = debitedAmountFor24Hour;
    }

    public static String getMaximumWithDrawlAmountFor24Hour() {
        return maximumWithDrawlAmountFor24Hour;
    }

    public static void setMaximumWithDrawlAmountFor24Hour(String maximumWithDrawlAmountFor24Hour) {
        GetSet.maximumWithDrawlAmountFor24Hour = maximumWithDrawlAmountFor24Hour;
    }

    public static String getEmail() {
        return email;
    }

    public static void setEmail(String email) {
        GetSet.email = email;
    }

    public static String getPhoneNumber() {
        return phoneNumber;
    }

    public static void setPhoneNumber(String phoneNumber) {
        GetSet.phoneNumber = phoneNumber;
    }

    public static boolean isIsPhoneVerified() {
        return isPhoneVerified;
    }

    public static void setIsPhoneVerified(boolean isPhoneVerified) {
        GetSet.isPhoneVerified = isPhoneVerified;
    }

    public static boolean isIsEmailVerified() {
        return isEmailVerified;
    }

    public static void setIsEmailVerified(boolean isEmailVerified) {
        GetSet.isEmailVerified = isEmailVerified;
    }

    public static boolean isIsPhotoVerified() {
        return isPhotoVerified;
    }

    public static void setIsPhotoVerified(boolean isPhotoVerified) {
        GetSet.isPhotoVerified = isPhotoVerified;
    }

    public static boolean isIsIDVerified() {
        return isIDVerified;
    }

    public static void setIsIDVerified(boolean isIDVerified) {
        GetSet.isIDVerified = isIDVerified;
    }

    public static boolean isIsProfileVerified() {
        return isProfileVerified;
    }

    public static void setIsProfileVerified(boolean isProfileVerified) {
        GetSet.isProfileVerified = isProfileVerified;
    }

    public static boolean isInterestNotification() {
        return interestNotification;
    }

    public static String getIdDocumentFilename() {
        return idDocumentFilename;
    }

    public static void setIdDocumentFilename(String idDocumentFilename) {
        GetSet.idDocumentFilename = idDocumentFilename;
    }

    public static String getStreamToken() {
        return streamToken;
    }

    public static void setStreamToken(String streamToken) {
        GetSet.streamToken = streamToken;
    }

    private static String streamToken = null;

    private static String getPrimeContent = null;

    private static String postCommand = String.valueOf(R.string.settings_everyone);
    private static String sendMessage = String.valueOf(R.string.settings_everyone);


    private static String giftCoversionEarnings = null;
    private static String giftConversionValue = null;
    private static String paypal_id = null;

    private static String streamBaseUrl = null;


    public static String getPaypal_id() {
        return paypal_id;
    }

    public static void setPaypal_id(String paypal_id) {
        GetSet.paypal_id = paypal_id;
    }

    public static String getGiftCoversionEarnings() {
        return giftCoversionEarnings;
    }

    public static void setGiftCoversionEarnings(String giftCoversionEarnings) {
        GetSet.giftCoversionEarnings = giftCoversionEarnings;
    }

    public static String getGiftConversionValue() {
        return giftConversionValue;
    }

    public static void setGiftConversionValue(String giftConversionValue) {
        GetSet.giftConversionValue = giftConversionValue;
    }

    public static String getStreamBaseUrl() {
        return streamBaseUrl;
    }

    public static void setStreamBaseUrl(String streamBaseUrl) {
        GetSet.streamBaseUrl = streamBaseUrl;
    }

    public static String getGetPrimeContent() {
        return getPrimeContent;
    }

    public static void setGetPrimeContent(String getPrimeContent) {
        GetSet.getPrimeContent = getPrimeContent;
    }

    public static String getPostCommand() {
        return postCommand;
    }

    public static void setPostCommand(String postCommand) {
        GetSet.postCommand = postCommand;
    }

    public static String getSendMessage() {
        return sendMessage;
    }

    public static void setSendMessage(String sendMessage) {
        GetSet.sendMessage = sendMessage;
    }

    public static String getMax_sound_duration() {
        return max_sound_duration;
    }

    public static void setMax_sound_duration(String max_sound_duration) {
        GetSet.max_sound_duration = max_sound_duration;
    }

    public static int getMax_video_duration() {
        return max_video_duration;
    }

    public static void setMax_video_duration(int max_video_duration) {
        GetSet.max_video_duration = max_video_duration;
    }

    private static boolean oncePurchased;


    private static Integer likes = 0;
    private static String comment_privacy = null;
    private static String message_privacy = null;

    public static Integer getLikes() {
        return likes;
    }

    public static void setLikes(Integer likes) {
        GetSet.likes = likes;
    }

    public static String getComment_privacy() {
        return comment_privacy;
    }

    public static void setComment_privacy(String comment_privacy) {
        GetSet.comment_privacy = comment_privacy;
    }

    public static String getMessage_privacy() {
        return message_privacy;
    }

    public static void setMessage_privacy(String message_privacy) {
        GetSet.message_privacy = message_privacy;
    }

    public static boolean isLogged() {
        return isLogged;
    }

    public static String getBioLink() {
        return bioLink;
    }

    public static void setBioLink(String bioLink) {
        GetSet.bioLink = bioLink;
    }

    public static String getBio() {
        return bio;
    }

    public static void setBio(String bio) {
        GetSet.bio = bio;
    }

    public static void setLogged(boolean isLogged) {
        GetSet.isLogged = isLogged;
    }

    public static String getUserId() {
        if(userId == null) return "";
        else return userId;
    }

    public static void setUserId(String userId) {
        GetSet.userId = userId;
    }

    public static String getName() {
        return name;
    }

    public static void setName(String name) {
        GetSet.name = name;
    }

    public static String getUserName() {
        return userName;
    }

    public static void setUserName(String userName) {
        GetSet.userName = userName;
    }

    public static Float getGems() {
        return gems;
    }

    public static void setGems(Float gems) {
        GetSet.gems = gems;
    }

    public static String getPassword() {
        return Password;
    }

    public static void setPassword(String password) {
        Password = password;
    }

    public static String getUserImage() {
        return userImage;
    }

    public static void setUserImage(String userImage) {
        GetSet.userImage = userImage;
    }

    public static String getAuthToken() {
        return authToken;
    }

    public static void setAuthToken(String authToken) {
        GetSet.authToken = authToken;
    }
    public static String getRefreshToken() {
        return refreshToken;
    }

    public static void setRefreshToken(String refreshToken) {
        GetSet.refreshToken = refreshToken;
    }

    public static String getDob() {
        return dob;
    }

    public static void setDob(String dob) {
        GetSet.dob = dob;
    }

    public static String getAge() {
        return age;
    }

    public static void setAge(String age) {
        GetSet.age = age;
    }

    public static String getLoginId() {
        return loginId;
    }

    public static void setLoginId(String loginId) {
        GetSet.loginId = loginId;
    }

    public static String getGender() {
        return gender;
    }

    public static void setGender(String gender) {
        GetSet.gender = gender;
    }

    public static String getLoginType() {
        return loginType;
    }

    public static void setLoginType(String loginType) {
        GetSet.loginType = loginType;
    }

    public static boolean isIsLogged() {
        return isLogged;
    }

    public static void setIsLogged(boolean isLogged) {
        GetSet.isLogged = isLogged;
    }

    public static Long getGifts() {
        return gifts;
    }

    public static void setGifts(Long gifts) {
        GetSet.gifts = gifts;
    }


    public static Long getVideos() {
        return videos;
    }

    public static void setVideos(Long videos) {
        GetSet.videos = videos;
    }

    public static Long getVideosHistory() {
        return videosHistory;
    }

    public static void setVideosHistory(Long videosHistory) {
        GetSet.videosHistory = videosHistory;
    }

    public static String getFollowersCount() {
        return followersCount;
    }

    public static void setFollowersCount(String followersCount) {
        GetSet.followersCount = followersCount;
    }

    public static String getFollowingCount() {
        return followingCount;
    }

    public static void setFollowingCount(String followingCount) {
        GetSet.followingCount = followingCount;
    }

    public static String getLocation() {
        return location;
    }

    public static void setLocation(String location) {
        GetSet.location = location;
    }

    public static String getPremiumMember() {
        return premiumMember;
    }

    public static void setPremiumMember(String premiumMember) {
        GetSet.premiumMember = premiumMember;
    }

    public static String getPremiumExpiry() {
        return premiumExpiry;
    }

    public static void setPremiumExpiry(String premiumExpiry) {
        GetSet.premiumExpiry = premiumExpiry;
    }

    public static boolean isFilterApplied() {
        return filterApplied;
    }

    public static void setFilterApplied(boolean filterApplied) {
        GetSet.filterApplied = filterApplied;
    }

    public static String getFilterLocation() {
        return filterLocation;
    }

    public static void setFilterLocation(String filterLocation) {
        GetSet.filterLocation = filterLocation;
    }

    public static String getFilterMinAge() {
        return filterMinAge;
    }

    public static void setFilterMinAge(String filterMinAge) {
        GetSet.filterMinAge = filterMinAge;
    }

    public static String getFilterMaxAge() {
        return filterMaxAge;
    }

    public static void setFilterMaxAge(String filterMaxAge) {
        GetSet.filterMaxAge = filterMaxAge;
    }

    public static String getFilterGender() {
        return filterGender;
    }

    public static void setFilterGender(String filterGender) {
        GetSet.filterGender = filterGender;
    }

    public static String getPrivacyAge() {
        return privacyAge;
    }

    public static void setPrivacyAge(String privacyAge) {
        GetSet.privacyAge = privacyAge;
    }

    public static String getPrivacyContactMe() {
        return privacyContactMe;
    }

    public static void setPrivacyContactMe(String privacyContactMe) {
        GetSet.privacyContactMe = privacyContactMe;
    }

    public static String getReferalLink() {
        return referalLink;
    }

    public static void setReferalLink(String referalLink) {
        GetSet.referalLink = referalLink;
    }

    public static String getFilterGems() {
        return filterGems;
    }

    public static void setFilterGems(String filterGems) {
        GetSet.filterGems = filterGems;
    }

    public static String getCameraGems() {
        return cameraGems;
    }

    public static void setCameraGems(String cameraGems) {
        GetSet.cameraGems = cameraGems;
    }

    public static boolean isOncePurchased() {
        return oncePurchased;
    }

    public static void setOncePurchased(boolean oncePurchased) {
        GetSet.oncePurchased = oncePurchased;
    }

    public static boolean isLocationApplied() {
        return locationApplied;
    }

    public static void setLocationApplied(boolean locationApplied) {
        GetSet.locationApplied = locationApplied;
    }

    public static String getShowNotification() {
        return showNotification;
    }

    public static void setShowNotification(String showNotification) {
        GetSet.showNotification = showNotification;
    }

    public static String getChatNotification() {
        return chatNotification;
    }

    public static void setChatNotification(String chatNotification) {
        GetSet.chatNotification = chatNotification;
    }

    public static String getFollowNotification() {
        return followNotification;
    }

    public static void setFollowNotification(String followNotification) {
        GetSet.followNotification = followNotification;
    }

    public static String getGiftEarnings() {
        return giftEarnings;
    }

    public static void setGiftEarnings(String giftEarnings) {
        GetSet.giftEarnings = giftEarnings;
    }

    public static String getCreatedAt() {
        return createdAt;
    }

    public static void setCreatedAt(String createdAt) {
        GetSet.createdAt = createdAt;
    }

    public static int getFriendsCount() {
        return friendsCount;
    }

    public static void setFriendsCount(int friendsCount) {
        GetSet.friendsCount = friendsCount;
    }

    public static int getInterestsCount() {
        return interestsCount;
    }

    public static void setInterestsCount(int interestsCount) {
        GetSet.interestsCount = interestsCount;
    }

    public static boolean getInterestNotification() {
        return interestNotification;
    }

    public static void setInterestNotification(boolean interestNotification) {
        GetSet.interestNotification = interestNotification;
    }



    public static int getUnlocksLeft() {
        return unlocksLeft;
    }

    public static void setUnlocksLeft(int unlocksLeft) {
        GetSet.unlocksLeft = unlocksLeft;
    }

    public static void reset() {
        ZEGOSDKManager.getInstance().logoutRoom(null);
        ZEGOSDKManager.getInstance().disconnectUser();
        GetSet.setLogged(false);
        GetSet.setAuthToken(null);
        GetSet.setPassword(null);
        GetSet.setUserId(null);
        GetSet.setName(null);
        GetSet.setUserName(null);
        GetSet.setUserImage(null);
        GetSet.setAge(null);
        GetSet.setGems(0F);
        GetSet.setGifts(0L);
        GetSet.setVideos(0L);
        GetSet.setVideosHistory(0L);
        GetSet.setFollowingCount(null);
        GetSet.setFollowersCount(null);
        GetSet.setFriendsCount(0);
        GetSet.setInterestsCount(0);
        GetSet.setUnlocksLeft(0);
        GetSet.setLocation(null);
        GetSet.setLoginType(null);
        GetSet.setPrivacyAge(null);
        GetSet.setPrivacyContactMe(null);
        GetSet.setShowNotification(null);
        GetSet.setChatNotification(null);
        GetSet.setFollowNotification(null);
        GetSet.setFilterApplied(false);
        GetSet.setLocationApplied(false);
        GetSet.setFilterGender(null);
        GetSet.setFilterMinAge(null);
        GetSet.setFilterMaxAge(null);
        GetSet.setFilterLocation(null);
        GetSet.setPremiumMember("false");
        GetSet.setPremiumExpiry(null);
        GetSet.setCameraGems(null);
        GetSet.setFilterGems(null);
        GetSet.setOncePurchased(false);
        GetSet.setGiftEarnings("");
        GetSet.setCreatedAt(null);
        GetSet.setInterestNotification(false);
        GetSet.setAvailableGems("");
        GetSet.setIdDocumentFilename("");
        GetSet.setIsPhotoVerified(false);
        GetSet.setIsEmailVerified(false);
        GetSet.setIsPhotoVerified(false);
        GetSet.setIsIDVerified(false);
        GetSet.setIsProfileVerified(false);
        GetSet.setPhoneNumber("");
        GetSet.setEmail("");
        GetSet.setAccount_no("");
        GetSet.setIban_no("");
        GetSet.setBank_name("");
        GetSet.setBank_address("");
        GetSet.setBinance_address("");
        GetSet.setUser_name_updated_on("");
        GetSet.setDebitedAmountFor24Hour(0.0);
        GetSet.setMaximumWithDrawlAmountFor24Hour("");
        GetSet.setCoinPurchaseCount(0);
        GetSet.setHide_joy_option(false);
        GetSet.setTextcolor("");
    }
}
