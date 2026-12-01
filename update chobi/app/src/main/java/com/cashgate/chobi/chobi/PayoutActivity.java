package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;



public class PayoutActivity extends BaseFragmentActivity{


    ImageView btnBack;

    TextView txtTitle;


    WebView webView;


    ProgressBar progressBar;

    String url = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms);
        btnBack = findViewById(R.id.btnBack);
        txtTitle = findViewById(R.id.txtTitle);
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);

        setValues();
    }

    private void setValues(){
        url = getIntent().getStringExtra(Constants.TAG_URL);
        setVisibility();
        initWebView();
        attachSliderToActivity();
//        if (getIntent().hasExtra(Constants.TAG_URL)) {
//            url = getIntent().getStringExtra(Constants.TAG_URL);
//            loadLink();
//        }
    }

    private void attachSliderToActivity(){
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initWebView() {
//        WebSettings webSetting = webView.getSettings();
//        webSetting.setBuiltInZoomControls(true);
//        webView.setWebViewClient(new WebViewClient());
//        webSetting.setJavaScriptEnabled(true);
//        webView.clearCache(true);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
// Set a custom WebViewClient to handle page navigation
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new MyJavaScriptInterface(this), "HtmlViewer");
        webView.loadUrl(url);

    }

    public void loadLink() {
        webView.loadData(url, "text/html; charset=utf-8", "UTF-8");
    }

    private void setVisibility(){
        btnBack.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }


    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }

    public class WebViewClient extends android.webkit.WebViewClient {
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {

            // TODO Auto-generated method stub
            super.onPageStarted(view, url, favicon);
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {

            // TODO Auto-generated method stub
//            proceedUrl(view, url);
            return false;
        }

        @Override
        public void onPageFinished(WebView view, String url) {

            // TODO Auto-generated method stub


            Log.e("*********", "urlResponse" + url);

//            if (url.contains("payments/paypal_return_url/")){
////                webView.loadUrl("javascript:HtmlViewer.showHTML" +
////                        "('<html>'+document.getElementsByTagName('html')[0].innerHTML+'</html>');");
//
//            }
            loadJsonFromWebView(url);


            super.onPageFinished(view, url);
            progressBar.setVisibility(View.GONE);
        }

    }

    private void loadJsonFromWebView(String url) {




        // JavaScript function to extract JSON data from the web page
        // Inject JavaScript into the WebView
        webView.evaluateJavascript("document.body.innerText", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String jsonString) {
                // Handle the retrieved JSON data here
                // jsonString will contain the JSON data returned by the JavaScript function
                // You can parse the jsonString to extract the data as needed
                // For example, using Gson library:
                // Gson gson = new Gson();
                // YourDataObject data = gson.fromJson(jsonString, YourDataObject.class);

                Log.e("jsonString", "jsonString : " + jsonString);
                if (jsonString != null && jsonString.contains("email_verified")) {
                    Intent intent = new Intent();
                    intent.putExtra("json", jsonString);
                    setResult(RESULT_OK, intent);
                    finish();
                }
            }
        });
    }

    class MyJavaScriptInterface {

        private Context ctx;
        MyJavaScriptInterface(Context ctx) {
            this.ctx = ctx;
        }

        @JavascriptInterface
        public void showHTML(String html) {
            System.out.println(html);
        }

    }

}
