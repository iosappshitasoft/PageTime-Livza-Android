package com.app.pagetime.zego.pkbattle.gifts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Queued gift animation item (Chobi {@code GiftList} equivalent).
 */
public final class PkLiveGiftPlaybackItem {

    @NonNull
    public final String type;
    @Nullable
    public final String videoPath;
    @Nullable
    public final String audioOrDirection;
    @Nullable
    public final String svgaPath;
    @Nullable
    public final String giftTitle;
    @Nullable
    public final String giftIcon;
    public final double animationDuration;

    public PkLiveGiftPlaybackItem(@NonNull String type,
                                  @Nullable String videoPath,
                                  @Nullable String audioOrDirection,
                                  @Nullable String svgaPath,
                                  @Nullable String giftTitle,
                                  @Nullable String giftIcon,
                                  double animationDuration) {
        this.type = type;
        this.videoPath = videoPath;
        this.audioOrDirection = audioOrDirection;
        this.svgaPath = svgaPath;
        this.giftTitle = giftTitle;
        this.giftIcon = giftIcon;
        this.animationDuration = animationDuration;
    }
}
