package com.app.pagetime.zego.pkbattle.effects;

import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;

import java.util.ArrayList;
import java.util.List;

public class PkLiveEffectsAdapter extends RecyclerView.Adapter<PkLiveEffectsAdapter.Holder> {

    public interface Listener {
        void onEffectSelected(PkLiveEffectModel model, int position);
    }

    private final List<PkLiveEffectModel> items = new ArrayList<>();
    private String selectedId = PkLiveEffectModel.ID_NONE;
    private Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<PkLiveEffectModel> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    public void setSelectedId(String id) {
        selectedId = TextUtils.isEmpty(id) ? PkLiveEffectModel.ID_NONE : id;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pk_effect_color, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position), selectedId, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final View viewEffectColor;
        private final View viewEffectSelected;
        private final TextView txtEffectLabel;

        Holder(@NonNull View itemView) {
            super(itemView);
            viewEffectColor = itemView.findViewById(R.id.viewEffectColor);
            viewEffectSelected = itemView.findViewById(R.id.viewEffectSelected);
            txtEffectLabel = itemView.findViewById(R.id.txtEffectLabel);
        }

        void bind(PkLiveEffectModel model, String selectedId, Listener listener) {
            txtEffectLabel.setText(model.getLabel());
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(model.getPreviewColor());
            viewEffectColor.setBackground(circle);

            boolean selected = TextUtils.equals(model.getId(), selectedId);
            viewEffectSelected.setVisibility(selected ? View.VISIBLE : View.GONE);
            txtEffectLabel.setAlpha(selected ? 1f : 0.75f);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEffectSelected(model, getBindingAdapterPosition());
                }
            });
        }
    }
}
