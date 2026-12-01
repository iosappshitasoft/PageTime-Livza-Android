package com.cashgate.chobi.addon.livestream.external.utils;

import static com.cashgate.chobi.chobi.App.deviceID;
import static com.cashgate.chobi.chobi.App.deviceIP;
import static com.cashgate.chobi.chobi.App.getXDeviceInfo;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;

import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.utils.intercepter.XCompleteInfo;
import com.cashgate.chobi.utils.intercepter.XDeviceInfo;
import com.cashgate.chobi.utils.intercepter.XUserInfo;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class UserAgentInterceptor implements Interceptor {


    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        JSONObject userInfoJson = new JSONObject();
        try {
            userInfoJson.put("user_id", com.cashgate.chobi.model.GetSet.getUserId());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String userInfo = userInfoJson.toString();
        Log.d("TAG", "Formatted User Info: " + userInfo);


        Request requestWithUserAgent = originalRequest.newBuilder()
                .header("x-device-info", getXDeviceInfo())
                .header("x-user-info", userInfo)
                .build();
        return chain.proceed(requestWithUserAgent);
    }




    public static String getInterceptorValue(Context context) {
        XDeviceInfo deviceInfo = new XDeviceInfo(
                deviceID,
                "Android",
                Build.MODEL,
                Build.VERSION.RELEASE,
                BuildConfig.VERSION_NAME
        );

        XUserInfo userInfo = new XUserInfo(
                com.cashgate.chobi.addon.livestream.external.utils.GetSet.getUserId(),""
        );

        XCompleteInfo completeInfo = new XCompleteInfo(deviceInfo, userInfo);

        //Making it manual because of named cache issue in Gson

        String xDeviceInfo = "{" + "\"device_id\":\""+ deviceID + "\"," + "\"device_name\":\"" + deviceInfo.getDeviceName() + "\"," +
                "\"device_type\":\"" + deviceInfo.getDeviceType() + "\"," +
                "\"device_model\":\"" + deviceInfo.getDeviceModel() + "\"," +
                "\"device_os\": \"" + deviceInfo.getDeviceName() + "\"," +
                "\"app_version\":\"" + deviceInfo.getAppVersion() + "\"," +
                "\"ip\":\"" + deviceIP + "\"" + "}";

        String xUserInfo = "{" + "\"user_id\":\"" + com.cashgate.chobi.model.GetSet.getUserId() + "\"}";

        return "{\n" +
                "  \"x-device-info\": " + xDeviceInfo + ",\n" +
                "  \"x-user-info\": " + xUserInfo + "\n" +
                "}";

    }

}