
package com.cashgate.chobi.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cashgate.chobi.Zego.Model.LeaderBoardUser;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class StreamEndModel implements Serializable {


    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("duration_time")
    @Expose
    private String duration_time;

    @SerializedName("viewers_count")
    @Expose
    private String viewers_count;

    @SerializedName("received_gems_count")
    @Expose
    private String received_gems_count;

    @SerializedName("new_followers")
    @Expose
    private String new_followers;

    @SerializedName("publisher_image")
    @Expose
    private String publisher_image;


    @SerializedName("stream_title")
    @Expose
    private String stream_title;

    @SerializedName("gifters")
    @Expose
    private String gifters;

    @SerializedName("playback_url")
    @Expose
    private String playback_url;

    @SerializedName("playback_thumbnail")
    @Expose
    private String playback_thumbnail;

    @SerializedName("top_viewers")
    List<top_viewers> top_viewers;

    @SerializedName("live_creators")
    List<Live_creators> Live_creators;

    public String getStream_title() {
        return stream_title;
    }

    public void setStream_title(String stream_title) {
        this.stream_title = stream_title;
    }

    public String getPublisher_image() {
        return publisher_image;
    }

    public void setPublisher_image(String publisher_image) {
        this.publisher_image = publisher_image;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDuration_time() {
        return duration_time;
    }

    public void setDuration_time(String duration_time) {
        this.duration_time = duration_time;
    }

    public String getViewers_count() {
        return viewers_count;
    }

    public void setViewers_count(String viewers_count) {
        this.viewers_count = viewers_count;
    }

    public String getReceived_gems_count() {
        return received_gems_count;
    }

    public void setReceived_gems_count(String received_gems_count) {
        this.received_gems_count = received_gems_count;
    }

    public String getNew_followers() {
        return new_followers;
    }

    public void setNew_followers(String new_followers) {
        this.new_followers = new_followers;
    }

    public String getGifters() {
        return gifters;
    }

    public void setGifters(String gifters) {
        this.gifters = gifters;
    }

    public String getPlayback_url() {
        return playback_url;
    }

    public void setPlayback_url(String playback_url) {
        this.playback_url = playback_url;
    }

    public String getPlayback_thumbnail() {
        return playback_thumbnail;
    }

    public void setPlayback_thumbnail(String playback_thumbnail) {
        this.playback_thumbnail = playback_thumbnail;
    }

    public List<top_viewers> getTop_viewers() {
        return top_viewers;
    }

    public void setTop_viewers(List<top_viewers> top_viewers) {
        this.top_viewers = top_viewers;
    }

    public List<Live_creators> getLive_creators() {
        return Live_creators;
    }

    public void setLive_creators(List<Live_creators> live_creators) {
        Live_creators = live_creators;
    }

    public static class top_viewers implements Parcelable {

        @SerializedName("user_id")
        @Expose
        private String user_id;

        @SerializedName("user_image")
        @Expose
        private String user_image;

        @SerializedName("user_name")
        @Expose
        private String user_name;

        @SerializedName("follow")
        @Expose
        private String follow;

        protected top_viewers(Parcel in) {
            user_id = in.readString();
            user_image = in.readString();
            user_name = in.readString();
            follow = in.readString();
        }

        public static final Creator<top_viewers> CREATOR = new Creator<top_viewers>() {
            @Override
            public top_viewers createFromParcel(Parcel in) {
                return new top_viewers(in);
            }

            @Override
            public top_viewers[] newArray(int size) {
                return new top_viewers[size];
            }
        };

        public String getUser_id() {
            return user_id;
        }

        public void setUser_id(String user_id) {
            this.user_id = user_id;
        }

        public String getUser_image() {
            return user_image;
        }

        public void setUser_image(String user_image) {
            this.user_image = user_image;
        }

        public String getUser_name() {
            return user_name;
        }

        public void setUser_name(String user_name) {
            this.user_name = user_name;
        }

        public String getFollow() {
            return follow;
        }

        public void setFollow(String follow) {
            this.follow = follow;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(@NonNull Parcel parcel, int i) {
            parcel.writeString(user_id);
            parcel.writeString(user_image);
            parcel.writeString(user_name);
            parcel.writeString(follow);
        }
    }

    public static class Live_creators implements Parcelable {

        @SerializedName("verified_user")
        @Expose
        private String verified_user;

        @SerializedName("level")
        @Expose
        private String level;

        @SerializedName("user_id")
        @Expose
        private String user_id;

        @SerializedName("user_name")
        @Expose
        private String user_name;

        @SerializedName("follow")
        @Expose
        private String follow;

        @SerializedName("user_image")
        @Expose
        private String user_image;

        protected Live_creators(Parcel in) {
            verified_user = in.readString();
            level = in.readString();
            user_id = in.readString();
            user_name = in.readString();
            follow = in.readString();
            user_image = in.readString();
        }

        public static final Creator<Live_creators> CREATOR = new Creator<Live_creators>() {
            @Override
            public Live_creators createFromParcel(Parcel in) {
                return new Live_creators(in);
            }

            @Override
            public Live_creators[] newArray(int size) {
                return new Live_creators[size];
            }
        };

        public String getVerified_user() {
            return verified_user;
        }

        public void setVerified_user(String verified_user) {
            this.verified_user = verified_user;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public String getUser_id() {
            return user_id;
        }

        public void setUser_id(String user_id) {
            this.user_id = user_id;
        }

        public String getUser_name() {
            return user_name;
        }

        public void setUser_name(String user_name) {
            this.user_name = user_name;
        }

        public String getFollow() {
            return follow;
        }

        public void setFollow(String follow) {
            this.follow = follow;
        }

        public String getUser_image() {
            return user_image;
        }

        public void setUser_image(String user_image) {
            this.user_image = user_image;
        }



        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(@NonNull Parcel dest, int i) {
            dest.writeString(verified_user);
            dest.writeString(level);
            dest.writeString(user_id);
            dest.writeString(user_name);
            dest.writeString(follow);
            dest.writeString(user_image);
        }
    }

}