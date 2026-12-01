package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.databinding.ActivityHelpBinding;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.HelpResponse;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.ArrayList;
import java.util.List;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("NonConstantResourceId")
public class HelpActivity extends BaseFragmentActivity {

    private static final String TAG = HelpActivity.class.getSimpleName();
    ApiInterface apiInterface;


    HelpAdapter adapter;
    private List<HelpResponse.HelpList> helpList = new ArrayList<>();

    private ActivityHelpBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        binding = ActivityHelpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        initView();
    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        Slidr.attach(this, config);

        binding.txtTitle.setText(R.string.help);
        adapter = new HelpAdapter(getApplicationContext(), helpList);
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onViewClicked();
            }
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        binding.recyclerView.setAdapter(adapter);
        adapter.notifyDataSetChanged();
//        loadAd();

        if (LocaleManager.isRTL()) {
            binding.btnBack.setRotation(180);
        } else {
            binding.btnBack.setRotation(0);
        }


        getHelpList();
    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
//            MobileAds.initialize(this, AdminData.googleAdsId);
            /*AdRequest adRequest = new AdRequest.Builder().build();
             binding.adView.adView.loadAd(adRequest);
             binding.adView.adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    super.onAdFailedToLoad(loadAdError);
                }

                @Override
                public void onAdOpened() {
                    // Code to be executed when an ad opens an overlay that
                    // covers the screen.
                }

                @Override
                public void onAdClicked() {
                    // Code to be executed when the user clicks on an ad.
                }

                @Override
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                }
            });*/
        }
    }


    private void getHelpList() {
        if (NetworkReceiver.isConnected()) {
            Call<HelpResponse> call = apiInterface.getHelps();
            call.enqueue(new Callback<HelpResponse>() {
                @Override
                public void onResponse(Call<HelpResponse> call, Response<HelpResponse> response) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        helpList.clear();
                        helpList.addAll(response.body().getHelpList());
                        adapter.notifyDataSetChanged();
                    } else if(response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                        App.makeToast(getString(R.string.Account_block));
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(HelpActivity.this).clearDB();
                        Intent logout = new Intent(HelpActivity.this, MainActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                    }
                }

                @Override
                public void onFailure(Call<HelpResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(),  binding.parentLay, isConnected);
    }


    public void onViewClicked() {
        onBackPressed();
    }

    public class HelpAdapter extends RecyclerView.Adapter {
        private final Context context;
        private List<HelpResponse.HelpList> helpList = new ArrayList<>();
        private RecyclerView.ViewHolder viewHolder;

        public HelpAdapter(Context context, List<HelpResponse.HelpList> helpList) {
            this.context = context;
            this.helpList = helpList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.item_help, parent, false);
            viewHolder = new MyViewHolder(itemView);

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            final HelpResponse.HelpList help = helpList.get(position);
          //  ((MyViewHolder) holder).txtHelpTitle.setText(help.getHelpTitle());
            switch (help.getHelpTitle()) {

                case "Terms of Service" :{
                    if (LocaleManager.isRTL()) {

                        ((MyViewHolder) holder).txtHelpTitle.setText(R.string.item_firsttitle);
                    } else {
                        ((MyViewHolder) holder).txtHelpTitle.setText(help.getHelpTitle());
                    }
                    break;
                }
                case "Privacy Policy": {
                    if (LocaleManager.isRTL()) {

                        ((MyViewHolder) holder).txtHelpTitle.setText(R.string.item_secondtitle);
                    } else {
                        ((MyViewHolder) holder).txtHelpTitle.setText(help.getHelpTitle());
                    }
                    break;
                }
                case "Withdrawal Instructions"
                        :{
                    if (LocaleManager.isRTL()) {

                        ((MyViewHolder) holder).txtHelpTitle.setText(R.string.item_thirdtitle);
                    } else {
                        ((MyViewHolder) holder).txtHelpTitle.setText(help.getHelpTitle());
                    }
                    break;
                }
                case "Virtual Items Policy"
                        : {
                    if (LocaleManager.isRTL()) {

                        ((MyViewHolder) holder).txtHelpTitle.setText(R.string.item_fourthtitle);
                    } else {
                        ((MyViewHolder) holder).txtHelpTitle.setText(help.getHelpTitle());
                    }
                }
                break;

            }
        }


        @Override
        public int getItemCount() {
            return helpList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {


            TextView txtHelpTitle;

            RelativeLayout itemLay;

            public MyViewHolder(View view) {
                super(view);
                txtHelpTitle = view.findViewById(R.id.txtHelpTitle);
                itemLay = view.findViewById(R.id.itemLay);
                itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        onViewClicked();
                    }
                });
            }


            public void onViewClicked() {
                Intent intent = new Intent(context, PrivacyActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(Constants.TAG_TITLE, helpList.get(getAdapterPosition()).getHelpTitle());
                intent.putExtra(Constants.TAG_DESCRIPTION, helpList.get(getAdapterPosition()).getHelpDescrip());
                startActivity(intent);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(),  binding.parentLay, NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }
}
