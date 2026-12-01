package com.cashgate.chobi.Zego.pkbattle.util;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.PKService;
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.PKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.express.ZEGOVideoView;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.List;

import im.zego.zegoexpress.constants.ZegoPlayerState;

/**
 * Shows the app icon on PK Zego video cells when the stream is not rendering (black view),
 * without affecting single / multilive / cohost layouts.
 */
public final class PkZegoVideoPlaceholderHelper {

    private static final long FALLBACK_DELAY_MS = 3000L;

    private PkZegoVideoPlaceholderHelper() {
    }

    public static final class PkVideoSlot {
        public final String streamId;
        public final String userId;
        public final RoundedImageView overlay;
        public final RoundedImageView blurDp;

        public PkVideoSlot(String streamId, String userId, RoundedImageView overlay, RoundedImageView blurDp) {
            this.streamId = streamId;
            this.userId = userId;
            this.overlay = overlay;
            this.blurDp = blurDp;
        }
    }

    /** Call right after {@link ZEGOVideoView#startPlayRemoteAudioVideo()} on a PK cell. */
    public static void onPkStreamAttached(@Nullable ZEGOVideoView videoView,
                                          @Nullable RoundedImageView overlay,
                                          @Nullable RoundedImageView blurDp,
                                          @Nullable String userId) {
        if (overlay == null) {
            return;
        }
        String streamId = videoView != null ? videoView.getStreamID() : null;
        if (TextUtils.isEmpty(streamId)) {
            showAppIconPlaceholder(overlay, blurDp);
            return;
        }
        if (!isCameraOpenForPkUser(userId)) {
            return;
        }
        showAppIconPlaceholder(overlay, blurDp);
        scheduleFallback(overlay, blurDp, userId, streamId);
    }

    public static void onPkPlayerStateUpdate(@Nullable String streamID,
                                             @Nullable ZegoPlayerState state,
                                             int errorCode,
                                             @Nullable List<PkVideoSlot> slots) {
        if (TextUtils.isEmpty(streamID) || slots == null || slots.isEmpty() || state == null) {
            return;
        }
        for (PkVideoSlot slot : slots) {
            if (!streamID.equals(slot.streamId) || slot.overlay == null) {
                continue;
            }
            cancelFallback(slot.overlay);
            if (!isCameraOpenForPkUser(slot.userId)) {
                return;
            }
            if (state == ZegoPlayerState.PLAYING && errorCode == 0) {
                hideAppIconPlaceholder(slot.overlay, slot.blurDp);
            } else if (state == ZegoPlayerState.NO_PLAY || errorCode != 0
                    || state == ZegoPlayerState.PLAY_REQUESTING) {
                showAppIconPlaceholder(slot.overlay, slot.blurDp);
                if (state != ZegoPlayerState.PLAYING) {
                    scheduleFallback(slot.overlay, slot.blurDp, slot.userId, streamID);
                }
            }
            return;
        }
    }

    public static void showAppIconPlaceholder(@Nullable RoundedImageView overlay,
                                              @Nullable RoundedImageView blurDp) {
        if (overlay == null) {
            return;
        }
        overlay.setImageResource(R.mipmap.ic_launcher);
        overlay.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        overlay.setBackgroundResource(R.color.pk_background_color);
        overlay.setVisibility(VISIBLE);
        if (blurDp != null) {
            blurDp.setVisibility(GONE);
        }
    }

    public static void hideAppIconPlaceholder(@Nullable RoundedImageView overlay,
                                              @Nullable RoundedImageView blurDp) {
        if (overlay == null) {
            return;
        }
        overlay.setVisibility(GONE);
        if (blurDp != null) {
            blurDp.setVisibility(GONE);
        }
    }

    @Nullable
    public static PkVideoSlot slotIfVisible(int layoutVisibility,
                                            @Nullable String streamId,
                                            @Nullable String userId,
                                            @Nullable RoundedImageView overlay,
                                            @Nullable RoundedImageView blurDp) {
        if (layoutVisibility != VISIBLE || overlay == null || TextUtils.isEmpty(streamId)) {
            return null;
        }
        return new PkVideoSlot(streamId, userId, overlay, blurDp);
    }

    @Nullable
    public static List<PkVideoSlot> collectVisiblePkSlots(
            @Nullable PkVideoSlot self,
            @Nullable PkVideoSlot other,
            @Nullable PkVideoSlot third,
            @Nullable PkVideoSlot fourth) {
        List<PkVideoSlot> slots = new ArrayList<>(4);
        if (self != null) {
            slots.add(self);
        }
        if (other != null) {
            slots.add(other);
        }
        if (third != null) {
            slots.add(third);
        }
        if (fourth != null) {
            slots.add(fourth);
        }
        return slots.isEmpty() ? null : slots;
    }

    private static void scheduleFallback(RoundedImageView overlay,
                                         RoundedImageView blurDp,
                                         String userId,
                                         String streamId) {
        cancelFallback(overlay);
        Runnable fallback = () -> {
            if (!isCameraOpenForPkUser(userId)) {
                return;
            }
            if (overlay.getVisibility() != VISIBLE) {
                showAppIconPlaceholder(overlay, blurDp);
            }
        };
        overlay.setTag(fallback);
        overlay.postDelayed(fallback, FALLBACK_DELAY_MS);
    }

    private static void cancelFallback(RoundedImageView overlay) {
        Object tag = overlay.getTag();
        if (tag instanceof Runnable) {
            overlay.removeCallbacks((Runnable) tag);
            overlay.setTag(null);
        }
    }

    private static boolean isCameraOpenForPkUser(@Nullable String userId) {
        if (TextUtils.isEmpty(userId)) {
            return true;
        }
        PKService.PKBattleInfo info = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
        if (info == null || info.pkUserList == null) {
            return true;
        }
        for (PKUser pkUser : info.pkUserList) {
            if (userId.equals(pkUser.userID)) {
                return pkUser.isCameraOpen();
            }
        }
        return true;
    }
}
