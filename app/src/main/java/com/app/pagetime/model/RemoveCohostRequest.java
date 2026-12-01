package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

/** POST /livestreams/removecohost — remove an accepted cohost. */
public class RemoveCohostRequest {

    @SerializedName("stream_name")
    private String streamName;

    /** Publisher / host id. */
    @SerializedName("user_id")
    private String userId;

    /** Cohost (guest) being removed. */
    @SerializedName("to_user_id")
    private String toUserId;

    @SerializedName("action")
    private String action;

    public RemoveCohostRequest() {
    }

    public RemoveCohostRequest(String streamName, String userId, String toUserId) {
        this.streamName = streamName;
        this.userId = userId;
        this.toUserId = toUserId;
        this.action = "remove";
    }

    public String getStreamName() {
        return streamName;
    }

    public void setStreamName(String streamName) {
        this.streamName = streamName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getToUserId() {
        return toUserId;
    }

    public void setToUserId(String toUserId) {
        this.toUserId = toUserId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
