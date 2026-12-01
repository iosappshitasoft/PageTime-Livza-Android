package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StreamersListResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("result")
    private List<Streamer> result;

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public List<Streamer> getResult() { return result; }

    public static class Streamer {
        @SerializedName(value = "host_id", alternate = {"hostId", "publisher_id", "publisherId", "user_id", "userid", "_id", "id"})
        private String hostId;

        @SerializedName(value = "host_name", alternate = {"hostName", "posted_by", "postedBy", "publisher_name", "publisherName", "user_name", "userName", "username", "name"})
        private String hostName;

        @SerializedName(value = "host_Image", alternate = {"host_image", "hostImage", "publisher_image", "publisherImage", "user_image", "userImage", "image", "avatar", "profile_image", "user_avatar"})
        private String hostImage;

        @SerializedName(value = "streamname", alternate = {"stream_name", "streamName", "channel_name", "stream_id", "streamId"})
        private String streamname;

        @SerializedName("watch_count")
        private String watchCount;

        public String getHostId() {
            return !android.text.TextUtils.isEmpty(hostId) ? hostId : "";
        }

        public String getHostName() {
            return !android.text.TextUtils.isEmpty(hostName) ? hostName : "";
        }

        public String getHostImage() {
            return !android.text.TextUtils.isEmpty(hostImage) ? hostImage : "";
        }

        public String getStreamname() {
            return !android.text.TextUtils.isEmpty(streamname) ? streamname : "";
        }

        public String getPublisherId() { return getHostId(); }
        public String getPostedBy() { return getHostName(); }
        public String getPublisherImage() { return getHostImage(); }
        public String getStreamName() { return getStreamname(); }
        public String getWatchCount() { return watchCount; }
    }
}
