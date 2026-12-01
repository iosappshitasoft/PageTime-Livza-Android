package com.app.pagetime.pagetime.ZegoLivestream.model;

/**
 * Viewer row for Stream Ended list.
 */
public class StreamEndedViewerModel {

    private String name;
    private String subtitle;
    private String imageUrl;
    private String initial;
    private int initialBgColor;

    public StreamEndedViewerModel() {
    }

    public StreamEndedViewerModel(String name, String subtitle, String imageUrl) {
        this.name = name;
        this.subtitle = subtitle;
        this.imageUrl = imageUrl;
    }

    public StreamEndedViewerModel(String name, String subtitle, String initial, int initialBgColor) {
        this.name = name;
        this.subtitle = subtitle;
        this.initial = initial;
        this.initialBgColor = initialBgColor;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getInitial() {
        return initial;
    }

    public void setInitial(String initial) {
        this.initial = initial;
    }

    public int getInitialBgColor() {
        return initialBgColor;
    }

    public void setInitialBgColor(int initialBgColor) {
        this.initialBgColor = initialBgColor;
    }

    public boolean hasImage() {
        return imageUrl != null && !imageUrl.trim().isEmpty();
    }

    public boolean hasInitial() {
        return initial != null && !initial.trim().isEmpty();
    }
}
