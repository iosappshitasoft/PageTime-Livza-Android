package com.cashgate.chobi.chobi.search;

import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.VideoListResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class StreamsAdapter extends RecyclerView.Adapter<StreamsAdapter.ViewHolder> {
    private static final String TAG = StreamsAdapter.class.getSimpleName();
    private Context mContext;
    private List<VideoListResponse.Result> streamList = new ArrayList<>();
    private AdapterItemClickListener clickListener;

    public StreamsAdapter(Context mContext, List<VideoListResponse.Result> streamList,
            AdapterItemClickListener clickListener) {
        this.mContext = mContext;
        this.streamList = streamList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public StreamsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_streams, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        int position = holder.getAbsoluteAdapterPosition();
        VideoListResponse.Result item = streamList.get(holder.getAbsoluteAdapterPosition());
        // Timber.tag(TAG).d("onBindViewHolder: %s", new Gson().toJson(item));
        RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
        // Increase the Videos index width and height
        params.width = (int) (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 2.8);
        params.height = (int) (params.width * 1.4);
        int margin = (int) mContext.getResources().getDimension(R.dimen.activity_horizontal_margin);
        int smallMargin = (int) mContext.getResources().getDimension(R.dimen.margin_tiny);
        float startMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 7,
                mContext.getResources().getDisplayMetrics());
        if (position == 0) {
            params.setMargins(margin, 0, 0, 0);
        } else if (position == (streamList.size() - 1)) {
            params.setMargins((int) startMargin, 0, margin, 0);
        } else {
            params.setMargins((int) smallMargin, 0, 0, 0);
        }
        holder.likeLay.setVisibility(View.VISIBLE);
        // holder.ivLike.setImageDrawable(ContextCompat.getDrawable(mContext,
        // R.drawable.heart));
        holder.itemLay.setLayoutParams(params);
        holder.txtLikeCount.setText("" + item.getLikes());

        /*
         * Glide.with(mContext)
         * .asGif()
         * // .override(params.width, params.height)
         * .load(item.getGifUrl())
         * .placeholder(R.drawable.video_placeholder)
         * .error(R.drawable.video_placeholder)
         *//*
            * .listener(new RequestListener<GifDrawable>() {
            * 
            * @Override
            * public boolean onLoadFailed(@Nullable GlideException e, Object model,
            * Target<GifDrawable> target, boolean isFirstResource) {
            * Timber.tag(TAG).d("onLoadFailed: %s", e.getMessage());
            * return false;
            * }
            * 
            * @Override
            * public boolean onResourceReady(GifDrawable resource, Object model,
            * Target<GifDrawable> target, DataSource dataSource, boolean isFirstResource) {
            * holder.ivThumb.setImageDrawable(resource);
            * return false;
            * }
            * })
            *//*
               * .into(holder.ivThumb);
               */

        Glide.with(mContext)
                .load(item.getStreamThumbnail())
                .error(R.drawable.video_placeholder)
                .centerCrop()
                // .skipMemoryCache(true) // Disable caching in the memory
                // .diskCacheStrategy(DiskCacheStrategy.NONE) // Disable caching on disk
                .into(holder.ivThumb);

        Glide.with(mContext)
                .load(item.getUserImage())
                .centerCrop()
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.ivUser);
        holder.ivLike.setVisibility(View.VISIBLE);
        holder.txtLikeCount.setText("" + item.getLikes());
        holder.txtViewCount.setText("" + item.getWatchCount());
        // holder.btnFollow.setText(item.getName());
        holder.itemLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(holder.itemLay);
                clickListener.onItemClicked(item, position, Constants.TAG_SINGLE_VIDEO);
            }
        });
    }

    @Override
    public int getItemCount() {
        return streamList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        private MaterialCardView itemLay;
        private ImageView ivThumb, ivLike, ivUser;
        private LinearLayout likeLay;
        private TextView txtLikeCount, txtViewCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemLay = itemView.findViewById(R.id.itemLay);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            likeLay = itemView.findViewById(R.id.likeLay);
            ivLike = itemView.findViewById(R.id.ivLike);
            txtLikeCount = itemView.findViewById(R.id.txtLikeCount);
            ivUser = itemView.findViewById(R.id.ivUser);
            txtViewCount = itemView.findViewById(R.id.txtViewCount);
        }
    }
}
