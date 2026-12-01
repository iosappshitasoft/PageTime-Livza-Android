package com.app.pagetime.zego.pkbattle.guests;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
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

public class PkGuestRequestsAdapter extends RecyclerView.Adapter<PkGuestRequestsAdapter.RequestHolder> {

    public interface Listener {
        void onInvite(PkGuestUserModel model, int position);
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

    public void clearAll() {
        int count = items.size();
        if (count == 0) {
            return;
        }
        items.clear();
        notifyItemRangeRemoved(0, count);
    }

    public int getItemCountSafe() {
        return items.size();
    }

    @NonNull
    @Override
    public RequestHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pk_guest_request, parent, false);
        return new RequestHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestHolder holder, int position) {
        holder.bind(items.get(position), listener, position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RequestHolder extends RecyclerView.ViewHolder {

        private final RoundedImageView imgGuestAvatar;
        private final TextView txtGuestName;
        private final TextView txtGuestLocation;
        private final View imgGuestLocationPin;
        private final ImageView btnInviteGuest;

        RequestHolder(@NonNull View itemView) {
            super(itemView);
            imgGuestAvatar = itemView.findViewById(R.id.imgGuestAvatar);
            txtGuestName = itemView.findViewById(R.id.txtGuestName);
            txtGuestLocation = itemView.findViewById(R.id.txtGuestLocation);
            imgGuestLocationPin = itemView.findViewById(R.id.imgGuestLocationPin);
            btnInviteGuest = itemView.findViewById(R.id.btnInviteGuest);
        }

        void bind(PkGuestUserModel model, Listener listener, int position) {
            txtGuestName.setText(model.getName() != null ? model.getName() : "");
            String location = model.getLocation();
            if (TextUtils.isEmpty(location)) {
                location = itemView.getContext().getString(R.string.pk_guest_requested_to_join);
            }
            txtGuestLocation.setText(location);
            if (imgGuestLocationPin != null) {
                boolean isGenericRole = TextUtils.equals(location, itemView.getContext().getString(R.string.pk_guest_requested_to_join))
                        || TextUtils.equals(location, "Requested to join");
                imgGuestLocationPin.setVisibility(isGenericRole ? View.GONE : View.VISIBLE);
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

            btnInviteGuest.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION || listener == null) {
                    return;
                }
                listener.onInvite(model, pos);
            });
        }
    }
}
