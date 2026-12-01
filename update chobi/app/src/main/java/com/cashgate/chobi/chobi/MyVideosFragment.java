package com.cashgate.chobi.chobi;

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
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cashgate.chobi.model.Request.GetVideosRequest;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.PostviedoRefresh;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.VideoListResponse;
import com.cashgate.chobi.model.event.VideoDeleteEvent;
import com.cashgate.chobi.model.event.ThemeChangeEvent;
import com.cashgate.chobi.utils.SharedPref;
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

public class MyVideosFragment extends Fragment implements AdapterItemClickListener {

    private static final String TAG = MyVideosFragment.class.getSimpleName();
    private ApiInterface apiInterface;
    private Context mContext;
    private RecyclerView recyclerView;
    private NestedScrollView scrollView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;

    private final ArrayList<VideoListResponse.Result> videoList = new ArrayList<>();
    private SwipeRefreshLayout mSwipeRefreshLayout = null;
    private VideosAdapter videosAdapter;
    private int limit = Constants.MAX_LIMIT, offset = 0;
    private boolean isLoading, isScroll = false;
    private int lastVisibleItem, totalItemCount;
    private int visibleThreshold = 30;
    AppUtils appUtils;
    int screenHalf;
    int displayWidth = 0, displayHeight = 0;
    GridLayoutManager layoutManager;
    ProgressBar loadMoreProgress;
    private ActivityResultLauncher<Intent> videoResultLauncher;

    private String getProfileId;
    private String name;
    private String from;
    private ProfileResponse profile;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }

    public MyVideosFragment() {
    }

    public MyVideosFragment(String profileId, String title, String getFrom, String name) {
        getProfileId = profileId;
        from = getFrom;
        this.name = name;
        Log.d(TAG, "MyVideosFragment_blockstatus: " + getFrom);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (mContext == null)
            mContext = getActivity();
        displayWidth = DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0);
        displayHeight = DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_HEIGHT, 0);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        screenHalf = displayWidth - App.dpToPx(mContext, 0);

        // EventBus.getDefault().register(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfilevideoUpdated(PostviedoRefresh postviedoRefresh) {
        Timber.d("onProfileUpdated: getVideo");
        getVideo();
        swipeRefresh(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_videos, container, false);
        appUtils = new AppUtils(getActivity());
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);
        if (Constants.TAG_OWN_PROFILE.equals(from)) {
            updateBackground(
                    SharedPref.getBoolean(SharedPref.IS_PROFILE_DARK_MODE, false)
            );
        }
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

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        scrollView = rootView.findViewById(R.id.scrollView);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);
        loadMoreProgress = rootView.findViewById(R.id.loadMoreProgress);

        mSwipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(mContext, R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;

        // To set Grid Layout manager
        recyclerView.setHasFixedSize(true);
        layoutManager = new GridLayoutManager(mContext, 3);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setNestedScrollingEnabled(false);

        videosAdapter = new VideosAdapter(getActivity(), videoList, this, "myvideos");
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
        /*
         * float spacing =
         * getResources().getDimension(R.dimen.activity_horizontal_margin);
         * float gridSpacing = 10;
         * recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
         * 
         * @Override
         * public void getItemOffsets(@NonNull Rect outRect, @NonNull View
         * view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
         * int position = parent.getChildViewHolder(view).getAbsoluteAdapterPosition();
         * int itemCount = state.getItemCount();
         * GridLayoutManager layoutManager = (GridLayoutManager)
         * parent.getLayoutManager();
         * if (layoutManager != null) {
         * int cols = layoutManager.getSpanCount();
         * int rows = itemCount / cols;
         * if (LocaleManager.isRTL()) {
         * if (position % cols == cols - 1) outRect.left = (int) spacing;
         * else outRect.left = (int) gridSpacing;
         * if (position % cols == cols - 1) outRect.right = (int) gridSpacing;
         * else outRect.right = (int) spacing;
         * outRect.top = (int) spacing;
         * if (position / cols == rows - 1) outRect.bottom = (int) spacing;
         * else outRect.bottom = 0;
         * } else {
         * if (position % cols == cols - 1) outRect.left = (int) gridSpacing;
         * else outRect.left = (int) spacing;
         * if (position % cols == cols - 1) outRect.right = (int) spacing;
         * else outRect.right = (int) gridSpacing;
         * outRect.top = (int) spacing;
         * if (position / cols == rows - 1) outRect.bottom = (int) spacing;
         * else outRect.bottom = 0;
         * }
         * }
         * }
         * });
         */

        initActivityResultLauncher();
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
                /*
                 * if (dy >= 0 && !isLoading && totalItemCount <= (lastVisibleItem +
                 * visibleThreshold)) {
                 * Log.e(TAG, "onScrolled: ::::MyVdos  "+isLoading+":::"+totalItemCount+"::::"+
                 * lastVisibleItem+"::::"+visibleThreshold+":::"+ (totalItemCount <=
                 * (lastVisibleItem + visibleThreshold)));
                 * videoList.add(null);
                 * videosAdapter.notifyItemInserted(videoList.size() - 1);
                 * offset++;
                 * isScroll = true;
                 * getVideo();
                 * isLoading = true;
                 * }
                 */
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

    int currentoffset = 0;

    public void getVideo() {
        if (NetworkReceiver.isConnected()) {
            GetVideosRequest request = new GetVideosRequest();
            request.setUserId(GetSet.getUserId());
            request.setType(Constants.TAG_MYVIDEOS);
            request.setProfile_id(getProfileId);
            request.setLimit("" + Constants.MAX_LIMIT);
            request.setOffset("" + (Constants.MAX_LIMIT * offset));
            Log.e(TAG, "getVideo_params: " + App.getGsonPrettyInstance().toJson(request));

            Call<VideoListResponse> call = apiInterface.getvideos(request);
            call.enqueue(new Callback<VideoListResponse>() {
                @Override
                public void onResponse(@NotNull Call<VideoListResponse> call,
                        @NotNull Response<VideoListResponse> response) {
                    swipeRefresh(false);
                    if (response.isSuccessful()) {
                        Timber.tag(TAG).d("getvideos_res: %s", App.getGsonPrettyInstance().toJson(response.body()));
                        if (response.body().getStatus().equals("true")) {

                            currentoffset = 10 * offset;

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
                        } else {
                            // Remove bottom loading item
                            if (isScroll) {
                                removeLoadMore();
                            }
                            isLoading = true;
                            setNullLay();
                        }
                    }

                    /*
                     * if (mSwipeRefreshLayout.isRefreshing()) {
                     * swipeRefresh(false);
                     * isLoading = true;
                     * }
                     * videosAdapter.notifyDataSetChanged();
                     */
                }

                @Override
                public void onFailure(Call<VideoListResponse> call, Throwable t) {
                    t.printStackTrace();
                    swipeRefresh(false);
                    if (offset != 0)
                        offset--;
                    removeLoadMore();
                    call.cancel();
                }
            });
        } else {
            // recyclerView.setVisibility(View.GONE);
            swipeRefresh(false);
            nullLay.setVisibility(View.VISIBLE);
            nullImage.setVisibility(View.GONE);
            nullText.setText(mContext.getString(R.string.no_internet_connection));
        }
    }

    private void swipeRefresh(final boolean refresh) {
        mSwipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            currentoffset = 0;
            offset = 0;
            totalItemCount = 0;
            lastVisibleItem = 0;
            getVideo();
        }
    }

    private void setNullLay() {
        if (videoList.size() == 0) {
            nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_videos));
            nullImage.setVisibility(View.VISIBLE);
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
        // VideoListResponse.Result item = (VideoListResponse.Result) o;
        // blockUnBlockUser(getProfileId);
        getProfile(getProfileId, name, type, o);
        /*
         * if (block_status.equals(Constants.TAG_FALSE) ||
         * block_status.equals("profile")) {
         * VideoListResponse.Result item = (VideoListResponse.Result) o;
         * Intent intent = new Intent(getContext(), MultipleVideoActivity.class);
         * intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
         * Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
         * intent.putExtra(Constants.TAG_TYPE, type);
         * intent.putExtra(Constants.TAG_TAGID, getProfileId);
         * intent.putExtra(Constants.TAG_VIDEO_ID, item.getVideoId());
         * intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, item.getStreamThumbnail());
         * intent.putExtra(Constants.TAG_POSITION, item.getPosition());
         * videoResultLauncher.launch(intent);
         * }
         * else{
         * App.makeToast(mContext.getString(R.string.unblock_description));
         * }
         */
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
                                        intent.putExtra(Constants.TAG_TAGID, getProfileId);
                                        intent.putExtra(Constants.TAG_VIDEO_ID, item.getVideoId());
                                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, item.getStreamThumbnail());
                                        intent.putExtra(Constants.TAG_POSITION, item.getPosition());
                                        intent.putExtra("offset", currentoffset);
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(VideoDeleteEvent event) {
        swipeRefresh(true);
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
}