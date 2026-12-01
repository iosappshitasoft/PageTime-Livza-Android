package com.cashgate.chobi.chobi.profile;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.chobi.MultipleVideoActivity;
import com.cashgate.chobi.chobi.VideosAdapter;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.Request.GetVideosRequest;
import com.cashgate.chobi.model.VideoListResponse;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.model.event.ThemeChangeEvent;
import android.graphics.Color;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class PrivateVideoFragment extends Fragment implements AdapterItemClickListener {

    private static final String TAG = PrivateVideoFragment.class.getSimpleName();
    private Context mContext;
    private ApiInterface apiInterface;
    private RecyclerView recyclerView;
    private NestedScrollView scrollView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    private ArrayList<VideoListResponse.Result> videoList = new ArrayList<>();
    private SwipeRefreshLayout mSwipeRefreshLayout = null;
    private VideosAdapter videosAdapter;
    private int limit = Constants.MAX_LIMIT, offset = 0;
    private boolean isLoading, isScroll = false;
    private int lastVisibleItem, totalItemCount;
    private int visibleThreshold = 1;
    AppUtils appUtils;
    GridLayoutManager layoutManager;
    private String profileId;
    private String name;
    private ActivityResultLauncher<Intent> videoResultLauncher;

    public PrivateVideoFragment() {
    }

    public void conss() {

    }

    public PrivateVideoFragment(String profileId,String name) {
        this.profileId = profileId;
        this.name= name;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        // return inflater.inflate(R.layout.fragment_fav_video, container, false);

        View view = inflater.inflate(R.layout.fragment_fav_videos, container, false);
        appUtils = new AppUtils(getActivity());
        initActivityResultLauncher();
        initView(view);
        if("profile".equals(name)){
            updateBackground(SharedPref.getBoolean(SharedPref.IS_PROFILE_DARK_MODE, false));
        }

        return view;
    }

    private void updateBackground(boolean isDark) {
        if (getView() != null) {
            int color = isDark ? requireActivity().getColor(R.color.back) : Color.WHITE;
            getView().setBackgroundColor(color);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onThemeChanged(ThemeChangeEvent event) {
        updateBackground(event.isDark);
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        scrollView = rootView.findViewById(R.id.scrollView);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);
        recyclerView.setHasFixedSize(true);
        mSwipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(getActivity(), R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;
        // To set Grid Layout manager
        recyclerView.setHasFixedSize(true);
        layoutManager = new GridLayoutManager(mContext, 3);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setNestedScrollingEnabled(false);
        videosAdapter = new VideosAdapter(mContext, videoList, this, "my_private_videos");
        recyclerView.setAdapter(videosAdapter);
        videosAdapter.notifyDataSetChanged();
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return videosAdapter.isFooter(position) ? layoutManager.getSpanCount() : 1;
            }
        });

        mSwipeRefreshLayout.setOnRefreshListener(() -> swipeRefresh(true));

        setScrollMethod();
        initActivityResultLauncher();
        videoList.clear();
        swipeRefresh(true);
    }

    private void setScrollMethod() {
        final LinearLayoutManager linearLayoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            scrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
                @Override
                public void onScrollChange(@NonNull NestedScrollView v, int scrollX, int scrollY, int oldScrollX,
                        int oldScrollY) {
                    if (scrollY == v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight() && !isLoading) {
                        // User has reached the bottom of NestedScrollView, trigger pagination
                        Log.e(TAG, "onScrollChange: ::::::::");
                        videoList.add(null);
                        videosAdapter.notifyItemInserted(videoList.size() - 1);
                        offset++;
                        isScroll = true;
                        getVideo();
                        isLoading = true;

                    }
                }
            });
        }
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                totalItemCount = linearLayoutManager.getItemCount();
                lastVisibleItem = linearLayoutManager.findLastVisibleItemPosition();
                // if (dy >= 0 && !isLoading && totalItemCount <= (lastVisibleItem +
                // visibleThreshold)) {
                // videoList.add(null);
                // videosAdapter.notifyItemInserted(videoList.size() - 1);
                // offset++;
                // isScroll = true;
                // mSwipeRefreshLayout.setEnabled(false);
                // getVideo();
                // isLoading = true;
                // }
            }
        });
    }

    private void initActivityResultLauncher() {
        videoResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            swipeRefresh(true);
                        }
                    }
                });
    }

    public void getVideo() {
        if (NetworkReceiver.isConnected()) {
            GetVideosRequest request = new GetVideosRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfile_id(GetSet.getUserId());
            request.setType("my_private_videos");
            request.setLimit("" + Constants.MAX_LIMIT);
            request.setOffset("" + (Constants.MAX_LIMIT * offset));
            // Timber.d("getVideo: params %s", App.getGsonPrettyInstance().toJson(request));

            Call<VideoListResponse> call3 = apiInterface.getvideos(request);
            call3.enqueue(new Callback<VideoListResponse>() {
                @Override
                public void onResponse(@NotNull Call<VideoListResponse> call,
                        @NotNull Response<VideoListResponse> response) {
                    mSwipeRefreshLayout.setEnabled(true);
                    swipeRefresh(false);
                    if (response.isSuccessful()) {
                        if (response.body().getStatus().equals("true")) {
                            if (isScroll) {
                                removeLoadMore();
                            }
                            if (offset == 0) {
                                videoList.clear();
                            }
                            List<VideoListResponse.Result> resultList = response.body().getResult();
                            videoList.addAll(resultList);
                            recyclerView.setVisibility(View.VISIBLE);
                            if (resultList.size() > 0) {
                                isLoading = false;
                                videosAdapter.notifyDataSetChanged();
                            } else
                                isLoading = true;
                            setNullLay();
                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(mContext, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }

                        else {
                            // Remove bottom loading item
                            if (isScroll) {
                                removeLoadMore();
                            }
                            if (offset == 0) {
                                videoList.clear();
                            }
                            isLoading = true;
                            setNullLay();
                        }
                    }
                    if (mSwipeRefreshLayout.isRefreshing()) {
                        swipeRefresh(false);
                        isLoading = true;
                    }
                    videosAdapter.notifyDataSetChanged();
                }

                @Override
                public void onFailure(Call<VideoListResponse> call, Throwable t) {
                    t.printStackTrace();
                    mSwipeRefreshLayout.setEnabled(true);
                    swipeRefresh(false);
                    if (offset != 0)
                        offset--;
                    removeLoadMore();
                    call.cancel();
                }
            });
        } else {
            swipeRefresh(false);
            nullLay.setVisibility(View.VISIBLE);
            nullImage.setVisibility(View.GONE);
            nullText.setText(getString(R.string.no_internet_connection));
        }
    }

    private void swipeRefresh(final boolean refresh) {
        mSwipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            offset = 0;
            totalItemCount = 0;
            lastVisibleItem = 0;
            isLoading = true;
            getVideo();
        }
    }

    private void setNullLay() {
        if (videoList.size() == 0) {
            nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
            nullText.setText(mContext.getString(R.string.no_videos));
            nullLay.setVisibility(View.VISIBLE);
        } else {
            nullLay.setVisibility(View.GONE);
        }
    }

    private void removeLoadMore() {
        if (videoList.size() > 0 && videoList.get(videoList.size() - 1) == null) {
            videoList.remove(videoList.size() - 1);
            videosAdapter.notifyItemRemoved(videoList.size());
        }
    }

    @Override
    public void onItemClicked(Object o, int position, String type) {
        /*
         * VideoListResponse.Result item = (VideoListResponse.Result) o;
         * Intent intent = new Intent(mContext, MultipleVideoActivity.class);
         * intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
         * Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
         * intent.putExtra(Constants.TAG_TYPE, Constants.TAG_FAV);
         * intent.putExtra(Constants.TAG_TAGID, GetSet.getUserId());
         * intent.putExtra(Constants.TAG_VIDEO_ID, item.getVideoId());
         * intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, item.getStreamThumbnail());
         * intent.putExtra(Constants.TAG_POSITION, item.getPosition());
         * videoResultLauncher.launch(intent);
         */
        getProfile(GetSet.getUserId(), GetSet.getName(), type, o);
    }

    private void getProfile(String getUserId, String userName, String type, Object o) {
        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(getUserId);
            Timber.d("getProfile params: %s", App.getGsonPrettyInstance().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);

            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call,
                        @NotNull Response<ProfileResponse> response) {

                    try {
                        if (response.isSuccessful() && response.body() != null) {
                            ProfileResponse profile = response.body();

                            if (profile != null) {
                                String blocked_status = profile.getBlockedByMe();
                                Log.d(TAG, "onResponse_blockedstatus: " + blocked_status);

                                if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                                    if (blocked_status.equals(Constants.TAG_FALSE)) {
                                        Log.d(TAG, "onResponse: " + "test");
                                        VideoListResponse.Result item = (VideoListResponse.Result) o;
                                        Intent intent = new Intent(getContext(), MultipleVideoActivity.class);
                                        intent.addFlags(
                                                Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                        intent.putExtra(Constants.TAG_TYPE, type);
                                        intent.putExtra(Constants.TAG_TAGID, GetSet.getUserId());
                                        intent.putExtra(Constants.TAG_VIDEO_ID, item.getVideoId());
                                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, item.getStreamThumbnail());
                                        intent.putExtra(Constants.TAG_POSITION, item.getPosition());
                                        intent.putExtra("offset", (Constants.MAX_LIMIT * offset) + "");
                                        videoResultLauncher.launch(intent);
                                    } else {
                                        App.makeToast(mContext.getString(R.string.unblock_description));
                                    }
                                }
                            }
                        }

                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {

                }

            });
        }
    }

}