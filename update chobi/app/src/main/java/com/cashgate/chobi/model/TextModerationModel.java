package com.cashgate.chobi.model;

import com.google.gson.annotations.SerializedName;

public class TextModerationModel {

    @SerializedName("accessKey")
    private String accessKey;

    @SerializedName("appId")
    private String appId;

    @SerializedName("eventId")
    private String eventId;

    @SerializedName("type")
    private String type;

    @SerializedName("acceptLang")
    private String acceptLang;


    public TextParamsModel getData() {
        return data;
    }

    public void setData(TextParamsModel data) {
        this.data = data;
    }

    @SerializedName("data")
    private TextParamsModel data;

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAcceptLang() {
        return acceptLang;
    }

    public void setAcceptLang(String acceptLang) {
        this.acceptLang = acceptLang;
    }
    @SerializedName("message")
    private String message;

    @SerializedName("lang")
    private String lang;

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
