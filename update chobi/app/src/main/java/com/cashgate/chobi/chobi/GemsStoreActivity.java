package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.databinding.ActivityGemsStoreBinding;
import com.cashgate.chobi.databinding.ItemGemsStoreBinding;
import com.cashgate.chobi.external.RandomString;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.payfort.PayFortCreateSDKToken;
import com.cashgate.chobi.model.payfort.PayfortResponse;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.google.common.collect.ImmutableList;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener;
import com.cashgate.chobi.model.GemsPurchaseRequest;
import com.cashgate.chobi.model.GemsPurchaseResponse;
import com.cashgate.chobi.model.GemsStoreResponse;
import com.cashgate.chobi.model.GetSet;
//import com.payfort.fortpaymentsdk.FortSdk;
//import com.payfort.fortpaymentsdk.callbacks.FortCallBackManager;
//import com.payfort.fortpaymentsdk.callbacks.FortCallback;
//import com.payfort.fortpaymentsdk.callbacks.FortInterfaces;
//import com.payfort.fortpaymentsdk.domain.model.FortRequest;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")
public class GemsStoreActivity extends BaseFragmentActivity implements PurchasesUpdatedListener, SwipeRefreshLayout.OnRefreshListener {

    private static final String TAG = GemsStoreActivity.class.getSimpleName();


    GemsAdapter gemsAdapter;
    List<GemsStoreResponse.GemsList> gemsList = new ArrayList<>();
    private int currentPage = 0, limit = 100;
    private GridLayoutManager mLayoutManager;
    private boolean isLoading = true, hasLoadMore = true, isSwipeEnabled = true;
    ApiInterface apiInterface;
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    private final int VIEW_TYPE_BANNER = 2;
    private final int VIEW_TYPE_PLACEHOLDER = 3;
    private BillingClient billingClient;
    private String purchaseSku = "", purchasePrice = "", purchaseCurrency = "";

    private long purchaseMicros = 0L;
    private static final float PERCENTAGE_TO_SHOW_TITLE_AT_TOOLBAR = 0.6f;
    private static final float PERCENTAGE_TO_HIDE_TITLE_DETAILS = 0.3f;
    private static final int ALPHA_ANIMATIONS_DURATION = 200;
    private boolean mIsTheTitleVisible = false;
    private boolean mIsTheTitleContainerVisible = true;
    DialogCreditGems alertDialog;
    private AppUtils appUtils;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private BottomSheetDialog bottomDialog;

    private String savedCardToken = "";

    ProfileResponse profileResponse;

    AlertDialog dialog;


    //    private FortCallBackManager fortCallback = null;
    String deviceId = "", sdkToken = "", service_command = "", signature = "", merchant_identifier = "", access_code = "";


    private ActivityGemsStoreBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        if (fortCallback == null)
//            fortCallback = FortCallback.Factory.create();

        // Generating deviceId
//        deviceId = FortSdk.getDeviceId(this);
//        Log.d("DeviceId ", deviceId);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        binding = ActivityGemsStoreBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        profileResponse = new ProfileResponse();
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        billingClient = BillingClient.newBuilder(GemsStoreActivity.this).enablePendingPurchases().setListener(this).build();
        appUtils = new AppUtils(this);
        initView();
        getFreeGems(currentPage);
        onViewClicked();
    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);
        startAlphaAnimation(binding.txtGems, 0, View.INVISIBLE);
        gemsList = getGemsPlaceHolder();
        gemsAdapter = new GemsAdapter(GemsStoreActivity.this, gemsList);
        mLayoutManager = new GridLayoutManager(getApplicationContext(), 3);
        binding.recyclerView.setLayoutManager(mLayoutManager);
        binding.recyclerView.setAdapter(gemsAdapter);
        gemsAdapter.notifyDataSetChanged();

        mLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (gemsAdapter.isPositionFooter(position)) {
                    return mLayoutManager.getSpanCount();
                } else if (gemsAdapter.getItemViewType(position) == VIEW_TYPE_BANNER) {
                    return mLayoutManager.getSpanCount();
                } else {
                    return 1;
                }
            }
        });

        binding.swipeRefreshLayout.setOnRefreshListener(this);
        Log.e("DeviceInfo", "API Level: " + Build.VERSION.SDK_INT);
        Log.e("DeviceInfo", "Version Name: " + Build.VERSION.RELEASE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
                @Override
                public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    if (scrollY > 0 && v.getChildAt(v.getChildCount() - 1) != null) {
                        if ((scrollY >= (v.getChildAt(v.getChildCount() - 1).getMeasuredHeight() - v.getMeasuredHeight())) &&
                                scrollY > oldScrollY) {
                            //code to fetch more data for endless scrolling
                            if (isLoading && hasLoadMore) {
                                isLoading = false;
                                currentPage++;
                            }
                            if (hasLoadMore) {
                                // End has been reached
                                getFreeGems(currentPage);
                                isLoading = true;
                            }
                        }
                    }
                }
            });
        } else {
            binding.nestedScrollView.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
                @Override
                public void onScrollChanged() {
                    View view = binding.nestedScrollView.getChildAt(binding.nestedScrollView.getChildCount() - 1);
                    int diff = (view.getBottom() - (binding.nestedScrollView.getHeight() + binding.nestedScrollView
                            .getScrollY()));

                    if (binding.nestedScrollView.getScrollY() > 0 && diff == 0) {
                        if (isLoading && hasLoadMore) {
                            isLoading = false;
                            currentPage++;
                        }
                        if (hasLoadMore) {
                            // End has been reached
                            getFreeGems(currentPage);
                            isLoading = true;
                        }
                    }
                }
            });
        }

        binding.appBar.addOnOffsetChangedListener(new AppBarLayout.OnOffsetChangedListener() {
            @Override
            public void onOffsetChanged(AppBarLayout appBarLayout, int verticalOffset) {
                int maxScroll = appBarLayout.getTotalScrollRange();
                float percentage = (float) Math.abs(verticalOffset) / (float) maxScroll;

                handleAlphaOnTitle(percentage);
                handleToolbarTitleVisibility(percentage);
            }
        });


        if (LocaleManager.isRTL()) {
            binding.btnBack.setRotation(180);
        } else {
            binding.btnBack.setRotation(0);
        }

        binding.getCoins.setOnClickListener(V -> {
         /*   Intent intent = new Intent(this, PrivacyActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            intent.putExtra(Constants.TAG_TITLE, getString(R.string.get_coins));
            intent.putExtra(Constants.TAG_DESCRIPTION, "https://recharge.chobi.live/");
            startActivity(intent);*/

            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://recharge.chobi.live/"));
            startActivity(browserIntent);
        });

        binding.purchaseBtn.setOnClickListener( V -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://purchase.chobi.live/"));
            startActivity(browserIntent);
        });

    }

    private void handleToolbarTitleVisibility(float percentage) {
        if (percentage >= PERCENTAGE_TO_SHOW_TITLE_AT_TOOLBAR) {

            if (!mIsTheTitleVisible) {
                startAlphaAnimation(binding.txtGems, ALPHA_ANIMATIONS_DURATION, View.VISIBLE);
                mIsTheTitleVisible = true;
            }

        } else {

            if (mIsTheTitleVisible) {
                startAlphaAnimation(binding.txtGems, ALPHA_ANIMATIONS_DURATION, View.INVISIBLE);
                mIsTheTitleVisible = false;
            }
        }
    }

    private void handleAlphaOnTitle(float percentage) {
        if (percentage >= PERCENTAGE_TO_HIDE_TITLE_DETAILS) {
            if (mIsTheTitleContainerVisible) {
                startAlphaAnimation(binding.headerLay, ALPHA_ANIMATIONS_DURATION, View.INVISIBLE);
                mIsTheTitleContainerVisible = false;
            }

        } else {

            if (!mIsTheTitleContainerVisible) {
                startAlphaAnimation(binding.headerLay, ALPHA_ANIMATIONS_DURATION, View.VISIBLE);
                mIsTheTitleContainerVisible = true;
            }
        }
    }

    public static void startAlphaAnimation(View v, long duration, int visibility) {
        AlphaAnimation alphaAnimation = (visibility == View.VISIBLE)
                ? new AlphaAnimation(0f, 1f)
                : new AlphaAnimation(1f, 0f);

        alphaAnimation.setDuration(duration);
        alphaAnimation.setFillAfter(true);
        v.startAnimation(alphaAnimation);
    }

    private List<GemsStoreResponse.GemsList> getGemsPlaceHolder() {
        List<GemsStoreResponse.GemsList> gemsLists = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            gemsLists.add(null);
        }
        return gemsLists;
    }

    private void getFreeGems(int offset) {
        if (NetworkReceiver.isConnected()) {
            binding.nullLay.nullLay.setVisibility(View.GONE);
            if (!binding.swipeRefreshLayout.isRefreshing() && offset != 0) {
                gemsAdapter.showLoading(true);
            }
            Log.d(TAG, "getFreeGems: Params" + GetSet.getUserId() + "," + Constants.TAG_ANDROID + "," + offset * limit + "," + limit);
            Call<GemsStoreResponse> call = apiInterface.getGemsList(GetSet.getUserId(), Constants.TAG_ANDROID, offset * limit, limit);
            call.enqueue(new Callback<GemsStoreResponse>() {
                @Override
                public void onResponse(Call<GemsStoreResponse> call, Response<GemsStoreResponse> response) {
                    try{
                        if (offset == 0) {
                            gemsList.clear();
                        }
                        if (response.body().getStatus() != null && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            binding.nullLay.nullLay.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.VISIBLE);
                            if (offset == 0 && response.body().getGemsList().size() < 10) {
                                gemsList.addAll(response.body().getGemsList());
                                initBilling(false);
                                /*Add banner*/
//                            GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
//                            bannerItem.setViewType(VIEW_TYPE_BANNER);
//                            gemsList.add(bannerItem);
                            } else {
                                int gemsListSize = response.body().getGemsList().size();
                                for (int i = 0; i < gemsListSize; i++) {
                                    gemsList.add(response.body().getGemsList().get(i));
                                    if ((i + 1) % 10 == 0) {
                                        /*Add banner*/
//                                    GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
//                                    bannerItem.setViewType(VIEW_TYPE_BANNER);
//                                    gemsList.add(bannerItem);
                                    }
                                }
                                initBilling(false);
                            }
                        }
                        else {
                            swipeRefresh(false);
                            hasLoadMore = false;
                            if (gemsList.size() == 0) {
                                binding.recyclerView.setVisibility(View.GONE);
                                binding.nullLay.nullLay.setVisibility(View.VISIBLE);
                                binding.nullLay.nullText.setVisibility(View.VISIBLE);
                                binding.nullLay.nullImage.setImageDrawable(ContextCompat.getDrawable(GemsStoreActivity.this, R.drawable.coin));
                                binding.nullLay.nullText.setTextColor(ContextCompat.getColor(GemsStoreActivity.this, R.color.colorWhite));
                                binding.nullLay.nullText.setText(getString(R.string.no_gems_list_found));
                            }
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }


                    // crash log fixes
                  /*  if (response.body().getStatus() != null && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        binding.nullLay.nullLay.setVisibility(View.GONE);
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        if (offset == 0 && response.body().getGemsList().size() < 10) {
                            gemsList.addAll(response.body().getGemsList());
                            initBilling(false);
                            *//*Add banner*//*
//                            GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
//                            bannerItem.setViewType(VIEW_TYPE_BANNER);
//                            gemsList.add(bannerItem);
                        } else {
                            int gemsListSize = response.body().getGemsList().size();
                            for (int i = 0; i < gemsListSize; i++) {
                                gemsList.add(response.body().getGemsList().get(i));
                                if ((i + 1) % 10 == 0) {
                                    *//*Add banner*//*
//                                    GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
//                                    bannerItem.setViewType(VIEW_TYPE_BANNER);
//                                    gemsList.add(bannerItem);
                                }
                            }
                            initBilling(false);
                        }
                    }
                    else {
                        swipeRefresh(false);
                        hasLoadMore = false;
                        if (gemsList.size() == 0) {
                            binding.recyclerView.setVisibility(View.GONE);
                            binding.nullLay.nullLay.setVisibility(View.VISIBLE);
                            binding.nullLay.nullText.setVisibility(View.VISIBLE);
                            binding.nullLay.nullImage.setImageDrawable(ContextCompat.getDrawable(GemsStoreActivity.this, R.drawable.coin));
                            binding.nullLay.nullText.setTextColor(ContextCompat.getColor(GemsStoreActivity.this, R.color.colorWhite));
                            binding.nullLay.nullText.setText(getString(R.string.no_gems_list_found));
                        }
                    }
*/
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
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                gemsAdapter.showLoading(false);
            } else {
                if (gemsList.size() == 0) {
                    binding.nullLay.nullText.setVisibility(View.GONE);
                    binding.nullLay.nullText.setText(getString(R.string.no_internet_connection));
                }
                swipeRefresh(false);
            }
        }
    }

    private void swipeRefresh(final boolean refresh) {
        binding.swipeRefreshLayout.setRefreshing(refresh);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), binding.parentLay, isConnected);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_right_out);
    }


    public void onViewClicked() {
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        binding.btnFreeGems.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent freeGems = new Intent(GemsStoreActivity.this, EarnGemsActivity.class);
                freeGems.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(freeGems);
            }
        });

    }

    @Override
    public void onRefresh() {
        currentPage = 0;
        hasLoadMore = true;
        getFreeGems(currentPage);
        getProfile();
    }

    void handlePurchase(String purchaseToken) {
        // Purchase retrieved from BillingClient#queryPurchases or your PurchasesUpdatedListener.

        // Verify the purchase.
        // Ensure entitlement was not already granted for this purchaseToken.
        // Grant entitlement to the user.

        ConsumeParams consumeParams =
                ConsumeParams.newBuilder()
                        .setPurchaseToken(purchaseToken)
                        .build();

        ConsumeResponseListener listener = new ConsumeResponseListener() {
            @Override
            public void onConsumeResponse(BillingResult billingResult, String purchaseToken) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    // Handle the success of the consume operation.
                }
            }
        };

        billingClient.consumeAsync(consumeParams, listener);
    }

    @Override
    public void onPurchasesUpdated(BillingResult billingResult, @Nullable List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                && purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchaseSku.equals(purchase.getProducts().get(0))) {
                    //Consume Item to purchase again.
                    if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        payInApp(purchase.getOrderId(), "inapp", "", purchase.getPurchaseToken());
                        handlePurchase(purchase.getPurchaseToken());
                    }
                    break;
                }
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            // Handle an error caused by a user cancelling the purchase flow.
            App.makeToast(getString(R.string.purchase_cancelled));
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
            // Handle any other error codes.
//            App.makeToast("" + responseCode);
        }

    }

    public class GemsAdapter extends RecyclerView.Adapter {

        private final Context context;
        private List<GemsStoreResponse.GemsList> gemsList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;
        Typeface typefaceLight = null, typefaceRegular;

        public GemsAdapter(Context context, List<GemsStoreResponse.GemsList> gemsList) {
            this.context = context;
            this.gemsList = gemsList;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                typefaceLight = getResources().getFont(R.font.font_light);
                typefaceRegular = getResources().getFont(R.font.font_regular);
            } else {
                typefaceLight = ResourcesCompat.getFont(context, R.font.font_light);
                typefaceRegular = ResourcesCompat.getFont(context, R.font.font_regular);
            }
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_gems_store, parent, false);
                viewHolder = new MyViewHolder(itemView, ItemGemsStoreBinding.bind(itemView));
            } else if (viewType == VIEW_TYPE_PLACEHOLDER) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.placeholder_gems_store, parent, false);
                viewHolder = new PlaceHolder(itemView);
            } else if (viewType == VIEW_TYPE_BANNER) {
                View v;
                if (GetSet.getPremiumMember() != null && GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                    v = LayoutInflater.from(context).inflate(R.layout.layout_prime_banner, parent, false);
                    viewHolder = new PrimeViewHolder(v);
                } else if (GetSet.isOncePurchased()) {
                    v = LayoutInflater.from(context).inflate(R.layout.layout_renewal_banner, parent, false);
                    viewHolder = new RenewalViewHolder(v);
                } else {
                    v = LayoutInflater.from(context).inflate(R.layout.layout_prime_banner, parent, false);
                    viewHolder = new PrimeViewHolder(v);
                }
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                final GemsStoreResponse.GemsList gems = gemsList.get(position);
                ((MyViewHolder) holder).txtGemsCount.setText("" + Math.round(gems.getGemCount()));
                ((MyViewHolder) holder).txtPrice.setText(gems.getGemPrice());
                Glide.with(context)
                        /*.load(Constants.GEMS_IMAGE_URL + gems.getGemIcon())*/
                        .load(gems.getGemIcon())
                        .apply(new RequestOptions().placeholder(R.drawable.diamond).error(R.drawable.diamond).dontAnimate().diskCacheStrategy(DiskCacheStrategy.ALL))
                        .into(((MyViewHolder) holder).giftImage);
            } else if (holder instanceof PlaceHolder) {

            } else if (holder instanceof PrimeViewHolder) {
                if (GetSet.getPremiumMember() != null && GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                    ((PrimeViewHolder) holder).btnSubscribe.setVisibility(View.GONE);
                    ((PrimeViewHolder) holder).premiumLay.setVisibility(View.VISIBLE);
                } else {
                    ((PrimeViewHolder) holder).premiumLay.setVisibility(View.GONE);
                    ((PrimeViewHolder) holder).btnSubscribe.setVisibility(View.VISIBLE);
                }
                ((PrimeViewHolder) holder).txtPrimeTitle.setText(AppUtils.getPrimeTitle(context));
                ((PrimeViewHolder) holder).txtPrice.setText(AppUtils.getPrimeContent(context));
            } else if (holder instanceof RenewalViewHolder) {
                RenewalViewHolder renewalViewHolder = (RenewalViewHolder) holder;
                ((RenewalViewHolder) holder).renewalLay.setVisibility(View.VISIBLE);

            } else if (holder instanceof FooterViewHolder) {
                FooterViewHolder footerHolder = (FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            else if (gemsList == null || gemsList.size() == 0 ||
                    position > gemsList.size() || gemsList.get(position) == null)
                return VIEW_TYPE_PLACEHOLDER;
            else if (gemsList.get(position).getViewType() == VIEW_TYPE_BANNER) {
                return VIEW_TYPE_BANNER;
            } else
                return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = gemsList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
            notifyDataSetChanged();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {


            ImageView giftImage;

            TextView txtGemsCount;

            TextView txtPrice;

            CardView itemLay;

            public MyViewHolder(View view, @NonNull ItemGemsStoreBinding bind) {
                super(view);
                giftImage = bind.giftImage;
                txtGemsCount = bind.txtGemsCount;
                txtPrice = bind.txtPrice;
                itemLay = bind.itemLay;

                txtGemsCount.setTypeface(typefaceRegular);
                txtPrice.setTypeface(typefaceRegular);

                itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        purchaseSku = gemsList.get(getAdapterPosition()).getGemTitle();
                        purchasePrice = gemsList.get(getAdapterPosition()).getGemPrice();
                        purchaseMicros = gemsList.get(getAdapterPosition()).getPrice_amount_micros();
                        initBilling(true);
                    }
                });
            }
        }

        private void openGatewaysBottomSheet() {
            View bottomSheet = getLayoutInflater().inflate(R.layout.bottom_sheet_gateways, null);

            bottomDialog = new BottomSheetDialog(context); // Style here

            bottomDialog.setContentView(bottomSheet);
            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;

            bottomSheet.findViewById(R.id.btn_google_pay).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    initBilling(true);
                    bottomDialog.dismiss();
                }
            });

            bottomSheet.findViewById(R.id.btn_paypal).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bottomDialog.dismiss();

                }
            });

            bottomSheet.findViewById(R.id.btn_aws).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bottomDialog.dismiss();
                    createPayFortSDKToken();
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

        public class PlaceHolder extends RecyclerView.ViewHolder {

            ShimmerFrameLayout shimmerLayout;

            public PlaceHolder(View view) {
                super(view);
                shimmerLayout = view.findViewById(R.id.shimmerLayout);
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {


            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                progressBar = parent.findViewById(R.id.progressBar);
            }
        }

        public class PrimeViewHolder extends RecyclerView.ViewHolder {

            /*Subscribe Lay*/

            TextView txtPrice;

            Button btnSubscribe;

            MaterialCardView subscribeLay;

            TextView txtPrimeTitle;

            RelativeLayout premiumLay;

            RelativeLayout primeBgLay;


            public PrimeViewHolder(View parent) {
                super(parent);
                txtPrice = parent.findViewById(R.id.txtPrice);
                btnSubscribe = parent.findViewById(R.id.btnSubscribe);
                subscribeLay = parent.findViewById(R.id.subscribeLay);
                txtPrimeTitle = parent.findViewById(R.id.txtPrimeTitle);
                premiumLay = parent.findViewById(R.id.premiumLay);
                primeBgLay = parent.findViewById(R.id.primeBgLay);

               /* RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.setMargins(5, 10, 5, 30);*/
                //subscribeLay.setLayoutParams(params);
                txtPrimeTitle.setTypeface(typefaceLight);
                txtPrice.setTypeface(typefaceLight);
                btnSubscribe.setTypeface(typefaceLight);

                subscribeLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (GetSet.getPremiumMember() != null && !GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                            App.preventMultipleClick(btnSubscribe);
                            App.preventMultipleClick(subscribeLay);
                            startActivity(new Intent(getApplicationContext(), PrimeActivity.class));
                        }
                    }
                });
            }

        }

        public class RenewalViewHolder extends RecyclerView.ViewHolder {

            Button btnRenewal;

            RelativeLayout renewalBgLay;

            RelativeLayout renewalLay;

            TextView txtRenewalTitle;

            TextView txtRenewalDes;

            public RenewalViewHolder(View parent) {
                super(parent);
                btnRenewal = parent.findViewById(R.id.btnRenewal);
                renewalBgLay = parent.findViewById(R.id.renewalBgLay);
                renewalLay = parent.findViewById(R.id.renewalLay);
                txtRenewalTitle = parent.findViewById(R.id.txtRenewalTitle);
                txtRenewalDes = parent.findViewById(R.id.txtRenewalDes);

                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.setMargins(5, 10, 5, 30);
                renewalLay.setLayoutParams(params);
                txtRenewalTitle.setTypeface(typefaceLight);
                txtRenewalDes.setTypeface(typefaceLight);
                btnRenewal.setTypeface(typefaceLight);

                btnRenewal.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (GetSet.getPremiumMember() != null && !GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                            App.preventMultipleClick(btnRenewal);
                            App.preventMultipleClick(renewalLay);
                            startActivity(new Intent(getApplicationContext(), PrimeActivity.class));
                        }
                    }
                });
            }
        }
    }


    private void initBilling(boolean showAlert) {
        billingClient.startConnection(new BillingClientStateListener() {

            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                int billingResponseCode = billingResult.getResponseCode();
                if (billingResponseCode == BillingClient.BillingResponseCode.OK) {
                    // The billing client is ready. You can query purchases here.
                    List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
                    for (GemsStoreResponse.GemsList gems : gemsList) {
                        if (gems.getGemTitle() != null) {
                            QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder().setProductId(gems.getGemTitle())
                                    .setProductType(BillingClient.ProductType.INAPP).build();
                            productList.add(product);
                        }
                    }
                    QueryProductDetailsParams queryProductDetailsParams =
                            QueryProductDetailsParams.newBuilder().setProductList(productList).build();

                    billingClient.queryProductDetailsAsync(queryProductDetailsParams,
                            new ProductDetailsResponseListener() {
                                @Override
                                public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {
                                    // Process the result.
                                    Timber.tag(TAG).i("skuDetailsList: %s", new Gson().toJson(productDetailsList));
//                                  Timber.i("skuDetailsList getDebugMessage %s", billingResult.getDebugMessage());
//                                  Timber.i("skuDetailsList getResponseCode %s", billingResult.getResponseCode());

                                    if (showAlert) {
                                        for (ProductDetails productDetails : productDetailsList) {
                                            String sku = productDetails.getProductId();
                                            String price = productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice();
                                            String currency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();


                                            long micros = productDetails.getOneTimePurchaseOfferDetails().getPriceAmountMicros();
                                            if (purchaseSku.equals(sku)) {
                                                purchasePrice = price;
                                                purchaseCurrency = currency;
                                                purchaseMicros = micros;
                                                // Retrieve a value for "skuDetails" by calling querySkuDetailsAsync().
                                                BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                                                        .setProductDetailsParamsList(ImmutableList.of(
                                                                BillingFlowParams.ProductDetailsParams.newBuilder()
                                                                        // retrieve a value for "productDetails" by calling queryProductDetailsAsync()
                                                                        .setProductDetails(productDetails)
                                                                        .build()
                                                        ))
                                                        .build();
                                                BillingResult result = billingClient.launchBillingFlow(GemsStoreActivity.this, flowParams);
                                            }
                                        }
                                    } else {
                                        Timber.i("skuDetailsList %s", "else enter");
                                        for (ProductDetails productDetails : productDetailsList) {
                                            purchaseCurrency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();
                                            for (GemsStoreResponse.GemsList list : gemsList) {
                                                if (list.getViewType() == VIEW_TYPE_ITEM && list.getGemTitle().equals(productDetails.getProductId())) {
                                                    Log.e("***************", "formatted: " + productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice());
                                                    list.setGemPrice(productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice());
                                                    list.setPrice_amount_micros(productDetails.getOneTimePurchaseOfferDetails().getPriceAmountMicros());
                                                    break;
                                                }
                                            }
                                        }
                                        mainHandler.post(new Runnable() {
                                            public void run() {
                                                if (binding.swipeRefreshLayout.isRefreshing()) {
                                                    gemsAdapter.showLoading(false);
                                                    swipeRefresh(false);
                                                    gemsAdapter.notifyDataSetChanged();
                                                    isLoading = true;
                                                } else {
                                                    gemsAdapter.showLoading(false);
                                                    gemsAdapter.notifyDataSetChanged();
                                                }
                                            }
                                        });
                                    }
                                }

                            });
                }

            }

            @Override
            public void onBillingServiceDisconnected() {
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
            }
        });
    }


    private void payInApp(String orderId, String purchaseType, String sdkToken, String purchaseToken) {
        if (NetworkReceiver.isConnected()) {
            GemsPurchaseRequest request = new GemsPurchaseRequest();
            request.setUserId(GetSet.getUserId());
            request.setGemId(purchaseSku);
            request.setPaidAmount(/*purchaseCurrency + */"" + purchasePrice);
            request.setTransactionId(orderId);
            request.setPurchase_type(purchaseType);
            request.setSdk_token(sdkToken);
            request.setPurchaseToken(/*Base64.encodeToString(*/purchaseToken/*.getBytes(), Base64.DEFAULT)*/);
            try {
                request.setTime_zone(TimeZone.getDefault().getID());
            } catch (Exception e) {
                e.printStackTrace();
            }
            Call<GemsPurchaseResponse> call = apiInterface.androidverifyReceipt(request);
            call.enqueue(new Callback<GemsPurchaseResponse>() {
                @Override
                public void onResponse(@NonNull Call<GemsPurchaseResponse> call, @NonNull Response<GemsPurchaseResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        GemsPurchaseResponse purchaseResponse = response.body();
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            GetSet.setGems(Float.valueOf(purchaseResponse.getAvailableGems()));
                            GetSet.setAvailableGems(purchaseResponse.getAvailableGems());
                            SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                            binding.txtAvailableGems.setText( GetSet.getAvailableGems()+"");
                            showAlertDialog(getString(R.string.gems_purchase_response));
                            getProfile();
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<GemsPurchaseResponse> call, @NonNull Throwable t) {

                }
            });
        }
    }

    private void showAlertDialog(String message) {
        if (isFinishing() || isDestroyed()) return;
        if (alertDialog != null && alertDialog.isAdded()) return;
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (alertDialog != null && alertDialog.isAdded()) return;
        alertDialog = new DialogCreditGems();
        alertDialog.setContext(GemsStoreActivity.this);
        alertDialog.setCancelable(false);
        alertDialog.setMessage(message);
        alertDialog.setCallBack(new OnOkCancelClickListener() {
            @Override
            public void onOkClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
            }

            @Override
            public void onCancelClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
            }
        });
            try {
                androidx.fragment.app.FragmentManager fm = getSupportFragmentManager();
                if (fm != null) {
                    if (!fm.isStateSaved()) {
                        alertDialog.show(fm, TAG);
                    } else {
                        androidx.fragment.app.FragmentTransaction ft = fm.beginTransaction();
                        ft.add(alertDialog, TAG);
                        ft.commitAllowingStateLoss();
                    }
                }
            } catch (IllegalStateException ignored) {
                // Activity state already saved; skip showing dialog
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Long gems = GetSet.getGems().longValue();
//        txtAvailableGems.setText(gems + " " + getString(R.string.coins));
        binding.txtAvailableGems.setText(/*GetSet.getGems()+"\n"+GetSet.getAvailableGems()+"\n"+*/ GetSet.getAvailableGems());
        AppUtils.showSnack(getApplicationContext(), binding.parentLay, NetworkReceiver.isConnected());
        registerNetworkReceiver();
        getProfile();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
//        fortCallback.onActivityResult(requestCode,resultCode,data);
    }

    private void preparePayFort() {
        // prepare payment request
//        FortRequest fortrequest = new FortRequest();
//        fortrequest.setRequestMap(collectRequestMap(sdkToken));
//        fortrequest.setShowResponsePage(true); // to [display/use] the SDK response page
//        // execute payment request callSdk(fortrequest);
//        callSdk(fortrequest);
    }

    private Map collectRequestMap(String sdkToken) {

        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        String ip = Formatter.formatIpAddress(wm.getConnectionInfo().getIpAddress());
        String address = "";
        try {
            address = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }

        Map requestMap = new HashMap<>();
//        requestMap.put("command", "PURCHASE");
//        requestMap.put("customer_email", "Samasdasd@gmail.com");
//        requestMap.put("currency", "AED");
//        requestMap.put("amount", "100");
//        requestMap.put("language", "en");
//        requestMap.put("merchant_reference", merchant_identifier);
//        requestMap.put("customer_name", "Samasdasd");
//        requestMap.put("customer_ip", ip);
//        requestMap.put("payment_option", "VISA");
//        requestMap.put("eci", "ECOMMERCE");
//        requestMap.put("order_description", "DESCRIPTION");
//        requestMap.put("sdk_token", sdkToken);

        //purchaseCurrency + " " + purchasePrice

        String random = new RandomString().nextString();

        String finalStr = "";
//        purchasePrice = "3.69";
//        purchasePrice = "4";
//        purchasePrice = "4.00";
//        purchasePrice = "RS 4.00";
//        purchasePrice = "RS 4";
//        purchasePrice = "RS 3.069";

        float priceAmount = purchaseMicros / 1000000.0f;

        double doubleValue = priceAmount * 100;
        int value = (int) doubleValue;
        finalStr = String.valueOf(value);

//        try {
//            String[] splited = purchasePrice.split("\\s+");
//            double doubleValue = Double.parseDouble(splited[1]) * 100;
//            int value = (int) doubleValue;
//
//            finalStr = String.valueOf(value);
//            Log.e("***************", "finalStr : " + finalStr);
//        }catch (Exception e){
//
//            try {
//                double doubleValue = Double.parseDouble(purchasePrice) * 100;
//                int value = (int) doubleValue;
//
//                finalStr = String.valueOf(value);
//            }catch (Exception exception){ }
//
//        }

        Log.e("***************", "finalStr : " + finalStr);


        requestMap.put("command", "PURCHASE");
        requestMap.put("customer_email", "android@cashgatetech.com");
        requestMap.put("currency", "AED");
        requestMap.put("amount", finalStr);
        requestMap.put("language", "en");
        requestMap.put("merchant_reference", random);
        requestMap.put("sdk_token", sdkToken);
        if (savedCardToken != null && savedCardToken.length() > 0) {
            requestMap.put("token_name", savedCardToken);
        }

        System.out.println("start : " + random);
        System.out.println("sdkToken : " + savedCardToken);
        return requestMap;
    }

    /*private void callSdk(FortRequest fortrequest) {

        try {
            FortSdk.getInstance().registerCallback(GemsStoreActivity.this, fortrequest,
                    FortSdk.ENVIRONMENT.TEST, 5, fortCallback, new FortInterfaces.OnTnxProcessed() {
                        @Override
                        public void onCancel(Map requestParamsMap, Map responseMap) {
                            Log.d("Cancelled ", responseMap.toString());

                            //Toast.makeText(GemsStoreActivity.this, "Cancel", Toast.LENGTH_LONG).show();
                        }
                        @Override
                        public void onSuccess(Map requestParamsMap, Map fortResponseMap) {    //TODO: handle me
                            Log.i("Success ", fortResponseMap.toString());
                            //Toast.makeText(GemsStoreActivity.this, "Success", Toast.LENGTH_LONG).show();
                            String amount = requestParamsMap.get("amount").toString();

                            if (amount != null && amount.length() > 0){
                                double doubleValue = Double.parseDouble(amount) / 100;
                                try {
                                    purchasePrice = String.valueOf(doubleValue);
                                }catch (Exception e){ e.printStackTrace();}
                            }

                            sdkToken = String.valueOf(requestParamsMap.get("token_name"));
                            if (sdkToken == null || sdkToken.length() == 0){
                                sdkToken = "";
                            }

                            System.out.println("success: " + sdkToken);
                            payInApp(requestParamsMap.get("merchant_reference").toString(), "payfort", sdkToken);
                            System.out.println("success: " + requestParamsMap.get("merchant_reference").toString());
                        }
                        @Override
                        public void onFailure(Map requestParamsMap,
                                              Map fortResponseMap) {
                            Log.e("Failure ", fortResponseMap.toString());
                            //Toast.makeText(GemsStoreActivity.this, "Failure: " + fortResponseMap.toString(), Toast.LENGTH_LONG).show();
                        }
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }*/

    private void createPayFortSDKToken() {
        if (NetworkReceiver.isConnected()) {
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                gemsAdapter.showLoading(true);
            }
            Call<PayFortCreateSDKToken> call = apiInterface.createPayFortSDKToken(deviceId, GetSet.getUserId());
            call.enqueue(new Callback<PayFortCreateSDKToken>() {
                @Override
                public void onResponse(Call<PayFortCreateSDKToken> call, Response<PayFortCreateSDKToken> response) {
                    gemsAdapter.showLoading(false);
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        binding.nullLay.nullLay.setVisibility(View.GONE);
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        savedCardToken = response.body().getSaved_card_token();

                        PayfortResponse payfortResponse = response.body().getPayfortResponse();
                        if (payfortResponse != null) {
                            sdkToken = payfortResponse.getSdkToken();
                            signature = payfortResponse.getSignature();
                            merchant_identifier = payfortResponse.getMerchantIdentifier();
                            access_code = payfortResponse.getAccessCode();
                            service_command = payfortResponse.getServiceCommand();

                            preparePayFort();
                        }
                    }

                }

                @Override
                public void onFailure(Call<PayFortCreateSDKToken> call, Throwable t) {
                    call.cancel();

                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                gemsAdapter.showLoading(false);
            } else {
                if (gemsList.size() == 0) {
                    binding.nullLay.nullText.setVisibility(View.GONE);
                    binding.nullLay.nullText.setText(getString(R.string.no_internet_connection));
                }
                swipeRefresh(false);
            }
        }
    }

    private void confirmDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent profileIntent = new Intent(GemsStoreActivity.this, EditProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                dialog.cancel();
            }
        });
        builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        dialog = builder.create();
        dialog.show();
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(GemsStoreActivity.this, R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);
    }

    private void getProfile() {

        // if (isConnected && GetSet.isIsLogged()) {

        if (NetworkReceiver.isConnected()) {

            if (GetSet.getUserId() != null && apiInterface != null) {
                ProfileRequest request = new ProfileRequest();
                request.setUserId(GetSet.getUserId());
                request.setProfileId(GetSet.getUserId());
                Call<ProfileResponse> call = apiInterface.getProfile(request);
                call.enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {

                        try {
                            binding.swipeRefreshLayout.setRefreshing(false);
                            ProfileResponse profile = response.body();
                            if (profile.getStatus().equals(Constants.TAG_TRUE)) {

                                Timber.d("onResponse: %s", App.getGsonPrettyInstance().toJson(response.body()));


                                profileResponse = profile;
                                GetSet.setUserId(profile.getUserId());
                                /*GetSet.setLoginId(profile.getLoginId());*/
                                GetSet.setName(profile.getName());
                                GetSet.setUserName(profile.getUserName());
                                GetSet.setDob(profile.getDob());
                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setGender(profile.getGender());
                                GetSet.setUserImage(profile.getUserImage());
                                /*GetSet.setLocation(profile.getLocation());*/
                                GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                                GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                                GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0L);
                                GetSet.setGems(profile.getAvailableGems() != null ? Float.valueOf(profile.getAvailableGems()) : 0F);
                                GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(String.valueOf(profile.getVideosCount())) : 0L);
                                /*GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0L);*/
                                GetSet.setPremiumMember(profile.getPremiumMember());
                                GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                                /*GetSet.setPrivacyAge(profile.getPrivacyAge());*/
                                GetSet.setPrivacyContactMe(String.valueOf(profile.getUserCanMessage()));
                                /*GetSet.setShowNotification(profile.getShowNotification());*/
                                GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                                GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                                GetSet.setGiftEarnings(String.format("%.0f", profile.getGiftEarnings()));
                                GetSet.setAvailableGems(String.valueOf(profile.getAvailableGems()));
                                GetSet.setReferalLink(profile.getReferalLink());
                                GetSet.setCreatedAt(profile.getCreatedAt());
                                GetSet.setBio(profile.getBio());
                                GetSet.setCurrencySymbol(profile.getMoneyCurrencySymbol());
                                GetSet.setLikes(profile.getLikes());

                                GetSet.setBioLink(profile.getBioLink());
                                GetSet.setSnapchatId(profile.getSnapchatLink());
                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setPostCommand(profile.getCommentPrivacy());
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                                GetSet.setSendMessage(profile.getMessagePrivacy());

                                GetSet.setPaypal_id(profile.getPaypalId());
                                GetSet.setDebitedAmountFor24Hour(profile.getDebited_amount_for_24hr());
                                GetSet.setMaximumWithDrawlAmountFor24Hour(profile.getMaximum_withdraw_amount_per_24hr());
                                GetSet.setEmail(profile.getAcct_mailid());
                                GetSet.setCoinPurchaseCount(profile.getCoin_purchase_count());

                                GetSet.setInstaId(profile.getInsta_id());
                                GetSet.setFacebookId(profile.getFacebook_id());

                                GetSet.setIdDocumentFilename(profile.getIdDocumentFilename());
                                GetSet.setIsProfileVerified(profile.isProfileVerified());
                                GetSet.setVerified_user(profile.getVerified_user());
                                GetSet.setLevel(profile.getLevel());
                                GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                                GetSet.setLast_gifted_date(profile.getLast_gifted_date());
                                GetSet.setIsPhoneVerified(profile.isPhoneVerified());
                                GetSet.setIsEmailVerified(profile.isEmailVerified());
                                GetSet.setIsPhotoVerified(profile.isPhotoVerified());
                                GetSet.setIsIDVerified(profile.isIDVerified());
                                GetSet.setPhoneNumber(profile.getPhoneNumber());

                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                                SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                                SharedPref.putString(SharedPref.NAME, GetSet.getName());
                                SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                                /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                                SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                                SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                                SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                                SharedPref.putLong(SharedPref.VIDEOS_HISTORY, GetSet.getVideosHistory());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                                SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                                SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                                SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                                SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                                SharedPref.putBoolean(SharedPref.INTEREST_NOTIFICATION, GetSet.getInterestNotification());
                                SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings());
                                SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink());
                                SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt());

                                SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                                SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());

                            }
                        } catch (NullPointerException e) {
                            e.printStackTrace();
                        }


                    }

                    @Override
                    public void onFailure(Call<ProfileResponse> call, Throwable t) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        call.cancel();
                    }
                });
            }
        } else {
            binding.nullLay.nullLay.setVisibility(View.VISIBLE);
            binding.nullLay.nullText.setText(getString(R.string.no_internet_connection));
        }
    }

}