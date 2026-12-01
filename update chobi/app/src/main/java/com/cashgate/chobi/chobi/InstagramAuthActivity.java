package com.cashgate.chobi.chobi;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;


import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class InstagramAuthActivity extends AuthActivity {
  private static final String TAG = "InstagramAuthActivity";
  private static final String AUTH_URL = "https://api.instagram.com/oauth/authorize/?client_id=%1$s&redirect_uri=%2$s&response_type=code&scope=%3$s";
  private static final String TOKEN_URL = "https://api.instagram.com/oauth/access_token";
  private static final String PAGE_LINK = "https://www.instagram.com/%1$s/";

  private String clientId;
  private String clientSecret;
  private String redirectUrl;
  private ProgressDialog loadingDialog;

  public static void start(Context context) {
    Intent intent = new Intent(context, InstagramAuthActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(intent);
  }

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    clientId ="350791764314373";
    clientSecret ="5211ea0ac6f891ed3e9b23d6fbaba49a";
    redirectUrl ="https://dev.chobi.live/insta-success";

    loadingDialog = DialogFactory.createLoadingDialog(this);

    String scopes = TextUtils.join("+", getAuthData().getScopes());

    String url = String.format(AUTH_URL, clientId, redirectUrl, scopes);

    WebView webView = new WebView(this);
    webView.getSettings().setJavaScriptEnabled(true);
    webView.loadUrl(url);

    Log.e(TAG, "onCreate: ::::::::"+url );
    webView.setWebViewClient(new WebViewClient() {
      @Override
      public void onPageStarted(WebView view, String url, Bitmap favicon) {
        super.onPageStarted(view, url, favicon);
        if (!isFinishing()){
        loadingDialog.show();}
      }

      @Override
      public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        loadingDialog.dismiss();
      }

      @Override
      public boolean shouldOverrideUrlLoading(WebView view, String url) {
        if (url.startsWith(redirectUrl)) {
          getCode(Uri.parse(url));
          return true;
        }
        return false;
      }
    });

    setContentView(webView);
  }

  @Override
  protected AuthData getAuthData() {
    return AuthDataHolder.getInstance().instagramAuthData;
  }

  @Override
  public void onBackPressed() {
    handCancel();
  }

  private void getCode(Uri uri) {
    String code = uri.getQueryParameter("code");
    if (code != null) {
      getAccessToken(code);
    } else if (uri.getQueryParameter("error") != null) {
      String errorMsg = uri.getQueryParameter("error_description");
      handleError(new Throwable(errorMsg));
    }
  }

  private void getAccessToken(String code) {
    RequestBody formBody = new FormBody.Builder()
      .add("client_id", clientId)
      .add("client_secret", clientSecret)
      .add("grant_type", "authorization_code")
      .add("redirect_uri", redirectUrl)
      .add("code", code)
      .build();

    Request request = new Request.Builder().post(formBody)
      .url(TOKEN_URL)
      .build();


    loadingDialog.show();

    new OkHttpClient().newCall(request).enqueue(new Callback() {
      @Override
      public void onFailure(Call call, final IOException e) {
        runOnUiThread(new Runnable() {
          @Override
          public void run() {
            loadingDialog.dismiss();
            handleError(e);
          }
        });
      }

      @Override
      public void onResponse(Call call, Response response) throws IOException {
        if (!response.isSuccessful()) {
          runOnUiThread(new Runnable() {
            @Override
            public void run() {
              loadingDialog.dismiss();
              handleError(new Throwable("Failed to get access token."));
            }
          });
          return;
        }

        String body = response.body().string();

        IgUser igUser = new Gson().fromJson(body, IgUser.class);

        getUserInfo(igUser.accessToken);

        Log.e(TAG, "onResponse: :::::::instalogin:"+new Gson().toJson(igUser) );


      }
    });
  }
  private RequestQueue requestQueue;
  private void getUserInfo(String accessToken) {
    String apiEndpoint = "https://graph.instagram.com/me";
    String fields = "id,username,account_type"; // Specify the fields you need
    String apiUrl = String.format("%s?fields=%s&access_token=%s", apiEndpoint, fields, accessToken);

    requestQueue = Volley.newRequestQueue(this);

// Create a JsonObjectRequest
    JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
            com.android.volley.Request.Method.GET,
            apiUrl,
            null,
            new com.android.volley.Response.Listener<JSONObject>() {
              @Override
              public void onResponse(JSONObject response) {
                // Handle the response
                Log.d(TAG, "Response: " + response.toString());


                String body = response.toString();

                Log.e(TAG, "onResponse: :::::::::hli::::"+body );
//                IgUser igUser = new Gson().fromJson(body, IgUser.class);
                final com.cashgate.chobi.chobi.SocialUser user = new SocialUser();
                user.accessToken = response.optString("access_token");
                user.userId = response.optString("id");
                user.username = response.optString("username");
                user.fullName = /*igUser.user.fullName*/"";
                user.pageLink = String.format(PAGE_LINK, user.username);
                user.profilePictureUrl = ""/*igUser.user.profilePicture*/;

                runOnUiThread(new Runnable() {
                  @Override
                  public void run() {
                    loadingDialog.dismiss();
                    handleSuccess(user);
                  }
                });
              }
            },
            new com.android.volley.Response.ErrorListener() {
              @Override
              public void onErrorResponse(VolleyError error) {
                // Handle errors
                Log.e(TAG, "Error: " + error.toString());
                runOnUiThread(new Runnable() {
                  @Override
                  public void run() {
                    loadingDialog.dismiss();
                    handleError(error);
                  }
                });

              }
            });

    // Add the request to the RequestQueue
    requestQueue.add(jsonObjectRequest);

    Log.e(TAG, "getUserInfo: :::::::"+apiUrl);



    // Perform a network request to apiUrl to get user information
    // Parse the JSON response to obtain user details
  }

  private static class IgUser {
    @SerializedName("access_token")
    String accessToken;
    @SerializedName("user")
    User user;

    static class User {
      @SerializedName("id")
      String id;
      @SerializedName("username")
      String username;
      @SerializedName("full_name")
      String fullName;
      @SerializedName("profile_picture")
      String profilePicture;
    }
  }


}
