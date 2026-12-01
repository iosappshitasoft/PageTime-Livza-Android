package com.app.pagetime.zego.pkbattle.gifts;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.app.pagetime.model.Gift;
import com.app.pagetime.utils.Constants;

/** Resolve gift media URLs (full http or relative filename). */
public final class PkLiveGiftUrls {

    private PkLiveGiftUrls() {
    }

    @Nullable
    public static String iconUrl(@Nullable Gift gift) {
        if (gift == null) {
            return null;
        }
        return absolute(gift.getGiftIcon(), Constants.GIFT_IMAGE_URL);
    }

    @Nullable
    public static String mp4Url(@Nullable Gift gift) {
        if (gift == null) {
            return null;
        }
        return absolute(gift.getGftMp4Url(), Constants.GIFT_IMAGE_URL);
    }

    @Nullable
    public static String absolute(@Nullable String pathOrUrl, @Nullable String base) {
        if (TextUtils.isEmpty(pathOrUrl)) {
            return null;
        }
        String value = pathOrUrl.trim();
        if (value.startsWith("http://") || value.startsWith("https://")) {
            return value;
        }
        if (TextUtils.isEmpty(base)) {
            return value;
        }
        if (base.endsWith("/") && value.startsWith("/")) {
            return base + value.substring(1);
        }
        if (!base.endsWith("/") && !value.startsWith("/")) {
            return base + "/" + value;
        }
        return base + value;
    }
}
