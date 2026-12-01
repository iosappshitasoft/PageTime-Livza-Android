package com.cashgate.chobi.chobi;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.text.method.ScrollingMovementMethod;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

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
import com.cashgate.chobi.databinding.ActivityPrimeBinding;
import com.cashgate.chobi.databinding.ItemPrimeBinding;
import com.cashgate.chobi.databinding.ItemPrimePackBinding;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.BannerAdUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.google.common.collect.ImmutableList;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.MembershipPackages;
import com.cashgate.chobi.model.PrimeBenefit;
import com.cashgate.chobi.model.SubscriptionRequest;
import com.cashgate.chobi.model.SubscriptionResponse;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.ArrayList;
import java.util.List;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")
public class PrimeActivity extends BaseFragmentActivity implements PurchasesUpdatedListener {

    private static final String TAG = PrimeActivity.class.getSimpleName();

    int displayHeight, displayWidth;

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
    @BindView(R.id.looper_viewpager)
    LoopViewPager viewPager;
    @BindView(R.id.pagerIndicator)
    CircleIndicator pagerIndicator;
    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;
    @BindView(R.id.btnSubscribe)
    Button btnSubscribe;*/

    private PrimeAdapter primeAdapter;
    private SlidrInterface sliderInterface;
    // create new Person
    // (arbitrary) request code for the purchase flow
    static final int RC_REQUEST = 10001;
    private String productId = "", purchasePrice = "", purchaseCurrency = "", transactionId = "";
    // create new Person
    private BillingClient billingClient;
    ApiInterface apiInterface;
    int resultCode = Activity.RESULT_CANCELED;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    PackageAdapter packageAdapter;
    int selectedPosition = 0;
    List<MembershipPackages> productList = new ArrayList<>();

    private ActivityPrimeBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        binding =  ActivityPrimeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        billingClient = BillingClient.newBuilder(PrimeActivity.this).enablePendingPurchases().setListener(this).build();
        initView();
        getPrimeDetails();
        onViewClicked();
    }

    private void initView() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayHeight = displayMetrics.heightPixels;
        displayWidth = displayMetrics.widthPixels;


        LinearLayout.LayoutParams linearParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        linearParams.width = displayWidth;
        linearParams.height = (int) (displayHeight * 0.25);
        binding.looperViewpager.setClipToPadding(true);
        binding.looperViewpager.setPadding(40, 40, 40, 0);
        binding.looperViewpager.setLayoutParams(linearParams);

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        sliderInterface = Slidr.attach(this, config);

        binding.toolbar.txtSubTitle.setVisibility(View.VISIBLE);


        if (LocaleManager.isRTL()) {
            binding.toolbar.btnBack.setRotation(180);
        } else {
            binding.toolbar.btnBack.setRotation(0);
        }

        binding.toolbar.btnBack.setVisibility(View.VISIBLE);
        binding.toolbar.txtSubTitle.setVisibility(View.GONE);
        binding.toolbar.txtTitle.setTextColor(getResources().getColor(R.color.colorWhite));
        binding.toolbar.txtTitle.setText(getString(R.string.prime));

        /*Init Prime View*/
        /*txtPrimeTitle.setText(AppUtils.getPrimeTitle(getApplicationContext()));
        txtPrice.setText(AppUtils.getPrimeContent(getApplicationContext()));
        premiumLay.setVisibility(GetSet.getPremiumMember().equals(Constants.TAG_TRUE) ? View.VISIBLE : View.GONE);
        btnSubscribe.setVisibility(!GetSet.getPremiumMember().equals(Constants.TAG_TRUE) ? View.VISIBLE : View.GONE);*/

        binding.looperViewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if (position > 0) {
                    sliderInterface.lock();
                } else {
                    sliderInterface.unlock();
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        binding.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (dx > 0) {
                    sliderInterface.lock();
                } else sliderInterface.unlock();
            }
        });
        initPackageAdapter();
        initBilling(false);
        loadAd();
    }

    private void loadAd() {
        BannerAdUtils.loadBannerAd(this, (FrameLayout) findViewById(R.id.adLay));
    }


    private void getPrimeDetails() {
        List<PrimeBenefit> primeList = new ArrayList<>();
        if (AdminData.primeDetails.getPrimeBenefits() != null && AdminData.primeDetails.getPrimeBenefits().size() > 0) {
            primeList.addAll(AdminData.primeDetails.getPrimeBenefits());
        }

        if (primeList.size() == 0) {
            binding.pagerIndicator.setVisibility(View.GONE);
            primeList = getPlaceHolderList();
        } else {
            binding.pagerIndicator.setVisibility(View.VISIBLE);
        }

        primeAdapter = new PrimeAdapter(getApplicationContext(), primeList);
        binding.looperViewpager.setAdapter(primeAdapter);
        primeAdapter.notifyDataSetChanged();
        binding.pagerIndicator.setViewPager(binding.looperViewpager);
    }

    private List<PrimeBenefit> getPlaceHolderList() {
        List<PrimeBenefit> primeList = new ArrayList<>();
        primeList.add(null);
        return primeList;
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this,  binding.parentLay, isConnected);
    }


    public void onViewClicked() {

        binding.toolbar.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        binding.btnSubscribe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (packageAdapter != null && packageAdapter.getItemCount() > 0) {
                    productId = packageAdapter.getPackageList().get(selectedPosition).getSubsProductId();
                }
                initBilling(true);
            }
        });
    }

    @Override
    public void onBackPressed() {
        setResult(resultCode);
        finish();
        overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_right_out);
    }

    private void initBilling(boolean openDialog) {
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    // The billing client is ready. You can query purchases here.
                    List<QueryProductDetailsParams.Product> tempList = new ArrayList<>();
                    for (MembershipPackages membershipPackages : AdminData.membershipList) {
                        QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder()
                                .setProductId(membershipPackages.getSubsProductId())
                                .setProductType(BillingClient.ProductType.INAPP).build();
                        tempList.add(product);
                    }
                    QueryProductDetailsParams queryProductDetailsParams = null;
                    if (tempList.size() > 0) {
                        queryProductDetailsParams = QueryProductDetailsParams.newBuilder().setProductList(tempList).build();
                        billingClient.queryProductDetailsAsync(queryProductDetailsParams,
                                new ProductDetailsResponseListener() {
                                    @Override
                                    public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {
                                        // Process the result.
                                        // Timber.tag(TAG).i("skuDetailsList: %s", new Gson().toJson(productDetailsList));
                                        if (openDialog) {
                                            for (ProductDetails productDetails : productDetailsList) {
                                                String sku = productDetails.getProductId();
                                                String price = productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice();
                                                String currency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();
                                                /*if (purchaseSku.equals(sku) && BuildConfig.DEBUG) {*/
                                                if (productId.equals(sku)) {
                                                    purchasePrice = price;
                                                    purchaseCurrency = currency;
                                                    // Retrieve a value for "skuDetails" by calling querySkuDetailsAsync().
                                                    BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                                                            .setProductDetailsParamsList(ImmutableList.of(
                                                                    BillingFlowParams.ProductDetailsParams.newBuilder()
                                                                            // retrieve a value for "productDetails" by calling queryProductDetailsAsync()
                                                                            .setProductDetails(productDetails)
                                                                            .build()
                                                            ))
                                                            .build();
                                                    billingClient.launchBillingFlow(PrimeActivity.this, flowParams);
                                                }

                                            }
                                        } else {
                                            for (ProductDetails productDetails : productDetailsList) {
                                                purchaseCurrency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();
                                                for (MembershipPackages membershipPackages : AdminData.membershipList) {
                                                    if (productDetails.getProductId().equals(membershipPackages.getSubsProductId())) {
                                                        membershipPackages.setSubsPrice(productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice());
                                                        productList.add(membershipPackages);
                                                        break;
                                                    }
                                                }
                                            }
                                            mainHandler.post(new Runnable() {
                                                @Override
                                                public void run() {
                                                    packageAdapter.notifyDataSetChanged();
                                                }
                                            });

                                            if (productList.size() > 0) {
                                                binding.btnSubscribe.setVisibility(View.VISIBLE);
                                            }
                                        }
                                    }
                                });
                    } else {
                        if (openDialog) {
                            App.makeToast(getString(R.string.package_empty_description));
                        }
                    }
                } else {
                    Timber.i("onSkuDetailsResponse %s", "else calling");
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                Timber.i("onSkuDetailsResponse %s", "onBillingServiceDisconnected");
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
            }
        });
    }

    private void initPackageAdapter() {
        Timber.d("initPackageAdapter: %s", new Gson().toJson(productList));
        packageAdapter = new PackageAdapter(PrimeActivity.this, productList);
        binding.recyclerView.setAdapter(packageAdapter);
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                packageAdapter.notifyDataSetChanged();
            }
        });

        if (productList.size() > 0) {
            binding.btnSubscribe.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onPurchasesUpdated(BillingResult billingResult, @Nullable List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                && purchases != null) {
            for (Purchase purchase : purchases) {
                if (productId.equals(purchase.getProducts().get(0))) {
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
                            if (productId.equals(purchase.getProducts().get(0))) {
                                handlePurchase(purchase.getPurchaseToken());
                                break;
                            }
                        }
                    }
                }
            });
        } else {
            // Handle any other error codes.
            Timber.e("onPurchasesUpdated: %s", billingResult.getResponseCode());
        }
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

    private void payInApp(Purchase purchase) {
        if (NetworkReceiver.isConnected()) {
            SubscriptionRequest request = new SubscriptionRequest();
            request.setUserId(GetSet.getUserId());
            request.setMembershipId(productId);
            request.setPaidAmount(purchaseCurrency + " " + purchasePrice);
            request.setTransactionId(purchase.getOrderId());
            Call<SubscriptionResponse> call = apiInterface.paySubscription(request);
            call.enqueue(new Callback<SubscriptionResponse>() {
                @Override
                public void onResponse(Call<SubscriptionResponse> call, Response<SubscriptionResponse> response) {
                    SubscriptionResponse subscription = response.body();
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                App.makeToast(getString(R.string.subscribed_successfully));
                            }
                        });

                        GetSet.setPremiumMember(subscription.getPremiumMember());
                        GetSet.setPremiumExpiry(subscription.getPremiumExpiryDate());
                        GetSet.setGems(subscription.getAvailableGems() != null ? Float.parseFloat(subscription.getAvailableGems()) : 0);
                        GetSet.setOncePurchased(true);
                        SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                        SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                        SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                        SharedPref.putBoolean(SharedPref.ONCE_PAID, GetSet.isOncePurchased());
                        billingClient.endConnection();
                        resultCode = Activity.RESULT_OK;
                        setResult(resultCode);
                        finish();
                    }
                }

                @Override
                public void onFailure(Call<SubscriptionResponse> call, Throwable t) {

                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    public class PrimeAdapter extends PagerAdapter {
        private final Context context;

        private List<PrimeBenefit> primeList = new ArrayList<>();
        private RecyclerView.ViewHolder viewHolder;

        public PrimeAdapter(Context context, List<PrimeBenefit> primeList) {
            this.context = context;
            this.primeList = primeList;
        }

        private ItemPrimeBinding binding;

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View itemView;
            if (primeList.get(position) == null) {
                itemView = LayoutInflater.from(context)
                        .inflate(R.layout.placeholder_item_prime, container, false);
            } else {
                final PrimeBenefit prime = primeList.get(position);
                Timber.d("instantiateItem: %s", new Gson().toJson(prime));
                itemView = LayoutInflater.from(context).inflate(R.layout.item_prime, container, false);
                binding = ItemPrimeBinding.inflate(getLayoutInflater());
                setContentView(binding.getRoot());
//                itemLay.setGravity(Gravity.CENTER);
                binding.tvTitle.setText(prime.getTitle());
                binding.tvDescription.setText(prime.getDescription());
                binding.tvDescription.setMovementMethod(new ScrollingMovementMethod());
                Glide.with(context)
                        .load(Constants.PRIME_IMAGE_URL + prime.getImage())
                        /*.load(prime.getImage())*/
                        .centerInside()
                        .placeholder(R.drawable.gift_primary)
                        .into(binding.sliderImage);
            }

            container.addView(itemView, 0);
            return itemView;
        }

        @Override
        public void destroyItem(ViewGroup collection, int position, Object view) {
            collection.removeView((ViewGroup) view);
        }

        @Override
        public boolean isViewFromObject(View view, Object object) {
            return view == object;
        }

        @Override
        public Parcelable saveState() {
            return null;
        }

        @Override
        public int getCount() {
            return primeList.size();
        }

    }

    public class PackageAdapter extends RecyclerView.Adapter<PackageAdapter.MyViewHolder> {
        private final Context context;
        private List<MembershipPackages> packageList = new ArrayList<>();
        private boolean showLoading = false;

        public PackageAdapter(Context context, List<MembershipPackages> packageList) {
            this.context = context;
            this.packageList = packageList;
        }

        @Override
        public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.item_prime_pack, parent, false);
            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(MyViewHolder holder, int position) {
            // FIXME: hardcoded for visual testing purpose only
            MembershipPackages pack = packageList.get(position);
            holder.binding.itemLay.setChecked(position == selectedPosition);
            int textColor;
            if (position == selectedPosition) {
                textColor = ResourcesCompat.getColor(getResources(), R.color.white, null);
                holder.binding.viewDecor.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.primary_decor, null));
                holder.animateDecor();
            } else {
                textColor = ResourcesCompat.getColor(getResources(), R.color.colorPrimaryText, null);
                holder.binding.viewDecor.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.grey_decor, null));
            }
            holder.binding.txtPrimeTitle.setTextColor(textColor);
            holder.binding.txtPrimePrice.setTextColor(textColor);

//            holder.txtPrimeTitle.setText(pack.getSubsTitle());
            holder.binding.txtPrimePrice.setText(pack.getSubsPrice());
            holder.binding.txtPrimeTitle.setText(pack.getSubsTitle());
            holder.binding.txtPrimeValidity.setText(AppUtils.getPackageTitle(pack.getSubsValidity(), context));

            /*if (BuildConfig.DEBUG) {
                holder.txtPrimeTitle.setText(getTitle(position));
                holder.txtPrimePrice.setText(getPrice(position));
            }*/
        }

        String[] packs = new String[]{
                "P1M",
                "P1W",
                "P3M",
                "P1Y"
        };

        String[] prices = new String[]{
                "$ 1299",
                "$ 100",
                "$ 1499",
                "$ 899"
        };

        private String getTitle(int position) {
            return AppUtils.getPackageTitle(packs[position], context);
        }

        private String getPrice(int position) {
            return prices[position];
        }

        @Override
        public int getItemCount() {
            //if (BuildConfig.DEBUG) return 4;
            return packageList.size();
        }

        public List<MembershipPackages> getPackageList() {
            return packageList;
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {

            private ItemPrimePackBinding binding;

            public MyViewHolder(View view) {
                super(view);
                binding = ItemPrimePackBinding.bind(view);
                RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) binding.itemLay.getLayoutParams();
                params.width = (int) (displayWidth * 0.35);
//                params.height = displayHeight / 2;
                binding.itemLay.setLayoutParams(params);

                binding.itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        selectedPosition = getAbsoluteAdapterPosition();
                        packageAdapter.notifyDataSetChanged();
                    }
                });
            }

            public void animateDecor() {
                ValueAnimator valueAnimator = ValueAnimator.ofInt(0, binding.viewDecor.getMeasuredWidth());
                valueAnimator.setDuration(500L);
                valueAnimator.setInterpolator(new DecelerateInterpolator());
                valueAnimator.addUpdateListener(anim ->
                {
                    ViewGroup.LayoutParams lp = binding.viewDecor.getLayoutParams();
                    lp.width = (int) anim.getAnimatedValue();
                    binding.viewDecor.setLayoutParams(lp);
                    Timber.d("Animated: val %d", (int) anim.getAnimatedValue());
                });
                valueAnimator.start();
            }

        }
    }
}



