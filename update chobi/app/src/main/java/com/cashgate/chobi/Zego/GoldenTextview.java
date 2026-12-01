package com.cashgate.chobi.Zego;

import android.content.Context;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;
import android.content.Context;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextPaint;
import android.text.style.UnderlineSpan;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

public class GoldenTextview extends AppCompatTextView {

    public GoldenTextview(Context context) {
        super(context);
    }

    public GoldenTextview(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GoldenTextview(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * When textColorFromProfile is not null, use that solid color only (ignore level 60/40 gradient).
     * When textColorFromProfile is null and level >= 40, use gold gradient.
     */
    public void setGradientText(CharSequence text, int level, boolean isBold, Integer textColorFromProfile) {
        if (text != null) {
            boolean isLink = text.toString().startsWith("http") || text.toString().contains("www.");
            getPaint().setShader(null);

            if (textColorFromProfile != null) {
                setTextColor(textColorFromProfile);
                setText(isLink ? getUnderlinedText(text) : text);
            } else if (level >= 40) {
                enableGoldGradient(text, isLink);
            } else {
                setText(isLink ? getUnderlinedText(text) : text);
            }

            setTypeface(null, isBold ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    public void setGradientText(CharSequence text, int level, boolean isBold) {
        setGradientText(text, level, isBold, null);
    }

    private void enableGoldGradient(CharSequence text, boolean isLink) {
        if (text != null && text.length() > 0) {
            final float width = getPaint().measureText(text.toString());
            LinearGradient textShader = new LinearGradient(
                    0f, 0f,
                    width,
                    getTextSize(),
                    new int[]{
                            0xffD29F2C,
                            0xffEBD355
                    },
                    null,
                    Shader.TileMode.REPEAT
            );
            getPaint().setShader(textShader);
            setText(isLink ? getUnderlinedText(text) : text);
        }
    }

    private SpannableString getUnderlinedText(CharSequence text) {
        SpannableString spannableString = new SpannableString(text);
        spannableString.setSpan(new UnderlineSpan(), 0, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spannableString;
    }
}



