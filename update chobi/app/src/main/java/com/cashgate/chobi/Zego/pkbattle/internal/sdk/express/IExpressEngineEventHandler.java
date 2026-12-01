package com.cashgate.chobi.Zego.pkbattle.internal.sdk.express;

import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import im.zego.zegoexpress.callback.IZegoEventHandler;
import im.zego.zegoexpress.constants.ZegoPublisherState;
import im.zego.zegoexpress.constants.ZegoRemoteDeviceState;
import im.zego.zegoexpress.entity.ZegoRoomExtraInfo;
import im.zego.zegoexpress.entity.ZegoStream;

public abstract class IExpressEngineEventHandler extends IZegoEventHandler {

    public void onRoomExtraInfoUpdate2(String roomID, ArrayList<ZegoRoomExtraInfo> roomExtraInfoList) {
    }

    public void onCameraOpen(String userID, boolean open) {
    }

    public void onMicrophoneOpen(String userID, boolean open) {
    }

    public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {
    }

    public void onReceiveStreamRemove(List<ZEGOSDKUser> userList) {
    }


    public void onUserEnter(List<ZEGOSDKUser> userList) {
    }

    public void onUserLeft(List<ZEGOSDKUser> userList) {
    }

    public void onIMSendBarrageMessageResult(int errorCode, String message, String messageID) {
    }


  //  @Override
    public void onCapturedSoundLevelUpdate(float soundLevel) {
       // super.onCapturedSoundLevelUpdate(soundLevel);
    }

   // @Override
    public void onMixerSoundLevelUpdate(HashMap<Integer, Float> soundLevels) {
      //  super.onMixerSoundLevelUpdate(soundLevels);
    }

  //  @Override
    public void onRemoteSoundLevelUpdate(HashMap<String, Float> soundLevels) {
      //  super.onRemoteSoundLevelUpdate(soundLevels);
    }

   // @Override
    public void onCapturedAudioSpectrumUpdate(float[] audioSpectrum) {
       // super.onCapturedAudioSpectrumUpdate(audioSpectrum);
    }

   // @Override
    public void onRemoteAudioSpectrumUpdate(HashMap<String, float[]> audioSpectrums) {
      //  super.onRemoteAudioSpectrumUpdate(audioSpectrums);
    }


   // @Override
    public void onRemoteCameraStateUpdate(String streamID, ZegoRemoteDeviceState state) {
      //  super.onRemoteCameraStateUpdate(streamID, state);
    }


    @Override
    public void onRoomStreamExtraInfoUpdate(String roomID, ArrayList<ZegoStream> streamList) {
        super.onRoomStreamExtraInfoUpdate(roomID, streamList);
    }

}
