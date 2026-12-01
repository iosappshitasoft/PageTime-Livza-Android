package com.cashgate.chobi.chobi.joysdk;


import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.ConsumeResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchaseHistoryRecord;
import com.android.billingclient.api.PurchaseHistoryResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryPurchaseHistoryParams;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.BaseFragmentActivity;
import com.cashgate.chobi.chobi.adapters.GemsClickListener;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GemsPurchaseRequest;
import com.cashgate.chobi.model.GemsPurchaseResponse;
import com.cashgate.chobi.model.GemsStoreResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.utils.PaymentBottomSheetUtility;
import com.cashgate.chobi.utils.SharedPref;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class JoyGameWebActivity extends BaseFragmentActivity implements GemsClickListener {

    com.cashgate.chobi.utils.api.ApiInterface apiInterfaceForProfile;
    static String TAG = "JOY_GAME_WEB_ACTIVITY_TAG";
    private WebView webView;
    private ProgressBar progressBar;
    private ImageButton btnClose;
    PaymentBottomSheetUtility paymentBottomSheetUtility;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_joy_game_web);
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        btnClose = findViewById(R.id.btnClose);
        paymentBottomSheetUtility = new PaymentBottomSheetUtility(this);
        addListeners();
        addWebViewSettings();

    }



    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    private void addListeners() {
        btnClose.setOnClickListener(v -> {
            this.finish();
        });
    }

    private void addWebViewSettings() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setDatabasePath(getApplicationContext().getFilesDir().getAbsolutePath());
//        settings.setAppCacheEnabled(true);    //Android 13 was removed
//        settings.setAppCachePath(getApplicationContext().getFilesDir().getAbsolutePath());    //Android 13 was removed

        // JSBridgeService is the name of the interface that the game calls
        webView.addJavascriptInterface(new JSInterface(this), "JSBridgeService");


        webView.setWebViewClient(new WebViewClient() {
            private boolean isContainCloudFront(WebView view, String url) {
                if (!TextUtils.isEmpty(url)) {
                    if (url.contains("cloudfront")) {
                        view.loadUrl(url);
                        return true;
                    }
                }
                return false;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (isContainCloudFront(view, url)) {
                    return true;
                }
                return super.shouldOverrideUrlLoading(view, url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request != null && request.getUrl() != null ? request.getUrl().toString() : "";
                if (isContainCloudFront(view, url)) {
                    return true;
                }
                return super.shouldOverrideUrlLoading(view, request);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);

            }

            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                btnClose.setVisibility(View.VISIBLE);
            }
        });

        loadURL(getGameURL());
    }

    private String getGameURL() {
        String userID = GetSet.getUserId();
        String appKey = "5yidfgy3sctarahb0id1";
        String url = "https://joysdk.com/00hall/?gameId=0&mini=0&lan=en&appKey=" + appKey + "&token=" + userID;
//        String url = "https://test.joysdk.com/?gameId=0&mini=0&lan=en&appKey=" + appKey + "&token=" + userID;
        Log.d(TAG, url);
        return url;
    }

    private void loadURL(String url) {
        webView.loadUrl(url);
    }



    @Override
    public void onGemsClick(String gemTitle) {
        paymentBottomSheetUtility.setPurchaseSku(gemTitle);
        paymentBottomSheetUtility.initBilling(true);
    }


    public class JSInterface {

        public Activity activity;

        public JSInterface(Activity activity) {
            this.activity = activity;
        }

        @JavascriptInterface
        public void newTppClose() {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Log.d(TAG, "newTppClose called.");
                    // To close the game, the user clicks the close button in the game lobby
                    finish();
                }
            });
        }

        @JavascriptInterface
        public void clickRecharge() {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Log.d(TAG, "clickRecharge called.");
                    // To recharge, the user clicks the recharge button in the game
                    paymentBottomSheetUtility.openRechargeDialog(JoyGameWebActivity.this, JoyGameWebActivity.this);
                }
            });
        }

        @JavascriptInterface
        public void recharge() {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Log.d(TAG, "recharge called.");
                    // When the user places a bet, the balance is insufficient

                }
            });
        }

        @JavascriptInterface
        public void preloadGameSucc(String json) {
            Log.d(TAG, "preloadGameSucc: " + json);

        }
    }

    public void nativeToJs() {
        this.webView.post(new Runnable() {
            @Override
            public void run() {
                //Notify the game to refresh the coins
                webView.loadUrl("javascript:HttpTool.NativeToJs('recharge')");
            }
        });
    }

}
