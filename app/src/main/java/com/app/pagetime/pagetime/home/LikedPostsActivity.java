package com.app.pagetime.pagetime.home;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.List;

public class LikedPostsActivity extends AppCompatActivity {

    private static final String TYPE_POST = "post";
    private static final String TYPE_REEL = "reel";
    private static final String TYPE_STORY = "story";

    private final List<LikedItem> allItems = new ArrayList<>();
    private final List<LikedItem> displayedItems = new ArrayList<>();
    private LikesAdapter adapter;

    private TextView tabAll;
    private TextView tabPosts;
    private TextView tabReels;
    private TextView tabStories;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_posts);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        tabAll = findViewById(R.id.tabAll);
        tabPosts = findViewById(R.id.tabPosts);
        tabReels = findViewById(R.id.tabReels);
        tabStories = findViewById(R.id.tabStories);

        tabAll.setOnClickListener(v -> selectTab("all"));
        tabPosts.setOnClickListener(v -> selectTab(TYPE_POST));
        tabReels.setOnClickListener(v -> selectTab(TYPE_REEL));
        tabStories.setOnClickListener(v -> selectTab(TYPE_STORY));

        loadSampleData();

        RecyclerView recycler = findViewById(R.id.recyclerLikes);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LikesAdapter(displayedItems);
        recycler.setAdapter(adapter);

        selectTab("all");
    }

    private void loadSampleData() {
        allItems.clear();
        // Today
        allItems.add(new LikedItem("sarah.j", "sarah.j and 348 others liked your Tokyo Neon Nights post.",
                "35m ago", "Liked by tokyo_drift, street_lens and 346 others",
                "https://randomuser.me/api/portraits/women/65.jpg",
                "https://picsum.photos/id/1011/200/200", "TODAY", TYPE_POST));

        allItems.add(new LikedItem("idiot__brothers", "idiot__brothers and 1,240 others liked your Road Trip reel.",
                "1h ago", "Liked by marcus_w, leo_v and 1,238 others",
                "https://randomuser.me/api/portraits/men/32.jpg",
                "https://picsum.photos/id/1015/200/200", null, TYPE_REEL));

        allItems.add(new LikedItem("alex_design", "alex_design liked your 3D Glass Dispersion exploration.",
                "2h ago", "Liked by maya_3d, render_daily and 84 others",
                "https://randomuser.me/api/portraits/men/44.jpg",
                "https://picsum.photos/id/1025/200/200", null, TYPE_POST));

        allItems.add(new LikedItem("elena_nature", "elena_nature and 890 others liked your Lake Louise sunrise.",
                "4h ago", "Liked by nature_lovers, traveler_sam and 888 others",
                "https://randomuser.me/api/portraits/women/21.jpg",
                "https://picsum.photos/id/1036/200/200", null, TYPE_POST));

        // Yesterday
        allItems.add(new LikedItem("tokyo_drift", "tokyo_drift liked your Shinjuku rainy crossing photo.",
                "1d ago", "Liked by kenji_sato, street_lens and 412 others",
                "https://randomuser.me/api/portraits/men/22.jpg",
                "https://picsum.photos/id/1043/200/200", "YESTERDAY", TYPE_POST));

        allItems.add(new LikedItem("david_k", "david_k liked your Aurora Nights live story.",
                "1d ago", "Liked by arctic_tours and 12 others",
                "https://randomuser.me/api/portraits/men/51.jpg",
                "https://picsum.photos/id/1050/200/200", null, TYPE_STORY));

        // This Week
        allItems.add(new LikedItem("kaito_jp", "kaito_jp and 620 others liked your Kyoto Pagoda post.",
                "3d ago", "Liked by japan_life, explore_asia and 618 others",
                "https://randomuser.me/api/portraits/men/11.jpg",
                "https://picsum.photos/id/1062/200/200", "THIS WEEK", TYPE_POST));

        allItems.add(new LikedItem("hiking_life", "hiking_life and 2,100 others liked your Alpine Summit reel.",
                "5d ago", "Liked by peak_baggers and 2,098 others",
                "https://randomuser.me/api/portraits/women/44.jpg",
                "https://picsum.photos/id/1069/200/200", null, TYPE_REEL));
    }

    private void selectTab(String filterType) {
        setTabState(tabAll, "all".equals(filterType));
        setTabState(tabPosts, TYPE_POST.equals(filterType));
        setTabState(tabReels, TYPE_REEL.equals(filterType));
        setTabState(tabStories, TYPE_STORY.equals(filterType));

        displayedItems.clear();
        for (LikedItem item : allItems) {
            if ("all".equals(filterType) || item.type.equals(filterType)) {
                displayedItems.add(item);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void setTabState(TextView tab, boolean selected) {
        tab.setBackgroundResource(selected ? R.drawable.bg_chip_selected_pill : R.drawable.bg_chip_unselected_pill);
        tab.setTextColor(selected ? 0xFFFFFFFF : 0xFFA1A1AA);
        tab.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private static class LikedItem {
        final String username;
        final String fullText;
        final String timeAgo;
        final String subLikedBy;
        final String avatarUrl;
        final String thumbnailUrl;
        final String sectionTitle;
        final String type;

        LikedItem(String username, String fullText, String timeAgo, String subLikedBy,
                  String avatarUrl, String thumbnailUrl, String sectionTitle, String type) {
            this.username = username;
            this.fullText = fullText;
            this.timeAgo = timeAgo;
            this.subLikedBy = subLikedBy;
            this.avatarUrl = avatarUrl;
            this.thumbnailUrl = thumbnailUrl;
            this.sectionTitle = sectionTitle;
            this.type = type;
        }
    }

    private static class LikesAdapter extends RecyclerView.Adapter<LikesAdapter.Holder> {
        private final List<LikedItem> items;

        LikesAdapter(List<LikedItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_liked_row, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            LikedItem item = items.get(position);

            if (item.sectionTitle != null) {
                holder.sectionHeader.setVisibility(View.VISIBLE);
                holder.sectionHeader.setText(item.sectionTitle);
            } else {
                holder.sectionHeader.setVisibility(View.GONE);
            }

            Glide.with(holder.imgAvatar)
                    .load(item.avatarUrl)
                    .circleCrop()
                    .placeholder(R.drawable.bg_short_avatar_placeholder)
                    .into(holder.imgAvatar);

            Glide.with(holder.imgThumbnail)
                    .load(item.thumbnailUrl)
                    .centerCrop()
                    .into(holder.imgThumbnail);

            String combined = item.fullText + " · " + item.timeAgo;
            SpannableString span = new SpannableString(combined);
            int nameEnd = item.fullText.indexOf(" ");
            if (nameEnd > 0) {
                span.setSpan(new StyleSpan(Typeface.BOLD), 0, nameEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            holder.txtDescription.setText(span);
            holder.txtSubLikedBy.setText(item.subLikedBy);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView sectionHeader;
            final RoundedImageView imgAvatar;
            final RoundedImageView imgThumbnail;
            final TextView txtDescription;
            final TextView txtSubLikedBy;

            Holder(@NonNull View itemView) {
                super(itemView);
                sectionHeader = itemView.findViewById(R.id.sectionHeader);
                imgAvatar = itemView.findViewById(R.id.imgAvatar);
                imgThumbnail = itemView.findViewById(R.id.imgThumbnail);
                txtDescription = itemView.findViewById(R.id.txtDescription);
                txtSubLikedBy = itemView.findViewById(R.id.txtSubLikedBy);
            }
        }
    }
}
