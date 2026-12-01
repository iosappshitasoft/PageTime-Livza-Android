package com.cashgate.chobi.Zego.pkbattle.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.activity.onCoHostClicked;
import com.cashgate.chobi.databinding.SimpleTextRvBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SimpleRecyclerViewAdapter extends RecyclerView.Adapter<SimpleRecyclerViewAdapter.AdapterViewHolder> {


    Context context;
    SimpleTextRvBinding bind;
    List<Map<String,String>> list=new ArrayList<>();
    onCoHostClicked onclick;
    public SimpleRecyclerViewAdapter(Context context, List<Map<String,String>> list, onCoHostClicked onclick) {
        this.context = context;
        this.list = list;
        this.onclick=onclick;
    }

    @NonNull
    @Override
    public AdapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        bind=SimpleTextRvBinding.inflate(LayoutInflater.from(context), parent, false);
        return new AdapterViewHolder(bind);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterViewHolder holder, int position) {
        Map<String,String> str=list.get(position);

        holder.bind.txtView.setText(str.get("match_duaration")+context.getString(R.string.mins));

        holder.bind.txtView.setOnClickListener(v->{
            onclick.onZoneTimeClicked(str);
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class AdapterViewHolder extends RecyclerView.ViewHolder{

        SimpleTextRvBinding bind;
        public AdapterViewHolder(@NonNull SimpleTextRvBinding itemView) {
            super(itemView.getRoot());
            bind=itemView;
        }
    }
}
