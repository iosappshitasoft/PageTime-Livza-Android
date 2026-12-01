package com.cashgate.chobi.model;

import com.google.gson.annotations.SerializedName;

public class TextParamsModel {


    @SerializedName("text")
    private String text;

    @SerializedName("lang")
    private String lang;

    @SerializedName("tokenId")
    private String tokenId;

    @SerializedName("ip")
    private String ip;

    @SerializedName("nickname")
    private String nickname;

    @SerializedName("deviceId")
    private String deviceId;


    @SerializedName("topic")
    private String topic;

    @SerializedName("atId")
    private String atId;

    @SerializedName("room")
    private String room;

    @SerializedName("receiveTokenId")
    private String receiveTokenId;

    @SerializedName("role")
    private String role;

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getAtId() {
        return atId;
    }

    public void setAtId(String atId) {
        this.atId = atId;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getReceiveTokenId() {
        return receiveTokenId;
    }

    public void setReceiveTokenId(String receiveTokenId) {
        this.receiveTokenId = receiveTokenId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }


    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

}
