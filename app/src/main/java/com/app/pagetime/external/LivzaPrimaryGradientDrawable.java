package com.app.pagetime.external;

import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.app.pagetime.R;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

public class LivzaPrimaryGradientDrawable extends Drawable {

    private GradientState state;
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private boolean mutated;

    public LivzaPrimaryGradientDrawable() {
        this(new GradientState());
    }

    private LivzaPrimaryGradientDrawable(GradientState state) {
        this.state = state;
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        applyStroke();
    }

    @Override
    public void inflate(@NonNull Resources r, @NonNull XmlPullParser parser,
                        @NonNull AttributeSet attrs, @Nullable Resources.Theme theme)
            throws XmlPullParserException, IOException {
        super.inflate(r, parser, attrs, theme);
        TypedArray a = theme != null
                ? theme.obtainStyledAttributes(attrs, R.styleable.LivzaPrimaryGradientDrawable, 0, 0)
                : r.obtainAttributes(attrs, R.styleable.LivzaPrimaryGradientDrawable);
        try {
            state.cornerRadius = a.getDimension(
                    R.styleable.LivzaPrimaryGradientDrawable_livzaGradientCornerRadius, 0f);
            state.oval = a.getBoolean(
                    R.styleable.LivzaPrimaryGradientDrawable_livzaGradientOval, false);
            state.strokeWidth = a.getDimension(
                    R.styleable.LivzaPrimaryGradientDrawable_livzaGradientStrokeWidth, 0f);
            state.strokeColor = a.getColor(
                    R.styleable.LivzaPrimaryGradientDrawable_livzaGradientStrokeColor, Color.TRANSPARENT);
        } finally {
            a.recycle();
        }
        applyStroke();
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        if (bounds.width() > 0 && bounds.height() > 0) {
            fillPaint.setShader(LivzaPrimaryGradient.createShader(bounds.width(), bounds.height()));
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.width() <= 0 || bounds.height() <= 0) {
            return;
        }
        fillPaint.setAlpha(state.alpha);
        float inset = state.strokeWidth > 0f ? state.strokeWidth / 2f : 0f;
        rect.set(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset);
        if (state.oval) {
            canvas.drawOval(rect, fillPaint);
            if (state.strokeWidth > 0f) {
                strokePaint.setAlpha(state.alpha);
                canvas.drawOval(rect, strokePaint);
            }
        } else {
            float radius = state.cornerRadius;
            canvas.drawRoundRect(rect, radius, radius, fillPaint);
            if (state.strokeWidth > 0f) {
                strokePaint.setAlpha(state.alpha);
                canvas.drawRoundRect(rect, radius, radius, strokePaint);
            }
        }
    }

    @Override
    public void setAlpha(int alpha) {
        state.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public int getAlpha() {
        return state.alpha;
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return state.alpha == 255 ? PixelFormat.OPAQUE : PixelFormat.TRANSLUCENT;
    }

    @NonNull
    @Override
    public Drawable mutate() {
        if (!mutated && super.mutate() == this) {
            state = new GradientState(state);
            mutated = true;
        }
        return this;
    }

    @Nullable
    @Override
    public ConstantState getConstantState() {
        return state;
    }

    private void applyStroke() {
        strokePaint.setStrokeWidth(state.strokeWidth);
        strokePaint.setColor(state.strokeColor);
    }

    private static final class GradientState extends ConstantState {
        float cornerRadius;
        boolean oval;
        float strokeWidth;
        int strokeColor = Color.TRANSPARENT;
        int alpha = 255;

        GradientState() {
        }

        GradientState(GradientState other) {
            cornerRadius = other.cornerRadius;
            oval = other.oval;
            strokeWidth = other.strokeWidth;
            strokeColor = other.strokeColor;
            alpha = other.alpha;
        }

        @NonNull
        @Override
        public Drawable newDrawable() {
            return new LivzaPrimaryGradientDrawable(new GradientState(this));
        }

        @Override
        public int getChangingConfigurations() {
            return 0;
        }
    }
}
