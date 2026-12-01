package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.cashgate.chobi.Zego.EndLiveSummaryActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.LeaderBoardActivity;
import com.cashgate.chobi.chobi.purchase.AddPayoutMethodActivity;
import com.cashgate.chobi.chobi.purchase.RewardsGameActivity;
import com.cashgate.chobi.chobi.purchase.WalletActivity;
import com.cashgate.chobi.chobi.purchase.WalletGameActivity;
import com.cashgate.chobi.chobi.purchase.WalletPkRewardActivity;
import com.cashgate.chobi.chobi.purchase.WithdrawalActivity;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.BannerAdUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.InfoUtils;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.gms.ads.AdView;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.chobi.profile.FavouritesActivity;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("NonConstantResourceId")
public class SettingsActivity extends BaseFragmentActivity {

    private static final String TAG = SettingsActivity.class.getSimpleName();

    DialogCreditGems alertDialog;
    ImageView btnBack;
    LinearLayout settingsLay;
    LinearLayout leaderLay;
    LinearLayout interestLay;
    LinearLayout privacyLay;
    LinearLayout inviteLay;
    LinearLayout helpLay;
    LinearLayout giftsLay;
    LinearLayout gameCoinsLay , pkrewardLay;
    LinearLayout PaymentdetailsLay;
    LinearLayout coinsLay;
    LinearLayout crown_entrance;
    LinearLayout purchased_premium;
    LinearLayout settingMainLay;
    /*
     * @BindView(R.id.blockLay)
     * LinearLayout blockLay;
     */
    LinearLayout languageLay, premiumColorLay;
    LinearLayout bookmarkLay, historyLay;
    LinearLayout logoutLay, del_accLay;
    AdView adView;
    /*
     * @BindView(R.id.ratingLay)
     * LinearLayout ratingLay;
     */
    private ApiInterface apiInterface;
    private DialogInterest interestDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        changesStatusBarColor(true);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        findViews();
        initView();
    }

    private void findViews() {
        btnBack = findViewById(R.id.btnBack);
        settingsLay = findViewById(R.id.settingsLay);
        leaderLay = findViewById(R.id.leaderLay);
        interestLay = findViewById(R.id.interestLay);
        privacyLay = findViewById(R.id.privacyLay);
        inviteLay = findViewById(R.id.inviteLay);
        helpLay = findViewById(R.id.helpLay);
        bookmarkLay = findViewById(R.id.bookmarkLay);
        historyLay = findViewById(R.id.historyLay);
        settingMainLay = findViewById(R.id.settingMainLay);
        languageLay = findViewById(R.id.languageLay);
        premiumColorLay = findViewById(R.id.premiumColorLay);
        logoutLay = findViewById(R.id.logoutLay);
        del_accLay = findViewById(R.id.del_accLay);
        adView = findViewById(R.id.adView);
        giftsLay = findViewById(R.id.giftsLay);
        gameCoinsLay = findViewById(R.id.gameCoinsLay);
        pkrewardLay = findViewById(R.id.pkrewardLay);
        coinsLay = findViewById(R.id.coinsLay);
        crown_entrance = findViewById(R.id.crown_entrance);
        purchased_premium = findViewById(R.id.purchased_premium);
        PaymentdetailsLay = findViewById(R.id.payment_details_Lay);

        if (GetSet.getLevel() >= 60) {
            premiumColorLay.setVisibility(View.GONE);
        } else {
            premiumColorLay.setVisibility(View.GONE);
        }

        gameCoinsLay.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            Intent giftIntent = new Intent(this, WalletGameActivity.class);
            giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(giftIntent);
        });

        pkrewardLay.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            Intent giftIntent = new Intent(this, WalletPkRewardActivity.class);
            giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(giftIntent);
        });

        PaymentdetailsLay.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            Intent giftIntent = new Intent(this, AddPayoutMethodActivity.class);
            giftIntent.putExtra("from", "Paymentdetails");
            giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(giftIntent);
        });

        giftsLay.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            // if (AdminData.is_wallet.equalsIgnoreCase("0")) { //todo adminpanel
            /*
             * if (Double.parseDouble(Util.formatArToNumber(GetSet.getGiftEarnings())) == 0)
             * {
             * if (alertDialog != null && alertDialog.isAdded()) {
             * return;
             * }
             * alertDialog = new DialogCreditGems();
             * alertDialog.setCallBack(new OnOkCancelClickListener() {
             * 
             * @Override
             * public void onOkClicked(Object o) {
             * alertDialog.dismissAllowingStateLoss();
             * }
             * 
             * @Override
             * public void onCancelClicked(Object o) {
             * 
             * }
             * });
             * alertDialog.setContext(this);
             * alertDialog.setMessage(getString(R.string.you_dont_have_any_gifts));
             * alertDialog.show(getSupportFragmentManager(), TAG);
             * } else {
             */
            Intent giftIntent = new Intent(this, WalletActivity.class);
            giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(giftIntent);
            // }
            // } else {
            // Toast.makeText(this, R.string.wallet_service_under_maintenance,
            // Toast.LENGTH_SHORT).show();
            // }

        });

        coinsLay.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Intent gemsIntent = new Intent(this, GemsStoreActivity.class);
            gemsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(gemsIntent);
        });

        crown_entrance.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Intent intent = new Intent(this, CrownEntranceActivity.class);
            startActivity(intent);
        });

        purchased_premium.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Intent intent = new Intent(this, PurchasedPremiumActivity.class);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> {
            App.preventMultipleClick(btnBack);
            onBackPressed();
        });
        settingsLay.setOnClickListener(v -> {
            App.preventMultipleClick(settingsLay);
            Intent settings = new Intent(getApplicationContext(), GeneralSettingsActivity.class);
            startActivity(settings);
        });
        interestLay.setOnClickListener(v -> {
            App.preventMultipleClick(interestLay);
            showInterestDialog();
        });
        privacyLay.setOnClickListener(v -> {
            App.preventMultipleClick(privacyLay);
            GetSet.setSendMessage(SharedPref.getString(SharedPref.SEND_MESSAGE, "Everyone"));
            GetSet.setPostCommand(SharedPref.getString(SharedPref.POST_COMMAND, "Everyone"));
            GetSet.setHide_my_rank(SharedPref.getBoolean("hide_my_rank", false));
            Intent privacy = new Intent(getApplicationContext(), AccountPrivacy.class);
            startActivity(privacy);
        });
        inviteLay.setOnClickListener(v -> {
            App.preventMultipleClick(inviteLay);
            Intent invite = new Intent(getApplicationContext(), EarnGemsActivity.class);
            startActivity(invite);
        });
        helpLay.setOnClickListener(v -> {
            App.preventMultipleClick(helpLay);
            Intent help = new Intent(getApplicationContext(), HelpActivity.class);
            startActivity(help);
        });

        languageLay.setOnClickListener(v -> {
            App.preventMultipleClick(languageLay);
            Intent Language = new Intent(getApplicationContext(), LanguageActivity.class);
            startActivity(Language);
        });

        premiumColorLay.setOnClickListener(v -> {
            App.preventMultipleClick(languageLay);
            Intent Language = new Intent(getApplicationContext(), ColorSelectionActivity.class);
            startActivity(Language);
        });

        historyLay.setOnClickListener(v -> {
            App.preventMultipleClick(bookmarkLay);
            Intent intent = new Intent(getApplicationContext(), TransactionHistoryActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });

        bookmarkLay.setOnClickListener(v -> {
            App.preventMultipleClick(bookmarkLay);
            Intent intent = new Intent(getApplicationContext(), FavouritesActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });

        logoutLay.setOnClickListener(v -> {

            App.preventMultipleClick(logoutLay);
            openLogoutDialog();
        });
        del_accLay.setOnClickListener(v -> {
            App.preventMultipleClick(logoutLay);
            opendeleteDialog();
            /*
             * case R.id.ratingLay:
             * App.preventMultipleClick(ratingLay);
             * AppRate.with(SettingsActivity.this)
             * .setStoreType(StoreType.GOOGLEPLAY) //default is Google, other option is
             * Amazon
             * .setInstallDays(3) // default 10, 0 means install day.
             * .setLaunchTimes(10) // default 10 times.
             * .setRemindInterval(2) // default 1 day.
             * .setShowLaterButton(false) // default true.
             * .setDebug(false) // default false.
             * .setCancelable(false) // default false.
             * .setOnClickButtonListener(new OnClickButtonListener() { // callback listener.
             * 
             * @Override
             * public void onClickButton(int which) {
             * 
             * }
             * })
             * .setTitle(R.string.rate_dialog_title)
             * .setMessage(R.string.rate_dialog_message)
             * .setTextLater(R.string.rate_dialog_cancel)
             * .setTextNever(R.string.rate_dialog_no)
             * .setTextRateNow(R.string.rate_dialog_ok)
             * .monitor();
             * 
             * AppRate.showRateDialogIfMeetsConditions(this);
             */
        });

        leaderLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, LeaderBoardActivity.class);
                startActivity(intent);
            }
        });
    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
        loadAd();
        TextView textView = findViewById(R.id.tvVersionName);
        textView.setText("App Version : " + InfoUtils.INSTANCE.getVersionName(this));
    }

    private void loadAd() {
        BannerAdUtils.loadBannerAd(this, (FrameLayout) findViewById(R.id.adLay));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
    }

    /*
     * private void setDisabledView(){
     * App.preventMultipleClick(logoutLay);
     * App.preventMultipleClick(btnBack);
     * App.preventMultipleClick(helpLay);
     * App.preventMultipleClick(settingsLay);
     * App.preventMultipleClick(privacyLay);
     * App.preventMultipleClick(inviteLay);
     * App.preventMultipleClick(languageLay);
     * }
     */

    private void showInterestDialog() {

        interestDialog = new DialogInterest();
        interestDialog.setFrom(Constants.TAG_PROFILE);
        interestDialog.setContext(SettingsActivity.this);

        interestDialog.setCallBack((o, trim) -> {
            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });
        interestDialog.setCancelable(false);
        interestDialog.show(getSupportFragmentManager(), TAG);
    }

    private void openLogoutDialog() {

        AlertBtmsheet.Companion.getInstance(
                this, getSupportFragmentManager(),
                "logout",
                "",
                new Function1<String, Unit>() {
                    @Override
                    public Unit invoke(String s) {
                        // Negative BtnClick
                        return null;
                    }
                }, new Function1<String, Unit>() {
                    @Override
                    public Unit invoke(String s) {
                        // positive Btn Click
                        removeDeviceID(Settings.Secure.getString(getApplicationContext().getContentResolver(),
                                Settings.Secure.ANDROID_ID));
                        return null;
                    }
                });

        /*
         * AlertDialog.Builder builder = new AlertDialog.Builder(SettingsActivity.this);
         * builder.setMessage(getString(R.string.really_want_logout));
         * builder.setPositiveButton(getString(R.string.okay), new
         * DialogInterface.OnClickListener() {
         * 
         * @Override
         * public void onClick(DialogInterface dialog, int which) {
         * dialog.cancel();
         * }
         * });
         * builder.setNegativeButton(getString(R.string.no), new
         * DialogInterface.OnClickListener() {
         * 
         * @Override
         * public void onClick(DialogInterface dialog, int which) {
         * dialog.cancel();
         * }
         * });
         * AlertDialog dialog = builder.create();
         * dialog.show();
         * Typeface typeface = null;
         * if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
         * typeface = getResources().getFont(R.font.font_regular);
         * } else {
         * typeface = ResourcesCompat.getFont(this, R.font.font_regular);
         * }
         * TextView textView = dialog.findViewById(android.R.id.message);
         * textView.setTypeface(typeface);
         * 
         * Button btn1 = dialog.findViewById(android.R.id.button1);
         * btn1.setTypeface(typeface);
         * 
         * Button btn2 = dialog.findViewById(android.R.id.button2);
         * btn2.setTypeface(typeface);
         */

    }

    // Delete Account

    private void opendeleteDialog() {

        AlertBtmsheet.Companion.getInstance(
                this, getSupportFragmentManager(),
                "delete Account",
                "",
                new Function1<String, Unit>() {
                    @Override
                    public Unit invoke(String s) {
                        // Negative BtnClick
                        return null;
                    }
                }, new Function1<String, Unit>() {
                    @Override
                    public Unit invoke(String s) {
                        // positive Btn Click
                        delete_account();
                        return null;
                    }
                });
        /*
         * AlertDialog.Builder builder = new AlertDialog.Builder(SettingsActivity.this);
         * builder.setMessage(getString(R.string.really_want_del_acc));
         * builder.setPositiveButton(getString(R.string.okay), new
         * DialogInterface.OnClickListener() {
         * 
         * @Override
         * public void onClick(DialogInterface dialog, int which) {
         * dialog.cancel();
         * delete_account();
         * }
         * });
         * builder.setNegativeButton(getString(R.string.no), new
         * DialogInterface.OnClickListener() {
         * 
         * @Override
         * public void onClick(DialogInterface dialog, int which) {
         * dialog.cancel();
         * }
         * });
         * AlertDialog dialog = builder.create();
         * dialog.show();
         * dialog.setCancelable(false);
         * Typeface typeface = null;
         * if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
         * typeface = getResources().getFont(R.font.font_regular);
         * } else {
         * typeface = ResourcesCompat.getFont(this, R.font.font_regular);
         * }
         * TextView textView = dialog.findViewById(android.R.id.message);
         * textView.setTypeface(typeface);
         * 
         * Button btn1 = dialog.findViewById(android.R.id.button1);
         * btn1.setTypeface(typeface);
         * 
         * Button btn2 = dialog.findViewById(android.R.id.button2);
         * btn2.setTypeface(typeface);
         */

    }

    public void delete_account() {
        ExecutorService mExecutorService = Executors.newSingleThreadExecutor();
        if (NetworkReceiver.isConnected()) {
            mExecutorService.execute(new Runnable() {
                public void run() {
                    ApiInterface apiInterface = ApiClient.INSTANCE.getClient(SettingsActivity.this)
                            .create(ApiInterface.class);
                    Call<HashMap<String, String>> call = apiInterface.delete_account(GetSet.getUserId());
                    call.enqueue(new Callback<HashMap<String, String>>() {
                        @Override
                        public void onResponse(Call<HashMap<String, String>> call,
                                Response<HashMap<String, String>> response) {
                            Log.i(TAG, "Account_delete: " + response);

                            overridePendingTransition(0, 0);
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(SettingsActivity.this).clearDB();
                            AppWebSocket.getInstance(SettingsActivity.this).disconnect();
                            Intent logout = new Intent(getApplicationContext(), MainActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                            finish();
                            App.makeToast(getString(R.string.delete_acc_successfully));
                        }

                        @Override
                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

                        }

                    });
                }
            });
        }
    }

    // logout
    private void removeDeviceID(String deviceId) {
        Call<HashMap<String, String>> call = apiInterface.pushSignOut(deviceId,
                (GetSet.getRefreshToken() != null) ? GetSet.getRefreshToken() : "");
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                overridePendingTransition(0, 0);
                GetSet.reset();
                SharedPref.clearAll();
                DBHelper.getInstance(SettingsActivity.this).clearDB();
                AppWebSocket.getInstance(SettingsActivity.this).disconnect();
                Intent logout = new Intent(getApplicationContext(), MainActivity.class);
                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK
                        | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(logout);
                finish();
                App.makeToast(getString(R.string.logged_out_successfully));
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (interestDialog != null && interestDialog.isAdded()) {
            interestDialog.dismiss();
        } else {
            super.onBackPressed();
        }
    }

    public void changesStatusBarColor(boolean bool) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            int tint = R.color.colorBlack;
            if (bool) {
                tint = R.color.surface_color;
            }
            window.setStatusBarColor(ContextCompat.getColor(this, tint)); // Set status bar color to 181A20
            // Remove the SYSTEM_UI_FLAG_LIGHT_STATUS_BAR flag to use light icons
            int flags = window.getDecorView().getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; // Clear the flag for light status bar icons
            window.getDecorView().setSystemUiVisibility(flags);

        }

    }
}
