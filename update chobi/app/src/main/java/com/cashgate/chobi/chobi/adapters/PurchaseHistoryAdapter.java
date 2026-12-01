package com.cashgate.chobi.chobi.adapters;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.model.purchase_history.Results;
import com.cashgate.chobi.utils.AppUtils;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class PurchaseHistoryAdapter extends RecyclerView.Adapter {

    private final Context context;
    private List<Results> purchaseList = new ArrayList<>();
    private boolean showLoading = false;
    private RecyclerView.ViewHolder viewHolder;
    Typeface typefaceLight , typefaceRegular;

    private OnTransactionItemClick onItemClickListener;

    boolean game;


    public PurchaseHistoryAdapter(Context context,boolean game) {
        this.context = context;
        this.game = game;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typefaceLight = context.getResources().getFont(R.font.font_light);
            typefaceRegular = context.getResources().getFont(R.font.font_regular);
        } else {
            typefaceLight = ResourcesCompat.getFont(context, R.font.font_light);
            typefaceRegular = ResourcesCompat.getFont(context, R.font.font_regular);
        }
    }

    public void setItems(List<Results> purchaseList){
        this.purchaseList = purchaseList;
        notifyDataSetChanged();
    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context)
                .inflate(R.layout.item_transaction_history, parent, false);
        viewHolder = new PurchaseViewHolder(itemView);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        PurchaseViewHolder viewHolder = (PurchaseViewHolder) holder;
        Results data = purchaseList.get(position);
        viewHolder.txtAmount.setText(data.getTransactionAmount());
        viewHolder.txtTitle.setText(data.getTransactionMessage());
        viewHolder.txtDate.setText(AppUtils.getDateAndTimeFromUTC(context, data.getTransactionOn()));

        viewHolder.cardMainLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!game)
                    onItemClickListener.onItemClick(data);
            }
        });
    }

    @Override
    public int getItemCount() {
        return purchaseList.size();
    }

    public boolean isPositionFooter(int position) {
        return position == getItemCount() - 1 && showLoading;
    }

    public void showLoading(boolean value) {
        showLoading = value;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnTransactionItemClick onItemClickListener){
        this.onItemClickListener = onItemClickListener;
    }



    public class PurchaseViewHolder extends RecyclerView.ViewHolder {

        /*Subscribe Lay*/
//        @BindView(R.id.txtPrice)
        TextView txtAmount;
        MaterialCardView cardMainLay;
        TextView txtTitle;
        TextView txtDate;




        public PurchaseViewHolder(View parent) {
            super(parent);
            txtTitle = parent.findViewById(R.id.title);
            txtDate = parent.findViewById(R.id.txt_date);
            txtAmount = parent.findViewById(R.id.txt_amount);
            cardMainLay = parent.findViewById(R.id.cardMainLay);
//            txtPrice.setTypeface(typefaceLight);

        }

    }

    public interface OnTransactionItemClick{
        void onItemClick(Results results);
    }

}
