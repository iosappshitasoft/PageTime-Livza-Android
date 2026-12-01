
package com.app.pagetime.model;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;

public class StreamDetails implements Serializable {

    @SerializedName("status")
    public String status;

    @SerializedName("message")
    public String message;

    @SerializedName("name")
    public String name;

    @SerializedName("stream_name")
    public String streamName;

    @SerializedName("stream_image")
    public String streamImage;

    @SerializedName("title")
    public String title;

    @SerializedName("posted_by")
    public String postedBy;

    @SerializedName("publisher_id")
    public String publisherId;

    @SerializedName("publisher_name")
    public String publisherName;

    @SerializedName("likes")
    public String likes;

    @SerializedName("watch_count")
    public String watchCount;

    @SerializedName("reported")
    public String reported;

    @SerializedName("stream_thumbnail")
    public String streamThumbnail;

    @SerializedName("user_id")
    public String userId;

    @SerializedName("follow")
    public String follow;

    @SerializedName("hashtags")
    public ArrayList<String> hashTags;

    @SerializedName("publisher_image")
    public String publisherImage;

    @SerializedName("stream_blocked")
    public int streamBlocked;

    @SerializedName("total_gems_count")
    public int total_gems_count;

    @SerializedName("type")
    public String type;

    @SerializedName("stream_id")
    public String streamId;

    @SerializedName("stream_type")
    public String streamType;

    @SerializedName("streamed_on")
    public String streamedOn;

    @SerializedName("invite_link")
    public String inviteLink;

    @SerializedName("playback_url")
    public String playBackUrl;

    @SerializedName("playback_ready")
    public String playBackReady;

    @SerializedName("playback_duration")
    public String playBackDuration;

    @SerializedName("live_viewers")
    public ArrayList<LiveViewers> liveViewers;

    @SerializedName("comments")
    public ArrayList<Comments> commentsList;

    @SerializedName("live_gifts")
    public ArrayList<Gifts> giftList;

    @SerializedName("mode")
    public String mode;

    /** "true" = hearts ON, "false" = hearts OFF (likes disabled). */
    @SerializedName("_toggleLike")
    public String toggleLike;

    /** "true" = mirror stream ON, "false" = mirror OFF. */
    @SerializedName("_toggleMirror")
    public String toggleMirror;

    /** Multi-live: "false" means multi cohost enabled. */
    @SerializedName("multi_disable")
    public String multiDisable;

    @SerializedName("chat_disable")
    public String chatDisable;

    @SerializedName("stream_cohost_list")
    public ArrayList<StreamCohost> streamCohostList;

    public String getToggleLike() {
        return toggleLike;
    }

    public String getMultiDisable() {
        return multiDisable;
    }

    public void setMultiDisable(String multiDisable) {
        this.multiDisable = multiDisable;
    }

    public String getChatDisable() {
        return chatDisable;
    }

    public void setChatDisable(String chatDisable) {
        this.chatDisable = chatDisable;
    }

    @Nullable
    public ArrayList<StreamCohost> getStreamCohostList() {
        return streamCohostList;
    }

    public void setStreamCohostList(ArrayList<StreamCohost> streamCohostList) {
        this.streamCohostList = streamCohostList;
    }

    public void setToggleLike(String toggleLike) {
        this.toggleLike = toggleLike;
    }

    public String getToggleMirror() {
        return toggleMirror;
    }

    public void setToggleMirror(String toggleMirror) {
        this.toggleMirror = toggleMirror;
    }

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStreamName() {
        return streamName;
    }

    public void setStreamName(String streamName) {
        this.streamName = streamName;
    }

    public String getStreamImage() {
        return streamImage;
    }

    public void setStreamImage(String streamImage) {
        this.streamImage = streamImage;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPostedBy() {
        return postedBy;
    }

    public void setPostedBy(String postedBy) {
        this.postedBy = postedBy;
    }

    public String getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(String publisherId) {
        this.publisherId = publisherId;
    }

    public ArrayList<String> getHashTags() {
        return hashTags;
    }

    public void setHashTags(ArrayList<String> hashTags) {
        this.hashTags = hashTags;
    }

    public String getLikes() {
        return likes;
    }

    public void setLikes(String likes) {
        this.likes = likes;
    }

    public String getWatchCount() {
        return watchCount;
    }

    public void setWatchCount(String watchCount) {
        this.watchCount = watchCount;
    }

    public String getReported() {
        return reported;
    }

    public void setReported(String reported) {
        this.reported = reported;
    }

    public String getStreamThumbnail() {
        return streamThumbnail;
    }

    public void setStreamThumbnail(String streamThumbnail) {
        this.streamThumbnail = streamThumbnail;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFollow() {
        return follow;
    }

    public void setFollow(String follow) {
        this.follow = follow;
    }

    public String getPublisherImage() {
        return publisherImage;
    }

    public void setPublisherImage(String publisherImage) {
        this.publisherImage = publisherImage;
    }

    public ArrayList<LiveViewers> getLiveViewers() {
        return liveViewers;
    }

    public void setLiveViewers(ArrayList<LiveViewers> liveViewers) {
        this.liveViewers = liveViewers;
    }

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }


    public int getStreamBlocked() {
        return streamBlocked;
    }

    public void setStreamBlocked(int streamBlocked) {
        this.streamBlocked = streamBlocked;
    }

    public ArrayList<Comments> getCommentsList() {
        return commentsList;
    }

    public void setCommentsList(ArrayList<Comments> commentsList) {
        this.commentsList = commentsList;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStreamId() {
        return streamId;
    }

    public void setStreamId(String streamId) {
        this.streamId = streamId;
    }

    public String getStreamType() {
        return streamType;
    }

    public void setStreamType(String streamType) {
        this.streamType = streamType;
    }

    public String getStreamedOn() {
        return streamedOn;
    }

    public void setStreamedOn(String streamedOn) {
        this.streamedOn = streamedOn;
    }

    public String getInviteLink() {
        return inviteLink;
    }

    public void setInviteLink(String inviteLink) {
        this.inviteLink = inviteLink;
    }

    public String getPlayBackUrl() {
        return playBackUrl;
    }

    public void setPlayBackUrl(String playBackUrl) {
        this.playBackUrl = playBackUrl;
    }

    public String getPlayBackReady() {
        return playBackReady;
    }

    public void setPlayBackReady(String playBackReady) {
        this.playBackReady = playBackReady;
    }

    public String getPlayBackDuration() {
        return playBackDuration;
    }

    public void setPlayBackDuration(String playBackDuration) {
        this.playBackDuration = playBackDuration;
    }

    public ArrayList<Gifts> getGiftList() {
        return giftList;
    }

    public void setGiftList(ArrayList<Gifts> giftList) {
        this.giftList = giftList;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }


    public int getTotal_gems_count() {
        return total_gems_count;
    }

    public void setTotal_gems_count(int total_gems_count) {
        this.total_gems_count = total_gems_count;
    }

    public class LiveViewers implements Serializable {

        @SerializedName("user_id")
        public String userId;

        @SerializedName("user_name")
        public String userName;

        @SerializedName("user_image")
        public String userImage;

        @SerializedName("subscriber_on")
        public String subscriberOn;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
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

        public String getSubscriberOn() {
            return subscriberOn;
        }

        public void setSubscriberOn(String subscriberOn) {
            this.subscriberOn = subscriberOn;
        }


        @Override
        public boolean equals(@Nullable Object object) {
            boolean result = false;
            if (object == null || object.getClass() != getClass()) {
                result = false;
            } else {
                LiveViewers method = (LiveViewers) object;
                if (this.userId.equals(method.getUserId())) {
                    result = true;
                }
            }
            return result;
        }

        @Override
        public int hashCode() {
            int hash = 3;
            hash = 7 * hash + this.userId.hashCode();
            return hash;
        }
    }

    public class Comments implements Serializable {
        @SerializedName("type")
        public String type;

        @SerializedName("user_id")
        public String userId;

        @SerializedName(value = "user_name", alternate = {"username"})
        public String userName;

        @SerializedName("user_image")
        public String userImage;

        @SerializedName("stream_name")
        public String streamName;

        @SerializedName("commented_on")
        public String commentedOn;

        @SerializedName("message")
        public String message;

        @SerializedName("comment")
        public String commentText;

        @SerializedName("gift_id")
        public String giftId;

        @SerializedName("gift_title")
        public String giftTitle;

        @SerializedName("gift_icon")
        public String giftIcon;

        @SerializedName("receiver_name")
        public String receiverName;

        @SerializedName("sender_name")
        public String senderName;

        @SerializedName("like_color")
        public String likeColor;

        @SerializedName("time")
        public String time;

        @SerializedName("sticker_id")
        public String stickerid;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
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

        public String getStreamName() {
            return streamName;
        }

        public void setStreamName(String streamName) {
            this.streamName = streamName;
        }

        public String getCommentedOn() {
            return commentedOn;
        }

        public void setCommentedOn(String commentedOn) {
            this.commentedOn = commentedOn;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getCommentText() {
            return commentText;
        }

        public void setCommentText(String commentText) {
            this.commentText = commentText;
        }

        public String getGiftId() {
            return giftId;
        }

        public void setGiftId(String giftId) {
            this.giftId = giftId;
        }

        public String getGiftTitle() {
            return giftTitle;
        }

        public void setGiftTitle(String giftTitle) {
            this.giftTitle = giftTitle;
        }

        public String getGiftIcon() {
            return giftIcon;
        }

        public void setGiftIcon(String giftIcon) {
            this.giftIcon = giftIcon;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public void setReceiverName(String receiverName) {
            this.receiverName = receiverName;
        }

        public String getSenderName() {
            return senderName;
        }

        public void setSenderName(String senderName) {
            this.senderName = senderName;
        }

        public String getLikeColor() {
            return likeColor;
        }

        public void setLikeColor(String likeColor) {
            this.likeColor = likeColor;
        }

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }

        //added for stickers---------------------------------------------

        public void setStickerId(String giftIcon) {
            this.stickerid = stickerid;
        }

        public String getstickerID() {
            return stickerid;
        }

    }

    public class Gifts implements Serializable {
        @SerializedName("type")
        public String type;

        @SerializedName("user_id")
        public String userId;

        @SerializedName("user_name")
        public String userName;

        @SerializedName("user_image")
        public String userImage;

        @SerializedName("stream_name")
        public String streamName;

        @SerializedName("time")
        public String time;

        @SerializedName("gift_id")
        public String giftId;

        @SerializedName("gift_title")
        public String giftTitle;

        @SerializedName("gift_icon")
        public String giftIcon;

        @SerializedName("gems_count")
        public int gemsCount;

        @SerializedName("sender_name")
        public String senderName;

        @SerializedName("receiver_name")
        public String receiverName;

        @SerializedName("animation_url")
        public String animationUrl;

        @SerializedName("gft_mp4_url")
        public String gftMp4Url;

        @SerializedName("icon_type")
        public String iconType;

        @SerializedName("sticker_id")
        public String stickerid;


        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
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

        public String getStreamName() {
            return streamName;
        }

        public void setStreamName(String streamName) {
            this.streamName = streamName;
        }

        public String getGiftId() {
            return giftId;
        }

        public void setGiftId(String giftId) {
            this.giftId = giftId;
        }

        public String getGiftTitle() {
            return giftTitle;
        }

        public void setGiftTitle(String giftTitle) {
            this.giftTitle = giftTitle;
        }

        public String getGiftIcon() {
            return giftIcon;
        }

        public void setGiftIcon(String giftIcon) {
            this.giftIcon = giftIcon;
        }

        public int getGemsCount() {
            return gemsCount;
        }

        public void setGemsCount(int gemsCount) {
            this.gemsCount = gemsCount;
        }

        public String getSenderName() {
            return senderName;
        }

        public void setSenderName(String senderName) {
            this.senderName = senderName;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public void setReceiverName(String receiverName) {
            this.receiverName = receiverName;
        }

        public String getAnimationUrl() {
            return animationUrl;
        }

        public void setAnimationUrl(String animationUrl) {
            this.animationUrl = animationUrl;
        }

        public String getGftMp4Url() {
            return gftMp4Url;
        }

        public void setGftMp4Url(String gftMp4Url) {
            this.gftMp4Url = gftMp4Url;
        }

        public String getIconType() {
            return iconType;
        }

        public void setIconType(String iconType) {
            this.iconType = iconType;
        }

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }


        // added for stickers
        public String getstickerId() {
            return stickerid;
        }

        public void setStickerId(String giftIcon) {
            this.stickerid = stickerid;
        }
    }

    /** Multi-live cohost entry from {@code stream_cohost_list}. */
    public static class StreamCohost implements Serializable {

        @SerializedName("user_id")
        public String userId;

        @SerializedName("user_type")
        public String userType;

        @SerializedName("user_name")
        public String userName;

        @SerializedName("gem_earned")
        public int gemEarned;

        @SerializedName("user_image")
        public String userImage;

        @SerializedName("verified_user")
        public String verifiedUser;

        public String getUserId() {
            return userId;
        }

        public String getUserType() {
            return userType;
        }

        public String getUserName() {
            return userName;
        }

        public int getGemEarned() {
            return gemEarned;
        }

        public String getUserImage() {
            return userImage;
        }

        public String getVerifiedUser() {
            return verifiedUser;
        }
    }
}

