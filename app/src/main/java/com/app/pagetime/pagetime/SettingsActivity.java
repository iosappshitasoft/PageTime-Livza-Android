package com.app.pagetime.pagetime;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.res.ResourcesCompat;
import androidx.preference.PreferenceManager;


import com.app.pagetime.helper.ThemeHelper;
import com.app.pagetime.utils.Constants;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.rating.AppRate;
import com.app.pagetime.helper.rating.OnClickButtonListener;
import com.app.pagetime.helper.rating.StoreType;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.SharedPref;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.HashMap;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends BaseFragmentActivity {

    private static final String TAG = SettingsActivity.class.getSimpleName();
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
    @BindView(R.id.settingsLay)
    LinearLayout settingsLay;
    @BindView(R.id.privacyLay)
    LinearLayout privacyLay;
    @BindView(R.id.inviteLay)
    LinearLayout inviteLay;
    @BindView(R.id.helpLay)
    LinearLayout helpLay;
    @BindView(R.id.qrGenLay)
    LinearLayout qrGenLay;
    @BindView(R.id.blockLay)
    LinearLayout blockLay;
    @BindView(R.id.languageLay)
    LinearLayout languageLay;
    @BindView(R.id.logoutLay)
    LinearLayout logoutLay;
    @BindView(R.id.adView)
    AdView adView;
    @BindView(R.id.ratingLay)
    LinearLayout ratingLay;
    @BindView(R.id.delete_lay)
    LinearLayout delete_lay;

    // for dark theme addon
    @BindView(R.id.themeLay)
    LinearLayout themeLay;

    private ApiInterface apiInterface;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        ButterKnife.bind(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        initView();
        Log.i(TAG, "onCreate: " + getString(R.string.general_settings));


    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);

        txtTitle.setText(getString(R.string.settings));
        loadAd();

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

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


    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(this, findViewById(R.id.parentLay), NetworkReceiver.isConnected());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
    }

    @OnClick({R.id.btnBack, R.id.settingsLay, R.id.privacyLay, R.id.inviteLay, R.id.helpLay,
            R.id.logoutLay, R.id.languageLay,R.id.delete_lay, R.id.qrGenLay, R.id.blockLay, R.id.ratingLay,R.id.themeLay})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnBack:
                onBackPressed();
                break;
            case R.id.settingsLay:
                Intent settings = new Intent(getApplicationContext(), GeneralSettingsActivity.class);
                settings.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(settings);
                break;
            case R.id.privacyLay:
                Intent privacy = new Intent(getApplicationContext(), TermsActivity.class);
                privacy.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(privacy);
                break;
            case R.id.inviteLay:
                Intent invite = new Intent(getApplicationContext(), EarnGemsActivity.class);
                invite.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(invite);
                break;
            case R.id.helpLay:
                Intent help = new Intent(getApplicationContext(), HelpActivity.class);
                help.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(help);
                break;
            case R.id.qrGenLay: {
                Intent intent = new Intent(getApplicationContext(), QRCodeGenerateActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
            break;
            case R.id.blockLay: {
                Intent intent = new Intent(getApplicationContext(), BlockedUsersActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
            break;
            case R.id.languageLay:
                Intent Language = new Intent(getApplicationContext(), LanguageActivity.class);
//                Language.putExtra(Constants.TAG_FROM, "Setting");
                Language.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(Language);
                break;
            case R.id.logoutLay:
                openLogoutDialog();
                break;
            case R.id.delete_lay:
                opendeleteDialog();
                break;
            case R.id.ratingLay:
                App.preventMultipleClick(ratingLay);
                AppRate.with(SettingsActivity.this)
                        .setStoreType(StoreType.GOOGLEPLAY) //default is Google, other option is Amazon
                        .setInstallDays(3) // default 10, 0 means install day.
                        .setLaunchTimes(10) // default 10 times.
                        .setRemindInterval(2) // default 1 day.
                        .setShowLaterButton(false) // default true.
                        .setDebug(false) // default false.
                        .setCancelable(false) // default false.
                        .setOnClickButtonListener(new OnClickButtonListener() { // callback listener.
                            @Override
                            public void onClickButton(int which) {

                            }
                        })
                        .setTitle(R.string.rate_dialog_title)
                        .setMessage(R.string.rate_dialog_message)
                        .setTextLater(R.string.rate_dialog_cancel)
                        .setTextNever(R.string.rate_dialog_no)
                        .setTextRateNow(R.string.rate_dialog_ok)
                        .monitor();

                AppRate.showRateDialogIfMeetsConditions(this);
                break;

                // for dark theme addon
            case R.id.themeLay:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
                    showThemeDialog();
                }else {
                    themeDialog();
                }
                break;
        }
    }

    private void openLogoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(SettingsActivity.this,R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.really_want_logout));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                removeDeviceID(Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID));
            }
        });
        builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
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

    private void removeDeviceID(String deviceId) {
        Call<HashMap<String, String>> call = apiInterface.pushSignOut(deviceId);
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                overridePendingTransition(0, 0);
                GetSet.reset();
                SharedPref.clearAll();
                DBHelper.getInstance(SettingsActivity.this).clearDB();
                AppWebSocket.getInstance(SettingsActivity.this).disconnect();
                Intent logout = new Intent(getApplicationContext(), LoginActivity.class);
                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(logout);
                finish();
                App.makeToast(getString(R.string.logged_out_successfully));
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

            }
        });
    }


    private void showThemeDialog(){
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(SettingsActivity.this,R.style.AlertDialog_AppCompat_Builder);
        alertDialog.setTitle("Choose Theme");
        String[] items = {"Light","Dark","System default"};
        SharedPreferences themePref = PreferenceManager.getDefaultSharedPreferences(this);
        String theme = themePref.getString("themePref", ThemeHelper.DEFAULT_MODE);
        int checkedItem = 0;
        if (theme.equals(ThemeHelper.LIGHT_MODE)){
            checkedItem = 0;
        } else if (theme.equals(ThemeHelper.DARK_MODE)){
            checkedItem = 1;
        } else {
            checkedItem = 2;
        }
        SharedPreferences.Editor prefEditor = themePref.edit();
        alertDialog.setSingleChoiceItems(items, checkedItem, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which){
                    case 0:
                        prefEditor.putString("themePref", ThemeHelper.LIGHT_MODE);
                        prefEditor.commit();
                        ThemeHelper.applyTheme(ThemeHelper.LIGHT_MODE);
                        break;
                    case 1:
                        prefEditor.putString("themePref", ThemeHelper.DARK_MODE);
                        prefEditor.commit();
                        ThemeHelper.applyTheme(ThemeHelper.DARK_MODE);
                        break;
                    case 2:
                        prefEditor.putString("themePref", ThemeHelper.DEFAULT_MODE);
                        prefEditor.commit();
                        ThemeHelper.applyTheme(ThemeHelper.DEFAULT_MODE);
                        break;
                }
            }
        });
        AlertDialog alert = alertDialog.create();
        alert.setCanceledOnTouchOutside(true);
        alert.show();
    }

    private void themeDialog(){

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(SettingsActivity.this,R.style.AlertDialog_AppCompat_Builder);
        alertDialog.setTitle("Choose Theme");
        String[] items = {"Light","Dark"};
        SharedPreferences themePref = PreferenceManager.getDefaultSharedPreferences(this);
        String theme = themePref.getString("themePref", ThemeHelper.DEFAULT_MODE);
        int checkedItem = 0;
        if (theme.equals(ThemeHelper.LIGHT_MODE)){
            checkedItem = 0;
        } else if (theme.equals(ThemeHelper.DARK_MODE)){
            checkedItem = 1;
        }
        SharedPreferences.Editor prefEditor = themePref.edit();
        alertDialog.setSingleChoiceItems(items, checkedItem, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which){
                    case 0:
                        prefEditor.putString("themePref", ThemeHelper.LIGHT_MODE);
                        prefEditor.commit();
                        ThemeHelper.applyTheme(ThemeHelper.LIGHT_MODE);
                        break;
                    case 1:
                        prefEditor.putString("themePref", ThemeHelper.DARK_MODE);
                        prefEditor.commit();
                        ThemeHelper.applyTheme(ThemeHelper.DARK_MODE);
                        break;
                }
            }
        });
        AlertDialog alert = alertDialog.create();
        alert.setCanceledOnTouchOutside(true);
        alert.show();
    }

    private void deleteAccount() {
        Call<HashMap<String, String>> call = apiInterface.deleteAccount(GetSet.getUserId());
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                HashMap<String, String> Response = response.body();
                if (response.isSuccessful()) {
                    if (Response.get(Constants.TAG_STATUS).equals("deleted")) {
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(SettingsActivity.this).clearDB();
                        AppWebSocket.getInstance(SettingsActivity.this).disconnect();
                        Intent logout = new Intent(getApplicationContext(), LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        finish();
                        Toast.makeText(SettingsActivity.this, "This Account is deleted", Toast.LENGTH_SHORT).show();
                    }
                }
                overridePendingTransition(0, 0);
                GetSet.reset();
                SharedPref.clearAll();
                DBHelper.getInstance(SettingsActivity.this).clearDB();
                AppWebSocket.getInstance(SettingsActivity.this).disconnect();
                Intent logout = new Intent(getApplicationContext(), LoginActivity.class);
                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(logout);
                finish();
                Toast.makeText(SettingsActivity.this, "Account Deleted Successfully", Toast.LENGTH_SHORT).show();

            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

            }
        });
    }

    private void opendeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(SettingsActivity.this,R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.really_want_delete_acc));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteAccount();
                dialog.cancel();
            }
        });

        builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.colorPrimary));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.colorPrimary));

        dialog.setCancelable(false);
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
}
