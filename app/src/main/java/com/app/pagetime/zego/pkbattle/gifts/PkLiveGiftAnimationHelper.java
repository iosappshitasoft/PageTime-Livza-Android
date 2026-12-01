package com.app.pagetime.zego.pkbattle.gifts;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.app.pagetime.R;
import com.app.pagetime.model.Gift;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import im.zego.zegoexpress.ZegoMediaPlayer;
import im.zego.zegoexpress.callback.IZegoMediaPlayerEventHandler;
import im.zego.zegoexpress.callback.IZegoMediaPlayerLoadResourceCallback;
import im.zego.zegoexpress.constants.ZegoAlphaLayoutType;
import im.zego.zegoexpress.constants.ZegoMediaPlayerState;
import im.zego.zegoexpress.constants.ZegoMultimediaLoadType;
import im.zego.zegoexpress.constants.ZegoViewMode;
import im.zego.zegoexpress.entity.ZegoCanvas;
import im.zego.zegoexpress.entity.ZegoMediaPlayerResource;

/**
 * Chobi-style gift animation — Zego alpha MP4 overlay. Optimized for instant start on Send.
 */
public final class PkLiveGiftAnimationHelper {

    private static final String TAG = "PkLiveGiftAnim";
    private static final long IMAGE_FALLBACK_MS = 2200L;
    /** Safety: never leave gift layer stuck if PLAY_ENDED is missed. */
    private static final long MP4_WATCHDOG_MS = 20000L;

    private final Activity activity;
    private final FrameLayout giftPlayerLay;
    @Nullable
    private final ImageView imgGiftFallback;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<PkLiveGiftPlaybackItem> queue = new ArrayList<>();
    private final AtomicBoolean finishing = new AtomicBoolean(false);
    private final AtomicInteger loadGeneration = new AtomicInteger(0);

    private boolean playing;
    private boolean released;
    /** Ignore NO_PLAY that fires when we intentionally stop the player. */
    private boolean stoppingPlayer;
    private boolean playerReady;
    @Nullable
    private SurfaceView giftSurfaceView;
    @Nullable
    private ZegoMediaPlayer giftMediaPlayer;
    @Nullable
    private Runnable watchdogRunnable;
    /** Last successfully loaded remote URL. */
    @Nullable
    private String lastLoadedUrl;

    public PkLiveGiftAnimationHelper(@NonNull Activity activity,
                                     @NonNull FrameLayout giftPlayerLay,
                                     @Nullable ImageView imgGiftFallback) {
        this.activity = activity;
        this.giftPlayerLay = giftPlayerLay;
        this.imgGiftFallback = imgGiftFallback;
        giftPlayerLay.setBackgroundColor(Color.TRANSPARENT);
        giftPlayerLay.setClickable(false);
        giftPlayerLay.setFocusable(false);
        // Warm player + transparent surface so first Send does not wait on create/attach.
        mainHandler.post(this::prewarm);
    }

    /** Create MediaPlayer + Surface early (safe to call multiple times). */
    public void prewarm() {
        if (released || activity.isFinishing()) {
            return;
        }
        try {
            ensureGiftPlayer();
            attachSurfaceIfNeeded();
            bindTransparentCanvas();
            if (giftSurfaceView != null) {
                giftSurfaceView.setVisibility(View.INVISIBLE);
            }
            // Keep layer in hierarchy but not visible until a gift plays.
            giftPlayerLay.setVisibility(View.INVISIBLE);
            giftPlayerLay.setBackgroundColor(Color.TRANSPARENT);
        } catch (Exception e) {
            Log.w(TAG, "prewarm: " + e.getMessage());
        }
    }

    /**
     * Optional prefetch hook. Intentionally a no-op: loading into the shared
     * MediaPlayer before Send races with playback and can block animation.
     */
    public void preloadGift(@Nullable Gift gift) {
        // no-op
    }

    public void enqueueGift(@NonNull Gift gift) {
        if (released || activity.isFinishing()) {
            return;
        }
        String type = gift.resolvedIconType();
        PkLiveGiftPlaybackItem item;
        if ("mp4".equals(type)) {
            String mp4 = PkLiveGiftUrls.mp4Url(gift);
            if (TextUtils.isEmpty(mp4)) {
                type = "image";
                item = imageItem(gift, type);
            } else {
                String dir = TextUtils.isEmpty(gift.getGiftDirection())
                        ? "left"
                        : gift.getGiftDirection();
                item = new PkLiveGiftPlaybackItem(
                        "mp4",
                        mp4,
                        dir,
                        null,
                        gift.getGiftTitle(),
                        PkLiveGiftUrls.iconUrl(gift),
                        gift.getAnimationDuration());
            }
        } else if ("svga".equals(type)) {
            item = new PkLiveGiftPlaybackItem(
                    "svga",
                    null,
                    null,
                    PkLiveGiftUrls.absolute(gift.getGftSvgaIcon(),
                            com.app.pagetime.utils.Constants.GIFT_IMAGE_URL),
                    gift.getGiftTitle(),
                    PkLiveGiftUrls.iconUrl(gift),
                    gift.getAnimationDuration());
        } else {
            item = imageItem(gift, "image");
        }
        queue.add(item);
        if (!playing) {
            playNext();
        }
    }

    private static PkLiveGiftPlaybackItem imageItem(@NonNull Gift gift, @NonNull String type) {
        return new PkLiveGiftPlaybackItem(
                type,
                null,
                null,
                null,
                gift.getGiftTitle(),
                PkLiveGiftUrls.iconUrl(gift),
                gift.getAnimationDuration());
    }

    public void enqueuePlayback(@NonNull PkLiveGiftPlaybackItem item) {
        if (released || activity.isFinishing()) {
            return;
        }
        queue.add(item);
        if (!playing) {
            playNext();
        }
    }

    private void playNext() {
        cancelWatchdog();
        finishing.set(false);
        if (released || activity.isFinishing()) {
            playing = false;
            return;
        }
        if (queue.isEmpty()) {
            playing = false;
            hidePlayer();
            return;
        }
        playing = true;
        PkLiveGiftPlaybackItem item = queue.get(0);
        if ("mp4".equalsIgnoreCase(item.type) && !TextUtils.isEmpty(item.videoPath)) {
            playMp4(item);
        } else {
            playImageFallback(item);
        }
    }

    private void playMp4(@NonNull PkLiveGiftPlaybackItem item) {
        prepareTransparentOverlay();
        // Never flash gift icon on Send — only alpha MP4 (image only if MP4 fails).
        if (imgGiftFallback != null) {
            imgGiftFallback.animate().cancel();
            imgGiftFallback.setVisibility(View.GONE);
        }
        final int gen = loadGeneration.incrementAndGet();
        try {
            ensureGiftPlayer();
            attachSurfaceIfNeeded();
            if (giftSurfaceView != null) {
                giftSurfaceView.setVisibility(View.VISIBLE);
            }
            bindTransparentCanvas();

            ZEGOSDKManager.getInstance().expressService.setMediaPlayerEventHandler(
                    new IZegoMediaPlayerEventHandler() {
                        @Override
                        public void onMediaPlayerStateUpdate(ZegoMediaPlayer mediaPlayer,
                                                             ZegoMediaPlayerState state,
                                                             int errorCode) {
                            if (stoppingPlayer || gen != loadGeneration.get()) {
                                return;
                            }
                            if (state == ZegoMediaPlayerState.PLAY_ENDED) {
                                mainHandler.post(() -> finishCurrentAndContinue());
                            } else if (errorCode != 0 && state != ZegoMediaPlayerState.PLAYING) {
                                Log.w(TAG, "mp4 state=" + state + " err=" + errorCode);
                                mainHandler.post(() -> {
                                    if (!finishing.get() && gen == loadGeneration.get()) {
                                        playImageFallback(item);
                                    }
                                });
                            }
                        }
                    });

            loadAndStartMp4(item, gen);
        } catch (Exception e) {
            Log.e(TAG, "playMp4 failed", e);
            playImageFallback(item);
        }
    }

    private void loadAndStartMp4(@NonNull PkLiveGiftPlaybackItem item, int gen) {
        ZegoMediaPlayerResource resource = buildResource(item.videoPath, item.audioOrDirection);
        ZEGOSDKManager.getInstance().expressService.loadResourceFile(resource,
                new IZegoMediaPlayerLoadResourceCallback() {
                    @Override
                    public void onLoadResourceCallback(int errorCode) {
                        mainHandler.post(() -> {
                            if (released || activity.isFinishing() || finishing.get()
                                    || gen != loadGeneration.get()) {
                                return;
                            }
                            if (errorCode == 0 && giftMediaPlayer != null) {
                                try {
                                    lastLoadedUrl = item.videoPath;
                                    attachSurfaceIfNeeded();
                                    if (giftSurfaceView != null) {
                                        giftSurfaceView.setVisibility(View.VISIBLE);
                                    }
                                    bindTransparentCanvas();
                                    giftMediaPlayer.start();
                                    armWatchdog();
                                } catch (Exception e) {
                                    Log.w(TAG, "mp4 start: " + e.getMessage());
                                    playImageFallback(item);
                                }
                            } else {
                                Log.w(TAG, "mp4 load error=" + errorCode + " url=" + item.videoPath);
                                lastLoadedUrl = null;
                                playImageFallback(item);
                            }
                        });
                    }
                });
    }

    @NonNull
    private ZegoMediaPlayerResource buildResource(@NonNull String url, @Nullable String direction) {
        ZegoMediaPlayerResource resource = new ZegoMediaPlayerResource();
        resource.loadType = ZegoMultimediaLoadType.FILE_PATH;
        // Prefer disk cache path from ExpressService when available.
        String cached = ZEGOSDKManager.getInstance().expressService.resolveCachedMediaPath(url);
        resource.filePath = !TextUtils.isEmpty(cached) ? cached : url;
        resource.alphaLayout = resolveAlphaLayout(direction);
        return resource;
    }

    private static ZegoAlphaLayoutType resolveAlphaLayout(@Nullable String direction) {
        if (TextUtils.isEmpty(direction)) {
            return ZegoAlphaLayoutType.LEFT;
        }
        switch (direction.trim().toLowerCase()) {
            case "right":
                return ZegoAlphaLayoutType.RIGHT;
            case "none":
                // NONE paints opaque black over stream — keep LEFT for gift FX.
                return ZegoAlphaLayoutType.RIGHT;
            case "left":
            default:
                return ZegoAlphaLayoutType.RIGHT;
        }
    }

    private void playImageFallback(@NonNull PkLiveGiftPlaybackItem item) {
        cancelWatchdog();
        prepareTransparentOverlay();
        stopPlayerQuietly();
        if (giftSurfaceView != null) {
            giftSurfaceView.setVisibility(View.INVISIBLE);
        }
        if (imgGiftFallback == null) {
            mainHandler.postDelayed(this::finishCurrentAndContinue, IMAGE_FALLBACK_MS);
            return;
        }
        imgGiftFallback.setVisibility(View.VISIBLE);
        imgGiftFallback.setAlpha(0f);
        Glide.with(activity)
                .load(item.giftIcon)
                .apply(new RequestOptions()
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .placeholder(R.drawable.gift)
                        .error(R.drawable.gift))
                .into(imgGiftFallback);
        imgGiftFallback.animate().cancel();
        imgGiftFallback.animate().alpha(1f).setDuration(120).start();
        long hold = item.animationDuration > 0
                ? Math.max(1000L, (long) (item.animationDuration * 1000L))
                : IMAGE_FALLBACK_MS;
        mainHandler.postDelayed(() -> {
            if (released || activity.isFinishing()) {
                finishCurrentAndContinue();
                return;
            }
            if (imgGiftFallback != null) {
                imgGiftFallback.animate().cancel();
                imgGiftFallback.animate().alpha(0f).setDuration(160)
                        .withEndAction(this::finishCurrentAndContinue)
                        .start();
            } else {
                finishCurrentAndContinue();
            }
        }, hold);
    }

    private void finishCurrentAndContinue() {
        if (!finishing.compareAndSet(false, true)) {
            return;
        }
        cancelWatchdog();
        stopPlayerQuietly();
        try {
            if (giftMediaPlayer != null) {
                giftMediaPlayer.clearView();
            }
        } catch (Exception ignored) {
        }
        // Keep SurfaceView attached — only hide. Re-attach was a major delay source.
        if (giftSurfaceView != null) {
            giftSurfaceView.setVisibility(View.INVISIBLE);
        }
        if (imgGiftFallback != null) {
            imgGiftFallback.animate().cancel();
            imgGiftFallback.setVisibility(View.GONE);
            imgGiftFallback.setAlpha(1f);
        }
        if (!queue.isEmpty()) {
            queue.remove(0);
        }
        playing = !queue.isEmpty();
        if (queue.isEmpty()) {
            hidePlayer();
            finishing.set(false);
            playing = false;
            return;
        }
        finishing.set(false);
        playNext();
    }

    private void prepareTransparentOverlay() {
        giftPlayerLay.setBackgroundColor(Color.TRANSPARENT);
        giftPlayerLay.setVisibility(View.VISIBLE);
        giftPlayerLay.setClipChildren(false);
        giftPlayerLay.setClipToPadding(false);
        giftPlayerLay.setClickable(false);
        giftPlayerLay.setFocusable(false);
    }

    private void ensureGiftPlayer() {
        if (giftMediaPlayer == null) {
            giftMediaPlayer = ZEGOSDKManager.getInstance().expressService.getMediaPlayer();
            playerReady = false;
        }
        if (giftMediaPlayer != null && !playerReady) {
            try {
                giftMediaPlayer.enableRepeat(false);
                giftMediaPlayer.setPlayVolume(100);
                // Faster first-byte for remote gift MP4s + persist after download.
                giftMediaPlayer.setNetWorkResourceMaxCache(8 * 1024 * 1024, 5000);
                File cacheDir = new File(activity.getCacheDir(), "pk_gift_mp4");
                //noinspection ResultOfMethodCallIgnored
                cacheDir.mkdirs();
                giftMediaPlayer.enableLocalCache(true, cacheDir.getAbsolutePath());
                playerReady = true;
            } catch (Exception e) {
                Log.w(TAG, "configure player: " + e.getMessage());
                playerReady = true;
            }
        }
        if (giftSurfaceView == null) {
            giftSurfaceView = new SurfaceView(activity);
            giftSurfaceView.setBackgroundColor(Color.TRANSPARENT);
            giftSurfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
            giftSurfaceView.setZOrderMediaOverlay(true);
            giftSurfaceView.setZOrderOnTop(true);
            bindTransparentCanvas();
        }
    }

    private void bindTransparentCanvas() {
        if (giftMediaPlayer == null || giftSurfaceView == null) {
            return;
        }
        try {
            ZegoCanvas canvas = new ZegoCanvas(giftSurfaceView);
            canvas.alphaBlend = true;
            canvas.viewMode = ZegoViewMode.ASPECT_FILL;
            giftMediaPlayer.setPlayerCanvas(canvas);
        } catch (Exception e) {
            Log.w(TAG, "bindTransparentCanvas: " + e.getMessage());
        }
    }

    private void attachSurfaceIfNeeded() {
        if (giftSurfaceView == null || released || activity.isFinishing()) {
            return;
        }
        ViewParent parent = giftSurfaceView.getParent();
        if (parent == null) {
            try {
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                int overscan = (int) (12f * activity.getResources().getDisplayMetrics().density);
                lp.setMargins(-overscan, -overscan, -overscan, -overscan);
                giftPlayerLay.addView(giftSurfaceView, lp);
            } catch (Exception e) {
                Log.w(TAG, "attachSurface: " + e.getMessage());
            }
        }
        giftSurfaceView.setScaleX(1.1f);
        giftSurfaceView.setScaleY(1.1f);
    }

    private void detachSurface() {
        try {
            if (giftSurfaceView != null && giftSurfaceView.getParent() != null) {
                giftPlayerLay.removeView(giftSurfaceView);
            }
        } catch (Exception ignored) {
        }
    }

    private void stopPlayerQuietly() {
        stoppingPlayer = true;
        try {
            if (giftMediaPlayer != null) {
                giftMediaPlayer.stop();
            }
        } catch (Exception ignored) {
        } finally {
            mainHandler.postDelayed(() -> stoppingPlayer = false, 40L);
        }
    }

    private void armWatchdog() {
        cancelWatchdog();
        watchdogRunnable = () -> {
            Log.w(TAG, "mp4 watchdog — forcing finish (stuck playback)");
            finishCurrentAndContinue();
        };
        mainHandler.postDelayed(watchdogRunnable, MP4_WATCHDOG_MS);
    }

    private void cancelWatchdog() {
        if (watchdogRunnable != null) {
            mainHandler.removeCallbacks(watchdogRunnable);
            watchdogRunnable = null;
        }
    }

    private void hidePlayer() {
        cancelWatchdog();
        // Keep surface in hierarchy for next gift — avoid recreate lag.
        if (giftSurfaceView != null) {
            giftSurfaceView.setVisibility(View.INVISIBLE);
        }
        giftPlayerLay.setVisibility(View.INVISIBLE);
        giftPlayerLay.setBackgroundColor(Color.TRANSPARENT);
        if (imgGiftFallback != null) {
            imgGiftFallback.setVisibility(View.GONE);
        }
    }

    public void release() {
        released = true;
        cancelWatchdog();
        mainHandler.removeCallbacksAndMessages(null);
        queue.clear();
        playing = false;
        finishing.set(false);
        lastLoadedUrl = null;
        stopPlayerQuietly();
        detachSurface();
        giftPlayerLay.setVisibility(View.GONE);
        if (imgGiftFallback != null) {
            imgGiftFallback.setVisibility(View.GONE);
        }
        giftSurfaceView = null;
        giftMediaPlayer = null;
        playerReady = false;
    }
}
