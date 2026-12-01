package com.app.pagetime.pagetime.ZegoLivestream;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.pagetime.MainActivity;
import com.app.pagetime.pagetime.ZegoLivestream.adapter.StreamEndedViewersAdapter;
import com.app.pagetime.pagetime.ZegoLivestream.model.StreamEndSummaryResponse;
import com.app.pagetime.pagetime.ZegoLivestream.model.StreamEndedViewerModel;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.Constants;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StreamEndedActivty extends AppCompatActivity {

    private static final String TAG = "StreamEndedActivty";

    private ImageView imgBackground;
    private RoundedImageView imgHostAvatar;
    private ImageView imgDiamonds;
    private ImageView imgViewers;
    private ImageView imgHearts;
    private TextView txtStreamDuration;
    private TextView txtDiamondsCount;
    private TextView txtViewersCount;
    private TextView txtHeartsCount;
    private ImageButton btnClose;
    private RecyclerView rvViewers;
    private View layoutNoViewers;
    private ProgressBar progressBar;

    private StreamEndedViewersAdapter viewersAdapter;
    private ApiInterface apiInterface;

    private String streamName = "";
    private String publisherId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stream_ended_activty);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        readIntent();
        bindViews();
        setupViewersList();
        fetchStreamEndSummary();

        btnClose.setOnClickListener(v -> {
            Intent intent = new Intent(StreamEndedActivty.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void readIntent() {
        if (getIntent() == null) {
            return;
        }
        streamName = getIntent().getStringExtra(StreamConstants.TAG_STREAM_NAME);
        if (TextUtils.isEmpty(streamName)) {
            streamName = getIntent().getStringExtra(StreamConstants.TAG_NAME);
        }
        if (TextUtils.isEmpty(streamName)) {
            streamName = getIntent().getStringExtra("name");
        }
        publisherId = getIntent().getStringExtra(StreamConstants.TAG_PUBLISHER_ID);
        if (TextUtils.isEmpty(publisherId)) {
            publisherId = getIntent().getStringExtra("publisher_id");
        }
        if (TextUtils.isEmpty(publisherId)) {
            publisherId = GetSet.getUserId();
        }
        if (streamName == null) {
            streamName = "";
        }
        if (publisherId == null) {
            publisherId = "";
        }
    }

    private void bindViews() {
        imgBackground = findViewById(R.id.imgBackground);
        imgHostAvatar = findViewById(R.id.imgHostAvatar);
        imgDiamonds = findViewById(R.id.imgDiamonds);
        imgViewers = findViewById(R.id.imgViewers);
        imgHearts = findViewById(R.id.imgHearts);
        txtStreamDuration = findViewById(R.id.txtStreamDuration);
        txtDiamondsCount = findViewById(R.id.txtDiamondsCount);
        txtViewersCount = findViewById(R.id.txtViewersCount);
        txtHeartsCount = findViewById(R.id.txtHeartsCount);
        btnClose = findViewById(R.id.btnClose);
        rvViewers = findViewById(R.id.rvViewers);
        layoutNoViewers = findViewById(R.id.layoutNoViewers);
        progressBar = findViewById(R.id.progressBar);
    }

    private void showProgress(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void setupViewersList() {
        viewersAdapter = new StreamEndedViewersAdapter();
        rvViewers.setLayoutManager(new LinearLayoutManager(this));
        rvViewers.setAdapter(viewersAdapter);
        viewersAdapter.setItems(new ArrayList<>());
        showViewersEmptyState(true);
    }

    private void fetchStreamEndSummary() {
        if (!NetworkReceiver.isConnected() || apiInterface == null
                || TextUtils.isEmpty(streamName) || TextUtils.isEmpty(publisherId)) {
            Log.w(TAG, "skip streamendsummary name=" + streamName + " publisher=" + publisherId);
            showProgress(false);
            return;
        }

        showProgress(true);
        Map<String, String> params = new HashMap<>();
        params.put(StreamConstants.TAG_NAME, streamName);
        params.put(StreamConstants.TAG_PUBLISHER_ID, publisherId);
        Log.e(TAG, "streamendsummary params: " + params);

        apiInterface.getStreamEndSummary(params).enqueue(new Callback<StreamEndSummaryResponse>() {
            @Override
            public void onResponse(@NonNull Call<StreamEndSummaryResponse> call,
                                   @NonNull Response<StreamEndSummaryResponse> response) {
                Log.e(TAG, "streamendsummary response: " + new Gson().toJson(response.body()));
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                showProgress(false);
                if (!response.isSuccessful() || response.body() == null) {
                    showProgress(true);
                    Log.e(TAG, "streamendsummary unsuccessful code=" + response.code());
                    return;
                }
                StreamEndSummaryResponse body = response.body();
                if (!Constants.TAG_TRUE.equals(body.getStatus())) {
                    showProgress(true);
                    Log.e(TAG, "streamendsummary status false");
                    return;
                }
                applySummary(body);
            }

            @Override
            public void onFailure(@NonNull Call<StreamEndSummaryResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "streamendsummary failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    showProgress(false);
                }
            }
        });
    }

    private void applySummary(StreamEndSummaryResponse body) {
        showProgress(false);
        txtStreamDuration.setText(formatDurationLabel(body.getStreamDuration()));
        txtDiamondsCount.setText(String.valueOf(body.getDiamonds()));
        txtViewersCount.setText(String.valueOf(body.getViewers()));
        txtHeartsCount.setText(String.valueOf(body.getHearts()));
        loadPublisherImage(body.getPublisherImage());

        List<StreamEndedViewerModel> viewers = new ArrayList<>();
        for (StreamEndSummaryResponse.ViewerItem item : body.getViewersList()) {
            if (item == null) {
                continue;
            }
            String name = item.getName() != null ? item.getName() : "";
            String location = item.getLocation() != null ? item.getLocation() : "";
            String image = item.getImage();
            viewers.add(new StreamEndedViewerModel(name, location, image));
        }
        if (viewersAdapter != null) {
            viewersAdapter.setItems(viewers);
        }
        showViewersEmptyState(viewers.isEmpty());
    }

    private void showViewersEmptyState(boolean empty) {
        if (rvViewers != null) {
            rvViewers.setVisibility(empty ? View.GONE : View.VISIBLE);
        }
        if (layoutNoViewers != null) {
            layoutNoViewers.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
    }

    private String formatDurationLabel(String duration) {
        if (TextUtils.isEmpty(duration)) {
            return getString(R.string.stream_ended_duration_placeholder);
        }
        if (duration.toLowerCase().contains("streamed")) {
            return duration;
        }
        return getString(R.string.stream_ended_duration_placeholder).replace("0m", duration);
    }

    private void loadPublisherImage(String image) {
        String url = image;
        if (!TextUtils.isEmpty(image) && !image.startsWith("http")) {
            url = Constants.IMAGE_URL + image;
        }
        if (TextUtils.isEmpty(url)) {
            return;
        }
        Glide.with(this)
                .load(url)
                .apply(RequestOptions.circleCropTransform())
                .placeholder(R.drawable.user_white)
                .error(R.drawable.user_white)
                .into(imgHostAvatar);
        Glide.with(this)
                .load(url)
                .centerCrop()
                .placeholder(R.drawable.no_users)
                .error(R.drawable.no_users)
                .into(imgBackground);
    }
}
