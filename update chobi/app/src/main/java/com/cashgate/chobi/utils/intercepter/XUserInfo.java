package com.cashgate.chobi.utils.intercepter;

import com.google.gson.annotations.SerializedName;

public class XUserInfo {
    @SerializedName("user_id")
    private String userId;

    @SerializedName("user_name")
    private String userName;

    // Constructor
    public XUserInfo(String userId, String userName) {
        this.userId = userId;
        this.userName = userName;
    }

    // Getters
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
}