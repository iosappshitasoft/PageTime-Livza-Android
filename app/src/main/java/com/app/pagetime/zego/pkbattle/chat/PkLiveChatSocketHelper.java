package com.app.pagetime.zego.pkbattle.chat;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.Gift;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.pagetime.socket.SocketIO;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.zego.pkbattle.gifts.PkLiveGiftUrls;
import com.github.nkzawa.emitter.Emitter;
import com.github.nkzawa.socketio.client.Socket;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Live chat/likes over Socket.IO ({@code _sendMsg} / {@code _msgReceived}).
 * Host joins with {@code _publishStream}, viewer with {@code _subscribeStream}
 * (same as PublishActivity / SubscribeActivity) so room broadcasts are received.
 * User join: {@code _userJoined} / {@code userJoinedListener}.
 */
public class PkLiveChatSocketHelper {

    private static final String TAG = "PkLiveChatSocket";

    public static final String TYPE_COMMENT = "comment";
    public static final String TYPE_LIKED = StreamConstants.TAG_LIKED;
    public static final String TYPE_COHOST_REQUEST = "cohost_request";
    public static final String TYPE_COHOST_ACCEPTED = "cohost_accepted";
    public static final String TYPE_COHOST_REJECTED = StreamConstants.TYPE_COHOST_REJECTED;
    public static final String TYPE_COHOST_REMOVE = StreamConstants.TYPE_COHOST_REMOVE;
    public static final String TYPE_COHOST_DECLINED = StreamConstants.TYPE_COHOST_DECLINED;
    public static final String KEY_USERNAME = "username";

    public interface Listener {
        void onCommentReceived(String userId, String username, String message, String userImage);

        void onLikeReceived(String userId, String likeColor);

        void onUserJoined(String userName, String viewCount, List<PkLiveViewerAvatar> viewers);

        /**
         * Viewer requested to join as co-host / guest
         * ({@code _msgReceived} type {@code cohost_request}).
         */
        default void onCohostRequestReceived(String userId, String username,
                                             String userImage, String message) {
        }

        /**
         * Host accepted a guest ({@code _msgReceived} type {@code cohost_accepted}).
         *
         * @param fromUserId      host / publisher id ({@code user_id})
         * @param toUserId        accepted guest id ({@code to_user_id})
         * @param cohostStreamId  server sub-stream id ({@code cohost_streamId})
         */
        default void onCohostAccepted(String fromUserId, String toUserId, String cohostStreamId) {
        }

        /**
         * Host removed an accepted cohost ({@code _cohostRemoved} / {@code cohost_remove}).
         *
         * @param fromUserId host id
         * @param toUserId   removed cohost id
         */
        default void onCohostRemoved(String fromUserId, String toUserId) {
        }

        /** Pending request declined / rejected for {@code toUserId}. */
        default void onCohostDeclined(String fromUserId, String toUserId) {
        }

        default void onMicStatusReceived(String userId, boolean open) {
        }

        default void onCohostLeftReceived(String userId) {
        }

        default void onLiveEndedReceived() {
        }

        /** Host cleared all pending cohost requests. */
        default void onAllCohostRequestsRemoved() {
        }

        /** {@code toggleOn == true} means Hearts switch ON (likes allowed). */
        default void onToggleLike(boolean toggleOn) {
        }

        /** {@code toggleOn == true} means Mirror switch ON. */
        default void onToggleMirror(boolean toggleOn) {
        }

        /**
         * Incoming live gift broadcast ({@code _sendGift}).
         *
         * @param gift         parsed gift (icon / mp4 / title)
         * @param fromUserId   gift_from / sender_id
         * @param senderName   sender_name / user_name
         * @param receiverName receiver_name (host)
         * @param earnedGem    stream earned gems from payload {@code earned_gem} (−1 if absent)
         */
        default void onGiftReceived(Gift gift, String fromUserId,
                                    String senderName, String receiverName,
                                    long earnedGem) {
        }

        /** Gift send confirmed — optional total gems update. */
        default void onGiftSendSucceeded(long totalGems) {
        }

        default void onGiftSendFailed(String message) {
        }

        /** Incoming battle invite over socket (_sendMsg type=battle). */
        default void onBattleInviteReceived(String fromUserId, String senderName, String senderImage, String fromStreamName) {
        }

        /** Incoming start battle event over socket (_startBattleListener / startBattleListener). */
        default void onStartBattleReceived(JSONObject data) {
        }

        /** Incoming battle accept event over socket (acceptListener / _acceptBattle). */
        default void onAcceptBattleReceived(JSONObject data) {
        }

        /** Incoming battle decline event over socket (declinematchlistener / _declinematch). */
        default void onDeclineBattleReceived(JSONObject data) {
        }
    }

    private final String streamName;
    private final Listener listener;
    private final boolean isHost;
    private SocketIO socketIO;
    private Socket mSocket;
    private boolean released;
    private boolean joinedRoom;
    private boolean userJoinedEmitted;
    /** When true, wait for Activity to call {@link #emitUserJoined()} after chat history loads. */
    private boolean deferUserJoinedEmit;
    private boolean userJoinedEmitPending;
    /** Drop duplicate "_sendGift" / room echoes within a short window. */
    @Nullable
    private String lastGiftDedupeKey;
    private long lastGiftDedupeAtMs;
    private final Emitter.Listener msgReceivedListener;
    private final Emitter.Listener userJoinedListener;
    private final Emitter.Listener toggleLikeListener;
    private final Emitter.Listener toggleMirrorListener;
    private final Emitter.Listener sendGiftListener;
    private final Emitter.Listener giftSucceedListener;
    private final Emitter.Listener giftFailedListener;
    private final Emitter.Listener cohostRemovedListener;
    private final Emitter.Listener cohostDeclinedListener;
    private final Emitter.Listener removeAllCohostRequestsListener;
    private final Emitter.Listener micStatusListener;
    private final Emitter.Listener startBattleListener;
    private final Emitter.Listener acceptBattleListener;
    private final Emitter.Listener declineBattleListener;
    private final Emitter.Listener onConnectListener;

    public PkLiveChatSocketHelper(Context context, String streamName, boolean isHost, Listener listener) {
        this(context, streamName, isHost, false, listener);
    }

    public PkLiveChatSocketHelper(Context context, String streamName, boolean isHost,
                                  boolean deferUserJoinedEmit, Listener listener) {
        this.streamName = streamName != null ? streamName : "";
        this.isHost = isHost;
        this.deferUserJoinedEmit = deferUserJoinedEmit;
        this.listener = listener;

        this.msgReceivedListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            Log.e(TAG, "PkLiveChatSocketHelper: "+new Gson().toJson(data));
            if (data == null) {
                Log.w(TAG, "_msgReceived unparsed args=" + (args == null ? "null" : args.length));
                return;
            }
            String type = data.optString(Constants.TAG_TYPE);
            String incomingStream = data.optString(StreamConstants.TAG_STREAM_NAME);
            boolean isGiftType = "gift".equalsIgnoreCase(type) || data.has("gift_id") || data.has("earned_gem");
            boolean isBattleType = "battle".equalsIgnoreCase(type);

            if (!isBattleType && !isGiftType && !TextUtils.isEmpty(this.streamName) && !TextUtils.isEmpty(incomingStream) && !TextUtils.equals(this.streamName, incomingStream)) {
                Log.w(TAG, "_msgReceived skipped stream mismatch local=" + this.streamName + " remote=" + incomingStream);
                return;
            }

            Log.e(TAG, "_msgReceived: " + data);
            if (TYPE_COMMENT.equalsIgnoreCase(type) || Constants.TAG_TEXT.equalsIgnoreCase(type)) {
                String username = data.optString(KEY_USERNAME);
                if (TextUtils.isEmpty(username)) {
                    username = data.optString(Constants.TAG_USER_NAME);
                }
                this.listener.onCommentReceived(
                        data.optString(Constants.TAG_USER_ID),
                        username,
                        data.optString(Constants.TAG_MESSAGE),
                        data.optString(Constants.TAG_USER_IMAGE));
            } else if (TYPE_LIKED.equalsIgnoreCase(type)) {
                this.listener.onLikeReceived(
                        data.optString(Constants.TAG_USER_ID),
                        data.optString(StreamConstants.TAG_LIKE_COLOR));
            } else if ("gift".equalsIgnoreCase(type) || isGiftType) {
                Log.e(TAG, "msgReceived gift handled: " + data);
                dispatchGiftReceived(data);
            } else if (TYPE_COHOST_REQUEST.equalsIgnoreCase(type)) {
                String username = data.optString(Constants.TAG_USER_NAME);
                if (TextUtils.isEmpty(username)) {
                    username = data.optString(KEY_USERNAME);
                }
                this.listener.onCohostRequestReceived(
                        data.optString(Constants.TAG_USER_ID),
                        username,
                        data.optString(Constants.TAG_USER_IMAGE),
                        data.optString(Constants.TAG_MESSAGE));
            } else if ("battle".equalsIgnoreCase(type)) {
                String fromUserId = data.optString(Constants.TAG_USER_ID);
                String senderName = data.optString(Constants.TAG_USER_NAME);
                if (TextUtils.isEmpty(senderName)) {
                    senderName = data.optString(KEY_USERNAME);
                }
                String senderImage = data.optString(Constants.TAG_USER_IMAGE);
                String fromStream = data.optString(StreamConstants.TAG_STREAM_NAME);
                Log.e(TAG, "msgReceived battle invite from=" + senderName + " id=" + fromUserId + " stream=" + fromStream);
                this.listener.onBattleInviteReceived(fromUserId, senderName, senderImage, fromStream);
            } else if (TYPE_COHOST_ACCEPTED.equalsIgnoreCase(type)) {
                this.listener.onCohostAccepted(
                        data.optString(Constants.TAG_USER_ID),
                        data.optString(StreamConstants.TAG_TO_USER_ID),
                        data.optString(StreamConstants.TAG_COHOST_STREAM_ID));
            } else if (TYPE_COHOST_REMOVE.equalsIgnoreCase(type)
                    || "cohost_removed".equalsIgnoreCase(type)) {
                this.listener.onCohostRemoved(
                        data.optString(Constants.TAG_USER_ID),
                        resolveToUserId(data));
            } else if (TYPE_COHOST_REJECTED.equalsIgnoreCase(type)
                    || TYPE_COHOST_DECLINED.equalsIgnoreCase(type)) {
                this.listener.onCohostDeclined(
                        data.optString(Constants.TAG_USER_ID),
                        resolveToUserId(data));
            } else if ("mic_status".equalsIgnoreCase(type) || "cohost_mic".equalsIgnoreCase(type)) {
                boolean micOpen = data.optBoolean("mic_open", true);
                String targetUid = data.optString(StreamConstants.TAG_TO_USER_ID);
                if (TextUtils.isEmpty(targetUid)) {
                    targetUid = data.optString("target_user_id");
                }
                if (TextUtils.isEmpty(targetUid)) {
                    targetUid = data.optString(Constants.TAG_USER_ID);
                }
                Log.e(TAG, "msgReceived mic_status target=" + targetUid + " open=" + micOpen);
                this.listener.onMicStatusReceived(targetUid, micOpen);
            } else if ("cohost_left".equalsIgnoreCase(type)) {
                this.listener.onCohostLeftReceived(data.optString(Constants.TAG_USER_ID));
            } else if ("live_ended".equalsIgnoreCase(type) || "stream_ended".equalsIgnoreCase(type)) {
                this.listener.onLiveEndedReceived();
            }
            // Gifts are handled only via "_sendGift" — do not also handle type=gift
            // on "_msgReceived" or the same send shows multiple chat rows.
        };

        this.userJoinedListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null) {
                Log.w(TAG, "userJoinedListener unparsed args=" + (args == null ? "null" : args.length));
                return;
            }
            String incomingStream = data.optString(StreamConstants.TAG_STREAM_NAME);
            if (!TextUtils.isEmpty(this.streamName)
                    && !TextUtils.isEmpty(incomingStream)
                    && !TextUtils.equals(this.streamName, incomingStream)) {
                Log.w(TAG, "userJoinedListener skipped stream mismatch local="
                        + this.streamName + " remote=" + incomingStream);
                return;
            }
            Log.e(TAG, "userJoinedListener: " + data);
            String userName = data.optString(Constants.TAG_USER_NAME);
            if (TextUtils.isEmpty(userName)) {
                userName = data.optString(KEY_USERNAME);
            }
            String viewCount = data.optString(StreamConstants.TAG_VIEW_COUNT);
            if (TextUtils.isEmpty(viewCount) && data.has(StreamConstants.TAG_VIEW_COUNT)) {
                viewCount = String.valueOf(data.optInt(StreamConstants.TAG_VIEW_COUNT, 0));
            }
            this.listener.onUserJoined(userName, viewCount, parseViewersList(data));
        };

        this.toggleLikeListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null || !matchesStream(data)) {
                return;
            }
            // Socket value matches switch: "true" = ON, "false" = OFF.
            boolean toggleOn = parseToggleOnFlag(data.optString(StreamConstants.TAG_LIKE_DISABLE));
            Log.e(TAG, "toggleLikeListener like_disable=" + toggleOn + " data=" + data);
            this.listener.onToggleLike(toggleOn);
        };

        this.toggleMirrorListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null || !matchesStream(data)) {
                return;
            }
            boolean toggleOn = parseToggleOnFlag(data.optString(StreamConstants.TAG_MIRROR_DISABLE));
            Log.e(TAG, "toggleMirrorListener mirror_disable=" + toggleOn + " data=" + data);
            this.listener.onToggleMirror(toggleOn);
        };

        // Server broadcasts gift to room on "_sendGift" (host + viewer both listen).
        this.sendGiftListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null) {
                Log.w(TAG, "_sendGift unparsed args");
                return;
            }
            if (!matchesStream(data)) {
                Log.w(TAG, "_sendGift skipped stream mismatch");
                return;
            }
            Log.e(TAG, "_sendGift received: " + data);
            dispatchGiftReceived(data);
        };

        this.giftSucceedListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null) {
                return;
            }
            Log.e(TAG, "_sendGiftSucceed: " + data);
            long totalGems = data.optLong(Constants.TAG_TOTAL_GEMS, -1L);
            if (totalGems < 0 && data.has(Constants.TAG_TOTAL_GEMS)) {
                try {
                    totalGems = Long.parseLong(data.optString(Constants.TAG_TOTAL_GEMS, "-1"));
                } catch (Exception ignored) {
                }
            }
            this.listener.onGiftSendSucceeded(totalGems);
            // Animation is played on emit (sender) / "_sendGift" room broadcast (others).
            // Do not enqueue again from succeed — that stacked the queue and felt stuck.
        };

        this.giftFailedListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            String msg = data != null ? data.optString(Constants.TAG_MESSAGE) : "";
            Log.w(TAG, "_sendGiftFailed: " + msg);
            this.listener.onGiftSendFailed(msg);
        };

        this.cohostRemovedListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null || !matchesStream(data)) {
                return;
            }
            Log.e(TAG, "cohostRemoved: " + data);
            this.listener.onCohostRemoved(
                    data.optString(Constants.TAG_USER_ID),
                    resolveToUserId(data));
        };

        this.cohostDeclinedListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null) {
                return;
            }
            if (!TextUtils.isEmpty(data.optString(StreamConstants.TAG_STREAM_NAME))
                    && !matchesStream(data)) {
                return;
            }
            Log.e(TAG, "cohostDeclined: " + data);
            this.listener.onCohostDeclined(
                    data.optString(Constants.TAG_USER_ID),
                    resolveToUserId(data));
        };

        this.removeAllCohostRequestsListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data != null && !TextUtils.isEmpty(data.optString(StreamConstants.TAG_STREAM_NAME))
                    && !matchesStream(data)) {
                return;
            }
            Log.e(TAG, "removeAllCohostRequests: " + (data != null ? data : "null"));
            this.listener.onAllCohostRequestsRemoved();
        };

        this.micStatusListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null || !matchesStream(data)) {
                return;
            }
            boolean micOpen = data.optBoolean("mic_open", true);
            String targetUid = data.optString(StreamConstants.TAG_TO_USER_ID);
            if (TextUtils.isEmpty(targetUid)) {
                targetUid = data.optString("target_user_id");
            }
            if (TextUtils.isEmpty(targetUid)) {
                targetUid = data.optString(Constants.TAG_USER_ID);
            }
            Log.e(TAG, "micStatusListener target=" + targetUid + " open=" + micOpen);
            this.listener.onMicStatusReceived(targetUid, micOpen);
        };

        this.startBattleListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null) {
                return;
            }
            Log.e(TAG, "startBattleListener: " + data);
            this.listener.onStartBattleReceived(data);
        };

        this.acceptBattleListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            if (data == null) {
                return;
            }
            Log.e(TAG, "acceptBattleListener: " + data);
            this.listener.onAcceptBattleReceived(data);
        };

        this.declineBattleListener = args -> {
            if (released || this.listener == null) {
                return;
            }
            JSONObject data = parsePayload(args);
            Log.e(TAG, "declineBattleListener: " + (data != null ? data : "null"));
            this.listener.onDeclineBattleReceived(data);
        };

        this.onConnectListener = args -> {
            Log.e(TAG, "EVENT_CONNECT stream=" + this.streamName + " host=" + isHost);
            // Fresh connection — allow a single subscribe/publish again.
            joinedRoom = false;
            joinLiveRoom();
        };

        try {
            socketIO = new SocketIO(context.getApplicationContext());
            mSocket = socketIO.getInstance();
            if (mSocket != null) {
                mSocket.off(StreamConstants.TAG_MESSAGE_RECEIVED, msgReceivedListener);
                mSocket.off(StreamConstants.TAG_USER_JOINED_LISTENER, userJoinedListener);
                mSocket.off(StreamConstants.TAG_TOGGLE_LIKE_LISTENER, toggleLikeListener);
                mSocket.off(StreamConstants.TAG_TOGGLE_MIRROR_LISTENER, toggleMirrorListener);
                mSocket.off(StreamConstants.TAG_SEND_GIFT, sendGiftListener);
                mSocket.off(Constants.TAG_SEND_GIFT_SUCCEED, giftSucceedListener);
                mSocket.off(Constants.TAG_SEND_GIFT_FAILED, giftFailedListener);
                unregisterCohostSocketListeners();
                mSocket.off(Socket.EVENT_CONNECT, onConnectListener);
                mSocket.on(StreamConstants.TAG_MESSAGE_RECEIVED, msgReceivedListener);
                mSocket.on(StreamConstants.TAG_USER_JOINED_LISTENER, userJoinedListener);
                mSocket.on(StreamConstants.TAG_TOGGLE_LIKE_LISTENER, toggleLikeListener);
                mSocket.on(StreamConstants.TAG_TOGGLE_MIRROR_LISTENER, toggleMirrorListener);
                mSocket.on(StreamConstants.TAG_SEND_GIFT, sendGiftListener);
                mSocket.on(Constants.TAG_SEND_GIFT_SUCCEED, giftSucceedListener);
                mSocket.on(Constants.TAG_SEND_GIFT_FAILED, giftFailedListener);
                registerCohostSocketListeners();
                mSocket.on(Socket.EVENT_CONNECT, onConnectListener);
                if (mSocket.connected()) {
                    joinLiveRoom();
                } else {
                    mSocket.connect();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "init failed: " + e.getMessage());
        }
    }

    private void registerCohostSocketListeners() {
        if (mSocket == null) {
            return;
        }
        mSocket.on(StreamConstants.TAG_COHOST_REMOVED, cohostRemovedListener);
        mSocket.on(StreamConstants.TAG_COHOST_REMOVED_ALT, cohostRemovedListener);
        mSocket.on(StreamConstants.TAG_COHOST_LEFT_LISTENER, cohostRemovedListener);
        mSocket.on(StreamConstants.TAG_COHOST_DECLINED_RESPONSE, cohostDeclinedListener);
        mSocket.on(StreamConstants.TAG_COHOST_DECLINED_RESPONSE_ALT, cohostDeclinedListener);
        mSocket.on(StreamConstants.TAG_REMOVE_ALL_COHOST_REQUESTS_EVT, removeAllCohostRequestsListener);
        mSocket.on(StreamConstants.TAG_ALL_COHOST_REQUESTS_REMOVED, removeAllCohostRequestsListener);
        mSocket.on("removeAllCohostRequests", removeAllCohostRequestsListener);
        mSocket.on("allCohostRequestsRemoved", removeAllCohostRequestsListener);
        mSocket.on("mic_status", micStatusListener);
        mSocket.on("cohost_mic", micStatusListener);
        mSocket.on(StreamConstants.TAG_START_BATTLE_LISTENER, startBattleListener);
        mSocket.on("startBattleListener", startBattleListener);
        mSocket.on("startBattle", startBattleListener);
        mSocket.on("_startBattle", startBattleListener);
        mSocket.on(StreamConstants.TAG_ACCEPT_BATTLE_LISTENER, acceptBattleListener);
        mSocket.on("acceptListener", acceptBattleListener);
        mSocket.on("_acceptListener", acceptBattleListener);
        mSocket.on("acceptBattle", acceptBattleListener);
        mSocket.on("_acceptBattle", acceptBattleListener);
        mSocket.on(StreamConstants.TAG_DECLINEMATCH_LISTENER, declineBattleListener);
        mSocket.on("declinematchlistener", declineBattleListener);
        mSocket.on("_declinematchlistener", declineBattleListener);
        mSocket.on("declinematch", declineBattleListener);
        mSocket.on("_declinematch", declineBattleListener);
    }

    private void unregisterCohostSocketListeners() {
        if (mSocket == null) {
            return;
        }
        mSocket.off(StreamConstants.TAG_COHOST_REMOVED, cohostRemovedListener);
        mSocket.off(StreamConstants.TAG_COHOST_REMOVED_ALT, cohostRemovedListener);
        mSocket.off(StreamConstants.TAG_COHOST_LEFT_LISTENER, cohostRemovedListener);
        mSocket.off(StreamConstants.TAG_COHOST_DECLINED_RESPONSE, cohostDeclinedListener);
        mSocket.off(StreamConstants.TAG_COHOST_DECLINED_RESPONSE_ALT, cohostDeclinedListener);
        mSocket.off(StreamConstants.TAG_REMOVE_ALL_COHOST_REQUESTS_EVT, removeAllCohostRequestsListener);
        mSocket.off(StreamConstants.TAG_ALL_COHOST_REQUESTS_REMOVED, removeAllCohostRequestsListener);
        mSocket.off("removeAllCohostRequests", removeAllCohostRequestsListener);
        mSocket.off("allCohostRequestsRemoved", removeAllCohostRequestsListener);
        mSocket.off("mic_status", micStatusListener);
        mSocket.off("cohost_mic", micStatusListener);
        mSocket.off(StreamConstants.TAG_START_BATTLE_LISTENER, startBattleListener);
        mSocket.off("startBattleListener", startBattleListener);
        mSocket.off("startBattle", startBattleListener);
        mSocket.off("_startBattle", startBattleListener);
        mSocket.off(StreamConstants.TAG_ACCEPT_BATTLE_LISTENER, acceptBattleListener);
        mSocket.off("acceptListener", acceptBattleListener);
        mSocket.off("_acceptListener", acceptBattleListener);
        mSocket.off("acceptBattle", acceptBattleListener);
        mSocket.off("_acceptBattle", acceptBattleListener);
        mSocket.off(StreamConstants.TAG_DECLINEMATCH_LISTENER, declineBattleListener);
        mSocket.off("declinematchlistener", declineBattleListener);
        mSocket.off("_declinematchlistener", declineBattleListener);
        mSocket.off("declinematch", declineBattleListener);
        mSocket.off("_declinematch", declineBattleListener);
    }

    private static String resolveToUserId(JSONObject data) {
        if (data == null) {
            return "";
        }
        String to = data.optString(StreamConstants.TAG_TO_USER_ID);
        if (TextUtils.isEmpty(to)) {
            to = data.optString("removed_user_id");
        }
        if (TextUtils.isEmpty(to)) {
            to = data.optString("cohost_user_id");
        }
        return to;
    }

    private boolean matchesStream(JSONObject data) {
        String incomingStream = data.optString(StreamConstants.TAG_STREAM_NAME);
        if (TextUtils.isEmpty(this.streamName) || TextUtils.isEmpty(incomingStream)) {
            return true;
        }
        return TextUtils.equals(this.streamName, incomingStream);
    }

    /** Socket / API toggle value: "true" = ON, "false" = OFF. */
    private static boolean parseToggleOnFlag(@Nullable String value) {
        if (TextUtils.isEmpty(value)) {
            return false;
        }
        return Constants.TAG_TRUE.equalsIgnoreCase(value.trim())
                || "1".equals(value.trim());
    }

    /** Join socket room so this client receives room broadcasts for the stream. */
    private void joinLiveRoom() {
        if (released || mSocket == null || TextUtils.isEmpty(streamName)) {
            return;
        }
        if (!mSocket.connected()) {
            mSocket.connect();
            return;
        }
        // Avoid stacking subscriptions — server can then deliver the same gift N times.
        if (joinedRoom) {
            maybeEmitUserJoined();
            return;
        }
        try {
            JSONObject json = new JSONObject();
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (!isHost) {
                json.put(Constants.TAG_USER_NAME, safe(GetSet.getName()));
                json.put(Constants.TAG_USER_IMAGE, safe(GetSet.getUserImage()));
                Log.e(TAG, "_subscribeStream: " + json);
                mSocket.emit(StreamConstants.TAG_SUBSCRIBE_STREAM, json);
            } else {
                Log.e(TAG, "_publishStream: " + json);
                mSocket.emit(StreamConstants.TAG_PUBLISH_STREAM, json);
            }
            joinedRoom = true;
            // Host only listens; viewers emit join so "X joined" is for viewers only.
            maybeEmitUserJoined();
        } catch (Exception e) {
            Log.e(TAG, "joinLiveRoom: " + e.getMessage());
        }
    }

    private void maybeEmitUserJoined() {
        if (isHost) {
            return;
        }
        if (deferUserJoinedEmit && !userJoinedEmitted) {
            userJoinedEmitPending = true;
            Log.e(TAG, "_userJoined deferred until chat history applied");
            return;
        }
        emitUserJoined();
    }

    /**
     * Call after streamdetails chat history is applied so join row is not wiped by setItems.
     */
    public void emitPendingUserJoined() {
        if (isHost || released) {
            return;
        }
        deferUserJoinedEmit = false;
        if (userJoinedEmitPending || !userJoinedEmitted) {
            userJoinedEmitPending = false;
            emitUserJoined();
        }
    }

    /**
     * Emit {@code _userJoined} with {@code stream_name} + {@code user_name}.
     * Viewer only — host (+ other viewers) listen via {@code userJoinedListener}.
     * Also notifies local listener so the joining viewer always sees their own join row
     * (server often does not echo the event back to the sender).
     */
    public void emitUserJoined() {
        if (isHost || released || userJoinedEmitted || mSocket == null || !mSocket.connected()
                || TextUtils.isEmpty(streamName)) {
            return;
        }
        try {
            String username = GetSet.getUserName();
            if (TextUtils.isEmpty(username)) {
                username = GetSet.getName();
            }
            if (TextUtils.isEmpty(username)) {
                username = "User";
            }
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_NAME, username);
            Log.e(TAG, "_userJoined: " + json);
            mSocket.emit(StreamConstants.TAG_USER_JOINED, json);
            userJoinedEmitted = true;
            userJoinedEmitPending = false;
            // Local UI — sender may not receive userJoinedListener echo.
            if (this.listener != null) {
                this.listener.onUserJoined(username, "", new ArrayList<>());
            }
        } catch (Exception e) {
            Log.e(TAG, "emitUserJoined: " + e.getMessage());
        }
    }

    private static List<PkLiveViewerAvatar> parseViewersList(JSONObject data) {
        List<PkLiveViewerAvatar> list = new ArrayList<>();
        if (data == null) {
            return list;
        }
        JSONArray arr = data.optJSONArray(StreamConstants.TAG_VIEWERS_LIST);
        if (arr == null) {
            return list;
        }
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) {
                continue;
            }
            String image = item.optString(Constants.TAG_IMAGE);
            if (TextUtils.isEmpty(image)) {
                image = item.optString(Constants.TAG_USER_IMAGE);
            }
            list.add(new PkLiveViewerAvatar(item.optString(StreamConstants.TAG_NAME), image));
        }
        return list;
    }

    public void sendComment(String message) {
        if (TextUtils.isEmpty(message) || TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            String username = GetSet.getUserName();
            if (TextUtils.isEmpty(username)) {
                username = GetSet.getName();
            }
            if (TextUtils.isEmpty(username)) {
                username = "User";
            }
            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, TYPE_COMMENT);
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_MESSAGE, message);
            json.put(KEY_USERNAME, username);
            json.put(Constants.TAG_USER_IMAGE, safe(GetSet.getUserImage()));
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg comment: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
            } else {
                mSocket.connect();
                Log.w(TAG, "socket not connected, connect requested");
            }
        } catch (Exception e) {
            Log.e(TAG, "sendComment: " + e.getMessage());
        }
    }

    public void sendLike(@Nullable String likeColor) {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, TYPE_LIKED);
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_USER_NAME, safe(GetSet.getName()));
            json.put(Constants.TAG_USER_IMAGE, safe(GetSet.getUserImage()));
            if (!TextUtils.isEmpty(likeColor)) {
                json.put(StreamConstants.TAG_LIKE_COLOR, likeColor);
            }
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg liked: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "sendLike: " + e.getMessage());
        }
    }

    /**
     * Viewer: emit {@code _sendMsg} co-host / guest join request.
     * Payload: stream_name, user_id, user_name, user_image, type=cohost_request, message.
     */
    public void sendCohostRequest(@Nullable String message) {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            String username = GetSet.getUserName();
            if (TextUtils.isEmpty(username)) {
                username = GetSet.getName();
            }
            if (TextUtils.isEmpty(username)) {
                username = "User";
            }
            String msg = !TextUtils.isEmpty(message)
                    ? message.trim()
                    : "User requested to join multistream";
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(Constants.TAG_USER_NAME, username);
            json.put(Constants.TAG_USER_IMAGE, safe(GetSet.getUserImage()));
            json.put(Constants.TAG_TYPE, TYPE_COHOST_REQUEST);
            json.put(Constants.TAG_MESSAGE, msg);
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg cohost_request: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
            } else {
                mSocket.connect();
                Log.w(TAG, "socket not connected, connect requested for cohost_request");
            }
        } catch (Exception e) {
            Log.e(TAG, "sendCohostRequest: " + e.getMessage());
        }
    }

    /**
     * Host Accept ({@code btnInviteGuest}): emit {@code _sendMsg} type {@code cohost_accepted}
     * with sub-stream credentials for the guest.
     */
    public void sendCohostAccepted(@Nullable String toUserId, @Nullable String cohostStreamId) {
        if (TextUtils.isEmpty(streamName) || TextUtils.isEmpty(toUserId) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(StreamConstants.TAG_TO_USER_ID, toUserId);
            json.put(Constants.TAG_TYPE, TYPE_COHOST_ACCEPTED);
            json.put(StreamConstants.TAG_COHOST_STREAM_ID,
                    !TextUtils.isEmpty(cohostStreamId) ? cohostStreamId : "");
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg cohost_accepted: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
            } else {
                mSocket.connect();
                Log.w(TAG, "socket not connected, connect requested for cohost_accepted");
            }
        } catch (Exception e) {
            Log.e(TAG, "sendCohostAccepted: " + e.getMessage());
        }
    }

    public void sendMicStatus(boolean open) {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(Constants.TAG_TYPE, "mic_status");
            json.put("mic_open", open);
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg mic_status: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "sendMicStatus: " + e.getMessage());
        }
    }

    public void sendCohostMicStatus(@NonNull String targetUserId, boolean open) {
        if (TextUtils.isEmpty(streamName) || mSocket == null || TextUtils.isEmpty(targetUserId)) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, targetUserId);
            json.put(StreamConstants.TAG_TO_USER_ID, targetUserId);
            json.put("from_user_id", safe(GetSet.getUserId()));
            json.put(Constants.TAG_TYPE, "mic_status");
            json.put("mic_open", open);
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg cohost mic_status: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
                mSocket.emit("mic_status", json);
                mSocket.emit("cohost_mic", json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "sendCohostMicStatus: " + e.getMessage());
        }
    }

    public void sendCohostRemoved(@Nullable String toUserId) {
        if (TextUtils.isEmpty(streamName) || TextUtils.isEmpty(toUserId) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(StreamConstants.TAG_TO_USER_ID, toUserId);
            json.put(Constants.TAG_TYPE, TYPE_COHOST_REMOVE);
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg cohost_remove: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
                JSONObject removeObj = new JSONObject();
                removeObj.put(StreamConstants.TAG_STREAM_NAME, streamName);
                removeObj.put(StreamConstants.TAG_TO_USER_ID, toUserId);
                removeObj.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
                mSocket.emit(StreamConstants.TAG_COHOST_REMOVE, removeObj);
            }
        } catch (Exception e) {
            Log.e(TAG, "sendCohostRemoved: " + e.getMessage());
        }
    }

    public void sendRemoveAllCohostRequests() {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(Constants.TAG_TYPE, "remove_all_cohost_requests");
            if (mSocket.connected()) {
                Log.e(TAG, "sendRemoveAllCohostRequests: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
                mSocket.emit(StreamConstants.TAG_REMOVE_ALL_COHOST_REQUESTS_EVT, json);
                mSocket.emit("remove_all_cohost_requests", json);
                mSocket.emit("_clear_cohost_requests", json);
            }
        } catch (Exception e) {
            Log.e(TAG, "sendRemoveAllCohostRequests: " + e.getMessage());
        }
    }

    public void sendCohostLeft() {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(StreamConstants.TAG_TO_USER_ID, safe(GetSet.getUserId()));
            json.put(Constants.TAG_TYPE, "cohost_left");
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg cohost_left: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
                mSocket.emit(StreamConstants.TAG_COHOST_LEFT_LISTENER, json);
            }
        } catch (Exception e) {
            Log.e(TAG, "sendCohostLeft: " + e.getMessage());
        }
    }

    public void sendLiveEnded() {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(Constants.TAG_TYPE, "live_ended");
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg live_ended: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
            }
        } catch (Exception e) {
            Log.e(TAG, "sendLiveEnded: " + e.getMessage());
        }
    }

    public void subscribeAsViewer() {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            if (!mSocket.connected()) {
                mSocket.connect();
                return;
            }
            String username = GetSet.getUserName();
            if (TextUtils.isEmpty(username)) {
                username = GetSet.getName();
            }
            if (TextUtils.isEmpty(username)) {
                username = "User";
            }
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(Constants.TAG_USER_NAME, username);
            json.put(Constants.TAG_USER_IMAGE, safe(GetSet.getUserImage()));
            json.put(StreamConstants.TAG_USER_TYPE, "viewer");
            Log.e(TAG, "_subscribeStream viewer: " + json);
            mSocket.emit(StreamConstants.TAG_SUBSCRIBE_STREAM, json);
            joinedRoom = true;
        } catch (Exception e) {
            Log.e(TAG, "subscribeAsViewer: " + e.getMessage());
        }
    }

    /**
     * After accept: viewer re-joins room as cohost via {@code _subscribeStream}
     * with {@code user_type: "cohost"}.
     */
    public void subscribeAsCohost() {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            if (!mSocket.connected()) {
                mSocket.connect();
                Log.w(TAG, "subscribeAsCohost: socket not connected, connect requested");
                return;
            }
            String username = GetSet.getUserName();
            if (TextUtils.isEmpty(username)) {
                username = GetSet.getName();
            }
            if (TextUtils.isEmpty(username)) {
                username = "User";
            }
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(Constants.TAG_USER_NAME, username);
            json.put(Constants.TAG_USER_IMAGE, safe(GetSet.getUserImage()));
            json.put(StreamConstants.TAG_USER_TYPE, StreamConstants.TAG_USER_TYPE_COHOST);
            Log.e(TAG, "_subscribeStream cohost: " + json);
            mSocket.emit(StreamConstants.TAG_SUBSCRIBE_STREAM, json);
            joinedRoom = true;
        } catch (Exception e) {
            Log.e(TAG, "subscribeAsCohost: " + e.getMessage());
        }
    }

    /**
     * Server sub-stream id: {@code Stream_CoHost_{base}_Guest{N}}
     * (e.g. stream {@code Stream_NNz1…} → {@code Stream_CoHost_NNz1…_Guest1}).
     */
    public static String buildCohostStreamId(@Nullable String streamName, int guestIndex) {
        String base = streamName != null ? streamName.trim() : "";
        if (base.startsWith("Stream_")) {
            base = base.substring("Stream_".length());
        }
        if (TextUtils.isEmpty(base)) {
            base = "Room";
        }
        int seat = Math.max(1, guestIndex);
        return "Stream_CoHost_" + base + "_Guest" + seat;
    }

    /** Host: emit {@code _toggleLike} — switch ON → {@code like_disable:"true"}, OFF → {@code "false"}. */
    public void emitToggleLike(boolean toggleOn) {
        emitToggleFlag(StreamConstants.TAG_TOGGLE_LIKE, StreamConstants.TAG_LIKE_DISABLE, toggleOn);
    }

    /** Host: emit {@code _toggleMirror} — switch ON → {@code mirror_disable:"true"}, OFF → {@code "false"}. */
    public void emitToggleMirror(boolean toggleOn) {
        emitToggleFlag(StreamConstants.TAG_TOGGLE_MIRROR, StreamConstants.TAG_MIRROR_DISABLE, toggleOn);
    }

    private void emitToggleFlag(String event, String valueKey, boolean toggleOn) {
        if (TextUtils.isEmpty(streamName) || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);
            json.put(valueKey, toggleOn ? Constants.TAG_TRUE : Constants.TAG_FALSE);
            if (mSocket.connected()) {
                Log.e(TAG, event + ": " + json);
                mSocket.emit(event, json);
                Log.e(TAG, "_Toggle emit: " + json);
            } else {
                mSocket.connect();
                Log.w(TAG, event + " socket not connected, connect requested");
            }
        } catch (Exception e) {
            Log.e(TAG, event + " emit failed: " + e.getMessage());
        }
    }

    private void ensureJoined() {
        if (!joinedRoom || mSocket == null || !mSocket.connected()) {
            joinLiveRoom();
        }
    }

    /**
     * Emit {@code _sendGift} matching LiveSocketService:
     * gift_to, gift_from, gift_title, gems_earnings, gift_id, gems_count, gift_icon, stream_name.
     *
     * @param giftTo publisher id (host) — required for both host and viewer
     */
    public void sendGift(@Nullable Gift gift, @Nullable String giftTo) {
        sendGift(gift, giftTo, "", "");
    }

    public void sendGift(@Nullable Gift gift, @Nullable String giftTo, @Nullable String battleId, @Nullable String oppStreamName) {
        if (gift == null || mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            int gemsCount = Constants.TAG_TRUE.equals(GetSet.getPremiumMember())
                    ? gift.getGiftGemsPrime()
                    : gift.getGiftGems();
            if (gemsCount <= 0) {
                gemsCount = gift.getGiftGems();
            }
            int gemsEarnings = gift.getGiftGems() > 0 ? gift.getGiftGems() : gemsCount;
            String iconUrl = PkLiveGiftUrls.iconUrl(gift);
            if (TextUtils.isEmpty(iconUrl)) {
                iconUrl = safe(gift.getGiftIcon());
            }
            String publisherId = !TextUtils.isEmpty(giftTo) ? giftTo.trim() : "";
            if (TextUtils.isEmpty(publisherId)) {
                Log.e(TAG, "_sendGift aborted: gift_to (publisher id) empty");
                return;
            }

            JSONObject json = new JSONObject();
            json.put(StreamConstants.TAG_GIFT_TO, publisherId);
            json.put("receiver_id", publisherId);
            json.put("host_id", publisherId);
            json.put(StreamConstants.TAG_GIFT_FROM, safe(GetSet.getUserId()));
            json.put(Constants.TAG_GIFT_TITLE, safe(gift.getGiftTitle()));
            json.put(Constants.TAG_GEMS_EARNINGS, gemsEarnings);
            json.put(Constants.TAG_GIFT_ID, safe(gift.getGiftId()));
            json.put(Constants.TAG_GEMS_COUNT, gemsCount);
            json.put(Constants.TAG_GIFT_ICON, iconUrl);
            json.put(StreamConstants.TAG_STREAM_NAME, safe(streamName));
            json.put("channel_name", "private-" + safe(streamName));

            if (!TextUtils.isEmpty(battleId)) {
                json.put("battle_id", battleId);
                json.put("live_type", "1on1");
            }
            if (!TextUtils.isEmpty(oppStreamName)) {
                String oppClean = oppStreamName.startsWith("private-") ? oppStreamName.substring("private-".length()) : oppStreamName;
                json.put("opponent_channel_name", "private-" + oppClean);
                json.put("opponent_stream_name", oppClean);
            }

            if (mSocket.connected()) {
                Log.e(TAG, "_sendGift emit: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_GIFT, json);
            } else {
                mSocket.connect();
                Log.w(TAG, "_sendGift socket not connected, connect requested");
            }
        } catch (Exception e) {
            Log.e(TAG, "sendGift: " + e.getMessage());
        }
    }

    private void dispatchGiftReceived(@Nullable JSONObject data) {
        if (data == null || this.listener == null) {
            return;
        }
        Gift gift = parseGiftPayload(data);
        if (gift == null) {
            return;
        }
        String from = firstNonEmpty(
                data.optString(StreamConstants.TAG_GIFT_FROM),
                data.optString(Constants.TAG_SENDER_ID),
                data.optString(Constants.TAG_USER_ID));

        String giftTo = firstNonEmpty(
                data.optString(StreamConstants.TAG_GIFT_TO),
                data.optString("receiver_id"),
                data.optString("host_id"),
                data.optString("publisher_id"));
        if (TextUtils.isEmpty(giftTo)) {
            giftTo = from;
        }

        String giftId = safe(gift.getGiftId());
        // Server / dual listeners can echo the same gift several times — keep one UI row.
        String dedupeKey = giftId + "|" + safe(from) + "|"
                + safe(data.optString(StreamConstants.TAG_STREAM_NAME)) + "|"
                + safe(gift.getGiftTitle());
        long now = System.currentTimeMillis();
        if (TextUtils.equals(dedupeKey, lastGiftDedupeKey) && (now - lastGiftDedupeAtMs) < 3000L) {
            Log.w(TAG, "_sendGift duplicate ignored: " + dedupeKey);
            return;
        }
        lastGiftDedupeKey = dedupeKey;
        lastGiftDedupeAtMs = now;

        String senderName = firstNonEmpty(
                data.optString("sender_name"),
                data.optString(Constants.TAG_USER_NAME),
                data.optString(KEY_USERNAME));
        String receiverName = firstNonEmpty(
                data.optString("receiver_name"),
                data.optString("host_name"));
        long earnedGem = -1L;
        if (data.has("earned_gem")) {
            earnedGem = data.optLong("earned_gem", -1L);
            if (earnedGem < 0) {
                try {
                    earnedGem = Long.parseLong(data.optString("earned_gem", "-1"));
                } catch (Exception ignored) {
                    earnedGem = -1L;
                }
            }
        } else if (data.has("acct_gifts")) {
            // Fallback used by some payloads when earned_gem is omitted.
            earnedGem = data.optLong("acct_gifts", -1L);
        }
        this.listener.onGiftReceived(gift, giftTo, senderName, receiverName, earnedGem);
    }

    @Nullable
    private static Gift parseGiftPayload(@Nullable JSONObject data) {
        if (data == null) {
            return null;
        }
        String giftId = data.optString(Constants.TAG_GIFT_ID);
        String title = data.optString(Constants.TAG_GIFT_TITLE);
        String icon = data.optString(Constants.TAG_GIFT_ICON);
        String mp4 = firstNonEmpty(
                data.optString("gft_mp4_url"),
                data.optString("mp4_url"),
                data.optString("animation_url"));
        if (TextUtils.isEmpty(giftId) && TextUtils.isEmpty(title) && TextUtils.isEmpty(icon)
                && TextUtils.isEmpty(mp4)) {
            return null;
        }
        Gift gift = new Gift();
        gift.setGiftId(giftId);
        gift.setGiftTitle(title);
        gift.setGiftIcon(icon);
        gift.setGiftGems(data.optInt(Constants.TAG_GEMS_COUNT,
                data.optInt(Constants.TAG_GEMS_EARNINGS, 0)));
        gift.setGiftGemsPrime(data.optInt(Constants.TAG_GEMS_COUNT, gift.getGiftGems()));
        String iconType = data.optString("icon_type");
        if (TextUtils.isEmpty(iconType) && !TextUtils.isEmpty(mp4)) {
            iconType = "mp4";
        }
        gift.setIconType(iconType);
        gift.setGftMp4Url(mp4);
        gift.setGftSvgaIcon(firstNonEmpty(
                data.optString("gft_svga_icon"),
                data.optString("svga_icon")));
        gift.setGftHtmlIcon(data.optString("gft_html_icon"));
        gift.setGftHtmlWav(data.optString("gft_html_wav"));
        gift.setGiftDirection(firstNonEmpty(
                data.optString("giftdirection"),
                data.optString("gft_direction")));
        if (data.has("animation_duration")) {
            gift.setAnimationDuration(data.optDouble("animation_duration", 0));
        }
        return gift;
    }

    @Nullable
    private static String firstNonEmpty(String... values) {
        if (values == null) {
            return null;
        }
        for (String v : values) {
            if (!TextUtils.isEmpty(v)) {
                return v.trim();
            }
        }
        return null;
    }

    public void release() {
        released = true;
        try {
            if (mSocket != null && mSocket.connected() && !TextUtils.isEmpty(streamName) && !isHost) {
                JSONObject json = new JSONObject();
                json.put(Constants.TAG_USER_ID, GetSet.getUserId());
                json.put(StreamConstants.TAG_STREAM_NAME, streamName);
                mSocket.emit(StreamConstants.TAG_UNSUBSCRIBE_STREAM, json);
            }
        } catch (Exception ignored) {
        }
        try {
            if (mSocket != null) {
                mSocket.off(StreamConstants.TAG_MESSAGE_RECEIVED, msgReceivedListener);
                mSocket.off(StreamConstants.TAG_USER_JOINED_LISTENER, userJoinedListener);
                mSocket.off(StreamConstants.TAG_TOGGLE_LIKE_LISTENER, toggleLikeListener);
                mSocket.off(StreamConstants.TAG_TOGGLE_MIRROR_LISTENER, toggleMirrorListener);
                mSocket.off(StreamConstants.TAG_SEND_GIFT, sendGiftListener);
                mSocket.off(Constants.TAG_SEND_GIFT_SUCCEED, giftSucceedListener);
                mSocket.off(Constants.TAG_SEND_GIFT_FAILED, giftFailedListener);
                mSocket.off(Socket.EVENT_CONNECT, onConnectListener);
            }
        } catch (Exception ignored) {
        }
        mSocket = null;
        socketIO = null;
    }

    @Nullable
    private static JSONObject parsePayload(@Nullable Object[] args) {
        if (args == null || args.length == 0 || args[0] == null) {
            return null;
        }
        Object raw = args[0];
        try {
            if (raw instanceof JSONObject) {
                return (JSONObject) raw;
            }
            if (raw instanceof String) {
                String s = ((String) raw).trim();
                if (s.startsWith("{")) {
                    return new JSONObject(s);
                }
                if (s.startsWith("[")) {
                    JSONArray arr = new JSONArray(s);
                    if (arr.length() > 0 && arr.get(0) instanceof JSONObject) {
                        return arr.getJSONObject(0);
                    }
                }
                return null;
            }
            if (raw instanceof JSONArray) {
                JSONArray arr = (JSONArray) raw;
                if (arr.length() > 0) {
                    Object first = arr.get(0);
                    if (first instanceof JSONObject) {
                        return (JSONObject) first;
                    }
                    if (first instanceof String) {
                        return new JSONObject((String) first);
                    }
                }
                return null;
            }
            if (raw instanceof Map) {
                return new JSONObject((Map<?, ?>) raw);
            }
            // Fallback: toString may be a JSON object
            String asString = String.valueOf(raw).trim();
            if (asString.startsWith("{")) {
                return new JSONObject(asString);
            }
        } catch (Exception e) {
            Log.e(TAG, "parsePayload: " + e.getMessage() + " raw=" + raw);
        }
        return null;
    }

    private static String safe(@Nullable String value) {
        return value != null ? value : "";
    }



    public void startBattle(@Nullable String oppUserId, @Nullable String oppStreamName, @Nullable String battleId, @Nullable String pkId) {
        if (mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();

            String socketId = (mSocket != null && mSocket.id() != null) ? mSocket.id() : "12345";
            json.put("socket_id", socketId);

            String oppStream = !TextUtils.isEmpty(oppStreamName) ? oppStreamName : (!TextUtils.isEmpty(oppUserId) ? oppUserId : "");
            String oppCleanStream = oppStream;
            if (oppCleanStream.startsWith("private-")) {
                oppCleanStream = oppCleanStream.substring("private-".length());
            }

            json.put("opponent_channel_name", !TextUtils.isEmpty(oppCleanStream) ? "private-" + oppCleanStream : "");
            json.put("hostId", safe(GetSet.getUserId()));
            json.put("stream_name", safe(streamName));
            json.put("opponent_stream_name", safe(oppCleanStream));
            json.put("live_type", "1on1");
            if (!TextUtils.isEmpty(battleId)) {
                json.put("battle_id", battleId);
            }
            if (!TextUtils.isEmpty(pkId)) {
                json.put("pk_id", pkId);
            }

            if (mSocket.connected()) {
                Log.e(TAG, "_startBattle: " + json);
                mSocket.emit(StreamConstants.TAG_START_BATTLE, json);
                mSocket.emit("startBattle", json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "startBattle: " + e.getMessage());
        }
    }



    public void acceptBattle(@Nullable String battleId, @Nullable String pkId, @Nullable String oppStreamName) {
        if (mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();

            json.put("battle_id", safe(battleId));
            json.put("live_type", "1on1");
            json.put("stream_name", safe(streamName));

            String oppCleanStream = !TextUtils.isEmpty(oppStreamName) ? oppStreamName : "";
            if (oppCleanStream.startsWith("private-")) {
                oppCleanStream = oppCleanStream.substring("private-".length());
            }

            json.put("requested_stream_id", safe(oppCleanStream));
            json.put("channel_name", "private-" + safe(streamName));
            json.put("opponent_channel_name", !TextUtils.isEmpty(oppCleanStream) ? "private-" + oppCleanStream : "");
            json.put("opponent_stream_name", safe(oppCleanStream));

            String socketId = (mSocket != null && mSocket.id() != null) ? mSocket.id() : "12345";
            json.put("socket_id", socketId);

            if (!TextUtils.isEmpty(pkId)) {
                json.put("pk_id", pkId);
            }

            if (mSocket.connected()) {
                Log.e(TAG, "_acceptBattle: " + json);
                mSocket.emit(StreamConstants.TAG_ACCEPT_BATTLE, json);
                mSocket.emit("acceptBattle", json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "acceptBattle: " + e.getMessage());
        }
    }

    public void declineBattle(@Nullable String battleId) {
        if (mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put("live_type", "1on1");
            if (!TextUtils.isEmpty(battleId)) {
                json.put("battle_id", battleId);
            }
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            json.put(StreamConstants.TAG_STREAM_NAME, safe(streamName));

            if (mSocket.connected()) {
                Log.e(TAG, "_declinematch: " + json);
                mSocket.emit(StreamConstants.TAG_DECLINEMATCH, json);
                mSocket.emit("declinematch", json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "declineBattle: " + e.getMessage());
        }
    }

    public void sendBattleInvite(@Nullable String toStreamName, @Nullable String toUserId) {
        if (mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, "battle");
            String targetId = !TextUtils.isEmpty(toUserId) ? toUserId : toStreamName;
            if (!TextUtils.isEmpty(targetId)) {
                json.put(StreamConstants.TAG_TO_USER_ID, safe(targetId));
                json.put("to_user_id", safe(targetId));
            }
            if (!TextUtils.isEmpty(toStreamName)) {
                json.put("channel_name", "private-" + toStreamName);
                json.put("opponent_channel_name", "private-" + toStreamName);
            }
            json.put(Constants.TAG_USER_ID, safe(GetSet.getUserId()));
            String myName = !TextUtils.isEmpty(GetSet.getName()) ? GetSet.getName() : GetSet.getUserName();
            json.put(Constants.TAG_USER_NAME, safe(myName));
            json.put(Constants.TAG_USER_IMAGE, safe(GetSet.getUserImage()));
            json.put(StreamConstants.TAG_STREAM_NAME, safe(streamName));
            if (mSocket.connected()) {
                Log.e(TAG, "_sendMsg battle invite: " + json);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "sendBattleInvite: " + e.getMessage());
        }
    }

    public void endBattle(@Nullable String battleId, @Nullable String hostAStreamName, @Nullable String hostBUserId) {
        if (mSocket == null) {
            return;
        }
        try {
            ensureJoined();
            JSONObject json = new JSONObject();
            json.put("battle_id", safe(battleId));
            json.put("channel_name", safe(hostAStreamName));
            json.put("requested_stream_id", safe(hostBUserId));
            json.put("opponent_channel_name", safe(hostBUserId));
            if (mSocket.connected()) {
                Log.e(TAG, "_endBattle: " + json);
                mSocket.emit(StreamConstants.TAG_END_BATTLE, json);
            } else {
                mSocket.connect();
            }
        } catch (Exception e) {
            Log.e(TAG, "endBattle: " + e.getMessage());
        }
    }
}
