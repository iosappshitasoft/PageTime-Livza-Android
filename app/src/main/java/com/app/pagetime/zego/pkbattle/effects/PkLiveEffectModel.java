package com.app.pagetime.zego.pkbattle.effects;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

/**
 * One color/style chip for the host effects popup.
 */
public class PkLiveEffectModel {

    public static final String ID_NONE = "none";
    public static final String ID_SOFT = "soft";
    public static final String ID_WARM = "warm";
    public static final String ID_COOL = "cool";
    public static final String ID_ROSY = "rosy";
    public static final String ID_VIVID = "vivid";
    public static final String ID_DARK = "dark";
    public static final String ID_WHITE = "white";
    public static final String ID_BLACK = "black";

    private final String id;
    private final String label;
    @ColorInt
    private final int previewColor;
    /** Semi-transparent wash drawn over host video (ARGB). 0 = none. */
    @ColorInt
    private final int overlayColor;
    /** 1f = normal, 0f = grayscale, &gt;1 boosts. */
    private final float saturation;
    /** Multiplier for brightness (1f normal). */
    private final float brightness;
    private final int whiten;
    private final int rosy;
    private final int smooth;
    private final int sharpen;
    private final float colorIntensity;
    private final boolean effectsEnabled;

    public PkLiveEffectModel(
            @NonNull String id,
            @NonNull String label,
            @ColorInt int previewColor,
            @ColorInt int overlayColor,
            float saturation,
            float brightness,
            int whiten,
            int rosy,
            int smooth,
            int sharpen,
            float colorIntensity,
            boolean effectsEnabled) {
        this.id = id;
        this.label = label;
        this.previewColor = previewColor;
        this.overlayColor = overlayColor;
        this.saturation = saturation;
        this.brightness = brightness;
        this.whiten = whiten;
        this.rosy = rosy;
        this.smooth = smooth;
        this.sharpen = sharpen;
        this.colorIntensity = colorIntensity;
        this.effectsEnabled = effectsEnabled;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    @ColorInt
    public int getPreviewColor() {
        return previewColor;
    }

    @ColorInt
    public int getOverlayColor() {
        return overlayColor;
    }

    public float getSaturation() {
        return saturation;
    }

    public float getBrightness() {
        return brightness;
    }

    public int getWhiten() {
        return whiten;
    }

    public int getRosy() {
        return rosy;
    }

    public int getSmooth() {
        return smooth;
    }

    public int getSharpen() {
        return sharpen;
    }

    public float getColorIntensity() {
        return colorIntensity;
    }

    public boolean isEffectsEnabled() {
        return effectsEnabled;
    }
}
