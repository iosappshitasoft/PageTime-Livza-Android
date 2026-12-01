package com.app.pagetime.pagetime.search;

import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.MainActivity;
import com.app.pagetime.pagetime.QRCodeScannerActivity;
import com.app.pagetime.pagetime.StreamsListActivity;
import com.app.pagetime.pagetime.antmedia.PlayerActivity;
import com.app.pagetime.pagetime.antmedia.SubscribeActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.model.CountryResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.model.TrendingStreamResponse;
import com.app.pagetime.model.event.GetSearchEvent;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.AppBarLayout;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchFragment extends Fragment {

    private static final String TAG = SearchFragment.class.getSimpleName();

    @BindView(R.id.edtSearch)
    TextView edtSearch;
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.btnQRCode)
    ImageView btnQRCode;
    @BindView(R.id.appBarLayout)
    AppBarLayout appBarLayout;
    @BindView(R.id.btnCountry)
    ImageView btnCountry;
    @BindView(R.id.popularLay)
    RelativeLayout popularLay;
    @BindView(R.id.countryView)
    RecyclerView countryView;
    @BindView(R.id.countryDivider)
    View countryDivider;
    @BindView(R.id.parentLay)
    ConstraintLayout parentLay;
    @BindView(R.id.trendingView)
    RecyclerView trendingView;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    @BindView(R.id.nullImage)
    ImageView nullImage;
    @BindView(R.id.nullText)
    AppCompatTextView nullText;
    @BindView(R.id.nullLay)
    RelativeLayout nullLay;
    @BindView(R.id.trendingNullLay)
    RelativeLayout trendingNullLay;

    private ApiInterface apiInterface;
    private Context context;
    private Typeface typeface;
    private String from;
    private CountryAdapter countryAdapter;
    private TrendingAdapter trendingAdapter;
    private List<CountryResponse.Result> countryList = new ArrayList<>();
    private List<TrendingStreamResponse.Result> trendingList = new ArrayList<>();
    public AppUtils appUtils;
    public List<GradientDrawable> countryBgList = new ArrayList<>();
    private int bgListIndex = 0;
    private int displayWidth, displayHeight, countryWidth, countryHeight;

    @Override
    public void onStart() {
        super.onStart();
        Bundle bundle = getArguments();
        from = bundle.getString(Constants.TAG_FROM);
        EventBus.getDefault().register(this);
        appUtils = new AppUtils(context);
        countryBgList = appUtils.getCountryBGList();
    }

    public SearchFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_search, container, false);
        ButterKnife.bind(this, rootView);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(context, R.font.font_light);
        }
        initView();
        getPopularCountries();
        getTrendingHashTags();
        return rootView;
    }

    private void initView() {
        if (LocaleManager.isRTL()) {
            btnCountry.setScaleX(-1);
        } else {
            btnCountry.setScaleX(1);
        }
        nullImage.setImageResource(R.drawable.no_video);
        nullText.setText(getString(R.string.no_broadcast_found));
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayHeight = displayMetrics.heightPixels;
        displayWidth = displayMetrics.widthPixels;
        countryWidth = (int) (displayWidth / 2.8);
        countryHeight = (int) (displayWidth / 4.2);

        countryAdapter = new CountryAdapter(context, countryList);
        countryView.setLayoutManager(new LinearLayoutManager(context, RecyclerView.HORIZONTAL, false));
        countryView.setAdapter(countryAdapter);
        countryAdapter.notifyDataSetChanged();

        trendingAdapter = new TrendingAdapter(context, trendingList);
        trendingView.setLayoutManager(new LinearLayoutManager(context, RecyclerView.VERTICAL, false));
        trendingView.setAdapter(trendingAdapter);
        trendingAdapter.notifyDataSetChanged();

        edtSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, SearchActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).closeSearch();
                }
            }
        });

        btnQRCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, QRCodeScannerActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
        });

        popularLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, AllCountriesActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
        });

        btnCountry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popularLay.performClick();
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getPopularCountries();
                getTrendingHashTags();
            }
        });

    }

    private void getPopularCountries() {
        Call<CountryResponse> call = apiInterface.getPopularCountries("popular");
        call.enqueue(new Callback<CountryResponse>() {
            @Override
            public void onResponse(Call<CountryResponse> call, Response<CountryResponse> response) {
                if (response.isSuccessful()) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        countryList.clear();
                        countryList.addAll(response.body().getResult());
                        countryAdapter.notifyDataSetChanged();
                    }
                    setNullLay();
                }
            }

            @Override
            public void onFailure(Call<CountryResponse> call, Throwable t) {
                call.cancel();
            }
        });
    }

    private void getTrendingHashTags() {
        Call<TrendingStreamResponse> call = apiInterface.getTrendingHashTags();
        call.enqueue(new Callback<TrendingStreamResponse>() {
            @Override
            public void onResponse(Call<TrendingStreamResponse> call, Response<TrendingStreamResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                if (response.isSuccessful()) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        trendingList.clear();
                        trendingList.addAll(response.body().getResult());
                        trendingAdapter.notifyDataSetChanged();
                    }else if(response.body().getStatus().equals("deleted")){
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(getContext()).clearDB();
                        AppWebSocket.getInstance(getContext()).disconnect();
                        Intent logout = new Intent(getContext(), LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        Toast.makeText(getContext(), "This Account is deleted", Toast.LENGTH_SHORT).show();
                    }
                    setNullLay();
                }
            }

            @Override
            public void onFailure(Call<TrendingStreamResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                call.cancel();
                t.printStackTrace();
            }
        });
    }

    private void setNullLay() {
        popularLay.setVisibility(countryList.size() == 0 ? View.GONE : View.VISIBLE);
        countryDivider.setVisibility(countryList.size() == 0 ? View.GONE : View.VISIBLE);

        if (countryList.size() == 0) {
            nullLay.setVisibility(View.VISIBLE);
        } else {
            trendingNullLay.setVisibility(trendingList.size() == 0 ? View.VISIBLE : View.GONE);
            nullLay.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getLiveStreams(GetSearchEvent searchEvent) {
        updateFragments();
    }

    private void updateFragments() {
        getPopularCountries();
        getTrendingHashTags();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (PlayerActivity.isStreamDeleted) {
            PlayerActivity.isStreamDeleted = false;
            updateFragments();
        }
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
        public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(mContext)
                    .inflate(R.layout.item_country, parent, false);
            MyViewHolder viewHolder = new MyViewHolder(itemView);
            return viewHolder;
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
            CountryResponse.Result item = countryList.get(position);
            holder.bind(item, position);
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

                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
                params.width = countryWidth;
                params.height = countryHeight;
                params.leftMargin = LocaleManager.isRTL() ? AppUtils.dpToPx(mContext, 14) : 0;
                params.rightMargin = LocaleManager.isRTL() ? 0 : AppUtils.dpToPx(mContext, 14);
                params.topMargin = AppUtils.dpToPx(mContext, 0);
                params.bottomMargin = AppUtils.dpToPx(mContext, 0);
                params.gravity = Gravity.CENTER;
                itemLay.setLayoutParams(params);

                itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(mContext, StreamsListActivity.class);
                        intent.putExtra(Constants.TAG_TITLE, countryList.get(getAdapterPosition()).getName());
                        intent.putExtra(Constants.TAG_COUNT, countryList.get(getAdapterPosition()).getTotal());
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_COUNTRY);
                        mContext.startActivity(intent);
                    }
                });
            }

            public void bind(CountryResponse.Result item, int position) {
                if (position > (countryBgList.size() - 1)) {
                    bgListIndex = position % countryBgList.size();
                } else {
                    bgListIndex = position;
                }

                itemLay.setBackground(countryBgList.get(bgListIndex));
//                itemLay.setBackgroundColor(context.getResources().getColor(R.color.colorPrimaryDark));
                txtCountry.setText(item.getName());
            }
        }
    }

    public class TrendingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private Context mContext;
        private List<TrendingStreamResponse.Result> trendingList = new ArrayList<>();
        private Random random = new Random();
        private RecyclerView.RecycledViewPool viewPool;
        private Point mDisplaySize;

        public TrendingAdapter(Context context, List<TrendingStreamResponse.Result> trendingList) {
            this.mContext = context;
            this.trendingList = trendingList;
            viewPool = new RecyclerView.RecycledViewPool();
        }

        public Point getDisplaySize() {
            if (mDisplaySize == null) mDisplaySize = new Point();
            return mDisplaySize;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(mContext)
                    .inflate(R.layout.item_trending_streams, parent, false);
            MyViewHolder viewHolder = new MyViewHolder(itemView);
            return viewHolder;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
            MyViewHolder holder = (MyViewHolder) viewHolder;
            TrendingStreamResponse.Result item = trendingList.get(position);
            holder.txtHashTagName.setText(item.getName());
            holder.txtHasTagCount.setText(item.getTotal());
            Log.i(TAG, "txtHasTagCountonBindViewHolder: "+item.getTotal());
            holder.setData(trendingList.get(position).getStreams(), position);
        }

        @Override
        public int getItemCount() {
            return trendingList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.hashTagImage)
            ImageView hashTagImage;
            @BindView(R.id.txtHashTagName)
            AppCompatTextView txtHashTagName;
            @BindView(R.id.txtHasTagCount)
            AppCompatTextView txtHasTagCount;
            @BindView(R.id.btnNext)
            ImageView btnNext;
            @BindView(R.id.countLay)
            LinearLayout countLay;
            @BindView(R.id.streamsView)
            RecyclerView streamsView;
            @BindView(R.id.headerLay)
            ConstraintLayout headerLay;
            @BindView(R.id.hashTagLay)
            FrameLayout hashTagLay;
            @BindView(R.id.itemLay)
            ConstraintLayout itemLay;
            private HorizontalRecyclerAdapter adapter;

            public MyViewHolder(@NonNull View itemView) {
                super(itemView);
                ButterKnife.bind(this, itemView);
                if (LocaleManager.isRTL()) {
                    btnNext.setScaleX(-1);
                } else {
                    btnNext.setScaleX(1);
                }
                streamsView.setRecycledViewPool(viewPool);
                streamsView.setHasFixedSize(true);
                streamsView.setLayoutManager(new LinearLayoutManager(context, RecyclerView.HORIZONTAL, false));
                adapter = new HorizontalRecyclerAdapter(mContext);
                adapter.setDisplaySize(getDisplaySize());
                streamsView.setAdapter(adapter);

                headerLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(mContext, StreamsListActivity.class);
                        intent.putExtra(Constants.TAG_TITLE, trendingList.get(getAdapterPosition()).getName());
                        intent.putExtra(Constants.TAG_COUNT, trendingList.get(getAdapterPosition()).getTotal());
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_HASHTAG);
                        mContext.startActivity(intent);
                    }
                });
            }

            public void setData(List<StreamDetails> result, int position) {
                adapter.updateList(result, position);
            }
        }

        private class HorizontalRecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

            public final Context context;
            private List<StreamDetails> streamList = new ArrayList<>();
            private Point mDisplaySize;
            private RecyclerView streamsView;
            private int mPosition;
            public AppUtils appUtils;

            public HorizontalRecyclerAdapter(Context mContext) {
                this.context = mContext;
                appUtils = new AppUtils(context);
            }

            public void setDisplaySize(Point p) {
                this.mDisplaySize = p;
            }

            @Override
            public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
                super.onAttachedToRecyclerView(recyclerView);
                this.streamsView = recyclerView;
            }

            public void updateList(List<StreamDetails> streamList, int position) {
                this.streamList = streamList;
                this.mPosition = position;
                notifyDataSetChanged();
            }

            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_streams, parent, false);
                return new StreamViewHolder(v);
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
                if (viewHolder instanceof StreamViewHolder) {
                    StreamViewHolder holder = (StreamViewHolder) viewHolder;
                    StreamDetails stream = streamList.get(position);
                    Glide.with(context)
                            .load(stream.getPublisherImage())
                            .centerCrop()
                            .placeholder(ContextCompat.getDrawable(context,R.drawable.app_iconat))
                            .error(ContextCompat.getDrawable(context,R.drawable.app_iconat))
                            .into(holder.imageThumbnail);
                    holder.txtLive.setVisibility(stream.getType().equals(Constants.TAG_LIVE) ? View.VISIBLE : View.INVISIBLE);
                }

            }

            @Override
            public int getItemCount() {
                if (streamList == null)
                    return 0;
                return streamList.size();
            }

            private class StreamViewHolder extends RecyclerView.ViewHolder {
                ImageView imageThumbnail;
                TextView txtLive;
                ConstraintLayout itemLay;

                public StreamViewHolder(@NonNull View itemView) {
                    super(itemView);
                    imageThumbnail = itemView.findViewById(R.id.imageThumbnail);
                    itemLay = itemView.findViewById(R.id.itemLay);
                    txtLive = itemView.findViewById(R.id.txtLive);

                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    layoutParams.width = AppUtils.dpToPx(context, 120);
                    layoutParams.height = AppUtils.dpToPx(context, 120);
                    if (LocaleManager.isRTL()) {
                        layoutParams.leftMargin = AppUtils.dpToPx(context, 10);
                    } else {
                        layoutParams.rightMargin = AppUtils.dpToPx(context, 10);
                    }
                    itemLay.setLayoutParams(layoutParams);

                    itemLay.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            StreamDetails stream = streamList.get(getAdapterPosition());
                            if (streamList.get(getAdapterPosition()).type.equals(Constants.TAG_LIVE)) {
                                appUtils.pauseExternalAudio();
                                Intent i = new Intent(context, SubscribeActivity.class);
                                Bundle arguments = new Bundle();
                                stream.setName(stream.getStreamName());
                                stream.setPublisherName(stream.getPostedBy());
                                arguments.putSerializable(StreamConstants.TAG_STREAM_DATA, (Serializable) stream);
                                i.putExtra(Constants.TAG_FROM, Constants.TAG_SUBSCRIBE);
                                i.putExtras(arguments);
                                context.startActivity(i);
                            } else {
                                appUtils.pauseExternalAudio();
                                stream.setName(stream.getStreamName());
                                stream.setStreamThumbnail(stream.getStreamImage());
                                Intent intent = new Intent(context, PlayerActivity.class);
                                intent.putExtra(StreamConstants.TAG_STREAM_DATA, (Serializable) stream);
                                intent.putExtra(Constants.TAG_FROM, Constants.TAG_TRENDING);
                                intent.putExtra(Constants.TAG_POSITION, getAdapterPosition());
                                context.startActivity(intent);
                            }
                        }
                    });
                }
            }
        }
    }
}
