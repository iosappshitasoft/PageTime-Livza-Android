package com.app.pagetime.zego;

import com.google.gson.annotations.SerializedName;

public class TokenResponse {


    @SerializedName("stream_token")
    private String stream_token;

    public String getStream_token() {
        return stream_token;
    }

    public void setStream_token(String stream_token) {
        this.stream_token = stream_token;
    }

}
