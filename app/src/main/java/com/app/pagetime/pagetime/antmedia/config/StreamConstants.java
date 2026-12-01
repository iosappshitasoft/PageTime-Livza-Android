package com.app.pagetime.pagetime.antmedia.config;

public class StreamConstants {
    public static final String TAG_RECEIVER_STICKERS = "_receiver_stickers";
    public static final String TAG_STREAM_ID = "stream_id";
    public static final String TAG_STREAM_NAME = "stream_name";
    public static final String TAG_STREAM_TOKEN = "stream_token";
    public static final String TAG_STREAM_IMAGE = "stream_image";
    public static final String TAG_DURATION = "duration";
    public static final String TAG_PUBLISHER_NAME = "posted_name";
    public static final String TAG_PUBLISHER_ID = "publisher_id";
    public static final String TAG_RECORDING = "recording";
    public static final String TAG_LENS_FACING = "lens_facing";
    public static String[] LIKE_COLOR = {"#05AC90", "#AC5b05", "#AC1905",
            "#AC0577", "#8305AC", "#0563aC", "#7BAC05"};
    public static final String TAG_WATCH_COUNT = "watch_count";
    public static final String TAG_LIKES = "likes";
    public static final String TAG_TITLE = "title";
    public static final String TAG_NAME = "name";
    public static final String TAG_VIDEOS_COUNT = "videos_count";
    public static final String TAG_VIEWS_COUNT = "views_count";
    public static final String TAG_PLAYBACK_URL = "playback_url";
    public static final String TAG_STREAM_DATA = "stream_data";
    public static final String TAG_HASHTAGS = "hashtags";
    public static final String TAG_MODE = "mode";
    public static final String TAG_GROUP_MEMBERS = "group_members";
    public static final String TAG_GROUP_MEMBERS_ID = "group_members_id";
    public static final String TAG_INVITE_LINK = "invite_link";
    public static final String TAG_PUBLIC = "public";
    public static final String TAG_PRIVATE = "private";
    public static final String TAG_TOKEN = "token";
    public static final String TAG_TIME = "time";

    public static final long FADE_DURATION = 1000;
    public static final int DELETE_REQUEST_CODE = 503;
    public static final int LIVE_STATUS_UPDATE_CODE = 504;

    /*Socket Key*/
    public static final String TAG_JOIN_STREAM = "_joinStream";
    public static final String TAG_PUBLISH_STREAM = "_publishStream";
    public static final String TAG_SUBSCRIBE_STREAM = "_subscribeStream";
    public static final String TAG_UNSUBSCRIBE_STREAM = "_unsubscribeStream";
    public static final String TAG_LIKED = "liked";
    public static final String TAG_LIKE_COLOR = "like_color";
    public static final String TAG_STREAM_JOINED = "joined";
    public static final String TAG_SEND_MESSAGE = "_sendMsg";
    public static final String TAG_MESSAGE_RECEIVED = "_msgReceived";
    public static final String TAG_USER_JOINED = "_userJoined";
    public static final String TAG_USER_JOINED_LISTENER = "userJoinedListener";
    public static final String TAG_TOGGLE_LIKE = "_toggleLike";
    public static final String TAG_TOGGLE_LIKE_LISTENER = "toggleLikeListener";
    public static final String TAG_LIKE_DISABLE = "like_disable";
    public static final String TAG_TOGGLE_MIRROR = "_toggleMirror";
    public static final String TAG_TOGGLE_MIRROR_LISTENER = "toggleMirrorListener";
    public static final String TAG_MIRROR_DISABLE = "mirror_disable";
    public static final String TAG_VIEW_COUNT = "view_count";
    public static final String TAG_VIEWERS_LIST = "viewers_list";
    public static final String TAG_SUBSCRIBER_LEFT = "_subscriberLeft";
    public static final String TAG_STREAM_INFO = "_streamInfo";
    public static final String TAG_STREAM_BLOCKED = "_streamBlocked";
    public static final String TAG_GET_STREAM_INFO = "_getstreamInfo";
    public static final String TAG_START_RECORD = "_startRecordStream";
    public static final String TAG_GIFT_FROM = "gift_from";
    public static final String TAG_GIFT_TO = "gift_to";
    public static final String TAG_SEND_GIFT = "_sendGift";

    /** Multi-live cohost socket keys (PageTime max 9 users). */
    public static final String TAG_TO_USER_ID = "to_user_id";
    public static final String TAG_COHOST_STREAM_ID = "cohost_streamId";
    public static final String TAG_USER_TYPE = "user_type";
    public static final String TAG_USER_TYPE_COHOST = "cohost";
    public static final String TAG_USER_TYPE_HOST = "host";
    public static final String TAG_USER_TYPE_VIEWER = "viewer";
    public static final String TAG_MULTI_DISABLE = "multi_disable";
    public static final String TAG_CHAT_DISABLE = "chat_disable";
    public static final String TAG_TYPE_MULTIPLE = "multiple";
    public static final String TAG_TYPE_SINGLE = "single";

    /** Multi-live remove / decline sockets. */
    public static final String TAG_COHOST_REMOVE = "_cohost_remove";
    public static final String TAG_COHOST_REMOVED = "_cohostRemoved";
    public static final String TAG_COHOST_REMOVED_ALT = "cohostRemoved";
    public static final String TAG_COHOST_LEFT_LISTENER = "cohostLeftListener";
    public static final String TAG_COHOST_DECLINED_RESPONSE = "_cohostDeclinedResponse";
    public static final String TAG_COHOST_DECLINED_RESPONSE_ALT = "cohostDeclinedResponse";
    public static final String TAG_REMOVE_ALL_COHOST_REQUESTS = "_remove_all_cohost_requests";
    public static final String TAG_REMOVE_ALL_COHOST_REQUESTS_EVT = "_removeAllCohostRequests";
    public static final String TAG_ALL_COHOST_REQUESTS_REMOVED = "_allCohostRequestsRemoved";
    public static final String TYPE_COHOST_REMOVE = "cohost_remove";
    public static final String TYPE_COHOST_REJECTED = "cohost_rejected";
    public static final String TYPE_COHOST_DECLINED = "cohost_declined";

    public static final String TAG_START_BATTLE = "_startBattle";
    public static final String TAG_START_BATTLE_LISTENER = "_startBattleListener";
    public static final String TAG_ACCEPT_BATTLE = "_acceptBattle";
    public static final String TAG_ACCEPT_BATTLE_LISTENER = "acceptListener";
    public static final String TAG_DECLINEMATCH = "_declinematch";
    public static final String TAG_DECLINEMATCH_LISTENER = "declinematchlistener";
    public static final String TAG_END_BATTLE = "_endBattle";
    public static final String TAG_END_BATTLE_LISTENER = "endBattleListener";
    public static final String TAG_GET_PK_STREAM_INFO = "_getpkstreamInfo";
    public static final String TAG_PK_STREAM_INFO = "pkstreamInfo";
}
