package com.cashgate.chobi.chobi.search;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;

import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.GridLayoutManager;

import com.cashgate.chobi.chobi.BaseFragmentActivity;
import com.cashgate.chobi.databinding.ActivityAllCountriesBinding;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.model.CountryResponse;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.ArrayList;
import java.util.List;


public class AllCountriesActivity extends BaseFragmentActivity {

    private static final String TAG = AllCountriesActivity.class.getSimpleName();



    private ActivityAllCountriesBinding binding;

    private ApiInterface apiInterface;
    private List<GradientDrawable> countryBgList = new ArrayList<>();
    private List<CountryResponse.Result> countryList = new ArrayList<>();

    private GridLayoutManager mLayoutManager;
    private AppUtils appUtils;
    private int bgListIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this,R.layout.activity_all_countries);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        appUtils = new AppUtils(this);
        countryBgList = appUtils.getCountryBGList();
        initView();
    }

    private void initView() {
        binding.toolbar.btnBack.setScaleX(LocaleManager.isRTL() ? -1 : 1);
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);

        binding.toolbar.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onViewClicked();
            }
        });
        binding.toolbar.txtTitle.setText(getString(R.string.popular_countries));
        binding.toolbar.txtTitle.setVisibility(View.VISIBLE);



    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this,  binding.parentLay, isConnected);
    }



    public void onViewClicked() {
        onBackPressed();
    }

}
