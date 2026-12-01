package com.cashgate.chobi.Zego.pkbattle.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.utils.AdminData;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class GemAdapterForPk extends RecyclerView.Adapter<GemAdapterForPk.GemViewHolder> {

    private Context context;
    private List<StreamDetails> list;
    private List<String> selectedUserIds;
    private OnItemChangedListener listener;
    private String type;

    public interface OnItemChangedListener {
        void onSelectionChangedForPk(StreamDetails.StreamCohost user, boolean isSelected);
        boolean isUserSelectedForPk(StreamDetails.StreamCohost user);
        void onItemRemoved(StreamDetails.StreamCohost user);
    }

    public GemAdapterForPk(Context context, List<StreamDetails> list,
                           List<String> selectedUserIds, OnItemChangedListener listener) {
        this.context = context;
        this.list = list;
        this.selectedUserIds = selectedUserIds;
        this.listener = listener;
        this.type = type;
    }

    @NonNull
    @Override
    public GemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_gem_store, parent, false);
        return new GemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GemViewHolder holder, int position) {
        StreamDetails.StreamCohost user = list.get(position).getStreamCohostList().get(0);
        holder.name.setText(user.getUserName());
        String imageUrl = AdminData.mediaURL + user.getUserImage();
        Log.d("GlideDebug", "Profile Image URL: " + imageUrl);
        Glide.with(context)
                .load(imageUrl)
                .placeholder(R.mipmap.ic_launcher) // Optional
                .error(R.mipmap.ic_launcher)      // Fallback in case image fails
                .into(holder.profileImage);

        boolean isSelected = listener.isUserSelectedForPk(user);

        holder.closeBtn.setVisibility(isSelected ? View.VISIBLE : View.GONE);

        holder.itemView.setAlpha(isSelected ? 0.6f : 1f); // for visual feedback

        holder.itemView.setOnClickListener(v -> {
            boolean newSelected = !isSelected;
            listener.onSelectionChangedForPk(user, newSelected);
            notifyItemChanged(holder.getAdapterPosition());
        });

        holder.closeBtn.setOnClickListener(v -> {
            listener.onSelectionChangedForPk(user, false); // unselect
            notifyItemChanged(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void selectAll(boolean select) {
        selectedUserIds.clear();

        if (select) {
            for (StreamDetails detail : list) {
                if (!detail.getStreamCohostList().isEmpty()) {
                    selectedUserIds.add(detail.getStreamCohostList().get(0).getUserId());
                }
            }
        }

        notifyDataSetChanged();
    }

    public static class GemViewHolder extends RecyclerView.ViewHolder {
        ImageView closeBtn;
        TextView name;
        RoundedImageView profileImage;

        public GemViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            closeBtn = itemView.findViewById(R.id.closeBtn);
            name = itemView.findViewById(R.id.username);
        }
    }
}
