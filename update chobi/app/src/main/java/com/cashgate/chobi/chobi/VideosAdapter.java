package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.cashgate.chobi.external.avloading.AVLoadingIndicatorView;
import com.cashgate.chobi.utils.DevicePref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.load.resource.gif.GifOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.VideoListResponse;
import com.google.android.material.card.MaterialCardView;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import timber.log.Timber;

public class VideosAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = VideosAdapter.class.getSimpleName();
    private Context mContext;
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    List<VideoListResponse.Result> videoList;
    private AdapterItemClickListener clickListener;
    private String wayType;

    public VideosAdapter(Context mContext, List<VideoListResponse.Result> videoList, AdapterItemClickListener clickListener, String type) {
        this.mContext = mContext;
        this.videoList = videoList;
        this.clickListener = clickListener;
        this.wayType = type;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_streams, parent, false);
            return new MyViewHolder(view);
        } else if (viewType == VIEW_TYPE_FOOTER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livza_progress, parent, false);
            return new LoadingViewHolder(view);
        }
        return null;
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    public void onBindViewHolder(RecyclerView.@NotNull ViewHolder viewHolder, int pos) {
        if (viewHolder instanceof MyViewHolder) {
            MyViewHolder holder = (MyViewHolder) viewHolder;
            int position = viewHolder.getAbsoluteAdapterPosition();
            VideoListResponse.Result item = videoList.get(holder.getAbsoluteAdapterPosition());
            Timber.d("MyViewHolder: %s", new Gson().toJson(item));
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
            float startMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8f, mContext.getResources().getDisplayMetrics());
            int width =  (int) (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 3);
            int height = (int) ((DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 3) * 1.4);
//            params.width = (int) (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 3);
            params.height = (int) ((DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 3) * 1.4);
            if (position % 3 == 0) {
                params.setMargins(0, 0, (int) startMargin, (int) startMargin);
            } else if ((position + 1) % 3 == 0) {
                params.setMargins((int) startMargin, 0, 0, (int) startMargin);
            } else {
                params.setMargins(0, 0, 0, (int) startMargin);
            }
            holder.itemLay.setLayoutParams(params);


            holder.txtLikeCount.setText("" + item.getLikes());
            holder.txtViewCount.setText("" + ((item.getWatchCount()==null) ? "0":item.getWatchCount()));

            Timber.tag(TAG).d("item.getGifUrl: %s", item.getGifUrl());
            RequestOptions requestOptions = new RequestOptions();
            requestOptions.set(GifOptions.DISABLE_ANIMATION, false);


            String thumb_nall = item.getStreamThumbnail();
            Log.d(TAG, "onBindViewHolder_thumb_nall: "+thumb_nall);



            /*Glide.with(mContext)
                    .asGif()
                    .apply(requestOptions)
                    .load(item.getGifUrl())
                    .centerCrop()
                    .placeholder(R.drawable.video_placeholder)
                    .error(R.drawable.video_placeholder)
//                    .override(params.width, params.height)
                    .into(holder.ivThumb);*/
            Glide.with(mContext)
                    .load(item.getUserImage())
                    .centerCrop()
                    .placeholder(R.drawable.default_profile_image)
//                    .skipMemoryCache(true)  // Disable caching in the memory
//                    .diskCacheStrategy(DiskCacheStrategy.NONE)  // Disable caching on disk
                    .error(R.drawable.default_profile_image)
                    .into(holder.ivUser);
            holder.ivLike.setVisibility(View.VISIBLE);
            holder.txtLikeCount.setText("" + item.getLikes());
            if (item.getVideoStatus() == null || item.getVideoStatus().equals("Done")) {

                //  holder.overLay.setVisibility(View.GONE);
                holder.headerLinearLay.setVisibility(View.GONE);
                holder.likeLay.setVisibility(View.VISIBLE);
                holder.ivUser.setVisibility(View.VISIBLE);
                Glide.with(mContext)
                        .load(item.getStreamThumbnail())
                        .error(R.drawable.video_placeholder)
                        .centerCrop()
//                        .skipMemoryCache(true)  // Disable caching in the memory
//                        .diskCacheStrategy(DiskCacheStrategy.NONE)  // Disable caching on disk
                        .into(holder.ivThumb);
/*
                Glide.with(mContext)
                        .asGif()
                        .load(item.getGifUrl()) // Local uri present in the device
                        .apply(requestOptions)
                        .sizeMultiplier(0.5f)
                        .placeholder(R.drawable.video_placeholder)
                        .error(R.drawable.video_placeholder)
                        .addListener(new RequestListener<GifDrawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<GifDrawable> target, boolean isFirstResource) {
                                Timber.e("onLoadFailed: %s", e.getMessage());
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(GifDrawable resource, Object model, Target<GifDrawable> target, DataSource dataSource, boolean isFirstResource) {
                                Timber.d("onResourceReady: ");
                                return false;
                            }
                        })
                        .centerCrop()
                        .into(holder.ivThumb);
*/
            } else {
                //  holder.overLay.setVisibility(View.VISIBLE);
                holder.headerLinearLay.setVisibility(View.VISIBLE);
                holder.likeLay.setVisibility(View.GONE);
                holder.ivUser.setVisibility(View.GONE);
                Glide.with(mContext)
                        .load(item.getStreamThumbnail())
//                        .skipMemoryCache(true)  // Disable caching in the memory
//                        .diskCacheStrategy(DiskCacheStrategy.NONE)  // Disable caching on disk
                        .error(R.drawable.video_placeholder)
                        .centerCrop()
                        .into(holder.ivThumb);
            }
            holder.itemLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //clickListener.onItemClicked(item, position, Constants.TAG_VIDEO);
                    if (item.getVideoStatus() == null || item.getVideoStatus().equals("Done")) {
                        clickListener.onItemClicked(item, position, wayType);
                    } else {
                        clickListener.onItemClicked(item, position, wayType);
                    }
                }
            });

            if(wayType.equals("myvideos")||wayType.equals("my_private_videos")||wayType.equals("likedvideos")||wayType.equals("fav")){
                holder.likeLay.setVisibility(View.GONE);
                holder.ivUser.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        return videoList.get(position) == null ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        return videoList == null ? 0 : videoList.size();
    }

    public boolean isFooter(int position) {
        return videoList.size() > 0 && videoList.size() - 1 <= position && videoList.get(position) == null;
    }

    public static class LoadingViewHolder extends RecyclerView.ViewHolder {
        public AVLoadingIndicatorView progressBar;
        FrameLayout progressLay;

        public LoadingViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progress);
            progressLay = view.findViewById(R.id.progressLay);
        }
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        private MaterialCardView itemLay;
        ConstraintLayout overLay;
        private ImageView ivThumb, ivLike, ivUser,ivViews;
        private LinearLayout likeLay;
        private RelativeLayout headerLinearLay;
        private TextView txtLikeCount , textview_layout,txtViewCount;

        public MyViewHolder(View view) {
            super(view);

            itemLay = itemView.findViewById(R.id.itemLay);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            likeLay = itemView.findViewById(R.id.likeLay);
            ivLike = itemView.findViewById(R.id.ivLike);
            txtLikeCount = itemView.findViewById(R.id.txtLikeCount);
            ivUser = itemView.findViewById(R.id.ivUser);
            overLay = itemView.findViewById(R.id.overLay);
            headerLinearLay = itemView.findViewById(R.id.headerLinearLay);
            ivViews = itemView.findViewById(R.id.ivViews);
            txtViewCount = itemView.findViewById(R.id.txtViewCount);
            // textview_layout = itemLay.findViewById(R.id.textview_layout);

        }
    }
}