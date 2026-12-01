package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

/**
 * POST /livestreams/updatestream — switch live to multi / register cohost.
 */
public class UpdateStreamRequest {

    @SerializedName("stream_id")
    private String streamId;

    @SerializedName("type")
    private String type;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("user_type")
    private String userType;

    public UpdateStreamRequest() {
    }

    public UpdateStreamRequest(String streamId, String type, String userId,
                               String userName, String userType) {
        this.streamId = streamId;
        this.type = type;
        this.userId = userId;
        this.userName = userName;
        this.userType = userType;
    }

    public String getStreamId() {
        return streamId;
    }

    public void setStreamId(String streamId) {
        this.streamId = streamId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }
}
