package com.app.pagetime.pagetime.search;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.app.pagetime.pagetime.profile.MyProfileActivity;
import com.app.pagetime.pagetime.profile.OthersProfileActivity;
import com.app.pagetime.model.LiveStreamRequest;
import com.app.pagetime.model.UserList;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by hitasoft on 26/2/18.
 */

public class SearchPeople extends Fragment implements Observer {

    private static final String TAG = SearchPeople.class.getSimpleName();
    private ApiInterface apiInterface;
    private RecyclerView recyclerView;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    private ArrayList<UserList.result> usersList = new ArrayList<>();
    private SwipeRefreshLayout mSwipeRefreshLayout = null;
    private RecyclerViewAdapter itemAdapter;
    private int currentPage = 0, visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold;
    private boolean isLoading = true;

    public SearchPeople() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_users, container, false);
        initView(view);
        return view;
    }

    private void initView(View rootView) {
        nullLay = rootView.findViewById(R.id.nullLay);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        mSwipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);
        nullImage = rootView.findViewById(R.id.nullImage);
        nullText = rootView.findViewById(R.id.nullText);

        nullImage.setImageResource(R.drawable.no_users);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        recyclerView.setHasFixedSize(true);
        mSwipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(getActivity(), R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(linearLayoutManager);

        itemAdapter = new RecyclerViewAdapter(getActivity(), usersList);
        recyclerView.setAdapter(itemAdapter);
        recyclerView.setHasFixedSize(true);

        usersList.clear();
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
                        getUsers(currentPage);
                    }
                }
            }
        });
    }

    @Override
    public void update(Observable observable, Object o) {
        usersList.clear();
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
            getUsers(currentPage);
        }
    }

    public void getUsers(final int offset) {
        if (NetworkReceiver.isConnected()) {
            if (!mSwipeRefreshLayout.isRefreshing()) {
                itemAdapter.showLoading(true);
            }

            LiveStreamRequest request = new LiveStreamRequest();
            request.setUserId(GetSet.getUserId());
            request.setOffset("" + (Constants.MAX_LIMIT * offset));
            request.setLimit("" + Constants.MAX_LIMIT);
            if (SearchActivity.searchQuery != null && !TextUtils.isEmpty(SearchActivity.searchQuery)) {
                request.setSearchKey(SearchActivity.searchQuery);
            }

            Call<UserList> call3 = apiInterface.getUsers(request);
            call3.enqueue(new Callback<UserList>() {
                @Override
                public void onResponse(Call<UserList> call, Response<UserList> response) {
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
                            usersList.clear();
                        }
                        if (response.isSuccessful()) {
                            UserList data = response.body();
                            if (data.status.equals("true")) {
                                nullLay.setVisibility(View.GONE);
                                usersList.addAll(data.result);
                            }

                            if (usersList.size() == 0) {
                                nullText.setText(R.string.no_people);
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
                        usersList.clear();
                        recyclerView.stopScroll();
                        itemAdapter.notifyDataSetChanged();
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<UserList> call, Throwable t) {
                    if (currentPage != 0)
                        currentPage--;

                    if (!mSwipeRefreshLayout.isRefreshing()) {
                        itemAdapter.showLoading(false);
                    } else {
                        if (usersList.size() == 0) {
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
        ArrayList<UserList.result> peopleLists;
        private boolean showLoading = false;
        Context context;

        public RecyclerViewAdapter(Context context, ArrayList<UserList.result> peopleLists) {
            this.peopleLists = peopleLists;
            this.context = context;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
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
                final UserList.result tempMap = peopleLists.get(position);
                MyViewHolder viewHolder = (MyViewHolder) holder;
                viewHolder.fullName.setText(tempMap.getName());
                viewHolder.userName.setText(tempMap.getFollowers() + " " + getString(R.string.followers) + " | " + tempMap.getFollowings() + " " + getString(R.string.followings));
                String image = tempMap.getUserImage();
                if (image != null && !image.equals("")) {
                    Glide.with(context).load(image)
                            .thumbnail(0.5f)
                            .apply(RequestOptions.circleCropTransform())
                            .transition(new DrawableTransitionOptions().crossFade())
                            .placeholder(ContextCompat.getDrawable(context,R.drawable.avatar))
                            .error(ContextCompat.getDrawable(context,R.drawable.avatar))
                            .into(viewHolder.userImage);
/*
                    Glide.with(context).load(image)
                            .thumbnail(0.5f)
                            .apply(RequestOptions.circleCropTransform())
                            .transition(new DrawableTransitionOptions().crossFade())
                            .placeholder(R.drawable.avatar)
                            .error(R.drawable.avatar)
                            .into(viewHolder.userImage);
*/
                }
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
            int itemCount = usersList.size();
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

            ImageView userImage;
            TextView fullName, userName;
            RelativeLayout mainLay;

            public MyViewHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                fullName = view.findViewById(R.id.txtFullName);
                userName = view.findViewById(R.id.txtUserName);
                mainLay = view.findViewById(R.id.mainLay);
                mainLay.setOnClickListener(this);
            }

            @Override
            public void onClick(View v) {
                switch (v.getId()) {
                    case R.id.mainLay:
                        AppUtils.hideKeyboard(getActivity());
                        if (peopleLists.get(getAdapterPosition()).userId.equals(GetSet.getUserId())) {
                            Intent profile = new Intent(getActivity(), MyProfileActivity.class);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            profile.putExtra(Constants.TAG_PARTNER_ID, peopleLists.get(getAdapterPosition()).userId);
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_SEARCH);
                            startActivity(profile);
                        } else {
                            Intent profile = new Intent(getActivity(), OthersProfileActivity.class);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            profile.putExtra(Constants.TAG_PARTNER_ID, peopleLists.get(getAdapterPosition()).userId);
                            profile.putExtra(Constants.TAG_PARTNER_NAME, peopleLists.get(getAdapterPosition()).name);
                            profile.putExtra(Constants.TAG_PARTNER_IMAGE, peopleLists.get(getAdapterPosition()).userImage);
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_SEARCH);
                            startActivity(profile);
                        }
                        break;
                }
            }
        }
    }
}


