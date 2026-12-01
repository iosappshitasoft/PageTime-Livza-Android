package com.app.pagetime.pagetime.search;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.avloading.AVLoadingIndicatorView;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.antmedia.PlayerActivity;
import com.app.pagetime.pagetime.antmedia.SubscribeActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.LiveStreamRequest;
import com.app.pagetime.model.LiveStreamResponse;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by hitasoft on 26/2/18.
 */

public class SearchBroadcast extends Fragment implements Observer {

    private static final String TAG = SearchBroadcast.class.getSimpleName();
    private ApiInterface apiInterface;
    private RecyclerView recyclerView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    private ArrayList<StreamDetails> broadcastLists = new ArrayList<>();
    private SwipeRefreshLayout mSwipeRefreshLayout = null;
    private RecyclerViewAdapter itemAdapter;
    private LinearLayoutManager itemManager;
    private Display display;
    int itemWidth, itemHeight;
    private int currentPage = 0, visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold;
    private boolean isLoading = true;
    private Long selectedPosition;
    AppUtils appUtils;

    public SearchBroadcast() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_users, container, false);
        appUtils = new AppUtils(getActivity());
        initView(view);
        return view;
    }

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);
        recyclerView.setHasFixedSize(true);
        display = getActivity().getWindowManager().getDefaultDisplay();
        mSwipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(getActivity(), R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);

        itemWidth = (displayMetrics.widthPixels * 50 / 100) - AppUtils.dpToPx(getActivity(), 1);
        itemHeight = displayMetrics.widthPixels * 60 / 100;
        itemManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(itemManager);

        itemAdapter = new RecyclerViewAdapter(getActivity(), broadcastLists);
        recyclerView.setAdapter(itemAdapter);

        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh(true);
            }
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                visibleItemCount = recyclerView.getChildCount();
                totalItemCount = itemManager.getItemCount();
                firstVisibleItem = itemManager.findFirstVisibleItemPosition();

                if (dy > 0) {//check for scroll down
                    if (isLoading) {
                        Log.i(TAG, "onScrolled: " + totalItemCount + ", " + previousTotal);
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
                        getLive(currentPage);
                    }
                }
            }
        });

        broadcastLists.clear();
        swipeRefresh(true);
    }

    @Override
    public void update(Observable observable, Object o) {
        broadcastLists.clear();
        swipeRefresh(true);
    }

    public void getLive(final int offset) {
        if (NetworkReceiver.isConnected()) {
            if (!mSwipeRefreshLayout.isRefreshing()) {
                itemAdapter.showLoading(true);
            }
            LiveStreamRequest request = new LiveStreamRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());
            request.setSortBy(Constants.TAG_RECENT);
            request.setType(Constants.TAG_LIVE);
            request.setLimit("" + Constants.MAX_LIMIT);
            request.setOffset("" + (Constants.MAX_LIMIT * offset));
            request.setFilterApplied("" + false);
            if (!TextUtils.isEmpty(SearchActivity.searchQuery)) {
                request.setSearchKey(SearchActivity.searchQuery);
            }

            Call<LiveStreamResponse> call3 = apiInterface.getCurrentStreams(request);
            call3.enqueue(new Callback<LiveStreamResponse>() {
                @Override
                public void onResponse(Call<LiveStreamResponse> call, Response<LiveStreamResponse> response) {

                    if(response.body().getStatus().equals("deleted")){
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(getContext()).clearDB();
                        AppWebSocket.getInstance(getContext()).disconnect();
                        Intent logout = new Intent(getContext(), LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        Toast.makeText(getActivity(), "This Account is deleted", Toast.LENGTH_SHORT).show();
                    }
                    try {
                        if (mSwipeRefreshLayout.isRefreshing() || offset == 0) {
                            broadcastLists.clear();
                        }
                        if (response.isSuccessful()) {
                            LiveStreamResponse data = response.body();
                            if (data.status.equals("true")) {
                                nullLay.setVisibility(View.GONE);
                                broadcastLists.addAll(data.result);
                            }
                            if (broadcastLists.size() == 0) {
                                nullImage.setImageResource(R.drawable.no_video);
                                nullText.setText(getString(R.string.no_videos));
                                nullLay.setVisibility(View.VISIBLE);
                            }
                        }

                        if (mSwipeRefreshLayout.isRefreshing()) {
                            swipeRefresh(false);
                            isLoading = true;
                        }
                        itemAdapter.showLoading(false);
                        itemAdapter.notifyDataSetChanged();

                    } catch (Exception e) {
                        broadcastLists.clear();
                        itemAdapter.notifyDataSetChanged();
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<LiveStreamResponse> call, Throwable t) {
                    if (currentPage != 0)
                        currentPage--;

                    if (!mSwipeRefreshLayout.isRefreshing()) {
                        itemAdapter.showLoading(false);
                    } else {
                        if (broadcastLists.size() == 0) {
                            nullText.setVisibility(View.VISIBLE);
                            nullText.setText(getString(R.string.something_went_wrong));
                        }
                        swipeRefresh(false);
                    }
                    call.cancel();
                }
            });
        }
    }

    private void swipeRefresh(final boolean refresh) {
        mSwipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            previousTotal = 0;
            currentPage = 0;
            totalItemCount = 0;
            visibleItemCount = 0;
            firstVisibleItem = 0;
            getLive(currentPage);
        }
    }

    public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        List<StreamDetails> broadcastLists;
        private boolean showLoading = false;
        Context context;

        public RecyclerViewAdapter(Context context, List<StreamDetails> broadcastLists) {
            this.broadcastLists = broadcastLists;
            this.context = context;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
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
                MyViewHolder holder = (MyViewHolder) viewHolder;
                final StreamDetails broadCast = broadcastLists.get(position);
                holder.txtTitle.setText(broadCast.title);
                Glide.with(context).load(broadCast.getPublisherImage())
                        .apply(new RequestOptions()
                                .placeholder(ContextCompat.getDrawable(context,R.drawable.avatar))
                                .error(ContextCompat.getDrawable(context,R.drawable.avatar)))
                        .into(holder.iconThumb);
/*
                Glide.with(context).load(broadCast.getPublisherImage())
                        .apply(new RequestOptions().error(R.drawable.avatar).placeholder(R.drawable.avatar).centerCrop())
                        .into(holder.iconThumb);
*/
                holder.txtUploadTime.setText(AppUtils.getRecentDate(context, AppUtils.getTimeFromUTC(context, broadCast.getStreamedOn())));
                if (LocaleManager.isRTL()) {
                    holder.liveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg_rtl));
                    holder.liveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg_rtl));
                } else {
                    holder.liveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg));
                    holder.liveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg));
                }

                if (broadCast.type.equals(Constants.TAG_LIVE)) {
                    holder.txtUserName.setVisibility(View.GONE);
                    holder.liveStatusLay.setVisibility(View.VISIBLE);
                    holder.txtLiveCount.setText(broadCast.getWatchCount());
                } else {
                    holder.liveStatusLay.setVisibility(View.GONE);
                    holder.txtUserName.setVisibility(View.VISIBLE);
                    holder.txtUserName.setText(broadCast.getPostedBy());
                }

                holder.parentLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (broadCast.type.equals("live")) {
                            appUtils.pauseExternalAudio();
                            selectedPosition = (long) position;
                            Bundle arguments = new Bundle();
                            arguments.putSerializable(StreamConstants.TAG_STREAM_DATA, broadCast);
                            Intent i = new Intent(getActivity(), SubscribeActivity.class);
                            i.putExtras(arguments);
                            i.putExtra(Constants.TAG_FROM, Constants.TAG_SUBSCRIBE);
                            i.putExtras(arguments);
                            startActivityForResult(i, StreamConstants.LIVE_STATUS_UPDATE_CODE);
                        } else {
                            selectedPosition = (long) position;
                            appUtils.pauseExternalAudio();
                            Intent intent = new Intent(getActivity(), PlayerActivity.class);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_SEARCH);
                            intent.putExtra(StreamConstants.TAG_STREAM_DATA, broadCast);
                            startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
                        }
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
            int itemCount = broadcastLists.size();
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

        public class LoadingViewHolder extends RecyclerView.ViewHolder {
            AVLoadingIndicatorView progressBar;
            FrameLayout progressLay;

            public LoadingViewHolder(View view) {
                super(view);
                progressBar = view.findViewById(R.id.progress);
                progressLay = view.findViewById(R.id.progressLay);
            }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.liveStatusLay)
            RelativeLayout liveStatusLay;
            @BindView(R.id.liveCountLay)
            RelativeLayout liveCountLay;
            @BindView(R.id.liveTxtLay)
            FrameLayout liveTxtLay;
            @BindView(R.id.iconThumb)
            ImageView iconThumb;
            @BindView(R.id.txtLiveCount)
            TextView txtLiveCount;
            @BindView(R.id.txtTitle)
            TextView txtTitle;
            @BindView(R.id.txtUploadTime)
            TextView txtUploadTime;
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.parentLay)
            RelativeLayout parentLay;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == StreamConstants.DELETE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            if (selectedPosition != null) {
                broadcastLists.remove(selectedPosition.intValue());
                itemAdapter.notifyItemRemoved(selectedPosition.intValue());
                itemAdapter.notifyItemRangeChanged(selectedPosition.intValue(), (itemAdapter.getItemCount() - selectedPosition.intValue()));
                selectedPosition = null;
            }
        } else if (requestCode == StreamConstants.LIVE_STATUS_UPDATE_CODE && resultCode == Activity.RESULT_OK) {
            if (selectedPosition != null) {
                if (broadcastLists != null && broadcastLists.size() > 0) {
                    broadcastLists.get(selectedPosition.intValue()).setType(Constants.TAG_RECORDED);
                    itemAdapter.notifyItemChanged(selectedPosition.intValue());
                    selectedPosition = null;
                }
            }
        }
    }
}
