package com.cashgate.chobi.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.telephony.TelephonyManager;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.DimenRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;

import com.cashgate.chobi.R;
import com.cashgate.chobi.addon.livestream.external.utils.Constants;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.GetSet;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public abstract class Util {

    private static final String TAG = "Util";

    private Util() {
    }

    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    public static boolean isEmpty(@Nullable String value) {
        return value == null || value.length() == 0;
    }

    public static boolean hasItems(@Nullable Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    public static boolean isEmoji(String message) {
        return message.matches("(?:[\uD83C\uDF00-\uD83D\uDDFF]|[\uD83E\uDD00-\uD83E\uDDFF]|" +
                "[\uD83D\uDE00-\uD83D\uDE4F]|[\uD83D\uDE80-\uD83D\uDEFF]|" +
                "[\u2600-\u26FF]\uFE0F?|[\u2700-\u27BF]\uFE0F?|\u24C2\uFE0F?|" +
                "[\uD83C\uDDE6-\uD83C\uDDFF]{1,2}|" +
                "[\uD83C\uDD70\uD83C\uDD71\uD83C\uDD7E\uD83C\uDD7F\uD83C\uDD8E\uD83C\uDD91-\uD83C\uDD9A]\uFE0F?|" +
                "[\u0023\u002A\u0030-\u0039]\uFE0F?\u20E3|[\u2194-\u2199\u21A9-\u21AA]\uFE0F?|[\u2B05-\u2B07\u2B1B\u2B1C\u2B50\u2B55]\uFE0F?|" +
                "[\u2934\u2935]\uFE0F?|[\u3030\u303D]\uFE0F?|[\u3297\u3299]\uFE0F?|" +
                "[\uD83C\uDE01\uD83C\uDE02\uD83C\uDE1A\uD83C\uDE2F\uD83C\uDE32-\uD83C\uDE3A\uD83C\uDE50\uD83C\uDE51]\uFE0F?|" +
                "[\u203C\u2049]\uFE0F?|[\u25AA\u25AB\u25B6\u25C0\u25FB-\u25FE]\uFE0F?|" +
                "[\u00A9\u00AE]\uFE0F?|[\u2122\u2139]\uFE0F?|\uD83C\uDC04\uFE0F?|\uD83C\uDCCF\uFE0F?|" +
                "[\u231A\u231B\u2328\u23CF\u23E9-\u23F3\u23F8-\u23FA]\uFE0F?)+");
    }


    @Contract(value = "!null -> param1", pure = true)
    public static @NotNull String getEmptyIfNull(@Nullable String s) {
        return s != null ? s : "";
    }

    /**
     * This method converts dp unit to equivalent pixels, depending on device density.
     *
     * @param sp      A value in sp (density independent pixels for text) unit. Which we need to convert into pixels
     * @param context Context to get resources and device specific display metrics
     * @return A float value to represent px equivalent to dp depending on device density
     */
    public static float convertSpToPixel(float sp, Context context) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, context.getResources().getDisplayMetrics());
    }

    /**
     * This method converts dp unit to equivalent pixels, depending on device density.
     *
     * @param dp      A value in dp (density independent pixels) unit. Which we need to convert into pixels
     * @param context Context to get resources and device specific display metrics
     * @return A float value to represent px equivalent to dp depending on device density
     */
    public static int convertDpToPixel(int dp, Context context) {
        return dp * ((int) context.getResources().getDisplayMetrics().densityDpi / DisplayMetrics.DENSITY_DEFAULT);
    }

    /**
     * This method converts device specific pixels to density independent pixels.
     *
     * @param px      A value in px (pixels) unit. Which we need to convert into db
     * @param context Context to get resources and device specific display metrics
     * @return A int value to represent dp equivalent to px value
     */
    public static int convertPixelsToDp(int px, Context context) {
        return px / ((int) context.getResources().getDisplayMetrics().densityDpi / DisplayMetrics.DENSITY_DEFAULT);
    }

    public static int getDimenPixelSize(@NonNull Context context, @DimenRes int dimenId) {
        return context.getResources().getDimensionPixelSize(dimenId);
    }

    public static String stripHtml(String html) {
        return Html.fromHtml(html).toString();
    }

    public static void addReadMore(final Context mContext, String text, final TextView textView, AdapterItemClickListener listener) {
//        Timber.d("addReadMore: %s", text);
        SpannableString ss = new SpannableString(text.substring(0, 100) + " " + mContext.getString(R.string.read_more));
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View view) {
                addReadLess(mContext, text, textView, listener);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ds.setColor(ContextCompat.getColor(mContext, R.color.colorPrimary));
                } else {
                    ds.setColor(mContext.getResources().getColor(R.color.colorPrimary));
                }
            }
        };
        ss.setSpan(clickableSpan, ss.length() - 10, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(ss);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    public static void addReadLess(final Context mContext, final String text, final TextView textView, AdapterItemClickListener listener) {
        SpannableString ss = new SpannableString(text + " " + mContext.getString(R.string.read_less));
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View view) {
                addReadMore(mContext, text, textView, listener);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ds.setColor(ContextCompat.getColor(mContext, R.color.colorPrimary));
                } else {
                    ds.setColor(mContext.getResources().getColor(R.color.colorPrimary));
                }
            }
        };
        ss.setSpan(clickableSpan, ss.length() - 10, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(ss);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

   /* public static String formatNumberToAbbreviation(long number) {
        Log.e(TAG, "formatNumberToAbbreviation: :::::::"+number );
        if (number < 1000) {
            return String.valueOf(number); // No abbreviation needed
        } else if (number < 1000000) {
            double formattedValue = (double) number / 1000.0;
            return String.format("%.1fk", formattedValue);
        } else {
            double formattedValue = (double) number / 100000.0;
            return String.format("%.1fl", formattedValue);        }
    }*/
    public static String formatNumberToAbbreviation(long n) {
      /*  String numberString = "";
        if (Math.abs(n / 1000000) > 1) {
            numberString = (n / 1000000) + "m";

        } else if (Math.abs(n / 1000) > 1) {
            numberString = (n / 1000) + "k";

        } else {
            numberString = n+"";

        }
        return numberString;*/

        Locale customLocale = new Locale("en", "US");
        double number = (double) n;
        String sign = (number < 0) ? "-" : "";
        double num = Math.abs(number);

        // If it's only three digits:
        if (num < 1000.0) {
            return String.format(customLocale,"%s%.0f", sign, num);
        }

        // Otherwise
        int exp = (int) (Math.log10(num) / 3.0);
        String[] units = {"K", "M", "B", "T", "P", "E"};

        double roundedNum = Math.round(10 * num / Math.pow(1000.0, exp)) / 10.0;




        return String.format(customLocale,"%s%.1f%s", sign, roundedNum, units[exp - 1]);
    }

    public static String formatArToNumber(String n) {
        long l=Long.parseLong(n);
        Locale customLocale = new Locale("en", "US");
        double number = (double) l;
            return String.format(customLocale,"%.0f", number);

    }

    public static String formatArToNumberForCrash(String n) {
        try {
            if (n == null || n.isEmpty() || "null".equalsIgnoreCase(n)) {
                return "0"; // Default fallback when n is invalid
            }
            long l = Long.parseLong(n);
            Locale customLocale = new Locale("en", "US");
            return String.format(customLocale, "%.0f", (double) l);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return "0"; // Return 0 if parsing fails
        }
    }

    public static String formatArToNumberTest(String n) {
        try {
            double number = Double.parseDouble(n);
            Locale customLocale = new Locale("en", "US");
            return String.format(customLocale, "%.0f", number);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return "0"; // Return 0 or handle appropriately
        }
    }


   /* @RequiresApi(api = Build.VERSION_CODES.O)
    public static String getIMEI(Context context) {
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);

        // Check for READ_PHONE_STATE permission
        if (telephonyManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // For Android 8.0 (API level 26) and above, IMEI requires phone permission.
                if (context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
                    return telephonyManager.getImei();
                } else {
                    // Handle the case where permission is not granted
                    return "Permission not granted";
                }
            } else {
                // For Android versions below 8.0, IMEI can be obtained without the phone permission.

                    return telephonyManager.getImei();

            }
        } else {
            // Handle the case where TelephonyManager is unavailable (e.g., on tablets)
            return "IMEI not available";
        }
    }*/

    public static boolean isDateReached(String dateString,int dateLimit) {
        if (dateString==null){
            return false;
        }
        // Define the date format for parsing
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

        try {
            // Parse the input date string
            Date inputDate = sdf.parse(dateString);

            // Get the current date
            Date currentDate = new Date();

            // Calculate the difference in milliseconds
            long timeDifference = currentDate.getTime() - inputDate.getTime();

            // Calculate the difference in days
            int daysDifference = (int) (timeDifference / (1000 * 60 * 60 * 24));

            Log.e(TAG, "isDateReached: :::::::"+daysDifference );
            // Check if the difference is greater than or equal to 15 days
            return daysDifference >= dateLimit;

        } catch (ParseException e) {
            e.printStackTrace();
            // Handle parsing exception if needed
        }

        // Return false in case of errors
        return false;
    }

    public static String getCurrentDate(){
        // Create a SimpleDateFormat object with the desired format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

        // Set the timezone to the device's timezone (optional, if you want it in the device's timezone)
        dateFormat.setTimeZone(TimeZone.getDefault());

        // Get the current date and format it
        return dateFormat.format(new Date());
    }


    public static Drawable calculateTier(Context context, int level,String last_gifted_date,boolean level40) {
        Log.e(TAG, "calculateTier: "+last_gifted_date +"." + level40 +". "+level);
        if (isDateReached(last_gifted_date,AdminData.last_gifted_date_limit)){
            if (level >= 1 && level <= 9) {
                return context.getDrawable(R.drawable.level_1_active);
            } else if (level >= 10 && level <= 19) {
                return context.getDrawable(R.drawable.level_2_active);
            } else if (level >= 20 && level <= 29) {
                return context.getDrawable(R.drawable.level_3_active);
            } else if (level >= 30 && level <= 39) {
                return context.getDrawable(R.drawable.level_4_active);
            } else if (level >= 40 && level <= 49) {
                if (level40){
                    return context.getDrawable(R.drawable.level_5_active_gold);
                }{
                    return context.getDrawable(R.drawable.level_5_active);
                }
            } else if (level >= 50 && level <= 60) {
                if (level40){
                    return context.getDrawable(R.drawable.level_6_active_gold);
                }{
                    return context.getDrawable(R.drawable.level_6_active);
                }
            } else {
                return context.getDrawable(R.drawable.level_1_active);
            }
        }else{
            if (level >= 1 && level <= 9) {
                return context.getDrawable(R.drawable.level_1_inactive);
            } else if (level >= 10 && level <= 19) {
                return context.getDrawable(R.drawable.level_2_inactive);
            } else if (level >= 20 && level <= 29) {
                return context.getDrawable(R.drawable.level_3_inactive);
            } else if (level >= 30 && level <= 39) {
                return context.getDrawable(R.drawable.level_4_inactive);
            } else if (level >= 40 && level <= 49) {
                return context.getDrawable(R.drawable.level_5_inactive);
            } else if (level >= 50 && level <= 60) {
                return context.getDrawable(R.drawable.level_6_inactive);
            } else {
                return context.getDrawable(R.drawable.level_1_inactive);
            }
        }

    }

}
