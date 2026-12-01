package com.cashgate.chobi.Zego.pkbattle.components.audioroom;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.TextView;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.utils.widget.ImageFilterView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager;
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestExtendedData;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.IZIMEventHandler;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequest;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import im.zego.zim.ZIM;
import im.zego.zim.entity.ZIMUserInfo;

public class RoomRequestButton extends FrameLayout {

    private ImageView imageView;
    private ImageFilterView redPoint;
    private int roomRequestType;
    private AnimatorSet redPointAnimator;

    public RoomRequestButton(@NonNull Context context) {
        super(context);
        initView();
    }

    public RoomRequestButton(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public RoomRequestButton(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    public RoomRequestButton(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr,
                             int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView();
    }

    public void setRoomRequestType(int roomRequestType) {
        this.roomRequestType = roomRequestType;
    }

    protected void initView() {
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();

        // Create the TextView
        TextView roomRequestTV = new TextView(getContext());
        roomRequestTV.setId(View.generateViewId());
        roomRequestTV.setText(getContext().getString(R.string.c_host));
        roomRequestTV.setTextColor(getResources().getColor(R.color.colorWhite));
        roomRequestTV.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        roomRequestTV.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        roomRequestTV.setGravity(Gravity.CENTER);

        // No background at all
        // roomRequestTV.setBackgroundResource(android.R.color.transparent);

        Drawable topDrawable = getResources().getDrawable(R.drawable.new_c_host);
        int iconSize = Utils.dp2px(24, displayMetrics);
        topDrawable.setBounds(0, 0, iconSize, iconSize);
        roomRequestTV.setCompoundDrawables(null, topDrawable, null, null);
        roomRequestTV.setCompoundDrawablePadding(Utils.dp2px(4, displayMetrics));

        // LayoutParams - center in parent
        FrameLayout.LayoutParams tvParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        tvParams.gravity = Gravity.CENTER;
        addView(roomRequestTV, tvParams);

        // Red point for notification
        redPoint = new ImageFilterView(getContext());
        redPoint.setBackgroundColor(Color.parseColor("#FF0D23"));
        redPoint.setRoundPercent(1.0f);
        LayoutParams redPointParams = new LayoutParams(
                Utils.dp2px(10, displayMetrics),
                Utils.dp2px(10, displayMetrics)
        );
        redPointParams.gravity = Gravity.TOP | Gravity.END;
        int redPointMarginEnd = Utils.dp2px(4, displayMetrics);
        int redPointMarginTop = Utils.dp2px(2, displayMetrics);
        redPointParams.setMargins(0, redPointMarginTop, redPointMarginEnd, 0);
        addView(redPoint, redPointParams);

        hideRedPoint();

        // ZIM event handlers
        ZEGOSDKManager.getInstance().zimService.addEventHandler(new IZIMEventHandler() {
            @Override
            public void onInComingRoomRequestReceived(String requestID, String extendedData) {
                RoomRequestExtendedData data = RoomRequestExtendedData.parse(extendedData);
                showRedPoint();
            }

            @Override
            public void onInComingRoomRequestCancelled(String requestID, String extendedData) {
                checkRedPoint();
            }

            @Override
            public void onAcceptIncomingRoomRequest(int errorCode, String requestID, String extendedData) {
                checkRedPoint();
            }

            @Override
            public void onRejectIncomingRoomRequest(int errorCode, String requestID, String extendedData) {
                checkRedPoint();
            }

            @Override
            public void onRoomMemberLeft(ZIM zim, ArrayList<ZIMUserInfo> memberList, String roomID) {
                super.onRoomMemberLeft(zim, memberList, roomID);
                checkRedPoint();
            }
        });

        //setBackgroundResource(R.drawable.bg_circle_dark);
    }

    public void showRedPoint() {
        redPoint.setVisibility(View.VISIBLE);
        startRedPointAnimation();
    }

    public void hideRedPoint() {
        redPoint.setVisibility(View.GONE);
        stopRedPointAnimation();
    }

    public void checkRedPoint() {
        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        ZEGOSDKUser hostUser = ZEGOLiveAudioRoomManager.getInstance().getHostUser();
        if (Objects.equals(hostUser, localUser)) {
            List<RoomRequest> myReceivedRoomRequests = ZEGOSDKManager.getInstance().zimService.getMyReceivedRoomRequests();
            boolean showRedPoint = false;
            for (RoomRequest roomRequest : myReceivedRoomRequests) {
                String extendedData = roomRequest.extendedData;
                RoomRequestExtendedData data = RoomRequestExtendedData.parse(extendedData);
                if (data != null && data.roomRequestType == roomRequestType) {
                    showRedPoint = true;
                    break;
                }
            }
            if (showRedPoint) {
                showRedPoint();
            } else {
                hideRedPoint();
            }
        }
    }

    private void startRedPointAnimation() {
        if (redPointAnimator != null && redPointAnimator.isStarted()) {
            return;
        }
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(redPoint, View.SCALE_X, 1.0f, 1.3f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(redPoint, View.SCALE_Y, 1.0f, 1.3f, 1.0f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(redPoint, View.ALPHA, 1.0f, 0.7f, 1.0f);
        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);
        alpha.setRepeatCount(ValueAnimator.INFINITE);
        scaleX.setRepeatMode(ValueAnimator.RESTART);
        scaleY.setRepeatMode(ValueAnimator.RESTART);
        alpha.setRepeatMode(ValueAnimator.RESTART);
        scaleX.setDuration(900);
        scaleY.setDuration(900);
        alpha.setDuration(900);
        redPointAnimator = new AnimatorSet();
        redPointAnimator.playTogether(scaleX, scaleY, alpha);
        redPoint.post(() -> {
            if (redPoint.getVisibility() == View.VISIBLE) {
                redPointAnimator.start();
            }
        });
    }

    private void stopRedPointAnimation() {
        if (redPointAnimator != null) {
            for (Animator animator : redPointAnimator.getChildAnimations()) {
                animator.cancel();
            }
            redPointAnimator.cancel();
            redPointAnimator = null;
        }
        redPoint.setScaleX(1.0f);
        redPoint.setScaleY(1.0f);
        redPoint.setAlpha(1.0f);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopRedPointAnimation();
    }
}
