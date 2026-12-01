package com.app.pagetime.zego.pkbattle.guests;

public class PkGuestUserModel {

    private String userId;
    private String name;
    private String location;
    private String avatarUrl;
    private boolean muted;

    public PkGuestUserModel() {
    }

    public PkGuestUserModel(String userId, String name, String location, String avatarUrl) {
        this.userId = userId;
        this.name = name;
        this.location = location;
        this.avatarUrl = avatarUrl;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }
}
