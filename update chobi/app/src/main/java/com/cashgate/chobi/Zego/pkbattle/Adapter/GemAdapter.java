package com.cashgate.chobi.Zego.pkbattle.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.utils.AdminData;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class GemAdapter extends RecyclerView.Adapter<GemAdapter.GemViewHolder> {

    private Context context;
    private List<StreamDetails.StreamCohost> list;
    private List<String> selectedUserIds;
    private OnItemChangedListener listener;

    public interface OnItemChangedListener {
        void onSelectionChanged(StreamDetails.StreamCohost user, boolean isSelected);
        boolean isUserSelected(StreamDetails.StreamCohost user);
        void onItemRemoved(StreamDetails.StreamCohost user);
    }

    public GemAdapter(Context context, List<StreamDetails.StreamCohost> list,
                      List<String> selectedUserIds, OnItemChangedListener listener) {
        this.context = context;
        this.list = list;
        this.selectedUserIds = selectedUserIds;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_gem_store, parent, false);
        return new GemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GemViewHolder holder, int position) {
        StreamDetails.StreamCohost user = list.get(position);

        Log.e("GlideDebug", "onBindViewHolder: "+new Gson().toJson(user));

        holder.name.setText(user.getUserName());
        String imageUrl;
        if(user.getUserImage().contains(AdminData.mediaURL)){
             imageUrl = user.getUserImage();
        }else{
            imageUrl = AdminData.mediaURL + user.getUserImage();
        }
      //  Glide.with(context).load(user.getUserImage()).into(holder.profileImage);
       // String imageUrl = AdminData.mediaURL + user.getUserImage();
        Log.d("GlideDebug", "Profile Image URL: " + imageUrl);
        Glide.with(context)
                .load(imageUrl)
                .placeholder(R.mipmap.ic_launcher) // Optional
                .error(R.mipmap.ic_launcher)      // Fallback in case image fails
                .into(holder.profileImage);
        boolean isSelected = listener.isUserSelected(user);
      /*  holder.closeBtn.setVisibility(isSelected ? View.VISIBLE : View.GONE);

        holder.itemView.setAlpha(isSelected ? 0.6f : 1f); // for visual feedback
*/

        holder.closeBtn.setVisibility(View.VISIBLE);
        if (isSelected) {
            holder.closeBtn.setImageResource(R.drawable.gift_new_selected); // Your custom selected drawable
        } else {
            holder.closeBtn.setImageResource(R.drawable.gift_new_add); // Default unselected state
        }

        holder.frameLayout.setOnClickListener(v -> {
            boolean newSelected = !isSelected;
            listener.onSelectionChanged(user, newSelected);
            notifyItemChanged(holder.getAdapterPosition());
        });

        /*holder.itemView.setOnClickListener(v -> {
            boolean newSelected = !isSelected;
            listener.onSelectionChanged(user, newSelected);
            notifyItemChanged(holder.getAdapterPosition());
        });

        holder.closeBtn.setOnClickListener(v -> {
            listener.onSelectionChanged(user, false); // unselect
            notifyItemChanged(holder.getAdapterPosition());
        });*/
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class GemViewHolder extends RecyclerView.ViewHolder {
        ImageView closeBtn;
        TextView name;
        RoundedImageView profileImage;
        FrameLayout frameLayout;

        public GemViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            closeBtn = itemView.findViewById(R.id.closeBtn);
            name = itemView.findViewById(R.id.username);
            frameLayout = itemView.findViewById(R.id.framelay);
        }
    }
}
