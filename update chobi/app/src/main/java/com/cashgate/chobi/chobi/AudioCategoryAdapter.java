package com.cashgate.chobi.chobi;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;

import java.util.List;

public class AudioCategoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final Context context;
    private final List<String> categoryList;
    private RecyclerView.ViewHolder viewHolder;
    private String selectedAudio = null;
    private AdapterItemClickListener adapterListener;

    private int selectedPosition = -1;// no selection by default

    public AudioCategoryAdapter(Context context, String selectedAudio, List<String> categoryList, int selectPos, AdapterItemClickListener adapterListener) {
        this.context = context;
        this.categoryList = categoryList;
        this.adapterListener = adapterListener;
        this.selectedAudio = selectedAudio;
        this.selectedPosition = selectPos;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context)
                .inflate(R.layout.item_audio_category, parent, false);
        viewHolder = new MyViewHolder(itemView);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int pos) {
        int position = viewHolder.getAbsoluteAdapterPosition();
        if (viewHolder instanceof MyViewHolder) {
            MyViewHolder holder = (MyViewHolder) viewHolder;
            holder.txtCategory.setText(categoryList.get(position));
            holder.btnSelect.setChecked(selectedAudio != null && selectedAudio.equals(holder.txtCategory.getText().toString()));
            holder.btnSelect.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    holder.itemLay.performClick();
                }
            });
            holder.itemLay.setOnClickListener(v -> {
                selectedAudio = holder.txtCategory.getText().toString();
                selectedPosition = position;
                notifyDataSetChanged();
                adapterListener.onItemClicked(categoryList.get(position), position, Constants.TAG_AUDIO);
            });

        }
    }

    public String getSelectedCategory() {
        return selectedAudio;
    }

    public void setSelectedCategory(String selectedCategory) {
        this.selectedAudio = selectedCategory;
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txtCategory;
        private RelativeLayout itemLay;
        private RadioButton btnSelect;

        public MyViewHolder(View view) {
            super(view);
            txtCategory = view.findViewById(R.id.txtCategory);
            itemLay = view.findViewById(R.id.itemLay);
            btnSelect = view.findViewById(R.id.btnSelect);
        }

    }
}