package com.cashgate.chobi.Zego.pkbattle.components.audioroom;

import android.Manifest.permission;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.SpecialSeatView;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.flexbox.JustifyContent;
import com.google.gson.Gson;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;
import com.cashgate.chobi.Zego.pkbattle.components.BottomActionDialog;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager.LiveAudioRoomListener;
import com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom.LiveAudioRoomLayoutConfig;
import com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom.LiveAudioRoomLayoutRowConfig;
import com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom.LiveAudioRoomSeat;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.ToastUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zim.callback.ZIMRoomAttributesBatchOperatedCallback;
import im.zego.zim.callback.ZIMRoomAttributesOperatedCallback;
import im.zego.zim.entity.ZIMError;

public class LiveAudioRoomSeatContainer extends LinearLayout {

    private long lastClickTime;
    private ZEGOSDKUser roomHostUser;
    private BottomActionDialog switchSeatDialog;
    private BottomActionDialog leaveSeatDialog;
    private BottomActionDialog kickUserSeatDialog;
    private BottomActionDialog requestTakeSeatDialog;

    private SpecialSeatView hostSeatView; // reference to the host seat view

    public LiveAudioRoomSeatContainer(@NonNull Context context) {
        super(context);
        initView();
    }

    public LiveAudioRoomSeatContainer(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public LiveAudioRoomSeatContainer(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    // Call this method whenever you get the soundLevels map

    private void initView() {
        setOrientation(LinearLayout.VERTICAL);
        setClipChildren(false);
        setClipToPadding(false);
        ZEGOSDKManager.getInstance().expressService.addEventHandler(new IExpressEngineEventHandler() {
            @Override
            public void onUserLeft(List<ZEGOSDKUser> userList) {
                for (ZEGOSDKUser zegosdkUser : userList) {
                    for (LiveAudioRoomSeat audioRoomSeat : ZEGOLiveAudioRoomManager.getInstance()
                            .getAudioRoomSeatList()) {
                        if (audioRoomSeat.isTakenByUser(zegosdkUser)) {
                            ZEGOLiveAudioRoomManager.getInstance().leaveSeat(audioRoomSeat.seatIndex,
                                    new ZIMRoomAttributesOperatedCallback() {
                                        @Override
                                        public void onRoomAttributesOperated(String roomID, ArrayList<String> errorKeys,
                                                ZIMError errorInfo) {
                                        }
                                    });
                        }
                    }
                }
            }

            @Override
            public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {

            }

            @Override
            public void onRemoteSoundLevelUpdate(HashMap<String, Float> soundLevels) {
                super.onRemoteSoundLevelUpdate(soundLevels);

                float SPEAKING_THRESHOLD = 1f; // Adjust as needed

                List<LiveAudioRoomSeat> seatList = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList();

                // Step 1: Stop everyone from speaking by default
                for (int i = 0; i < seatList.size(); i++) {
                    LiveAudioRoomSeat seat = seatList.get(i);
                    if (i == 0 && hostSeatView != null) {
                        hostSeatView.showLootle();
                    } else {
                        ZEGOLiveAudioRoomSeatView seatView = getSeatView(seat);
                        seatView.stopSpeaking();
                        hostSeatView.hideLootle();
                    }
                }

                // Step 2: Start speaking for users above threshold
                for (Map.Entry<String, Float> entry : soundLevels.entrySet()) {
                    String streamId = entry.getKey();
                    float level = entry.getValue();

                    if (level < SPEAKING_THRESHOLD)
                        continue;

                    for (int i = 0; i < seatList.size(); i++) {
                        LiveAudioRoomSeat seat = seatList.get(i);
                        if (seat.isNotEmpty() && seat.getUser().getMainStreamID() != null
                                && seat.getUser().getMainStreamID().equals(streamId)) {

                            if (i == 0 && hostSeatView != null) {
                                // Host seat
                                hostSeatView.showLootle();
                                Log.e("SeatSpeaking", "Host Index: " + i
                                        + " | Row: " + seat.rowIndex
                                        + " | Column: " + seat.columnIndex
                                        + " | userID: " + seat.getUser().userID
                                        + " | Level: " + level);
                            } else {
                                // Normal seat
                                ZEGOLiveAudioRoomSeatView seatView = getSeatView(seat);
                                seatView.startSpeaking();
                                Log.e("SeatSpeaking", "Index: " + i
                                        + " | Row: " + seat.rowIndex
                                        + " | Column: " + seat.columnIndex
                                        + " | userID: " + seat.getUser().userID
                                        + " | Level: " + level);
                            }
                        }
                    }
                }
            }
        });
        ZegoExpressEngine.getEngine().startSoundLevelMonitor();

        ZEGOLiveAudioRoomManager.getInstance().addLiveAudioRoomListener(new LiveAudioRoomListener() {
            @Override
            public void onHostChanged(ZEGOSDKUser hostUser) {
                onHostUserChanged(hostUser);
            }

            @Override
            public void onLockSeatStatusChanged(boolean lock) {
                List<LiveAudioRoomSeat> seatList = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList();
                for (LiveAudioRoomSeat seat : seatList) {
                    ZEGOLiveAudioRoomSeatView seatView = getSeatView(seat);
                    seatView.onLockChanged(lock);
                }
            }

            @Override
            public void onSeatChanged(List<LiveAudioRoomSeat> changedSeats) {
                for (LiveAudioRoomSeat changedSeat : changedSeats) {
                    ZEGOLiveAudioRoomSeatView seatView = getSeatView(changedSeat);
                    seatView.onUserUpdate(changedSeat.getUser());
                    if (roomHostUser != null && roomHostUser.equals(changedSeat.getUser())) {
                        seatView.showHostTag();
                    } else {
                        seatView.hideHostTag();
                    }
                }

                checkUsersAvatar();
            }
        });

    }

    private void checkUsersAvatar() {
        List<String> speakerUserIDs = new ArrayList<>();
        List<LiveAudioRoomSeat> seatList = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList();
        for (LiveAudioRoomSeat seat : seatList) {
            if (seat.isNotEmpty()) {
                String userAvatar = ZEGOLiveAudioRoomManager.getInstance().getUserAvatar(seat.getUser().userID);
                if (TextUtils.isEmpty(userAvatar)) {
                    speakerUserIDs.add(seat.getUser().userID);
                }
            }
        }
        if (!speakerUserIDs.isEmpty()) {
            ZEGOLiveAudioRoomManager.getInstance().queryUsersInfo(speakerUserIDs, null);
        }
    }

    public void onHostUserChanged(ZEGOSDKUser hostUser) {
        roomHostUser = hostUser;
        for (LiveAudioRoomSeat audioRoomSeat : ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList()) {
            ZEGOLiveAudioRoomSeatView seatView = getSeatView(audioRoomSeat);
            if (audioRoomSeat.isNotEmpty() && audioRoomSeat.getUser().equals(hostUser)) {
                seatView.showHostTag();
            } else {
                seatView.hideHostTag();
            }
        }
    }

    public void setLayoutConfig(LiveAudioRoomLayoutConfig layoutConfig) {

        int topPadding = Utils.dp2px(16, getResources().getDisplayMetrics());
        int bottomPadding = Utils.dp2px(16, getResources().getDisplayMetrics());
        int leftPadding = Utils.dp2px(12, getResources().getDisplayMetrics());
        int rightPadding = Utils.dp2px(12, getResources().getDisplayMetrics());
        int seatIndex = 0;
        DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();

        for (int rowIndex = 0; rowIndex < layoutConfig.rowConfigs.size(); rowIndex++) {
            LiveAudioRoomLayoutRowConfig rowConfig = layoutConfig.rowConfigs.get(rowIndex);

            // Flexbox layout for the row
            FlexboxLayout flexboxLayout = new FlexboxLayout(getContext());
            flexboxLayout.setClipChildren(false);
            flexboxLayout.setClipToPadding(false);
            LayoutParams rowParams = new LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT);

            // Apply manual top padding only for the first row
            rowParams.topMargin = rowIndex == 0 ? topPadding : layoutConfig.rowSpacing;
            // Apply bottom padding for all rows
            rowParams.bottomMargin = bottomPadding;

            addView(flexboxLayout, rowParams);

            for (int columnIndex = 0; columnIndex < rowConfig.count; columnIndex++) {
                ZEGOLiveAudioRoomSeatView seatView;
                if (seatIndex == 0) {
                    hostSeatView = new SpecialSeatView(getContext()); // keep reference for host
                    seatView = hostSeatView;
                } else {
                    seatView = new ZEGOLiveAudioRoomSeatView(getContext());
                }

                seatView.setOnClickListener(v -> {
                    if (System.currentTimeMillis() - lastClickTime < 500)
                        return;
                    onSeatViewClicked(seatView);
                    lastClickTime = System.currentTimeMillis();
                });

                seatView.setTag(seatIndex);

                // Layout params with manual spacing
                FlexboxLayout.LayoutParams layoutParams = new FlexboxLayout.LayoutParams(
                        FlexboxLayout.LayoutParams.WRAP_CONTENT,
                        FlexboxLayout.LayoutParams.WRAP_CONTENT);

                // Apply left/right/top/bottom manual spacing
                layoutParams.topMargin = rowConfig.seatSpacing / 2;
                layoutParams.bottomMargin = rowConfig.seatSpacing / 2;

                // Extra margin for first/last seat
                if (columnIndex == 0)
                    layoutParams.leftMargin = leftPadding;
                if (columnIndex == rowConfig.count - 1)
                    layoutParams.rightMargin = rightPadding;

                seatView.setLayoutParams(layoutParams);
                flexboxLayout.addView(seatView);

                seatIndex++;
            }

            // Row alignment
            switch (rowConfig.alignment) {
                case SPACE_EVENLY:
                    flexboxLayout.setJustifyContent(JustifyContent.SPACE_EVENLY);
                    break;
                case SPACE_BETWEEN:
                    flexboxLayout.setJustifyContent(JustifyContent.SPACE_BETWEEN);
                    break;
                case SPACE_AROUND:
                    flexboxLayout.setJustifyContent(JustifyContent.SPACE_AROUND);
                    break;
                case CENTER:
                    flexboxLayout.setJustifyContent(JustifyContent.CENTER);
                    break;
                case FLEX_START:
                    flexboxLayout.setJustifyContent(JustifyContent.FLEX_START);
                    break;
                case FLEX_END:
                    flexboxLayout.setJustifyContent(JustifyContent.FLEX_END);
                    break;
            }
        }
    }

    private ZEGOLiveAudioRoomSeatView getSeatView(LiveAudioRoomSeat audioRoomSeat) {
        FlexboxLayout flexboxLayout = (FlexboxLayout) getChildAt(audioRoomSeat.rowIndex);
        return ((ZEGOLiveAudioRoomSeatView) flexboxLayout.getChildAt(audioRoomSeat.columnIndex));
    }

    private LiveAudioRoomSeat getSeat(ZEGOLiveAudioRoomSeatView seatView) {
        int seatIndex = (int) seatView.getTag();

        List<LiveAudioRoomSeat> seatList = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList();

        // ✅ Safety checks
        if (seatList == null || seatList.isEmpty()) {
            Log.w("LiveAudioRoom", "Seat list is empty — cannot get seat for index " + seatIndex);
            return null;
        }

        if (seatIndex < 0 || seatIndex >= seatList.size()) {
            Log.w("LiveAudioRoom", "Invalid seat index " + seatIndex + " for list size " + seatList.size());
            return null;
        }

        return seatList.get(seatIndex);
    }

    private LiveAudioRoomSeat getSeatHost(SpecialSeatView seatView) {
        int seatIndex = (int) seatView.getTag();
        return ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList().get(seatIndex);
    }

    private void onSeatViewClicked(ZEGOLiveAudioRoomSeatView clickSeatView) {
        // Log.e("onSeatViewClicked", "onSeatViewClicked: " );
        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        if (localUser == null) {
            return;
        }

        LiveAudioRoomSeat clickSeat = getSeat(clickSeatView);
        Log.e("onSeatViewClicked", "onSeatViewClicked: " + clickSeat);

        if (clickSeat != null && clickSeat.isNotEmpty() && clickSeat.getUser() != null) {
            String clickedUserId = clickSeat.getUser().userID;
            Log.e("SeatClick", "User clicked → " + clickedUserId);
            checkUserRole(clickedUserId);
            // You can now pass this userId to your activity, viewModel, etc.
        }

        int hostSeatIndex = ZEGOLiveAudioRoomManager.getInstance().getHostPresetSeatIndex();

        if (clickSeat.isEmpty()) {
            if (localUser.equals(roomHostUser) || clickSeat.seatIndex == hostSeatIndex
                    || ZEGOLiveAudioRoomManager.getInstance().isSeatLocked()) {
                Log.e("onSeatViewClicked", "onSeatViewClicked: " + "isSeatLocked");
            } else {
                Log.e("onSeatViewClicked", "onSeatViewClicked: ");
                int mySeatIndex = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex();
                if (mySeatIndex == -1) {
                    showTakeSeatDialog(clickSeat);
                } else {
                    switchToTheSeat(clickSeat);
                }
            }
        } else {
            int mySeatIndex = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex();
            if (!localUser.equals(roomHostUser) && clickSeat.seatIndex == mySeatIndex) {
                // Prakash Comment
                // showLeaveSeatDialog(clickSeat);
            } else if (localUser.equals(roomHostUser) && clickSeat.seatIndex != mySeatIndex) {
                showKickUserDialog(clickSeat);
            }
        }
    }

    private void onSeatViewHostClicked(SpecialSeatView clickSeatView) {
        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        if (localUser == null) {
            return;
        }
        LiveAudioRoomSeat clickSeat = getSeatHost(clickSeatView);
        int hostSeatIndex = ZEGOLiveAudioRoomManager.getInstance().getHostPresetSeatIndex();
        if (clickSeat.isEmpty()) {
            if (localUser.equals(roomHostUser) || clickSeat.seatIndex == hostSeatIndex
                    || ZEGOLiveAudioRoomManager.getInstance().isSeatLocked()) {
            } else {
                int mySeatIndex = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex();
                if (mySeatIndex == -1) {
                    showTakeSeatDialog(clickSeat);
                } else {
                    switchToTheSeat(clickSeat);
                }
            }
        } else {
            int mySeatIndex = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex();
            if (!localUser.equals(roomHostUser) && clickSeat.seatIndex == mySeatIndex) {
                showLeaveSeatDialog(clickSeat);
            } else if (localUser.equals(roomHostUser) && clickSeat.seatIndex != mySeatIndex) {
                showKickUserDialog(clickSeat);
            }
        }
    }

    private void showKickUserDialog(LiveAudioRoomSeat clickSeat) {
        List<String> stringList = Arrays.asList("Kick user from seat", "Block",
                getContext().getString(R.string.cancel));
        // List<String> stringList = Arrays.asList("Kick user from
        // seat",getContext().getString(R.string.cancel));
        int seatIndex = clickSeat.seatIndex;
        ZEGOSDKUser clickSeatUser = clickSeat.getUser();
        kickUserSeatDialog = new BottomActionDialog(getContext(), stringList);
        kickUserSeatDialog.show();
        kickUserSeatDialog.setOnDialogClickListener((dialog, which) -> {
            if (which == 0) {
                LiveAudioRoomSeat currentSeat = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList()
                        .get(seatIndex);
                if (Objects.equals(currentSeat.getUser(), clickSeatUser)) {
                    ZEGOLiveAudioRoomManager.getInstance().removeSpeakerFromSeat(clickSeat.getUser().userID,
                            new ZIMRoomAttributesOperatedCallback() {
                                @Override
                                public void onRoomAttributesOperated(String roomID, ArrayList<String> errorKeys,
                                        ZIMError errorInfo) {
                                    kickUserCallback.onUserKickedSuccess(clickSeat.getUser().userID,
                                            clickSeat.getUser().userName);
                                }
                            });
                } else {
                    ToastUtil.show(getContext(), "Seat user has changed");
                }
            } else if (which == 1) {
                LiveAudioRoomSeat currentSeat = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList()
                        .get(seatIndex);
                if (Objects.equals(currentSeat.getUser(), clickSeatUser)) {
                    blackUserCallback.onUserKickedSuccess(clickSeat.getUser().userID, clickSeat.getUser().userName);
                    ZEGOLiveAudioRoomManager.getInstance().removeSpeakerFromSeat(clickSeat.getUser().userID,
                            new ZIMRoomAttributesOperatedCallback() {
                                @Override
                                public void onRoomAttributesOperated(String roomID, ArrayList<String> errorKeys,
                                        ZIMError errorInfo) {

                                }
                            });
                } else {
                    ToastUtil.show(getContext(), "Seat user has changed");
                }
            }
            dialog.dismiss();
        });
    }

    private void showLeaveSeatDialog(LiveAudioRoomSeat clickSeat) {
        List<String> stringList = Arrays.asList("Leave the Seat", getContext().getString(R.string.cancel));
        leaveSeatDialog = new BottomActionDialog(getContext(), stringList);
        leaveSeatDialog.show();
        leaveSeatDialog.setOnDialogClickListener((dialog, which) -> {
            if (which == 0) {
                int seatIndex = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex();
                if (seatIndex == clickSeat.seatIndex) {
                    ZEGOLiveAudioRoomManager.getInstance().leaveSeat(clickSeat.seatIndex,
                            new ZIMRoomAttributesOperatedCallback() {
                                @Override
                                public void onRoomAttributesOperated(String roomID, ArrayList<String> errorKeys,
                                        ZIMError errorInfo) {
                                }
                            });
                } else {
                    ToastUtil.show(getContext(), "Your seat has already changed");
                }
            }
            dialog.dismiss();
        });
    }

    private void switchToTheSeat(LiveAudioRoomSeat clickSeat) {
        List<String> stringList = Arrays.asList("Switch to the Seat", getContext().getString(R.string.cancel));

        int myRoomSeatIndexWhenClick = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex();

        switchSeatDialog = new BottomActionDialog(getContext(), stringList);
        switchSeatDialog.show();
        switchSeatDialog.setOnDialogClickListener((dialog, which) -> {
            if (which == 0) {
                boolean seatLocked = ZEGOLiveAudioRoomManager.getInstance().isSeatLocked();
                if (seatLocked) {
                    ToastUtil.show(getContext(), "This seat is locked by host");
                } else {
                    int myRoomSeatIndex = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex();
                    if (myRoomSeatIndex != myRoomSeatIndexWhenClick) {
                        ToastUtil.show(getContext(), "Your seat has already changed");
                    } else {
                        ZEGOLiveAudioRoomManager.getInstance().switchSeat(myRoomSeatIndex, clickSeat.seatIndex,
                                new ZIMRoomAttributesBatchOperatedCallback() {
                                    @Override
                                    public void onRoomAttributesBatchOperated(String roomID, ZIMError errorInfo) {

                                    }
                                });
                    }
                }

            }
            dialog.dismiss();
        });
    }

    private void showTakeSeatDialog(LiveAudioRoomSeat clickSeat) {
        List<String> stringList = Arrays.asList("Take the Seat", getContext().getString(R.string.cancel));
        requestTakeSeatDialog = new BottomActionDialog(getContext(), stringList);
        requestTakeSeatDialog.show();
        requestTakeSeatDialog.setOnDialogClickListener((dialog, which) -> {
            if (which == 0) {
                List<String> permissions = Arrays.asList(permission.RECORD_AUDIO);
                requestPermissionIfNeeded(permissions, new RequestCallback() {
                    @Override
                    public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                            @NonNull List<String> deniedList) {
                        if (allGranted) {
                            boolean seatLocked = ZEGOLiveAudioRoomManager.getInstance().isSeatLocked();
                            if (seatLocked) {
                                ToastUtil.show(getContext(), "This seat is locked by host");
                            } else {
                                ZEGOLiveAudioRoomManager.getInstance().takeSeat(clickSeat.seatIndex,
                                        new ZIMRoomAttributesOperatedCallback() {
                                            @Override
                                            public void onRoomAttributesOperated(String roomID,
                                                    ArrayList<String> errorKeys, ZIMError errorInfo) {

                                            }
                                        });
                            }
                        }
                    }
                });
            }
            dialog.dismiss();
        });
    }

    public void onUserAvatarUpdated(String userID, String url) {
        List<LiveAudioRoomSeat> seatList = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList();
        Log.e("ZEGOLiveAudioRoomSeatView", "onUserAvatarUpdated: " + new Gson().toJson(seatList));
        for (LiveAudioRoomSeat seat : seatList) {
            if (seat.isNotEmpty() && seat.getUser().userID.equals(userID)) {
                Log.e("ZEGOLiveAudioRoomSeatView", "onUserAvatarUpdated2: " + url);
                ZEGOLiveAudioRoomSeatView seatView = getSeatView(seat);
                seatView.onUserAvatarUpdated(url, userID);
            }
        }
    }

    private void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(getContext(), permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        if (getContext() instanceof Activity) {
            PermissionX.init((FragmentActivity) getContext()).permissions(permissions)
                    .onExplainRequestReason((scope, deniedList) -> {
                        String message = "";
                        if (permissions.size() == 1) {
                            if (deniedList.contains(permission.CAMERA)) {
                                message = getContext().getString(R.string.permission_explain_camera);
                            } else if (deniedList.contains(permission.RECORD_AUDIO)) {
                                message = getContext().getString(R.string.permission_explain_mic);
                            }
                        } else {
                            if (deniedList.size() == 1) {
                                if (deniedList.contains(permission.CAMERA)) {
                                    message = getContext().getString(R.string.permission_explain_camera);
                                } else if (deniedList.contains(permission.RECORD_AUDIO)) {
                                    message = getContext().getString(R.string.permission_explain_mic);
                                }
                            } else {
                                message = getContext().getString(R.string.permission_explain_camera_mic);
                            }
                        }
                        scope.showRequestReasonDialog(deniedList, message, getContext().getString(R.string.ok));
                    }).onForwardToSettings((scope, deniedList) -> {
                        String message = "";
                        if (permissions.size() == 1) {
                            if (deniedList.contains(permission.CAMERA)) {
                                message = getContext().getString(R.string.settings_camera);
                            } else if (deniedList.contains(permission.RECORD_AUDIO)) {
                                message = getContext().getString(R.string.settings_mic);
                            }
                        } else {
                            if (deniedList.size() == 1) {
                                if (deniedList.contains(permission.CAMERA)) {
                                    message = getContext().getString(R.string.settings_camera);
                                } else if (deniedList.contains(permission.RECORD_AUDIO)) {
                                    message = getContext().getString(R.string.settings_mic);
                                }
                            } else {
                                message = getContext().getString(R.string.settings_camera_mic);
                            }
                        }
                        scope.showForwardToSettingsDialog(deniedList, message,
                                getContext().getString(R.string.settings),
                                getContext().getString(R.string.cancel));
                    }).request(new RequestCallback() {
                        @Override
                        public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                @NonNull List<String> deniedList) {
                            if (requestCallback != null) {
                                requestCallback.onResult(allGranted, grantedList, deniedList);
                            }
                        }
                    });
        }
    }

    // ✅ Role enum
    public enum UserRole {
        HOST,
        COHOST,
        VIEWER
    }

    // ✅ Listener interface
    public interface RoleCheckListener {
        void onRoleChecked(String userId, UserRole role);
    }

    public interface KickUserCallback {
        void onUserKickedSuccess(String userID, String name);

        void onUserKickedFailed(String userId, String errorMessage);
    }

    public interface BlackUserCallback {
        void onUserKickedSuccess(String userID, String name);
    }

    private RoleCheckListener roleCheckListener;
    private KickUserCallback kickUserCallback;
    private BlackUserCallback blackUserCallback;

    // Setter for listener
    public void setRoleCheckListener(RoleCheckListener listener) {
        this.roleCheckListener = listener;
    }

    public void setKickUserSeatDialog(KickUserCallback listener) {
        this.kickUserCallback = listener;
    }

    public void setBlockSeatDialog(BlackUserCallback listener) {
        this.blackUserCallback = listener;
    }

    private void checkUserRole(String userId) {
        int hostSeatIndex = ZEGOLiveAudioRoomManager.getInstance().getHostPresetSeatIndex();
        List<LiveAudioRoomSeat> seatList = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList();

        UserRole role = UserRole.VIEWER;

        for (int i = 0; i < seatList.size(); i++) {
            LiveAudioRoomSeat seat = seatList.get(i);
            if (seat.isNotEmpty() && seat.getUser() != null
                    && userId.equals(seat.getUser().userID)) {

                if (i == hostSeatIndex) {
                    role = UserRole.HOST;
                } else {
                    role = UserRole.COHOST;
                }
                break;
            }
        }

        // ✅ Log for debug
        Log.e("RoleCheck", userId + " is " + role.name());

        // ✅ Trigger interface callback
        if (roleCheckListener != null) {
            roleCheckListener.onRoleChecked(userId, role);
        }
    }

}
