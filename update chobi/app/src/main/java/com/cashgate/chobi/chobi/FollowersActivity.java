package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.databinding.ActivityFollowersBinding;
import com.cashgate.chobi.databinding.CustomTabItemBinding;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.Arrays;
import java.util.List;


@SuppressLint("NonConstantResourceId")
public class FollowersActivity extends BaseFragmentActivity {

    private static final String TAG = FollowersActivity.class.getSimpleName();


    String partnerId,partnerName;
    FollowingsFragment followingsFragment;
    FollowersFragment followersFragment;
    SlidrInterface slidrInterface;
    public static boolean hasInterestChange, hasFriendChange;

    private ActivityFollowersBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding =ActivityFollowersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        partnerId = getIntent().getStringExtra(Constants.TAG_PARTNER_ID);
        partnerName = getIntent().getStringExtra(Constants.TAG_PARTNER_NAME);
//        SlidrConfig config = new SlidrConfig.Builder()
//                .primaryColor(getResources().getColor(R.color.colorBlack))
//                .secondaryColor(getResources().getColor(R.color.colorBlack))
//                .position(SlidrPosition.LEFT)
//                .sensitivity(1f)
//                .velocityThreshold(2400)
//                .distanceThreshold(0.25f)
//                .build();

//        slidrInterface = Slidr.attach(this, config);
//        binding.shimmerLayout.startShimmer();
        initView();
        if(partnerId.equals(GetSet.getUserId())){
            binding.txtTitle.setText(GetSet.getName());
        }else{
            binding.txtTitle.setText(partnerName);
        }
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    private void initView() {
//        setToolBarTitle(0);
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
         binding.viewpager.setOffscreenPageLimit(1);
         binding.viewpager.setAdapter(adapter);
//         binding.viewpager.setCurrentItem(0);

         new TabLayoutMediator(
                 binding.tabLayout, binding.viewpager,
                 new TabLayoutMediator.TabConfigurationStrategy() {
                     @Override
                     public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                         tab.setCustomView(createTabView(position));
                     }
                 }
         ).attach();
//         binding.tabLayout.removeAllTabs();

         binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
             @Override
             public void onTabSelected(TabLayout.Tab tab) {
                 updateTabColors(binding.tabLayout.getSelectedTabPosition());
             }

             @Override
             public void onTabUnselected(TabLayout.Tab tab) {

             }

             @Override
             public void onTabReselected(TabLayout.Tab tab) {

             }
         });

       /* binding.viewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                setToolBarTitle(position);
                if (position == 0) {
                    enableSliding(true);
                } else {
                    enableSliding(false);
                }

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });*/

        if ((getIntent().getStringExtra(Constants.TAG_ID) != null) &&
                (getIntent().getStringExtra(Constants.TAG_ID).equals(Constants.TAG_FOLLOWINGS))) {
            binding.viewpager.setCurrentItem(1);
        } else {
            binding.viewpager.setCurrentItem(0);
        }

        if (GetSet.getPremiumMember()!=null && GetSet.getPremiumMember().equals(Constants.TAG_FALSE))
            loadAd();


        if (LocaleManager.isRTL()) {
            binding.btnBack.setRotation(180);
        } else {
            binding.btnBack.setRotation(0);
        }

    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
//            MobileAds.initialize(this, AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
             binding.adView.adView.loadAd(adRequest);
             binding.adView.adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                }

                @Override
                public void onAdOpened() {
                    // Code to be executed when an ad opens an overlay that
                    // covers the screen.
                }

                @Override
                public void onAdClicked() {
                    // Code to be executed when the user clicks on an ad.
                }

                @Override
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                }
            });
        }
    }

    private void setToolBarTitle(int position) {
        if (position == 0) {
            if ( binding.shimmerLayout.isShimmerStarted()) {
                binding.shimmerLayout.stopShimmer();
            }
             binding.shimmerLayout.startShimmer();
             binding.txtTitle.setText(getString(R.string.fans_));
             binding.txtSubTitle.setText("");
            if (partnerId.equals(GetSet.getUserId())) {
                binding.txtSubTitle.setText(R.string.swipe_to_see_followings);
            } else {
                binding.txtSubTitle.setText(R.string.swipe_to_see_other_followings);
            }
            binding.txtSubTitle.setTextColor(getResources().getColor(R.color.colorWhite));
        } else {
            if ( binding.shimmerLayout.isShimmerStarted()) {
                binding.shimmerLayout.stopShimmer();
            }
             binding.shimmerLayout.startShimmer();
             binding.txtTitle.setText(getString(R.string.followings));
             binding.txtSubTitle.setText("");
            if (partnerId.equals(GetSet.getUserId())) {
                binding.txtSubTitle.setText(R.string.swipe_to_see_followers);
            } else {
                binding.txtSubTitle.setText(R.string.swipe_to_see_other_followers);
            }
            binding.txtSubTitle.setTextColor(getResources().getColor(R.color.colorWhite));
        }
    }



    public class ViewPagerAdapter extends FragmentStateAdapter {
        private static final int NUM_PAGES = 2;

        public ViewPagerAdapter(FragmentActivity fm) {
            super(fm);
        }

        @Override
        public int getItemCount() {
            return NUM_PAGES;
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            if (position == 0) {
                followersFragment = new FollowersFragment();
                Bundle bundle = new Bundle();
                bundle.putString(Constants.TAG_PARTNER_ID, partnerId);
                followersFragment.setArguments(bundle);
                return followersFragment;
            } else {
                followingsFragment = new FollowingsFragment();
                Bundle bundle = new Bundle();
                bundle.putString(Constants.TAG_PARTNER_ID, partnerId);
                followingsFragment.setArguments(bundle);
                return followingsFragment;
            }
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(this, binding.parentLay, NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        AppUtils.showSnack(this,  binding.parentLay, isConnected);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    public void enableSliding(boolean enable) {
        if (enable)
            slidrInterface.unlock();
        else
            slidrInterface.lock();
    }

    private void updateTabColors(int selectedPosition) {
        for (int i = 0; i < binding.tabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = binding.tabLayout.getTabAt(i);
            View customTabView = (tab != null) ? tab.getCustomView() : null;
            TextView tabText = (customTabView != null) ? customTabView.findViewById(R.id.tab_text) : null;

            if (tabText != null) {
                if (i == selectedPosition) {
                    tabText.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
                } else {
                    tabText.setTextColor(ContextCompat.getColor(this, R.color.gray_555));
                }
            }
        }
    }

//

    private View createTabView(int position) {
        List<String> Titlelist = Arrays.asList(getString(R.string.followers), getString(R.string.following));
        CustomTabItemBinding tabView = CustomTabItemBinding.inflate(LayoutInflater.from(this));
        tabView.tabSeparator.setVisibility(View.GONE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tabView.tabText.setTypeface(getResources().getFont(R.font.font_regular));
        }
        tabView.tabText.setText(Titlelist.get(position));

        if (position == binding.viewpager.getCurrentItem()) {
            tabView.tabText.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
        } else {
            tabView.tabText.setTextColor(ContextCompat.getColor(this, R.color.gray_555));
        }

        tabView.tabText.setOnClickListener(v -> {
            binding.viewpager.setCurrentItem(position);
            updateTabColors(position);
        });

        return tabView.getRoot();
    }

}
