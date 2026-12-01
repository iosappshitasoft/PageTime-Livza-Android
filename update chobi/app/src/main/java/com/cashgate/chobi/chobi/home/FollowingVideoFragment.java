package com.cashgate.chobi.chobi.home;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.MainActivity;
import com.cashgate.chobi.chobi.home.eventbus.VideoAutoScrollEnabled;
import com.cashgate.chobi.helper.OnVerticalScrollListener;
import com.cashgate.chobi.model.LiveStreamRequest;
import com.cashgate.chobi.model.Request.HomeRequest;
import com.cashgate.chobi.model.event.FollowingScrollEvent;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.exoutils.ExoPlayerUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;
import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.home.eventbus.FollowingFollowFollowing;
import com.cashgate.chobi.chobi.home.eventbus.FollowingUpdateGiftMessageCount;
import com.cashgate.chobi.chobi.home.eventbus.FollowingVideoFav;
import com.cashgate.chobi.chobi.home.eventbus.FollowingVideoLike;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.PermissionsUtils;
import com.cashgate.chobi.helper.SpeedyLinearLayoutManager;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener;
import com.cashgate.chobi.helper.callback.PlayerRecyclerListener;
import com.cashgate.chobi.helper.callback.ProfileImageClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.HomeResponse;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;


public class FollowingVideoFragment extends Fragment implements AdapterItemClickListener, PlayerRecyclerListener {

    private static final String TAG = FollowingVideoFragment.class.getSimpleName();
    public static final int LOAD_MORE_MAX_LIMIT = 20;

    private Call<HomeResponse> call;
    private ApiInterface apiInterface;
    private Context mContext;

    ProgressBar loadMoreProgress;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView nullText;
    private ImageView nullImage;
    private RelativeLayout nullLay;
    private ImageView btnBack;
    private String from;
    private Boolean isViewPagerVisible = false;

    // Video Page
    ArrayList<HomeResponse.Result> homeApiResponse = new ArrayList<>();

    public FollowingExoPlayerRecyclerView followingExoplayerRecyclerView;

    private HomeVideoAdapter videoAdapter;

    Boolean isShowLoadMore = false;
    float Y_BUFFER = 0f; // 10;
    float preX = 0f;
    float preY = 0f;
    public SpeedyLinearLayoutManager customLinearLayoutManager;
    private SnapHelper snapHelper;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable videoRunnable = new Runnable() {
        @Override
        public void run() {
            if (isViewPagerVisible && homeApiResponse.size() > 0) {
                Timber.i("isViewPagerVisible enter");
                followingExoplayerRecyclerView.playVideo(false);
                followingExoplayerRecyclerView.setPlayControl(true);
                handler.removeCallbacks(videoRunnable);
            } else {
                handler.postDelayed(videoRunnable, 1000);
            }
        }
    };

    private boolean firstTime = true;
    private int lastVisibleItem = -1, lastOffset = -1;

    public ArrayList<String> list_tagged_user_names = new ArrayList<>();
    public ArrayList<String> list_tagged_user_ids = new ArrayList<>();
    ProfileImageClickListener profileImageClickListener;

    private ActivityResultLauncher<String[]> storagePermissionResult;
    private boolean isAutoScroll=false;

    /*public FollowingVideoFragment() {
        // Required empty public constructor
    }*/
    List<String> lives = new ArrayList<>();
    public void getLiveStreams() {
        if (NetworkReceiver.isConnected()) {
            com.cashgate.chobi.model.LiveStreamRequest request = new LiveStreamRequest();
            request.setUserId(SharedPref.getString(SharedPref.USER_ID,""));
            request.setProfileId(SharedPref.getString(SharedPref.USER_ID,""));
            request.setSortBy(StreamConstants.TAG_RECENT);
            request.setLimit("" + StreamConstants.MAX_LIMIT);
            request.setOffset("" + (StreamConstants.MAX_LIMIT * 0));
            request.setType(StreamConstants.TAG_LIVE);
            Log.e(TAG, "getLiveStreamsParams: " + new Gson().toJson(request));

            apiInterface.getCurrentStreams(request)
                    .enqueue(new Callback<com.cashgate.chobi.model.LiveStreamResponse>() {
                        @Override
                        public void onResponse(Call<com.cashgate.chobi.model.LiveStreamResponse> call, Response<com.cashgate.chobi.model.LiveStreamResponse> response) {
                            if (response.isSuccessful()) {
                                if (response.body().getStatus().equals(com.cashgate.chobi.addon.livestream.external.utils.Constants.TAG_TRUE)) {
                                    if (response.body().getResult().size() > 0) {

                                        lives.clear();
                                        if (response.body().getResult().size() > 0) {
                                            for (com.cashgate.chobi.model.StreamDetails streams:response.body().getResult().subList(0,Math.min(response.body().getResult().size(), 3))){
                                                lives.add(streams.getPublisherImage());
                                            }
//                                                lives.addAll(response.body().getResult().subList(0,Math.min(response.body().getResult().size(), 3)));
                                        }else{
                                            lives.add("hi");
                                            lives.add("hi");
                                            lives.add("hi");
                                        }

                                    }
                                }
                            }

                        }

                        @Override
                        public void onFailure(Call<com.cashgate.chobi.model.LiveStreamResponse> call, Throwable t) {
                            call.cancel();
                        }
                    });

        }
    }


    public static FollowingVideoFragment newInstance(ProfileImageClickListener mProfileImageClickListener) {

        FollowingVideoFragment followingVideoFragment = new FollowingVideoFragment();

        followingVideoFragment.profileImageClickListener = mProfileImageClickListener;
        return followingVideoFragment;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(VideoAutoScrollEnabled event) {
        isAutoScroll = event.isEnabled;
//        Toast.makeText(mContext, ""+isAutoScroll, Toast.LENGTH_SHORT).show();
//        videoAdapter.notifyDataSetChanged();
    }


    // update follow icon
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(FollowingFollowFollowing event) {
        Bundle payload = new Bundle();
        for (int i = 0; i < homeApiResponse.size(); i++) {
            if (homeApiResponse.get(i).getPublisherId().equals(event.PublisherId)) {
                if (homeApiResponse.get(i).getFollowedUser()) {
                    homeApiResponse.get(i).setFollowedUser(false);
                    payload.putString("follow", "false");
                } else {
                    homeApiResponse.get(i).setFollowedUser(true);
                    payload.putString("follow", "true");
                }
                // EventBus.getDefault().post(new FollowingProfileUpdate(event.PublisherId));
                videoAdapter.notifyItemChanged(i, payload);
            }
        }

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(FollowingVideoLike event) {
        Timber.d("FollowingVideoLike => %s", new Gson().toJson(event));
        Bundle payload = new Bundle();
        for (int i = 0; i < homeApiResponse.size(); i++) {
            if (homeApiResponse.get(i).getVideoId().equals(event.VideoId)) {
                if (event.LikeStatus.equals("unliked")) {
                    homeApiResponse.get(i).setIsLiked(false);
                    payload.putString("likes_status", "false");

                } else {
                    homeApiResponse.get(i).setIsLiked(true);
                    payload.putString("likes_status", "true");

                }
                payload.putString("likes_count", (event.LikeCount));
                homeApiResponse.get(i).setLikes(event.LikeCount);
                videoAdapter.notifyItemChanged(i, payload);
            }
        }

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(FollowingUpdateGiftMessageCount event) {
        Timber.d("onMessageEvent: %s", event);

        for (int i = 0; i < homeApiResponse.size(); i++) {
            if (homeApiResponse.get(i).getVideoId().equals(event.VideoId)) {

                Bundle payload = new Bundle();
                if (event.giftOrMessage.equals("gift")) {
                    payload.putString("update_gift_count", event.Count);
                    homeApiResponse.get(i).setVideoGiftCounts(event.Count);

                } else if (event.giftOrMessage.equals("message")) {
                    payload.putString("update_video_comment_count", event.Count);
                    homeApiResponse.get(i).setVideoGiftCounts(event.Count);
                }
                videoAdapter.notifyItemChanged(i, payload);
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(FollowingVideoFav event) {
        Timber.d("onMessageEvent: %s", new Gson().toJson(event));

        if (!event.isFav.equals("Sound")) {
            for (int i = 0; i < homeApiResponse.size(); i++) {
                if (homeApiResponse.get(i).getVideoId().equals(event.videoId)) {
                    Bundle payload = new Bundle();
                    if (event.isFav.equals("Report"))
                        homeApiResponse.get(i).setIsVideoReported(event.status);
                    else
                        homeApiResponse.get(i).setVideoIsFavorite(event.status);

                    payload.putString(event.isFav, String.valueOf(event.status));
                    videoAdapter.notifyItemChanged(i, payload);
                }
            }
        } else if (event.isFav.equals("Sound")) {
            for (int i = 0; i < homeApiResponse.size(); i++) {
                //Here videoId means soundId
                if (homeApiResponse.get(i).getSoundtracks().getSoundId().equals(event.videoId)) {
                    Bundle payload = new Bundle();
                    homeApiResponse.get(i).getSoundtracks().setIsFavorite(event.status);
                    payload.putString(event.isFav, String.valueOf(event.status));
                    videoAdapter.notifyItemChanged(i, payload);
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(FollowingScrollEvent event) {
        followingExoplayerRecyclerView.smoothScrollToPosition(0);
        if (event.isRefresh()) {

        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_FROM)) {
            from = getArguments().getString(Constants.TAG_FROM);
        }
        EventBus.getDefault().register(this);
        firstPositionVideo("offset");
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_following_video, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        Y_BUFFER = ViewConfiguration.get(mContext).getScaledPagingTouchSlop();
        initPermission();
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);
        lastOffset = 0;

        isAutoScroll = SharedPref.getBoolean(SharedPref.isAUTO_SCROLL, false);
        // TODO: 23/10/21 @VishnuKumar
        followingExoplayerRecyclerView.setMediaObjects(homeApiResponse);
        videoAdapter = new HomeVideoAdapter(getActivity(), homeApiResponse, initGlide(), Constants.TAG_FOLLOWING, this,isAutoScroll,lives);
        followingExoplayerRecyclerView.setAdapter(videoAdapter);
        customLinearLayoutManager = new SpeedyLinearLayoutManager(mContext);
        followingExoplayerRecyclerView.setLayoutManager(customLinearLayoutManager);

        firstTime = true;

        if (GetSet.getUserId() != null) {
            swipeRefresh(true);
        }

        OnVerticalScrollListener scrollListener = new OnVerticalScrollListener() {

            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                /*Timber.tag(TAG).d("onScrolledToBottom: %d", homeApiResponse.size());
                Timber.tag(TAG).d("onScrolledToBottom: %d", lastOffset);
                if (homeApiResponse.size() <= lastOffset) return;
                else lastOffset = homeApiResponse.size();

                if (isShowLoadMore) {
                    firstTime = false;
                    getForYouDataFromApi(lastOffset, "loadmore");
                }*/
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                        newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    lastVisibleItem = customLinearLayoutManager.findLastVisibleItemPosition();
                    Timber.d("onScrollStateChanged: %s, %s", lastVisibleItem, lastOffset);
                    if (lastVisibleItem == (homeApiResponse.size() - 1) - 5 && isShowLoadMore) {
                        getFollowingDataFromApi(lastOffset, "play");
                    }
                }

                /*if (icFavHeart != null && icFavHeart.isAnimating()) {
                    Timber.d("onScrollStateChanged: animation stop enter");
                    *//*icFavHeart.setVisibility(View.GONE);
                    icFavHeart.clearAnimation();*//*
                    //  icFavHeart.cancelAnimation();
                    //icFavHeart.getAnimation().cancel();
                    // icFavHeart.
                    // ();
                    //icFavHeart.removeAllLottieOnCompositionLoadedListener();
                }*/
            }
        };

        followingExoplayerRecyclerView.addOnScrollListener(scrollListener);

        snapHelper = new PagerSnapHelper() {
            /* Override to disable the snap on loading view */
            @Nullable
            @org.jetbrains.annotations.Nullable
            @Override
            public View findSnapView(RecyclerView.LayoutManager layoutManager) {
                int position = ((LinearLayoutManager) layoutManager).findLastVisibleItemPosition();
                Timber.d("SnapHelper: findSnapView %d, %d", homeApiResponse.size(), position);
                if (position == homeApiResponse.size()/* && false*/) {
                    return null;
                } else {
                    int safePosition = position == -1 ? 0 : position;
                    //Aug9 for crash
                    if (profileImageClickListener != null && safePosition >= 0 && safePosition < homeApiResponse.size()) {
                        profileImageClickListener.onUserClicked(
                                false,
                                new FollowingProfileUpdate(
                                        homeApiResponse.get(safePosition).getPublisherId(),
                                        homeApiResponse.get(safePosition).getPublisherImage(),
                                        ""
                                )
                        );
                    }

                    return super.findSnapView(layoutManager);
                }
            }
        };
    }

    private void initPermission() {
        storagePermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {

                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), x.getKey())) {
                                storagePermissionResult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                PermissionsUtils.openPermissionDialog(mContext, new OnOkCancelClickListener() {
                                    @Override
                                    public void onOkClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, mContext.getString(R.string.storage_error));
                            }
                            break;
                        }
                    }
                }

            }
        });
    }

    private void firstPositionVideo(String type) {
        if (firstTime) {
            new Handler().postDelayed(() -> {
                if (type.equals("play")) followingExoplayerRecyclerView.setPlayControl(true);
                else followingExoplayerRecyclerView.setPlayControl(false);
            }, 1100);
            firstTime = false;
        }
    }

    private void initView(@NotNull View rootView) {
        followingExoplayerRecyclerView = rootView.findViewById(R.id.FollowingVideoRecyclerview);
        swipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        loadMoreProgress = rootView.findViewById(R.id.loadMoreProgress);
        btnBack = rootView.findViewById(R.id.btnBack);
        followingExoplayerRecyclerView.setListener(this);
        // Null Layout
        nullText = rootView.findViewById(R.id.nullText);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullLay = rootView.findViewById(R.id.nullLay);
        nullText.setTextColor(ContextCompat.getColor(mContext, R.color.colorWhite));
        nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
        nullLay.setVisibility(View.GONE);
        if (from != null && from.equals(Constants.TAG_VIDEO)) {
            btnBack.setVisibility(View.VISIBLE);
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getActivity() != null) {
                        getActivity().onBackPressed();
                    }
                }
            });
        } else {
            btnBack.setVisibility(View.GONE);
        }

        /*CoordinatorLayout.LayoutParams params = new CoordinatorLayout.LayoutParams(CoordinatorLayout.LayoutParams.MATCH_PARENT,
                CoordinatorLayout.LayoutParams.MATCH_PARENT);
        params.bottomMargin = AppUtils.dpToPx(context, HomeFragment.BOTTOM_MARGIN);
        nullLay.setGravity(Gravity.CENTER);
        nullLay.setLayoutParams(params);*/

        swipeRefreshLayout.setBackgroundColor(getResources().getColor(R.color.colorBlack));
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
        //     swipeRefresh(true);


        swipeRefreshLayout.setOnRefreshListener(() -> {
            homeApiResponse.clear();
            videoAdapter.notifyDataSetChanged();
            swipeRefresh(true);
            followingExoplayerRecyclerView.onPausePlayer();
//            EventBus.getDefault().post(new FollowingSwipePrevent(true));
            isViewPagerVisible = true;
        });

    }


    private void getFollowingDataFromApi(int finalLastOffset, String type) {

        if(GetSet.isLogged()) {
            nullLay.setVisibility(View.GONE);

            if (NetworkReceiver.isConnected()) {
//            getLiveStreams();
                if (!swipeRefreshLayout.isRefreshing()) {
                    videoAdapter.showLoader();
                }
                HomeRequest homeRequest = new HomeRequest();
                homeRequest.setUserId(GetSet.getUserId());
                homeRequest.setToken(GetSet.getAuthToken());
                homeRequest.setType(Constants.TAG_FOLLOWING);
                homeRequest.setLimit(String.valueOf(LOAD_MORE_MAX_LIMIT));
                homeRequest.setOffset(String.valueOf(finalLastOffset));

                if (call != null) {
                    call.cancel();
                    call = null;
                }
                call = apiInterface.getFollowingHomeData(homeRequest);
                call.enqueue(new Callback<HomeResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<HomeResponse> call, @NotNull Response<HomeResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            hideLoader();
                            nullLay.setVisibility(View.GONE);
                            isShowLoadMore = !response.body().getResult().isEmpty();

                            if (swipeRefreshLayout.isRefreshing()) {
                                followingExoplayerRecyclerView.resetPlayingPosition();
                                homeApiResponse.clear();
                                for (HomeResponse.Result result : response.body().getResult()) {
                                    result.setVisible(true);
                                    homeApiResponse.add(result);
                                }

                                videoAdapter.notifyDataSetChanged();
                                handler.removeCallbacks(videoRunnable);
                                if (getActivity() != null) {
                                    if (getActivity() instanceof MainActivity) {
                                        MainActivity activity = (MainActivity) getActivity();
                                        if (activity.viewPager != null && activity.viewPager.getCurrentItem() == 0) {
                                            if (activity.getHomeFragment() != null && activity.getHomeFragment().homeFragViewPager != null &&
                                                    activity.getHomeFragment().homeFragViewPager.getCurrentItem() == 1) {
                                                handler.postDelayed(videoRunnable, 1000);
                                            }
                                        }
                                    }
                                }
                            } else {
                                hideLoader();
                                int tempPosition = homeApiResponse.size();
                                homeApiResponse.addAll(response.body().getResult());
                                videoAdapter.notifyItemRangeInserted(tempPosition, response.body().getResult().size());
                                if (lastVisibleItem != -1 && lastVisibleItem == tempPosition) {
                                    followingExoplayerRecyclerView.scrollToPosition(tempPosition);
                                }
                            }
                            if (App.isCacheEnabled) {
                                for (HomeResponse.Result result : response.body().getResult()) {
                                    ExoPlayerUtils.cacheVideo(result.getPlaybackUrl(), mContext);
                                }
                            }

                        }
                        if (swipeRefreshLayout.isRefreshing() && homeApiResponse.size() > 0) {
                            snapHelper.attachToRecyclerView(followingExoplayerRecyclerView);
                        }
                    /*if (homeApiResponse.size() == 0) {
                        EventBus.getDefault().post(new homeForYouSwipePrevent(true, ""));
                    } else {
                        EventBus.getDefault().post(new homeForYouSwipePrevent(false, ""));
                    }*/
                        lastOffset = homeApiResponse.size();
                        swipeRefresh(false);
                        hideLoader();
                        setNullLay(false);
                    }

                    @Override
                    public void onFailure(@NotNull Call<HomeResponse> call, @NotNull Throwable t) {
                        Timber.e("onFailure: %s", t.getMessage());
                        if (!call.isCanceled()) {
                            hideLoader();
                            swipeRefresh(false);
                            if (homeApiResponse.size() == 0) {
//                        EventBus.getDefault().post(new FollowingSwipePrevent(true));
                                setNullLay(true);
                            }
                        }
                    }
                });

            } else {
                nullLay.setVisibility(View.VISIBLE);
                nullText.setText(getString(R.string.no_internet_connection));
                swipeRefresh(false);
            }
        }
    }

    private void hideLoader() {
        if (videoAdapter != null) {
            videoAdapter.hideLoader();
        }
        if (loadMoreProgress != null) {
            loadMoreProgress.setVisibility(View.GONE);
        }
    }

    private void setNullLay(boolean isServerError) {
        if (!isServerError) {
            if (GetSet.getUserId() != null && homeApiResponse.size() == 0) {
                nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
                nullText.setText(mContext.getString(R.string.no_broadcast_found));
                followingExoplayerRecyclerView.setVisibility(View.GONE);
                nullLay.setVisibility(View.VISIBLE);
            } else {
                nullLay.setVisibility(View.GONE);
                followingExoplayerRecyclerView.setVisibility(View.VISIBLE);
            }
        } else {
            if (homeApiResponse.size() == 0) {
                followingExoplayerRecyclerView.setVisibility(View.GONE);
                nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
                nullText.setText(mContext.getString(R.string.unable_to_reach_server));
                nullLay.setVisibility(View.VISIBLE);
            } else {
                followingExoplayerRecyclerView.setVisibility(View.VISIBLE);
                nullLay.setVisibility(View.GONE);
            }
        }
    }

    /*@Override
    public void onAttachFragment(@NonNull Fragment childFragment) {
        super.onAttachFragment(childFragment);

    }*/


    private RequestManager initGlide() {
        RequestOptions options = new RequestOptions();
        return Glide.with(this)
                .setDefaultRequestOptions(options);
    }


    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.mContext = context;
    }


    /*private void preDownloadVideos() {

        for (FollowingHomeResponse.Result home : homeApiResponse) {
            if (home.getPlaybackUrl() != null && !home.getPlaybackUrl().isEmpty()) {

                boolean isCached = mMediaLoader.isCached(home.getPlaybackUrl());
                if (!isCached && getContext() != null)
                    DownloadManager.getInstance(getContext()).enqueue(new DownloadManager.Request(home.getPlaybackUrl()), this);

            }
        }

    }*/

    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            firstTime = true;
            lastOffset = 0;
            getFollowingDataFromApi(0, "play");
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable @org.jetbrains.annotations.Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == Constants.MUSIC_REQUEST_CODE) {
            followingExoplayerRecyclerView.setPlayControl(true);
        } else if (requestCode == Constants.HASHTAG_REQUEST_CODE) {
            followingExoplayerRecyclerView.setPlayControl(true);
        } else if (requestCode == Constants.COMMENT_MUSIC_REQUEST_CODE) {
            followingExoplayerRecyclerView.setPlayControl(false);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Timber.i("resume called");
        isViewPagerVisible = true;
//        followingExoplayerRecyclerView.setPlayControl(videoAdapter.commentListDialog == null || !videoAdapter.commentListDialog.isShowing());
        handler.post(videoRunnable);
        if (!NetworkReceiver.isConnected()) {
            if (swipeRefreshLayout.isRefreshing()) swipeRefresh(false);
        }
    }

    @Override
    public void onPause() {
        Timber.d("onPause: ");
        super.onPause();
        followingExoplayerRecyclerView.setPlayControl(false);
        isViewPagerVisible = false;
        handler.removeCallbacks(videoRunnable);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onItemClicked(Object o, int position, String type) {
        switch (type) {
            case Constants.TAG_COMMENT: {
                followingExoplayerRecyclerView.setPlayControl(false);
                break;
            }
            case Constants.TAG_PLAYBACK: {
                boolean playBack = (boolean) o;
                followingExoplayerRecyclerView.setPlayControl(playBack);
                break;
            }
            case Constants.TAG_SINGLE_TAP:
                followingExoplayerRecyclerView.togglePlay();
                break;
            case Constants.TAG_GIFT:

                break;
            case Constants.TAG_LIKE:
//                heartFun(position);
                break;
            case Constants.TAG_DOWNLOAD:
            case Constants.TAG_HASHTAGS:
            case Constants.TAG_REPORT: {
                break;
            }
            case Constants.TAG_PERMISSION: {
                requestStoragePermissions();
                break;
            }
            case Constants.TAG_SHARE: {
                HomeResponse.Result item = (HomeResponse.Result) o;
//                shareVideoDialog(item.getShareLink());
                break;
            }
            case Constants.TAG_AUDIO: {

            }
            case Constants.TAG_FOLLOW: {
                break;
            }
            case Constants.TAG_PROFILE: {
                profileImageClickListener.onUserClicked(true, null);
                break;
            }
            case Constants.TAG_FOLLOWFROM_OTHERS: {
                HomeResponse.Result result = ((HomeResponse.Result) o);
                if (GetSet.getUserId() != null) {
                    String userType = (result.getPublisherId()).equals(GetSet.getUserId()) ? "" : result.getPublisherId();
                    profileImageClickListener.onUserClicked(false, new FollowingProfileUpdate(result.getPublisherId(), result.getPublisherImage(), userType));
                }
                break;
            }
            case Constants.TAG_DELETE: {
                homeApiResponse.remove(position);
                videoAdapter.notifyItemRemoved(position);
                videoAdapter.notifyItemRangeChanged(position, homeApiResponse.size());
                break;
            }
        }

    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            storagePermissionResult.launch(PermissionsUtils.READ_STORAGE_PERMISSION);
        } else {
            storagePermissionResult.launch(PermissionsUtils.READ_WRITE_PERMISSIONS);
        }
    }

    @Override
    public void onProfileUpdate(FollowingProfileUpdate profileUpdate) {
        if (profileImageClickListener != null) {
            profileImageClickListener.onUserClicked(false, profileUpdate);
        }
    }

}