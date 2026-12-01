package com.app.pagetime.pagetime.search;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.avloading.AVLoadingIndicatorView;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.StreamsListActivity;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.HashTagRequest;
import com.app.pagetime.model.HashTagResponse;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;

import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by hitasoft on 26/2/18.
 */

public class SearchHashTag extends Fragment implements Observer {

    private static final String TAG = SearchHashTag.class.getSimpleName();
    private ApiInterface apiInterface;
    private RecyclerView recyclerView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    private ArrayList<HashTagResponse.Result> hashTagList = new ArrayList<>();
    private SwipeRefreshLayout mSwipeRefreshLayout = null;
    private RecyclerViewAdapter itemAdapter;
    private int currentPage = 0, visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold;
    private boolean isLoading = true;

    public SearchHashTag() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_hashtag, container, false);
        initView(view);
        return view;
    }

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        nullImage.setImageResource(R.drawable.no_users);
        mSwipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(getActivity(), R.color.colorPrimary));
        recyclerView.setHasFixedSize(true);
        visibleThreshold = Constants.MAX_LIMIT;

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(linearLayoutManager);

        itemAdapter = new RecyclerViewAdapter(getActivity(), hashTagList);
        recyclerView.setAdapter(itemAdapter);
        recyclerView.setHasFixedSize(true);

        hashTagList.clear();
        swipeRefresh(true);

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
                totalItemCount = linearLayoutManager.getItemCount();
                firstVisibleItem = linearLayoutManager.findFirstVisibleItemPosition();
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
                        getHashTag(currentPage);
                    }
                }
            }
        });
    }

    @Override
    public void update(Observable observable, Object o) {
        hashTagList.clear();
        swipeRefresh(true);
    }

    private void swipeRefresh(final boolean refresh) {
        mSwipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            previousTotal = 0;
            currentPage = 0;
            totalItemCount = 0;
            visibleItemCount = 0;
            firstVisibleItem = 0;
            getHashTag(currentPage);
        }
    }

    public void getHashTag(final int offset) {
        if (NetworkReceiver.isConnected()) {
            if (!mSwipeRefreshLayout.isRefreshing()) {
                itemAdapter.showLoading(true);
            }

            HashTagRequest request = new HashTagRequest();
            request.setUserId(GetSet.getUserId());
            request.setOffset(Constants.MAX_LIMIT * offset);
            request.setLimit(Constants.MAX_LIMIT);
            request.setSearchKey(SearchActivity.searchQuery != null ? SearchActivity.searchQuery : "");

            Call<HashTagResponse> call3 = apiInterface.getHashTags(request);
            call3.enqueue(new Callback<HashTagResponse>() {
                @Override
                public void onResponse(Call<HashTagResponse> call, Response<HashTagResponse> response) {
                    if(response.body().getStatus().equals("deleted")){
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(getContext()).clearDB();
                        AppWebSocket.getInstance(getContext()).disconnect();
                        Intent logout = new Intent(getContext(), LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        Toast.makeText(getContext(), "This Account is deleted", Toast.LENGTH_SHORT).show();
                    }
                    try {
                        if (mSwipeRefreshLayout.isRefreshing() || offset == 0) {
                            hashTagList.clear();
                        }
                        if (response.isSuccessful()) {
                            HashTagResponse data = response.body();
                            if (data.getStatus().equals("true")) {
                                nullLay.setVisibility(View.GONE);
                                hashTagList.addAll(data.getResult());
                            }

                            if (hashTagList.size() == 0) {
                                nullText.setText(R.string.no_hashtags);
                                nullLay.setVisibility(View.VISIBLE);
                            }

                            if (mSwipeRefreshLayout.isRefreshing()) {
                                itemAdapter.showLoading(false);
                                swipeRefresh(false);
                                itemAdapter.notifyDataSetChanged();
                                isLoading = true;
                            } else {
                                itemAdapter.showLoading(false);
                                itemAdapter.notifyDataSetChanged();
                            }
                        }
                    } catch (Exception e) {
                        hashTagList.clear();
                        recyclerView.stopScroll();
                        itemAdapter.notifyDataSetChanged();
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<HashTagResponse> call, Throwable t) {
                    if (currentPage != 0)
                        currentPage--;

                    if (!mSwipeRefreshLayout.isRefreshing()) {
                        itemAdapter.showLoading(false);
                    } else {
                        if (hashTagList.size() == 0) {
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

    public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        ArrayList<HashTagResponse.Result> hashTagList = new ArrayList<>();
        private boolean showLoading = false;
        Context context;

        public RecyclerViewAdapter(Context context, ArrayList<HashTagResponse.Result> hashTagList) {
            this.hashTagList = hashTagList;
            this.context = context;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hashtag, parent, false);
                return new MyViewHolder(view);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livza_progress, parent, false);
                return new LoadingViewHolder(view);
            }
            return null;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                final HashTagResponse.Result tempMap = hashTagList.get(position);
                MyViewHolder viewHolder = (MyViewHolder) holder;
                viewHolder.txtHashTagName.setText(tempMap.getName());
                viewHolder.txtHasTagCount.setText(tempMap.getCount() + " " + context.getString(R.string.views));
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
            int itemCount = SearchHashTag.this.hashTagList.size();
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
            public AVLoadingIndicatorView progressBar;
            FrameLayout progressLay;

            public LoadingViewHolder(View view) {
                super(view);
                progressBar = view.findViewById(R.id.progress);
                progressLay = view.findViewById(R.id.progressLay);
            }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

            ImageView hashtagImage;
            TextView txtHashTagName, txtHasTagCount;
            RelativeLayout itemLay;

            public MyViewHolder(View view) {
                super(view);
                hashtagImage = view.findViewById(R.id.hashtagImage);
                txtHashTagName = view.findViewById(R.id.txtHashTagName);
                txtHasTagCount = view.findViewById(R.id.txtHasTagCount);
                itemLay = view.findViewById(R.id.itemLay);
                itemLay.setOnClickListener(this);
            }

            @Override
            public void onClick(View v) {
                switch (v.getId()) {
                    case R.id.itemLay:
                        AppUtils.hideKeyboard(getActivity());
                        Intent intent = new Intent(context, StreamsListActivity.class);
                        intent.putExtra(Constants.TAG_TITLE, hashTagList.get(getAdapterPosition()).getName());
                        intent.putExtra(Constants.TAG_COUNT, hashTagList.get(getAdapterPosition()).getCount());
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_HASHTAG);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        startActivity(intent);
                        break;
                }
            }
        }
    }
}


