package com.app.pagetime.zego.pkbattle.messages;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Live comments list with top-edge fade: items near the top lose opacity while
 * scrolling up, and regain opacity when scrolled back down.
 */
public class PkFadingMessagesRecyclerView extends RecyclerView {

    private float fadeHeightPx;
    private final Runnable updateAlphasRunnable = this::updateChildAlphas;

    public PkFadingMessagesRecyclerView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public PkFadingMessagesRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public PkFadingMessagesRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        fadeHeightPx = 72f * context.getResources().getDisplayMetrics().density;
        setVerticalFadingEdgeEnabled(true);
        setFadingEdgeLength((int) fadeHeightPx);
        setOverScrollMode(OVER_SCROLL_NEVER);
        addOnScrollListener(new OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                updateChildAlphas();
            }
        });
    }

    @Override
    protected float getTopFadingEdgeStrength() {
        if (!canScrollVertically(-1)) {
            return 0f;
        }
        return 1f;
    }

    @Override
    protected float getBottomFadingEdgeStrength() {
        return 0f;
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        post(updateAlphasRunnable);
    }

    @Override
    public void onChildAttachedToWindow(@NonNull View child) {
        super.onChildAttachedToWindow(child);
        post(updateAlphasRunnable);
    }

    private void updateChildAlphas() {
        int childCount = getChildCount();
        if (childCount == 0 || fadeHeightPx <= 0f) {
            return;
        }
        // At rest the safety / community cards sit under the video and stay solid.
        // Fade only once the list has actually scrolled.
        if (!canScrollVertically(-1)) {
            for (int i = 0; i < childCount; i++) {
                View child = getChildAt(i);
                if (child != null) {
                    child.setAlpha(1f);
                }
            }
            return;
        }
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child == null) {
                continue;
            }
            float top = child.getY();
            float alpha;
            if (top >= fadeHeightPx) {
                alpha = 1f;
            } else if (top <= 0f) {
                alpha = 0.18f;
            } else {
                alpha = 0.18f + (0.82f * (top / fadeHeightPx));
            }
            child.setAlpha(alpha);
        }
    }
}
