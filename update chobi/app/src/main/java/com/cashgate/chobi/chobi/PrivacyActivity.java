package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.databinding.ActivityTermsBinding;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.TermsResponse;
import com.google.gson.Gson;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("NonConstantResourceId")
public class PrivacyActivity extends BaseFragmentActivity {

    private static final String TAG = "AccountPrivacy";
    ApiInterface apiInterface;
   /* @BindView(R.id.htmlTextView)
    TextView htmlTextView;
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.btnSettings)
    ImageView btnSettings;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.webView)
    WebView webView;
    @BindView(R.id.parentLay)
    RelativeLayout parentLay;

    @BindView(R.id.progressBar)
    ProgressBar progressBar;*/

    private ActivityTermsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTermsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        binding.btnBack.setVisibility(View.VISIBLE);
        binding.progressBar.setVisibility(View.VISIBLE);


        if (LocaleManager.isRTL()) {
            binding.btnBack.setRotation(180);
        } else {
            binding.btnBack.setRotation(0);
        }


        if (getIntent().hasExtra(Constants.TAG_TITLE)) {
            setTitle(getIntent().getStringExtra(Constants.TAG_TITLE));
            if (getIntent().getStringExtra(Constants.TAG_TITLE).equalsIgnoreCase(getString(R.string.get_coins))){

                initWebView();

            }else{
                loadLink(getIntent().getStringExtra(Constants.TAG_DESCRIPTION));
            }

        } else {
            getTerms();
        }

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);

        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onViewClicked();
            }
        });
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(),  binding.parentLay, NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initWebView() {
        binding.webView.setVisibility(View.VISIBLE);
        WebSettings webSetting = binding.webView.getSettings();
        webSetting.setBuiltInZoomControls(true);
        binding.webView.setWebViewClient(new WebViewClient());
        webSetting.setJavaScriptEnabled(true);
        webSetting.setDomStorageEnabled(true);
        binding.webView.clearCache(true);
        binding.webView.getSettings().setPluginState(WebSettings.PluginState.ON);

        binding.webView.loadUrl("https://recharge.chobi.live/");
    }

    private void getTerms() {
        Call<TermsResponse> call = apiInterface.getTerms();
        call.enqueue(new Callback<TermsResponse>() {
            @Override
            public void onResponse(@NotNull Call<TermsResponse> call, @NotNull Response<TermsResponse> response) {
                try{
                    TermsResponse termsResponse = response.body();
                    if (termsResponse.getStatus().equals(Constants.TAG_TRUE) && termsResponse.getTerms() != null) {
                        Log.e(TAG, "onResponse: ::::::"+new Gson().toJson(termsResponse));
                        setTitle(termsResponse.getTerms().getHelpTitle());
                        loadLink(termsResponse.getTerms().getHelpDescrip());
                    }
                }catch (NullPointerException e){
                    e.printStackTrace();
                    App.makeToast(getString(R.string.txt_null));
                }

            }

            @Override
            public void onFailure(@NotNull Call<TermsResponse> call, @NotNull Throwable t) {

            }
        });
    }
    public void setTitle(String title) {
        binding.txtTitle.setVisibility(View.VISIBLE);
      /*  txtTitle.setText(title.equals( "Terms of Service"
        )?"Terms & Conditions" : title);*/

        binding.txtTitle.setTextColor(getResources().getColor(R.color.colorWhite));

        switch (title) {

            case "Terms of Service" :{
                if (LocaleManager.isRTL()) {
                    binding.txtTitle.setText(R.string.item_firsttitle);
                } else {
                    binding.txtTitle.setText("Terms & Conditions");
                }
                break;
            }
            case "Privacy Policy": {
                if (LocaleManager.isRTL()) {
                    binding.txtTitle.setText(R.string.item_secondtitle);
                } else {
                    binding.txtTitle.setText(title);
                }
                break;
            }
            case "Withdrawal Instructions"
                    :{
                if (LocaleManager.isRTL()) {

                    binding.txtTitle.setText(R.string.item_thirdtitle);
                } else {
                    binding.txtTitle.setText(title);
                }
                break;
            }
            case "Virtual Items Policy"
                    : {
                if (LocaleManager.isRTL()) {

                    binding.txtTitle.setText(R.string.item_fourthtitle);
                } else {
                    binding.txtTitle.setText(title);
                }
            }
            break;

            default:
                binding.txtTitle.setText(title+"");

        }
    }

    public void loadLink(String helpDescrip) {
//        webView.loadData(helpDescrip, "text/html; charset=utf-8", "UTF-8");
        binding.htmlTextView.setText(helpDescrip);
        binding.progressBar.setVisibility(View.GONE);
    }

    public class WebViewClient extends android.webkit.WebViewClient {
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {

            // TODO Auto-generated method stub
            super.onPageStarted(view, url, favicon);
            binding.progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {

            // TODO Auto-generated method stub
            proceedUrl(view, url);
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {

            // TODO Auto-generated method stub

            super.onPageFinished(view, url);
            binding.progressBar.setVisibility(View.GONE);
        }

    }

    private void proceedUrl(WebView view, String url) {
        if (url.startsWith("mailto:")) {
            startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse(url)));
        } else if (url.startsWith("tel:")) {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse(url)));
        } else {
            view.loadUrl(url);
        }
    }


    public void onViewClicked() {
        finish();
    }
}
