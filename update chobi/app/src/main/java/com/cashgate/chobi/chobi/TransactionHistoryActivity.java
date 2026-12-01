package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.adapters.PurchaseHistoryAdapter;
import com.cashgate.chobi.databinding.ActivityTransactionHistoryBinding;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.purchase_history.PurchaseHistory;
import com.cashgate.chobi.model.purchase_history.Results;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("NonConstantResourceId")
public class TransactionHistoryActivity extends BaseFragmentActivity implements AppWebSocket.WebSocketChannelEvents, PurchaseHistoryAdapter.OnTransactionItemClick {

    private static final String TAG = TransactionHistoryActivity.class.getSimpleName();

    private String type = "all";

  /*  @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.btnSettings)
    ImageView btnSettings;
    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.rv_transactions)
    RecyclerView rvTransactions;

    @BindView(R.id.btn_types)
    Button btnTypes;*/

    private ApiInterface apiInterface;
    ProgressDialog pdLoading;
    private Boolean isLoading = false;
    private BottomSheetDialog bottomDialog;

    PurchaseHistoryAdapter purchaseHistoryAdapter;

    List<Results> purchaseHistoryList = new ArrayList<>();

    private ActivityTransactionHistoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        binding = ActivityTransactionHistoryBinding.setContentView(R.layout.activity_transaction_history);
        binding = ActivityTransactionHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        initView();
        binding.toolbar.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        binding.btnTypes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openTypesBottomSheet();
            }
        });

    }

    private void initView() {

        pdLoading = new ProgressDialog(TransactionHistoryActivity.this, R.style.CameraAlertDialog);
        pdLoading.setCancelable(false);

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        Slidr.attach(this, config);
        binding.toolbar.txtTitle.setText(getString(R.string.transaction_history));

        if (LocaleManager.isRTL()) {
            binding.toolbar.btnBack.setScaleX(-1);
        } else {
            binding.toolbar.btnBack.setScaleX(1);
        }

        setAdapter();
        getPurchaseHistory();
    }

    private void setAdapter(){
        purchaseHistoryAdapter = new PurchaseHistoryAdapter(this,false);
        purchaseHistoryAdapter.setItems(purchaseHistoryList);
        purchaseHistoryAdapter.setOnItemClickListener(this);
        binding.rvTransactions.setAdapter(purchaseHistoryAdapter);

    }

    public void showLoading() {
        /*Disable touch options*/
        isLoading = true;
        if(!pdLoading.isShowing())
            pdLoading.show();
    /*    getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);*/
    }

    public void hideLoading() {
        /*Enable touch options*/
        isLoading = false;
        if(pdLoading.isShowing())
            pdLoading.cancel();

        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this,  binding.parentLay, isConnected);
    }

    @Override
    public void onWebSocketConnected() {

    }

    @Override
    public void onWebSocketMessage(String message) {

    }

    @Override
    public void onWebSocketClose() {

    }

    @Override
    public void onWebSocketError(String description) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(this,  binding.parentLay, NetworkReceiver.isConnected());
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        /*if (requestCode == Constants.PRIME_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            setSettings();
            loadAd();
        }*/
    }

    private void openTypesBottomSheet() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.bottom_sheet_all_types_history, null);

        bottomDialog = new BottomSheetDialog(this); // Style here

        bottomDialog.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;

        bottomSheet.findViewById(R.id.btn_all_types).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                type = "all";
                getPurchaseHistory();
                binding.btnTypes.setText(getString(R.string.all_types));
                bottomDialog.dismiss();
            }
        });

        bottomSheet.findViewById(R.id.btn_purchase_of_coins).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                type = "purchase";
                getPurchaseHistory();
                binding.btnTypes.setText(getString(R.string.purchase_of_coins));
                bottomDialog.dismiss();

            }
        });

        bottomSheet.findViewById(R.id.btn_exchange_of_coins).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                type = "all";
                getPurchaseHistory();
                binding.btnTypes.setText(getString(R.string.exchange_of_coins));
                bottomDialog.dismiss();
            }
        });

        bottomSheet.findViewById(R.id.btn_withdrawal).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                type = "gifttomoney";
                getPurchaseHistory();
                binding.btnTypes.setText(getString(R.string.withdrawal));
                bottomDialog.dismiss();
            }
        });

        bottomSheet.findViewById(R.id.btn_gifttocoin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                type = "coinexchange";
                getPurchaseHistory();
                binding.btnTypes.setText(getString(R.string.gift_to_coin));
                bottomDialog.dismiss();
            }
        });

        bottomSheet.findViewById(R.id.img_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomDialog.dismiss();
            }
        });


        bottomDialog.show();
    }

    private void getPurchaseHistory() {
        if (NetworkReceiver.isConnected()) {
            showLoading();
            Call<PurchaseHistory> call = apiInterface.getPurchaseHistory(GetSet.getUserId(), type, TimeZone.getDefault().getID());
            call.enqueue(new Callback<PurchaseHistory>() {
                @Override
                public void onResponse(Call<PurchaseHistory> call, Response<PurchaseHistory> response) {
                    hideLoading();
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        purchaseHistoryList = response.body().getResults();
                        purchaseHistoryAdapter.setItems(purchaseHistoryList);
                    }
                }

                @Override
                public void onFailure(Call<PurchaseHistory> call, Throwable t) {
                    hideLoading();
                }
            });
        }
    }

    @Override
    public void onItemClick(Results results) {
        startActivity(new Intent(this, TransactionDetailsActivity.class).putExtra("data", results));
    }
}
