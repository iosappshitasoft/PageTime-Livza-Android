package com.cashgate.chobi.addon.livestream.external.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StreamDetails2  {

@SerializedName("status")
public String status;

@SerializedName("stream_type")
public String streamType;

@SerializedName("result")
public List<ResultItem> result;

public static class ResultItem {
    @SerializedName("status")
    public String status;

    @SerializedName("streamblock")
    public String streamblock;

    @SerializedName("streamkickout")
    public String streamkickout;

    @SerializedName("stream_id")
    public String streamId;

    @SerializedName("battle_start_time")
    public String battleStartTime;

    @SerializedName("battle_choosed_duration")
    public Integer battleChoosedDuration;

    @SerializedName("battle_started")
    public Boolean battleStarted;

    @SerializedName("name")
    public String name;

    @SerializedName("type")
    public String type;

    @SerializedName("stream_cohost_list")
    public List<StreamCohost> streamCohostList;

    @SerializedName("battle_streamer_list")
    public List<BattleStreamer> battleStreamerList;

    @SerializedName("total_gem_earning")
    public Integer totalGemEarning;

    @SerializedName("mode")
    public String mode;

    @SerializedName("group_members")
    public List<Object> groupMembers;

    @SerializedName("title")
    public String title;

    @SerializedName("posted_by")
    public String postedBy;

    @SerializedName("publisher_id")
    public String publisherId;

    @SerializedName("likes")
    public String likes;

    @SerializedName("mixstream_name")
    public String mixstreamName;

    @SerializedName("total_like_count")
    public Integer totalLikeCount;

    @SerializedName("stream_thumbnail")
    public String streamThumbnail;

    @SerializedName("publisher_image")
    public String publisherImage;

    @SerializedName("verified_user")
    public String verifiedUser;

    @SerializedName("stream_type")
    public String streamType;

    @SerializedName("invite_link")
    public String inviteLink;

    @SerializedName("level")
    public Integer level;

    @SerializedName("pk_disable")
    public String pkDisable;

    @SerializedName("chat_disable")
    public String chatDisable;

    @SerializedName("multi_disable")
    public String multiDisable;

    @SerializedName("last_gifted_date")
    public String lastGiftedDate;

    @SerializedName("mixlayout")
    public Mixlayout mixlayout;

    @SerializedName("live_viewers")
    public List<LiveViewer> liveViewers;

    @SerializedName("watch_count")
    public String watchCount;

    @SerializedName("comments")
    public List<Object> comments;

    @SerializedName("live_gifts")
    public List<LiveGift> liveGifts;
}

public static class StreamCohost {
    @SerializedName("user_id")
    public String userId;

    @SerializedName("user_type")
    public String userType;

    @SerializedName("user_name")
    public String userName;

    @SerializedName("gem_earned")
    public Integer gemEarned;

    @SerializedName("user_image")
    public String userImage;

    @SerializedName("verified_user")
    public String verifiedUser;
}

public static class BattleStreamer {
    @SerializedName("user_id")
    public String userId;

    @SerializedName("user_name")
    public String userName;

    @SerializedName("gem_earned")
    public Integer gemEarned;

    @SerializedName("blast_like_gems")
    public Integer blastLikeGems;

    @SerializedName("twox_gems")
    public Integer twoxGems;

    @SerializedName("threex_gems")
    public Integer threexGems;

    @SerializedName("user_image")
    public String userImage;

    @SerializedName("verified_user")
    public String verifiedUser;
}

public static class Mixlayout {
    @SerializedName("A")
    public MixItem A;

    @SerializedName("B")
    public MixItem B;
}

public static class MixItem {
    @SerializedName("stream_id")
    public String streamId;

    @SerializedName("stream_name")
    public String streamName;
}

public static class LiveViewer {
    @SerializedName("user_id")
    public String userId;

    @SerializedName("user_name")
    public String userName;

    @SerializedName("user_image")
    public String userImage;

    @SerializedName("user_type")
    public String userType;

    @SerializedName("subscribe_on")
    public String subscribeOn;
}

public static class LiveGift {
    @SerializedName("socket_id")
    public String socketId;

    @SerializedName("gift_from")
    public String giftFrom;

    @SerializedName("gift_to")
    public String giftTo;

    @SerializedName("gems_count")
    public Integer gemsCount;

    @SerializedName("gift_id")
    public String giftId;

    @SerializedName("gift_count")
    public Integer giftCount;

    @SerializedName("battle_id")
    public String battleId;

    @SerializedName("gems_earnings")
    public Integer gemsEarnings;

    @SerializedName("gift_title")
    public String giftTitle;

    @SerializedName("gift_icon")
    public String giftIcon;

    @SerializedName("pk_gift")
    public String pkGift;

    @SerializedName("verified_user")
    public String verifiedUser;

    @SerializedName("text_color")
    public String textColor;

    @SerializedName("user_level")
    public String userLevel;

    @SerializedName("last_gifted_date")
    public String lastGiftedDate;

    @SerializedName("live_type")
    public String liveType;

    @SerializedName("icon_type")
    public String iconType;

    @SerializedName("type")
    public String type;

    @SerializedName("user_id")
    public String userId;

    @SerializedName("user_name")
    public String userName;

    @SerializedName("user_image")
    public String userImage;

    @SerializedName("host_id")
    public String hostId;

    @SerializedName("stream_name")
    public String streamName;

    @SerializedName("channel_name")
    public String channelName;

    @SerializedName("receiver_name")
    public String receiverName;

    @SerializedName("opponent_channel_name")
    public String opponentChannelName;

    @SerializedName("gift_to_user_type")
    public String giftToUserType;

    @SerializedName("pkhost1stream_name")
    public String pkhost1streamName;

    @SerializedName("pkhost2stream_name")
    public String pkhost2streamName;

    @SerializedName("gift_totalearning")
    public Integer giftTotalearning;

    @SerializedName("gft_html_icon")
    public String gftHtmlIcon;

    @SerializedName("gft_html_wav")
    public String gftHtmlWav;

    @SerializedName("svgatype_url")
    public String svgatypeUrl;
}
}