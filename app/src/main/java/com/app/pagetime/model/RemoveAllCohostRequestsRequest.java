package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

/** POST /livestreams/removeallcohostrequests — clear pending (and optionally accepted) requests. */
public class RemoveAllCohostRequestsRequest {

    @SerializedName("stream_name")
    private String streamName;

    @SerializedName("user_id")
    private String userId;

    public RemoveAllCohostRequestsRequest() {
    }

    public RemoveAllCohostRequestsRequest(String streamName, String userId) {
        this.streamName = streamName;
        this.userId = userId;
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
}
