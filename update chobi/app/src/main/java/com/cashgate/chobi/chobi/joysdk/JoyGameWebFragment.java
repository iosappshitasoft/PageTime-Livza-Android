package com.cashgate.chobi.chobi.joysdk;

import static android.content.ContentValues.TAG;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.AppDefaultResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.Gift;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.api.CommonApi;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class JoyGameWebFragment extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    String paypalurl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_joy_game_web);
        initViews();
        getAppDefaultData(getApplicationContext());
    }

    private void initViews() {
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        addWebViewSettings();
    }

    private void addWebViewSettings() {
        webView.setHorizontalScrollBarEnabled(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setDisplayZoomControls(false);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        // Add JavaScript Interface
        webView.addJavascriptInterface(new MyJavaScriptInterface(this), "Android");

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG,"RETURNED URL : " + url);
                if (url.contains("paypal_return_url")) { // Check for successful PayPal return URL
                   /* Uri uri = Uri.parse(url);
                    String status = uri.getQueryParameter("status");
                    String email = uri.getQueryParameter("email");

                    Log.e("status:" , status +"test");
                    Log.e("email:" , email);
                    if ("true".equals(status) && email != null) {
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("email", email);
                        setResult(Activity.RESULT_OK, resultIntent);
                        finish();
                    }*/
                    // Inject JavaScript to capture JSON data
                    view.loadUrl("javascript:window.Android.processResponse(document.body.innerText);");
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                Toast.makeText(JoyGameWebFragment.this, "Failed to load page.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadURL(String url) {
        if (url != null && !url.isEmpty()) {
            webView.loadUrl(url);
        } else {
            Toast.makeText(this, "Invalid PayPal URL", Toast.LENGTH_SHORT).show();
        }
    }

    public void getAppDefaultData(Context context) {
        ExecutorService mExecutorService = Executors.newSingleThreadExecutor();
        if (NetworkReceiver.isConnected()) {
            mExecutorService.execute(new Runnable() {
                public void run() {
                    ApiInterface apiInterface = ApiClient.INSTANCE.getClient(context).create(ApiInterface.class);
                    Call<AppDefaultResponse> call = apiInterface.getAppDefaultData(Constants.TAG_ANDROID);
                    call.enqueue(new Callback<AppDefaultResponse>() {
                        @Override
                        public void onResponse(Call<AppDefaultResponse> call, Response<AppDefaultResponse> response) {
                            if (response.isSuccessful() && response.body()!=null && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                AppDefaultResponse defaultData = response.body();
                                Log.e(TAG, "App Defaults:::::::" + new Gson().toJson(response.body()) + "");
                                Timber.d("getAppDefaultData: %s", App.getGsonPrettyInstance().toJson(defaultData));
                                paypalurl = defaultData.getPaypal_connect_url();
                                loadURL(paypalurl);
                            }
                        }

                        @Override
                        public void onFailure(Call<AppDefaultResponse> call, Throwable t) {
                            call.cancel();
                        }
                    });
                }
            });
        }
    }
}
