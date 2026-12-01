package com.cashgate.chobi.chobi.Video;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.BaseFragmentActivity;
import com.cashgate.chobi.databinding.ActivityVideoPrivacyBinding;
import com.cashgate.chobi.databinding.ItemSimpleListBinding;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.model.VideoPrivacyModel;
import com.cashgate.chobi.utils.Constants;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import timber.log.Timber;

public class DynamicPrivacyActivity extends BaseFragmentActivity {

    ActivityVideoPrivacyBinding bind;
    CustomListAdapter listAdapter;
    List<VideoPrivacyModel> privacyData = new ArrayList<>();


    @Override
    protected void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityVideoPrivacyBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());
        CommonFun.INSTANCE.changesStatusBarColor(this,true);

        privacyData = (List<VideoPrivacyModel>) getIntent().getSerializableExtra("data");


        Timber.i("privacyData %s", new Gson().toJson(privacyData));

        if (LocaleManager.isRTL()) {
            bind.backBtn.setRotation(180);
        } else {
            bind.backBtn.setRotation(0);
        }
        Timber.i("getTitle %s", getIntent().getStringExtra(Constants.TAG_TITLE));

        bind.title.setText(getIntent().getStringExtra(Constants.TAG_TITLE));

        bind.recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listAdapter = new CustomListAdapter(this, privacyData);
        bind.recyclerView.setAdapter(listAdapter);


        bind.backBtn.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });


    }


    @Override
    protected void onResume() {
        super.onResume();
    }


    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    public class CustomListAdapter extends RecyclerView.Adapter<CustomListAdapter.CustomViewHolder> {

        Context mContext;
        List<VideoPrivacyModel> listData;

        public CustomListAdapter(Context mContext, List<VideoPrivacyModel> listData) {
            this.mContext = mContext;
            this.listData = listData;
        }

        @NonNull
        @Override
        public CustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_simple_list, parent, false);
            return new CustomViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(@NonNull CustomViewHolder holder, int position) {

            holder.binding.txtReport.setText(listData.get(position).getPrivacy());
            holder.binding.radioButton.setChecked(listData.get(position).getState());

            if (listData.get(position).getState()) holder.binding.radioButton.setVisibility(View.VISIBLE);
            else holder.binding.radioButton.setVisibility(View.GONE);

            holder.binding.itemReportLay.setOnClickListener(v -> {
                String commentPrivacy;
                Log.d("test", "onBindViewHolder: " + listData.get(position).getPrivacy());
                if (listData.get(position).getPrivacy().equalsIgnoreCase(mContext.getString(R.string.settings_everyone))) {
                    commentPrivacy = "Everyone";
                } else if (listData.get(position).getPrivacy().equalsIgnoreCase(mContext.getString(R.string.settings_Fans))) {
                    commentPrivacy = "Fans";
                } else {
                    commentPrivacy = "Off";
                }
                holder.binding.radioButton.setVisibility(View.VISIBLE);
                holder.binding.radioButton.setChecked(true);
                Intent intent = getIntent();
                intent.putExtra("privacyName", commentPrivacy);
                setResult(RESULT_OK, intent);
                finish();
                Log.d("TAG", "onBindViewHolder_commentPrivacy: " + commentPrivacy);
            });

        }

        @Override
        public int getItemCount() {
            return listData.size();
        }


        public class CustomViewHolder extends RecyclerView.ViewHolder {
            private ItemSimpleListBinding binding;

            public CustomViewHolder(@NonNull View itemView) {
                super(itemView);
                binding = ItemSimpleListBinding.bind(itemView);
            }
        }
    }
}