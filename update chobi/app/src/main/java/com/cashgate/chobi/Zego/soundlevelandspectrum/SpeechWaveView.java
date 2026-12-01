package com.cashgate.chobi.Zego.soundlevelandspectrum;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import com.cashgate.chobi.R;

import java.util.ArrayList;
import java.util.List;import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import java.util.ArrayList;
import java.util.List;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
public class SpeechWaveView extends View {
    private static final int ANIMATION_DURATION = 2000;
    private final List<Ring> rings = new ArrayList<>();
    private float centerX, centerY, maxRadius;
    private final Paint ringPaint;

    public SpeechWaveView(Context context, AttributeSet attrs) {
        super(context, attrs);
        ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setColor(ContextCompat.getColor(context, R.color.colorPrimary));
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(6);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        centerX = w / 2f;
        centerY = h / 2f;
        maxRadius = Math.min(w, h) / 2f;
    }

    public void setEndValue(float endValue) {
        if (endValue <= 0f) return;

        float targetRadius = maxRadius * Math.min(endValue, 100f) / 100f;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(ANIMATION_DURATION);
        animator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            if (progress < 1f) {
                rings.add(new Ring(centerX, centerY, targetRadius));
            }
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long currentTime = System.currentTimeMillis();

        Iterator<Ring> iterator = rings.iterator();
        while (iterator.hasNext()) {
            Ring ring = iterator.next();
            if (ring.isFinished(currentTime)) {
                iterator.remove();
            } else {
                ring.draw(canvas, currentTime);
            }
        }

        if (!rings.isEmpty()) {
            invalidate();
        }
    }

    private class Ring {
        private final float centerX, centerY, targetRadius;
        private final long startTime, endTime;

        public Ring(float centerX, float centerY, float targetRadius) {
            this.centerX = centerX;
            this.centerY = centerY;
            this.targetRadius = targetRadius;
            this.startTime = System.currentTimeMillis();
            this.endTime = startTime + ANIMATION_DURATION;
        }

        public void draw(Canvas canvas, long currentTime) {
            float progress = (float) (currentTime - startTime) / ANIMATION_DURATION;
            float currentRadius = targetRadius * progress;
            ringPaint.setAlpha((int) ((1 - progress) * 255));  // Fading effect
            canvas.drawCircle(centerX, centerY, currentRadius, ringPaint);
        }

        public boolean isFinished(long currentTime) {
            return currentTime >= endTime;
        }
    }
}

