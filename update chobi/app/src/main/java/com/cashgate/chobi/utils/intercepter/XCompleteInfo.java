package com.cashgate.chobi.utils.intercepter;

import com.google.gson.annotations.SerializedName;

public class XCompleteInfo {
    @SerializedName("x-device-info")
    private XDeviceInfo deviceInfo;

    @SerializedName("x-user-info")
    private XUserInfo userInfo;

    public XCompleteInfo(XDeviceInfo deviceInfo, XUserInfo userInfo) {
        this.deviceInfo = deviceInfo;
        this.userInfo = userInfo;
    }

    public XDeviceInfo getDeviceInfo() { return deviceInfo; }
    public XUserInfo getUserInfo() { return userInfo; }
}