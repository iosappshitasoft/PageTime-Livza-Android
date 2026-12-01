package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

/**
 * Response for POST /livestreams/cohostlist.
 * <pre>
 * accepted_user_list → current guests (recyclerCurrentGuests)
 * request_user_list  → pending requests (recyclerGuestRequests)
 * </pre>
 */
public class CohostListResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("streamId")
    private String streamId;

    @SerializedName("type")
    private String type;

    @SerializedName("seat_type")
    private int seatType;

    /** Accepted co-hosts → {@code recyclerCurrentGuests}. */
    @SerializedName(value = "accepted_user_list", alternate = {
            "cohosts", "current_guests", "current", "guests", "accepted"
    })
    private ArrayList<CohostItem> acceptedUserList;

    /** Pending requests → {@code recyclerGuestRequests}. */
    @SerializedName(value = "request_user_list", alternate = {
            "requests", "guest_requests", "pending", "pending_requests", "cohost_requests"
    })
    private ArrayList<CohostItem> requestUserList;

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

    public int getSeatType() {
        return seatType;
    }

    public void setSeatType(int seatType) {
        this.seatType = seatType;
    }

    public ArrayList<CohostItem> getAcceptedUserList() {
        return acceptedUserList;
    }

    public void setAcceptedUserList(ArrayList<CohostItem> acceptedUserList) {
        this.acceptedUserList = acceptedUserList;
    }

    public ArrayList<CohostItem> getRequestUserList() {
        return requestUserList;
    }

    public void setRequestUserList(ArrayList<CohostItem> requestUserList) {
        this.requestUserList = requestUserList;
    }

    /** @deprecated use {@link #getAcceptedUserList()} */
    public ArrayList<CohostItem> getCurrentGuests() {
        return acceptedUserList;
    }

    /** @deprecated use {@link #getRequestUserList()} */
    public ArrayList<CohostItem> getGuestRequests() {
        return requestUserList;
    }

    public static class CohostItem {

        @SerializedName(value = "user_id", alternate = {"_id", "id", "userid"})
        private String userId;

        @SerializedName("user_type")
        private String userType;

        @SerializedName(value = "user_name", alternate = {"username", "name", "full_name"})
        private String userName;

        @SerializedName(value = "user_image", alternate = {"image", "avatar", "profile_image"})
        private String userImage;

        @SerializedName(value = "location", alternate = {"city", "place", "country"})
        private String location;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUserType() {
            return userType;
        }

        public void setUserType(String userType) {
            this.userType = userType;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getUserImage() {
            return userImage;
        }

        public void setUserImage(String userImage) {
            this.userImage = userImage;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }
    }
}
