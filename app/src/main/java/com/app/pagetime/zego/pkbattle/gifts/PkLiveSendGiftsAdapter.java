package com.app.pagetime.zego.pkbattle.gifts;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.app.pagetime.model.Gift;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;
import java.util.List;

public class PkLiveSendGiftsAdapter extends RecyclerView.Adapter<PkLiveSendGiftsAdapter.Holder> {

    public interface OnGiftClickListener {
        void onGiftClick(Gift gift, int position);
    }

    private final List<Gift> items = new ArrayList<>();
    private int selectedPosition = 0;
    private OnGiftClickListener listener;

    public void setOnGiftClickListener(OnGiftClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Gift> gifts) {
        items.clear();
        if (gifts != null) {
            items.addAll(gifts);
        }
        // No auto-select — user must tap a gift manually.
        selectedPosition = RecyclerView.NO_POSITION;
        notifyDataSetChanged();
    }

    public Gift getSelected() {
        if (selectedPosition < 0 || selectedPosition >= items.size()) {
            return null;
        }
        return items.get(selectedPosition);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pk_send_gift, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Gift gift = items.get(position);
        holder.txtTitle.setText(!TextUtils.isEmpty(gift.getGiftTitle()) ? gift.getGiftTitle() : "");
        holder.txtGems.setText(String.valueOf(gift.getGiftGems()));
        boolean selected = position == selectedPosition;
        holder.layCard.setBackgroundResource(selected
                ? R.drawable.bg_pk_gift_card_selected
                : R.drawable.bg_pk_gift_card);

        String url = PkLiveGiftUrls.iconUrl(gift);
        holder.progress.setVisibility(View.VISIBLE);
        Glide.with(holder.imgGift.getContext())
                .load(url)
                .apply(new RequestOptions()
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .placeholder(R.drawable.gift)
                        .error(R.drawable.gift))
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.imgGift);
        holder.progress.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) {
                return;
            }
            int old = selectedPosition;
            selectedPosition = pos;
            if (old != RecyclerView.NO_POSITION) {
                notifyItemChanged(old);
            }
            notifyItemChanged(selectedPosition);
            if (listener != null) {
                listener.onGiftClick(items.get(pos), pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final FrameLayout layCard;
        final ImageView imgGift;
        final ProgressBar progress;
        final TextView txtTitle;
        final TextView txtGems;

        Holder(@NonNull View itemView) {
            super(itemView);
            layCard = itemView.findViewById(R.id.layGiftCard);
            imgGift = itemView.findViewById(R.id.imgGift);
            progress = itemView.findViewById(R.id.progressGift);
            txtTitle = itemView.findViewById(R.id.txtGiftTitle);
            txtGems = itemView.findViewById(R.id.txtGiftGems);
        }
    }
}
