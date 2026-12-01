package com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom;

import java.util.Arrays;
import java.util.List;

public class LiveAudioRoomLayoutConfig {

    public List<LiveAudioRoomLayoutRowConfig> rowConfigs = Arrays.asList(
            // Row 1: Host (only 1 seat, centered)
            new LiveAudioRoomLayoutRowConfig(1, LiveAudioRoomLayoutAlignment.CENTER),

            // Row 2: Other participants (up to 4, spaced around)
            new LiveAudioRoomLayoutRowConfig(4, LiveAudioRoomLayoutAlignment.SPACE_AROUND),

            // Row 3: More participants (if needed)
            new LiveAudioRoomLayoutRowConfig(4, LiveAudioRoomLayoutAlignment.SPACE_AROUND)
    );

    public int rowSpacing = 12; // some spacing between rows
}
