package com.cashgate.chobi.chobi;

import static android.view.View.GONE;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.R;
import com.cashgate.chobi.addon.livestream.PlayerActivity;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.databinding.ContentLiveRvBinding;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.StreamEndModel;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class LiveEndActivity extends BaseActivity implements View.OnClickListener {

    TextView stream_seconds , counter_txt , viewes_count , diamonds_count , followers_count , gifters_count , recordVideo_name , recordVideo_time;
    ImageView counter_image , btnBack;
    TextView txtTitle_new , txtTitle;
    ImageView recordVideo_image , btnclose;
    private com.cashgate.chobi.addon.livestream.external.utils.ApiInterface apiInterface;
    List<StreamEndModel.top_viewers> top_viewerslist = new ArrayList<>();
    List<StreamEndModel.Live_creators> Live_creatorslist = new ArrayList<>();
    String stream_name;
    LiveRVAdapter adapter;
    RelativeLayout full_lay;
    RecyclerView liveRV;
    ProgressBar progressBar;
    CardView creator_lay , topviewers_lay , recording_lay;
    List<String> rv_images = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_end);
        stream_seconds = findViewById(R.id.stream_seconds);
        counter_txt = findViewById(R.id.counter_txt);
        viewes_count = findViewById(R.id.viewes_count);
        diamonds_count = findViewById(R.id.diamonds_count);
        followers_count = findViewById(R.id.followers_count);
        gifters_count = findViewById(R.id.gifters_count);
        counter_image = findViewById(R.id.counter_image);
        recordVideo_image = findViewById(R.id.recordVideo_image);
        recordVideo_name = findViewById(R.id.recordVideo_name);
        recordVideo_time = findViewById(R.id.recordVideo_time);
        btnclose = findViewById(R.id.btnclose);
        creator_lay = findViewById(R.id.creator_lay);
        topviewers_lay = findViewById(R.id.topviewers_lay);
        btnBack = findViewById(R.id.btnBack);
        liveRV = findViewById(R.id.liveRv);
        txtTitle_new = findViewById(R.id.txtTitle_new);
        txtTitle = findViewById(R.id.txtTitle);
        full_lay = findViewById(R.id.full_lay);
        progressBar = findViewById(R.id.progressBar);
        recording_lay = findViewById(R.id.recording_lay);
        btnBack.setVisibility(GONE);
        btnclose.setVisibility(View.VISIBLE);
        full_lay.setVisibility(GONE);
        progressBar.setVisibility(View.VISIBLE);
        txtTitle_new.setVisibility(View.VISIBLE);
        txtTitle.setVisibility(GONE);
        btnclose.setOnClickListener(this);
        creator_lay.setOnClickListener(this);
        topviewers_lay.setOnClickListener(this);
        recording_lay.setOnClickListener(this);
        stream_name = getIntent().getStringExtra("stream_name");
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        getstreamEndApi();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    private void getstreamEndApi() {
        if (GetSet.getUserId() != null && apiInterface != null) {
           /* ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());*/

            // Timber.d("getProfile: %s", new Gson().toJson(request));

            Call<StreamEndModel> call = apiInterface.getStreamEnd(stream_name, GetSet.getUserId());
            call.enqueue(new Callback<StreamEndModel>() {
                @Override
                public void onResponse(@NotNull Call<StreamEndModel> call, @NotNull Response<StreamEndModel> response) {
                    try{
                        if (response.isSuccessful()&&response.body() != null && response.body().getStatus() != null)
                            if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                                Timber.d("streamsummary_response: %s", new Gson().toJson(response.body()));
                                full_lay.setVisibility(View.VISIBLE);
                                progressBar.setVisibility(GONE);
                                viewes_count.setTextColor(getColor(R.color.call_green));
                                viewes_count.setText(response.body().getViewers_count());
                                followers_count.setText(response.body().getNew_followers());
                                gifters_count.setText(response.body().getGifters());
                                stream_seconds.setText(getString(R.string.ended_secons)+""+response.body().getDuration_time());
                                recordVideo_name.setText(response.body().getStream_title());
                                recordVideo_time.setText(response.body().getDuration_time());
                                Glide.with(LiveEndActivity.this)
                                        .load(response.body().getPublisher_image())
                                        .apply(new RequestOptions().error(R.drawable.default_profile_image)
                                                .placeholder(R.drawable.default_profile_image))
                                        .into(recordVideo_image);
                                top_viewerslist = response.body().getTop_viewers();
                                Live_creatorslist = response.body().getLive_creators();
                                ArrayList<String> userImages = new ArrayList<>();
                                // Loop through each object in the live_creators array
                                List<StreamEndModel.top_viewers> top_viewers = response.body().getTop_viewers();
                                for (StreamEndModel.top_viewers creator : top_viewers) {
                                    // Get the user image URL from each object and add it to the userImages list
                                    String userImage = creator.getUser_image();
                                    userImages.add(userImage);
                                }
                                adapter = new LiveRVAdapter(userImages);
                                LinearLayoutManager layoutManager = new LinearLayoutManager(getApplication(), RecyclerView.HORIZONTAL, false);
                                layoutManager.setReverseLayout(true);
                                layoutManager.setStackFromEnd(true);
                                liveRV.setLayoutManager(layoutManager);
                                liveRV.addItemDecoration(new OverlapItemDecoration(60)); // Adjust the overlapMargin as needed
                                liveRV.setAdapter(adapter);
                                adapter.notifyDataSetChanged();

                            }
                            else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast(getString(R.string.Account_block));
                                GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(LiveEndActivity.this).clearDB();
                                Intent logout = new Intent(LiveEndActivity.this, MainActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(logout);
                            } else {

                            }
                    }catch (NullPointerException e){
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }

                }

                @Override
                public void onFailure(Call<StreamEndModel> call, Throwable t) {
                    Log.e("TAG", "getProfile: " + t.getMessage());
                    call.cancel();
                }
            });
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnclose) {
            finish(); // Finish the activity when close button is clicked
        } else if (view.getId() == R.id.creator_lay) {
            Intent intent = new Intent(this , Top_users.class);
            intent.putExtra("creator_list", new ArrayList<>(Live_creatorslist));
            intent.putExtra("type" , "live_creator");
            startActivity(intent);
        } else if (view.getId() == R.id.topviewers_lay) {
            Intent intent = new Intent(this , Top_users.class);
            intent.putExtra("creator_list", new ArrayList<>(top_viewerslist));
            intent.putExtra("type" , "top_viewer");
            startActivity(intent);
        } else if (view.getId() == R.id.recording_lay) {
            Intent intent = new Intent(this, PlayerActivity.class);
            intent.putExtra(Constants.TAG_FROM, "liveEnd_page");
            startActivity(intent);
        }
    }

    public class LiveRVAdapter extends RecyclerView.Adapter<LiveRVAdapter.LiveViewHolder> {

        List<String> list = new ArrayList<>();

        public LiveRVAdapter(List<String> list) {
            this.list = list;
//        Collections.reverse(this.list);
        }

        @NonNull
        @Override
        public LiveRVAdapter.LiveViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ContentLiveRvBinding bind = ContentLiveRvBinding.inflate(LayoutInflater.from(getApplication()), parent, false);
            return new LiveViewHolder(bind);
        }

        @Override
        public void onBindViewHolder(@NonNull LiveRVAdapter.LiveViewHolder holder, int position) {
            Collections.reverse(list);
            String res = list.get(position);
            Glide.with(getApplication())
                    .load(res + "")
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(holder.bind.imageView);
            View itemView = holder.itemView;

            if (position == 2) {
                // First item, make it the biggest
                itemView.setScaleX(1.0f);
                itemView.setScaleY(1.0f);
                itemView.setTranslationY(0.0f);
            } else if (position == 1) {
                // Second item, smaller than the first
                itemView.setScaleX(1.0f);
                itemView.setScaleY(1.0f);
                itemView.setTranslationY(0.0f);
//            itemView.setTranslationY(-10.0f);
            } else if (position == 0) {
                // Third item, smaller than the second
                itemView.setScaleX(1.0f);
                itemView.setScaleY(1.0f);
                itemView.setTranslationY(0.0f);
//            itemView.setTranslationY(-20.0f);
            } else {
                // Handle other items if needed
            }
        }

        @Override
        public int getItemCount() {
            return Math.min(list.size(), 3);
        }

        public class LiveViewHolder extends RecyclerView.ViewHolder {
            ContentLiveRvBinding bind;

            public LiveViewHolder(@NonNull ContentLiveRvBinding itemView) {
                super(itemView.getRoot());
                bind = itemView;
            }
        }
    }

    public class OverlapItemDecoration extends RecyclerView.ItemDecoration {
        private final int overlap; // Adjust this value for the desired overlap

        public OverlapItemDecoration(int overlap) {
            this.overlap = overlap;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            if (position == 0) {
                // First item, no overlap
                outRect.set(0, 20, 0, 0);
            } else if (position == 1) {
                outRect.set(0, 20, -overlap, 0);

            } else {
                // Overlap the previous item
                outRect.set(0, 20, -overlap, 0);
            }
        }
    }
}