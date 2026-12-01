package com.app.pagetime.pagetime.ZegoLivestream.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Response for POST livestreams/streamendsummary.
 */
public class StreamEndSummaryResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("stream_duration")
    private String streamDuration;

    @SerializedName("publisher_image")
    private String publisherImage;

    @SerializedName("diamonds")
    private int diamonds;

    @SerializedName("viewers")
    private int viewers;

    @SerializedName("hearts")
    private int hearts;

    @SerializedName("viewers_list")
    private List<ViewerItem> viewersList;

    public String getStatus() {
        return status;
    }

    public String getStreamDuration() {
        return streamDuration;
    }

    public String getPublisherImage() {
        return publisherImage;
    }

    public int getDiamonds() {
        return diamonds;
    }

    public int getViewers() {
        return viewers;
    }

    public int getHearts() {
        return hearts;
    }

    public List<ViewerItem> getViewersList() {
        return viewersList != null ? viewersList : new ArrayList<>();
    }

    public static class ViewerItem {
        @SerializedName("name")
        private String name;

        @SerializedName("location")
        private String location;

        @SerializedName("image")
        private String image;

        public String getName() {
            return name;
        }

        public String getLocation() {
            return location;
        }

        public String getImage() {
            return image;
        }
    }
}
