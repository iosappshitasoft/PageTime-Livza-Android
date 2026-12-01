package com.app.pagetime.zego.pkbattle.internal.business.cohost;

import android.text.TextUtils;
import android.util.Log;

import com.app.pagetime.zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import im.zego.zegoexpress.constants.ZegoPublisherState;

/**
 * Minimal Chobi-style cohost role tracker for PageTime multi-live (max 9 users).
 * Single-live host publish path is unchanged — call {@link #startCoHost()} only after accept.
 */
public class CoHostService {

    private static final String TAG = "CoHostService";

    /** Host + cohosts combined. */
    public static final int MAX_MULTI_LIVE_USERS = 9;

    private ZEGOSDKUser hostUser;
    private final List<ZEGOSDKUser> coHostUserList = new ArrayList<>();
    private final List<CoHostListener> listenerList = new ArrayList<>();

    public String generateUserStreamID(String userID, String roomID) {
        if (hostUser != null && TextUtils.equals(userID, hostUser.userID)) {
            return roomID + "_" + userID + "_main_host";
        }
        return roomID + "_" + userID + "_main_cohost";
    }

    public int getCohostCount() {
        return coHostUserList.size();
    }

    public List<ZEGOSDKUser> getCoHostUserList() {
        return new ArrayList<>(coHostUserList);
    }

    /** Total publishers in multi-live (host if set + cohosts). */
    public int getMultiLiveUserCount() {
        int count = coHostUserList.size();
        if (hostUser != null) {
            count++;
        }
        return count;
    }

    public boolean canAcceptMoreGuests() {
        return getMultiLiveUserCount() < MAX_MULTI_LIVE_USERS;
    }

    public void setHostUser(ZEGOSDKUser user) {
        if (user == null && hostUser != null) {
            notifyRole(hostUser.userID, Role.AUDIENCE);
        } else if (user != null && hostUser == null) {
            notifyRole(user.userID, Role.HOST);
        } else if (user != null && hostUser != null) {
            if (!Objects.equals(user, hostUser)) {
                notifyRole(user.userID, Role.HOST);
                notifyRole(hostUser.userID, Role.AUDIENCE);
            } else {
                notifyRole(user.userID, Role.HOST);
            }
        }
        hostUser = user;
    }

    public ZEGOSDKUser getHostUser() {
        return hostUser;
    }

    public boolean isLocalUserHost() {
        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        return localUser != null && isHost(localUser.userID);
    }

    public boolean isHost(String userID) {
        return hostUser != null && TextUtils.equals(hostUser.userID, userID);
    }

    public boolean isCoHost(String userID) {
        if (TextUtils.isEmpty(userID)) {
            return false;
        }
        for (ZEGOSDKUser u : coHostUserList) {
            if (TextUtils.equals(u.userID, userID)) {
                return true;
            }
        }
        return false;
    }

    public boolean isAudience(String userID) {
        return !isHost(userID) && !isCoHost(userID);
    }

    public void removeRoomListeners() {
        listenerList.clear();
    }

    public void removeRoomData() {
        coHostUserList.clear();
        setHostUser(null);
    }

    public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {
        if (userList == null) {
            return;
        }
        for (ZEGOSDKUser zegosdkUser : userList) {
            if (zegosdkUser == null) {
                continue;
            }
            String mainStreamID = zegosdkUser.getMainStreamID();
            if (TextUtils.isEmpty(mainStreamID)) {
                continue;
            }
            if (mainStreamID.endsWith("_host")) {
                setHostUser(zegosdkUser);
            } else if (mainStreamID.endsWith("_cohost")) {
                addCoHost(zegosdkUser);
            }
        }
    }

    public void onReceiveStreamRemove(List<ZEGOSDKUser> userList) {
        if (userList == null) {
            return;
        }
        for (ZEGOSDKUser zegosdkUser : userList) {
            if (zegosdkUser == null) {
                continue;
            }
            if (hostUser != null && zegosdkUser.equals(hostUser)) {
                setHostUser(null);
                ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                if (localUser != null && isCoHost(localUser.userID)) {
                    endCoHost();
                }
            } else {
                removeCoHost(zegosdkUser);
            }
        }
    }

    public void onPublisherStateUpdate(String streamID, ZegoPublisherState state, int errorCode) {
        Log.i(TAG, "onPublisherStateUpdate stream=" + streamID + " state=" + state + " code=" + errorCode);
        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        if (localUser == null) {
            return;
        }
        if (state == ZegoPublisherState.PUBLISHING) {
            if (!TextUtils.isEmpty(streamID)) {
                if (streamID.endsWith("_host")) {
                    setHostUser(localUser);
                } else if (streamID.endsWith("_cohost")) {
                    addCoHost(localUser);
                }
            }
        } else if (state == ZegoPublisherState.NO_PUBLISH) {
            if (localUser.equals(hostUser)) {
                setHostUser(null);
            } else {
                removeCoHost(localUser);
            }
        }
    }

    private void addCoHost(ZEGOSDKUser zegosdkUser) {
        if (zegosdkUser == null || TextUtils.isEmpty(zegosdkUser.userID)) {
            return;
        }
        if (coHostUserList.contains(zegosdkUser)) {
            return;
        }
        if (getMultiLiveUserCount() >= MAX_MULTI_LIVE_USERS && hostUser != null) {
            Log.w(TAG, "addCoHost rejected — multi-live full (" + MAX_MULTI_LIVE_USERS + ")");
            return;
        }
        coHostUserList.add(zegosdkUser);
        notifyRole(zegosdkUser.userID, Role.CO_HOST);
    }

    private void removeCoHost(ZEGOSDKUser zegosdkUser) {
        if (coHostUserList.remove(zegosdkUser)) {
            notifyRole(zegosdkUser.userID, Role.AUDIENCE);
        }
    }

    public void addListener(CoHostListener listener) {
        if (listener != null && !listenerList.contains(listener)) {
            listenerList.add(listener);
        }
    }

    public void removeListener(CoHostListener listener) {
        listenerList.remove(listener);
    }

    /** Audience → cohost: open cam/mic and publish {@code _main_cohost} stream. */
    public void startCoHost() {
        ZEGOSDKUser current = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        if (current == null) {
            Log.e(TAG, "startCoHost: no current user");
            return;
        }
        addCoHost(current);
        ZEGOSDKManager.getInstance().expressService.openCamera(true);
        ZEGOLiveStreamingManager.getInstance().startPublishingStream();
        ZEGOSDKManager.getInstance().expressService.openMicrophone(true);
        ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(true);
    }

    public void endCoHost() {
        ZEGOSDKUser current = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        if (current != null) {
            removeCoHost(current);
        }
        try {
            ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
            ZEGOSDKManager.getInstance().expressService.openCamera(false);
            ZEGOSDKManager.getInstance().expressService.stopPreview();
            ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
            ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(true);
        } catch (Exception e) {
            Log.e(TAG, "endCoHost: " + e.getMessage());
        }
    }

    private void notifyRole(String userId, @Role int role) {
        for (CoHostListener listener : listenerList) {
            listener.onRoleChanged(userId, role);
        }
    }

    public @interface Role {
        int AUDIENCE = 0;
        int CO_HOST = 1;
        int HOST = 2;
    }

    public interface CoHostListener {
        default void onRoleChanged(String userID, @Role int after) {
        }
    }
}
