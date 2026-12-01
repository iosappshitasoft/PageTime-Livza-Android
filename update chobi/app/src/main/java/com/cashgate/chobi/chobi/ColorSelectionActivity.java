package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.addon.livestream.external.utils.GetSet;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.model.ColorData;
import com.cashgate.chobi.model.CommonResponse;
import com.cashgate.chobi.model.LanguageData;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ColorSelectionActivity extends BaseFragmentActivity {


    private static final String TAG = ColorSelectionActivity.class.getSimpleName();
    private RecyclerView recyclerView;
    private TextView txtTitle;
    private ImageView btnBack;
    //  private LinearLayout progressLay;
    // private ProgressBar progressBar;
    private String[] resourceArray;
    private ApiInterface apiInterface;

    ColorAdapter colorAdapter;

    List<ColorData> colorList = new ArrayList<>();
    String selectedColorCode = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);
        CommonFun.INSTANCE.changesStatusBarColor(this,true);

        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        recyclerView = findViewById(R.id.recyclerView);
        txtTitle = findViewById(R.id.txtTitle);
        btnBack = findViewById(R.id.btnBack);
        //  progressLay = findViewById(R.id.progressLay);
        //  progressBar = findViewById(R.id.progressBar);
        hideLoading();

        getProfile(com.cashgate.chobi.model.GetSet.getUserId());
        txtTitle.setText(R.string.premium_color);

        colorList = CommonFun.INSTANCE.getColorList(this);

        colorAdapter = new ColorAdapter(this, colorList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(colorAdapter);

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });

        LocaleManager.getLanguageName(this);

    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    private void showLoading() {
        //  progressBar.setIndeterminate(true);
        //  progressLay.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        //   progressBar.setIndeterminate(false);
        //  progressLay.setVisibility(View.GONE);
    }


    public class ColorAdapter extends RecyclerView.Adapter<ColorAdapter.MyViewHolder> {

        Context context;
        List<ColorData> colorList;
        int selectedPosition = -1;

        public ColorAdapter(Context context, List<ColorData> colorList) {
            this.context = context;
            this.colorList = colorList;
        }

        @NonNull
        @Override
        public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_premium_color, parent, false);
            return new MyViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
            ColorData data = colorList.get(position);
            holder.langTitle.setText(data.title);

            // Set the color preview background dynamically
            GradientDrawable gradientDrawable = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{
                            Color.parseColor(data.gradientStart),
                            Color.parseColor(data.gradientEnd)
                    }
            );
            gradientDrawable.setCornerRadius(20); // optional: rounded corners
            holder.colorPreview.setBackground(gradientDrawable);

            holder.tick.setChecked(selectedPosition == position);

            holder.mainLay.setOnClickListener(v -> {
                selectedPosition = position;
                notifyDataSetChanged();
                setColor(GetSet.getUserId(), data.id, data.colorHex);
            });

            holder.tick.setOnClickListener(v -> {
                selectedPosition = position;
                notifyDataSetChanged();
                setColor(GetSet.getUserId(), data.id, data.colorHex);
            });
        }

        @Override
        public int getItemCount() {
            return colorList.size();
        }

        public void setSelectedPosition(int position) {
            this.selectedPosition = position;
            notifyDataSetChanged();
        }

        public static class MyViewHolder extends RecyclerView.ViewHolder {
            MaterialRadioButton tick;
            RelativeLayout mainLay;
            TextView langTitle;
            ImageView colorPreview;

            public MyViewHolder(View view) {
                super(view);
                tick = view.findViewById(R.id.tick_radio);
                mainLay = view.findViewById(R.id.mainLay);
                langTitle = view.findViewById(R.id.helpTitle);
                colorPreview = view.findViewById(R.id.colorPreview);
            }
        }
    }

    private void getProfile(String userId) {
        if (userId != null && apiInterface != null) {

            ProfileRequest request = new ProfileRequest();
            request.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
            request.setProfileId(userId);
            Log.e(TAG, "request : " + request);

            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    try {
                        Log.e(TAG, "Profileresponse : " + new Gson().toJson(response.body()));
                        if (response.isSuccessful() && response.body().getStatus() != null && response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                            ProfileResponse profile = response.body();
                          //need to take text_color
                            Log.e(TAG,"text_color : " + profile.getText_color());
                            selectedColorCode = response.body().getText_color(); // This is like "#FFD700"
                            Log.d(TAG, "Selected Color from API: " + selectedColorCode);
                            updateSelectedColorInAdapter();
                        }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void updateSelectedColorInAdapter() {
        int defaultPosition = 0;
        for (int i = 0; i < colorList.size(); i++) {
            if (String.valueOf(colorList.get(i).id).equals(selectedColorCode)) {
                defaultPosition = i;
                break;
            }
        }
        colorAdapter.setSelectedPosition(defaultPosition);
    }

    private void setColor(String user_id, int code, String key) {

        if (apiInterface == null) return;

        apiInterface.setColorCode(com.cashgate.chobi.model.GetSet.getUserId(), code, "text_color")
                .enqueue(new Callback<CommonResponse>() {
                    @Override
                    public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                        Log.e(TAG,"setcolor : " + new Gson().toJson(response.body()));
                        if (response.isSuccessful() && "true".equals(response.body().getStatus())) {
                            com.cashgate.chobi.model.GetSet.setTextcolor(code+"");
                        } else {
                            Toast.makeText(getApplicationContext(), response.body().getMessage(),Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<CommonResponse> call, Throwable t) {
                        Toast.makeText(getApplicationContext(), t.getMessage(),Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
