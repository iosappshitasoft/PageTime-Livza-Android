package com.app.pagetime.pagetime.home;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.PopupWindow;
import androidx.recyclerview.widget.GridLayoutManager;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.makeramen.roundedimageview.RoundedImageView;
import java.util.HashSet;
import java.util.Set;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.app.pagetime.R;
import com.app.pagetime.utils.AppUtils;
import android.graphics.drawable.GradientDrawable;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.exoplayer2.ExoPlaybackException;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.ui.PlayerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dummy short-video home. Posts can mix images and video in one carousel.
 */
public class ShortHomeAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_STORIES = 0;
    private static final int TYPE_BANNERS = 1;
    private static final int TYPE_POST = 2;
    private static final int HEADER_COUNT = 2;
    private static final String VIDEO_URL =
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4";

    private final List<Story> stories = new ArrayList<>();
    private final List<Banner> banners = new ArrayList<>();
    private final List<Post> posts = new ArrayList<>();

    private SimpleExoPlayer player;
    private String loadedVideoUrl;
    private PlayerView attachedPlayerView;
    private ImageView videoPoster;
    private ImageView playIconView;
    private int attachedAdapterPosition = -1;
    private LinearLayoutManager layoutManager;
    private boolean playbackAllowed = true;
    private boolean userPaused;
    private boolean muted = true;


    public interface OnStoryClickListener {
        void onYourStoryClick(View sharedView, String transitionName);
        void onAddStoryClick();
        void onStoryClick(View sharedView, String transitionName, int position, String name, String avatarUrl, boolean isLive);
    }

    private OnStoryClickListener onStoryClickListener;

    public void setOnStoryClickListener(OnStoryClickListener listener) {
        this.onStoryClickListener = listener;
    }

    public ShortHomeAdapter() {
        stories.add(new Story("Your Story", null, true, false));
        stories.add(new Story("alex_neo", portrait("men", 32), false, true));
        stories.add(new Story("sarah.v", portrait("women", 65), false, true));
        stories.add(new Story("david_k", portrait("men", 22), false, false));
        stories.add(new Story("mia_rose", portrait("women", 21), false, false));
        stories.add(new Story("kenji", portrait("men", 51), false, true));

        banners.add(new Banner(
                "banner_1",
                "Pillow Presents I Know You",
                "https://picsum.photos/id/1011/1200/400",
                "https://pagetime.app/promo/pillow"));
        banners.add(new Banner(
                "banner_2",
                "Live Night Session",
                "https://picsum.photos/id/1015/1200/400",
                "https://pagetime.app/promo/live-night"));
        banners.add(new Banner(
                "banner_3",
                "Creator Spotlight",
                "https://picsum.photos/id/1025/1200/400",
                "https://pagetime.app/promo/creators"));
        banners.add(new Banner(
                "banner_4",
                "Weekend Gems Drop",
                "https://picsum.photos/id/1036/1200/400",
                "https://pagetime.app/promo/gems"));
        banners.add(new Banner(
                "banner_5",
                "PageTime Festival",
                "https://picsum.photos/id/1043/1200/400",
                "https://pagetime.app/promo/festival"));

        posts.add(new Post(
                "sarah.j",
                portrait("women", 44),
                true,
                "Tokyo, Japan",
                false,
                "Lost in the neon glow of Shinjuku tonight. The energy here is unmatched \uD83C\uDF03 #tokyo #neon #cyberpunk",
                12432,
                148,
                860,
                2401,
                "2 hours ago",
                images("1015", "1036", "106", "164", "180")));

        List<Media> mixed1 = images("106", "164", "180");
        mixed1.add(0, video("1074"));
        posts.add(new Post(
                "idiot__brothers",
                portrait("men", 32),
                true,
                "idiot__brothers \u00B7 Original audio",
                true,
                "Tag Ur Frnd \uD83D\uDE0E #brothers #original",
                328000,
                3644,
                3104,
                118000,
                "2 hours ago",
                mixed1));

        posts.add(new Post(
                "alex_design",
                portrait("men", 22),
                false,
                "Studio",
                false,
                "Weekend studio session #design #pagetime",
                902,
                26,
                14,
                88,
                "4 days ago",
                images("160")));

        posts.add(new Post(
                "mia_rose",
                portrait("women", 21),
                true,
                "Bali, Indonesia",
                false,
                "Golden hour hits different here \u2600\uFE0F #bali #sunset #travel",
                18450,
                210,
                1204,
                3320,
                "5 hours ago",
                images("1011", "1025", "1043")));

        List<Media> mixed2 = images("1015", "1036");
        mixed2.add(0, video("1018"));
        posts.add(new Post(
                "kenji",
                portrait("men", 51),
                true,
                "kenji \u00B7 Original audio",
                true,
                "Night ride vibes \uD83C\uDFB5 #ride #citylights",
                56200,
                890,
                2100,
                15400,
                "8 hours ago",
                mixed2));

        posts.add(new Post(
                "sarah.v",
                portrait("women", 65),
                false,
                "Cafe Corner",
                false,
                "Slow mornings and good coffee \u2615 #cafe #mood",
                3210,
                64,
                180,
                512,
                "1 day ago",
                images("1035", "106", "160")));

        List<Media> mixed3 = new ArrayList<>();
        mixed3.add(video("1050"));
        mixed3.addAll(images("164", "180"));
        posts.add(new Post(
                "david_k",
                portrait("men", 22),
                true,
                "david_k \u00B7 Original audio",
                true,
                "Behind the scenes drop \uD83C\uDFAC #bts #creator",
                9800,
                142,
                640,
                2200,
                "1 day ago",
                mixed3));

        posts.add(new Post(
                "alex_neo",
                portrait("men", 32),
                false,
                "Downtown",
                false,
                "Street style edit #fashion #pagetime",
                7450,
                98,
                410,
                1320,
                "2 days ago",
                images("1062", "1069", "1074")));

        List<Media> mixed4 = images("1011", "1025");
        mixed4.add(1, video("1036"));
        posts.add(new Post(
                "nova.pix",
                portrait("women", 44),
                true,
                "nova.pix \u00B7 Original audio",
                true,
                "Weekend reel dump \uD83D\uDCF8 #reels #weekend",
                22100,
                360,
                1500,
                6800,
                "3 days ago",
                mixed4));

        posts.add(new Post(
                "luna.wave",
                portrait("women", 21),
                false,
                "Home Studio",
                false,
                "Soft light, soft music \uD83C\uDFB6 #studio #aesthetic",
                4120,
                55,
                220,
                890,
                "4 days ago",
                images("1043", "1050", "160", "1018")));
    }

    public void onListScrolled(LinearLayoutManager manager) {
        layoutManager = manager;
        if (layoutManager != null && (attachedAdapterPosition < 0 || !isVideoMostlyVisible())) {
            int first = layoutManager.findFirstVisibleItemPosition();
            int last = layoutManager.findLastVisibleItemPosition();
            for (int pos = first; pos <= last; pos++) {
                View view = layoutManager.findViewByPosition(pos);
                if (view == null || view.getHeight() <= 0) {
                    continue;
                }
                Rect rect = new Rect();
                if (!view.getGlobalVisibleRect(rect) || rect.height() * 2 < view.getHeight()) {
                    continue;
                }
                ViewParent parent = view.getParent();
                if (parent instanceof RecyclerView) {
                    RecyclerView.ViewHolder vh = ((RecyclerView) parent).findViewHolderForAdapterPosition(pos);
                    if (vh instanceof PostHolder) {
                        PostHolder ph = (PostHolder) vh;
                        int postIdx = pos - HEADER_COUNT;
                        if (postIdx >= 0 && postIdx < posts.size()) {
                            Post p = posts.get(postIdx);
                            int page = ph.imagePager.getCurrentItem();
                            if (page >= 0 && page < p.media.size() && p.media.get(page).isVideo()) {
                                attachVideoPage(ph, p.media.get(page));
                                return;
                            }
                        }
                    }
                }
            }
        }
        refreshPlayback();
    }

    public void setPlaybackAllowed(boolean allowed) {
        playbackAllowed = allowed;
        refreshPlayback();
    }

    public void releasePlayer() {
        detachPlayer();
        if (player != null) {
            player.release();
            player = null;
            loadedVideoUrl = null;
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return TYPE_STORIES;
        }
        if (position == 1) {
            return TYPE_BANNERS;
        }
        return TYPE_POST;
    }

    @Override
    public int getItemCount() {
        return posts.size() + HEADER_COUNT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_STORIES) {
            return new StoriesHolder(inflater.inflate(R.layout.item_short_stories, parent, false));
        }
        if (viewType == TYPE_BANNERS) {
            return new BannersHolder(inflater.inflate(R.layout.item_short_banners, parent, false));
        }
        return new PostHolder(inflater.inflate(R.layout.item_short_post, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof StoriesHolder) {
            ((StoriesHolder) holder).bind(stories);
        } else if (holder instanceof BannersHolder) {
            ((BannersHolder) holder).bind(banners);
        } else if (holder instanceof PostHolder) {
            ((PostHolder) holder).bind(posts.get(position - HEADER_COUNT));
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
        if (holder instanceof BannersHolder) {
            BannersHolder bannersHolder = (BannersHolder) holder;
            if (bannersHolder.pageCallback != null) {
                bannersHolder.pager.unregisterOnPageChangeCallback(bannersHolder.pageCallback);
                bannersHolder.pageCallback = null;
            }
        } else if (holder instanceof PostHolder) {
            PostHolder postHolder = (PostHolder) holder;
            if (postHolder.pageCallback != null) {
                postHolder.imagePager.unregisterOnPageChangeCallback(postHolder.pageCallback);
                postHolder.pageCallback = null;
            }
            if (postHolder.boundPosition == attachedAdapterPosition) {
                detachPlayer();
            }
        }
    }

    private void refreshPlayback() {
        if (player == null) {
            return;
        }
        boolean play = playbackAllowed && !userPaused && isVideoMostlyVisible();
        player.setPlayWhenReady(play);
        updatePlayIcon();
    }

    private boolean isVideoMostlyVisible() {
        if (layoutManager == null || attachedAdapterPosition < 0 || attachedPlayerView == null) {
            return false;
        }
        View view = layoutManager.findViewByPosition(attachedAdapterPosition);
        if (view == null) {
            return false;
        }
        Rect rect = new Rect();
        if (!view.getGlobalVisibleRect(rect) || view.getHeight() <= 0) {
            return false;
        }
        return rect.height() * 2 >= view.getHeight();
    }

    private void togglePlayback() {
        if (player == null) {
            return;
        }
        userPaused = player.getPlayWhenReady();
        refreshPlayback();
    }

    private void updatePlayIcon() {
        if (playIconView == null) {
            return;
        }
        boolean playing = player != null && player.getPlayWhenReady();
        playIconView.setVisibility(playing ? View.GONE : View.VISIBLE);
    }

    private void detachPlayer() {
        if (playIconView != null) {
            playIconView.setVisibility(View.GONE);
        }
        playIconView = null;
        if (attachedPlayerView != null) {
            attachedPlayerView.setPlayer(null);
            attachedPlayerView = null;
        }
        videoPoster = null;
        attachedAdapterPosition = -1;
        if (player != null) {
            player.setPlayWhenReady(false);
        }
    }

    private void ensurePlayer(android.content.Context context, String url) {
        if (player != null && url.equals(loadedVideoUrl)) {
            return;
        }
        if (player != null) {
            player.release();
            player = null;
        }
        loadedVideoUrl = url;
        player = new SimpleExoPlayer.Builder(context).build();
        player.setMediaItem(MediaItem.fromUri(url));
        player.setRepeatMode(Player.REPEAT_MODE_ONE);
        player.setVolume(muted ? 0f : 1f);
        player.addListener(new Player.EventListener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (videoPoster != null) {
                    videoPoster.setVisibility(state == Player.STATE_READY ? View.GONE : View.VISIBLE);
                }
                updatePlayIcon();
            }

            @Override
            public void onPlayerError(ExoPlaybackException error) {
                if (player != null && !"asset:///loginvideo.mp4".equals(loadedVideoUrl)) {
                    loadedVideoUrl = "asset:///loginvideo.mp4";
                    player.setMediaItem(MediaItem.fromUri(loadedVideoUrl));
                    player.prepare();
                    refreshPlayback();
                    return;
                }
                if (videoPoster != null) {
                    videoPoster.setVisibility(View.VISIBLE);
                }
                updatePlayIcon();
            }
        });
        player.prepare();
    }

    private void attachVideoPage(PostHolder holder, Media media) {
        View pagerChild = holder.imagePager.getChildAt(0);
        if (!(pagerChild instanceof RecyclerView)) {
            return;
        }
        int page = holder.imagePager.getCurrentItem();
        RecyclerView.ViewHolder pageHolder =
                ((RecyclerView) pagerChild).findViewHolderForAdapterPosition(page);
        if (pageHolder == null) {
            holder.imagePager.post(new Runnable() {
                @Override
                public void run() {
                    if (holder.boundPosition >= HEADER_COUNT) {
                        attachVideoPageRetry(holder, media);
                    }
                }
            });
            return;
        }
        PlayerView pagePlayer = pageHolder.itemView.findViewById(R.id.shortPagePlayer);
        ImageView poster = pageHolder.itemView.findViewById(R.id.shortPagePoster);
        if (pagePlayer == null) {
            return;
        }
        ensurePlayer(holder.itemView.getContext(), media.url);
        if (attachedPlayerView != null && attachedPlayerView != pagePlayer) {
            attachedPlayerView.setPlayer(null);
        }
        pagePlayer.setPlayer(player);
        pagePlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePlayback();
            }
        });
        attachedPlayerView = pagePlayer;
        attachedAdapterPosition = holder.boundPosition;
        videoPoster = poster;
        playIconView = holder.playIcon;
        holder.playIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePlayback();
            }
        });
        if (player.getPlaybackState() == Player.STATE_READY) {
            poster.setVisibility(View.GONE);
        } else if (poster != null) {
            poster.setVisibility(View.VISIBLE);
        }
        holder.mute.setImageResource(muted
                ? R.drawable.ic_short_volume_off
                : R.drawable.ic_short_volume_on);
        refreshPlayback();
    }

    private void attachVideoPageRetry(PostHolder holder, Media media) {
        View pagerChild = holder.imagePager.getChildAt(0);
        if (!(pagerChild instanceof RecyclerView)) {
            return;
        }
        int page = holder.imagePager.getCurrentItem();
        RecyclerView.ViewHolder pageHolder =
                ((RecyclerView) pagerChild).findViewHolderForAdapterPosition(page);
        if (pageHolder != null) {
            attachVideoPage(holder, media);
        }
    }

    private void showPage(final PostHolder holder, final Post post) {
        int page = holder.imagePager.getCurrentItem();
        if (page < 0 || page >= post.media.size()) {
            return;
        }
        final Media media = post.media.get(page);
        updateChrome(holder, post, page);
        if (media.isVideo()) {
            holder.mute.setVisibility(View.VISIBLE);
            holder.imagePager.post(new Runnable() {
                @Override
                public void run() {
                    int current = holder.imagePager.getCurrentItem();
                    if (current >= 0 && current < post.media.size()
                            && post.media.get(current).isVideo()) {
                        attachVideoPage(holder, post.media.get(current));
                    }
                }
            });
        } else {
            holder.mute.setVisibility(View.GONE);
            holder.playIcon.setVisibility(View.GONE);
            if (holder.boundPosition == attachedAdapterPosition) {
                detachPlayer();
            }
        }
    }

    private void updateChrome(final PostHolder holder, final Post post, int page) {
        int count = post.media.size();
        if (count <= 1) {
            holder.pageBadge.setVisibility(View.GONE);
            holder.dots.setVisibility(View.GONE);
            return;
        }
        holder.pageBadge.setVisibility(View.VISIBLE);
        holder.pageBadge.setText((page + 1) + "/" + count);
        holder.dots.setVisibility(View.VISIBLE);
        if (holder.dots.getChildCount() != count) {
            holder.dots.removeAllViews();
            int size = dp(holder.dots, 6);
            int gap = dp(holder.dots, 5);
            for (int i = 0; i < count; i++) {
                final int index = i;
                View dot = new View(holder.dots.getContext());
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
                if (i > 0) {
                    params.leftMargin = gap;
                }
                dot.setLayoutParams(params);
                dot.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        holder.imagePager.setCurrentItem(index, true);
                    }
                });
                holder.dots.addView(dot);
            }
        }
        for (int i = 0; i < holder.dots.getChildCount(); i++) {
            holder.dots.getChildAt(i).setBackgroundResource(
                    i == page ? R.drawable.bg_short_dot_active : R.drawable.bg_short_dot);
        }
    }

    private void bindFollow(TextView follow, Post post) {
        if (post.following) {
            follow.setText(R.string.short_following);
            follow.setTextColor(0xFFB0B0B0);
            follow.setBackgroundResource(R.drawable.bg_short_follow_active);
        } else {
            follow.setText(R.string.short_follow);
            follow.setTextColor(ContextCompat.getColor(follow.getContext(), R.color.short_follow_text));
            follow.setBackgroundResource(R.drawable.bg_short_follow);
        }
    }

    private void showPostMenu(View anchor, final Post post) {
        View content = LayoutInflater.from(anchor.getContext())
                .inflate(R.layout.popup_short_post_menu, null, false);
        final PopupWindow popup = new PopupWindow(
                content,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(anchor, 10));

        content.findViewById(R.id.menuSavePost).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popup.dismiss();
                Toast.makeText(v.getContext(), R.string.short_post_saved, Toast.LENGTH_SHORT).show();
            }
        });
        content.findViewById(R.id.menuGoToAccount).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popup.dismiss();
                Toast.makeText(v.getContext(), post.name, Toast.LENGTH_SHORT).show();
            }
        });
        content.findViewById(R.id.menuBlock).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popup.dismiss();
                Toast.makeText(v.getContext(), R.string.user_blocked_successfully, Toast.LENGTH_SHORT).show();
            }
        });

        content.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int popupWidth = content.getMeasuredWidth();
        int xOff = anchor.getWidth() - popupWidth;
        popup.showAsDropDown(anchor, xOff, dp(anchor, 4), Gravity.START);
    }

    private void bindCounts(PostHolder holder, Post post) {
        bindCounts(holder, post, false);
    }

    private void bindCounts(PostHolder holder, Post post, boolean animate) {
        ViewGroup actions = holder.itemView.findViewById(R.id.shortActions);
        if (animate && actions != null) {
            AutoTransition transition = new AutoTransition();
            transition.setDuration(180);
            TransitionManager.beginDelayedTransition(actions, transition);
        }

        int likeColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.short_action_like);
        int commentColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.short_action_comment);
        int repostColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.short_action_repost);
        int sendColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.short_action_send);
        int defaultColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.short_text);

        holder.like.setImageResource(post.liked
                ? R.drawable.ic_short_heart_filled
                : R.drawable.ic_short_heart);
        holder.like.clearColorFilter();
        setActionCount(holder.like, holder.likeCount, post.liked, formatCompact(post.likes), likeColor);

        if (post.commentSelected) {
            holder.comment.setColorFilter(commentColor, PorterDuff.Mode.SRC_IN);
        } else {
            holder.comment.setColorFilter(defaultColor, PorterDuff.Mode.SRC_IN);
        }
        setActionCount(holder.comment, holder.commentCount, post.commentSelected,
                formatCompact(post.comments), commentColor);

        if (post.reposted) {
            holder.repost.setColorFilter(repostColor, PorterDuff.Mode.SRC_IN);
        } else {
            holder.repost.setColorFilter(defaultColor, PorterDuff.Mode.SRC_IN);
        }
        setActionCount(holder.repost, holder.repostCount, post.reposted,
                formatCompact(post.reposts), repostColor);

        if (post.sendSelected) {
            holder.sent.setColorFilter(sendColor, PorterDuff.Mode.SRC_IN);
        } else {
            holder.sent.setColorFilter(defaultColor, PorterDuff.Mode.SRC_IN);
        }
        setActionCount(holder.sent, holder.sentCount, post.sendSelected,
                formatCompact(post.sends), sendColor);
    }

    private void setActionCount(ImageView icon, TextView countView, boolean selected,
                                String countText, int selectedColor) {
        ViewGroup.MarginLayoutParams iconLp = (ViewGroup.MarginLayoutParams) icon.getLayoutParams();
        if (selected) {
            countView.setText(countText);
            countView.setTextColor(selectedColor);
            countView.setVisibility(View.VISIBLE);
            iconLp.setMarginEnd(dp(icon, 1));
        } else {
            countView.setVisibility(View.GONE);
            iconLp.setMarginEnd(dp(icon, 12));
        }
        icon.setLayoutParams(iconLp);
    }

    private String formatCompact(int count) {
        if (count >= 1000000) {
            return trimNumber(count / 1000000f) + "M";
        }
        if (count >= 100000) {
            return trimNumber(count / 100000f) + "L";
        }
        if (count >= 1000) {
            return trimNumber(count / 1000f) + "K";
        }
        return NumberFormat.getIntegerInstance(Locale.US).format(count);
    }

    private String trimNumber(float value) {
        if (value == (int) value) {
            return String.valueOf((int) value);
        }
        return String.format(Locale.US, "%.1f", value);
    }

    private CharSequence buildCaption(android.content.Context context, String username, String caption) {
        String full = username + "  " + caption;
        SpannableString text = new SpannableString(full);
        text.setSpan(new StyleSpan(Typeface.BOLD), 0, username.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int color = ContextCompat.getColor(context, R.color.short_hashtag);
        int index = 0;
        while (index < full.length()) {
            int hash = full.indexOf('#', index);
            if (hash < 0) {
                break;
            }
            int end = hash + 1;
            while (end < full.length() && !Character.isWhitespace(full.charAt(end))) {
                end++;
            }
            text.setSpan(new ForegroundColorSpan(color), hash, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            index = end;
        }
        return text;
    }

    private void lockParentForHorizontalSwipe(final ViewPager2 pager) {
        pager.post(new Runnable() {
            @Override
            public void run() {
                final View child = pager.getChildAt(0);
                if (child == null) {
                    return;
                }
                child.setOnTouchListener(new View.OnTouchListener() {
                    float downX;
                    float downY;

                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        switch (event.getActionMasked()) {
                            case MotionEvent.ACTION_DOWN:
                                downX = event.getX();
                                downY = event.getY();
                                v.getParent().requestDisallowInterceptTouchEvent(true);
                                break;
                            case MotionEvent.ACTION_MOVE:
                                float dx = Math.abs(event.getX() - downX);
                                float dy = Math.abs(event.getY() - downY);
                                v.getParent().requestDisallowInterceptTouchEvent(dx > dy);
                                break;
                            default:
                                v.getParent().requestDisallowInterceptTouchEvent(false);
                                break;
                        }
                        return false;
                    }
                });
            }
        });
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    private static String portrait(String gender, int id) {
        return "https://randomuser.me/api/portraits/" + gender + "/" + id + ".jpg";
    }

    private static List<Media> images(String... ids) {
        List<Media> list = new ArrayList<>();
        for (String id : ids) {
            list.add(new Media(Media.IMAGE, "https://picsum.photos/id/" + id + "/900/1200", null));
        }
        return list;
    }

    private static Media video(String thumbId) {
        return new Media(Media.VIDEO, VIDEO_URL, "https://picsum.photos/id/" + thumbId + "/900/1200");
    }

    private class StoriesHolder extends RecyclerView.ViewHolder {
        private final RecyclerView list;

        StoriesHolder(@NonNull View itemView) {
            super(itemView);
            list = itemView.findViewById(R.id.shortStoryList);
            list.setLayoutManager(new LinearLayoutManager(
                    itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
            list.setNestedScrollingEnabled(false);
            if (list.getItemDecorationCount() == 0) {
                final int gap = dp(itemView, 10);
                list.addItemDecoration(new RecyclerView.ItemDecoration() {
                    @Override
                    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                        int pos = parent.getChildAdapterPosition(view);
                        outRect.left = pos == 0 ? dp(view, 12) : gap;
                        RecyclerView.Adapter adapter = parent.getAdapter();
                        if (adapter != null && pos == adapter.getItemCount() - 1) {
                            outRect.right = dp(view, 12);
                        } else {
                            outRect.right = 0;
                        }
                    }
                });
            }
        }

        void bind(List<Story> storyList) {
            if (list.getAdapter() == null) {
                list.setAdapter(new StoryAdapter(storyList, onStoryClickListener));
            } else {
                ((StoryAdapter) list.getAdapter()).setListener(onStoryClickListener);
            }
        }
    }

    private class BannersHolder extends RecyclerView.ViewHolder {
        final ViewPager2 pager;
        final LinearLayout dots;
        ViewPager2.OnPageChangeCallback pageCallback;
        int selectedPage;

        BannersHolder(@NonNull View itemView) {
            super(itemView);
            pager = itemView.findViewById(R.id.shortBannerPager);
            dots = itemView.findViewById(R.id.shortBannerDots);
        }

        void bind(final List<Banner> bannerList) {
            if (pageCallback != null) {
                pager.unregisterOnPageChangeCallback(pageCallback);
                pageCallback = null;
            }
            pager.setAdapter(new BannerPagerAdapter(bannerList));
            pager.setUserInputEnabled(bannerList.size() > 1);
            if (bannerList.size() > 1) {
                lockParentForHorizontalSwipe(pager);
            }
            pageCallback = new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    selectedPage = position;
                    updateBannerDots(pager, dots, bannerList.size(), position);
                }
            };
            pager.registerOnPageChangeCallback(pageCallback);
            if (selectedPage >= bannerList.size()) {
                selectedPage = 0;
            }
            pager.setCurrentItem(selectedPage, false);
            updateBannerDots(pager, dots, bannerList.size(), selectedPage);
        }
    }

    private void updateBannerDots(final ViewPager2 pager, final LinearLayout dots,
                                  final int count, final int selected) {
        if (count <= 1) {
            dots.setVisibility(View.GONE);
            return;
        }
        dots.setVisibility(View.VISIBLE);
        if (dots.getChildCount() != count) {
            dots.removeAllViews();
            int size = dp(dots, 6);
            int gap = dp(dots, 6);
            for (int i = 0; i < count; i++) {
                final int index = i;
                View dot = new View(dots.getContext());
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
                if (i > 0) {
                    params.leftMargin = gap;
                }
                dot.setLayoutParams(params);
                dot.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        pager.setCurrentItem(index, true);
                    }
                });
                dots.addView(dot);
            }
        }
        for (int i = 0; i < dots.getChildCount(); i++) {
            View dot = dots.getChildAt(i);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) dot.getLayoutParams();
            params.width = dp(dots, 6);
            params.height = dp(dots, 6);
            if (i > 0) {
                params.leftMargin = dp(dots, 6);
            }
            dot.setLayoutParams(params);
            dot.setBackgroundResource(i == selected
                    ? R.drawable.bg_short_banner_dot_active
                    : R.drawable.bg_short_banner_dot);
        }
    }

    private class PostHolder extends RecyclerView.ViewHolder {
        final View avatarRing;
        final RoundedImageView avatar;
        final TextView name;
        final ImageView verified;
        final View subtitleRow;
        final ImageView audioIcon;
        final TextView subtitle;
        final TextView follow;
        final ImageView more;
        final ViewPager2 imagePager;
        final ImageView playIcon;
        final ImageView mute;
        final LinearLayout dots;
        final TextView pageBadge;
        final ImageView centerHeart;
        final ImageView like;
        final TextView likeCount;
        final ImageView comment;
        final TextView commentCount;
        final ImageView repost;
        final TextView repostCount;
        final ImageView sent;
        final TextView sentCount;
        final View gift;
        final TextView caption;
        final TextView comments;
        final TextView time;
        ViewPager2.OnPageChangeCallback pageCallback;
        int boundPosition = RecyclerView.NO_POSITION;

        PostHolder(@NonNull View itemView) {
            super(itemView);
            avatarRing = itemView.findViewById(R.id.shortAvatarRing);
            avatar = itemView.findViewById(R.id.shortAvatar);
            name = itemView.findViewById(R.id.shortName);
            verified = itemView.findViewById(R.id.shortVerified);
            subtitleRow = itemView.findViewById(R.id.shortSubtitleRow);
            audioIcon = itemView.findViewById(R.id.shortAudioIcon);
            subtitle = itemView.findViewById(R.id.shortSubtitle);
            follow = itemView.findViewById(R.id.shortFollow);
            more = itemView.findViewById(R.id.shortMore);
            imagePager = itemView.findViewById(R.id.shortImagePager);
            playIcon = itemView.findViewById(R.id.shortPlay);
            mute = itemView.findViewById(R.id.shortMute);
            dots = itemView.findViewById(R.id.shortDots);
            pageBadge = itemView.findViewById(R.id.shortPageBadge);
            centerHeart = itemView.findViewById(R.id.shortCenterHeart);
            like = itemView.findViewById(R.id.shortLike);
            likeCount = itemView.findViewById(R.id.shortLikeCount);
            comment = itemView.findViewById(R.id.shortComment);
            commentCount = itemView.findViewById(R.id.shortCommentCount);
            repost = itemView.findViewById(R.id.shortRepost);
            repostCount = itemView.findViewById(R.id.shortRepostCount);
            sent = itemView.findViewById(R.id.shortSent);
            sentCount = itemView.findViewById(R.id.shortSentCount);
            gift = itemView.findViewById(R.id.shortGift);
            caption = itemView.findViewById(R.id.shortCaption);
            comments = itemView.findViewById(R.id.shortComments);
            time = itemView.findViewById(R.id.shortTime);
        }

        void bind(final Post post) {
            boundPosition = getBindingAdapterPosition();
            avatarRing.setBackground(AppUtils.createStoryGradientRing(itemView.getContext(), 12f));
            Glide.with(avatar)
                    .load(post.avatarUrl)
                    .apply(new RequestOptions()
                            .centerCrop()
                            .placeholder(R.drawable.bg_short_avatar_placeholder)
                            .error(R.drawable.bg_short_avatar_placeholder))
                    .into(avatar);
            name.setText(post.name);
            verified.setVisibility(post.verified ? View.VISIBLE : View.GONE);
            if (post.subtitle == null || post.subtitle.length() == 0) {
                subtitleRow.setVisibility(View.GONE);
            } else {
                subtitleRow.setVisibility(View.VISIBLE);
                subtitle.setText(post.subtitle);
                audioIcon.setVisibility(post.audio ? View.VISIBLE : View.GONE);
            }
            bindFollow(follow, post);
            follow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    post.following = !post.following;
                    bindFollow(follow, post);
                }
            });
            more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showPostMenu(v, post);
                }
            });
            caption.setText(buildCaption(itemView.getContext(), post.name, post.caption));
            time.setText(post.timeAgo);
            bindCounts(this, post, false);
            like.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    post.liked = !post.liked;
                    post.likes += post.liked ? 1 : -1;
                    if (post.likes < 0) {
                        post.likes = 0;
                    }
                    bindCounts(PostHolder.this, post, true);
                    if (post.liked) {
                        animateCenterHeart(centerHeart);
                    }
                }
            });
            View.OnClickListener commentClick = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!post.commentSelected) {
                        post.commentSelected = true;
                        bindCounts(PostHolder.this, post, true);
                    }
                    showCommentsBottomSheet(v.getContext(), post, PostHolder.this);
                }
            };
            comment.setOnClickListener(commentClick);
            commentCount.setOnClickListener(commentClick);
            comments.setOnClickListener(commentClick);
            View.OnClickListener sendClick = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!post.sendSelected) {
                        post.sendSelected = true;
                        bindCounts(PostHolder.this, post, true);
                    }
                    showShareBottomSheet(v.getContext(), post, PostHolder.this);
                }
            };
            sent.setOnClickListener(sendClick);
            sentCount.setOnClickListener(sendClick);
            gift.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showGiftBottomSheet(v.getContext(), post);
                }
            });
            View.OnClickListener repostClick = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    post.reposted = !post.reposted;
                    post.reposts += post.reposted ? 1 : -1;
                    if (post.reposts < 0) {
                        post.reposts = 0;
                    }
                    bindCounts(PostHolder.this, post, true);
                    Toast.makeText(v.getContext(),
                            post.reposted ? "Reposted" : "Removed repost",
                            Toast.LENGTH_SHORT).show();
                }
            };
            repost.setOnClickListener(repostClick);
            repostCount.setOnClickListener(repostClick);
            likeCount.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    like.performClick();
                }
            });
            final GestureDetector doubleTapDetector = new GestureDetector(itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDoubleTap(MotionEvent e) {
                            if (!post.liked) {
                                post.liked = true;
                                post.likes += 1;
                                bindCounts(PostHolder.this, post, true);
                            }
                            animateCenterHeart(centerHeart);
                            return true;
                        }
                    });
            View pagerChild = imagePager.getChildAt(0);
            if (pagerChild != null) {
                pagerChild.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        doubleTapDetector.onTouchEvent(event);
                        return false;
                    }
                });
            }
            mute.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    muted = !muted;
                    if (player != null) {
                        player.setVolume(muted ? 0f : 1f);
                    }
                    mute.setImageResource(muted
                            ? R.drawable.ic_short_volume_off
                            : R.drawable.ic_short_volume_on);
                }
            });
            if (post.comments > 0) {
                comments.setVisibility(View.VISIBLE);
                comments.setText(itemView.getContext().getString(
                        R.string.short_view_comments, post.comments));
            } else {
                comments.setVisibility(View.GONE);
            }

            imagePager.setAdapter(new MediaPagerAdapter(post.media));
            if (post.pageIndex >= 0 && post.pageIndex < post.media.size()) {
                imagePager.setCurrentItem(post.pageIndex, false);
            }
            if (pageCallback != null) {
                imagePager.unregisterOnPageChangeCallback(pageCallback);
            }
            pageCallback = new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    post.pageIndex = position;
                    showPage(PostHolder.this, post);
                }
            };
            imagePager.registerOnPageChangeCallback(pageCallback);
            imagePager.setUserInputEnabled(post.media.size() > 1);
            if (post.media.size() > 1) {
                lockParentForHorizontalSwipe(imagePager);
            }
            imagePager.post(new Runnable() {
                @Override
                public void run() {
                    showPage(PostHolder.this, post);
                }
            });
        }
    }

    private static class BannerPagerAdapter extends RecyclerView.Adapter<BannerPagerAdapter.Holder> {
        private final List<Banner> items;

        BannerPagerAdapter(List<Banner> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_short_banner_page, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            /*final float radius = 14f * holder.image.getResources().getDisplayMetrics().density;
            holder.image.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });*/
            holder.image.setClipToOutline(true);
            holder.image.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                          int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    v.invalidateOutline();
                }
            });
            Glide.with(holder.image)
                    .load(items.get(position).imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.bg_short_banner)
                    .into(holder.image);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final ImageView image;

            Holder(@NonNull View itemView) {
                super(itemView);
                image = itemView.findViewById(R.id.shortBannerImage);
            }
        }
    }

    private static class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.Holder> {
        private final List<Story> items;
        private OnStoryClickListener listener;

        StoryAdapter(List<Story> items, OnStoryClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        void setListener(OnStoryClickListener listener) {
            this.listener = listener;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_short_story, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            final Story story = items.get(position);
            final int pos = position;
            if (story.own) {
                // Light gray rounded border for Your Story (not purple)
                holder.ring.setBackgroundResource(R.drawable.bg_story_ring_own);
                Glide.with(holder.avatar).clear(holder.avatar);
                holder.avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
                int pad = dp(holder.avatar, 6);
                holder.avatar.setPadding(pad, pad, pad, pad);
                holder.avatar.setImageResource(R.drawable.logo_app);
            } else {
                holder.ring.setBackground(AppUtils.createStoryGradientRing(holder.itemView.getContext()));
                holder.avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                holder.avatar.setPadding(0, 0, 0, 0);
                Glide.with(holder.avatar)
                        .load(story.avatarUrl)
                        .centerCrop()
                        .placeholder(R.drawable.bg_story_avatar_clip)
                        .error(R.drawable.bg_story_avatar_clip)
                        .into(holder.avatar);
            }
            holder.live.setVisibility(story.live ? View.VISIBLE : View.GONE);
            holder.add.setVisibility(story.own ? View.VISIBLE : View.GONE);
            holder.name.setText(story.own
                    ? holder.itemView.getContext().getString(R.string.short_your_story)
                    : story.name);
            holder.name.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(), R.color.short_text));

            final String transitionName = StoryViewerActivity.TRANSITION_NAME + "_" + pos;
            holder.ring.setTransitionName(transitionName);

            // Separate on click function for Your Story and plus button
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    View shared = holder.ring != null ? holder.ring : v;
                    if (story.own) {
                        if (listener != null) {
                            listener.onYourStoryClick(shared, transitionName);
                        } else {
                            Toast.makeText(v.getContext(), "Your Story clicked", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if (listener != null) {
                            listener.onStoryClick(shared, transitionName, pos, story.name, story.avatarUrl, story.live);
                        } else {
                            Toast.makeText(v.getContext(), story.name + (story.live ? " (Live)" : ""), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

            holder.add.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onAddStoryClick();
                    } else {
                        Toast.makeText(v.getContext(), "Add Story clicked", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final View ring;
            final RoundedImageView avatar;
            final TextView live;
            final ImageView add;
            final TextView name;

            Holder(@NonNull View itemView) {
                super(itemView);
                ring = itemView.findViewById(R.id.shortStoryRing);
                avatar = itemView.findViewById(R.id.shortStoryAvatar);
                live = itemView.findViewById(R.id.shortLiveBadge);
                add = itemView.findViewById(R.id.shortAddStory);
                name = itemView.findViewById(R.id.shortStoryName);
            }
        }

        private static int dp(View view, int value) {
            return Math.round(value * view.getResources().getDisplayMetrics().density);
        }
    }

    private static class MediaPagerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int IMAGE = 0;
        private static final int VIDEO = 1;
        private final List<Media> items;

        MediaPagerAdapter(List<Media> items) {
            this.items = items;
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position).isVideo() ? VIDEO : IMAGE;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            if (viewType == VIDEO) {
                return new VideoHolder(inflater.inflate(R.layout.item_short_page_video, parent, false));
            }
            return new ImageHolder(inflater.inflate(R.layout.item_short_page_image, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            Media media = items.get(position);
            if (holder instanceof ImageHolder) {
                Glide.with(((ImageHolder) holder).image)
                        .load(media.url)
                        .centerCrop()
                        .placeholder(R.drawable.bg_short_image_placeholder)
                        .into(((ImageHolder) holder).image);
            } else if (holder instanceof VideoHolder) {
                Glide.with(((VideoHolder) holder).poster)
                        .load(media.thumb != null ? media.thumb : media.url)
                        .centerCrop()
                        .placeholder(R.drawable.bg_short_image_placeholder)
                        .into(((VideoHolder) holder).poster);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ImageHolder extends RecyclerView.ViewHolder {
            final ImageView image;

            ImageHolder(@NonNull View itemView) {
                super(itemView);
                image = (ImageView) itemView;
            }
        }

        static class VideoHolder extends RecyclerView.ViewHolder {
            final ImageView poster;
            final PlayerView playerView;

            VideoHolder(@NonNull View itemView) {
                super(itemView);
                poster = itemView.findViewById(R.id.shortPagePoster);
                playerView = itemView.findViewById(R.id.shortPagePlayer);
            }
        }
    }

    private static final class Story {
        final String name;
        final String avatarUrl;
        final boolean own;
        final boolean live;

        Story(String name, String avatarUrl, boolean own, boolean live) {
            this.name = name;
            this.avatarUrl = avatarUrl;
            this.own = own;
            this.live = live;
        }
    }

    private static final class Banner {
        final String id;
        final String title;
        final String imageUrl;
        final String linkUrl;

        Banner(String id, String title, String imageUrl, String linkUrl) {
            this.id = id;
            this.title = title;
            this.imageUrl = imageUrl;
            this.linkUrl = linkUrl;
        }
    }

    private static final class Media {
        static final String IMAGE = "image";
        static final String VIDEO = "video";
        final String type;
        final String url;
        final String thumb;

        Media(String type, String url, String thumb) {
            this.type = type;
            this.url = url;
            this.thumb = thumb;
        }

        boolean isVideo() {
            return VIDEO.equals(type);
        }
    }

    private static final class Post {
        final String name;
        final String avatarUrl;
        final boolean verified;
        final String subtitle;
        final boolean audio;
        final String caption;
        int likes;
        int comments;
        int reposts;
        int sends;
        final List<CommentItem> commentList = new ArrayList<>();
        final String timeAgo;
        final List<Media> media;
        boolean following;
        boolean liked;
        boolean commentSelected;
        boolean reposted;
        boolean sendSelected;
        int pageIndex;

        Post(String name, String avatarUrl, boolean verified, String subtitle, boolean audio,
             String caption, int likes, int comments, int reposts, int sends, String timeAgo,
             List<Media> media) {
            this.name = name;
            this.avatarUrl = avatarUrl;
            this.verified = verified;
            this.subtitle = subtitle;
            this.audio = audio;
            this.caption = caption;
            this.likes = likes;
            this.comments = comments;
            this.reposts = reposts;
            this.sends = sends;
            this.timeAgo = timeAgo;
            this.media = media;
            this.commentList.add(new CommentItem("tokyo_drift", portrait("men", 11), "2h ago",
                    "The neon reflections in the rain are magical! \uD83C\uDF03", 14, false));
            this.commentList.add(new CommentItem("street_lens", portrait("men", 22), "1h ago",
                    "Shinjuku vibe is top tier. What lens was this shot on? \uD83D\uDD25", 8, true));
            this.commentList.add(new CommentItem("elena_photo", portrait("women", 21), "45m ago",
                    "Stunning color grading! \u2728", 5, false));
        }
    }

    private void animateCenterHeart(final ImageView heart) {
        if (heart == null) {
            return;
        }
        heart.animate().cancel();
        heart.setVisibility(View.VISIBLE);
        heart.setAlpha(0f);
        heart.setScaleX(0.4f);
        heart.setScaleY(0.4f);
        heart.animate()
                .alpha(1f)
                .scaleX(1.15f)
                .scaleY(1.15f)
                .setDuration(180)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        heart.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(90)
                                .withEndAction(new Runnable() {
                                    @Override
                                    public void run() {
                                        heart.animate()
                                                .alpha(0f)
                                                .scaleX(0.8f)
                                                .scaleY(0.8f)
                                                .setStartDelay(320)
                                                .setDuration(220)
                                                .setListener(new AnimatorListenerAdapter() {
                                                    @Override
                                                    public void onAnimationEnd(Animator animation) {
                                                        heart.setVisibility(View.GONE);
                                                        heart.animate().setListener(null);
                                                    }
                                                })
                                                .start();
                                    }
                                })
                                .start();
                    }
                })
                .start();
    }

    private void showCommentsBottomSheet(final android.content.Context context, final Post post,
                                         final PostHolder postHolder) {
        final BottomSheetDialog dialog = new BottomSheetDialog(context, R.style.Bottom_StreamDialog);
        View sheet = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_comments, null);
        dialog.setContentView(sheet);

        final TextView title = sheet.findViewById(R.id.txtCommentsTitle);
        ImageView close = sheet.findViewById(R.id.btnCloseComments);
        final RecyclerView recycler = sheet.findViewById(R.id.recyclerComments);
        final EditText editComment = sheet.findViewById(R.id.editComment);
        ImageView btnSend = sheet.findViewById(R.id.btnSendComment);

        title.setText("Comments (" + post.comments + ")");
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        recycler.setLayoutManager(new LinearLayoutManager(context));
        final CommentsSheetAdapter commentsAdapter = new CommentsSheetAdapter(post.commentList);
        recycler.setAdapter(commentsAdapter);

        Runnable submitComment = new Runnable() {
            @Override
            public void run() {
                String text = editComment.getText().toString().trim();
                if (text.isEmpty()) {
                    return;
                }
                post.commentList.add(0, new CommentItem("You", null, "Just now", text, 0, false));
                post.comments += 1;
                post.commentSelected = true;
                commentsAdapter.notifyItemInserted(0);
                recycler.scrollToPosition(0);
                editComment.setText("");
                title.setText("Comments (" + post.comments + ")");
                bindCounts(postHolder, post, true);
                postHolder.comments.setVisibility(View.VISIBLE);
                postHolder.comments.setText(context.getString(R.string.short_view_comments, post.comments));
            }
        };

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitComment.run();
            }
        });
        editComment.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEND) {
                    submitComment.run();
                    return true;
                }
                return false;
            }
        });

        dialog.setOnShowListener(d -> {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        dialog.show();
    }

    private void showShareBottomSheet(final android.content.Context context, final Post post,
                                      final PostHolder postHolder) {
        final BottomSheetDialog dialog = new BottomSheetDialog(context, R.style.Bottom_StreamDialog);
        View sheet = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_share, null);
        dialog.setContentView(sheet);

        ImageView close = sheet.findViewById(R.id.btnCloseShare);
        EditText search = sheet.findViewById(R.id.editSearchFriends);
        RecyclerView recycler = sheet.findViewById(R.id.recyclerFriends);
        final TextView btnSend = sheet.findViewById(R.id.btnSendShare);

        close.setOnClickListener(v -> dialog.dismiss());

        final List<ShareFriend> allFriends = new ArrayList<>();
        allFriends.add(new ShareFriend("alex_design", "Alex Rivera", portrait("men", 44)));
        allFriends.add(new ShareFriend("sarah.j", "Sarah Jenkins", portrait("women", 65)));
        allFriends.add(new ShareFriend("kaito_jp", "Kaito Tanaka", portrait("men", 11)));
        allFriends.add(new ShareFriend("elena_nature", "Elena Rostova", portrait("women", 21)));
        allFriends.add(new ShareFriend("idiot__brothers", "Marcus & Leo", portrait("men", 32)));
        allFriends.add(new ShareFriend("tokyo_drift", "Kenji Sato", portrait("men", 22)));
        allFriends.add(new ShareFriend("mia_rose", "Mia Rose", portrait("women", 18)));
        allFriends.add(new ShareFriend("david_k", "David Kim", portrait("men", 51)));
        allFriends.add(new ShareFriend("sophia_l", "Sophia Lin", portrait("women", 33)));

        final Set<String> selected = new HashSet<>();
        final ShareFriendsAdapter shareAdapter = new ShareFriendsAdapter(allFriends, selected, new Runnable() {
            @Override
            public void run() {
                int count = selected.size();
                if (count == 0) {
                    btnSend.setText("Send");
                    btnSend.setAlpha(0.6f);
                } else {
                    btnSend.setText("Send to " + count + (count == 1 ? " friend" : " friends"));
                    btnSend.setAlpha(1.0f);
                }
            }
        });
        btnSend.setAlpha(0.6f);
        recycler.setLayoutManager(new GridLayoutManager(context, 3));
        recycler.setAdapter(shareAdapter);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                shareAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selected.isEmpty()) {
                    Toast.makeText(context, "Select at least one friend", Toast.LENGTH_SHORT).show();
                    return;
                }
                int count = selected.size();
                post.sends += count;
                post.sendSelected = true;
                bindCounts(postHolder, post, true);
                Toast.makeText(context, "Sent to " + count + (count == 1 ? " friend" : " friends"), Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        dialog.setOnShowListener(d -> {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        dialog.show();
    }

    private void showGiftBottomSheet(final android.content.Context context, final Post post) {
        final BottomSheetDialog dialog = new BottomSheetDialog(context, R.style.Bottom_StreamDialog);
        View sheet = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_short_gift, null);
        dialog.setContentView(sheet);

        ImageView close = sheet.findViewById(R.id.btnCloseGift);
        final TextView balanceView = sheet.findViewById(R.id.txtShortGiftBalance);
        RecyclerView recycler = sheet.findViewById(R.id.recyclerShortGifts);
        TextView btnSend = sheet.findViewById(R.id.btnSendShortGift);

        close.setOnClickListener(v -> dialog.dismiss());

        final List<GiftOption> giftOptions = new ArrayList<>();
        giftOptions.add(new GiftOption("Rose", 10, R.drawable.ic_pk_live_heart));
        giftOptions.add(new GiftOption("Love", 25, R.drawable.ic_stream_ended_heart));
        giftOptions.add(new GiftOption("Diamond", 50, R.drawable.diamond));
        giftOptions.add(new GiftOption("Gems", 100, R.drawable.gems));
        giftOptions.add(new GiftOption("Gift Box", 200, R.drawable.ic_pk_live_gift));
        giftOptions.add(new GiftOption("Super Gift", 500, R.drawable.gift));

        final ShortGiftAdapter giftAdapter = new ShortGiftAdapter(giftOptions);
        recycler.setLayoutManager(new GridLayoutManager(context, 3));
        recycler.setAdapter(giftAdapter);

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GiftOption chosen = giftAdapter.getSelectedGift();
                if (chosen == null) {
                    Toast.makeText(context, "Select a gift", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(context, "Sent " + chosen.name + " (" + chosen.cost + " gems) to " + post.name,
                        Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        dialog.setOnShowListener(d -> {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        dialog.show();
    }

    private static final class CommentItem {
        final String username;
        final String avatarUrl;
        final String timeAgo;
        final String text;
        int likes;
        boolean liked;

        CommentItem(String username, String avatarUrl, String timeAgo, String text, int likes, boolean liked) {
            this.username = username;
            this.avatarUrl = avatarUrl;
            this.timeAgo = timeAgo;
            this.text = text;
            this.likes = likes;
            this.liked = liked;
        }
    }

    private static class CommentsSheetAdapter extends RecyclerView.Adapter<CommentsSheetAdapter.Holder> {
        private final List<CommentItem> items;

        CommentsSheetAdapter(List<CommentItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment_row, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            final CommentItem item = items.get(position);
            holder.username.setText(item.username);
            holder.time.setText(item.timeAgo);
            holder.text.setText(item.text);
            if (item.avatarUrl != null) {
                Glide.with(holder.avatar).load(item.avatarUrl).circleCrop()
                        .placeholder(R.drawable.bg_short_avatar_placeholder).into(holder.avatar);
            } else {
                holder.avatar.setImageResource(R.drawable.logo_app);
            }
            bindHeart(holder, item);
            holder.likeLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    item.liked = !item.liked;
                    item.likes += item.liked ? 1 : -1;
                    if (item.likes < 0) item.likes = 0;
                    bindHeart(holder, item);
                }
            });
        }

        private void bindHeart(Holder holder, CommentItem item) {
            holder.heart.setImageResource(item.liked ? R.drawable.ic_short_heart_filled : R.drawable.ic_short_heart);
            holder.heart.setColorFilter(item.liked ? 0xFFFF2D55 : 0xFFA1A1AA);
            holder.likeCount.setText(item.likes > 0 ? String.valueOf(item.likes) : "");
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final RoundedImageView avatar;
            final TextView username;
            final TextView time;
            final TextView text;
            final View likeLayout;
            final ImageView heart;
            final TextView likeCount;

            Holder(@NonNull View itemView) {
                super(itemView);
                avatar = itemView.findViewById(R.id.commentAvatar);
                username = itemView.findViewById(R.id.commentUsername);
                time = itemView.findViewById(R.id.commentTime);
                text = itemView.findViewById(R.id.commentText);
                likeLayout = itemView.findViewById(R.id.commentLikeLayout);
                heart = itemView.findViewById(R.id.commentHeart);
                likeCount = itemView.findViewById(R.id.commentLikeCount);
            }
        }
    }

    private static final class ShareFriend {
        final String username;
        final String fullName;
        final String avatarUrl;

        ShareFriend(String username, String fullName, String avatarUrl) {
            this.username = username;
            this.fullName = fullName;
            this.avatarUrl = avatarUrl;
        }
    }

    private static class ShareFriendsAdapter extends RecyclerView.Adapter<ShareFriendsAdapter.Holder> {
        private final List<ShareFriend> allItems;
        private final List<ShareFriend> filteredItems;
        private final Set<String> selected;
        private final Runnable onSelectionChanged;

        ShareFriendsAdapter(List<ShareFriend> items, Set<String> selected, Runnable onSelectionChanged) {
            this.allItems = items;
            this.filteredItems = new ArrayList<>(items);
            this.selected = selected;
            this.onSelectionChanged = onSelectionChanged;
        }

        void filter(String query) {
            filteredItems.clear();
            String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
            for (ShareFriend f : allItems) {
                if (q.isEmpty() || f.username.toLowerCase(Locale.US).contains(q)
                        || f.fullName.toLowerCase(Locale.US).contains(q)) {
                    filteredItems.add(f);
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_share_friend_cell, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull final Holder holder, int position) {
            final ShareFriend friend = filteredItems.get(position);
            holder.username.setText(friend.username);
            holder.realName.setText(friend.fullName);
            Glide.with(holder.avatar).load(friend.avatarUrl).centerCrop()
                    .placeholder(R.drawable.bg_short_avatar_placeholder).into(holder.avatar);

            boolean isSelected = selected.contains(friend.username);
            holder.cardContainer.setBackgroundResource(isSelected ? R.drawable.bg_share_friend_selected : 0);
            holder.check.setVisibility(isSelected ? View.VISIBLE : View.GONE);

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selected.contains(friend.username)) {
                        selected.remove(friend.username);
                    } else {
                        selected.add(friend.username);
                    }
                    notifyItemChanged(holder.getBindingAdapterPosition());
                    if (onSelectionChanged != null) {
                        onSelectionChanged.run();
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return filteredItems.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final View cardContainer;
            final RoundedImageView avatar;
            final ImageView check;
            final TextView username;
            final TextView realName;

            Holder(@NonNull View itemView) {
                super(itemView);
                cardContainer = itemView.findViewById(R.id.friendCardContainer);
                avatar = itemView.findViewById(R.id.friendAvatar);
                check = itemView.findViewById(R.id.friendSelectedCheck);
                username = itemView.findViewById(R.id.friendUsername);
                realName = itemView.findViewById(R.id.friendRealName);
            }
        }
    }

    private static final class GiftOption {
        final String name;
        final int cost;
        final int iconRes;

        GiftOption(String name, int cost, int iconRes) {
            this.name = name;
            this.cost = cost;
            this.iconRes = iconRes;
        }
    }

    private static class ShortGiftAdapter extends RecyclerView.Adapter<ShortGiftAdapter.Holder> {
        private final List<GiftOption> items;
        private int selectedPos = 0;

        ShortGiftAdapter(List<GiftOption> items) {
            this.items = items;
        }

        GiftOption getSelectedGift() {
            if (selectedPos >= 0 && selectedPos < items.size()) {
                return items.get(selectedPos);
            }
            return null;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_short_gift_cell, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull final Holder holder, int position) {
            GiftOption item = items.get(position);
            holder.icon.setImageResource(item.iconRes);
            holder.name.setText(item.name);
            holder.cost.setText(String.valueOf(item.cost));
            holder.container.setBackgroundResource(position == selectedPos
                    ? R.drawable.bg_pk_gift_card_selected
                    : R.drawable.bg_pk_gift_card);
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int prev = selectedPos;
                    selectedPos = holder.getBindingAdapterPosition();
                    if (prev >= 0) notifyItemChanged(prev);
                    if (selectedPos >= 0) notifyItemChanged(selectedPos);
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final View container;
            final ImageView icon;
            final TextView name;
            final TextView cost;

            Holder(@NonNull View itemView) {
                super(itemView);
                container = itemView.findViewById(R.id.giftCellContainer);
                icon = itemView.findViewById(R.id.giftIcon);
                name = itemView.findViewById(R.id.giftName);
                cost = itemView.findViewById(R.id.giftCost);
            }
        }
    }

}
