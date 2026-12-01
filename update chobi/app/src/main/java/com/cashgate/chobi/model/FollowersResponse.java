
package com.cashgate.chobi.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class FollowersResponse {

    @SerializedName("status")
    private String status;
    @SerializedName("users_list")
    private List<FollowersList> followersList;
    @SerializedName("message")
    private String message;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<FollowersList> getFollowersList() {
        return followersList;
    }

    public void setFollowersList(List<FollowersList> followersList) {
        this.followersList = followersList;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static class FollowersList {

        @SerializedName("user_id")
        @Expose
        private String userId;
        @SerializedName("user_image")
        @Expose
        private String userImage;

        @SerializedName("crown_url")
        @Expose
        private String is_crown_url;

        public String getIs_crown_url() {
            return is_crown_url;
        }

        public void setIs_crown_url(String is_crown_url) {
            this.is_crown_url = is_crown_url;
        }

        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("gender")
        @Expose
        private String gender;
        @SerializedName("premium_member")
        @Expose
        private String premiumMember;

        @SerializedName("follow")
        @Expose
        private String follow;
        @SerializedName("isprofilemoderator")
        @Expose
        public String isprofilemoderator;
        public String getIsprofilemoderator() {
            return isprofilemoderator;
        }

        public void setIsprofilemoderator(String isprofilemoderator) {
            this.isprofilemoderator = isprofilemoderator;
        }
        public boolean isFriend() {
            return isFriend;
        }

        public void setFriend(boolean friend) {
            isFriend = friend;
        }

        @SerializedName("isfriend")
        @Expose
        private boolean isFriend;
        @SerializedName("verified_user")
        @Expose
        private String profile_verified;

        public String getProfile_verified() {
            return profile_verified;
        }

        public void setProfile_verified(String profile_verified) {
            this.profile_verified = profile_verified;
        }

        public String getFollow() {
            return follow;
        }

        public void setFollow(String follow) {
            this.follow = follow;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUserImage() {
            return userImage;
        }

        public void setUserImage(String userImage) {
            this.userImage = userImage;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public String getPremiumMember() {
            return premiumMember;
        }

        public void setPremiumMember(String premiumMember) {
            this.premiumMember = premiumMember;
        }
    }
}
