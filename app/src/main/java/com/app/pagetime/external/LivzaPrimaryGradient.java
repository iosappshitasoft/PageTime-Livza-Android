package com.app.pagetime.external;

import android.graphics.LinearGradient;
import android.graphics.Shader;

/**
 * Exact CSS: linear-gradient(153.87deg, #A723F3 7.54%, #6A0FF5 19.05%,
 * #0E22E7 32.99%, #0E22E7 50.7%, #22BAF9 82.4%, #14E1E4 91.81%)
 */
public final class LivzaPrimaryGradient {

    public static final float CSS_ANGLE_DEG = 153.87f;
    public static final int[] COLORS = {
            0xFFA723F3,
            0xFF6A0FF5,
            0xFF0E22E7,
            0xFF0E22E7,
            0xFF22BAF9,
            0xFF14E1E4
    };
    public static final float[] STOPS = {
            0.0754f,
            0.1905f,
            0.3299f,
            0.5070f,
            0.8240f,
            0.9181f
    };

    private LivzaPrimaryGradient() {
    }

    public static LinearGradient createShader(float width, float height) {
        double rad = Math.toRadians(CSS_ANGLE_DEG);
        float dx = (float) Math.sin(rad);
        float dy = (float) -Math.cos(rad);
        float cx = width / 2f;
        float cy = height / 2f;
        float half = (Math.abs(width * dx) + Math.abs(height * dy)) / 2f;
        return new LinearGradient(
                cx - dx * half,
                cy - dy * half,
                cx + dx * half,
                cy + dy * half,
                COLORS,
                STOPS,
                Shader.TileMode.CLAMP);
    }

    /** Outgoing chat bubble: purple → blue → cyan, left to right. */
    public static LinearGradient createChatSentShader(float width) {
        return new LinearGradient(
                0f, 0f, Math.max(width, 1f), 0f,
                new int[]{0xFF9B00E8, 0xFF2E31FF, 0xFF00D4FF},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP);
    }
}
