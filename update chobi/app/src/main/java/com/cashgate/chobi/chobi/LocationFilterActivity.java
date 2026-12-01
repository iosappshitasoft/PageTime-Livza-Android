package com.cashgate.chobi.chobi;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.databinding.ActivityLocationFilterBinding;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrListener;
import com.r0adkll.slidr.model.SlidrPosition;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


public class LocationFilterActivity extends BaseFragmentActivity implements SlidrListener {

    private static final String TAG = LocationFilterActivity.class.getSimpleName();

    LocationAdapter locationAdapter;
    int resultCode = Activity.RESULT_CANCELED;
    boolean locationChanged = false, isAllLocationSelected = false;
    private List<String> tempLocationList = new ArrayList<>();
    private String from = null;

    private ActivityLocationFilterBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLocationFilterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        if (getIntent().hasExtra(Constants.TAG_FROM)) {
            from = getIntent().getStringExtra(Constants.TAG_FROM);
        }

        initView();

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .listener(this)
                .build();
        Slidr.attach(this, config);
    }

    private void initView() {

        if (LocaleManager.isRTL()) {
            binding.toolbar.btnBack.setRotation(180);
        } else {
            binding.toolbar.btnBack.setRotation(0);
        }
        binding.toolbar.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onViewClicked();
            }
        });
        binding.toolbar.btnBack.setVisibility(View.VISIBLE);
        binding.toolbar.txtTitle.setVisibility(View.VISIBLE);
        binding.toolbar.txtTitle.setText(getString(R.string.location));

        if (from != null && from.equals(Constants.TAG_HOME)) {
            tempLocationList = getIntent().getStringArrayListExtra(Constants.TAG_FILTER_LOCATION);
            isAllLocationSelected = getIntent().getBooleanExtra(Constants.TAG_LOCATION_SELECTED, false);
        } else if (from != null && from.equals(Constants.TAG_PROFILE)) {
            if (getIntent().getStringExtra(Constants.TAG_LOCATION) != null && !TextUtils.isEmpty(getIntent().getStringExtra(Constants.TAG_LOCATION))) {
                tempLocationList.clear();
                tempLocationList.add(getIntent().getStringExtra(Constants.TAG_LOCATION));
            }
        } else {
            if (GetSet.isLocationApplied()) {
                tempLocationList = AppUtils.filterLocation;
            } else {
                AppUtils.filterLocation = new ArrayList<>();
            }
        }
        if (from != null) {
            if (from.equals(Constants.TAG_PROFILE)) {
                List<String> location = AdminData.locationList;
                location.remove(getString(R.string.select_all));
                locationAdapter = new LocationAdapter(getApplicationContext(), location);
            } else {
                locationAdapter = new LocationAdapter(getApplicationContext(), AdminData.locationList);
            }
        } else {
            locationAdapter = new LocationAdapter(getApplicationContext(), AdminData.locationList);
        }
         binding.recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
         binding.recyclerView.setAdapter(locationAdapter);
        locationAdapter.notifyDataSetChanged();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(),  binding.parentLay, isConnected);
    }


    public void onViewClicked() {
        onBackPressed();
    }

    @Override
    public void onSlideStateChanged(int state) {

    }

    @Override
    public void onSlideChange(float percent) {

    }

    @Override
    public void onSlideOpened() {

    }

    @Override
    public boolean onSlideClosed() {
        setFilterResult();
        return false;
    }

    public void setFilterResult() {
        if (from != null && !from.equals(Constants.TAG_PROFILE)) {
            Intent data = new Intent();
            if (locationChanged) {
                resultCode = Activity.RESULT_OK;
                if (from != null && from.equals(Constants.TAG_HOME)) {
                    if (tempLocationList.size() == 0) {
                        tempLocationList = AdminData.locationList;
                    }
                    data.putExtra(Constants.TAG_FILTER_LOCATION, (Serializable) tempLocationList);
                }
            }
            data.putExtra(Constants.TAG_LOCATION_SELECTED, isAllLocationSelected);
            setResult(resultCode, data);
            finish();
        } else {
            finish();
        }
        overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_right_out);
    }

    @Override
    public void onBackPressed() {
        setFilterResult();
    }

    public class LocationAdapter extends RecyclerView.Adapter {
        private final Context context;
        private List<String> locationList = new ArrayList<>();
        private RecyclerView.ViewHolder viewHolder;

        public LocationAdapter(Context context, List<String> locationList) {
            this.context = context;
            this.locationList = locationList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(context).inflate(R.layout.item_filter_location, parent, false);
            viewHolder = new MyViewHolder(itemView);
            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            final String filter = locationList.get(position);
            ((MyViewHolder) holder).txtLocation.setText(AppUtils.formatWord(filter));
            if (tempLocationList.contains(filter)) {
                ((MyViewHolder) holder).btnSelect.setChecked(true);
                ((MyViewHolder) holder).checkLay.setBackground(context.getDrawable(R.drawable.circle_primary_bg));
            } else {
                ((MyViewHolder) holder).btnSelect.setChecked(false);
                ((MyViewHolder) holder).checkLay.setBackground(context.getDrawable(R.drawable.circle_white_bg));
            }
        }

        @Override
        public int getItemCount() {
            return locationList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {


            TextView txtLocation;

            CheckBox btnSelect;

            RelativeLayout itemLay;

            RelativeLayout checkLay;


            public MyViewHolder(View view) {
                super(view);
                txtLocation = view.findViewById(R.id.txtLocation);
                btnSelect = view.findViewById(R.id.btnSelect);
                itemLay = view.findViewById(R.id.itemLay);
                checkLay = view.findViewById(R.id.checkLay);

                checkLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (from != null && from.equals(Constants.TAG_PROFILE)) {
                            btnSelect.setChecked(!btnSelect.isChecked());
                            tempLocationList.clear();
                            tempLocationList.add(locationList.get(getAdapterPosition()));
                            notifyDataSetChanged();
                            Intent intent = new Intent();
                            intent.putExtra(Constants.TAG_LOCATION, tempLocationList.get(0));
                            setResult(resultCode = Activity.RESULT_OK, intent);
                            finish();
                            overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_right_out);
                        } else {
                            btnSelect.setChecked(!btnSelect.isChecked());
                            updateLocations();
                        }
                    }
                });
            }



            void updateLocations() {
                locationChanged = true;
                if (getAdapterPosition() == 0) {
                    if (btnSelect.isChecked()) {
                        isAllLocationSelected = true;
                        tempLocationList = new ArrayList<>();
                        AppUtils.filterLocation = new ArrayList<>();
                        tempLocationList.addAll(locationList);
                        AppUtils.filterLocation.add(Constants.TAG_GLOBAL);
                        AppUtils.filterLocation.addAll(locationList);
                        notifyDataSetChanged();
                    } else {
                        isAllLocationSelected = false;
                        tempLocationList = new ArrayList<>();
                        AppUtils.filterLocation = new ArrayList<>();
                        notifyDataSetChanged();
                    }
                } else {
                    if (btnSelect.isChecked()) {
                        tempLocationList.add(locationList.get(getAdapterPosition()));
                        if (tempLocationList.size() == (AdminData.locationList.size() - 1)) {
                            isAllLocationSelected = true;
                            tempLocationList = new ArrayList<>();
                            AppUtils.filterLocation = new ArrayList<>();
                            tempLocationList.addAll(locationList);
                            AppUtils.filterLocation.add(Constants.TAG_GLOBAL);
                            AppUtils.filterLocation.addAll(locationList);
                        } else {
                            isAllLocationSelected = false;
                            tempLocationList = AppUtils.filterLocation;
                        }
//                        Log.i(TAG, "updateLocations: " + new Gson().toJson(tempLocationList));
                        notifyDataSetChanged();
                    } else {
                        isAllLocationSelected = false;
                        tempLocationList.remove(getString(R.string.select_all));
                        tempLocationList.remove(locationList.get(getAdapterPosition()));
                        AppUtils.filterLocation = tempLocationList;
                        notifyDataSetChanged();
                    }
                }
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(),  binding.parentLay, NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }
}
