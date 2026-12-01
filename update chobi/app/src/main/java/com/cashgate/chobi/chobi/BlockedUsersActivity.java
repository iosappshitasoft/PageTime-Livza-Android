package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.databinding.ActivityBlockedUsersBinding;
import com.cashgate.chobi.databinding.ItemBlockedUserBinding;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.SearchUserResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")

public class BlockedUsersActivity extends BaseFragmentActivity {

    private static final String TAG = "BlockedUsersActivity";


    private AppUtils appUtils;
    private DBHelper dbHelper;
    private ApiInterface apiInterface;
    public List<ProfileResponse> usersList = new ArrayList<>();
    public BlockedAdapter blockedAdapter;
    private LinearLayoutManager mLayoutManager;
    private final int visibleThreshold = 10;
    private int visibleItemCount;
    private int totalItemCount;
    private int firstVisibleItem;
    private int previousTotal;
    private boolean isLoading = true;
    int currentPage = 0, limit = 20;
    public static boolean hasBlockChanges = false;

    private ActivityBlockedUsersBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBlockedUsersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        appUtils = new AppUtils(this);
        dbHelper = DBHelper.getInstance(this);
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        initView();
        loadAd();
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    private void initView() {
        binding.btnBack.setVisibility(View.VISIBLE);
        if (LocaleManager.isRTL()) {
            binding.btnBack.setScaleX(-1);
        } else {
            binding.btnBack.setScaleX(1);
        }
        binding.title.setVisibility(View.VISIBLE);
        binding.nullLay.nullImage.setVisibility(View.GONE);
        binding.nullLay.nullText.setText(R.string.no_user_you_blocked_yet);
        binding.title.setText(R.string.blocked_list);
        //txtSubTitle.setText(R.string.unblock_anytime);
        // txtSubTitle.setTextColor(getResources().getColor(R.color.colorWhite));

        binding.swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(this, R.color.colorPrimary));

        SlidrConfig config = new SlidrConfig.Builder()
                .primaryColor(getResources().getColor(R.color.surface_color))
                .secondaryColor(getResources().getColor(R.color.surface_color))
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        Slidr.attach(this, config);
        //shimmerLayout.startShimmer();

        mLayoutManager = new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false);
        blockedAdapter = new BlockedAdapter(this, usersList);
        binding.recyclerView.setLayoutManager(mLayoutManager);
        binding.recyclerView.setAdapter(blockedAdapter);
        blockedAdapter.notifyDataSetChanged();

        binding.swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                currentPage = 0;
                getBlockedList(currentPage);
            }
        });

        binding.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(final RecyclerView recyclerView, final int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(final RecyclerView rv, final int dx, final int dy) {
                visibleItemCount = binding.recyclerView.getChildCount();
                totalItemCount = mLayoutManager.getItemCount();
                firstVisibleItem = mLayoutManager.findFirstVisibleItemPosition();
                if (dy > 0) {//check for scroll down
                    if (isLoading) {
                        if (totalItemCount > previousTotal) {
                            isLoading = false;
                            previousTotal = totalItemCount;
                            currentPage++;
                        }
                    }

                    if (!isLoading && (totalItemCount - visibleItemCount)
                            <= (firstVisibleItem + visibleThreshold)) {
                        // End has been reached
                        getBlockedList(currentPage);
                        isLoading = true;
                    }
                }
            }
        });

        /*To load first ten items*/
        swipeRefresh(true);
        getBlockedList(currentPage = 0);
    }

    private void getBlockedList(int offset) {
        if (NetworkReceiver.isConnected()) {
            binding.nullLay.nullLay.setVisibility(View.GONE);
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                blockedAdapter.showLoading(true);
            }
            Call<SearchUserResponse> call = apiInterface.getBlockedList(GetSet.getUserId()/*, offset * 20, limit*/);
            call.enqueue(new Callback<SearchUserResponse>() {
                @Override
                public void onResponse(Call<SearchUserResponse> call, Response<SearchUserResponse> response) {
                    if (binding.swipeRefreshLayout.isRefreshing()) {
                        usersList.clear();
                    }
                    if (response.isSuccessful()) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            binding.nullLay.nullLay.setVisibility(View.GONE);
                            usersList.addAll(response.body().getUserList());
                        }
                    }
                    binding.nullLay.nullLay.setVisibility(usersList.size() == 0 ? View.VISIBLE : View.GONE);
                    binding.recyclerView.setVisibility(usersList.size() > 0 ? View.VISIBLE : View.GONE);

                    if (binding.swipeRefreshLayout.isRefreshing()) {
                        blockedAdapter.showLoading(false);
                        swipeRefresh(false);
                        blockedAdapter.notifyDataSetChanged();
                        isLoading = true;
                    } else {
                        blockedAdapter.showLoading(false);
                        blockedAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onFailure(Call<SearchUserResponse> call, Throwable t) {
                    call.cancel();
                    t.printStackTrace();
                    if (currentPage != 0)
                        currentPage--;
                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                blockedAdapter.showLoading(false);
            } else {
                if (usersList.size() == 0) {
                    binding.nullLay.nullText.setVisibility(View.VISIBLE);
                    binding.nullLay.nullText.setText(getString(R.string.no_internet_connection));
                }
                swipeRefresh(false);
            }
        }
    }

    private void swipeRefresh(final boolean refresh) {
        binding.swipeRefreshLayout.setRefreshing(refresh);
    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
//            MobileAds.initialize(this, AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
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
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasBlockChanges) {
            hasBlockChanges = false;
            swipeRefresh(true);
            getBlockedList(currentPage = 0);
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, binding.parentLay, isConnected);
    }


    public class BlockedAdapter extends RecyclerView.Adapter {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;

        private List<ProfileResponse> itemList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public BlockedAdapter(Context context, List<ProfileResponse> followersList) {
            this.context = context;
            this.itemList = followersList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_blocked_user, parent, false);
                viewHolder = new MyViewHolder(itemView, ItemBlockedUserBinding.bind(itemView));
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.@NotNull ViewHolder holder, final int pos) {
            if (holder instanceof MyViewHolder) {
                int position = holder.getAbsoluteAdapterPosition();
                final ProfileResponse profile = itemList.get(position);
                Timber.d("onBindViewHolder: profile=> %s", new Gson().toJson(profile));

                /*if (profile.getPrivacyAge().equals(Constants.TAG_TRUE)) {
                    ((MyViewHolder) holder).txtName.setText(profile.getName());
                } else {
                    ((MyViewHolder) holder).txtName.setText(profile.getName() + ", " + profile.getAge());
                }*/

                ((MyViewHolder) holder).txtName.setText(profile.getName());

               /* if (profile.getGender().equals(Constants.TAG_MALE)) {
                    ((MyViewHolder) holder).genderImage.setImageDrawable(context.getDrawable(R.drawable.men));
                } else {
                    ((MyViewHolder) holder).genderImage.setImageDrawable(context.getDrawable(R.drawable.women));
                }*/

                ((MyViewHolder) holder).txtLocation.setText(profile.getUserName());

                ((MyViewHolder) holder).premiumImage.setVisibility(profile.getPremiumMember().equals(Constants.TAG_TRUE) ?
                        View.VISIBLE : View.GONE);
                Glide.with(context)
                        .load(profile.getUserImage())
                        .apply(new RequestOptions().error(R.mipmap.ic_launcher).placeholder(R.mipmap.ic_launcher)
                                .diskCacheStrategy(DiskCacheStrategy.ALL))
                        .into(((MyViewHolder) holder).userImage);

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
            return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = itemList.size();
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

            RoundedImageView userImage;

            ImageView premiumImage;

            TextView txtName;

            TextView txtLocation;

            MaterialButton btnUnBlock;

            ConstraintLayout itemLay;

            public MyViewHolder(View view, @NonNull ItemBlockedUserBinding bind) {
                super(view);
                userImage = bind.userImage;
                premiumImage = bind.premiumImage;
                txtName = bind.txtName;
                txtLocation = bind.txtLocation;
                btnUnBlock = bind.btnUnBlock;
                itemLay = bind.itemLay;
                DisplayMetrics displayMetrics = new DisplayMetrics();

                itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent profile = new Intent(context, OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_ID, itemList.get(getAdapterPosition()).getUserId());
                        profile.putExtra(Constants.TAG_USER_IMAGE, itemList.get(getAdapterPosition()).getUserImage());
                        startActivity(profile);
                    }
                });

                btnUnBlock.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(btnUnBlock);
                        unlockBlockUser(itemList.get(getAdapterPosition()), getAdapterPosition());
                    }
                });
            }



        }
    }

    private void unlockBlockUser(ProfileResponse profile, final int selectedPosition) {
        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> requestMap = new HashMap<>();
            requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
            requestMap.put(Constants.TAG_BLOCK_USER_ID, profile.getUserId());
            if (LocaleManager.isRTL()) {
                requestMap.put(Constants.TAG_LANGUAGE_CODE, "ar");
            } else {
                requestMap.put(Constants.TAG_LANGUAGE_CODE, "en");
            }
            Call<HashMap<String, String>> call = apiInterface.blockUser(requestMap);
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        HashMap<String, String> responseMap = response.body();
                        if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            if (responseMap.get(Constants.TAG_BLOCK_STATUS).equals("0")) {
                                try {
                                    usersList.remove(selectedPosition);
                                    blockedAdapter.notifyItemRemoved(selectedPosition);
                                    String chatId = GetSet.getUserId() + profile.getUserId();
                                    if (dbHelper.isChatIdExists(chatId)) {
                                        dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_FALSE);
                                    } else {
                                        dbHelper.insertBlockStatus(chatId, profile.getUserId(), profile.getName(), profile.getUserImage(), Constants.TAG_FALSE);
                                    }
                                    binding.nullLay.nullLay.setVisibility(usersList.size() == 0 ? View.VISIBLE : View.GONE);
                                    binding.recyclerView.setVisibility(usersList.size() > 0 ? View.VISIBLE : View.GONE);
                                } catch (Exception e) {
                                    Log.e(TAG, "onResponse: "+e.getMessage());
                                }
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    call.cancel();
                    t.printStackTrace();
                }
            });
        }
    }

    public static class FooterViewHolder extends RecyclerView.ViewHolder {
        ProgressBar progressBar;

        public FooterViewHolder(View parent) {
            super(parent);
            progressBar = parent.findViewById(R.id.progressBar);
        }
    }
}
