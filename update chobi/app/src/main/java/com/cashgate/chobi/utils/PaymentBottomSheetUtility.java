package com.cashgate.chobi.utils;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.ConsumeResponseListener;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchaseHistoryRecord;
import com.android.billingclient.api.PurchaseHistoryResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchaseHistoryParams;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.PrivacyActivity;
import com.cashgate.chobi.chobi.adapters.GemsAdapter;
import com.cashgate.chobi.chobi.adapters.GemsClickListener;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GemsPurchaseRequest;
import com.cashgate.chobi.model.GemsPurchaseResponse;
import com.cashgate.chobi.model.GemsStoreResponse;
import com.cashgate.chobi.utils.api.ApiClient;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.common.collect.ImmutableList;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class PaymentBottomSheetUtility implements PurchasesUpdatedListener {


    List<GemsStoreResponse.GemsList> gemsList = new ArrayList<>();
    com.cashgate.chobi.utils.api.ApiInterface apiInterfaceForProfile;
    static final String TAG = "PaymentBottomSheetUtili";
    private final int VIEW_TYPE_BANNER = 2;
    private String purchaseSku = "";
    private String purchasePrice = "";
    private String purchaseCurrency = "";
    private Activity activity;
    private BillingClient billingClient;
    private int currentPage = 0, limit = 100;
    boolean hasLoadMore = true;

    public PaymentBottomSheetUtility(Activity activity) {
        this.activity = activity;
        getFreeGems(currentPage);
    }


    public List<GemsStoreResponse.GemsList> getGemsList() {
        return gemsList;
    }

    public void initBilling(boolean showAlert) {
       // Log.e(TAG, "initBilling: " );
        if (billingClient == null) {
            billingClient = BillingClient.newBuilder(activity).enablePendingPurchases().setListener(this).build();
        }
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                int billingResponseCode = billingResult.getResponseCode();
                if (billingResponseCode == BillingClient.BillingResponseCode.OK) {
                    // The billing client is ready. You can query purchases here.
                    List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
                    Log.e(TAG, "initBilling: "+new Gson().toJson(gemsList));
                    for (GemsStoreResponse.GemsList gems : gemsList) {
                        if (gems.getGemTitle() != null) {
                            QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder().setProductId(gems.getGemTitle()).setProductType(BillingClient.ProductType.INAPP).build();
                            productList.add(product);
                        }
                    }
                    QueryProductDetailsParams queryProductDetailsParams = QueryProductDetailsParams.newBuilder().setProductList(productList).build();

                    billingClient.queryProductDetailsAsync(queryProductDetailsParams,
                            new ProductDetailsResponseListener() {
                                @Override
                                public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {

                                    Timber.tag(TAG).i("skuDetailsList: %s", new Gson().toJson(productDetailsList));
                                    if (showAlert) {
                                        Log.e(TAG, "iam:1 ");
                                        boolean launched = false;
                                        for (ProductDetails productDetails : productDetailsList) {
                                            String sku = productDetails.getProductId();
                                            Log.e(TAG, "onProductDetailsResponse:1 "+ sku);
                                            Log.e(TAG, "onProductDetailsResponse:2 "+purchaseSku);
                                            String price = productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice();
                                            String currency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();
                                            if (purchaseSku != null && purchaseSku.equals(sku)) {
                                                purchasePrice = price;
                                                purchaseCurrency = currency;
                                                final BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                                                        .setProductDetailsParamsList(ImmutableList.of(
                                                                BillingFlowParams.ProductDetailsParams.newBuilder()
                                                                        .setProductDetails(productDetails)
                                                                        .build()
                                                        ))
                                                        .build();
                                                activity.runOnUiThread(() -> {
                                                    BillingResult result = billingClient.launchBillingFlow(activity, flowParams);
                                                    Log.e(TAG, "launchBillingFlow result code: " + result.getResponseCode());
                                                });
                                                launched = true;
                                                break;
                                            }
                                        }
                                        if (!launched) {
                                            Log.e(TAG, "initBilling: No matching product for sku=" + purchaseSku);
                                        }
                                    } else {
                                        Log.e(TAG, "iam:2 ");
                                        for (ProductDetails productDetails : productDetailsList) {
                                            purchaseCurrency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();
                                            for (GemsStoreResponse.GemsList list : gemsList) {
                                                if (list.getViewType() == GemsAdapter.VIEW_TYPE_ITEM && list.getGemTitle().equals(productDetails.getProductId())) {
                                                    list.setGemPrice(productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice());
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                            });
                }

            }

            @Override
            public void onBillingServiceDisconnected() {
            }
        });
    }

    public void setPurchaseSku(String purchaseSku) {
        this.purchaseSku = purchaseSku;
    }

    public String getPurchasePrice() {
        return purchasePrice;
    }

    /**
     * Start a one-off purchase flow for a specific SKU without relying on preloaded gemsList.
     */
    public void purchaseSkuNow(String sku) {
        this.purchaseSku = sku;
        if (billingClient == null) {
            billingClient = BillingClient.newBuilder(activity).enablePendingPurchases().setListener(this).build();
        }
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
                    if (purchaseSku != null && !purchaseSku.isEmpty()) {
                        QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder()
                                .setProductId(purchaseSku)
                                .setProductType(BillingClient.ProductType.INAPP)
                                .build();
                        productList.add(product);
                    }
                    QueryProductDetailsParams queryProductDetailsParams =
                            QueryProductDetailsParams.newBuilder().setProductList(productList).build();

                    billingClient.queryProductDetailsAsync(queryProductDetailsParams, new ProductDetailsResponseListener() {
                        @Override
                        public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {
                            for (ProductDetails productDetails : productDetailsList) {
                                if (productDetails.getProductId().equals(purchaseSku)) {
                                    final BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                                            .setProductDetailsParamsList(ImmutableList.of(
                                                    BillingFlowParams.ProductDetailsParams.newBuilder()
                                                            .setProductDetails(productDetails)
                                                            .build()
                                            ))
                                            .build();
                                    activity.runOnUiThread(() -> {
                                        BillingResult result = billingClient.launchBillingFlow(activity, flowParams);
                                        Log.e(TAG, "launchBillingFlow (direct) result code: " + result.getResponseCode());
                                    });
                                    break;
                                }
                            }
                        }
                    });
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
            }
        });
    }


    public void openRechargeDialog(Activity activity, GemsClickListener gemsClickListener) {
        View bottomSheet = activity.getLayoutInflater().inflate(R.layout.recharge_dialog, null);
        BottomSheetDialog bottomRecharge = new BottomSheetDialog(activity, R.style.SimpleBottomDialog1); // Style here
        bottomRecharge.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
        if (bottomRecharge != null && !bottomRecharge.isShowing()) {
            bottomRecharge.show();
        }
        TextView rechargeHeader = bottomSheet.findViewById(R.id.tv1);
        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
            rechargeHeader.setText("تعبئة رصيد");
        } else {
            rechargeHeader.setText(activity.getString(R.string.recharge));
        }

        RecyclerView gems_recycler = bottomSheet.findViewById(R.id.gemRV);
        TextView gemBalTV = bottomSheet.findViewById(R.id.gemBalTV);
        gemBalTV.setText(activity.getString(R.string.available_gems) + " " + com.cashgate.chobi.model.GetSet.getGems() + " " + activity.getString(R.string.coins));
        GridLayoutManager mLayoutManager = new GridLayoutManager(activity.getApplicationContext(), 2);
        gems_recycler.setLayoutManager(mLayoutManager);
        RecyclerView.Adapter gemsAdapter = new GemsAdapter(activity, gemsList, gemsClickListener);
        gems_recycler.setAdapter(gemsAdapter);
        gems_recycler.setHasFixedSize(true);
        gemsAdapter.notifyDataSetChanged();

        MaterialButton btnCustomRecharge = bottomSheet.findViewById(R.id.getCoins);
        btnCustomRecharge.setOnClickListener(v -> {
            Intent intent = new Intent(activity, PrivacyActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            intent.putExtra(Constants.TAG_TITLE, activity.getString(R.string.get_coins));
            intent.putExtra(Constants.TAG_DESCRIPTION, "https://recharge.chobi.live/");
            activity.startActivity(intent);
        });

        mLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (((GemsAdapter) gemsAdapter).isPositionFooter(position)) {
                    return mLayoutManager.getSpanCount();
                } else if (gemsAdapter.getItemViewType(position) == VIEW_TYPE_BANNER) {
                    return mLayoutManager.getSpanCount();
                } else {
                    return 1;
                }
            }
        });
    }


    public void getFreeGems(int offset) {
        billingClient = BillingClient.newBuilder(activity).enablePendingPurchases().setListener(this).build();
        apiInterfaceForProfile = ApiClient.INSTANCE.getClient(activity).create(com.cashgate.chobi.utils.api.ApiInterface.class);
        if (NetworkReceiver.isConnected()) {
            Call<GemsStoreResponse> call = apiInterfaceForProfile.getGemsList(com.cashgate.chobi.model.GetSet.getUserId(), com.cashgate.chobi.utils.Constants.TAG_ANDROID, offset * limit, limit);
            call.enqueue(new Callback<GemsStoreResponse>() {
                @Override
                public void onResponse(Call<GemsStoreResponse> call, Response<GemsStoreResponse> response) {
                    if (offset == 0) {
                        gemsList.clear();
                    }
                    if (response.body() != null && response.body().getStatus() != null)
                        if (response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {

                            Log.e(TAG, "onResponse: "+ new Gson().toJson(response.body().getGemsList()) );

                            if (offset == 0 && response.body().getGemsList().size() < 10) {
                                gemsList.addAll(response.body().getGemsList());
                                initBilling(false);
                                /*Add banner*/
                                GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
                                bannerItem.setViewType(VIEW_TYPE_BANNER);
                                gemsList.add(bannerItem);
                            } else {
                                int gemsListSize = response.body().getGemsList().size();
                                for (int i = 0; i < gemsListSize; i++) {
                                    gemsList.add(response.body().getGemsList().get(i));
                                    if ((i + 1) % 10 == 0) {
                                        GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
                                        bannerItem.setViewType(VIEW_TYPE_BANNER);
                                        gemsList.add(bannerItem);
                                    }
                                }
                                initBilling(false);
                            }
                        } else {
                            hasLoadMore = false;
                            if (gemsList.size() == 0) {
                            }
                        }

                }

                @Override
                public void onFailure(Call<GemsStoreResponse> call, Throwable t) {
                    call.cancel();
                    if (currentPage != 0)
                        currentPage--;
                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
        }
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                && purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchaseSku.equals(purchase.getProducts().get(0))) {
                    //Consume Item to purchase again.
                    if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        payInApp(purchase);
                        handlePurchase(purchase.getPurchaseToken());
                    }
                    break;
                }
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            // Handle an error caused by a user cancelling the purchase flow.
            App.makeToast(activity.getString(R.string.purchase_cancelled));
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            // Handle an error caused by if item already owned.
            billingClient.queryPurchaseHistoryAsync(QueryPurchaseHistoryParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(), new PurchaseHistoryResponseListener() {
                @Override
                public void onPurchaseHistoryResponse(BillingResult billingResult, List<PurchaseHistoryRecord> purchasesList) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        for (PurchaseHistoryRecord purchase : purchasesList) {
                            if (purchaseSku.equals(purchase.getProducts().get(0))) {
                                handlePurchase(purchase.getPurchaseToken());
                                break;
                            }
                        }
                    }
                }
            });
        } else {
        }

    }


    void handlePurchase(String purchaseToken) {
        ConsumeParams consumeParams =
                ConsumeParams.newBuilder()
                        .setPurchaseToken(purchaseToken)
                        .build();

        ConsumeResponseListener listener = new ConsumeResponseListener() {
            @Override
            public void onConsumeResponse(BillingResult billingResult, @NonNull String purchaseToken) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {

                }
            }
        };

        billingClient.consumeAsync(consumeParams, listener);
    }

    private void payInApp(Purchase purchase) {
        if (NetworkReceiver.isConnected()) {

            GemsPurchaseRequest request = new GemsPurchaseRequest();
            request.setUserId(com.cashgate.chobi.addon.livestream.external.utils.GetSet.getUserId());
            request.setGemId(purchaseSku);
            request.setPaidAmount(/*purchaseCurrency + */"" + getPurchasePrice());
            request.setTransactionId(purchase.getOrderId());
            request.setPurchase_type("inapp");
            request.setSdk_token("");
            request.setPurchaseToken(/*Base64.encodeToString(*/purchase.getPurchaseToken()/*.getBytes(), Base64.DEFAULT)*/);
            //token and in app two lines added

            try {
                request.setTime_zone(TimeZone.getDefault().getID());
            } catch (Exception e) {
                e.printStackTrace();
            }

            Call<GemsPurchaseResponse> call = apiInterfaceForProfile.androidverifyReceipt(request);
            call.enqueue(new Callback<GemsPurchaseResponse>() {
                @Override
                public void onResponse(@NonNull Call<GemsPurchaseResponse> call, @NonNull Response<GemsPurchaseResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        GemsPurchaseResponse purchaseResponse = response.body();
                        if (response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                            com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(purchaseResponse.getAvailableGems()));
                            SharedPref.putFloat(SharedPref.GEMS, com.cashgate.chobi.model.GetSet.getGems());
//                            gemBalTV.setText(com.cashgate.chobi.model.GetSet.getGems() + " " + getString(R.string.coins));
                            Toast.makeText(activity, "Coins are updated.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<GemsPurchaseResponse> call, @NonNull Throwable t) {

                }
            });
        }
    }
}
