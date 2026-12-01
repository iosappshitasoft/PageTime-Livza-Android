package com.app.pagetime.helper;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import com.app.pagetime.pagetime.SplashActivity;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;

import java.util.Locale;

import static android.content.Context.MODE_PRIVATE;

public class LocaleManager {

    private static final String LANG_PREF = "LangPref";

    public static Context setLocale(Context c) {
        return updateResources(c, getLanguageCode(c));
    }

    public static Context setNewLocale(Context c, String languageCode, String languageName) {
        saveLanguagePref(c, languageCode, languageName);
        return updateResources(c, languageCode);
    }

    public static String getLanguageCode(Context c) {
        SharedPreferences pref = c.getSharedPreferences(LANG_PREF, MODE_PRIVATE);
        String code = pref.getString(Constants.TAG_LANGUAGE_CODE, null);
        if (code == null || code.isEmpty()) {
            SharedPref.initPref(c);
            code = SharedPref.getString(Constants.TAG_LANGUAGE_CODE, Constants.DEFAULT_LANGUAGE_CODE);
        }
        return code;
    }

    public static String getLanguageName(Context c) {
        SharedPreferences pref = c.getSharedPreferences(LANG_PREF, MODE_PRIVATE);
        String name = pref.getString(Constants.TAG_LANGUAGE, null);
        if (name == null || name.isEmpty()) {
            SharedPref.initPref(c);
            name = SharedPref.getString(Constants.TAG_LANGUAGE, Constants.DEFAULT_LANGUAGE);
        }
        return name;
    }

    @SuppressLint("ApplySharedPref")
    public static void saveLanguagePref(Context c, String languageCode, String languageName) {
        SharedPreferences pref = c.getSharedPreferences(LANG_PREF, MODE_PRIVATE);
        pref.edit()
                .putString(Constants.TAG_LANGUAGE, languageName)
                .putString(Constants.TAG_LANGUAGE_CODE, languageCode)
                .commit();

        SharedPref.initPref(c);
        SharedPref.putString(Constants.TAG_LANGUAGE_CODE, languageCode);
        SharedPref.putString(Constants.TAG_LANGUAGE, languageName);
    }

    private static Context updateResources(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            LocaleList localeList = new LocaleList(locale);
            LocaleList.setDefault(localeList);
            config.setLocales(localeList);
        } else {
            config.locale = locale;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLayoutDirection(locale);
        }

        Context localizedContext = context.createConfigurationContext(config);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            res.updateConfiguration(config, res.getDisplayMetrics());
        }

        return localizedContext;
    }

    public static void restartApp(Activity activity) {
        Intent intent = new Intent(activity, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finishAffinity();
    }

    public static Locale getLocale(Resources res) {
        Configuration config = res.getConfiguration();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (!config.getLocales().isEmpty()) {
                return config.getLocales().get(0);
            }
        }
        return config.locale != null ? config.locale : Locale.getDefault();
    }

    public static boolean isRTL() {
        return Locale.getDefault().getLanguage().equals("ar");
    }
}
