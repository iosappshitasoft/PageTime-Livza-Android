package com.cashgate.chobi.Zego.pkbattle.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.components.cohost.StreamersList;
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.MessageRequestListener;
import com.cashgate.chobi.databinding.PkLayoutHostListItemBinding;

import java.util.ArrayList;
import java.util.List;

public class StreamersAdapter extends RecyclerView.Adapter<ViewHolder> {

    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    private  Context context;
    private List<StreamersList.Result> hostList = new ArrayList<>();
    private boolean showLoading = false;
    private RecyclerView.ViewHolder viewHolder;
    int row_index = -1;
    String user_id,streamId;

    MessageRequestListener clickListener;


    public StreamersAdapter(Context context, List<StreamersList.Result> hostList,  MessageRequestListener clickListener) {
        this.context = context;
        this.hostList = hostList;
        this.clickListener = clickListener;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.pk_layout_host_list_item, parent, false);
            viewHolder = new MyViewHolder(itemView, PkLayoutHostListItemBinding.bind(itemView));
        } else if (viewType == VIEW_TYPE_FOOTER) {
            View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
            viewHolder = new FooterViewHolder(v);
        }

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof MyViewHolder) {
            final StreamersList.Result userList = hostList.get(position);

            Log.e("STREAMERS : ",hostList.get(position).getHostName());
            ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    row_index  = position;
                    Log.e("clicked","test");
                    user_id = hostList.get(position).getHostId(); //huwavi
                    streamId = hostList.get(position).getStreamname();
                    ((MyViewHolder) holder).txtInviteSend.setVisibility(View.VISIBLE);
                    notifyDataSetChanged();
                }
            });

            ((MyViewHolder) holder).txtInviteSend.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = holder.getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        Log.e("clicked",hostList.get(position).getHostId() +"");
                        clickListener.onPkSendRequest(hostList.get(position).getHostId(), hostList.get(position).getStreamname());
                    }
                }
            });

            if(row_index == position){
                ((MyViewHolder) holder).txtInviteSend.setVisibility(View.VISIBLE);
            }else {
                ((MyViewHolder) holder).txtInviteSend.setVisibility(View.GONE);
            }

            ((MyViewHolder) holder).txtHostName.setText(hostList.get(position).getHostName()+"");
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (showLoading && isPositionFooter(position))
            return VIEW_TYPE_FOOTER;
        return VIEW_TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        int itemCount = hostList.size();
        if (showLoading)
            itemCount++;
        return itemCount;
    }

    public boolean isPositionFooter(int position) {
        return position == getItemCount() - 1 && showLoading;
    }

    public void showLoading(boolean value) {
        showLoading = value;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView userImage;

        TextView txtHostName;

        LinearLayout itemLay;

        TextView txtInviteSend;

        public MyViewHolder(View view, @NonNull PkLayoutHostListItemBinding bind) {
            super(view);
            userImage = bind.userImage;
            txtHostName = bind.txtHostName;
            itemLay = bind.itemLay;
            txtInviteSend = bind.txtInviteSend;
       }
    }

    public class FooterViewHolder extends RecyclerView.ViewHolder {


        ProgressBar progressBar;

        public FooterViewHolder(View parent) {
            super(parent);
           progressBar = parent.findViewById(R.id.progressBar);
        }
    }

}
