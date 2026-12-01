package com.app.pagetime.pagetime.search;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.pagetime.R;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.pagetime.BaseFragmentActivity;
import com.app.pagetime.pagetime.StreamsListActivity;
import com.app.pagetime.model.CountryResponse;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AllCountriesActivity extends BaseFragmentActivity {

    private static final String TAG = AllCountriesActivity.class.getSimpleName();
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtTitle)
    AppCompatTextView txtTitle;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    @BindView(R.id.countryView)
    RecyclerView countryView;
    private ApiInterface apiInterface;
    private List<GradientDrawable> countryBgList = new ArrayList<>();
    private List<CountryResponse.Result> countryList = new ArrayList<>();
    private CountryAdapter countryAdapter;
    private GridLayoutManager mLayoutManager;
    private AppUtils appUtils;
    private int bgListIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_countries);
        ButterKnife.bind(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(this);
        countryBgList = appUtils.getCountryBGList();
        initView();
    }

    private void initView() {
        btnBack.setScaleX(LocaleManager.isRTL() ? -1 : 1);
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);
        txtTitle.setText(getString(R.string.popular_countries));
        txtTitle.setVisibility(View.VISIBLE);

        countryAdapter = new CountryAdapter(this, countryList);
        mLayoutManager = new GridLayoutManager(getApplicationContext(), 3);
        countryView.setLayoutManager(mLayoutManager);
        countryView.setAdapter(countryAdapter);
        countryAdapter.notifyDataSetChanged();
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getPopularCountries();
            }
        });
        getPopularCountries();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
    }

    private void getPopularCountries() {
        Call<CountryResponse> call = apiInterface.getPopularCountries("all");
        call.enqueue(new Callback<CountryResponse>() {
            @Override
            public void onResponse(Call<CountryResponse> call, Response<CountryResponse> response) {
                if (response.isSuccessful()) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        countryList.clear();
                        countryList.addAll(response.body().getResult());
                        countryAdapter.notifyDataSetChanged();
                    }
                }
                if (swipeRefreshLayout.isRefreshing()) swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onFailure(Call<CountryResponse> call, Throwable t) {
                call.cancel();
            }
        });
    }

    @OnClick(R.id.btnBack)
    public void onViewClicked() {
        onBackPressed();
    }

    public class CountryAdapter extends RecyclerView.Adapter<CountryAdapter.MyViewHolder> {

        private Context mContext;
        private List<CountryResponse.Result> countryList = new ArrayList<>();
        private AppUtils appUtils;

        public CountryAdapter(Context context, List<CountryResponse.Result> countryList) {
            this.mContext = context;
            this.countryList = countryList;
            appUtils = new AppUtils(context);
        }

        @NonNull
        @Override
        public CountryAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(mContext)
                    .inflate(R.layout.item_country, parent, false);
            MyViewHolder viewHolder = new MyViewHolder(itemView);
            return viewHolder;
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
            CountryResponse.Result item = countryList.get(position);
            if (position > (countryBgList.size() - 1)) {
                bgListIndex = position % countryBgList.size();
            } else {
                bgListIndex = position;
            }
            holder.itemLay.setBackground(countryBgList.get(bgListIndex));
            holder.txtCountry.setText(item.getName());
            holder.txtCountry.setMaxLines(2);
            holder.txtCountry.setEllipsize(TextUtils.TruncateAt.END);
        }

        @Override
        public int getItemCount() {
            return countryList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtCountry)
            TextView txtCountry;
            @BindView(R.id.itemLay)
            ConstraintLayout itemLay;

            public MyViewHolder(@NonNull View itemView) {
                super(itemView);
                ButterKnife.bind(this, itemView);
                ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT);
                params.height = AppUtils.dpToPx(mContext, 90);
                params.leftMargin = AppUtils.dpToPx(mContext, 5);
                params.topMargin = AppUtils.dpToPx(mContext, 10);
                params.bottomMargin = AppUtils.dpToPx(mContext, 10);
                params.rightMargin = AppUtils.dpToPx(mContext, 5);
                itemLay.setLayoutParams(params);

                itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(mContext, StreamsListActivity.class);
                        intent.putExtra(Constants.TAG_TITLE, countryList.get(getAdapterPosition()).getName());
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_COUNTRY);
                        mContext.startActivity(intent);
                    }
                });
            }
        }
    }
}
