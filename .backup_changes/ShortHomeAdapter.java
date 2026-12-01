package com.app.pagetime.pagetime.home;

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
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.app.pagetime.R;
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

    public ShortHomeAdapter() {
        stories.add(new Story("Your Story", portrait("women", 44), true, false));
        stories.add(new Story("alex_neo", portrait("men", 32), false, true));
        stories.add(new Story("sarah", portrait("women", 65), false, true));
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
        List<Media> mixed = images("1074", "106", "164", "180");
        mixed.add(1, video("1074"));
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
                mixed));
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
    }

    public void onListScrolled(LinearLayoutManager manager) {
        layoutManager = manager;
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
            follow.setTextColor(0xFF000000);
            follow.setBackgroundResource(R.drawable.bg_short_follow_active);
        } else {
            follow.setText(R.string.short_follow);
            follow.setTextColor(0xFFFFFFFF);
            follow.setBackgroundResource(R.drawable.bg_short_follow);
        }
    }

    private void bindCounts(PostHolder holder, Post post) {
        holder.like.setImageResource(post.liked
                ? R.drawable.ic_short_heart_filled
                : R.drawable.ic_short_heart);
        holder.likeCount.setText(formatCompact(post.likes));
        holder.commentCount.setText(formatCompact(post.comments));
        holder.repostCount.setText(formatCompact(post.reposts));
        holder.sentCount.setText(formatCompact(post.sends));
    }

    private String formatCompact(int count) {
        if (count >= 1000000) {
            return trimNumber(count / 1000000f) + "M";
        }
        if (count >= 100000) {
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
        }

        void bind(List<Story> storyList) {
            if (list.getAdapter() == null) {
                list.setAdapter(new StoryAdapter(storyList));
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
            int height = dp(dots, 6);
            int inactive = dp(dots, 6);
            int active = dp(dots, 16);
            int gap = dp(dots, 6);
            for (int i = 0; i < count; i++) {
                final int index = i;
                View dot = new View(dots.getContext());
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        i == selected ? active : inactive, height);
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
            params.width = i == selected ? dp(dots, 16) : dp(dots, 6);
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
        final ImageView avatar;
        final TextView name;
        final ImageView verified;
        final View subtitleRow;
        final ImageView audioIcon;
        final TextView subtitle;
        final TextView follow;
        final ViewPager2 imagePager;
        final ImageView playIcon;
        final ImageView mute;
        final LinearLayout dots;
        final TextView pageBadge;
        final ImageView like;
        final TextView likeCount;
        final TextView commentCount;
        final TextView repostCount;
        final TextView sentCount;
        final TextView caption;
        final TextView comments;
        final TextView time;
        ViewPager2.OnPageChangeCallback pageCallback;
        int boundPosition = RecyclerView.NO_POSITION;

        PostHolder(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.shortAvatar);
            name = itemView.findViewById(R.id.shortName);
            verified = itemView.findViewById(R.id.shortVerified);
            subtitleRow = itemView.findViewById(R.id.shortSubtitleRow);
            audioIcon = itemView.findViewById(R.id.shortAudioIcon);
            subtitle = itemView.findViewById(R.id.shortSubtitle);
            follow = itemView.findViewById(R.id.shortFollow);
            imagePager = itemView.findViewById(R.id.shortImagePager);
            playIcon = itemView.findViewById(R.id.shortPlay);
            mute = itemView.findViewById(R.id.shortMute);
            dots = itemView.findViewById(R.id.shortDots);
            pageBadge = itemView.findViewById(R.id.shortPageBadge);
            like = itemView.findViewById(R.id.shortLike);
            likeCount = itemView.findViewById(R.id.shortLikeCount);
            commentCount = itemView.findViewById(R.id.shortCommentCount);
            repostCount = itemView.findViewById(R.id.shortRepostCount);
            sentCount = itemView.findViewById(R.id.shortSentCount);
            caption = itemView.findViewById(R.id.shortCaption);
            comments = itemView.findViewById(R.id.shortComments);
            time = itemView.findViewById(R.id.shortTime);
        }

        void bind(final Post post) {
            boundPosition = getBindingAdapterPosition();
            Glide.with(avatar)
                    .load(post.avatarUrl)
                    .apply(new RequestOptions()
                            .circleCrop()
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
            caption.setText(buildCaption(itemView.getContext(), post.name, post.caption));
            time.setText(post.timeAgo);
            bindCounts(this, post);
            like.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    post.liked = !post.liked;
                    post.likes += post.liked ? 1 : -1;
                    if (post.likes < 0) {
                        post.likes = 0;
                    }
                    bindCounts(PostHolder.this, post);
                }
            });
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

        StoryAdapter(List<Story> items) {
            this.items = items;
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
            Story story = items.get(position);
            int ring = story.own
                    ? R.drawable.bg_story_ring_own
                    : story.live ? R.drawable.bg_story_ring_live : R.drawable.bg_story_ring;
            holder.ring.setBackgroundResource(ring);
            Glide.with(holder.avatar)
                    .load(story.avatarUrl)
                    .centerCrop()
                    .placeholder(R.drawable.bg_story_avatar_clip)
                    .error(R.drawable.bg_story_avatar_clip)
                    .into(holder.avatar);
            holder.live.setVisibility(story.live ? View.VISIBLE : View.GONE);
            holder.add.setVisibility(story.own ? View.VISIBLE : View.GONE);
            holder.name.setText(story.own
                    ? holder.itemView.getContext().getString(R.string.short_your_story)
                    : story.name);
            holder.name.setTextColor(story.own ? 0xFFFFFFFF : 0xFFA3A3A3);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final View ring;
            final ImageView avatar;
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
        final int comments;
        final int reposts;
        final int sends;
        final String timeAgo;
        final List<Media> media;
        boolean following;
        boolean liked;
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
        }
    }
}
