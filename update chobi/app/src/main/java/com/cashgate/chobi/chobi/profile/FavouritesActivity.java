package com.cashgate.chobi.chobi.profile;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.external.MediaPlayerUtils;
import com.cashgate.chobi.chobi.BaseActivity;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@SuppressLint("NonConstantResourceId")
public class FavouritesActivity extends BaseActivity {

    String from, profileId;

    ImageView btnBack;
    MaterialButton btnMyVideos;
    MaterialButton btnLikedVideos;
    ViewPager viewpager;
    TextView txtTitle;

    ViewPagerAdapter adapter;
    private SlidrInterface slidrInterface;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        setContentView(R.layout.activity_favourites);
        animation();
        from = getIntent().getStringExtra(Constants.TAG_FROM);
        profileId = getIntent().getStringExtra(Constants.TAG_PROFILE_ID);
        findViews();

        if (LocaleManager.isRTL()) {
            btnBack.setScaleX(-1);
        } else {
            btnBack.setScaleX(1);
        }

        txtTitle.setText(R.string.favourites);

        setUpViewPager();


        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });
    }

    private void findViews() {
        btnBack = findViewById(R.id.btnBack);
        btnMyVideos = findViewById(R.id.btnMyVideos);
        btnLikedVideos = findViewById(R.id.btnLikedVideos);
        viewpager = findViewById(R.id.viewpager);
        txtTitle = findViewById(R.id.txtTitle);
    }

    private void setUpViewPager() {

        adapter = new ViewPagerAdapter(getSupportFragmentManager());
        adapter.addFragment(new FavVideoFragment(profileId), getString(R.string.videos));
        adapter.addFragment(new FavSoundFragment(profileId), getString(R.string.sounds));
        viewpager.setAdapter(adapter);

//        viewpager.setPageTransformer(true, new FlipHorizontalPageTransformer());

        btnMyVideos.setTextColor(getResources().getColor(R.color.colorWhite));
        btnLikedVideos.setTextColor(getResources().getColor(R.color.colorSecondaryText));

        btnMyVideos.setOnClickListener(v -> viewpager.setCurrentItem(0, true));
        btnLikedVideos.setOnClickListener(v -> viewpager.setCurrentItem(1, true));

        viewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {


            }

            @Override
            public void onPageSelected(int position) {
                switch (position) {
                    case 0:
                    default:
                        btnMyVideos.setTextColor(getResources().getColor(R.color.colorWhite));
                        btnLikedVideos.setTextColor(getResources().getColor(R.color.colorSecondaryText));
                        enableSliding(true);
                        break;
                    case 1:
                        btnMyVideos.setTextColor(getResources().getColor(R.color.colorSecondaryText));
                        btnLikedVideos.setTextColor(getResources().getColor(R.color.colorWhite));
                        enableSliding(false);
                        break;
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });

    }

    private void animation() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        slidrInterface = Slidr.attach(this, config);

    }


    public void enableSliding(boolean enable) {
        if (enable)
            slidrInterface.unlock();
        else
            slidrInterface.lock();
    }

    static class ViewPagerAdapter extends FragmentPagerAdapter {

        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        public ViewPagerAdapter(FragmentManager manager) {
            super(manager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @Override
        public @NotNull Fragment getItem(int position) {
            return mFragmentList.get(position);
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        public void addFragment(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return mFragmentTitleList.get(position);
        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        MediaPlayerUtils.releaseMediaPlayer();
        overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_right_out);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
    }
}