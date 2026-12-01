package com.app.pagetime.pagetime.home;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.media.MediaMetadataRetriever;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.avloading.AVLoadingIndicatorView;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.callback.OnOkCancelClickListener;
import com.app.pagetime.pagetime.DialogBuyGems;
import com.app.pagetime.pagetime.GemsStoreActivity;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.MainActivity;
import com.app.pagetime.pagetime.PrimeActivity;
import com.app.pagetime.pagetime.ZegoLivestream.ReadyLiveAgreeActivity;
import com.app.pagetime.pagetime.antmedia.PlayerActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.LiveStreamRequest;
import com.app.pagetime.model.LiveStreamResponse;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.zego.pkbattle.activity.ViewerPkLiveStreamingActivity;
import com.app.pagetime.model.event.FilterEvent;
import com.app.pagetime.model.event.RecentStreamEvent;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecentFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = RecentFragment.class.getSimpleName();
    private static final long LIVE_FEED_POLL_INTERVAL_MS = 30000;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private ApiInterface apiInterface;
    private Context context;
    int currentPage = 0;
    LiveStreamAdapter adapter;
    private List<StreamDetails> streamLists = new ArrayList<>();
    private int visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold = 10;
    private GridLayoutManager mLayoutManager;
    private ImageView nullImage;
    private TextView nullText, btnLetsGo;
    private RelativeLayout nullLay;
    private boolean isFilterApplied = false, isAllLocationSelected = true, isLoading = true;
    private String genderSelected = Constants.TAG_BOTH;
    private int minimumAge = Constants.MIN_AGE, maximumAge = Constants.MAX_AGE;
    private ArrayList<String> filterLocations = new ArrayList<>();
    private Long selectedPosition;
    private AppUtils appUtils;
    private List<Call<LiveStreamResponse>> liveStreamApiCall = new ArrayList<>();
    private int feedRequestGeneration = 0;
    private boolean skipNextResumeRefresh = false;
    private final Handler feedRefreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable feedRefreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (isResumed() && NetworkReceiver.isConnected()) {
                refreshLiveFeed(false);
            }
            feedRefreshHandler.postDelayed(this, LIVE_FEED_POLL_INTERVAL_MS);
        }
    };

    public static RecentFragment newInstance(Bundle bundle) {
        RecentFragment fragment = new RecentFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onStart() {
        super.onStart();
        Bundle bundle = getArguments();
        isFilterApplied = bundle.getBoolean(Constants.TAG_FILTER_APPLIED);
        isAllLocationSelected = bundle.getBoolean(Constants.TAG_LOCATION_SELECTED);
        genderSelected = bundle.getString(Constants.TAG_GENDER);
        minimumAge = bundle.getInt(Constants.TAG_MIN_AGE);
        maximumAge = bundle.getInt(Constants.TAG_MAX_AGE);
        filterLocations = bundle.getStringArrayList(Constants.TAG_LOCATION);
        EventBus.getDefault().register(this);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_recent, container, false);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        initView(rootView);
        appUtils = new AppUtils(getActivity());


        return rootView;
    }

    private void initView(View rootView) {
        swipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);
        nullLay = rootView.findViewById(R.id.nullLay);
        btnLetsGo = rootView.findViewById(R.id.btnLetsGo);
        if (btnLetsGo != null) {
            btnLetsGo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openLetsGoLive();
                }
            });
        }
        nullText.setTextColor(ContextCompat.getColor(context, R.color.colorPrimaryText));
        nullImage.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.no_video));
        CoordinatorLayout.LayoutParams params = new CoordinatorLayout.LayoutParams(CoordinatorLayout.LayoutParams.MATCH_PARENT,
                CoordinatorLayout.LayoutParams.MATCH_PARENT);
        params.bottomMargin = AppUtils.dpToPx(context, HomeFragment.BOTTOM_MARGIN);
        nullLay.setGravity(Gravity.CENTER);
        nullLay.setLayoutParams(params);

        swipeRefreshLayout.setBackgroundColor(getResources().getColor(R.color.colorBg));
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary, R.color.colorPrimaryDark);

        adapter = new LiveStreamAdapter(getActivity(), streamLists);

        mLayoutManager = new GridLayoutManager(getActivity(), 2);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setAdapter(adapter);

        int spacing = AppUtils.dpToPx(context, 8);

        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(
                    @NonNull Rect outRect,
                    @NonNull View view,
                    @NonNull RecyclerView parent,
                    @NonNull RecyclerView.State state) {

                int position = parent.getChildAdapterPosition(view);

                // Don't apply spacing to footer
                if (position == RecyclerView.NO_POSITION ||
                        adapter.isPositionFooter(position)) {
                    return;
                }

                int column = position % 2;

                // Horizontal spacing
                if (column == 0) {
                    outRect.right = spacing / 2;
                } else {
                    outRect.left = spacing / 2;
                }

                // Vertical spacing
                outRect.top = spacing / 2;
                outRect.bottom = spacing / 2;
            }
        });


        adapter.notifyDataSetChanged();
        mLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.isPositionFooter(position) ? mLayoutManager.getSpanCount() : 1;
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
//                swipeRefreshLayout.setRefreshing(true);
                adapter.showLoading(false);
                streamLists.clear();
                adapter.notifyDataSetChanged();
                for (Call<LiveStreamResponse> liveStreamResponseCall : liveStreamApiCall) {
                    liveStreamResponseCall.cancel();
                }
                liveStreamApiCall.clear();
                previousTotal = 0;
                currentPage = 0;
                totalItemCount = 0;
                visibleItemCount = 0;
                firstVisibleItem = 0;
                getLiveStreams(currentPage);
            }
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(final RecyclerView recyclerView, final int newState) {
                super.onScrollStateChanged(recyclerView, newState);

            }

            @Override
            public void onScrolled(final RecyclerView rv, final int dx, final int dy) {
                visibleItemCount = recyclerView.getChildCount();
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
                        isLoading = true;
                        Log.i(TAG, "onScrolled: " + currentPage);
                        getLiveStreams(currentPage);
                    }
                }
            }
        });

        /*To load first ten items. Skip the matching onResume fetch so the same lives are not requested twice.*/
        skipNextResumeRefresh = true;
        swipeRefresh(true);
    }

    private void showGemsErrorDialog() {
        DialogBuyGems dialogBuyGems = new DialogBuyGems();
        dialogBuyGems.setContext(context);
        dialogBuyGems.setCallBack(new OnOkCancelClickListener() {
            @Override
            public void onOkClicked(Object o) {
                startActivity(new Intent(context, GemsStoreActivity.class));
                dialogBuyGems.dismiss();
            }

            @Override
            public void onCancelClicked(Object o) {
                dialogBuyGems.dismiss();
            }
        });
        dialogBuyGems.show(getActivity().getSupportFragmentManager(), TAG);
    }

    private void goToPrime() {
        Intent prime = new Intent(getActivity(), PrimeActivity.class);
        prime.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(prime);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == StreamConstants.DELETE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            if (selectedPosition != null) {
                streamLists.remove(selectedPosition.intValue());
                adapter.notifyItemRemoved(selectedPosition.intValue());
                adapter.notifyItemRangeChanged(selectedPosition.intValue(), (adapter.getItemCount() - selectedPosition.intValue()));
                selectedPosition = null;
            }
        } else if (requestCode == StreamConstants.LIVE_STATUS_UPDATE_CODE && resultCode == Activity.RESULT_OK) {
            if (selectedPosition != null) {
                if (streamLists != null && streamLists.size() > 0) {
                    streamLists.get(selectedPosition.intValue()).setType(Constants.TAG_RECORDED);
                    adapter.notifyItemChanged(selectedPosition.intValue());
                    selectedPosition = null;
                }
            }
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }

    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            previousTotal = 0;
            currentPage = 0;
            totalItemCount = 0;
            visibleItemCount = 0;
            firstVisibleItem = 0;
            getLiveStreams(currentPage);
        }
    }

    private void refreshLiveFeed(boolean showRefreshing) {
        previousTotal = 0;
        currentPage = 0;
        totalItemCount = 0;
        visibleItemCount = 0;
        firstVisibleItem = 0;
        if (showRefreshing) {
            swipeRefresh(true);
        } else {
            getLiveStreams(0);
        }
    }

    public void getLiveStreams(int offset) {
        if (NetworkReceiver.isConnected()) {
            if (offset == 0) {
                cancelPendingStreamRequests();
                feedRequestGeneration++;
            }
            final int requestGeneration = feedRequestGeneration;
            nullLay.setVisibility(View.GONE);
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(true);
            }

            LiveStreamRequest request = new LiveStreamRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());
            request.setSortBy(Constants.TAG_RECENT);
            request.setLimit("" + Constants.MAX_LIMIT);
            request.setOffset("" + (Constants.MAX_LIMIT * offset));
            request.setType(Constants.TAG_LIVE);

            AppUtils.applyDiscoveryFilters(request, isFilterApplied, genderSelected,
                    minimumAge, maximumAge, filterLocations, isAllLocationSelected,
                    getString(R.string.select_all));
            Log.d(TAG, "getLiveStreams request: " + new Gson().toJson(request));

            Call<LiveStreamResponse> call = apiInterface.getCurrentStreams(request);
            liveStreamApiCall.add(call);
            call.enqueue(new Callback<LiveStreamResponse>() {
                @Override
                public void onResponse(Call<LiveStreamResponse> call, Response<LiveStreamResponse> response) {
                    if (call.isCanceled() || requestGeneration != feedRequestGeneration) {
                        return;
                    }
                    LiveStreamResponse body = response.body();
                    if (offset == 0) {
                        streamLists.clear();
                    }
                    if (response.isSuccessful() && body != null) {
                        if (Constants.TAG_TRUE.equals(body.getStatus()) && body.getResult() != null) {
                            nullLay.setVisibility(View.GONE);
                            addStreamsUnique(body.getResult());
                        } else if ("deleted".equals(body.getStatus())) {
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(getContext()).clearDB();
                            AppWebSocket.getInstance(getContext()).disconnect();
                            Intent logout = new Intent(getContext(), LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                            Toast.makeText(getContext(), "This Account is deleted", Toast.LENGTH_SHORT).show();
                        } else if (!TextUtils.isEmpty(body.getMessage())) {
                            Log.w(TAG, "getLiveStreams: " + body.getMessage());
                        }
                    } else {
                        Log.w(TAG, "getLiveStreams HTTP " + response.code());
                    }
                    if (streamLists.isEmpty()) {
                        nullLay.setVisibility(View.VISIBLE);
                        nullText.setText(isFilterApplied
                                ? getString(R.string.filter_error_message)
                                : getString(R.string.no_broadcast_found));
                    }

                    if (swipeRefreshLayout.isRefreshing()) {
                        swipeRefresh(false);
                        isLoading = true;
                    }
                    adapter.showLoading(false);
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onFailure(Call<LiveStreamResponse> call, Throwable t) {
                    if (call.isCanceled() || requestGeneration != feedRequestGeneration) {
                        return;
                    }
                    Log.e(TAG, "getLiveStreams failed", t);
                    call.cancel();
                    if (currentPage != 0) {
                        currentPage--;
                    }
                    adapter.showLoading(false);
                    if (streamLists.isEmpty()) {
                        nullLay.setVisibility(View.VISIBLE);
                        nullText.setText(getString(R.string.no_internet_connection));
                    }
                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(false);
            } else {
                if (streamLists.size() == 0) {
                    nullLay.setVisibility(View.VISIBLE);
                    nullText.setText(getString(R.string.no_internet_connection));
                }
                swipeRefresh(false);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (skipNextResumeRefresh) {
            skipNextResumeRefresh = false;
        } else {
            refreshLiveFeed(false);
        }
        feedRefreshHandler.postDelayed(feedRefreshRunnable, LIVE_FEED_POLL_INTERVAL_MS);
    }

    @Override
    public void onPause() {
        super.onPause();
        feedRefreshHandler.removeCallbacks(feedRefreshRunnable);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    private void cancelPendingStreamRequests() {
        for (Call<LiveStreamResponse> liveStreamResponseCall : liveStreamApiCall) {
            liveStreamResponseCall.cancel();
        }
        liveStreamApiCall.clear();
    }

    private void addStreamsUnique(List<StreamDetails> incoming) {
        if (incoming == null) {
            return;
        }
        for (StreamDetails stream : incoming) {
            AppUtils.normalizeStreamDetails(stream);
            if (!containsStream(stream)) {
                streamLists.add(stream);
            }
        }
    }

    private boolean containsStream(StreamDetails stream) {
        String key = getStreamKey(stream);
        if (TextUtils.isEmpty(key)) {
            return false;
        }
        for (StreamDetails existing : streamLists) {
            if (key.equals(getStreamKey(existing))) {
                return true;
            }
        }
        return false;
    }

    private String getStreamKey(StreamDetails stream) {
        if (stream == null) {
            return "";
        }
        if (!TextUtils.isEmpty(stream.getStreamId())) {
            return stream.getStreamId();
        }
        if (!TextUtils.isEmpty(stream.getUserId())) {
            return "user:" + stream.getUserId();
        }
        if (!TextUtils.isEmpty(stream.getPublisherId())) {
            return "publisher:" + stream.getPublisherId();
        }
        return "";
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfileLoaded(RecentStreamEvent event) {
        cancelPendingStreamRequests();
        refreshLiveFeed(false);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onFilterApplied(FilterEvent event) {
        if (event != null && event.getBundle() != null) {
            Bundle bundle = event.getBundle();
            isFilterApplied = bundle.getBoolean(Constants.TAG_FILTER_APPLIED);
            isAllLocationSelected = bundle.getBoolean(Constants.TAG_LOCATION_SELECTED);
            genderSelected = bundle.getString(Constants.TAG_GENDER);
            minimumAge = bundle.getInt(Constants.TAG_MIN_AGE);
            maximumAge = bundle.getInt(Constants.TAG_MAX_AGE);
            filterLocations = bundle.getStringArrayList(Constants.TAG_LOCATION);
        } else {
            isFilterApplied = false;
            isAllLocationSelected = true;
            genderSelected = Constants.TAG_BOTH;
            minimumAge = Constants.MIN_AGE;
            maximumAge = Constants.MAX_AGE;
            filterLocations = new ArrayList<>();
        }
        cancelPendingStreamRequests();
        adapter.showLoading(false);
        streamLists.clear();
        adapter.notifyDataSetChanged();
        refreshLiveFeed(true);
    }

    @Override
    public void onDestroy() {
        feedRefreshHandler.removeCallbacks(feedRefreshRunnable);
        super.onDestroy();
    }

    @Override
    public void onClick(View view) {
        /*switch (view.getId()) {

        }*/
    }

    private void openLetsGoLive() {
       /* if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).openGoLiveScreen();
        }*/
        Intent i = new Intent(getActivity(), ReadyLiveAgreeActivity.class);
        startActivity(i);
    }

    private void openStream(StreamDetails stream, int position) {
        if (stream == null || getActivity() == null) {
            return;
        }
        AppUtils.normalizeStreamDetails(stream);
        if (Constants.TAG_LIVE.equals(stream.type)) {
            appUtils.pauseExternalAudio();
            selectedPosition = (long) position;

            String streamName = !TextUtils.isEmpty(stream.getName())
                    ? stream.getName()
                    : stream.getStreamName();
            String hostName = !TextUtils.isEmpty(stream.getPostedBy())
                    ? stream.getPostedBy()
                    : stream.getPublisherName();

            Intent i = new Intent(getActivity(), ViewerPkLiveStreamingActivity.class);
            i.putExtra("host", false);
            i.putExtra("liveID", streamName);
            i.putExtra("stream_name", streamName);
            i.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
            i.putExtra("hostId", stream.getPublisherId());
            i.putExtra("hostName", hostName);
            i.putExtra("publisher_name", hostName);
            i.putExtra("hostImage", stream.getPublisherImage());
            i.putExtra("title", stream.getTitle());
            i.putExtra(StreamConstants.TAG_TITLE, stream.getTitle());
            i.putExtra("type", !TextUtils.isEmpty(stream.getStreamType())
                    ? stream.getStreamType()
                    : stream.type);
            i.putExtra("invite_link", stream.getInviteLink());
            i.putExtra(StreamConstants.TAG_INVITE_LINK, stream.getInviteLink());
            i.putExtra("follow_sts", stream.getFollow());
            i.putExtra("from", "viewer");
            i.putExtra(Constants.TAG_FROM, Constants.TAG_RECENT);
            i.putExtra(StreamConstants.TAG_STREAM_DATA, stream);
            startActivity(i);
        } else {
            appUtils.pauseExternalAudio();
            Intent intent = new Intent(getActivity(), PlayerActivity.class);
            selectedPosition = (long) position;
            intent.putExtra(StreamConstants.TAG_STREAM_DATA, stream);
            intent.putExtra(Constants.TAG_FROM, Constants.TAG_RECENT);
            startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
        }
    }

    //Old code
   /* private void openStream(StreamDetails stream, int position) {
        if (stream == null || getActivity() == null) {
            return;
        }
        AppUtils.normalizeStreamDetails(stream);
        if (Constants.TAG_LIVE.equals(stream.type)) {
            appUtils.pauseExternalAudio();
            selectedPosition = (long) position;
            Intent i = new Intent(getActivity(), SubscribeActivity.class);
            Bundle arguments = new Bundle();
            arguments.putSerializable(StreamConstants.TAG_STREAM_DATA, stream);
            i.putExtra(Constants.TAG_FROM, Constants.TAG_SUBSCRIBE);
            i.putExtras(arguments);
            startActivityForResult(i, StreamConstants.LIVE_STATUS_UPDATE_CODE);
        } else {
            appUtils.pauseExternalAudio();
            Intent intent = new Intent(getActivity(), PlayerActivity.class);
            selectedPosition = (long) position;
            intent.putExtra(StreamConstants.TAG_STREAM_DATA, stream);
            intent.putExtra(Constants.TAG_FROM, Constants.TAG_RECENT);
            startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
        }
    }*/

    public class LiveStreamAdapter extends RecyclerView.Adapter {

        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        List<StreamDetails> streamLists = new ArrayList<>();
        private boolean showLoading = false;
        Context context;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();

        public LiveStreamAdapter(Context context, List<StreamDetails> streamLists) {
            this.streamLists = streamLists;
            this.context = context;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_livza, parent, false);
                return new MyViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livza_progress, parent, false);
                return new LoadingViewHolder(view);
            }
            return null;
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, final int position) {
            if (viewHolder instanceof MyViewHolder) {
                final StreamDetails stream = streamLists.get(position);
                MyViewHolder holder = (MyViewHolder) viewHolder;
                bindLivzaCard(holder, stream, position);

                holder.parentLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        openStream(stream, position);
                    }
                });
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
            int itemCount = streamLists.size();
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

        private void bindLivzaCard(MyViewHolder holder, StreamDetails stream, int position) {
            String displayName = !TextUtils.isEmpty(stream.getPostedBy())
                    ? stream.getPostedBy()
                    : stream.getPublisherName();
            if (TextUtils.isEmpty(displayName)) {
                displayName = stream.getTitle();
            }
          //  holder.txtTitle.setText(displayName);
            holder.txtTitle.setText(stream.title);
            holder.txtUserName.setText(stream.postedBy);
            Log.d(TAG, "bindLivzaCardddd: "+stream.postedBy);

           /* String subtitle = stream.getTitle();
            if (!TextUtils.isEmpty(subtitle) && !subtitle.equalsIgnoreCase(displayName)) {
                holder.txtUserName.setVisibility(View.VISIBLE);
              //  holder.txtUserName.setText(subtitle);
                holder.txtUserName.setText(displayName);
            } else {
                holder.txtUserName.setVisibility(View.GONE);
            }*/

            Glide.with(context).load(stream.getPublisherImage())
                    .apply(new RequestOptions().error(ContextCompat.getDrawable(context, R.drawable.avatar))
                            .placeholder(ContextCompat.getDrawable(context, R.drawable.avatar)).centerCrop())
                    .into(holder.imageThumbnail);

            holder.txtViewCount.setText(formatWatchCount(stream.getWatchCount()));
            holder.txtDuration.setVisibility(View.GONE);
            holder.txtLive.setVisibility(View.VISIBLE);

            boolean isLive = Constants.TAG_LIVE.equals(stream.type);
            if (isLive) {
                if (isVsStream(stream)) {
                    holder.txtLive.setText(context.getString(R.string.livza_vs));
                    holder.txtLive.setBackgroundResource(R.drawable.bg_livza_vs_bar);
                } else {
                    holder.txtLive.setText(context.getString(R.string.livza_date));
                    holder.txtLive.setBackgroundResource(R.drawable.bg_livza_date_bar);
                }
              //  holder.imgMedal.setVisibility(View.VISIBLE);
            //    holder.starLay.setVisibility(View.VISIBLE);
              //  holder.txtVip.setVisibility(shouldShowVip(stream, position) ? View.VISIBLE : View.GONE);
            } else {
                String duration = stream.getPlayBackDuration();
                holder.txtLive.setText(!TextUtils.isEmpty(duration)
                        ? duration
                        : context.getString(R.string.livza_date));
                holder.txtLive.setBackgroundResource(R.drawable.bg_livza_date_bar);
             //   holder.imgMedal.setVisibility(View.GONE);
             //   holder.starLay.setVisibility(View.GONE);
             //   holder.txtVip.setVisibility(View.GONE);
            }
        }

        private boolean isVsStream(StreamDetails stream) {
            String combined = ((stream.getMode() != null ? stream.getMode() : "") + " "
                    + (stream.getTitle() != null ? stream.getTitle() : "") + " "
                    + (stream.getStreamType() != null ? stream.getStreamType() : "")).toLowerCase(Locale.US);
            return combined.contains("pk") || combined.contains("vs") || combined.contains("battle");
        }

        private boolean shouldShowVip(StreamDetails stream, int position) {
            try {
                long count = Long.parseLong(String.valueOf(stream.getWatchCount()).replaceAll("[^0-9]", ""));
                if (count >= 100) {
                    return true;
                }
            } catch (Exception ignored) {
            }
            return position % 3 == 0;
        }

        private String formatWatchCount(String count) {
            if (TextUtils.isEmpty(count)) {
                return "0";
            }
            try {
                long n = Long.parseLong(count.replaceAll("[^0-9]", ""));
                if (n >= 1000000) {
                    return String.format(Locale.US, "%.1fM", n / 1000000f).replace(".0M", "M");
                }
                if (n >= 1000) {
                    return String.format(Locale.US, "%.1fK", n / 1000f).replace(".0K", "K");
                }
                return String.valueOf(n);
            } catch (Exception e) {
                return count;
            }
        }

        public class LoadingViewHolder extends RecyclerView.ViewHolder {
            AVLoadingIndicatorView progress;
            FrameLayout progressLay;

            public LoadingViewHolder(View view) {
                super(view);
                progress = view.findViewById(R.id.progress);
                progressLay = view.findViewById(R.id.progressLay);
            }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            ImageView imageThumbnail, iconView, imgMedal;
            TextView txtViewCount, txtDuration, txtTitle, txtUserName, txtLive, txtVip;
            RelativeLayout parentLay;
            View starLay;

            public MyViewHolder(View view) {
                super(view);
                imageThumbnail = view.findViewById(R.id.imageThumbnail);
                iconView = view.findViewById(R.id.iconView);
                txtViewCount = view.findViewById(R.id.txtViewCount);
                txtDuration = view.findViewById(R.id.txtDuration);
                txtTitle = view.findViewById(R.id.txtTitle);
                txtUserName = view.findViewById(R.id.txtUserName);
                txtLive = view.findViewById(R.id.txtLive);
                parentLay = view.findViewById(R.id.parentLay);
                imgMedal = view.findViewById(R.id.imgMedal);
                starLay = view.findViewById(R.id.starLay);
                txtVip = view.findViewById(R.id.txtVip);
            }

        }
    }
}
