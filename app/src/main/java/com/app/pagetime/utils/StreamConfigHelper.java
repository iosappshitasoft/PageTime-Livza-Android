package com.app.pagetime.utils;

import android.content.Context;
import android.text.TextUtils;

import com.app.pagetime.model.AppDefaultResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Resolves livestream connection settings. Live video uses ZEGOCLOUD;
 * Ant Media URLs are kept as a fallback for recorded VOD / appdefaults.
 */
public final class StreamConfigHelper {

    public interface StreamConfigCallback {
        void onComplete(boolean success);
    }

    private StreamConfigHelper() {
    }

    public static void saveStreamConnectionInfo(AppDefaultResponse.StreamConnectionInfo info) {
        if (info == null) {
            return;
        }

        AdminData.streamDetails = info;

        if (!TextUtils.isEmpty(info.getStreamBaseUrl())) {
            SharedPref.putString(SharedPref.STREAM_BASE_URL, info.getStreamBaseUrl());
        }
        if (!TextUtils.isEmpty(info.getWebSocketUrl())) {
            SharedPref.putString(SharedPref.STREAM_WEBSOCKET_URL, info.getWebSocketUrl());
        }
        if (!TextUtils.isEmpty(info.getStreamVodUrl())) {
            SharedPref.putString(SharedPref.STREAM_VOD_URL, info.getStreamVodUrl());
        }
        if (!TextUtils.isEmpty(info.getStreamApiUrl())) {
            SharedPref.putString(SharedPref.STREAM_API_URL, info.getStreamApiUrl());
        }
    }

    /**
     * Applies stream URLs from appdefaults, or the documented fallback when missing.
     */
    public static void applyStreamConfigFromDefaults(AppDefaultResponse defaultData) {
        AppDefaultResponse.StreamConnectionInfo info = defaultData != null
                ? defaultData.getStreamConnectionInfo() : null;
        if (info != null && !TextUtils.isEmpty(info.getWebSocketUrl())) {
            saveStreamConnectionInfo(info);
        } else {
            applyDefaultStreamFallback();
        }
    }

    public static String getWebSocketUrl(Context context) {
        SharedPref.initPref(context);

        String url = SharedPref.getString(SharedPref.STREAM_WEBSOCKET_URL, null);
        if (!TextUtils.isEmpty(url)) {
            return url.trim();
        }

        if (AdminData.streamDetails != null
                && !TextUtils.isEmpty(AdminData.streamDetails.getWebSocketUrl())) {
            return AdminData.streamDetails.getWebSocketUrl().trim();
        }

        if (!TextUtils.isEmpty(Constants.DEFAULT_STREAM_WEBSOCKET_URL)) {
            return Constants.DEFAULT_STREAM_WEBSOCKET_URL.trim();
        }

        return null;
    }

    public static boolean isWebSocketConfigured(Context context) {
        if (Constants.isZegoLiveEnabled()) {
            return true;
        }
        String url = getWebSocketUrl(context);
        return !TextUtils.isEmpty(url);
    }

    /**
     * Always refreshes stream settings from the server before going live.
     */
    public static void ensureStreamConfig(Context context, StreamConfigCallback callback) {
        refreshStreamConfig(context, callback);
    }

    public static void refreshStreamConfig(Context context, StreamConfigCallback callback) {
        SharedPref.initPref(context);
        ApiClient.getClient().create(ApiInterface.class)
                .getAppDefaultData(Constants.TAG_ANDROID)
                .enqueue(new Callback<AppDefaultResponse>() {
                    @Override
                    public void onResponse(Call<AppDefaultResponse> call, Response<AppDefaultResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && Constants.TAG_TRUE.equals("" + response.body().getStatus())) {
                            applyStreamConfigFromDefaults(response.body());
                        }
                        if (!isWebSocketConfigured(context)) {
                            applyDefaultStreamFallback();
                        }
                        if (callback != null) {
                            callback.onComplete(isWebSocketConfigured(context));
                        }
                    }

                    @Override
                    public void onFailure(Call<AppDefaultResponse> call, Throwable t) {
                        if (!isWebSocketConfigured(context)) {
                            applyDefaultStreamFallback();
                        }
                        if (callback != null) {
                            callback.onComplete(isWebSocketConfigured(context));
                        }
                    }
                });
    }

    public static void applyDefaultStreamFallback() {
        AppDefaultResponse.StreamConnectionInfo info = new AppDefaultResponse().new StreamConnectionInfo();
        info.setStreamBaseUrl(Constants.DEFAULT_STREAM_BASE_URL);
        info.setWebSocketUrl(Constants.DEFAULT_STREAM_WEBSOCKET_URL);
        info.setStreamApiUrl(Constants.DEFAULT_STREAM_API_URL);
        saveStreamConnectionInfo(info);
    }
}
