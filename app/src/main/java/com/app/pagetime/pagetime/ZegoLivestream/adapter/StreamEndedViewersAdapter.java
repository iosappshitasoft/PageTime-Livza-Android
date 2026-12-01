package com.app.pagetime.pagetime.ZegoLivestream.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.app.pagetime.pagetime.ZegoLivestream.model.StreamEndedViewerModel;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.List;

public class StreamEndedViewersAdapter extends RecyclerView.Adapter<StreamEndedViewersAdapter.ViewerHolder> {

    private static final int PLACEHOLDER = R.mipmap.ic_launcher;

    private final List<StreamEndedViewerModel> items = new ArrayList<>();

    public void setItems(List<StreamEndedViewerModel> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stream_ended_viewer, parent, false);
        return new ViewerHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewerHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewerHolder extends RecyclerView.ViewHolder {

        private final RoundedImageView imgViewerAvatar;
        private final TextView txtViewerInitial;
        private final TextView txtViewerName;
        private final TextView txtViewerSubtitle;

        ViewerHolder(@NonNull View itemView) {
            super(itemView);
            imgViewerAvatar = itemView.findViewById(R.id.imgViewerAvatar);
            txtViewerInitial = itemView.findViewById(R.id.txtViewerInitial);
            txtViewerName = itemView.findViewById(R.id.txtViewerName);
            txtViewerSubtitle = itemView.findViewById(R.id.txtViewerSubtitle);
        }

        void bind(StreamEndedViewerModel model) {
            txtViewerName.setText(model.getName() != null ? model.getName() : "");
            txtViewerSubtitle.setText(model.getSubtitle() != null ? model.getSubtitle() : "");

            if (model.hasInitial()) {
                // Letter / icon-style badge (e.g. Naughty "N", Modbot)
                imgViewerAvatar.setVisibility(View.GONE);
                txtViewerInitial.setVisibility(View.VISIBLE);
                txtViewerInitial.setText(model.getInitial());
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                int color = model.getInitialBgColor() != 0 ? model.getInitialBgColor() : 0xFF7B1FA2;
                bg.setColor(color);
                txtViewerInitial.setBackground(bg);
                return;
            }

            // Rounded circular avatar — mipmap placeholder same as attached design
            imgViewerAvatar.setVisibility(View.VISIBLE);
            txtViewerInitial.setVisibility(View.GONE);
            imgViewerAvatar.setOval(true);

            RequestOptions options = new RequestOptions()
                    .circleCrop()
                    .placeholder(PLACEHOLDER)
                    .error(PLACEHOLDER)
                    .fallback(PLACEHOLDER);

            if (model.hasImage()) {
                Glide.with(imgViewerAvatar.getContext())
                        .load(model.getImageUrl())
                        .apply(options)
                        .into(imgViewerAvatar);
            } else {
                Glide.with(imgViewerAvatar.getContext())
                        .load(PLACEHOLDER)
                        .apply(options)
                        .into(imgViewerAvatar);
            }
        }
    }
}
