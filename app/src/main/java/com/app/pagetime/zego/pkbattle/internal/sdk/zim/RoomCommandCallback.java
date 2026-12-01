package com.app.pagetime.zego.pkbattle.internal.sdk.zim;

public interface RoomCommandCallback {

    void onSendRoomCommand(int errorCode, String errorMessage, String command);
}
