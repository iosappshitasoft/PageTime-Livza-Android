package com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim;

public interface RoomCommandCallback {

    void onSendRoomCommand(int errorCode, String errorMessage, String command);
}
