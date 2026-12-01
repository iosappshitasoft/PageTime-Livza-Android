package com.app.pagetime.zego.pkbattle.guests;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.List;

public class PkGuestCurrentAdapter extends RecyclerView.Adapter<PkGuestCurrentAdapter.GuestHolder> {

    public interface Listener {
        void onAvatarClick(PkGuestUserModel model, int position);

        void onMute(PkGuestUserModel model, int position);

        void onRemove(PkGuestUserModel model, int position);
    }

    private static final int PLACEHOLDER = R.mipmap.ic_launcher;

    private final List<PkGuestUserModel> items = new ArrayList<>();
    private Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<PkGuestUserModel> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    public void removeAt(int position) {
        if (position < 0 || position >= items.size()) {
            return;
        }
        items.remove(position);
        notifyItemRemoved(position);
    }

    public int getItemCountSafe() {
        return items.size();
    }

    @NonNull
    @Override
    public GuestHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pk_guest_current, parent, false);
        return new GuestHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GuestHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GuestHolder extends RecyclerView.ViewHolder {

        private final RoundedImageView imgGuestAvatar;
        private final TextView txtGuestName;
        private final TextView txtGuestLocation;
        private final View imgGuestLocationPin;
        private final ImageButton btnMuteGuest;
        private final ImageButton btnRemoveGuest;

        GuestHolder(@NonNull View itemView) {
            super(itemView);
            imgGuestAvatar = itemView.findViewById(R.id.imgGuestAvatar);
            txtGuestName = itemView.findViewById(R.id.txtGuestName);
            txtGuestLocation = itemView.findViewById(R.id.txtGuestLocation);
            imgGuestLocationPin = itemView.findViewById(R.id.imgGuestLocationPin);
            btnMuteGuest = itemView.findViewById(R.id.btnMuteGuest);
            btnRemoveGuest = itemView.findViewById(R.id.btnRemoveGuest);
        }

        void bind(PkGuestUserModel model, Listener listener) {
            txtGuestName.setText(model.getName() != null ? model.getName() : "");
            String location = model.getLocation();
            if (TextUtils.isEmpty(location)) {
                location = itemView.getContext().getString(R.string.pk_guest_role_cohost);
            }
            txtGuestLocation.setText(location);
            if (imgGuestLocationPin != null) {
                boolean isGenericRole = TextUtils.equals(location, itemView.getContext().getString(R.string.pk_guest_role_cohost))
                        || TextUtils.equals(location, "Co-Host");
                imgGuestLocationPin.setVisibility(isGenericRole ? View.GONE : View.VISIBLE);
            }

            if (model.isMuted()) {
                btnMuteGuest.setImageResource(R.drawable.ic_pk_guest_mic_off);
                btnMuteGuest.setAlpha(0.6f);
            } else {
                btnMuteGuest.setImageResource(R.drawable.ic_pk_multi_live_mic);
                btnMuteGuest.setAlpha(1.0f);
            }

            RequestOptions options = new RequestOptions()
                    .placeholder(PLACEHOLDER)
                    .error(PLACEHOLDER)
                    .diskCacheStrategy(DiskCacheStrategy.ALL);

            if (!TextUtils.isEmpty(model.getAvatarUrl())) {
                Glide.with(itemView.getContext())
                        .load(model.getAvatarUrl())
                        .apply(options)
                        .into(imgGuestAvatar);
            } else {
                Glide.with(itemView.getContext()).clear(imgGuestAvatar);
                imgGuestAvatar.setImageResource(PLACEHOLDER);
            }

            imgGuestAvatar.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION || listener == null) {
                    return;
                }
                listener.onAvatarClick(model, pos);
            });

            btnMuteGuest.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION || listener == null) {
                    return;
                }
                listener.onMute(model, pos);
            });

            btnRemoveGuest.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION || listener == null) {
                    return;
                }
                listener.onRemove(model, pos);
            });
        }
    }
}
