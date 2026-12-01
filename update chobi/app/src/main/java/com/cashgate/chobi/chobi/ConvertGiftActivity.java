package com.cashgate.chobi.chobi;

import static java.lang.String.format;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;

import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.adapters.CoinsExchangeAdapter;
import com.cashgate.chobi.databinding.ActivityConvertGiftBinding;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener;
import com.cashgate.chobi.model.CommonResponse;
import com.cashgate.chobi.model.ConvertGiftRequest;
import com.cashgate.chobi.model.ConvertGiftResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.coin_exchange.CoinExchange;
import com.cashgate.chobi.model.coin_exchange.ExchangesList;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.Util;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.api.CommonApi;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.gson.Gson;

import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent;
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Objects;
import java.util.TimeZone;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")
public class ConvertGiftActivity extends BaseFragmentActivity implements CoinsExchangeAdapter.CoinExchangeClick {

    private static final String TAG = ConvertGiftActivity.class.getSimpleName();

    /*@BindView(R.id.btnEdit)
    ImageView btnEdit;*/

    ApiInterface apiInterface;



/*   @BindView(R.id.title1)
    TextView title1;*/


    CoinsExchangeAdapter coinsExchangeAdapter;


    DialogCreditGems alertDialog;
    private AppUtils appUtils;

    ProfileResponse profileResponse;

    // Gems to money addon
    public String conversiongems = null;
    public String conversioncash = null;

    private static final int PAYOUT_REQUEST_CODE = 123; // Any unique integer value
    private double maxValue = 0.0;
    private double maxValueForCoins = 0.0;
    private double maxValueForMoney = 0.0;

    private boolean isClickCash = false;
    private double minValue = 0;
    private ArrayList<ExchangesList> exchangeList = new ArrayList<>();
/*
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;*/

    private ActivityConvertGiftBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        binding = ActivityConvertGiftBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        appUtils = new AppUtils(this);

        profileResponse = new ProfileResponse();


        if (LocaleManager.isRTL()) {
            binding.toolbar.btnBack.setRotation(180);
        } else {
            binding.toolbar.btnBack.setRotation(0);
        }

        onViewClicked();
        binding.toolbar.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        binding.btnGems.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("StringFormatInvalid")
            @Override
            public void onClick(View view) {
                maxValue = maxValueForCoins;
                if (LocaleManager.isRTL()) {
                    //  txtGiftsCount.setText("لديك" +"  "+String.format("%.2f", profileResponse.getCoinexchange_cashamount())+"  "+"هدايا تستحق"+"  "+"("+GetSet.getGiftEarnings()+"عملات معدنية"+")");
                    binding.txtGiftsCount.setText("لديك" + "  " + String.format("%.2f", profileResponse.getMoneyPriceValue()) + "  " + "هدايا تستحق" + "  " + "(" +/*GetSet.getGiftEarnings()*/profileResponse.getCoin_count_for_exchange() + "عملات معدنية" + ")");
                } else {
                    //  txtGiftsCount.setText(String.format(getString(R.string.gift_to_gems), "" + String.format("%.2f", profileResponse.getCoinexchange_cashamount()), GetSet.getGiftEarnings()));
                    binding.txtGiftsCount.setText(String.format(getString(R.string.gift_to_gems), "" + String.format("%.2f", profileResponse.getMoneyPriceValue()), /*GetSet.getGiftEarnings()*/profileResponse.getCoin_count_for_exchange()));

                }
                //   countDisplay.setText(profileResponse.getMoneyCurrencySymbol() + String.valueOf(String.format("%.2f", profileResponse.getCoinexchange_cashamount())));
                binding.countDisplay.setText(profileResponse.getMoneyCurrencySymbol() + String.valueOf(String.format("%.2f", profileResponse.getMoneyPriceValue())));
                binding.btnWithdraw.setText(getString(R.string.convert_gems));
            }
        });

      /*  if (AdminData.is_wallet.equalsIgnoreCase("0")) {
            Toast.makeText(ConvertGiftActivity.this, R.string.wallet_service_under_maintenance, Toast.LENGTH_SHORT).show();
            finish();
        }*/

        initView();
        setAdapter();
        getCoins("", "", "", "onCreate");

        AppUtils.showSnack(getApplicationContext(), binding.parentLay, NetworkReceiver.isConnected());
        registerNetworkReceiver();
        getProfile();
        CommonApi.getAppDefaultData(getApplicationContext());
    }

    private void setOnCheckChangeListener() {

     /*   swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getProfile();
            }
        });*/

        KeyboardVisibilityEvent.setEventListener(this, new KeyboardVisibilityEventListener() {
            @Override
            public void onVisibilityChanged(boolean isOpen) {
                if (!isOpen) {
                    if (binding.btnGems.isChecked()) {
                        if (binding.etCoins.isFocused()) {
                            if (binding.etCoins.getText().length() == 0) {
                                binding.etAmountCoin.setText("");
                                return;
                            }
                            getCoins("manual", binding.etCoins.getText().toString(), "", "setOnCheckChangeListener");
                        } else {
                            if (binding.etAmountCoin.getText().length() == 0) {
                                binding.etCoins.setText("");
                                return;
                            }
                            getCoins("manual", "", binding.etAmountCoin.getText().toString(), "setOnCheckChangeListener1");
                        }

                    }
                }
            }
        });

        binding.etCoins.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    if (binding.etAmountCoin.getText().toString().length() > 0) {
                        getCoins("manual", "", binding.etAmountCoin.getText().toString(), "etCoins");
                    }
                }
            }
        });

        binding.etAmountCoin.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    if (binding.etCoins.getText().toString().length() > 0) {
                        getCoins("manual", binding.etCoins.getText().toString(), "", "etAmountCoin");
                    }
                }
            }
        });

        binding.btnCash.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
//                    minValue = Integer.parseInt(AdminData.minimumCashValue);
                    //new feature
                    binding.progressBar.setVisibility(View.VISIBLE);
                    getProfile();
                    //   ticklay.setVisibility(View.VISIBLE);
                    //  ticklay.setVisibility(View.GONE);
                    binding.rvExchangeList.setVisibility(View.GONE);
                    binding.layoutCoin.setVisibility(View.GONE);
                    minValue = Double.parseDouble(AdminData.minimum_cash_withdraw_amount);
//                    GetSet.getDebitedAmountFor24Hour() + "/$" + GetSet.getMaximumWithDrawlAmountFor24Hour()
                    double maxWithDrawl = Double.parseDouble(GetSet.getMaximumWithDrawlAmountFor24Hour());


                    binding.btnWithdraw.setBackgroundColor(getResources().getColor(R.color.background_chat_send));

                    if (GetSet.getDebitedAmountFor24Hour() < maxWithDrawl) {
                        binding.layoutMoney.setVisibility(View.VISIBLE);
                        binding.txtWithdrawalLimit.setVisibility(View.VISIBLE);
                    } else {
                        binding.btnWithdraw.setEnabled(false);
                        binding.btnWithdraw.setBackgroundColor(getResources().getColor(R.color.gray_400));
                        showAlertDialog(getString(R.string.daily_payout_limit_reached), false);
                    }

                    //new feature
                   /* if (
                            profileResponse.getIs_stream_duration_meet_in_cond()!=null &&
                            profileResponse.getIs_stream_duration_meet_in_cond().equalsIgnoreCase("true") &&
                            profileResponse.getIs_pk_challenge_meet_in_cond()!=null &&
                            profileResponse.getIs_pk_challenge_meet_in_cond().equalsIgnoreCase("true")){

                        btnWithdraw.setBackgroundColor(getResources().getColor(R.color.background_chat_send));
                    }else {
                        btnWithdraw.setBackgroundColor(getResources().getColor(R.color.gray_400));
                    }*/


                } else {
                    binding.btnWithdraw.setBackgroundColor(getResources().getColor(R.color.background_chat_send));

                    binding.layoutMoney.setVisibility(View.GONE);
                    binding.rvExchangeList.setVisibility(View.VISIBLE);
                    binding.layoutCoin.setVisibility(View.VISIBLE);
                    binding.txtWithdrawalLimit.setVisibility(View.GONE);
                    binding.tickLay.setVisibility(View.GONE);
                    binding.withdrawMethod.setVisibility(View.GONE);
                }
            }
        });


        binding.etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (s.length() > 0) {
                    if (s.toString().equals(".")) {
                        binding.etAmount.setText("0.");
                        binding.etAmount.setSelection(binding.etAmount.getText().length());
                    } else {
                        try {
                            if (s != null && s.length() > 0) {
                                double currentValue = Double.parseDouble(s.toString());
                                if (currentValue > maxValue || currentValue < minValue) {
                                    binding.etAmount.setError(getString(R.string.amount_greater_than) + " " + minValue + " " + getString(R.string.nd_less_than) + " " + maxValue);
                                } else {
                                    binding.etAmount.setError(null);
                                }

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    }

                } else {
                    binding.etAmount.setError(getString(R.string.amount_greater_than) + " " + minValue + " " + getString(R.string.nd_less_than) + " " + maxValue);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        binding.etCoins.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    if (s.toString().equals(".")) {
                        binding.etCoins.setText("0.");
                        binding.etCoins.setSelection(binding.etCoins.getText().length());
                    } else {
                        if (profileResponse.getCoin_count_for_exchange() != null && profileResponse.getCoin_count_for_exchange().length() > 0) {
                            double giftEarning = Double.parseDouble(Util.formatArToNumber(profileResponse.getCoin_count_for_exchange()));
                            if (s != null && s.length() > 0) {
                                double currentValue = Double.parseDouble(s.toString());
                                if (currentValue > giftEarning || currentValue < 1.0f) {
                                    binding.etCoins.setError(getString(R.string.amount_greater_than) + " 1.0 " + getString(R.string.nd_less_than) + " " + giftEarning);
                                } else {
                                    binding.etCoins.setError(null);
                                }
                            }

                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        binding.etAmountCoin.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    if (s.toString().equals(".")) {
                        binding.etAmountCoin.setText("0.");
                        binding.etAmountCoin.setSelection(binding.etAmountCoin.getText().length());
                    } else {

                        if (profileResponse != null) {
                            if (s != null && s.length() > 0) {
                                float currentValue = Float.parseFloat(s.toString());
                                if (currentValue < 0.02f || currentValue > profileResponse.getCoinexchange_cashamount()) {
                                    binding.etAmountCoin.setError(getString(R.string.amount_greater_than) + " 0.01 " + getString(R.string.nd_less_than) + " " + String.format("%.2f", profileResponse.getCoinexchange_cashamount()));
                                } else {
                                    binding.etAmountCoin.setError(null);
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        binding.etCoins.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    //do here your stuff f

                    if (binding.etCoins.getText().toString().length() > 0) {
                        getCoins("manual", binding.etCoins.getText().toString(), "", "etCoins2");
                    } else {
                        binding.etAmountCoin.setText("");
                    }

                    return false;
                }
                return false;
            }
        });

        binding.etAmountCoin.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    //do here your stuff f
                    String text = binding.etAmountCoin.getText().toString();
                    if (text == null || text.length() == 0) {
                        binding.etCoins.setText("");
                    } else {
                        float currentValue = Float.parseFloat(text);
                        if (currentValue < 0.02f || currentValue > profileResponse.getCoinexchange_cashamount()) {
                            binding.etCoins.setText("");
                        } else {
                            getCoins("manual", "", text, "etAmountCoin2");
                        }
                    }

                    return false;
                }
                return false;
            }
        });
    }

    private void initView() {

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.nullLay.nullLay.setVisibility(View.GONE);

//        SlidrConfig config = new SlidrConfig.Builder()
//                .position(SlidrPosition.VERTICAL)
//                .sensitivity(1f)
//                .velocityThreshold(2400)
//                .distanceThreshold(0.25f)
//                .build();
//        Slidr.attach(this, config);
        binding.toolbar.btnBack.setImageDrawable(getDrawable(R.drawable.back));
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = AppUtils.getStatusBarHeight(getApplicationContext());
        binding.toolbar.toolbar.setLayoutParams(params);

        binding.toolbar.txtTitle.setText(getResources().getString(R.string.my_gifts));
        binding.toolbar.txtTitle.setTextColor(getResources().getColor(R.color.colorWhite));
        binding.toolbar.btnSettings.setVisibility(View.INVISIBLE);

        binding.topLay.setAlpha(0.4f);
        binding.topLay.setVisibility(View.GONE);
        binding.toolbar.btnBack.setEnabled(false);
        binding.btnWithdraw.setEnabled(false);

        setOnCheckChangeListener();
        /*btnEdit.setVisibility(View.GONE);*/

    }

    private void setAdapter() {
        coinsExchangeAdapter = new CoinsExchangeAdapter(this,"");
        coinsExchangeAdapter.setItems(exchangeList);
        coinsExchangeAdapter.setOnItemClickListener(this);
        binding.rvExchangeList.setAdapter(coinsExchangeAdapter);

    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
//            MobileAds.initialize(this, AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
            binding.adView.adView.loadAd(adRequest);
            binding.adView.adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    super.onAdFailedToLoad(loadAdError);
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
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                }
            });
        }
    }

    @SuppressLint("StringFormatInvalid")
    private void getGems() {

        double giftEarning = Double.parseDouble(Util.formatArToNumber(profileResponse.getCoin_count_for_exchange()));

        if (giftEarning > 0) {
            binding.countDisplay.setVisibility(View.VISIBLE);
//            countDisplay.setText(String.valueOf(GetSet.getGifts()));
            //    countDisplay.setText(profileResponse.getMoneyCurrencySymbol() + String.valueOf(String.format("%.2f", profileResponse.getCoinexchange_cashamount())));
            binding.countDisplay.setText(profileResponse.getMoneyCurrencySymbol() + String.valueOf(String.format("%.2f", profileResponse.getMoneyPriceValue())));

            binding.etAmountCoin.setHint("0.02 - " + String.format("%.2f", profileResponse.getCoinexchange_cashamount()));
            binding.etCoins.setHint("1 - " + Double.valueOf(Util.formatArToNumber(profileResponse.getCoin_count_for_exchange())).longValue());
            binding.txtGiftsCount.setVisibility(View.VISIBLE);
            binding.btnWithdraw.setVisibility(View.VISIBLE);

            binding.optionLay.setVisibility((("" + AdminData.showMoneyConversion).equals("1")) ? View.VISIBLE : View.GONE);

            if ((AdminData.showMoneyConversion).equals("1")) {
                if (binding.btnGems.isChecked())
                    if (LocaleManager.isRTL()) {
                        // txtGiftsCount.setText("لديك" +"  "+String.format("%.2f", profileResponse.getCoinexchange_cashamount())+"  "+"هدايا تستحق"+"  "+"("+GetSet.getGiftEarnings()+"عملات معدنية"+")");
                        binding.txtGiftsCount.setText("لديك" + "  " + String.format("%.2f", profileResponse.getMoneyPriceValue()) + "  " + "هدايا تستحق" + "  " + "(" +/*GetSet.getGiftEarnings()*/profileResponse.getCoin_count_for_exchange() + "عملات معدنية" + ")");

                    } else {
                        // txtGiftsCount.setText(String.format(getString(R.string.gift_to_gems), "" + String.format("%.2f", profileResponse.getCoinexchange_cashamount()), GetSet.getGiftEarnings()));
                        binding.txtGiftsCount.setText(String.format(getString(R.string.gift_to_gems), "" + String.format("%.2f", profileResponse.getMoneyPriceValue()),/*GetSet.getGiftEarnings()*/profileResponse.getCoin_count_for_exchange()));

                    }
                else if (binding.btnCash.isChecked()) {
                    if (profileResponse.getMoneyPriceValue() > 0) {
                        binding.txtGiftsCount.setText(getString(R.string.you_earned) + " " + profileResponse.getMoneyCurrencySymbol() + String.format("%.2f", profileResponse.getMoneyPriceValue()));
                    }
//                        if (profileResponse.getMoneyPriceValue() > 0) {
//                            getcash();
//                            if (LocaleManager.isRTL()) {
//                                txtGiftsCount.setText("لديك" +"  "+GetSet.getAvailableGems()+"  "+"هدايا تستحق"+"  "+"("+String.valueOf(profileResponse.getMoneyPriceValue())+"$"+")");
//                            }else{
//                                txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash), "" + GetSet.getAvailableGems(), String.valueOf(profileResponse.getMoneyPriceValue())));
//                            }
//
//                        } else {
//                            txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash_no), "" + GetSet.getAvailableGems()));
//                        }
//                    } else {
//                        txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash_no), "" + GetSet.getAvailableGems()));
//                    }
                }
                /*getcash();*/
            } else {
                if (LocaleManager.isRTL()) {
                    binding.txtGiftsCount.setText("لديك" + "  " + String.format("%.0f", String.format("%.2f", profileResponse.getMoneyPriceValue())) + "  " + "هدايا تستحق" + "  " + "(" +/*GetSet.getGiftEarnings()*/profileResponse.getCoin_count_for_exchange() + "عملات معدنية" + ")");
                } else {
                    binding.txtGiftsCount.setText(String.format(getString(R.string.gift_to_gems), "" + String.format("%.2f", profileResponse.getMoneyPriceValue()), /*GetSet.getGiftEarnings()*/profileResponse.getCoin_count_for_exchange()));
                }

            }

        } else {
            binding.txtGiftsCount.setText(getResources().getString(R.string.no_gift));
            binding.txtGiftsCount.setVisibility(View.VISIBLE);
            binding.btnWithdraw.setVisibility(View.INVISIBLE);
            binding.countDisplay.setVisibility(View.INVISIBLE);
            binding.optionLay.setVisibility(View.GONE);
        }

        binding.topLay.setAlpha(1f);
        binding.topLay.setVisibility(View.VISIBLE);
        binding.toolbar.btnBack.setEnabled(true);
        binding.btnWithdraw.setEnabled(true);

        binding.progressBar.setVisibility(View.GONE);

        double maxLimit = Double.parseDouble(GetSet.getMaximumWithDrawlAmountFor24Hour());
        double remainingAmount = maxLimit - GetSet.getDebitedAmountFor24Hour();


        binding.txtWithdrawalLimit.setText(getString(R.string.daily_with_drawl_limit) + " " + profileResponse.getMoneyCurrencySymbol() + remainingAmount + "/" + profileResponse.getMoneyCurrencySymbol() + GetSet.getMaximumWithDrawlAmountFor24Hour());
        binding.etAmount.setText(String.valueOf(maxValue));
    }

    @SuppressLint("StringFormatInvalid")
    private void getcash() {

        Double gems = Double.valueOf(profileResponse.getMoneyPriceValue());
        if (LocaleManager.isRTL()) {
            binding.txtGiftsCount.setText("لديك" + "  " + GetSet.getAvailableGems() + "  " + "هدايا تستحق" + "  " + "(" + profileResponse.getMoneyCurrencySymbol() + profileResponse.getMoneyCurrencySymbol() + ")");
        } else {
            binding.txtGiftsCount.setText(format(getString(R.string.gift_to_cash), " " + GetSet.getAvailableGems(), "" + profileResponse.getMoneyCurrencySymbol()));
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), binding.parentLay, isConnected);
    }


    public void onViewClicked() {

        binding.btnCash.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("StringFormatInvalid")
            @Override
            public void onClick(View view) {
                maxValue = maxValueForMoney;
                if (profileResponse.getMoneyPriceValue() > 0) {
                    if (profileResponse.getMoneyPriceValue() > 0) {
                        getcash();


//                        if (LocaleManager.isRTL()) {
//                            txtGiftsCount.setText("لديك" +"  "+GetSet.getAvailableGems()+"  "+"هدايا تستحق"+"  "+"("+profileResponse.getMoneyPriceValue()+"$"+")");
//                        }else{
//                            txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash), "" + GetSet.getAvailableGems(), String.valueOf(profileResponse.getMoneyPriceValue())));
//                        }
                        binding.txtGiftsCount.setText(getString(R.string.you_earned) + " " + profileResponse.getMoneyCurrencySymbol() + String.format("%.2f", profileResponse.getMoneyPriceValue()));

                    } else {
                        binding.txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash_no), "" + GetSet.getAvailableGems()));
                    }
                } else {
                    binding.txtGiftsCount.setText(String.format(getString(R.string.gift_to_cash_no), "" + GetSet.getAvailableGems()));
                }
                binding.countDisplay.setText(profileResponse.getMoneyCurrencySymbol() + String.valueOf(String.format("%.2f", profileResponse.getMoneyPriceValue())));
                binding.btnWithdraw.setText(R.string.convert_money);
            }
        });
        binding.btnWithdraw.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("StringFormatInvalid")
            @Override
            public void onClick(View view) {
                if (Double.parseDouble(Util.formatArToNumber(/*GetSet.getGiftEarnings()*/profileResponse.getCoin_count_for_exchange())) > 0) {
                    if (binding.btnGems.isChecked()) {
                        App.preventMultipleClick(binding.btnWithdraw);

//                        for (ExchangesList exchangeItem: exchangeList){
//                            if (exchangeItem.isSelected()){
//                                showConfirmDialog("", exchangeItem.getAmount(), String.valueOf(exchangeItem.getCoinCount()));
//                                break;
//                            }
//                        }

                        CharSequence error = binding.etCoins.getError();
                        if (error != null && error.length() > 0) {
                            Toast.makeText(ConvertGiftActivity.this, error.toString(), Toast.LENGTH_LONG).show();
                            return;
                        }

                        error = binding.etAmountCoin.getError();
                        if (error != null && error.length() > 0) {
                            Toast.makeText(ConvertGiftActivity.this, error.toString(), Toast.LENGTH_LONG).show();
                            return;
                        }


                        String amount = binding.etAmountCoin.getText().toString();
                        String coins = binding.etCoins.getText().toString();


                        if (amount.length() > 0 && coins.length() > 0) {
                            showConfirmDialog("", amount, coins, "");
                        }

                    } else {

                        if (!GetSet.isIsProfileVerified()) {
                            confirmDialog(getString(R.string.please_validate_profile));
                            return;
                        }
                        if (binding.btnCash.isChecked()) {
                            boolean isWithdrawMethodSelected = false;
                            int selectedId = binding.withdrawMethod.getCheckedRadioButtonId();
                            String selectedText = "";

                            if (selectedId != -1) {
                                RadioButton radioButton = findViewById(selectedId);
                                selectedText = radioButton.getText().toString();
                                isWithdrawMethodSelected = true;
                            }

                            String s = binding.etAmount.getText().toString();

                           /* // new feature
                            if (profileResponse.getIs_pk_challenge_meet_in_cond() !=null &&
                                    profileResponse.getIs_pk_challenge_meet_in_cond().equalsIgnoreCase("true") &&
                                    profileResponse.getIs_stream_duration_meet_in_cond()!=null &&
                                    profileResponse.getIs_stream_duration_meet_in_cond().equalsIgnoreCase("true") ){

                            }else {
                                final Animation animShake = AnimationUtils.loadAnimation(this, R.anim.shake);
                                ticklay.startAnimation(animShake);
                                return;
                            }*/
                            if (s.length() > 0) {
                                double currentValue = Double.parseDouble(s.toString());
                                if (currentValue > maxValue || currentValue < minValue) {
                                    binding.etAmount.setError(getString(R.string.amount_greater_than) + " " + minValue + " " + getString(R.string.nd_less_than) + " " + maxValue);
                                } else {
                                    binding.etAmount.setError(null);
                                    if (AdminData.withDrawl.equalsIgnoreCase("manual")) {
                                        if (selectedText.equalsIgnoreCase(getString(R.string.paypal))) {
                                            selectedText = "paypal";
                                            if (SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id()) != null && !SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id()).equals("")) {
                                                String pay = SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());
                                                requestForWithdrawal(isWithdrawMethodSelected, pay, selectedText);
                                            } else {
                                                navigateToEditProfile("Add your Paypal Id in the profile Page.");
                                            }
                                        } else {
                                            paymentRequestWithCryptoAndPayoneer(isWithdrawMethodSelected, selectedText);
                                        }

                                    } else {
                                        if (selectedText.equalsIgnoreCase(getString(R.string.paypal))) {
                                            selectedText = "paypal";
                                            if (SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id()) != null && !SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id()).equals("")) {
                                                String pay = SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());
                                                if (pay == null || pay.length() == 0)
                                                    pay = "3261345";
                                                if (isWithdrawMethodSelected) {
                                                    showConfirmDialog(pay, "", "", selectedText);
                                                } else {
                                                    Toast.makeText(ConvertGiftActivity.this, "Select an withdraw payment method!", Toast.LENGTH_SHORT).show();
                                                }

                                            } else {
                                                navigateToEditProfile("Add your Paypal Id in the profile Page.");
                                            }
                                        } else {
                                            paymentRequestWithCryptoAndPayoneer(isWithdrawMethodSelected, selectedText);
                                        }

                                    }

                                }
                            } else {
                                binding.etAmount.setError(getString(R.string.amount_greater_than) + " " + minValue + " " + getString(R.string.nd_less_than) + " " + maxValue);
                            }

                        }
                    }
                } else showAlertDialog(getString(R.string.you_dont_have_any_gifts), true);

            }
        });
    }

    private void paymentRequestWithCryptoAndPayoneer(boolean isWithdrawMethodSelected, String selectedText) {
        if (selectedText.equalsIgnoreCase(getString(R.string.binance))) {
            selectedText = "crypto";
            boolean binanceAddressIsNotNull = (GetSet.getBinance_address()) != null && !(GetSet.getBinance_address()).equals("");
            if (binanceAddressIsNotNull) {
                requestForWithdrawal(isWithdrawMethodSelected, "pay", selectedText);
            } else {
                navigateToEditProfile("Add your IBAN Number in the profile Page.");
            }
        } else if (selectedText.equalsIgnoreCase(getString(R.string.payoneer))) {
            selectedText = "payoneer";
            boolean IBANIsNotNull = (GetSet.getIban_no()) != null && !(GetSet.getIban_no()).equals("");
            if (IBANIsNotNull) {
                requestForWithdrawal(isWithdrawMethodSelected, "pay", selectedText);
            } else {
                navigateToEditProfile("Add your Binance Address in the profile page");
            }
        }
    }

    private void navigateToEditProfile(String message) {
        App.makeToast(message);
        Intent profileIntent = new Intent(this, EditProfileActivity.class);
        profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
        startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
        Objects.requireNonNull(this).overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }

    private void requestForWithdrawal(boolean isWithdrawMethodSelected, String pay, String selectedText) {
        if (isWithdrawMethodSelected) {
            showConfirmDialog(pay, "", "", selectedText);
        } else {
            Toast.makeText(ConvertGiftActivity.this, "Select an withdraw payment method!", Toast.LENGTH_SHORT).show();
        }
    }

    private AlertDialog dialog;

    private void confirmDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent profileIntent = new Intent(ConvertGiftActivity.this, EditProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                dialog.cancel();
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
            typeface = ResourcesCompat.getFont(ConvertGiftActivity.this, R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);
    }

    //
    private void confirmDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ConvertGiftActivity.this, com.google.android.material.R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.convert_gifts_to_money_desc));
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
//                convertGems(dialog);
               /* String payPalId = (String) o;
                updatePayment(payPalId);*/
//                updatePayment(dialog);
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

    private void updatePayments(DialogInterface dialog) {
        if (NetworkReceiver.isConnected()) {

            String pay = SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());

            ConvertGiftRequest request = new ConvertGiftRequest();
            request.setGemsRequested(GetSet.getGiftCoversionEarnings());
            request.setUserId(GetSet.getUserId());
            request.setUserName(GetSet.getUserName());
            request.setPayPalId(pay);

            Log.i(TAG, "updatePaymentconver: " + request);
            Log.i(TAG, "updatePaymentconvert: " + profileResponse.getMoneyPriceValue() + GetSet.getUserId() + GetSet.getUserName() + GetSet.getPaypal_id());

            Timber.d("updatePayments: params %s", new Gson().toJson(request));

            Call<ConvertGiftResponse> call = apiInterface.convertToMoney(request);
            call.enqueue(new Callback<ConvertGiftResponse>() {
                @Override
                public void onResponse(Call<ConvertGiftResponse> call, Response<ConvertGiftResponse> response) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        Log.i(TAG, "updatePaymentconvertonResponse: " + response);
                        Toast.makeText(ConvertGiftActivity.this, "Waiting for Admin Approval...Money Will be transfer to your Account.", Toast.LENGTH_SHORT).show();
                        Log.e("Successful: ", "Waiting for Admin Approval...Money Will be transfer to your Account.");
                        finish();
                    } else {
                        App.makeToast(getString(R.string.not_enough_gems));
                        /*dialogPayPal.hideLoading();
                        dialogPayPal.dismissAllowingStateLoss();*/
                        finish();
                    }
                }

                @Override
                public void onFailure(Call<ConvertGiftResponse> call, Throwable t) {
                    t.printStackTrace();
                    Log.i(TAG, "updatePaymentconvertonFailure: " + t.getMessage());
                }
            });

        } else {
            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    private void showConfirmDialog(String paypalID, String exchangeAmount, String exchangeCoin, String withdrawMethod) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ConvertGiftActivity.this);
        if (paypalID.equals(""))
            builder.setMessage(getString(R.string.convert_gifts_to_gems_desc));
        else builder.setMessage(getString(R.string.convert_gifts_to_gems_desc_2));
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (AdminData.withDrawl.equalsIgnoreCase("manual")) {
                    convertGems(dialog, paypalID, exchangeAmount, exchangeCoin, withdrawMethod);
                } else {
                    if (binding.btnCash.isChecked()) {
                        navigateToPaypalPayout();
                    } else {
                        convertGems(dialog, paypalID, exchangeAmount, exchangeCoin, withdrawMethod);
                    }
                }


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
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);
    }

    private void navigateToPaypalPayout() {
        if (AdminData.paypalConnectUrl != null && AdminData.paypalConnectUrl.length() > 0) {
            startActivityForResult(new Intent(this, PayoutActivity.class).putExtra(Constants.TAG_URL, AdminData.paypalConnectUrl), PAYOUT_REQUEST_CODE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PAYOUT_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                binding.progressBar.setVisibility(View.VISIBLE);
                String json = data.getStringExtra("json"); // Replace "key_name" with the same key you used in the next activity
                // Use the result data here as needed


                if (json != null && json.length() > 0) {
                    json = json.replace("\\\"", "'");
                    try {
//                        JSONObject jsonObject = new JSONObject(json.substring(json.indexOf("{"), json.lastIndexOf("}") + 1));
                        JSONObject jsonObject = new JSONObject(json.substring(json.indexOf("{"), json.lastIndexOf("}") + 1));
                        if (jsonObject != null) {
                            if (jsonObject.getString("status").equals("true") && jsonObject.getBoolean("email_verified") == true) {
                                verifyPaypal(GetSet.getUserId(), jsonObject.getString("email"));
                            } else {
                                binding.progressBar.setVisibility(View.GONE);
                                Toast.makeText(ConvertGiftActivity.this, getString(R.string.storage_error), Toast.LENGTH_LONG).show();

                            }
                        }
                    } catch (JSONException e) {
                        binding.progressBar.setVisibility(View.GONE);
                        throw new RuntimeException(e);
                    }
                }

            } else {
                // Handle the case where the result is not OK or no data is returned
            }
        }
    }

    private void verifyPaypal(String user_id, String paypal) {
        Call<CommonResponse> call = apiInterface.payPalVerification(user_id, paypal);
        call.enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {

                dialog.cancel();

                if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                    convertGems(dialog, paypal, "", "", "");
                    //Toast.makeText(ConvertGiftActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();

                } else {

                    dialog.dismiss();
                    Toast.makeText(ConvertGiftActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CommonResponse> call, Throwable t) {
                Timber.d("onFailure: %s", t.getMessage());
                dialog.cancel();
            }
        });
    }

    private void convertGems(DialogInterface dialog, String paypal, String exchangeAmount, String exchangeCoin, String withdrawMethod) {
        binding.progressBar.setVisibility(View.VISIBLE);
        ConvertGiftRequest request = new ConvertGiftRequest();
        request.setUserId(GetSet.getUserId());
        request.setGame("");
        request.setPayment_method(withdrawMethod.toLowerCase());
        request.setType(binding.btnGems.isChecked() ? Constants.TAG_GEMS : Constants.TAG_CASH);
        request.setDevice_id(App.getDeviceId(this));

        if (binding.btnCash.isChecked()) {
            switch (withdrawMethod) {
                case "crypto":
                    request.setPayPalId(GetSet.getBinance_address());
                    break;
                case "payoneer":
                    request.setPayPalId(GetSet.getIban_no());
                    break;
                default:
                    request.setPayPalId(paypal.equalsIgnoreCase("pay") ? "null" : paypal);
                    break;
            }
            request.setAmount(Double.parseDouble(binding.etAmount.getText().toString()));
        } else {
            request.setExchange_amount(exchangeAmount);
            request.setExchange_coin(exchangeCoin);
        }

        try {
            request.setTime_zone(TimeZone.getDefault().getID());
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e("Checking","Enters into withdraw api function2"+new Gson().toJson(request));

        Call<ConvertGiftResponse> call = apiInterface.convertGifts(request);
        call.enqueue(new Callback<ConvertGiftResponse>() {
            @Override
            public void onResponse(Call<ConvertGiftResponse> call, Response<ConvertGiftResponse> response) {

                dialog.cancel();

//                Timber.d("convertGems: response status %s", response.body().getStatus());
                //    Timber.d("convertGems: response message %s", response.body().getMessage());

                if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                    if (binding.btnGems.isChecked()) {
                        GetSet.setGems(response.body().getTotalGems());
                        SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                        getGems();
                        showAlertDialog(getString(R.string.gems_purchase_response), true);
                    } else if (binding.btnCash.isChecked()) {
                        GetSet.setGems(Float.valueOf(0));
                        SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                        showAlertDialog(getString(R.string.request_sent_successfully), true);
//                        showAlertDialog(response.message());
                    }
                } else {
                    binding.progressBar.setVisibility(View.GONE);

                    dialog.dismiss();
                    Toast.makeText(ConvertGiftActivity.this, getString(R.string.recent_logged_in_device_only_allowed_for_coin_exchange), Toast.LENGTH_LONG).show();

                }
            }

            @Override
            public void onFailure(Call<ConvertGiftResponse> call, Throwable t) {
                Timber.d("onFailure: %s", t.getMessage());
                dialog.cancel();
            }
        });
    }

    private void showAlertDialog(String message, boolean finishActivity) {
        alertDialog = new DialogCreditGems();
        alertDialog.setContext(ConvertGiftActivity.this);
        alertDialog.setCancelable(false);
        alertDialog.setMessage(message);
        alertDialog.setCallBack(new OnOkCancelClickListener() {
            @Override
            public void onOkClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
                if (finishActivity) {
                    finish();
                }
            }

            @Override
            public void onCancelClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
                if (finishActivity) {
                    finish();
                }
            }
        });
        binding.progressBar.setVisibility(View.GONE);
        alertDialog.show(getSupportFragmentManager(), TAG);
    }

    private void getProfile() {

        // if (isConnected && GetSet.isIsLogged()) {

        if (NetworkReceiver.isConnected()) {

            if (GetSet.getUserId() != null && apiInterface != null) {
                ProfileRequest request = new ProfileRequest();
                request.setUserId(GetSet.getUserId());
                request.setProfileId(GetSet.getUserId());
                if (LocaleManager.isRTL()) {
                    request.setLang("ar");
                } else {
                    request.setLang("en");
                }
                Log.d(TAG, "getProfile_Params: " + new Gson().toJson(request));
                Call<ProfileResponse> call = apiInterface.getProfile(request);
                call.enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
//                      swipeRefreshLayout.setRefreshing(false);

                        try {
                            ProfileResponse profile = response.body();
                            if (profile != null && profile.getStatus() != null && profile.getStatus().equals(Constants.TAG_TRUE)) {

                                Timber.d("onResponse: %s", App.getGsonPrettyInstance().toJson(response.body()));

                                binding.progressBar.setVisibility(View.GONE);
                                profileResponse = profile;
                                GetSet.setUserId(profile.getUserId());
                                /*GetSet.setLoginId(profile.getLoginId());*/
                                GetSet.setName(profile.getName());
                                GetSet.setUserName(profile.getUserName());
                                GetSet.setDob(profile.getDob());
                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setGender(profile.getGender());
                                GetSet.setUserImage(profile.getUserImage());
                                /*GetSet.setLocation(profile.getLocation());*/
                                GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                                GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                                GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0L);
                                GetSet.setGems(profile.getAvailableGems() != null ? Float.valueOf(profile.getAvailableGems()) : 0F);
                                GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(String.valueOf(profile.getVideosCount())) : 0L);
                                /*GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0L);*/
                                GetSet.setPremiumMember(profile.getPremiumMember());
                                GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                                /*GetSet.setPrivacyAge(profile.getPrivacyAge());*/
                                GetSet.setPrivacyContactMe(String.valueOf(profile.getUserCanMessage()));
                                /*GetSet.setShowNotification(profile.getShowNotification());*/
                                GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                                GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                                GetSet.setGiftEarnings(String.format("%.0f", profile.getGiftEarnings()));
                                GetSet.setAvailableGems(String.valueOf(profile.getAvailableGems()));
                                GetSet.setReferalLink(profile.getReferalLink());
                                GetSet.setCreatedAt(profile.getCreatedAt());
                                GetSet.setBio(profile.getBio());
                                GetSet.setBioLink(profile.getBioLink());
                                GetSet.setSnapchatId(profile.getSnapchatLink());
                                GetSet.setCurrencySymbol(profile.getMoneyCurrencySymbol());
                                GetSet.setLikes(profile.getLikes());

                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setPostCommand(profile.getCommentPrivacy());
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                                GetSet.setSendMessage(profile.getMessagePrivacy());

                                GetSet.setPaypal_id(profile.getPaypalId());
                                GetSet.setDebitedAmountFor24Hour(profile.getDebited_amount_for_24hr());
                                GetSet.setMaximumWithDrawlAmountFor24Hour(profile.getMaximum_withdraw_amount_per_24hr());
                                GetSet.setEmail(profile.getAcct_mailid());
                                GetSet.setCoinPurchaseCount(profile.getCoin_purchase_count());

                                GetSet.setInstaId(profile.getInsta_id());
                                GetSet.setFacebookId(profile.getFacebook_id());
                                GetSet.setIdDocumentFilename(profile.getIdDocumentFilename());
                                GetSet.setIsProfileVerified(profile.isProfileVerified());
                                GetSet.setVerified_user(profile.getVerified_user());
                                GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                                GetSet.setLevel(profile.getLevel());
                                GetSet.setLast_gifted_date(profile.getLast_gifted_date());
                                GetSet.setIsPhoneVerified(profile.isPhoneVerified());
                                GetSet.setIsEmailVerified(profile.isEmailVerified());
                                GetSet.setIsPhotoVerified(profile.isPhotoVerified());
                                GetSet.setIsIDVerified(profile.isIDVerified());
                                GetSet.setPhoneNumber(profile.getPhoneNumber());

                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                                SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                                SharedPref.putString(SharedPref.NAME, GetSet.getName());
                                SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                                /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                                SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                                SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                                SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                                SharedPref.putLong(SharedPref.VIDEOS_HISTORY, GetSet.getVideosHistory());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                                SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                                SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                                SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                                SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                                SharedPref.putBoolean(SharedPref.INTEREST_NOTIFICATION, GetSet.getInterestNotification());
                                SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings());
                                SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink());
                                SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt());

                                SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                                SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());
                                SharedPref.putBoolean("hide_my_rank", profile.isHide_my_ranking().equals("true"));
                                maxValueForCoins = Double.parseDouble(profileResponse.getCoin_count_for_exchange());
                                maxValueForMoney = profileResponse.getMoneyPriceValue() - Double.parseDouble(profile.getPk_remaining_gift_earnings());

//                            if (maxValue > 1000)
//                                maxValue = 1000f;

                                double maxWithDrawl = Double.parseDouble(profile.getMaximum_withdraw_amount_per_24hr());

                                double remainingBalance = maxWithDrawl - profileResponse.getDebited_amount_for_24hr();

                                if (maxValueForMoney > remainingBalance) {
                                    maxValueForMoney = remainingBalance;
                                }

                                if (Double.parseDouble(profile.getPk_remaining_gift_earnings()) > 0) {
                                    binding.txtPkWinningAmount.setVisibility(View.VISIBLE);
                                    binding.txtPkWinningAmount.setText(getString(R.string.recent_pk_amount) + " " + profileResponse.getMoneyCurrencySymbol() + profile.getPk_remaining_gift_earnings());
                                } else {
                                    binding.txtPkWinningAmount.setVisibility(View.GONE);
                                }

                                loadAd();
                                getGems();

                                //new feature
//                                 && profile.getWithdraw_condition().equals("true")
                                if (binding.btnCash.isChecked()) {
//                                    ticklay.setVisibility(View.VISIBLE);
                                    binding.withdrawMethod.setVisibility(View.VISIBLE);
                                } else {
//                                    ticklay.setVisibility(View.GONE);
                                    binding.withdrawMethod.setVisibility(View.GONE);
                                }
//                                withdrawMethod.setVisibility(View.VISIBLE);
//                                title1.setText(profile.getStream_days_money_withdrawal());
                                binding.title2.setText(profile.getStream_duration_money_withdrawal());
//                                title3.setText(profile.getDaily_pk_challenges_money_withdrawal());
                                binding.title4.setText(profile.getPk_challenges_money_withdrawal());
                                binding.title5.setText(profile.getMinimum_withdraw_limit());
                               /* if (profile.getIs_stream_days_meet_in_cond().equals("true")){
                                    title1.setCompoundDrawablesWithIntrinsicBounds(R.drawable.accept, 0, 0, 0);
                                }else {
                                    title1.setCompoundDrawablesWithIntrinsicBounds(R.drawable.decline, 0, 0, 0);
                                }
*/
                               /* if (profile.getIs_stream_duration_meet_in_cond().equals("true")){
                                    title2.setCompoundDrawablesWithIntrinsicBounds(R.drawable.accept, 0, 0, 0);
                                }else {
                                    title2.setCompoundDrawablesWithIntrinsicBounds(R.drawable.decline, 0, 0, 0);
                                }

                                if (profile.getIs_pk_challenge_meet_in_cond().equals("true")){
                                    title4.setCompoundDrawablesWithIntrinsicBounds(R.drawable.accept, 0, 0, 0);
                                }else {
                                    title4.setCompoundDrawablesWithIntrinsicBounds(R.drawable.decline, 0, 0, 0);
                                }*/

                             /*  //change it 1
                                if (profile.getIs_stream_days_meet_in_cond().equals("true") && profile.getIs_stream_duration_meet_in_cond().equals("true")
                                                         && profile.getIs_pk_challenge_meet_in_cond().equals("true")){
                                    title3.setCompoundDrawablesWithIntrinsicBounds(R.drawable.accept, 0, 0, 0);
                                }else {
                                    title3.setCompoundDrawablesWithIntrinsicBounds(R.drawable.acceptnew, 0, 0, 0);
                                }*/

                                //change it 2
                                /*if (profile.getIs_stream_duration_meet_in_cond().equals("true")
                                        && profile.getIs_pk_challenge_meet_in_cond().equals("true")){
                                    title5.setCompoundDrawablesWithIntrinsicBounds(R.drawable.accept, 0, 0, 0);
                                }else {
                                    title5.setCompoundDrawablesWithIntrinsicBounds(R.drawable.acceptnew, 0, 0, 0);
                                }*/

                            }
                        } catch (NullPointerException e) {
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onFailure(Call<ProfileResponse> call, Throwable t) {
//                        swipeRefreshLayout.setRefreshing(false);
                        call.cancel();
                    }
                });
            }
        } else {
            binding.nullLay.nullLay.setVisibility(View.VISIBLE);
            binding.nullText.setText(getString(R.string.no_internet_connection));
            binding.progressBar.setVisibility(View.GONE);
        }
    }

    private void getCoins(String type, String coins, String amount, String from) {

        // if (isConnected && GetSet.isIsLogged()) {
        Log.e(TAG, "getCoins: ::::::::::::::" + from + "::::" + type + "::::" + coins + "::::" + amount);
        if (NetworkReceiver.isConnected()) {

            Call<CoinExchange> call = apiInterface.coinExchange(GetSet.getUserId(), type, coins, amount,"");
            call.enqueue(new Callback<CoinExchange>() {
                @Override
                public void onResponse(Call<CoinExchange> call, Response<CoinExchange> response) {
                    if (response.body() != null
                            &&
                            response.body().getStatus() != null
                            &&
                            response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        Log.e(TAG, "getCoins: ::::::::::::::1");
                        CoinExchange coinExchange = response.body();
                        if (type != null && type.length() > 0) {
                            Log.e(TAG, "getCoins: ::::::::::::::2");
                            if (coinExchange != null) {
                                Log.e(TAG, "getCoins: ::::::::::::::3");
                                binding.etCoins.setText(coinExchange.getCoinCount());
                                binding.etAmountCoin.setText(coinExchange.getAmount());
                                binding.etCoins.setSelection(binding.etCoins.getText().length());
                                binding.etAmountCoin.setSelection(binding.etAmountCoin.getText().length());
                            }
                        } else {
                            Log.e(TAG, "getCoins: ::::::::::::::4");
                            if (coinExchange != null) {
                                Log.e(TAG, "getCoins: ::::::::::::::5");
                                exchangeList = coinExchange.getExchangesList();
                                coinsExchangeAdapter.setItems(exchangeList);
                            }
                        }

                    } else {
                        Log.e(TAG, "getCoins: ::::::::::::::6");
                    }
                }

                @Override
                public void onFailure(Call<CoinExchange> call, Throwable t) {
                    t.printStackTrace();
                    Log.i(TAG, "updatePaymentconvertonFailure: " + t.getMessage());
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onCoinExchangeClick(ExchangesList currentExchangeListItem) {
        if (currentExchangeListItem.isSelected()) {
            currentExchangeListItem.setSelected(false);
            binding.etAmountCoin.setText("");
            binding.etCoins.setText("");
        } else {
            for (ExchangesList exchangesListItem : exchangeList) {
                exchangesListItem.setSelected(false);
            }
            currentExchangeListItem.setSelected(true);

            binding.etAmountCoin.setText(currentExchangeListItem.getAmount());
            binding.etCoins.setText(String.valueOf(currentExchangeListItem.getCoinCount()));
            binding.etCoins.setSelection(binding.etCoins.getText().length());
            binding.etAmountCoin.setSelection(binding.etAmountCoin.getText().length());
        }

        coinsExchangeAdapter.setItems(exchangeList);

    }
}