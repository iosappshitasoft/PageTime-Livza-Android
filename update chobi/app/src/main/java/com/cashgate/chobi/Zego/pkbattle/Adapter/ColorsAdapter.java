package com.cashgate.chobi.Zego.pkbattle.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.model.ColorData;
import com.cashgate.chobi.model.GetSet;

import java.util.List;

public class ColorsAdapter extends RecyclerView.Adapter<ColorsAdapter.MyViewHolder> {

    private final Context context;
    private final List<ColorData> colorList;
    private int selectedPosition = -1;
    private final OnColorSelectedListener listener;

    public interface OnColorSelectedListener {
        void onColorSelected(String colorHex, int colorId);
    }
    public ColorsAdapter(Context context, List<ColorData> colorList, OnColorSelectedListener listener) {
        this.context = context;
        this.colorList = colorList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_premium, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        ColorData data = colorList.get(position);


        GradientDrawable gradientDrawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.parseColor(data.gradientStart),
                        Color.parseColor(data.gradientEnd)
                }
        );
        gradientDrawable.setCornerRadius(20);
        // If this is selected, add pink border
        if (position == selectedPosition) {
            gradientDrawable.setStroke(6, Color.parseColor("#FF69B4"));
        } else {
            gradientDrawable.setStroke(0, Color.TRANSPARENT);
        }

        holder.colorPreview.setBackground(gradientDrawable);


        View.OnClickListener onClickListener = v -> {
            selectedPosition = position;
            notifyDataSetChanged();
            String selectedColor = data.colorHex;
            listener.onColorSelected(selectedColor, data.id);
            setColor(GetSet.getUserId(), data.id+"", selectedColor);
        };

        holder.mainLay.setOnClickListener(onClickListener);
        holder.colorPreview.setOnClickListener(onClickListener);
    }

    @Override
    public int getItemCount() {
        return colorList.size();
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout mainLay;
        TextView langTitle;
        ImageView colorPreview;

        public MyViewHolder(View view) {
            super(view);
            mainLay = view.findViewById(R.id.mainLay);
            colorPreview = view.findViewById(R.id.colorPreview);
        }
    }

    private void setColor(String userId, String colorId, String colorHex) {
        // Implement your setColor logic here
    }
}