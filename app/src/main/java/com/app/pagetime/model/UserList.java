package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

/**
 * Created by hitasoft on 25/2/18.
 */

public class UserList {
    @SerializedName("status")
    public String status;

    @SerializedName("message")
    public String message;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ArrayList<UserList.result> getResult() {
        return result;
    }

    public void setResult(ArrayList<UserList.result> result) {
        this.result = result;
    }

    @SerializedName("result")
    public ArrayList<UserList.result> result = new ArrayList();

    public class result {

        @SerializedName("user_id")
        public String userId;
        @SerializedName("name")
        public String name;

        @SerializedName("user_image")
        public String userImage;

        @SerializedName("followers")
        public String followers;

        @SerializedName("followings")
        public String followings;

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

        public String getUserImage() {
            return userImage;
        }

        public void setUserImage(String userImage) {
            this.userImage = userImage;
        }

        public String getFollowers() {
            return followers;
        }

        public void setFollowers(String followers) {
            this.followers = followers;
        }

        public String getFollowings() {
            return followings;
        }

        public void setFollowings(String followings) {
            this.followings = followings;
        }
    }
}
