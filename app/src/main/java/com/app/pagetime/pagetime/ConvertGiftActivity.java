package com.app.pagetime.pagetime;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.res.ResourcesCompat;

import com.app.pagetime.R;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.callback.OnOkCancelClickListener;
import com.app.pagetime.model.ConvertGiftRequest;
import com.app.pagetime.model.ConvertGiftResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


import static java.lang.String.format;

public class ConvertGiftActivity extends BaseFragmentActivity {

    private static final String TAG = ConvertGiftActivity.class.getSimpleName();
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtGiftsCount)
    TextView txtGiftsCount;
    @BindView(R.id.btnWithdraw)
    Button btnWithdraw;
    ApiInterface apiInterface;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.btnSettings)
    ImageView btnSettings;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.adView)
    AdView adView;
    @BindView(R.id.btnGems)
    RadioButton btnGems;
    @BindView(R.id.btnCash)
    RadioButton btnCash;
    AlertDialog dialog;
    @BindView(R.id.optionLays)
    RadioGroup optionLays;
    DialogCreditGems alertDialog;
    @BindView(R.id.bgImage)
    ImageView bgImage;
    private AppUtils appUtils;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        setContentView(R.layout.activity_convert_gift);
        ButterKnife.bind(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(this);
        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
        // for convert gifts into money addon
        btnCash.setVisibility(View.VISIBLE);

        initView();
    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);
        btnBack.setImageDrawable(getDrawable(R.drawable.arrow_w_l));
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = AppUtils.getStatusBarHeight(getApplicationContext());
        toolbar.setLayoutParams(params);
        optionLays.setVisibility((("" + AdminData.showMoneyConversion).equals("1")) ? View.VISIBLE : View.GONE);
        loadAd();
        getGems();
    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
            MobileAds.initialize(this,
                    AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
            adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                }

                @Override
                public void onAdFailedToLoad(int errorCode) {
                    // Code to be executed when an ad request fails.
                }

                @Override
                public void onAdOpened() {
                    // Code to be executed when an ad opens an overlay that
                    // covers the screen.
                }

                @Override
                public void onAdClicked() {
                    // Code to be executed when the user clicks on an ad.
                }

                @Override
                public void onAdLeftApplication() {
                    // Code to be executed when the user has left the app.
                }

                @Override
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                }
            });
        }
    }

    @SuppressLint("StringFormatInvalid")
    private void getGems() {
        txtGiftsCount.setText(format(getString(R.string.gift_to_gems), "" + GetSet.getGifts(), GetSet.getGiftEarnings()));
    }

    @SuppressLint("StringFormatInvalid")
    private void getcash() {
        if(AdminData.conversiongems!=null){
            Double gems = Double.valueOf(AdminData.conversiongems);
            Double cash = Double.valueOf(AdminData.conversioncash);
            Double singleGem =  cash / gems;
            Double totalMoney = singleGem *  Double.valueOf(GetSet.getGiftEarnings());
            //txtGiftsCount.setText(""+totalMoney);
            txtGiftsCount.setText(format(getString(R.string.gift_to_cash)," "+GetSet.getGifts(),""+totalMoney));



        }
    }


    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
    }

    @OnClick({R.id.btnBack, R.id.btnWithdraw, R.id.btnGems, R.id.btnCash})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnBack:
                onBackPressed();
                break;
            case R.id.btnGems:
                getGems();
                txtGiftsCount.setText(String.format(getString(R.string.gift_to_gems), "" + GetSet.getGifts(), GetSet.getGiftEarnings()));

                btnWithdraw.setText(getString(R.string.convert_gems));
                break;
            case R.id.btnCash:
                if (GetSet.getGiftConversionValue()!=null){
                    if (Float.parseFloat(GetSet.getGiftConversionValue()) > 0){
                        getcash();
                        txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash), "" + GetSet.getGifts(), GetSet.getGiftConversionValue()));
                    }else {
                        txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash_no), "" + GetSet.getGifts()));
                    }
                }else {
                    txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash_no), "" + GetSet.getGifts()));

                }
                btnWithdraw.setText(R.string.convert_money);
                break;
            case R.id.btnWithdraw:
                if (GetSet.getGifts() > 0) {
                    if (btnGems.isChecked()) {
                        App.preventMultipleClick(btnWithdraw);
                        showConfirmDialog();
                    } else {
                        if (btnCash.isChecked()) {
                            if (SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id())!=null){
                                if (Float.parseFloat(GetSet.getGiftConversionValue()) > 0){
                                    // for convert gifts into money addon (uncomment the method)
                                    confirmDialog();
                                }else {
                                    App.makeToast(getString(R.string.gift_to_cash_not_enough));
                                }
                            }else {
                                App.makeToast(getString(R.string.update_paypal_id));
                            }
                        }
//                        App.makeToast(getString(R.string.convert_money_error_desc));
                    }
                } else showAlertDialog(getString(R.string.you_dont_have_any_gifts));
                break;
        }
    }

    private void confirmDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(ConvertGiftActivity.this,R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.convert_gifts_to_money_desc));
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                updatePayments(dialog);
            }
        });
        builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.colorPrimary));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.colorPrimary));
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);
    }


    private  void updatePayments(DialogInterface dialog){
        if (NetworkReceiver.isConnected()){
            String pay=SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());
            ConvertGiftRequest request =new ConvertGiftRequest();
            request.setGemsRequested(GetSet.getGiftCoversionEarnings());
            request.setUserId(GetSet.getUserId());
            request.setUserName(GetSet.getUserName());
            request.setPayPalId(pay);

            Call<ConvertGiftResponse> call = apiInterface.convertToMoney(request);
            call.enqueue(new Callback<ConvertGiftResponse>() {
                @Override
                public void onResponse(Call<ConvertGiftResponse> call, Response<ConvertGiftResponse> response) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        Toast.makeText(ConvertGiftActivity.this, "Waiting for Admin Approval...Money Will be transfer to your Account.", Toast.LENGTH_SHORT).show();
                        finish();
                    }else{
                        App.makeToast(getString(R.string.pay_pal_w));
                        finish();
                    }
                }

                @Override
                public void onFailure(Call<ConvertGiftResponse> call, Throwable t) {
                    t.printStackTrace();
                    Log.i(TAG, "updatePaymentconvertonFailure: "+t.getMessage());
                }
            });

        } else {
            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    private void showConfirmDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ConvertGiftActivity.this,R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.convert_gifts_to_gems_desc));
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                convertGems(dialog);
            }
        });
        builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        dialog = builder.create();
        dialog.show();
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);
//        btn1.setTextColor(getResources().getColor(R.color.colorBlack));

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);
//        btn2.setTextColor(getResources().getColor(R.color.colorBlack));
    }

    private void convertGems(DialogInterface dialog) {
        ConvertGiftRequest request = new ConvertGiftRequest();
        request.setUserId(GetSet.getUserId());
        request.setType(btnGems.isChecked() ? Constants.TAG_GEMS : Constants.TAG_CASH);
        Call<ConvertGiftResponse> call = apiInterface.convertGifts(request);
        call.enqueue(new Callback<ConvertGiftResponse>() {
            @Override
            public void onResponse(Call<ConvertGiftResponse> call, Response<ConvertGiftResponse> response) {
                dialog.cancel();
                if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                    GetSet.setGems(response.body().getTotalGems());
                    SharedPref.putLong(SharedPref.GEMS, GetSet.getGems());
                    getGems();
                    showAlertDialog(getString(R.string.gems_purchase_response));
                }
            }

            @Override
            public void onFailure(Call<ConvertGiftResponse> call, Throwable t) {
                dialog.cancel();
            }
        });
    }

    private void showAlertDialog(String message) {
        alertDialog = new DialogCreditGems();
        alertDialog.setContext(ConvertGiftActivity.this);
        alertDialog.setCancelable(false);
        alertDialog.setMessage(message);
        alertDialog.setCallBack(new OnOkCancelClickListener() {
            @Override
            public void onOkClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
                finish();
            }

            @Override
            public void onCancelClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
                finish();
            }
        });
        alertDialog.show(getSupportFragmentManager(), TAG);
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
}
