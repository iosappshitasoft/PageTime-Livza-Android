package com.cashgate.chobi.chobi.joysdk;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.webkit.JavascriptInterface;

import org.json.JSONException;
import org.json.JSONObject;

public class MyJavaScriptInterface {
    Context context;

    MyJavaScriptInterface(Context context) {
        this.context = context;
    }

    @JavascriptInterface
    public void processResponse(String jsonResponse) {
        try {
            JSONObject jsonObject = new JSONObject(jsonResponse);
            String status = jsonObject.optString("status");
            String email = jsonObject.optString("email");

            if ("true".equals(status) && email != null) {
                Log.e("TEST : " , email);
                Intent resultIntent = new Intent();
                resultIntent.putExtra("email", email);
                ((Activity) context).setResult(Activity.RESULT_OK, resultIntent);
                ((Activity) context).finish();
            }
        } catch (JSONException e) {
            Log.e("JSInterface", "JSON Parsing Error: " + e.getMessage());
        }
    }
}