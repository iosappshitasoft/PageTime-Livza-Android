package com.app.pagetime.utils;

import android.content.Context;
import android.text.TextUtils;

import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.model.LocalizedHelp;

public class HelpContentHelper {

    private HelpContentHelper() {
    }

    public static String getTitle(Context context, String defaultTitle,
                                  LocalizedHelp en, LocalizedHelp fr, LocalizedHelp ar) {
        LocalizedHelp localized = getForLanguage(context, en, fr, ar);
        if (localized != null && !TextUtils.isEmpty(localized.getHelpTitle())) {
            return localized.getHelpTitle();
        }
        if (!TextUtils.isEmpty(defaultTitle)) {
            return defaultTitle;
        }
        if (en != null && !TextUtils.isEmpty(en.getHelpTitle())) {
            return en.getHelpTitle();
        }
        return "";
    }

    public static String getDescription(Context context, String defaultDescription,
                                        LocalizedHelp en, LocalizedHelp fr, LocalizedHelp ar) {
        LocalizedHelp localized = getForLanguage(context, en, fr, ar);
        if (localized != null && !TextUtils.isEmpty(localized.getHelpDescrip())) {
            return localized.getHelpDescrip();
        }
        if (!TextUtils.isEmpty(defaultDescription)) {
            return defaultDescription;
        }
        if (en != null && !TextUtils.isEmpty(en.getHelpDescrip())) {
            return en.getHelpDescrip();
        }
        return "";
    }

    private static LocalizedHelp getForLanguage(Context context,
                                                LocalizedHelp en,
                                                LocalizedHelp fr,
                                                LocalizedHelp ar) {
        String languageCode = LocaleManager.getLanguageCode(context);
        switch (languageCode) {
            case "fr":
                return fr;
            case "ar":
                return ar;
            default:
                return en;
        }
    }
}
