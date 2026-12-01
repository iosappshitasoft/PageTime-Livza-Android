package com.cashgate.chobi.chobi.home.eventbus;

public class ForYouVideoLike {

    public String VideoId, LikeStatus, LikeCount;

    public ForYouVideoLike(String videoId, String likeStatus, String likeCount) {
        VideoId = videoId;
        LikeStatus = likeStatus;
        LikeCount = likeCount;
    }
}
