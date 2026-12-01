package com.cashgate.chobi.chobi.adapters;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.coin_exchange.ExchangesList;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CoinsExchangeAdapter extends RecyclerView.Adapter {

    private final Context context;
    private List<ExchangesList> exchangeList = new ArrayList<>();
    private boolean showLoading = false;
    private RecyclerView.ViewHolder viewHolder;

    private CoinExchangeClick coinExchangeClick;
    Typeface typefaceLight = null, typefaceRegular;
    String type;

    private int previousPosition =-1;
    public CoinsExchangeAdapter(Context context,String type) {
        this.context = context;
        this.type = type;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typefaceLight = context.getResources().getFont(R.font.font_light);
            typefaceRegular = context.getResources().getFont(R.font.font_regular);
        } else {
            typefaceLight = ResourcesCompat.getFont(context, R.font.font_light);
            typefaceRegular = ResourcesCompat.getFont(context, R.font.font_regular);
        }
    }

    public void setItems(List<ExchangesList> exchangeList){
        this.exchangeList = exchangeList;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(CoinExchangeClick coinExchangeClick){
        this.coinExchangeClick = coinExchangeClick;
    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context)
                .inflate(R.layout.item_coins, parent, false);
        viewHolder = new PurchaseViewHolder(itemView);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        PurchaseViewHolder viewHolder = (PurchaseViewHolder) holder;
        ExchangesList data = exchangeList.get(position);
        if(type.equals("game")) {
            viewHolder.txtAmount.setText(data.getAmount());
        }else{
            viewHolder.txtAmount.setText(GetSet.getCurrencySymbol() + " " + data.getAmount());
        }
        viewHolder.mTvCoins.setText(String.valueOf(data.getCoinCount()));

        if (data.isSelected()){
            viewHolder.mCardView.setStrokeColor(ContextCompat.getColor(context, R.color.colorPrimary));
        }else {
            viewHolder.mCardView.setStrokeColor(ContextCompat.getColor(context, R.color.white20));
        }

        viewHolder.mCardView.setOnClickListener(v -> {
            if(previousPosition!=-1) {
                exchangeList.get(previousPosition).setSelected(false);
                notifyItemChanged(previousPosition);
            }
            previousPosition = holder.getAbsoluteAdapterPosition();
            data.setSelected(true);
            coinExchangeClick.onCoinExchangeClick(data);
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return exchangeList.size();
    }

    public boolean isPositionFooter(int position) {
        return position == getItemCount() - 1 && showLoading;
    }

    public void showLoading(boolean value) {
        showLoading = value;
        notifyDataSetChanged();
    }


    public void clearSelection() {
        if (previousPosition != -1) {
            exchangeList.get(previousPosition).setSelected(false);
        }

        // Deselect all items
        for (ExchangesList item : exchangeList) {
            item.setSelected(false);
        }

        previousPosition = -1; // Reset selection index
        notifyDataSetChanged(); // Refresh UI
    }

    public class PurchaseViewHolder extends RecyclerView.ViewHolder {

        /*Subscribe Lay*/
//        @BindView(R.id.txtPrice)
        TextView txtAmount;
        TextView mTvCoins;

        MaterialCardView mCardView;




        public PurchaseViewHolder(View parent) {
            super(parent);
            mTvCoins = parent.findViewById(R.id.mTvCoins);
            txtAmount = parent.findViewById(R.id.txt_amount);
            mCardView = parent.findViewById(R.id.mCardView);
//            txtPrice.setTypeface(typefaceLight);

        }

    }

    public interface CoinExchangeClick{
        void onCoinExchangeClick(ExchangesList exchangesList);
    }

}
