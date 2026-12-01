package com.cashgate.chobi.chobi.home;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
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

import com.cashgate.chobi.SwipeInterface;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.chobi.MainActivity;
import com.cashgate.chobi.chobi.home.eventbus.VideoAutoScrollEnabled;
import com.cashgate.chobi.model.LiveStreamRequest;
import com.cashgate.chobi.model.Request.HomeRequest;
import com.cashgate.chobi.model.event.ForYouScrollEvent;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.exoutils.ExoPlayerUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.chobi.home.eventbus.ForYouFollowFollowing;
import com.cashgate.chobi.chobi.home.eventbus.ForYouUpdateGiftMessageCount;
import com.cashgate.chobi.chobi.home.eventbus.ForYouVideoFav;
import com.cashgate.chobi.chobi.home.eventbus.ForYouVideoLike;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.OnVerticalScrollListener;
import com.cashgate.chobi.helper.PermissionsUtils;
import com.cashgate.chobi.helper.SpeedyLinearLayoutManager;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener;
import com.cashgate.chobi.helper.callback.PlayerRecyclerListener;
import com.cashgate.chobi.helper.callback.ProfileImageClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.HomeResponse;
import com.cashgate.chobi.model.UserList;
import com.cashgate.chobi.model.event.VideoDeleteEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class ForYouVideoFragment extends Fragment implements AdapterItemClickListener, PlayerRecyclerListener {

    private static final String TAG = ForYouVideoFragment.class.getSimpleName();
    private Context mContext;
    public static final int LOAD_MORE_MAX_LIMIT = 20;
    public ForYouExoPlayerRecyclerView exoplayerRecyclerViewForYou;
    private Call<HomeResponse> apiCall;

    SwipeInterface onSwipe;
    public SpeedyLinearLayoutManager customLinearLayoutManager;

    // Video Page
    ArrayList<HomeResponse.Result> homeApiResponse = new ArrayList<>();

    ArrayList<UserList.Result> liveUser = new ArrayList<>();

    boolean tagging = true, scrollLoadMore = false, apiLoadMore = false, hasInterest = true;
    ProfileImageClickListener profileImageClickListener;
    Handler handler = new Handler();
    ProgressBar loadMoreProgress;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ApiInterface apiInterface;
    private ImageView btnBack;
    private TextView nullText;
    private ImageView nullImage;
    private RelativeLayout nullLay;
    private HomeVideoAdapter videoAdapter;
    private Boolean isViewPagerVisible = false;
    private String from = null;
    public boolean isDeleted = false;
    public boolean isscrollcheck = false;
    private SnapHelper snapHelper;
    Boolean isShowLoadMore = false;

    int pos=-1,currentOffset=0;

    List<String> lives = new ArrayList<>();
    //    List<com.cashgate.chobi.model.StreamDetails> lives = new ArrayList<>();
    Runnable videoRunnable = new Runnable() {
        @Override
        public void run() {
            if (isViewPagerVisible && homeApiResponse.size() > 0) {
                Timber.i("isViewPagerVisible enter");
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!isscrollcheck){
                            exoplayerRecyclerViewForYou.playVideo(false);
                        }else{
                            exoplayerRecyclerViewForYou.playVideo(true);
                        }


                    }
                }, 1000);

//               exoplayerRecyclerViewForYou.setPlayControl(true);
                exoplayerRecyclerViewForYou.setPlayControl(videoAdapter.commentListDialog == null || !videoAdapter.commentListDialog.isShowing());
                handler.removeCallbacks(videoRunnable);
            } else {
                handler.postDelayed(videoRunnable, 1000);
            }
        }
    };

    // TODO: 23/10/21 @VishnuKumar
    public SpeedyLinearLayoutManager layoutManager;
    private String apiType = null, tagId = null;

    public static ArrayList<String> updatedVideoList = new ArrayList<>();
    private int lastVisibleItem = -1, lastOffset = -1, videoPosition = -1;
    private ProgressDialog progressDialog;
    private ActivityResultLauncher<String[]> storagePermissionResult;
    private ActivityResultLauncher<String[]> gallerypermissionResult;
    private ActivityResultLauncher<Intent> editResultLauncher;

    SharedPreferences watchPref;
    private boolean isAutoScroll=false;
    private String streamName;

    public static ForYouVideoFragment newInstance(ProfileImageClickListener mProfileImageClickListener) {
        ForYouVideoFragment forYouVideoFragment = new ForYouVideoFragment();
        forYouVideoFragment.profileImageClickListener = mProfileImageClickListener;
        return forYouVideoFragment;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(VideoAutoScrollEnabled event) {
        isAutoScroll = event.isEnabled;
//        Toast.makeText(mContext, ""+isAutoScroll, Toast.LENGTH_SHORT).show();
//        videoAdapter.notifyDataSetChanged();
    }


    // EventBus
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(ForYouFollowFollowing event) {
        Timber.d("ForYouFollowFollowing isFollow=>  %s", event.isFollow);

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
                //  EventBus.getDefault().post(new ForYouProfileUpdate(event.PublisherId));
                videoAdapter.notifyItemChanged(i, payload);
            }
        }

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(ForYouVideoLike event) {
        Timber.d("ForYouVideoLike =>  %s", event);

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
    public void onMessageEvent(ForYouUpdateGiftMessageCount event) {
        Timber.d("onMessageEvent: %s", event);

        for (int i = 0; i < homeApiResponse.size(); i++) {
            if (homeApiResponse.get(i).getVideoId().equals(event.videoId)) {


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
    public void onMessageEvent(ForYouVideoFav event) {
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
        } else /*if (event.isFav.equals("Sound"))*/ {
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
    public void onMessageEvent(ForYouScrollEvent event) {
        exoplayerRecyclerViewForYou.smoothScrollToPosition(0);
//        layoutManager.scrollToPositionWithOffset(0, 0);
        if (event.isRefresh()) {

        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            Bundle bundle = getArguments();
            apiType = bundle.getString(Constants.TAG_TYPE);
            Timber.tag(TAG).d("onCreate: %s", apiType);
            if (bundle.containsKey(Constants.TAG_FROM)) {
                from = bundle.getString(Constants.TAG_FROM);
            }

            if (bundle.containsKey(Constants.TAG_POSITION)) {
                videoPosition = bundle.getInt(Constants.TAG_POSITION);
                lastOffset = videoPosition;
            } else {
                lastOffset = 0;
            }

            if (bundle.containsKey(Constants.TAG_VIDEO_ID)) {
                tagId = bundle.getString(Constants.TAG_TAGID);
            }
            if (bundle.containsKey("pos")) {
                pos = bundle.getInt("pos");
            }
            if (bundle.containsKey("offset")) {
                currentOffset = bundle.getInt("offset");
            }
        }
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);

        //  Toast.makeText(getActivity(),""+apiType,Toast.LENGTH_LONG).show();
        watchPref = getContext().getSharedPreferences("WatchVideo", Context.MODE_PRIVATE);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_foryou_video, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);


        progressDialog = new ProgressDialog(requireContext());
        progressDialog.setTitle("Loading..");
        progressDialog.setIndeterminate(true);

        updateWatchVideo();
        exoplayerRecyclerViewForYou = view.findViewById(R.id.videoRecyclerview);
        exoplayerRecyclerViewForYou.setMediaObjects(homeApiResponse);
        exoplayerRecyclerViewForYou.setListener(this);

        isAutoScroll = SharedPref.getBoolean(SharedPref.isAUTO_SCROLL, false);

        videoAdapter = new HomeVideoAdapter(getActivity(), homeApiResponse, initGlide(), apiType, (AdapterItemClickListener) this,isAutoScroll,lives);
        layoutManager = new SpeedyLinearLayoutManager(getContext());
        exoplayerRecyclerViewForYou.setLayoutManager(layoutManager);
        exoplayerRecyclerViewForYou.setAdapter(videoAdapter);

        customLinearLayoutManager = new SpeedyLinearLayoutManager(mContext);
        exoplayerRecyclerViewForYou.setLayoutManager(customLinearLayoutManager);

        initPermission();
        initResultLauncher();

/*
        OnVerticalScrollListener scrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                */
/*Timber.tag(TAG).d("onScrolledToBottom: %d", homeApiResponse.size());
                if (homeApiResponse.size() <= lastOffset) return;
                else lastOffset = homeApiResponse.size();

                exoplayerRecyclerViewForYou.stopScroll();
                if (isShowLoadMore)
                    getForYouDataFromApi(lastOffset);*//*

            }

            @Override
            public void onScrolledDown(int dx, int dy) {
                super.onScrolledDown(dx, dy);
//                Timber.d("onScrolledDown: dx: %d dy: %d", dx, dy);
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                int visibleIndex = customLinearLayoutManager.findFirstVisibleItemPosition();
                int visibleIndexlast = customLinearLayoutManager.findLastVisibleItemPosition();
                Timber.d("onScrollStateChanged: %s", swipeRefreshLayout.isRefreshing());
                Timber.d("onScrollStateChanged_Index: %s", visibleIndex);
                Timber.d("onScrollStateChanged_visibleIndexlast: %s", visibleIndexlast);
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                        newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                        videoAdapter.showLoader();
                        if (!swipeRefreshLayout.isRefreshing()) {
                            isscrollcheck = true;
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    videoAdapter.showLoader();
                                    if (visibleIndexlast==1){
                                        getForYouDataFromApi(lastOffset);
                                    }
                                }
                            }, 4000);
                        }
                    }
                }

                */
/*if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
\                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    Timber.d("onScrollStateChanged: %s, %s", lastVisibleItem, lastOffset);
                    if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                        if (homeApiResponse.size() >= 10) {
                            if (lastVisibleItem == (homeApiResponse.size() - 1) - 5 && scrollLoadMore) {
                                getForYouDataFromApi(lastOffset);
                            }
                        } else {
                            if (lastVisibleItem == homeApiResponse.size() - 1) {
                                getForYouDataFromApi(lastOffset);
                            }
                        }
                    } else {
                        if (lastVisibleItem == (homeApiResponse.size() - 1) - 5 && scrollLoadMore) {
                            getForYouDataFromApi(lastOffset);
                        }
                    }
                }*//*



         */
/*if (icFavHeart != null && icFavHeart.isAnimating()) {
                    Timber.d("onScrollStateChanged: animation stop enter");
                    *//*
         */
/*icFavHeart.setVisibility(View.GONE);
                    icFavHeart.clearAnimation();*//*
         */
/*
                    //  icFavHeart.cancelAnimation();
                    //icFavHeart.getAnimation().cancel();
                    // icFavHeart.
                    // ();
                    //icFavHeart.removeAllLottieOnCompositionLoadedListener();
                }*//*

            }
        };
*/
      /*  exoplayerRecyclerViewForYou.addOnScrollListener(scrollListener);

        snapHelper = new PagerSnapHelper() {

            *//* Override to disable the snap on loading view *//*
            @Nullable
            @org.jetbrains.annotations.Nullable
            @Override
            public View findSnapView(RecyclerView.LayoutManager layoutManager) {
                int position = ((LinearLayoutManager) layoutManager).findLastVisibleItemPosition();
                Timber.d("SnapHelper: findSnapView %d, %d", homeApiResponse.size(), position);
                if (position == homeApiResponse.size()*//* && false*//*) {
                    return null;
                } else {
                    if (profileImageClickListener != null && homeApiResponse.size() > 0) {
                        profileImageClickListener.onUserClicked(false, new FollowingProfileUpdate(homeApiResponse.get(position == -1 ? 0 : position).getPublisherId(),
                                homeApiResponse.get(position == -1 ? 0 : position).getPublisherImage(), ""));
                    }
                    return super.findSnapView(layoutManager);
                }
            }
        };*/

        OnVerticalScrollListener scrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                Log.e(TAG, "onScrolledToBottom: ::::::" );
                Timber.d("Load more: %d", homeApiResponse.size());
                if (homeApiResponse.size() < lastOffset) return;
                else lastOffset = homeApiResponse.size();
                scrollLoadMore = true;

                exoplayerRecyclerViewForYou.stopScroll();
                if (scrollLoadMore){
                    if (currentOffset>0){
//                        lastOffset=currentOffset;
                    }
                    getForYouDataFromApi(lastOffset,"onScrolledToBottom");
                }
            }

            @Override
            public void onScrolledToTop() {
                super.onScrolledToTop();
                Log.e(TAG, "onScrolledToTop: :::::" );
            }

            @Override
            public void onScrolledDown(int dx, int dy) {
                super.onScrolledDown(dx, dy);
                Timber.d("Load more: dx: %d dy: %d", dx, dy);
//                scrollLoadMore = true;
//                getForYouDataFromApi(lastOffset,"onScrolledDown");

            }



            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                        newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    Timber.d("onScrollStateChanged: %s, %s", lastVisibleItem, lastOffset);
                    if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                        if (homeApiResponse.size() >= 10) {
                            if (lastVisibleItem == (homeApiResponse.size() - 1) - 5 && scrollLoadMore) {
                                getForYouDataFromApi(lastOffset,"onScrollStateChanged1");
                            }
                        } else {
                            if (lastVisibleItem == homeApiResponse.size() - 1) {
                                getForYouDataFromApi(lastOffset,"onScrollStateChanged2");
                            }
                        }
                    } else {
                        if (lastVisibleItem == (homeApiResponse.size() - 1) - 5 && scrollLoadMore) {
                            getForYouDataFromApi(lastOffset,"onScrollStateChanged3");
                        }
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

        exoplayerRecyclerViewForYou.addOnScrollListener(scrollListener);
        swipeRefreshLayout.setEnabled(true);
        snapHelper = new PagerSnapHelper() {

            @Nullable
            @org.jetbrains.annotations.Nullable
            @Override
            public View findSnapView(RecyclerView.LayoutManager layoutManager) {
                int position = ((LinearLayoutManager) layoutManager).findLastVisibleItemPosition();
                Timber.d("SnapHelper: findSnapView %d, %d", homeApiResponse.size(), position);
                //swipeRefreshLayout.setEnabled(position == 0);
                swipeRefreshLayout.setEnabled(position<0 || position==0 );
                if (position == homeApiResponse.size()/* && false*/) {
                    return null;
                } else {
                    if (profileImageClickListener != null && homeApiResponse.size() > 0) {
                        profileImageClickListener.onUserClicked(false, new FollowingProfileUpdate(homeApiResponse.get(position == -1 ? 0 : position).getPublisherId(),
                                homeApiResponse.get(position == -1 ? 0 : position).getPublisherImage(), ""));
                    }
                    return super.findSnapView(layoutManager);
                }
            }
        };
        snapHelper.attachToRecyclerView(exoplayerRecyclerViewForYou);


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

        gallerypermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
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
                                gallerypermissionResult.launch(result.keySet().toArray(new String[result.size()]));

                            } else {
                                /*PermissionsUtils.openPermissionDialogg(getApplicationContext(), new OkayCancelCallback() {
                                    @Override
                                    public void onOkayClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, ChatActivity.this.getString(R.string.storage_error));*/
                            }
                            break;
                        }
                    }
                }

            }
        });
    }

    private void initResultLauncher() {
        editResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent intent = result.getData();
                    String videoId = intent.getStringExtra(Constants.TAG_VIDEO_ID);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        HomeResponse.Result item = homeApiResponse.stream().filter(result1 ->
                                result1.getVideoId().equals(videoId)).findAny().orElse(null);
                        if (item != null) {
                            int index = homeApiResponse.indexOf(item);
                            if (index != -1) {
                                Bundle payload = new Bundle();
                                item.setVideoDescription(intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                item.setMode(intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
//                                item.setComment_mode(intent.getStringExtra(Constants.TAG_COMMENT_MODE));
                                item.getSoundtracks().setUseAudio(intent.getBooleanExtra(Constants.TAG_USE_AUDIO, false));
                                homeApiResponse.set(index, item);
                                payload.putString("video_description", intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                payload.putString("mode", intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
//                                payload.putString("comment_mode", intent.getStringExtra(Constants.TAG_COMMENT_MODE));
//                                payload.putBoolean(Constants.TAG_USE_AUDIO, intent.getBooleanExtra(Constants.TAG_USE_AUDIO, false));
                                videoAdapter.notifyItemChanged(index, payload);
                            }
                        }
                    } else {
                        for (int index = 0; index < homeApiResponse.size(); index++) {
                            if (videoId.equals(homeApiResponse.get(index).getVideoId())) {
                                Bundle payload = new Bundle();
                                HomeResponse.Result item = homeApiResponse.get(index);
                                item.setVideoDescription(intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                item.setMode(intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
//                                item.setComment_mode(intent.getStringExtra(Constants.TAG_COMMENT_MODE));
                                homeApiResponse.set(index, item);
                                payload.putString("video_description", intent.getStringExtra(Constants.TAG_DESCRIPTION));
                                payload.putString("mode", intent.getStringExtra(Constants.TAG_PUBLISH_MODE));
//                                payload.putString("comment_mode", intent.getStringExtra(Constants.TAG_COMMENT_MODE));
                                videoAdapter.notifyItemChanged(index, payload);
                                break;
                            }
                        }
                    }
                }
            }
        });
    }


    private void initView(@NotNull View rootView) {
        swipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        btnBack = rootView.findViewById(R.id.btnBack);
        loadMoreProgress = rootView.findViewById(R.id.loadMoreProgress);
        // Null Layout
        nullText = rootView.findViewById(R.id.nullText);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullLay = rootView.findViewById(R.id.nullLay);
        nullText.setTextColor(ContextCompat.getColor(mContext, R.color.colorWhite));
        nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
        if (from != null && (from.equals(Constants.TAG_VIDEO) || from.equals(Constants.TAG_NOTIFICATION_PAGE))) {
            btnBack.setVisibility(View.VISIBLE);
            if (LocaleManager.isRTL()) {
                btnBack.setRotation(180);
            } else {
                btnBack.setRotation(0);
            }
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

        nullLay.setVisibility(View.GONE);

//        EventBus.getDefault().post(new homeForYouSwipePrevent(true, ""));

        isViewPagerVisible = true;

        swipeRefreshLayout.setBackgroundColor(getResources().getColor(R.color.colorBlack));
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);

        if (GetSet.getUserId() != null) {
            swipeRefresh(true);
        }

        swipeRefreshLayout.setOnRefreshListener(() -> {
            homeApiResponse.clear();
            videoAdapter.notifyDataSetChanged();
            swipeRefresh(true);
            //  exoplayerRecyclerViewForYou.playVideo(true);
            exoplayerRecyclerViewForYou.onPausePlayer();
//            EventBus.getDefault().post(new homeForYouSwipePrevent(true, ""));
            isViewPagerVisible = true;
        });
    }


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


    private void getForYouDataFromApi(final int finalLastOffset,String from) {
//        Toast.makeText(mContext, ""+from, Toast.LENGTH_SHORT).show();
        Log.e(TAG, "getForYouDataFromApi: ::::::"+from+"::::"+finalLastOffset );
        if (NetworkReceiver.isConnected()) {
//            getLiveStreams();
            nullLay.setVisibility(View.GONE);
            if (!swipeRefreshLayout.isRefreshing()) {
                videoAdapter.showLoader();
            }
            HomeRequest homeRequest = new HomeRequest();
            homeRequest.setUserId(GetSet.getUserId());
            homeRequest.setToken(GetSet.getAuthToken());
            homeRequest.setType(apiType);
            homeRequest.setLimit(String.valueOf(LOAD_MORE_MAX_LIMIT));

            if (apiCall != null) {
                apiCall.cancel();
                apiCall = null;
            }

            if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                homeRequest.setOffset(String.valueOf(finalLastOffset));
//                Timber.d("getForYou: %s, %s", apiLoadMore, lastOffset);
                if (!hasInterest && lastOffset > 0) {
                    homeRequest.setRequestType("All");
                }
                Timber.d("getForYou: params %s", App.getGsonPrettyInstance().toJson(homeRequest));
                apiCall = apiInterface.getHomeData(homeRequest);
            } else {
                homeRequest.setTagId(tagId);
//                homeRequest.setOffset("" +finalLastOffset /*currentOffset*/);
                lastOffset = currentOffset;
                homeRequest.setLimit(String.valueOf(20));
                if (pos>0&&pos>20) {
                    homeRequest.setOffset("" +currentOffset);
                }else{
                    homeRequest.setOffset("" +finalLastOffset);
                }
                if (swipeRefreshLayout.isRefreshing()) {
                    Timber.tag(TAG).d("videoPosition: %s", videoPosition);
                    homeRequest.setPosition("" + videoPosition);
                }
                apiCall = apiInterface.getAllVideos(homeRequest);
                Timber.d("getData: params %s", App.getGsonPrettyInstance().toJson(homeRequest));
            }

            apiCall.enqueue(new Callback<HomeResponse>() {
                @Override
                public void onResponse(@NotNull Call<HomeResponse> call, @NotNull Response<HomeResponse> response) {
                    if (response.isSuccessful() && response.body().getStatus() != null) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            isscrollcheck = false;
                            apiLoadMore = response.body().getLoadMore();
                            isShowLoadMore = !response.body().getResult().isEmpty();
                            scrollLoadMore = true;
                            int resultSize = response.body().getResult().size();
                            if (swipeRefreshLayout.isRefreshing()) {  /* Refresh */
                                Log.e(TAG, "onResponse: :::::1" );
                                exoplayerRecyclerViewForYou.resetPlayingPosition();
                                homeApiResponse.clear();
                                for (HomeResponse.Result result:response.body().getResult()){
                                    result.setVisible(true);
                                    homeApiResponse.add(result);
                                }
                                Log.e(TAG, "onResponse: "+new Gson().toJson(response.body()));
//                                homeApiResponse.addAll(response.body().getResult());
                                videoAdapter.notifyDataSetChanged();
                                handler.removeCallbacks(videoRunnable);
                                if (getActivity() != null) {
                                    if (getActivity() instanceof MainActivity) {
                                        MainActivity activity = (MainActivity) getActivity();
                                        Timber.d("getForYouDataFromApi: %s", activity.viewPager.getCurrentItem());
                                        if (activity.viewPager != null && activity.viewPager.getCurrentItem() == 0) {
                                            if (activity.getHomeFragment() != null && activity.getHomeFragment().homeFragViewPager != null &&
                                                    activity.getHomeFragment().homeFragViewPager.getCurrentItem() == 0) {
                                                handler.postDelayed(videoRunnable, 1000);
                                            }
                                        }
                                    } else {
                                        handler.postDelayed(videoRunnable, 200);
                                    }
                                }
                            }
                            else {
                                Log.e(TAG, "onResponse: :::::2" );
                                hideLoader();
                                int tempPosition = homeApiResponse.size();
                                homeApiResponse.addAll(response.body().getResult());

                                Log.e(TAG, "onResponse: :::::2"+new Gson().toJson(homeApiResponse) );
                                videoAdapter.notifyItemRangeInserted(tempPosition, response.body().getResult().size());
                                Timber.d("lastVisibleItem: %s, tempPosition: %s", lastVisibleItem, tempPosition);
                                if (lastVisibleItem != -1 && lastVisibleItem == tempPosition) {
                                    exoplayerRecyclerViewForYou.scrollToPosition(tempPosition);
                                }
                            }
                            if (App.isCacheEnabled) {
                                for (HomeResponse.Result result : response.body().getResult()) {
                                    ExoPlayerUtils.cacheVideo(result.getPlaybackUrl(), mContext);
                                }
                            }
                            if (swipeRefreshLayout.isRefreshing() && homeApiResponse.size() > 0) {
                                Log.e(TAG, "onResponse: :::::3" );
                                snapHelper.attachToRecyclerView(exoplayerRecyclerViewForYou);
                            }
                            //  preDownloadVideos();
                            if (apiType != null && apiType.equals(Constants.TAG_FOR_YOU)) {
                                Log.e(TAG, "onResponse: :::::4" );
                                Timber.d("getForYou: %s, %s", apiLoadMore, resultSize);
                                if (resultSize >= 10 && apiLoadMore) {
                                    lastOffset = lastOffset + 10;
                                } else if (TextUtils.isEmpty(homeRequest.getRequestType())) {
                                    if (!apiLoadMore) {
                                        hasInterest = false;
                                        lastOffset = 10;
                                    } else {
                                        lastOffset = lastOffset + 10;
                                    }
                                } else {
                                    lastOffset = lastOffset + 10;
                                }
                                //                            Timber.d("getForYouDataFromApi: %s, %s", resultSize, lastOffset);
                                swipeRefresh(false);
                            } else {
                                Log.e(TAG, "onResponse: :::::5" );
                                Timber.d("getData: %s, %s", resultSize, homeApiResponse.size());

                                if (pos>0){
                                    Log.e(TAG, "onResponse: ::::::"+pos );
                                    exoplayerRecyclerViewForYou.smoothScrollToPosition(pos-1);
                                    lastOffset = lastOffset + 20;
                                    pos=0;
                                }else{
                                    lastOffset = lastOffset + 10;
                                }
                                swipeRefresh(false);
                            }
                            hideLoader();
                            setNullLay(false);
                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(getContext(), LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                    } else {
                        scrollLoadMore = false;
                        hasInterest = false;
                        swipeRefresh(false);
                        hideLoader();
                        setNullLay(false);
//                        Timber.d("totalItems: %d", homeApiResponse.size());
                    }

                    /*if (homeApiResponse.size() == 0) {
                        EventBus.getDefault().post(new homeForYouSwipePrevent(true, ""));
                    } else {
                        EventBus.getDefault().post(new homeForYouSwipePrevent(false, ""));
                    }*/

                }

                @Override
                public void onFailure(@NotNull Call<HomeResponse> call, @NotNull Throwable t) {
                    Timber.e("onFailure: %s", t.getMessage());
                    // FollowingSwipePrevent used for HomeFollowing viewpager
                    if (!call.isCanceled()) {
                        hideLoader();
                        swipeRefresh(false);
                        if (homeApiResponse.size() == 0) {
//                            EventBus.getDefault().post(new FollowingSwipePrevent(true));
                            setNullLay(true);
                        }
                    }
                }
            });
        } else {
            nullLay.setVisibility(View.VISIBLE);
            nullText.setText(mContext.getString(R.string.no_internet_connection));
            swipeRefresh(false);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(apiType.equals("myvideos") || apiType.equals("most_liked") || apiType.equals("hashtags") || apiType.equals("videos")
                || apiType.equals("musics") || apiType.equals("related") || apiType.equals("likedvideos")|| apiType.equals("favourite")) {

            Log.e("checkIss","-");

            exoplayerRecyclerViewForYou.onPausePlayer();
            // exoplayerRecyclerViewForYou.playVideo(false);
            apiCall.cancel();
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
                exoplayerRecyclerViewForYou.setVisibility(View.GONE);
                nullLay.setVisibility(View.VISIBLE);

            } else {
                nullLay.setVisibility(View.GONE);
                exoplayerRecyclerViewForYou.setVisibility(View.VISIBLE);
            }
        } else {
            /*if (!NetworkStatus.isConnected()) {
            Toast.makeText(mContext, "Poor NetWork Connection..", Toast.LENGTH_SHORT).show();
            nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
            nullLay.setVisibility(View.VISIBLE);
            exoplayerRecyclerViewForYou.setVisibility(View.GONE);
            nullText.setText(mContext.getString(R.string.no_internet_connection));
        }*/
            if (homeApiResponse.size() == 0) {
                exoplayerRecyclerViewForYou.setVisibility(View.GONE);
                nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
                nullText.setText(mContext.getString(R.string.unable_to_reach_server));
                nullLay.setVisibility(View.VISIBLE);
            } else {
                exoplayerRecyclerViewForYou.setVisibility(View.VISIBLE);
                nullLay.setVisibility(View.GONE);
            }
        }
    }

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

    private void swipeRefresh(final boolean refresh) {
        if (refresh) hasInterest = true;
        swipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            getForYouDataFromApi(lastOffset = videoPosition != -1 ? videoPosition : 0,"swipeRefresh");
            lastOffset = 0;
            //getForYouDataFromApi(0);
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.MUSIC_REQUEST_CODE) {
            exoplayerRecyclerViewForYou.setPlayControl(true);
        } else if (requestCode == Constants.HASHTAG_REQUEST_CODE) {
            exoplayerRecyclerViewForYou.setPlayControl(true);
        } else if (requestCode == Constants.COMMENT_MUSIC_REQUEST_CODE) {
            exoplayerRecyclerViewForYou.setPlayControl(false);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        isViewPagerVisible = true;
        //  exoplayerRecyclerViewForYou.playVideo(true);
//        exoplayerRecyclerViewForYou.setPlayControl(videoAdapter.commentListDialog == null || !videoAdapter.commentListDialog.isShowing());
        handler.post(videoRunnable);
        if (!NetworkReceiver.isConnected()) {
            if (swipeRefreshLayout.isRefreshing())
                swipeRefresh(false);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Timber.d("onPause called");
        exoplayerRecyclerViewForYou.setPlayControl(false);
        if (!isscrollcheck){
            exoplayerRecyclerViewForYou.playVideo(false);
        }
        isViewPagerVisible = false;
        handler.removeCallbacks(videoRunnable);
        updateWatchVideo();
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

    private void updateWatchVideo() {
        if(GetSet.isLogged() && GetSet.getUserId()!=null) {
            String watchStr = watchPref.getString(Constants.TAG_ID, "");
            ArrayList<String> videoWatchlist = new ArrayList<>();
            Log.e(TAG, "updateWatchVideo: ::::::::");
            if (!watchStr.equals("")) {
                JsonParser jsonParser = new JsonParser();
                jsonParser.parse(watchStr);
                Gson gson = new Gson();
                // below line is to get the type of our array list.
                Type type = new TypeToken<ArrayList<String>>() {
                }.getType();
                videoWatchlist = gson.fromJson(watchStr, type);
            }
            if (NetworkReceiver.isConnected() && !watchStr.equals("") && videoWatchlist.size() > 0) {
                JSONArray jsonArray = null;
                try {
                    jsonArray = new JSONArray(videoWatchlist);
                } catch (Exception e) {
                }

                HashMap<String, String> requestMap = new HashMap<>();
                requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
                requestMap.put(Constants.TAG_VIDEO_LIST, String.valueOf(jsonArray));


                Call<HashMap<String, String>> call = apiInterface.updateWatchVideo(requestMap);
                call.enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        if (response.isSuccessful()) {
                            HashMap<String, String> responseMap = response.body();
                            if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                            Log.i(TAG, "onResponse: " + responseMap);
                                SharedPreferences.Editor editor = watchPref.edit();
                                editor.putString(Constants.TAG_ID, "");
                                editor.commit();
                            } else if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast(getString(R.string.Account_block));
                                GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(mContext).clearDB();
                                Intent logout = new Intent(mContext, LoginActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(logout);
                            }
                        } else {

                        }
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        call.cancel();
                        Log.e("onFailurewatch", "-" + t.toString());
                        t.printStackTrace();

                    }
                });
            }
        }
    }

    /*@Override
    public void onProgress(String url, File file, int progress) {

        Timber.d("onProgress: progress %s ", progress);
        Timber.d("onProgress: url %s ", url);
    }

    @Override
    public void onError(Throwable e) {

    }*/

    private boolean appInstalledOrNot(String uri) {

        PackageManager pm = getContext().getPackageManager();
        boolean app_installed;
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES);
            app_installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            app_installed = false;
        }
        return app_installed;
    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            storagePermissionResult.launch(PermissionsUtils.READ_STORAGE_PERMISSION);
        } else {
            storagePermissionResult.launch(PermissionsUtils.READ_WRITE_PERMISSIONS);
        }
    }

    private void requestStoragePermissions13() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gallerypermissionResult.launch(PermissionsUtils.DOWNLOAD_PERMISSION13);
        }
    }

    @Override
    public void onItemClicked(Object o, int position, String type) {
        switch (type) {
            case Constants.TAG_COMMENT: {
//                HomeResponse.Result item = (HomeResponse.Result) o;
                exoplayerRecyclerViewForYou.setPlayControl(false);
                break;
            }
            case Constants.TAG_PLAYBACK: {
                boolean playBack = (boolean) o;
                exoplayerRecyclerViewForYou.setPlayControl(playBack);
                break;
            }
            case Constants.TAG_SINGLE_TAP:
                exoplayerRecyclerViewForYou.togglePlay();
                break;
            case Constants.TAG_GIFT:
            case Constants.TAG_LIKE:
            case Constants.TAG_DOWNLOAD:
            case Constants.TAG_HASHTAGS:
            case Constants.TAG_AUDIO:
            case Constants.TAG_SHARE:
            case Constants.TAG_FOLLOW:
            case Constants.TAG_REPORT:
                break;
            case Constants.TAG_PERMISSION: {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestStoragePermissions13();
                } else {
                    requestStoragePermissions();
                }
                break;
            }
            case Constants.TAG_PROFILE: {
                if (profileImageClickListener != null) {
                    Log.e(TAG, "onItemClicked: :::::::::for" );
                    HomeResponse.Result result = (HomeResponse.Result) o;
                    if (result != null && !TextUtils.isEmpty(result.getPublisherId())) {
                        profileImageClickListener.onUserClicked(true, null);
                    }
                }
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
                String videoId = (String) o;
                EventBus.getDefault().post(new VideoDeleteEvent(true, videoId));
                exoplayerRecyclerViewForYou.onPausePlayer();
                homeApiResponse.remove(position);
                videoAdapter.notifyItemRemoved(position);
                videoAdapter.notifyItemRangeChanged(position, homeApiResponse.size());
                isDeleted = true;
                setNullLay(false);
                handler.removeCallbacks(videoRunnable);
                if (getActivity() != null) {
                    if (getActivity() instanceof MainActivity) {
                        MainActivity activity = (MainActivity) getActivity();
                        if (activity.viewPager != null && activity.viewPager.getCurrentItem() == 0) {
                            handler.postDelayed(videoRunnable, 1000);
                        }
                    } else {
                        handler.postDelayed(videoRunnable, 1000);
                    }
                }
            }
            break;
            case Constants.TAG_EDIT: {
                Intent intent = (Intent) o;
                editResultLauncher.launch(intent);
            }
            break;
        }
    }

    @Override
    public void onProfileUpdate(FollowingProfileUpdate profileUpdate) {
        if (profileImageClickListener != null) {
            profileImageClickListener.onUserClicked(false, profileUpdate);
        }
    }
}
