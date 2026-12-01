package com.cashgate.chobi.Zego.pkbattle.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.databinding.ContentLbItemsBinding;

import java.util.List;
import java.util.Map;

public class LeaderBoardAdapter extends RecyclerView.Adapter<LeaderBoardAdapter.LBVuewHolder> {

    Context context;
    List<Map<String,String>> userList;

    public LeaderBoardAdapter(Context context, List<Map<String, String>> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public LBVuewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ContentLbItemsBinding bind = ContentLbItemsBinding.inflate(LayoutInflater.from(context), parent, false);
        return new LBVuewHolder(bind);
    }

    @Override
    public void onBindViewHolder(@NonNull LBVuewHolder holder, int position) {

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public class LBVuewHolder extends RecyclerView.ViewHolder {
        ContentLbItemsBinding bind;
        public LBVuewHolder(@NonNull ContentLbItemsBinding itemView) {
            super(itemView.getRoot());
            bind=itemView;
        }
    }
}
