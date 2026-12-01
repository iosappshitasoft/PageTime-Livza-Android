package com.app.pagetime.model;

public class PublisherSingleLiveRequest {
    private String userid;

    public PublisherSingleLiveRequest(String userid) {
        this.userid = userid;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }
}
