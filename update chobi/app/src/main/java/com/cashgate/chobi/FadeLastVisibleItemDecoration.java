package com.cashgate.chobi;

import android.graphics.Canvas;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class FadeLastVisibleItemDecoration extends RecyclerView.ItemDecoration {
    private static final int DEFAULT_FADE_DURATION = 300; // milliseconds

    private final int fadeDuration;

    public FadeLastVisibleItemDecoration() {
        this.fadeDuration = DEFAULT_FADE_DURATION;
    }

    public FadeLastVisibleItemDecoration(int fadeDuration) {
        this.fadeDuration = fadeDuration;
    }

    @Override
    public void onDrawOver(Canvas c, RecyclerView parent, RecyclerView.State state) {
        int itemCount = parent.getAdapter().getItemCount();
        int lastVisiblePosition = ((LinearLayoutManager) parent.getLayoutManager())
                .findLastVisibleItemPosition();

        if (lastVisiblePosition != RecyclerView.NO_POSITION && lastVisiblePosition == itemCount - 1) {
            View lastVisibleView = parent.getChildAt(parent.getChildCount() - 1);

            if (lastVisibleView != null) {
                int lastVisibleTop = lastVisibleView.getTop();
                int height = lastVisibleView.getHeight();

                int fadeOut = (int) (255 * (1 - (float) lastVisibleTop / height));

                // Set the fading effect
                lastVisibleView.setAlpha(fadeOut / 255f);

                // Delay the fading effect (optional)
                lastVisibleView.animate()
                        .alpha(1)
                        .setDuration(fadeDuration)
                        .start();
            }
        }
    }
}

