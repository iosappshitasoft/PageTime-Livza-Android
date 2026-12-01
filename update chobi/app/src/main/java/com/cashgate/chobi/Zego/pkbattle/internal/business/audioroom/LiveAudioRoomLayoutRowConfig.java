package com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom;

public class LiveAudioRoomLayoutRowConfig {

    public int count;
    public int seatSpacing;
    public LiveAudioRoomLayoutAlignment alignment;

    public LiveAudioRoomLayoutRowConfig(int count, LiveAudioRoomLayoutAlignment alignment) {
        this.count = count;
        this.alignment = alignment;
    }

    public int seatCount;
    public int seatSize; // dp

    public LiveAudioRoomLayoutRowConfig(int seatCount, LiveAudioRoomLayoutAlignment alignment, int seatSize) {
        this.seatCount = seatCount;
        this.alignment = alignment;
        this.seatSize = seatSize;
    }

    public LiveAudioRoomLayoutRowConfig() {
        this.alignment = LiveAudioRoomLayoutAlignment.SPACE_AROUND;
    }
}
