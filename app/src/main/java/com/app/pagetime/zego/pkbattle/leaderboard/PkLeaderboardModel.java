package com.app.pagetime.zego.pkbattle.leaderboard;

/**
 * Leaderboard row model for PK live More → Leaderboards sheet.
 */
public class PkLeaderboardModel {

    private int rank;
    private String name;
    private String location;
    private long points;
    private String avatarUrl;
    private boolean live;
    private boolean starred;

    public PkLeaderboardModel() {
    }

    public PkLeaderboardModel(int rank, String name, String location, long points,
                              String avatarUrl, boolean live, boolean starred) {
        this.rank = rank;
        this.name = name;
        this.location = location;
        this.points = points;
        this.avatarUrl = avatarUrl;
        this.live = live;
        this.starred = starred;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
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

    public long getPoints() {
        return points;
    }

    public void setPoints(long points) {
        this.points = points;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public boolean isLive() {
        return live;
    }

    public void setLive(boolean live) {
        this.live = live;
    }

    public boolean isStarred() {
        return starred;
    }

    public void setStarred(boolean starred) {
        this.starred = starred;
    }
}
