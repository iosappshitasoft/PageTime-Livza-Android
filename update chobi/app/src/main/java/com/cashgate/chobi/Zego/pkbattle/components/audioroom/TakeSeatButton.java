package com.cashgate.chobi.Zego.pkbattle.components.audioroom;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager;
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestExtendedData;
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestType;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.express.ZTextButton;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.IZIMEventHandler;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequest;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequestCallback;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.ToastUtil;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils;

import java.util.Objects;

public class TakeSeatButton extends ZTextButton {

    private String mRequestID;
    private TakeSeatListener takeSeatListener; // 🔥 listener reference

    public TakeSeatButton(@NonNull Context context) {
        super(context);
    }

    public TakeSeatButton(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public TakeSeatButton(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    // ✅ Allow external class to set the listener
    public void setTakeSeatListener(TakeSeatListener listener) {
        this.takeSeatListener = listener;
    }

    @Override
    protected void initView() {
        super.initView();
        setTextColor(Color.WHITE);
        setTextSize(13);
        setGravity(Gravity.CENTER);
        DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();
        setPadding(Utils.dp2px(14, displayMetrics), 0, Utils.dp2px(16, displayMetrics), 0);
        setCompoundDrawablePadding(Utils.dp2px(6, displayMetrics));


        ZEGOSDKManager.getInstance().zimService.addEventHandler(new IZIMEventHandler() {
            @Override
            public void onSendRoomRequest(int errorCode, String requestID, String extendedData) {
                if (Objects.equals(requestID, mRequestID)) {
                    updateUI();
                }
            }

            @Override
            public void onCancelOutgoingRoomRequest(int errorCode, String requestID, String extendedData) {
                if (errorCode == 0 && Objects.equals(requestID, mRequestID)) {
                    mRequestID = null;
                    updateUI();
                }
            }

            @Override
            public void onOutgoingRoomRequestAccepted(String requestID, String extendedData) {
                if (Objects.equals(requestID, mRequestID)) {
                    mRequestID = null;
                    updateUI();
                    if (takeSeatListener != null) {
                        takeSeatListener.onSeatRequestAccepted(); // 🔥 callback
                    }
                }
            }

            @Override
            public void onOutgoingRoomRequestRejected(String requestID, String extendedData) {
                if (Objects.equals(requestID, mRequestID)) {
                    mRequestID = null;
                    updateUI();
                    if (takeSeatListener != null) {
                        takeSeatListener.onSeatRequestRejected(); // 🔥 callback
                    }
                }
            }
        });
        updateUI();
    }

    @Override
    protected void afterClick() {
        super.afterClick();
        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        ZEGOSDKUser hostUser = ZEGOLiveAudioRoomManager.getInstance().getHostUser();
        if (localUser == null) {
            return;
        }

        if (hostUser == null) {
            RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(mRequestID);
            if (roomRequest != null) {
                ZEGOSDKManager.getInstance().zimService.cancelRoomRequest(roomRequest.requestID, new RoomRequestCallback() {
                    @Override
                    public void onRoomRequestSend(int errorCode, String requestID) {
                        mRequestID = null;
                        updateUI();
                        Log.e("Prakash", "onRoomRequestSend:1 ");
                    }
                });
                mRequestID = null;
            } else {
                mRequestID = null;
                updateUI();
            }

        } else {
            RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(mRequestID);
            if (roomRequest == null) {
                int availableSeatIndex = ZEGOLiveAudioRoomManager.getInstance().findFirstAvailableSeatIndex();
                if (availableSeatIndex == -1) {
                    ToastUtil.show(getContext(), "cannot find available seat");
                    return;
                }
                RoomRequestExtendedData extendedData = new RoomRequestExtendedData();
                extendedData.roomRequestType = RoomRequestType.REQUEST_TAKE_SEAT;
                ZEGOSDKManager.getInstance().zimService.sendRoomRequest(hostUser.userID, extendedData.toString(), new RoomRequestCallback() {
                    @Override
                    public void onRoomRequestSend(int errorCode, String requestID) {
                        if (errorCode == 0) {
                            mRequestID = requestID;
                            Log.e("Prakash", "onRoomRequestSend:2 "+requestID);
                            setVisibility(GONE);
                        } else {

                        }
                    }
                });
            } else {
                ZEGOSDKManager.getInstance().zimService.cancelRoomRequest(roomRequest.requestID,
                        new RoomRequestCallback() {
                            @Override
                            public void onRoomRequestSend(int errorCode, String requestID) {
                                mRequestID = null;
                                updateUI();
                            }
                        });
            }
        }
    }

    public void updateUI() {
        RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(mRequestID);

        setBackgroundResource(android.R.color.transparent);
        setGravity(Gravity.CENTER);
        setText("Request");
        setTextColor(getResources().getColor(R.color.colorWhite));
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 8);

        Drawable seatDrawable = getContext().getResources().getDrawable(R.drawable.audioroom_icon_seat);
        int drawableSize = Utils.dp2px(24, getResources().getDisplayMetrics());
        seatDrawable.setBounds(0, 0, drawableSize, drawableSize);
        setCompoundDrawables(null, seatDrawable, null, null);
        setCompoundDrawablePadding(Utils.dp2px(4, getResources().getDisplayMetrics()));
    }

    // 🔥 Interface
    public interface TakeSeatListener {
        void onSeatRequestAccepted();
        void onSeatRequestRejected();
    }
}
