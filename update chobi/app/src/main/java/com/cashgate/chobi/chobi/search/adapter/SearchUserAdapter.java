package com.cashgate.chobi.chobi.search.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.external.avloading.AVLoadingIndicatorView;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.utils.Constants;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.UserList;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class SearchUserAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = SearchUserAdapter.class.getSimpleName();
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    List<UserList.Result> usersList = new ArrayList<>();
    private boolean showLoading = false;
    private Context mContext;
    private AdapterItemClickListener clickListener;

    public SearchUserAdapter(Context context, List<UserList.Result> peopleLists, AdapterItemClickListener clickListener) {
        this.usersList = peopleLists;
        this.mContext = context;
        this.clickListener = clickListener;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search_user, parent, false);
            return new MyViewHolder(view);
        } else if (viewType == VIEW_TYPE_FOOTER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livza_progress, parent, false);
            return new LoadingViewHolder(view);
        }
        return null;
    }

    @Override
    public void onBindViewHolder(RecyclerView.@NotNull ViewHolder viewHolder, int pos) {
        int position = viewHolder.getAbsoluteAdapterPosition();
        if (viewHolder instanceof MyViewHolder) {
            final UserList.Result item = usersList.get(position);
//            Log.d(TAG, "onBindViewHolder: " + new Gson().toJson(item));
            MyViewHolder holder = (MyViewHolder) viewHolder;
            holder.fullName.setText(item.getName());
            holder.userName.setText(String.format("@%s", item.getUserName()));

            if (item.getUserId().equals(GetSet.getUserId())) {
                holder.btnFollow.setSelected(false);
                holder.btnFollow.setText(mContext.getString(R.string.view));
            } else {
                holder.btnFollow.setSelected(item.isFollow());
                if (item.isFollow()) {
                    holder.btnFollow.setText(mContext.getString(R.string.following));
                } else {
                    holder.btnFollow.setText(mContext.getString(R.string.follow));
                }
            }

            Glide.with(mContext).load(item.getUserImage())
                    .placeholder(R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
//                    .override(holder.userImage.getWidth(), holder.userImage.getHeight())
                    .into(holder.userImage);
//            holder.premiumImage.setVisibility(item.isPrimeMember() ? View.VISIBLE : View.GONE);
            holder.verified.setVisibility(item.getProfile_verified().equals("1") ? View.VISIBLE : View.GONE);

            playGiftAnimation(item.getIs_crown_url(),holder.itemView.getContext(),holder.svgaImageView);

            holder.itemCardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.preventMultipleClick(holder.itemCardView);
                    clickListener.onItemClicked(item, position, Constants.TAG_USERS);
                }
            });
            holder.btnFollow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (item.getUserId().equals(GetSet.getUserId())) {
                        clickListener.onItemClicked(item, position, Constants.TAG_USERS);
                    } else {
                        item.setFollow(!item.isFollow());
                        notifyItemChanged(position);
                        clickListener.onItemClicked(item, position, Constants.TAG_FOLLOW);
                    }
                }
            });

        }
    }

    @Override
    public int getItemViewType(int position) {
        return usersList.get(position) == null ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        return usersList == null ? 0 : usersList.size();
    }

    public boolean isPositionFooter(int position) {
        return position == getItemCount() - 1 && showLoading;
    }

    public void showLoading(boolean value) {
        showLoading = value;
    }

    public class LoadingViewHolder extends RecyclerView.ViewHolder {
        public AVLoadingIndicatorView progressBar;
        FrameLayout progressLay;

        public LoadingViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progress);
            progressLay = view.findViewById(R.id.progressLay);
        }
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView userImage, premiumImage,verified;
        TextView fullName, userName;
        MaterialCardView itemCardView;
        private Button btnFollow;
        SVGAImageView svgaImageView;

        public MyViewHolder(View view) {
            super(view);
            userImage = view.findViewById(R.id.userImage);
            verified = view.findViewById(R.id.verified);
            premiumImage = view.findViewById(R.id.premiumImage);
            fullName = view.findViewById(R.id.fullName);
            userName = view.findViewById(R.id.userName);
            itemCardView = view.findViewById(R.id.itemCardView);
            btnFollow = view.findViewById(R.id.btnFollow);
            svgaImageView = view.findViewById(R.id.svgaCommenter);
        }
    }

    private void playGiftAnimation(String isCrownUrl, Context context, SVGAImageView svgaImageView) {
        svgaImageView.setVisibility(View.VISIBLE);
        SVGAParser parser = new SVGAParser(context);
        try {
            parser.decodeFromURL(
                    new URL(isCrownUrl),
                    new SVGAParser.ParseCompletion() {

                        @Override
                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                            SVGADrawable drawable = new SVGADrawable(videoItem);
                            svgaImageView.setImageDrawable(drawable);
                            svgaImageView.startAnimation();
                        }

                        @Override
                        public void onError() {
                            svgaImageView.setVisibility(View.INVISIBLE);
                        }
                    },
                    null   // ✅ REQUIRED third argument
            );

        } catch (MalformedURLException e) {
            e.printStackTrace();
            svgaImageView.setVisibility(View.INVISIBLE);
        }

    }
}