package com.app.pagetime.external;

import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.app.pagetime.R;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

/**
 * Chat bubble outline from the mock:
 * incoming  — solid sky blue, sharp tail at bottom-left
 * outgoing — purple → cyan gradient, sharp tail at bottom-right
 */
public class ChatBubbleDrawable extends Drawable {

    private boolean outgoing;
    private float density = 1f;
    private int fillColor;
    private int startColor;
    private int centerColor;
    private int endColor;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public ChatBubbleDrawable() {
        paint.setStyle(Paint.Style.FILL);
        paint.setDither(true);
        paint.setAntiAlias(true);
    }

    @Override
    public void inflate(@NonNull Resources r, @NonNull XmlPullParser parser,
                        @NonNull AttributeSet attrs, @Nullable Resources.Theme theme)
            throws XmlPullParserException, IOException {
        super.inflate(r, parser, attrs, theme);
        density = r.getDisplayMetrics().density;
        TypedArray a = theme != null
                ? theme.obtainStyledAttributes(attrs, R.styleable.ChatBubbleDrawable, 0, 0)
                : r.obtainAttributes(attrs, R.styleable.ChatBubbleDrawable);
        try {
            outgoing = a.getBoolean(R.styleable.ChatBubbleDrawable_chatBubbleOutgoing, false);
        } finally {
            a.recycle();
        }
        if (outgoing) {
            startColor = ResourcesCompat.getColor(r, R.color.chatBubbleSentStart, theme);
            centerColor = ResourcesCompat.getColor(r, R.color.chatBubbleSentCenter, theme);
            endColor = ResourcesCompat.getColor(r, R.color.chatBubbleSentEnd, theme);
        } else {
            fillColor = ResourcesCompat.getColor(r, R.color.chatBubbleIncoming, theme);
        }
    }

    private float dp(float value) {
        return value * density;
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        buildPath(bounds);
        if (outgoing && bounds.width() > 0) {
            // Horizontal 3-color gradient: purple → blue → cyan (left to right)
            paint.setShader(new LinearGradient(
                    bounds.left, bounds.centerY(),
                    bounds.right, bounds.centerY(),
                    new int[]{startColor, centerColor, endColor},
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP));
        } else {
            paint.setShader(null);
            paint.setColor(fillColor);
        }
    }

    private void buildPath(Rect bounds) {
        path.reset();
        float inset = Math.max(0.6f, density * 0.5f);
        float l = bounds.left + inset;
        float t = bounds.top + inset;
        float r = bounds.right - inset;
        float b = bounds.bottom - inset;
        float w = r - l;
        float h = b - t;
        if (w <= 0 || h <= 0) {
            return;
        }

        float corner = Math.min(dp(20), Math.min(w, h) / 2f);
        if (outgoing) {
            buildOutgoing(l, t, r, b, corner);
        } else {
            buildIncoming(l, t, r, b, corner);
        }
    }

    /**
     * Outgoing: rounded TL / TR / BL, sharp 90° corner at bottom-right.
     */
    private void buildOutgoing(float l, float t, float r, float b, float cr) {
        path.moveTo(l + cr, t);
        path.lineTo(r - cr, t);
        path.quadTo(r, t, r, t + cr);
        path.lineTo(r, b);
        path.lineTo(l + cr, b);
        path.quadTo(l, b, l, b - cr);
        path.lineTo(l, t + cr);
        path.quadTo(l, t, l + cr, t);
        path.close();
    }

    /** Incoming: rounded TL / TR / BR, sharp 90° corner at bottom-left. */
    private void buildIncoming(float l, float t, float r, float b, float cr) {
        path.moveTo(l + cr, t);
        path.lineTo(r - cr, t);
        path.quadTo(r, t, r, t + cr);
        path.lineTo(r, b - cr);
        path.quadTo(r, b, r - cr, b);
        path.lineTo(l, b);
        path.lineTo(l, t + cr);
        path.quadTo(l, t, l + cr, t);
        path.close();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (path.isEmpty()) {
            return;
        }
        canvas.drawPath(path, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
