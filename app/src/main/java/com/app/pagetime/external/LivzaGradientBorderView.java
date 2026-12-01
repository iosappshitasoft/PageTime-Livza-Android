package com.app.pagetime.external;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.FrameLayout;

import com.app.pagetime.R;

/**
 * Gradient outline frame matching Livza brand colors (same as {@code item_home_livza}).
 * Supports rounded-rect (cards) and oval (avatars).
 */
public class LivzaGradientBorderView extends FrameLayout {

    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF borderRect = new RectF();
    private float cornerRadius;
    private float strokeWidth;
    private boolean oval;

    public LivzaGradientBorderView(Context context) {
        super(context);
        init(context, null);
    }

    public LivzaGradientBorderView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public LivzaGradientBorderView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        setWillNotDraw(false);
        setClipToPadding(true);
        setClipChildren(true);

        strokeWidth = dp(4f);
        cornerRadius = dp(12f);
        oval = false;

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.LivzaGradientBorderView);
            try {
                oval = a.getBoolean(R.styleable.LivzaGradientBorderView_livzaBorderOval, false);
                strokeWidth = a.getDimension(
                        R.styleable.LivzaGradientBorderView_livzaBorderStrokeWidth, strokeWidth);
                cornerRadius = a.getDimension(
                        R.styleable.LivzaGradientBorderView_livzaBorderCornerRadius, cornerRadius);
            } finally {
                a.recycle();
            }
        }

        int pad = Math.round(strokeWidth);
        setPadding(pad, pad, pad, pad);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(strokeWidth);
        setAlpha(1f);
        setRotation(0f);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }
        float inset = strokeWidth / 2f;
        borderRect.set(inset, inset, w - inset, h - inset);
        borderPaint.setShader(LivzaPrimaryGradient.createShader(w, h));
        if (oval) {
            // Fully circular when used as avatar ring
            cornerRadius = Math.min(borderRect.width(), borderRect.height()) / 2f;
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (oval) {
            canvas.drawOval(borderRect, borderPaint);
        } else {
            canvas.drawRoundRect(borderRect, cornerRadius, cornerRadius, borderPaint);
        }
    }

    private float dp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }
}
