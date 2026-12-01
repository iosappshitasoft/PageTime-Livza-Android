package com.app.pagetime.pagetime;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.avloading.AVLoadingIndicatorView;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.HashTagRequest;
import com.app.pagetime.model.HashTagResponse;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HashTagActivity extends BaseFragmentActivity {

    private static final String TAG = HashTagActivity.class.getSimpleName();
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.edtSearch)
    AppCompatEditText edtSearch;
    @BindView(R.id.btnClear)
    ImageView btnClear;
    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout mSwipeRefreshLayout;
    @BindView(R.id.nullImage)
    ImageView nullImage;
    @BindView(R.id.nullText)
    AppCompatTextView nullText;
    @BindView(R.id.nullLay)
    RelativeLayout nullLay;


    private ApiInterface apiInterface;
    private HashTagAdapter itemAdapter;
    private int currentPage = 0, visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold;
    private boolean isLoading = true;
    private String from;
    private ArrayList<HashTagResponse.Result> hashTagList = new ArrayList<>();
    private ArrayList<String> tempHashTagList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hashtag);
        ButterKnife.bind(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        from = getIntent().getStringExtra(Constants.TAG_FROM);
        tempHashTagList = getIntent().getStringArrayListExtra(Constants.TAG_INTENT_DATA);
        initView();
    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);
        if (LocaleManager.isRTL()) {
            btnBack.setScaleX(-1);
        } else {
            btnBack.setScaleX(1);
        }
        nullImage.setImageResource(R.drawable.no_video);
        mSwipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(this, R.color.colorPrimary));
        recyclerView.setHasFixedSize(true);
        visibleThreshold = Constants.MAX_LIMIT;
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(linearLayoutManager);

        itemAdapter = new HashTagAdapter(this, hashTagList);
        recyclerView.setAdapter(itemAdapter);
        recyclerView.setHasFixedSize(true);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                btnClear.setVisibility(editable.length() == 0 ? View.GONE : View.VISIBLE);
            }
        });

        edtSearch.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                    AppUtils.hideKeyboard(HashTagActivity.this);
                    getHashTag(currentPage = 0);
                }
                return false;
            }
        });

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
            request.setSearchKey(edtSearch.getText() != null ? "" + edtSearch.getText() : "");

            Call<HashTagResponse> call3 = apiInterface.getHashTags(request);
            call3.enqueue(new Callback<HashTagResponse>() {
                @Override
                public void onResponse(Call<HashTagResponse> call, Response<HashTagResponse> response) {

                    if(response.body().getStatus().equals("deleted")){
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(HashTagActivity.this).clearDB();
                        AppWebSocket.getInstance(HashTagActivity.this).disconnect();
                        Intent logout = new Intent(HashTagActivity.this, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        finish();
                        Toast.makeText(HashTagActivity.this, "This Account is deleted", Toast.LENGTH_SHORT).show();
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

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
    }

    @OnClick({R.id.btnBack, R.id.btnClear, R.id.btnSave})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnBack:
                onBackPressed();
                break;
            case R.id.btnClear:
                edtSearch.setText("");
                swipeRefresh(true);
                break;
            case R.id.btnSave: {
                Intent intent = new Intent();
                intent.putStringArrayListExtra(Constants.TAG_INTENT_DATA, tempHashTagList);
                setResult(Activity.RESULT_OK, intent);
                finish();
            }
            break;
        }
    }

    public class HashTagAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        ArrayList<HashTagResponse.Result> hashTagList = new ArrayList<>();
        private boolean showLoading = false;
        Context context;

        public HashTagAdapter(Context context, ArrayList<HashTagResponse.Result> hashTagList) {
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
                viewHolder.btnSelect.setChecked(tempHashTagList.contains(tempMap.getName()));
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
            int itemCount = hashTagList.size();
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
            CheckBox btnSelect;
            RelativeLayout itemLay;

            public MyViewHolder(View view) {
                super(view);
                hashtagImage = view.findViewById(R.id.hashtagImage);
                txtHashTagName = view.findViewById(R.id.txtHashTagName);
                txtHasTagCount = view.findViewById(R.id.txtHasTagCount);
                itemLay = view.findViewById(R.id.itemLay);
                btnSelect = view.findViewById(R.id.btnSelect);
                txtHasTagCount.setVisibility(View.GONE);
                btnSelect.setVisibility(View.VISIBLE);
                itemLay.setOnClickListener(this);
            }

            @Override
            public void onClick(View v) {
                if (v.getId() == R.id.itemLay) {
                    AppUtils.hideKeyboard(HashTagActivity.this);
                    if (tempHashTagList.contains(hashTagList.get(getAdapterPosition()).getName())) {
                        tempHashTagList.remove(hashTagList.get(getAdapterPosition()).getName());
                    } else {
                        tempHashTagList.add(hashTagList.get(getAdapterPosition()).getName());
                    }
                    itemAdapter.notifyItemChanged(getAdapterPosition());
                }
            }
        }
    }
}
