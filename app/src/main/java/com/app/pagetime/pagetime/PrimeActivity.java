package com.app.pagetime.pagetime;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.method.ScrollingMovementMethod;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.AcknowledgePurchaseResponseListener;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.app.pagetime.R;
import com.app.pagetime.external.LoopViewPager;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.AppDefaultResponse;
import com.app.pagetime.model.MembershipPackages;
import com.app.pagetime.model.PrimeBenefit;
import com.app.pagetime.model.SubscriptionRequest;
import com.app.pagetime.model.SubscriptionResponse;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import me.relex.circleindicator.CircleIndicator;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PrimeActivity extends BaseFragmentActivity implements PurchasesUpdatedListener {

    private static final String TAG = PrimeActivity.class.getSimpleName();

    int displayHeight, displayWidth;
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.btnSettings)
    ImageView btnSettings;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.viewPager)
    LoopViewPager viewPager;
    @BindView(R.id.pagerIndicator)
    CircleIndicator pagerIndicator;
    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;
    @BindView(R.id.btnSubscribe)
    Button btnSubscribe;
    @BindView(R.id.progressBar)
    ProgressBar progressBar;
    @BindView(R.id.adView)
    AdView adView;

    private PrimeAdapter primeAdapter;
    private SlidrInterface sliderInterface;
    static final int RC_REQUEST = 10001;
    private String purchaseSku = "", purchasePrice = "", purchaseCurrency = "";
    private String purchaseMembershipId = "";
    private BillingClient billingClient;
    ApiInterface apiInterface;
    int resultCode = Activity.RESULT_CANCELED;
    PackageAdapter packageAdapter;
    int selectedPosition = 0;
    List<String> skuList = new ArrayList<>();
    private final List<SubscriptionPlan> subscriptionPlans = new ArrayList<>();
    private boolean billingQueryInProgress = false;
    private boolean billingDialogPending = false;
    private boolean membershipLoadInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        setContentView(R.layout.activity_prime);
        ButterKnife.bind(this);
        getWindow().setBackgroundDrawableResource(R.color.colorBg);
        AppUtils.sanitizeStoredPlayProductId();
        billingClient = BillingClient.newBuilder(PrimeActivity.this)
                .enablePendingPurchases()
                .setListener(this)
                .build();
        initView();
        getPrimeDetails();
        refreshMembershipPackages(false);
    }

    private void initView() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayHeight = displayMetrics.heightPixels;
        displayWidth = displayMetrics.widthPixels;

        buildInitialPlans();
        updateSubscribeButtonVisibility();
        initBilling(false);

        LinearLayout.LayoutParams linearParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        linearParams.width = displayWidth;
        linearParams.height = (int) (displayHeight * 0.4);
        viewPager.setClipToPadding(false);
        viewPager.setPadding(40, 0, 40, 0);
        viewPager.setLayoutParams(linearParams);

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        sliderInterface = Slidr.attach(this, config);

        txtSubTitle.setVisibility(View.VISIBLE);


        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

        btnBack.setVisibility(View.VISIBLE);
        txtSubTitle.setVisibility(View.GONE);
        txtTitle.setText(getString(R.string.prime));

        /*Init Prime View*/
        /*txtPrimeTitle.setText(AppUtils.getPrimeTitle(getApplicationContext()));
        txtPrice.setText(AppUtils.getPrimeContent(getApplicationContext()));
        premiumLay.setVisibility(GetSet.getPremiumMember().equals(Constants.TAG_TRUE) ? View.VISIBLE : View.GONE);
        btnSubscribe.setVisibility(!GetSet.getPremiumMember().equals(Constants.TAG_TRUE) ? View.VISIBLE : View.GONE);*/

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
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

        loadAd();


    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
            MobileAds.initialize(this,
                    AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
            adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                }

                @Override
                public void onAdFailedToLoad(int errorCode) {
                    // Code to be executed when an ad request fails.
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
                public void onAdLeftApplication() {
                    // Code to be executed when the user has left the app.
                }

                @Override
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                }
            });
        }
    }


    private void getPrimeDetails() {
        List<PrimeBenefit> primeList = new ArrayList<>();
        if (AdminData.primeDetails != null
                && AdminData.primeDetails.getPrimeBenefits() != null
                && AdminData.primeDetails.getPrimeBenefits().size() > 0) {
            primeList.addAll(AdminData.primeDetails.getPrimeBenefits());
        }

        if (primeList.size() == 0) {
            pagerIndicator.setVisibility(View.GONE);
            primeList = getPlaceHolderList();
        } else {
            pagerIndicator.setVisibility(View.VISIBLE);
        }


        primeAdapter = new PrimeAdapter(getApplicationContext(), primeList);
        viewPager.setAdapter(primeAdapter);
        primeAdapter.notifyDataSetChanged();
        pagerIndicator.setViewPager(viewPager);
    }

    private List<PrimeBenefit> getPlaceHolderList() {
        List<PrimeBenefit> primeList = new ArrayList<>();
        primeList.add(null);
        return primeList;
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
    }

    @OnClick({R.id.btnBack, R.id.btnSubscribe})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnBack:
                onBackPressed();
                break;
            case R.id.btnSubscribe:
                if (GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                    return;
                }
                if (!NetworkReceiver.isConnected()) {
                    App.makeToast(getString(R.string.no_internet_connection));
                    return;
                }
                if (GetSet.getUserId() == null || GetSet.getUserId().isEmpty()) {
                    App.makeToast(getString(R.string.something_went_wrong));
                    return;
                }
                if (subscriptionPlans.isEmpty() || AdminData.membershipList == null
                        || AdminData.membershipList.isEmpty()) {
                    billingDialogPending = true;
                    refreshMembershipPackages(true);
                    return;
                }
                startSubscribeFlow();
                break;
        }
    }

    @Override
    public void onBackPressed() {
        setResult(resultCode);
        finish();
        overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_right_out);
    }

    private void startSubscribeFlow() {
        prepareSelectedPlanForPurchase();
        SubscriptionPlan selectedPlan = getSelectedPlan();
        if (selectedPlan == null) {
            billingDialogPending = true;
            refreshMembershipPackages(true);
            return;
        }
        Log.d(TAG, "startSubscribeFlow productId=" + selectedPlan.productId
                + ", membershipId=" + selectedPlan.membershipId
                + ", hasProductDetails=" + (selectedPlan.productDetails != null));
        if (selectedPlan.productDetails != null) {
            launchBillingFlow(selectedPlan);
        } else {
            billingDialogPending = true;
            billingQueryInProgress = false;
            initBilling(true);
        }
    }

    private void prepareSelectedPlanForPurchase() {
        refreshSkuList();
        SubscriptionPlan selectedPlan = getSelectedPlan();
        if (selectedPlan == null) {
            return;
        }
        purchaseSku = normalizeSku(selectedPlan.productId);
        purchaseMembershipId = selectedPlan.membershipId != null
                && !selectedPlan.membershipId.isEmpty()
                ? selectedPlan.membershipId
                : purchaseSku;
        purchasePrice = selectedPlan.price;
        purchaseCurrency = selectedPlan.currencyCode;
    }

    private void refreshSkuList() {
        Set<String> uniqueSkus = new LinkedHashSet<>();
        if (AdminData.membershipList != null && !AdminData.membershipList.isEmpty()) {
            for (MembershipPackages membershipPackages : AdminData.membershipList) {
                String playProductId = AppUtils.resolvePlayProductId(membershipPackages);
                if (AppUtils.isValidPlayProductId(playProductId)) {
                    uniqueSkus.add(playProductId.trim());
                }
            }
        }
        if (uniqueSkus.isEmpty()) {
            uniqueSkus.add(AppUtils.getStoredPlayProductId());
        }
        skuList.clear();
        skuList.addAll(uniqueSkus);
        Log.d(TAG, "refreshSkuList: " + skuList);
    }

    private void buildInitialPlans() {
        refreshSkuList();
        subscriptionPlans.clear();
        if (AdminData.membershipList != null && !AdminData.membershipList.isEmpty()) {
            for (MembershipPackages membershipPackage : AdminData.membershipList) {
                subscriptionPlans.add(SubscriptionPlan.fromMembership(this, membershipPackage));
            }
        }
        if (subscriptionPlans.isEmpty()) {
            SubscriptionPlan defaultPlan = new SubscriptionPlan();
            defaultPlan.productId = AppUtils.getStoredPlayProductId();
            if (AdminData.membershipList != null && !AdminData.membershipList.isEmpty()) {
                defaultPlan.membershipId = AppUtils.resolveMembershipId(AdminData.membershipList.get(0));
            } else {
                defaultPlan.membershipId = defaultPlan.productId;
            }
            defaultPlan.title = AppUtils.getPackageTitle(
                    SharedPref.getString(SharedPref.IN_APP_VALIDITY, "P1M"), this);
            defaultPlan.price = SharedPref.getString(SharedPref.IN_APP_PRICE, "");
            subscriptionPlans.add(defaultPlan);
        }
        initPackageAdapter();
    }

    private void updateSubscribeButtonVisibility() {
        if (GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
            btnSubscribe.setVisibility(View.GONE);
        } else {
            btnSubscribe.setVisibility(View.VISIBLE);
        }
    }

    private void refreshMembershipPackages(boolean continueSubscribeAfter) {
        if (!NetworkReceiver.isConnected()) {
            if (continueSubscribeAfter) {
                App.makeToast(getString(R.string.no_internet_connection));
            }
            return;
        }
        if (membershipLoadInProgress) {
            if (continueSubscribeAfter) {
                billingDialogPending = true;
            }
            return;
        }
        membershipLoadInProgress = true;
        if (continueSubscribeAfter) {
            billingDialogPending = true;
            progressBar.setVisibility(View.VISIBLE);
        }
        Log.d(TAG, "refreshMembershipPackages: requesting activities/appdefaults/android");
        apiInterface.getAppDefaultData(Constants.TAG_ANDROID).enqueue(new Callback<AppDefaultResponse>() {
            @Override
            public void onResponse(Call<AppDefaultResponse> call, Response<AppDefaultResponse> response) {
                membershipLoadInProgress = false;
                AppDefaultResponse defaultData = response.body();
                Log.d(TAG, "refreshMembershipPackages response code=" + response.code()
                        + ", status=" + (defaultData != null ? defaultData.getStatus() : "null"));
                if (defaultData == null || !Constants.TAG_TRUE.equals(defaultData.getStatus())) {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        if (billingDialogPending) {
                            billingDialogPending = false;
                            App.makeToast(getString(R.string.something_went_wrong));
                        }
                    });
                    return;
                }
                if (defaultData.getPrimeDetails() != null) {
                    AdminData.primeDetails = defaultData.getPrimeDetails();
                }
                if (defaultData.getMembershipPackages() != null
                        && !defaultData.getMembershipPackages().isEmpty()) {
                    AdminData.membershipList = defaultData.getMembershipPackages();
                    AppUtils.sanitizeStoredPlayProductId();
                }
                runOnUiThread(() -> {
                    getPrimeDetails();
                    buildInitialPlans();
                    billingQueryInProgress = false;
                    if (billingDialogPending || continueSubscribeAfter) {
                        initBilling(true);
                    } else {
                        initBilling(false);
                    }
                });
            }

            @Override
            public void onFailure(Call<AppDefaultResponse> call, Throwable t) {
                membershipLoadInProgress = false;
                Log.e(TAG, "refreshMembershipPackages failed: " + t.getMessage(), t);
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (billingDialogPending) {
                        billingDialogPending = false;
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                });
            }
        });
    }

    @Nullable
    private String normalizeSku(@Nullable String sku) {
        if (sku == null) {
            return null;
        }
        return sku.toLowerCase(Locale.ROOT).trim();
    }

    private void initBilling(boolean openDialog) {
        if (billingQueryInProgress && !openDialog) {
            return;
        }
        billingQueryInProgress = true;
        billingDialogPending = openDialog || billingDialogPending;
        if (!openDialog) {
            progressBar.setVisibility(View.VISIBLE);
        }

        if (billingClient.isReady()) {
            queryProductDetails(BillingClient.ProductType.SUBS);
            return;
        }

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails(BillingClient.ProductType.SUBS);
                } else {
                    billingQueryInProgress = false;
                    Log.e(TAG, "onBillingSetupFinished failed: " + billingResult.getResponseCode()
                            + " " + billingResult.getDebugMessage());
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        updateSubscribeButtonVisibility();
                        if (billingDialogPending) {
                            billingDialogPending = false;
                            App.makeToast(getString(R.string.something_went_wrong));
                        }
                    });
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                billingQueryInProgress = false;
            }
        });
    }

    private void queryProductDetails(String productType) {
        if (skuList.isEmpty()) {
            refreshSkuList();
        }
        if (skuList.isEmpty()) {
            handleProductQueryComplete(productType, Collections.emptyList());
            return;
        }
        queryProductDetailsForSku(productType, 0, new ArrayList<>());
    }

    private void queryProductDetailsForSku(String productType, int skuIndex,
                                           List<ProductDetails> accumulatedDetails) {
        if (skuIndex >= skuList.size()) {
            handleProductQueryComplete(productType, accumulatedDetails);
            return;
        }

        String sku = skuList.get(skuIndex);
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(Collections.singletonList(
                        QueryProductDetailsParams.Product.newBuilder()
                                .setProductId(sku)
                                .setProductType(productType)
                                .build()))
                .build();

        Log.d(TAG, "queryProductDetails type=" + productType + ", sku=" + sku);
        billingClient.queryProductDetailsAsync(params, (result, productDetailsList) -> {
            Log.d(TAG, "queryProductDetails response sku=" + sku
                    + ", code=" + result.getResponseCode()
                    + ", count=" + (productDetailsList != null ? productDetailsList.size() : 0));
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK
                    && productDetailsList != null
                    && !productDetailsList.isEmpty()) {
                accumulatedDetails.addAll(productDetailsList);
            }
            queryProductDetailsForSku(productType, skuIndex + 1, accumulatedDetails);
        });
    }

    private void handleProductQueryComplete(String productType, List<ProductDetails> productDetailsList) {
        if (!productDetailsList.isEmpty()) {
            billingQueryInProgress = false;
            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                applyProductDetails(productDetailsList);
                updateSubscribeButtonVisibility();
                if (billingDialogPending) {
                    billingDialogPending = false;
                    prepareSelectedPlanForPurchase();
                    launchBillingForSelectedPlan(productDetailsList);
                }
            });
            return;
        }

        if (BillingClient.ProductType.SUBS.equals(productType)) {
            queryProductDetails(BillingClient.ProductType.INAPP);
            return;
        }

        billingQueryInProgress = false;
        runOnUiThread(() -> {
            progressBar.setVisibility(View.GONE);
            updateSubscribeButtonVisibility();
            if (billingDialogPending) {
                billingDialogPending = false;
                Log.e(TAG, "No Play products found for skus=" + skuList);
                queryExistingPurchases();
            }
        });
    }

    private void launchBillingForSelectedPlan(List<ProductDetails> productDetailsList) {
        prepareSelectedPlanForPurchase();
        SubscriptionPlan selectedPlan = getSelectedPlan();
        if (selectedPlan != null
                && selectedPlan.productDetails != null) {
            launchBillingFlow(selectedPlan);
            return;
        }

        for (ProductDetails productDetails : productDetailsList) {
            if (purchaseSku.equals(normalizeSku(productDetails.getProductId()))) {
                SubscriptionPlan plan = SubscriptionPlan.fromProductDetails(
                        PrimeActivity.this, productDetails);
                if (selectedPlan != null && selectedPlan.membershipId != null
                        && !selectedPlan.membershipId.isEmpty()) {
                    plan.membershipId = selectedPlan.membershipId;
                }
                launchBillingFlow(plan);
                return;
            }
        }
        if (productDetailsList.size() == 1) {
            SubscriptionPlan plan = SubscriptionPlan.fromProductDetails(
                    PrimeActivity.this, productDetailsList.get(0));
            if (selectedPlan != null && selectedPlan.membershipId != null
                    && !selectedPlan.membershipId.isEmpty()) {
                plan.membershipId = selectedPlan.membershipId;
            }
            launchBillingFlow(plan);
            return;
        }
        if (selectedPlan != null) {
            for (ProductDetails productDetails : productDetailsList) {
                SubscriptionPlan plan = SubscriptionPlan.fromProductDetails(
                        PrimeActivity.this, productDetails);
                plan.membershipId = selectedPlan.membershipId;
                launchBillingFlow(plan);
                return;
            }
        }
        Log.e(TAG, "launchBillingForSelectedPlan: unable to match product details");
        App.makeToast(getString(R.string.something_went_wrong));
    }

    private void applyProductDetails(List<ProductDetails> productDetailsList) {
        Map<String, ProductDetails> detailsById = new HashMap<>();
        for (ProductDetails productDetails : productDetailsList) {
            detailsById.put(normalizeSku(productDetails.getProductId()), productDetails);
        }

        if (subscriptionPlans.isEmpty()) {
            for (ProductDetails productDetails : productDetailsList) {
                subscriptionPlans.add(SubscriptionPlan.fromProductDetails(this, productDetails));
            }
        } else {
            for (SubscriptionPlan plan : subscriptionPlans) {
                ProductDetails productDetails = detailsById.get(normalizeSku(plan.productId));
                if (productDetails != null) {
                    plan.applyProductDetails(this, productDetails);
                }
            }
            for (ProductDetails productDetails : productDetailsList) {
                String productId = normalizeSku(productDetails.getProductId());
                boolean exists = false;
                for (SubscriptionPlan plan : subscriptionPlans) {
                    if (productId.equals(normalizeSku(plan.productId))) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    subscriptionPlans.add(SubscriptionPlan.fromProductDetails(this, productDetails));
                }
            }
        }

        if (packageAdapter == null) {
            initPackageAdapter();
        } else {
            packageAdapter.notifyDataSetChanged();
        }
        updateSubscribeButtonVisibility();
    }

    @Nullable
    private SubscriptionPlan getSelectedPlan() {
        if (subscriptionPlans.isEmpty()) {
            return null;
        }
        return subscriptionPlans.get(Math.min(selectedPosition, subscriptionPlans.size() - 1));
    }

    private void launchBillingFlow(SubscriptionPlan plan) {
        if (plan.productDetails == null) {
            billingDialogPending = true;
            initBilling(true);
            return;
        }
        purchaseSku = normalizeSku(plan.productId);
        purchaseMembershipId = plan.membershipId != null && !plan.membershipId.isEmpty()
                ? plan.membershipId
                : purchaseSku;
        purchasePrice = plan.price;
        purchaseCurrency = plan.currencyCode;

        BillingFlowParams.ProductDetailsParams.Builder paramsBuilder =
                BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(plan.productDetails);
        if (BillingClient.ProductType.SUBS.equals(plan.productDetails.getProductType())) {
            String offerToken = plan.offerToken;
            if (offerToken == null || offerToken.isEmpty()) {
                offerToken = getDefaultOfferTokenStatic(plan.productDetails);
            }
            if (offerToken == null || offerToken.isEmpty()) {
                Log.e(TAG, "launchBillingFlow: missing subscription offer token");
                App.makeToast(getString(R.string.something_went_wrong));
                return;
            }
            paramsBuilder.setOfferToken(offerToken);
        } else if (plan.offerToken != null && !plan.offerToken.isEmpty()) {
            paramsBuilder.setOfferToken(plan.offerToken);
        }
        BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(Collections.singletonList(paramsBuilder.build()))
                .build();
        BillingResult launchResult = billingClient.launchBillingFlow(PrimeActivity.this, flowParams);
        Log.d(TAG, "launchBillingFlow response=" + launchResult.getResponseCode()
                + ", membershipId=" + purchaseMembershipId);
        if (launchResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
            App.makeToast(getString(R.string.something_went_wrong));
        }
    }

    private void initPackageAdapter() {
        packageAdapter = new PackageAdapter(getApplicationContext(), subscriptionPlans);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getApplicationContext());
        linearLayoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(packageAdapter);
        packageAdapter.notifyDataSetChanged();

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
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
    }

    @Override
    public void onPurchasesUpdated(BillingResult billingResult, @Nullable List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                && purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) {
                    continue;
                }
                List<String> products = purchase.getProducts();
                if (products.isEmpty()) {
                    continue;
                }
                String purchasedSku = normalizeSku(products.get(0));
                if (purchaseSku.equals(purchasedSku) || productsMatchSelectedPlan(purchasedSku)) {
                    purchaseSku = purchasedSku;
                    resolvePurchaseContext(purchase);
                    acknowledgeAndPay(purchase);
                    break;
                }
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            App.makeToast(getString(R.string.purchase_cancelled));
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            queryExistingPurchases();
        } else {
            App.makeToast(getString(R.string.something_went_wrong));
        }
    }

    private boolean productsMatchSelectedPlan(String purchasedSku) {
        SubscriptionPlan selectedPlan = getSelectedPlan();
        return selectedPlan != null
                && purchasedSku.equals(normalizeSku(selectedPlan.productId));
    }

    private void queryExistingPurchases() {
        billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                (billingResult, purchases) -> {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                            && purchases != null) {
                        for (Purchase purchase : purchases) {
                            if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                                acknowledgeAndPay(purchase);
                                return;
                            }
                        }
                    }
                    billingClient.queryPurchasesAsync(
                            QueryPurchasesParams.newBuilder()
                                    .setProductType(BillingClient.ProductType.INAPP)
                                    .build(),
                            (inAppResult, inAppPurchases) -> {
                                if (inAppResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                                        && inAppPurchases != null) {
                                    for (Purchase purchase : inAppPurchases) {
                                        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                                            acknowledgeAndPay(purchase);
                                            return;
                                        }
                                    }
                                }
                                runOnUiThread(() -> App.makeToast(getString(R.string.something_went_wrong)));
                            });
                });
    }

    private void resolvePurchaseContext(Purchase purchase) {
        List<String> products = purchase.getProducts();
        if (products == null || products.isEmpty()) {
            return;
        }
        purchaseSku = normalizeSku(products.get(0));
        for (SubscriptionPlan plan : subscriptionPlans) {
            if (purchaseSku.equals(normalizeSku(plan.productId))) {
                purchaseMembershipId = plan.membershipId != null ? plan.membershipId : purchaseSku;
                if (plan.price != null && !plan.price.isEmpty()) {
                    purchasePrice = plan.price;
                }
                if (plan.currencyCode != null && !plan.currencyCode.isEmpty()) {
                    purchaseCurrency = plan.currencyCode;
                }
                return;
            }
        }
        if (purchaseMembershipId == null || purchaseMembershipId.isEmpty()) {
            purchaseMembershipId = purchaseSku;
        }
    }

    private void acknowledgeAndPay(Purchase purchase) {
        resolvePurchaseContext(purchase);
        if (!purchase.isAcknowledged()) {
            AcknowledgePurchaseParams acknowledgePurchaseParams =
                    AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.getPurchaseToken())
                            .build();
            billingClient.acknowledgePurchase(acknowledgePurchaseParams,
                    new AcknowledgePurchaseResponseListener() {
                        @Override
                        public void onAcknowledgePurchaseResponse(@NonNull BillingResult billingResult) {
                            payInApp(purchase);
                        }
                    });
        } else {
            payInApp(purchase);
        }
    }

    private void payInApp(Purchase purchase) {
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.something_went_wrong));
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        SubscriptionRequest request = new SubscriptionRequest();
        request.setUserId(GetSet.getUserId());
        request.setMembershipId(purchaseMembershipId != null && !purchaseMembershipId.isEmpty()
                ? purchaseMembershipId
                : purchaseSku);
        request.setPaidAmount(purchaseCurrency != null && !purchaseCurrency.isEmpty()
                ? purchaseCurrency + " " + purchasePrice
                : purchasePrice);
        String transactionId = purchase.getOrderId();
        if (transactionId == null || transactionId.isEmpty()) {
            transactionId = purchase.getPurchaseToken();
        }
        request.setTransactionId(transactionId);
        Log.d(TAG, "paySubscription API -> POST payments/subscription membershipId="
                + request.getMembershipId() + ", transactionId=" + request.getTransactionId());
        Call<SubscriptionResponse> call = apiInterface.paySubscription(request);
        call.enqueue(new Callback<SubscriptionResponse>() {
            @Override
            public void onResponse(Call<SubscriptionResponse> call, Response<SubscriptionResponse> response) {
                progressBar.setVisibility(View.GONE);
                SubscriptionResponse subscription = response.body();
                if (subscription != null && subscription.getStatus() != null
                        && subscription.getStatus().equals(Constants.TAG_TRUE)) {
                    GetSet.setPremiumMember(subscription.getPremiumMember());
                    GetSet.setPremiumExpiry(subscription.getPremiumExpiryDate());
                    GetSet.setGems(subscription.getAvailableGems() != null
                            ? Long.valueOf(subscription.getAvailableGems()) : 0);
                    GetSet.setOncePurchased(true);
                    SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                    SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                    SharedPref.putLong(SharedPref.GEMS, GetSet.getGems());
                    SharedPref.putBoolean(SharedPref.ONCE_PAID, GetSet.isOncePurchased());
                    billingClient.endConnection();
                    resultCode = Activity.RESULT_OK;
                    setResult(resultCode);
                    finish();
                } else {
                    String message = subscription != null && subscription.getMessage() != null
                            ? subscription.getMessage()
                            : getString(R.string.something_went_wrong);
                    App.makeToast(message);
                }
            }

            @Override
            public void onFailure(Call<SubscriptionResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "paySubscription failed: " + t.getMessage());
                App.makeToast(getString(R.string.something_went_wrong));
            }
        });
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
        @BindView(R.id.sliderImage)
        ImageView sliderImage;
        @BindView(R.id.txtSliderTitle)
        TextView txtSliderTitle;
        @BindView(R.id.txtSliderDescription)
        TextView txtSliderDescription;
        @BindView(R.id.itemLay)
        LinearLayout itemLay;
        private List<PrimeBenefit> primeList = new ArrayList<>();
        private RecyclerView.ViewHolder viewHolder;

        public PrimeAdapter(Context context, List<PrimeBenefit> primeList) {
            this.context = context;
            this.primeList = primeList;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View itemView;
            if (primeList.get(position) == null) {
                itemView = LayoutInflater.from(context)
                        .inflate(R.layout.placeholder_item_prime, container, false);
            } else {
                final PrimeBenefit prime = primeList.get(position);
                itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_prime, container, false);
                ButterKnife.bind(this, itemView);
                itemLay.setGravity(Gravity.CENTER);

                txtSliderTitle.setTextColor(getResources().getColor(R.color.colorPrimaryText));
                txtSliderDescription.setTextColor(getResources().getColor(R.color.colorPrimaryText));

                txtSliderTitle.setText(prime.getTitle());
                txtSliderDescription.setText(prime.getDescription());
                txtSliderDescription.setMovementMethod(new ScrollingMovementMethod());
                Glide.with(context)
                        .load(Constants.PRIME_IMAGE_URL + prime.getImage())
                        .apply(new RequestOptions().error(R.drawable.gift).diskCacheStrategy(DiskCacheStrategy.ALL))
                        .into(sliderImage);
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

    private static class SubscriptionPlan {
        String productId = "";
        String membershipId = "";
        String title = "";
        String price = "";
        String currencyCode = "";
        ProductDetails productDetails;
        String offerToken;

        static SubscriptionPlan fromMembership(Context context, MembershipPackages membershipPackage) {
            SubscriptionPlan plan = new SubscriptionPlan();
            plan.productId = AppUtils.resolvePlayProductId(membershipPackage);
            plan.membershipId = AppUtils.resolveMembershipId(membershipPackage);
            plan.title = AppUtils.getPackageTitle(membershipPackage.getSubsValidity(), context);
            plan.price = membershipPackage.getSubsPrice() != null ? membershipPackage.getSubsPrice() : "";
            return plan;
        }

        static SubscriptionPlan fromProductDetails(Context context, ProductDetails productDetails) {
            SubscriptionPlan plan = new SubscriptionPlan();
            plan.productId = productDetails.getProductId() != null
                    ? productDetails.getProductId().toLowerCase(Locale.ROOT).trim()
                    : "";
            plan.membershipId = plan.productId;
            plan.applyProductDetails(context, productDetails);
            return plan;
        }

        void applyProductDetails(Context context, ProductDetails productDetails) {
            this.productDetails = productDetails;
            this.productId = productDetails.getProductId() != null
                    ? productDetails.getProductId().toLowerCase(Locale.ROOT).trim()
                    : this.productId;
            if (BillingClient.ProductType.SUBS.equals(productDetails.getProductType())) {
                this.offerToken = PrimeActivity.getDefaultOfferTokenStatic(productDetails);
                ProductDetails.PricingPhase pricingPhase = PrimeActivity.getPrimaryPricingPhaseStatic(productDetails);
                if (pricingPhase != null) {
                    title = AppUtils.getPackageTitle(pricingPhase.getBillingPeriod(), context);
                    price = pricingPhase.getFormattedPrice();
                    currencyCode = pricingPhase.getPriceCurrencyCode();
                }
            } else if (productDetails.getOneTimePurchaseOfferDetails() != null) {
                this.offerToken = null;
                ProductDetails.OneTimePurchaseOfferDetails oneTime =
                        productDetails.getOneTimePurchaseOfferDetails();
                price = oneTime.getFormattedPrice();
                currencyCode = oneTime.getPriceCurrencyCode();
                if (title == null || title.isEmpty()) {
                    title = context.getString(R.string.prime);
                }
            }
        }
    }

    @Nullable
    private static String getDefaultOfferTokenStatic(ProductDetails productDetails) {
        if (productDetails.getSubscriptionOfferDetails() == null
                || productDetails.getSubscriptionOfferDetails().isEmpty()) {
            return null;
        }
        return productDetails.getSubscriptionOfferDetails().get(0).getOfferToken();
    }

    @Nullable
    private static ProductDetails.PricingPhase getPrimaryPricingPhaseStatic(ProductDetails productDetails) {
        if (productDetails.getSubscriptionOfferDetails() == null
                || productDetails.getSubscriptionOfferDetails().isEmpty()) {
            return null;
        }
        List<ProductDetails.PricingPhase> pricingPhases = productDetails.getSubscriptionOfferDetails()
                .get(0)
                .getPricingPhases()
                .getPricingPhaseList();
        if (pricingPhases == null || pricingPhases.isEmpty()) {
            return null;
        }
        return pricingPhases.get(0);
    }

    public class PackageAdapter extends RecyclerView.Adapter<PackageAdapter.MyViewHolder> {
        private final Context context;
        private final List<SubscriptionPlan> packageList;

        public PackageAdapter(Context context, List<SubscriptionPlan> packageList) {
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
            SubscriptionPlan pack = packageList.get(position);
            if (position == selectedPosition) {
                holder.contentLay.setBackground(getDrawable(R.drawable.square_transparent_primary));
            } else {
                holder.contentLay.setBackground(getDrawable(R.drawable.rounded_transparent_white));
            }
            holder.txtPrimeTitle.setText(pack.title);
            holder.txtPrimePrice.setText(pack.price);
        }

        @Override
        public int getItemCount() {
            return packageList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtPrimeTitle)
            TextView txtPrimeTitle;
            @BindView(R.id.txtPrimePrice)
            TextView txtPrimePrice;
            @BindView(R.id.contentLay)
            LinearLayout contentLay;
            @BindView(R.id.itemLay)
            CardView itemLay;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
                RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) itemLay.getLayoutParams();
                params.width = (int) (displayWidth * 0.40);
//                params.height = displayHeight / 2;
                itemLay.setLayoutParams(params);
            }

            @OnClick({R.id.itemLay})
            public void onViewClicked(View view) {
                switch (view.getId()) {
                    case R.id.itemLay:
                        selectedPosition = getAdapterPosition();
                        packageAdapter.notifyDataSetChanged();
                        break;
                }
            }
        }
    }
}



