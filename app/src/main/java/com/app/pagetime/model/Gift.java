package com.app.pagetime.model;

import android.text.TextUtils;

import com.google.gson.annotations.SerializedName;

public class Gift {

    @SerializedName("gft_icon")
    private String giftIcon;
    @SerializedName("_id")
    private String giftId;
    @SerializedName("gft_gems")
    private int giftGems;
    @SerializedName("gft_gems_prime")
    private int giftGemsPrime;
    @SerializedName("gft_title")
    private String giftTitle;
    @SerializedName("icon_type")
    private String iconType;
    @SerializedName("gft_mp4_url")
    private String gftMp4Url;
    @SerializedName("gft_svga_icon")
    private String gftSvgaIcon;
    @SerializedName("gft_html_icon")
    private String gftHtmlIcon;
    @SerializedName("gft_html_wav")
    private String gftHtmlWav;
    @SerializedName("giftdirection")
    private String giftDirection;
    @SerializedName("animation_duration")
    private double animationDuration;

    /* Non API keys used for Socket */
    private String userId;
    private String partnerId;

    public String getGiftIcon() {
        return giftIcon;
    }

    public void setGiftIcon(String giftIcon) {
        this.giftIcon = giftIcon;
    }

    public String getGiftId() {
        return giftId;
    }

    public void setGiftId(String giftId) {
        this.giftId = giftId;
    }

    public int getGiftGems() {
        return giftGems;
    }

    public void setGiftGems(int giftGems) {
        this.giftGems = giftGems;
    }

    public int getGiftGemsPrime() {
        return giftGemsPrime;
    }

    public void setGiftGemsPrime(int giftGemsPrime) {
        this.giftGemsPrime = giftGemsPrime;
    }

    public String getGiftTitle() {
        return giftTitle;
    }

    public void setGiftTitle(String giftTitle) {
        this.giftTitle = giftTitle;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(String partnerId) {
        this.partnerId = partnerId;
    }

    public String getIconType() {
        return iconType;
    }

    public void setIconType(String iconType) {
        this.iconType = iconType;
    }

    public String getGftMp4Url() {
        return gftMp4Url;
    }

    public void setGftMp4Url(String gftMp4Url) {
        this.gftMp4Url = gftMp4Url;
    }

    public String getGftSvgaIcon() {
        return gftSvgaIcon;
    }

    public void setGftSvgaIcon(String gftSvgaIcon) {
        this.gftSvgaIcon = gftSvgaIcon;
    }

    public String getGftHtmlIcon() {
        return gftHtmlIcon;
    }

    public void setGftHtmlIcon(String gftHtmlIcon) {
        this.gftHtmlIcon = gftHtmlIcon;
    }

    public String getGftHtmlWav() {
        return gftHtmlWav;
    }

    public void setGftHtmlWav(String gftHtmlWav) {
        this.gftHtmlWav = gftHtmlWav;
    }

    public String getGiftDirection() {
        return giftDirection;
    }

    public void setGiftDirection(String giftDirection) {
        this.giftDirection = giftDirection;
    }

    public double getAnimationDuration() {
        return animationDuration;
    }

    public void setAnimationDuration(double animationDuration) {
        this.animationDuration = animationDuration;
    }

    /** Resolved icon type; defaults to {@code image} when API omits it. */
    public String resolvedIconType() {
        if (!TextUtils.isEmpty(iconType)) {
            return iconType.trim().toLowerCase();
        }
        if (!TextUtils.isEmpty(gftMp4Url)) {
            return "mp4";
        }
        if (!TextUtils.isEmpty(gftSvgaIcon)) {
            return "svga";
        }
        if (!TextUtils.isEmpty(gftHtmlIcon)) {
            return "html";
        }
        return "image";
    }
}
