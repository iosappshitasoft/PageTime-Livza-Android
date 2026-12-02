package com.app.pagetime.pagetime.home;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.google.android.material.transition.platform.MaterialContainerTransformSharedElementCallback;

/**
 * Home tab feed for short videos and image posts.
 * Content is dummy until the short-video API is connected.
 */
public class ShortVideosFragment extends Fragment {

    private ShortHomeAdapter adapter;
    private boolean favoriteSelected;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_short_videos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView favorite = view.findViewById(R.id.shortFavorite);
        favorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getContext() != null) {
                    startActivity(new Intent(getContext(), LikedPostsActivity.class));
                }
            }
        });

        final ImageView add = view.findViewById(R.id.shortAdd);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCreateMenu(add);
            }
        });

        RecyclerView feed = view.findViewById(R.id.shortFeed);
        final LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        feed.setLayoutManager(layoutManager);
        feed.setItemAnimator(null);
        adapter = new ShortHomeAdapter();
        adapter.setOnStoryClickListener(new ShortHomeAdapter.OnStoryClickListener() {
            @Override
            public void onYourStoryClick(View sharedView, String transitionName) {
                openCreateStory();
            }

            @Override
            public void onAddStoryClick() {
                openCreateStory();
            }

            @Override
            public void onStoryClick(View sharedView, String transitionName, int position, String name,
                                    String avatarUrl, boolean isLive) {
                Intent intent = new Intent(getContext(), StoryViewerActivity.class);
                intent.putExtra(StoryViewerActivity.EXTRA_NAME, name);
                intent.putExtra(StoryViewerActivity.EXTRA_AVATAR, avatarUrl);
                intent.putExtra(StoryViewerActivity.EXTRA_IS_LIVE, isLive);
                intent.putExtra(StoryViewerActivity.EXTRA_IS_OWN, false);
                openStoryViewer(sharedView, transitionName, intent);
            }
        });
        feed.setAdapter(adapter);
        feed.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (adapter != null) {
                    adapter.onListScrolled(layoutManager);
                }
            }
        });
        feed.post(new Runnable() {
            @Override
            public void run() {
                if (adapter != null && isAdded()) {
                    adapter.onListScrolled(layoutManager);
                }
            }
        });
    }

    private void showCreateMenu(View anchor) {
        if (getContext() == null) {
            return;
        }
        View content = LayoutInflater.from(getContext())
                .inflate(R.layout.popup_short_create_menu, null, false);
        // Roo3t layout_width is ignored when inflated with a null parent; set width explicitly.
        int popupWidth = dp(200);
        final PopupWindow popup = new PopupWindow(
                content,
                popupWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(12));

        content.findViewById(R.id.menuAddNewPost).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popup.dismiss();
                if (getContext() != null) {
                    startActivity(new Intent(getContext(), CreatePostActivity.class));
                }
            }
        });
        content.findViewById(R.id.menuAddNewStory).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popup.dismiss();
                openCreateStory();
            }
        });

        int xOff = anchor.getWidth() - popupWidth;
        popup.showAsDropDown(anchor, xOff, dp(6), Gravity.START);
    }

    private void openCreateStory() {
        if (getContext() != null) {
            startActivity(new Intent(getContext(), CreateStoryActivity.class));
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    /**
     * Opens story with Material Container Transform (same pattern as Flutter animations OpenContainer).
     */
    private void openStoryViewer(View sharedView, String transitionName, Intent intent) {
        Activity activity = getActivity();
        if (activity == null || getContext() == null) {
            return;
        }
        if (sharedView != null && transitionName != null) {
            intent.putExtra(StoryViewerActivity.EXTRA_TRANSITION_NAME, transitionName);
            sharedView.setTransitionName(transitionName);
            activity.setExitSharedElementCallback(new MaterialContainerTransformSharedElementCallback());
            activity.getWindow().setSharedElementsUseOverlay(false);
            ActivityOptionsCompat options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                    activity, sharedView, transitionName);
            ActivityCompat.startActivity(activity, intent, options.toBundle());
        } else {
            startActivity(intent);
        }
    }

    private void applyLogoGradient(final TextView logo) {
        logo.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (logo.getWidth() == 0) {
                    return;
                }
                logo.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                Shader shader = new LinearGradient(
                        0, 0, logo.getWidth(), 0,
                        new int[]{0xFFE879F9, 0xFF8B5CF6, 0xFF22D3EE},
                        new float[]{0f, 0.45f, 1f},
                        Shader.TileMode.CLAMP);
                logo.getPaint().setShader(shader);
                logo.invalidate();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isHomeTabVisible()) {
            applyShortHomeChrome();
        }
        if (adapter != null) {
            adapter.setPlaybackAllowed(true);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (adapter != null) {
            adapter.setPlaybackAllowed(false);
        }
    }

    private boolean isHomeTabVisible() {
        Activity activity = getActivity();
        if (activity instanceof com.app.pagetime.pagetime.MainActivity) {
            return ((com.app.pagetime.pagetime.MainActivity) activity).isShortHomeTabSelected();
        }
        return getUserVisibleHint();
    }

    /** Dark: black status/action bar. Light: white full-screen chrome. */
    private void applyShortHomeChrome() {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        int bg = ContextCompat.getColor(activity, R.color.short_home_bg);
        activity.getWindow().setStatusBarColor(bg);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                activity.getWindow(), activity.getWindow().getDecorView());
        if (controller != null) {
            boolean lightTheme = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
            controller.setAppearanceLightStatusBars(lightTheme);
        }
    }

    @Override
    public void onDestroyView() {
        if (adapter != null) {
            adapter.releasePlayer();
            adapter = null;
        }
        super.onDestroyView();
    }
}
