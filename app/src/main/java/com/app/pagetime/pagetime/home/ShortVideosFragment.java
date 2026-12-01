package com.app.pagetime.pagetime.home;

import android.content.Intent;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;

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

        RecyclerView feed = view.findViewById(R.id.shortFeed);
        final LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        feed.setLayoutManager(layoutManager);
        feed.setItemAnimator(null);
        adapter = new ShortHomeAdapter();
        adapter.setOnStoryClickListener(new ShortHomeAdapter.OnStoryClickListener() {
            @Override
            public void onYourStoryClick() {
                if (getContext() != null) {
                    Intent intent = new Intent(getContext(), StoryViewerActivity.class);
                    intent.putExtra(StoryViewerActivity.EXTRA_IS_OWN, true);
                    startActivity(intent);
                }
            }

            @Override
            public void onAddStoryClick() {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Add to Story", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onStoryClick(int position, String name, String avatarUrl, boolean isLive) {
                if (getContext() != null) {
                    Intent intent = new Intent(getContext(), StoryViewerActivity.class);
                    intent.putExtra(StoryViewerActivity.EXTRA_NAME, name);
                    intent.putExtra(StoryViewerActivity.EXTRA_AVATAR, avatarUrl);
                    intent.putExtra(StoryViewerActivity.EXTRA_IS_LIVE, isLive);
                    intent.putExtra(StoryViewerActivity.EXTRA_IS_OWN, false);
                    startActivity(intent);
                }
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

    @Override
    public void onDestroyView() {
        if (adapter != null) {
            adapter.releasePlayer();
            adapter = null;
        }
        super.onDestroyView();
    }
}
