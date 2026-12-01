package com.app.pagetime.pagetime;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import com.app.pagetime.R;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.TermsResponse;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.TermsHelper;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.nio.charset.StandardCharsets;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TermsActivity extends BaseFragmentActivity {

    private static final String TAG = TermsActivity.class.getSimpleName();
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
    ApiInterface apiInterface;
    @BindView(R.id.progressBar)
    ProgressBar progressBar;
    @BindView(R.id.txtError)
    TextView txtError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms);
        ButterKnife.bind(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        btnBack.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.VISIBLE);

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

        initWebView();
        if (getIntent().hasExtra(Constants.TAG_TITLE)) {
            setTitle(getIntent().getStringExtra(Constants.TAG_TITLE));
            loadLink(getIntent().getStringExtra(Constants.TAG_DESCRIPTION));
        } else {
            getTerms();
        }

        txtError.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                progressBar.setVisibility(View.VISIBLE);
                txtError.setVisibility(View.GONE);
                webView.setVisibility(View.VISIBLE);
                getTerms();
            }
        });

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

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

    private void initWebView() {
        WebSettings webSetting = webView.getSettings();
        webSetting.setBuiltInZoomControls(true);
        webSetting.setDisplayZoomControls(false);
        webView.setWebViewClient(new WebViewClient());
        webSetting.setJavaScriptEnabled(true);
        webSetting.setDomStorageEnabled(true);
    }

    private void getTerms() {
        if (TermsHelper.hasCachedTerms()) {
            showCachedTerms(false);
        }

        if (!NetworkReceiver.isConnected()) {
            if (!TermsHelper.hasCachedTerms()) {
                showError(getString(R.string.no_internet_connection));
            }
            return;
        }

        Call<TermsResponse> call = apiInterface.getTerms();
        call.enqueue(new Callback<TermsResponse>() {
            @Override
            public void onResponse(Call<TermsResponse> call, Response<TermsResponse> response) {
                TermsResponse termsResponse = response.body();
                if (termsResponse != null
                        && Constants.TAG_TRUE.equals(termsResponse.getStatus())
                        && termsResponse.getTerms() != null
                        && !TextUtils.isEmpty(termsResponse.getTerms().getLocalizedDescription(TermsActivity.this))) {
                    TermsHelper.cacheTermsResponse(TermsActivity.this, termsResponse);
                    hideError();
                    setTitle(termsResponse.getTerms().getLocalizedTitle(TermsActivity.this));
                    loadLink(termsResponse.getTerms().getLocalizedDescription(TermsActivity.this));
                    return;
                }

                if (!TermsHelper.hasCachedTerms()) {
                    showError(getString(R.string.something_went_wrong_try_again));
                } else {
                    hideLoading();
                }
            }

            @Override
            public void onFailure(Call<TermsResponse> call, Throwable t) {
                if (!TermsHelper.hasCachedTerms()) {
                    showError(getString(R.string.something_went_wrong_try_again));
                } else {
                    hideLoading();
                }
            }
        });
    }

    private void showCachedTerms(boolean showLoading) {
        hideError();
        if (showLoading) {
            progressBar.setVisibility(View.VISIBLE);
        }
        setTitle(TermsHelper.getCachedTitle());
        loadLink(TermsHelper.getCachedDescription());
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        webView.setVisibility(View.GONE);
        txtError.setVisibility(View.VISIBLE);
        txtError.setText(message);
    }

    private void hideError() {
        txtError.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    public void setTitle(String title) {
        txtTitle.setVisibility(View.VISIBLE);
        txtTitle.setText(title);
        txtTitle.setTextColor(getResources().getColor(R.color.colorBlack));
    }

    public void loadLink(String helpDescrip) {
        if (TextUtils.isEmpty(helpDescrip)) {
            showError(getString(R.string.something_went_wrong_try_again));
            return;
        }

        hideError();
        String encodedHtml = Base64.encodeToString(
                helpDescrip.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        webView.loadData(encodedHtml, "text/html; charset=utf-8", "base64");
    }

    public class WebViewClient extends android.webkit.WebViewClient {
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            proceedUrl(view, url);
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            progressBar.setVisibility(View.GONE);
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

    @OnClick(R.id.btnBack)
    public void onViewClicked() {
        finish();
    }
}
