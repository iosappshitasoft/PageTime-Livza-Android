package com.app.pagetime.zego.pkbattle.internal;

import android.text.TextUtils;
import android.util.Log;

import com.app.pagetime.zego.pkbattle.effects.PkLiveEffectsHelper;
import com.app.pagetime.zego.pkbattle.internal.business.cohost.CoHostService;
import com.app.pagetime.zego.pkbattle.internal.business.cohost.CoHostService.CoHostListener;
import com.app.pagetime.zego.pkbattle.internal.business.pk.PKService;
import com.app.pagetime.zego.pkbattle.internal.business.pk.PKService.PKBattleInfo;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;

import java.util.List;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.constants.ZegoPublisherState;
import im.zego.zegoexpress.constants.ZegoVideoMirrorMode;

/**
 * Host/live helpers used by {@code PkLiveStreamingActivity}.
 * Stream ID format matches Chobi CoHostService ({@code _main_host} / {@code _main_cohost}).
 * Single-live publish path unchanged; multi-live uses {@link #startCoHost()}.
 */
public class ZEGOLiveStreamingManager {

    private static final String TAG = "ZEGOLiveStreamingMgr";

    private static final class Holder {
        private static final ZEGOLiveStreamingManager INSTANCE = new ZEGOLiveStreamingManager();
    }

    private final PKService pkService = new PKService();
    private final CoHostService coHostService = new CoHostService();

    private ZEGOLiveStreamingManager() {
    }

    public static ZEGOLiveStreamingManager getInstance() {
        return Holder.INSTANCE;
    }

    public void init() {
        // full room listeners ported with PK module
    }

    public PKBattleInfo getPKBattleInfo() {
        return pkService.getPKBattleInfo();
    }

    public PKService getPkService() {
        return pkService;
    }

    public CoHostService getCoHostService() {
        return coHostService;
    }

    public void setHostUser(ZEGOSDKUser user) {
        coHostService.setHostUser(user);
    }

    public ZEGOSDKUser getHostUser() {
        return coHostService.getHostUser();
    }

    public boolean isCurrentUserHost() {
        return coHostService.isLocalUserHost();
    }

    public boolean isHost(String userID) {
        return coHostService.isHost(userID);
    }

    public boolean isCoHost(String userID) {
        return coHostService.isCoHost(userID);
    }

    public boolean isAudience(String userID) {
        return coHostService.isAudience(userID);
    }

    public boolean canAcceptMoreGuests() {
        return coHostService.canAcceptMoreGuests();
    }

    public List<ZEGOSDKUser> getCoHostUserList() {
        return coHostService.getCoHostUserList();
    }

    public int getCohostCount() {
        return coHostService.getCohostCount();
    }

    public void addCoHostListener(CoHostListener listener) {
        coHostService.addListener(listener);
    }

    public void removeCoHostListener(CoHostListener listener) {
        coHostService.removeListener(listener);
    }

    public String generateUserStreamID(String userID, String roomID) {
        return coHostService.generateUserStreamID(userID, roomID);
    }

    public void startPublishingStream() {
        ZEGOSDKUser currentUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        String currentRoomID = ZEGOSDKManager.getInstance().expressService.getCurrentRoomID();
        if (currentUser == null || TextUtils.isEmpty(currentRoomID)) {
            Log.e(TAG, "startPublishingStream: missing user/room");
            return;
        }
        String streamID = generateUserStreamID(currentUser.userID, currentRoomID);
        currentUser.setStreamID(streamID);
        Log.e(TAG, "startPublishingStream: " + streamID);
        ZEGOSDKManager.getInstance().expressService.startPublishingStream(streamID);
        ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(true);
    }

    /** Viewer accepted as cohost — open devices and publish cohost stream. */
    public void startCoHost() {
        coHostService.startCoHost();
    }

    public void endCoHost() {
        coHostService.endCoHost();
    }

    public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {
        coHostService.onReceiveStreamAdd(userList);
    }

    public void onReceiveStreamRemove(List<ZEGOSDKUser> userList) {
        coHostService.onReceiveStreamRemove(userList);
    }

    public void onPublisherStateUpdate(String streamID, ZegoPublisherState state, int errorCode) {
        coHostService.onPublisherStateUpdate(streamID, state, errorCode);
    }

    public void removeRoomData() {
        coHostService.removeRoomData();
        pkService.pkBattleInfo = null;
    }

    public void removeRoomListeners() {
        coHostService.removeRoomListeners();
    }

    public void leave() {
        try {
            ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
        } catch (Exception ignored) {
        }
        try {
            ZEGOSDKManager.getInstance().expressService.stopPreview();
        } catch (Exception ignored) {
        }
        // Clear PK effects custom-process so GoLive / next preview is not black.
        try {
            PkLiveEffectsHelper.resetEngineVideoProcessing();
        } catch (Exception ignored) {
        }
        // Reset mirror so Go Live starts clean (not BOTH_MIRROR from Mirror Stream).
        try {
            ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
            if (engine != null) {
                engine.setVideoMirrorMode(ZegoVideoMirrorMode.NO_MIRROR);
            }
        } catch (Exception ignored) {
        }
        try {
            ZEGOSDKManager.getInstance().expressService.openCamera(false);
        } catch (Exception ignored) {
        }
        try {
            ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
        } catch (Exception ignored) {
        }
        removeRoomData();
    }
}
