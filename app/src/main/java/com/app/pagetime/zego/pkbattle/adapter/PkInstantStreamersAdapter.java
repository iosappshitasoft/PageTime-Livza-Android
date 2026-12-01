package com.app.pagetime.zego.pkbattle.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.app.pagetime.R;
import com.app.pagetime.model.StreamersListResponse;
import com.app.pagetime.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class PkInstantStreamersAdapter extends RecyclerView.Adapter<PkInstantStreamersAdapter.ViewHolder> {

    public interface OnInviteClickListener {
        void OnInviteClick(StreamersListResponse.Streamer streamer);
    }

    private final Context context;
    private final List<StreamersListResponse.Streamer> streamers = new ArrayList<>();
    private final OnInviteClickListener listener;

    public PkInstantStreamersAdapter(Context context, OnInviteClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<StreamersListResponse.Streamer> list) {
        streamers.clear();
        if (list != null) {
            streamers.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_pk_instant_streamer, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StreamersListResponse.Streamer item = streamers.get(position);
        String name = item.getHostName();
        if (TextUtils.isEmpty(name)) {
            name = item.getPostedBy();
        }
        if (TextUtils.isEmpty(name)) {
            name = "Streamer";
        }
        holder.txtStreamerName.setText(name);

        String img = item.getHostImage();
        if (TextUtils.isEmpty(img)) {
            img = item.getPublisherImage();
        }
        if (!TextUtils.isEmpty(img) && !img.startsWith("http")) {
            img = Constants.IMAGE_URL + img;
        }
        Glide.with(context)
                .load(!TextUtils.isEmpty(img) ? img : R.drawable.avatar)
                .placeholder(R.drawable.avatar)
                .error(R.drawable.avatar)
                .into(holder.imgStreamerAvatar);

        holder.btnInviteStreamer.setOnClickListener(v -> {
            if (listener != null) {
                listener.OnInviteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return streamers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgStreamerAvatar;
        final TextView txtStreamerName;
        final TextView btnInviteStreamer;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgStreamerAvatar = itemView.findViewById(R.id.imgStreamerAvatar);
            txtStreamerName = itemView.findViewById(R.id.txtStreamerName);
            btnInviteStreamer = itemView.findViewById(R.id.btnInviteStreamer);
        }
    }
}
