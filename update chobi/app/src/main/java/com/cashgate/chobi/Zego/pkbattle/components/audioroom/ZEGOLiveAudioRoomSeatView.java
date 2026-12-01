package com.cashgate.chobi.Zego.pkbattle.components.audioroom;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.text.TextUtils.TruncateAt;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.makeramen.roundedimageview.RoundedImageView;

import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.SVGADrawable;
import java.net.URL;
import java.net.MalformedURLException;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieDrawable;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.components.LetterIconView;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.api.ApiClient;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ZEGOLiveAudioRoomSeatView extends LinearLayout {

    private ImageView seatIconBackground;
    private RoundedImageView userCustomAvatarView;
    private LetterIconView letterIconView;
    private ImageView hostTagView;
    private TextView userNameView;

    private View pulseView; // Normal seat pulse
    private AnimatorSet pulseAnimSet;

    private View pulseViewHost; // Host seat pulse
    private AnimatorSet pulseAnimSetHost;
    private LottieAnimationView lootleView; // ⭐ new lootle animation
    protected SVGAImageView svgaAvatar; // ⭐ SVGA animation for profile top

    private com.cashgate.chobi.utils.api.ApiInterface apiInterface;

    // Guard to avoid duplicate getProfile calls per user
    private String lastProfileUserId = null;
    private boolean isLoadingProfile = false;
    private Call<ProfileResponse> profileCallRef = null;

    public ZEGOLiveAudioRoomSeatView(@NonNull Context context) {
        super(context);
        initView();
        apiInterface = ApiClient.INSTANCE.getClient(context)
                .create(com.cashgate.chobi.utils.api.ApiInterface.class);
    }

    public ZEGOLiveAudioRoomSeatView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public ZEGOLiveAudioRoomSeatView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    private void initView() {
        setOrientation(VERTICAL);
        setClipChildren(false);
        setClipToPadding(false);
        DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();

        // Container for seat
        FrameLayout contentLayout = new FrameLayout(getContext());
        contentLayout.setClipChildren(false);
        contentLayout.setClipToPadding(false);
        LayoutParams contentLayoutParams = new LayoutParams(
                Utils.dp2px(45, displayMetrics),
                Utils.dp2px(45, displayMetrics));
        contentLayoutParams.gravity = Gravity.CENTER_HORIZONTAL;
        addView(contentLayout, contentLayoutParams);

        // --- Normal seat pulse view ---
        pulseView = new View(getContext());
        FrameLayout.LayoutParams pulseParams = new FrameLayout.LayoutParams(
                Utils.dp2px(66, displayMetrics),
                Utils.dp2px(66, displayMetrics));
        pulseParams.gravity = Gravity.CENTER;
        pulseView.setBackgroundResource(R.drawable.pulse_circle);
        pulseView.setVisibility(GONE);
        contentLayout.addView(pulseView, 0, pulseParams);

        // --- Host seat pulse view (bigger) ---
        pulseViewHost = new View(getContext());
        FrameLayout.LayoutParams pulseHostParams = new FrameLayout.LayoutParams(
                Utils.dp2px(200, displayMetrics),
                Utils.dp2px(200, displayMetrics));
        pulseHostParams.gravity = Gravity.CENTER;
        pulseViewHost.setBackgroundResource(R.drawable.pulse_circle);
        pulseViewHost.setVisibility(GONE);
        contentLayout.addView(pulseViewHost, 0, pulseHostParams);

        // Seat background
        FrameLayout.LayoutParams avatarParams = new FrameLayout.LayoutParams(
                Utils.dp2px(54, displayMetrics),
                Utils.dp2px(54, displayMetrics));
        avatarParams.gravity = Gravity.CENTER;
        seatIconBackground = new ImageView(getContext());
        seatIconBackground.setBackgroundResource(R.drawable.audioroom_icon_lock_seat);
        contentLayout.addView(seatIconBackground, avatarParams);

        // --- LOOTLE ANIMATION (centered on avatar) ---
        lootleView = new LottieAnimationView(getContext());
        lootleView.setAnimation("mic-eidted.json"); // must be in assets/
        lootleView.setRepeatCount(LottieDrawable.INFINITE);
        lootleView.setVisibility(GONE);

        // Match size to avatar, or slightly bigger for glowing effect
        int avatarSize = Utils.dp2px(54, displayMetrics); // same as userCustomAvatarView
        int lootleSize = avatarSize + Utils.dp2px(20, displayMetrics); // little larger

        FrameLayout.LayoutParams lootleParams = new FrameLayout.LayoutParams(
                lootleSize,
                lootleSize);
        lootleParams.gravity = Gravity.CENTER;

        // Add BEFORE avatar, so it stays behind
        contentLayout.addView(lootleView, lootleParams);

        // --- SVGA AVATAR (centered on avatar frame overlay) ---
        svgaAvatar = new SVGAImageView(getContext());
        svgaAvatar.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        svgaAvatar.setClickable(false);
        svgaAvatar.setFocusable(false);
        svgaAvatar.setVisibility(GONE);
        // Size it larger than the avatar for the frame effect
        int svgaSize = avatarSize + Utils.dp2px(30, displayMetrics);
        FrameLayout.LayoutParams svgaParams = new FrameLayout.LayoutParams(svgaSize, svgaSize);
        svgaParams.gravity = Gravity.CENTER;

        // Letter avatar
        avatarParams.gravity = Gravity.CENTER;
        letterIconView = new LetterIconView(getContext());
        letterIconView.setCircleBackgroundRadius(avatarParams.width / 2);
        letterIconView.setLetter("");
        contentLayout.addView(letterIconView, avatarParams);

        // User Custom Avatar
        userCustomAvatarView = new RoundedImageView(getContext());
        userCustomAvatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        userCustomAvatarView.setOval(true);
        contentLayout.addView(userCustomAvatarView, avatarParams);

        // Add SVGA on top of avatar
        contentLayout.addView(svgaAvatar, svgaParams);

        // Host tag
        hostTagView = new ImageView(getContext());
        hostTagView.setImageResource(R.drawable.audioroom_icon_seat_host);
        hostTagView.setVisibility(GONE);
        FrameLayout.LayoutParams hostTagParams = new FrameLayout.LayoutParams(-2, -2);
        hostTagParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        hostTagParams.bottomMargin = Utils.dp2px(4, displayMetrics);
        contentLayout.addView(hostTagView, hostTagParams);

        // Username
        userNameView = new TextView(getContext());
        userNameView.setEllipsize(TruncateAt.END);
        userNameView.setGravity(Gravity.CENTER);
        userNameView.setSingleLine();
        userNameView.setTextColor(Color.WHITE);
        userNameView.setTypeface(null, Typeface.BOLD);
        userNameView.setPadding(Utils.dp2px(4, displayMetrics), 0,
                Utils.dp2px(4, displayMetrics), 0);
        userNameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        LayoutParams userNameParams = new LayoutParams(
                Utils.dp2px(66, displayMetrics),
                Utils.dp2px(14, displayMetrics));
        addView(userNameView, userNameParams);

        setupPulseAnimation();
        setupPulseAnimationHost();
    }

    private void setupPulseAnimation() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(pulseView, "scaleX", 1f, 1.4f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(pulseView, "scaleY", 1f, 1.4f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(pulseView, "alpha", 1f, 0f);

        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        alpha.setRepeatCount(ObjectAnimator.INFINITE);

        scaleX.setDuration(800);
        scaleY.setDuration(800);
        alpha.setDuration(800);

        pulseAnimSet = new AnimatorSet();
        pulseAnimSet.playTogether(scaleX, scaleY, alpha);
    }

    private void setupPulseAnimationHost() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(pulseViewHost, "scaleX", 1f, 1.4f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(pulseViewHost, "scaleY", 1f, 1.4f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(pulseViewHost, "alpha", 1f, 0f);

        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        alpha.setRepeatCount(ObjectAnimator.INFINITE);

        scaleX.setDuration(800);
        scaleY.setDuration(800);
        alpha.setDuration(800);

        pulseAnimSetHost = new AnimatorSet();
        pulseAnimSetHost.playTogether(scaleX, scaleY, alpha);
    }

    // --- Public speaking methods ---
    public void startSpeaking() {
        pulseView.setVisibility(VISIBLE);
        if (!pulseAnimSet.isRunning())
            pulseAnimSet.start();
        if (lootleView != null) {
            lootleView.setVisibility(VISIBLE);
            lootleView.playAnimation();
        }
    }

    public void stopSpeaking() {
        if (pulseAnimSet.isRunning())
            pulseAnimSet.cancel();
        pulseView.setVisibility(GONE);
        if (lootleView != null) {
            lootleView.cancelAnimation();
            lootleView.setVisibility(GONE);
        }
    }

    public void startSpeakingHost() {

        pulseViewHost.setVisibility(VISIBLE);
        Log.e("jjj", "startSpeakingHost: " + pulseAnimSetHost.isRunning());
        if (!pulseAnimSetHost.isRunning())
            pulseAnimSetHost.start();
    }

    public void stopSpeakingHost() {
        if (pulseAnimSetHost.isRunning())
            pulseAnimSetHost.cancel();
        pulseViewHost.setVisibility(GONE);
    }

    // --- User update ---
    public void onUserUpdate(ZEGOSDKUser audioRoomUser) {
        if (audioRoomUser != null)
            addUserToSeat(audioRoomUser);
        else
            removeUserFromSeat();
    }

    private void removeUserFromSeat() {
        letterIconView.setLetter("");
        userNameView.setText("");
        userCustomAvatarView.setImageDrawable(null);
        svgaAvatar.setVisibility(GONE);
        // reset guard and cancel any in-flight request
        lastProfileUserId = null;
        isLoadingProfile = false;
        if (profileCallRef != null) {
            profileCallRef.cancel();
            profileCallRef = null;
        }
    }

    private void addUserToSeat(ZEGOSDKUser audioRoomUser) {
        letterIconView.setLetter(audioRoomUser.userName.toUpperCase());
        userNameView.setText(audioRoomUser.userName);
        String avatarUrl = ZEGOLiveAudioRoomManager.getInstance().getUserAvatar(audioRoomUser.userID);
        onUserAvatarUpdated(avatarUrl, audioRoomUser.userID);
        getProfile(audioRoomUser.userID);
    }

    public void onLockChanged(boolean lock) {
        seatIconBackground.setBackgroundResource(lock
                ? R.drawable.audioroom_icon_lock_seat
                : R.drawable.audioroom_icon_seat);
    }

    public void onUserAvatarUpdated(String url, String userID) {
        if (TextUtils.isEmpty(url)) {
            userCustomAvatarView.setImageDrawable(null);
            // existing profile fetch logic...
            return;
        }
        if (!userCustomAvatarView.isAttachedToWindow())
            return;

        userCustomAvatarView.post(() -> {
            if (!userCustomAvatarView.isAttachedToWindow())
                return;
            Glide.with(userCustomAvatarView)
                    .load(url)
                    .apply(RequestOptions.circleCropTransform())
                    .into(userCustomAvatarView);
        });
    }

    private void getProfile(String userId) {
        if (userId != null && apiInterface != null) {
            isLoadingProfile = true;
            ProfileRequest request = new ProfileRequest();
            request.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
            request.setProfileId(userId);

            Call<ProfileResponse> call = apiInterface.getProfile(request);
            profileCallRef = call;
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call,
                        @NotNull Response<ProfileResponse> response) {
                    try {
                        if (response.isSuccessful() && response.body() != null && "true".equals(response.body().getStatus())) {
                            Log.e("king", "onResponse: "+new Gson().toJson(response.body()) );
                            Glide.with(getContext())
                                    .load(response.body().getUserImage())
                                    .apply(RequestOptions.circleCropTransform())
                                    .into(userCustomAvatarView);
                            lastProfileUserId = userId;

                            loadSVGA(response.body().getIs_crown_url());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        isLoadingProfile = false;
                        profileCallRef = null;
                    }
                }

                @Override
                public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                    call.cancel();
                    isLoadingProfile = false;
                    profileCallRef = null;
                }
            });
        }
    }

    public void showHostTag() {
        hostTagView.setVisibility(VISIBLE);
    }

    public void hideHostTag() {
        hostTagView.setVisibility(GONE);
    }

    public void loadSVGA(String url) {
        Log.e("SeatSVGA", "Loading URL: " + url);
        if (TextUtils.isEmpty(url)) {
            svgaAvatar.setVisibility(GONE);
            return;
        }
        svgaAvatar.setVisibility(VISIBLE);
        SVGAParser parser = new SVGAParser(getContext());
        try {
            parser.decodeFromURL(new URL(url), new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(@NonNull SVGAVideoEntity videoItem) {
                    Log.e("SeatSVGA", "onComplete! playing animation.");
                    SVGADrawable drawable = new SVGADrawable(videoItem);
                    svgaAvatar.setImageDrawable(drawable);
                    svgaAvatar.startAnimation();
                }

                @Override
                public void onError() {
                    Log.e("SeatSVGA", "onError! failed to load animation.");
                    svgaAvatar.setVisibility(GONE);
                }
            }, null);
        } catch (MalformedURLException e) {
            e.printStackTrace();
            svgaAvatar.setVisibility(GONE);
        }
    }
}
