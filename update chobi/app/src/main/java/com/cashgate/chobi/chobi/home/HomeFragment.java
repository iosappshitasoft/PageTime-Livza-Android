package com.cashgate.chobi.chobi.home;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.SwipeInterface;
import com.cashgate.chobi.Zego.Screenshare.CheckShareScreen;
import com.cashgate.chobi.Zego.Screenshare.ScreenSharingActivity;
import com.cashgate.chobi.Zego.game.GameScreenShareFragment;
import com.cashgate.chobi.Zego.liveaudioroom.AudioRoomListFragment;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.callback.ScreenOffsetListener;
import com.google.android.material.divider.MaterialDivider;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import timber.log.Timber;


public class HomeFragment extends Fragment implements SwipeInterface {

    private static final String TAG = HomeFragment.class.getSimpleName();
    ApiInterface apiInterface;
    private Context context;
    LinearLayout tabLayout;
    public ViewPager2 homeFragViewPager;
    AppUtils appUtils;
    private int previousPosition = 0;
    public HomeFollowing homeFollowing;
    public AudioRoomListFragment audioRoomListFragment;
    public GameScreenShareFragment gameScreenShareFragment;
    public HomeForYou homeForYou;
    BottomNavigationView bottomNavigation;
    TextView tvForYou, tvFollowing, btnAudio , btnGame;
    MaterialDivider followingDiv, ForYouDiv, ForAudio , ForGame;
    private static int PAGER_COUNT = 4;

    private final ScreenOffsetListener mScreenOffsetListener = visible -> {
        if (visible.equals("visible")) {
            bottomNavigation.setVisibility(View.VISIBLE);
            tabLayout.setVisibility(View.VISIBLE);
        } else {
            bottomNavigation.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
        }
    };

    @Override
    public void onStart() {
        super.onStart();
    }

    public HomeFragment() {
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(R.layout.fragment_home, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        initView(rootView);
        appUtils = new AppUtils(getActivity());
        bottomNavigation = rootView.findViewById(R.id.bottom_navigation);
        return rootView;
    }

    @Override
    public void setTargetFragment(@Nullable Fragment fragment, int requestCode) {
        super.setTargetFragment(fragment, requestCode);
    }

    @Override
    public void onPrimaryNavigationFragmentChanged(boolean isPrimaryNavigationFragment) {
        super.onPrimaryNavigationFragmentChanged(isPrimaryNavigationFragment);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initView(View rootView) {

        tabLayout = rootView.findViewById(R.id.tabLayout);
        tvForYou = rootView.findViewById(R.id.btnRecent);
        btnAudio = rootView.findViewById(R.id.btnAudio);
        btnGame = rootView.findViewById(R.id.btnGame);
        ForAudio = rootView.findViewById(R.id.Audio);
        ForGame = rootView.findViewById(R.id.Game);
        ForYouDiv = rootView.findViewById(R.id.forYouDiv);
        followingDiv = rootView.findViewById(R.id.followingDiv);
        tvFollowing = rootView.findViewById(R.id.btnFollowings);
        homeFragViewPager = rootView.findViewById(R.id.fragment_home_viewpager);

//        homeFragViewPager.setPageTransformer(new ZoomInTransformer());
        homeFragViewPager.setUserInputEnabled(false);

        tvForYou.setOnClickListener(view -> {
            if (homeForYou != null && homeForYou.getForYouVideoFragment() != null && homeFollowing.getFollowingVideoFragment() != null) {
                if (GetSet.isLogged()) {
                    homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setPlayControl(false);
                    homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setExoPlayView(View.GONE);
                }
                homeFragViewPager.setCurrentItem(0);
                homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setExoPlayView(View.VISIBLE);
                homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(true);
            }
        });


        tvFollowing.setOnClickListener(view -> {
            if (GetSet.isLogged()) {
                if (homeForYou != null && homeForYou.getForYouVideoFragment() != null && homeFollowing.getFollowingVideoFragment() != null) {
                    homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
                    homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.playVideo(false);
                    homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setExoPlayView(View.GONE);
                    homeFragViewPager.setCurrentItem(1);
                    homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setPlayControl(true);
                    homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setExoPlayView(View.VISIBLE);
                }
            } else {
                CommonFun.INSTANCE.showLoginBottomsheet(
                        context,
                        getParentFragmentManager(),
                        TAG,
                        new Function0<Unit>() {
                            @Override
                            public Unit invoke() {
                                Log.e(TAG, "invoke: ::::::Login HomeFrag1");
                                return null;
                            }
                        }
                );
            }
        });

        btnAudio.setOnClickListener(view -> {
            if (GetSet.isLogged()) {
                if (homeForYou != null && homeForYou.getForYouVideoFragment() != null && homeFollowing.getFollowingVideoFragment() != null) {
                    stopHomeFeedAudioAndHidePlayers();
                    homeFragViewPager.setCurrentItem(2);
                }
            } else {
                CommonFun.INSTANCE.showLoginBottomsheet(
                        context,
                        getParentFragmentManager(),
                        TAG,
                        new Function0<Unit>() {
                            @Override
                            public Unit invoke() {
                                Log.e(TAG, "invoke: ::::::Login HomeFrag1");
                                return null;
                            }
                        }
                );
            }
        });

        btnGame.setOnClickListener(view -> {
            /* Intent intent = new Intent(requireContext(), ScreenSharingActivity.class);
            startActivity(intent);*/
            if (GetSet.isLogged()) {
                if (homeForYou != null && homeForYou.getForYouVideoFragment() != null && homeFollowing.getFollowingVideoFragment() != null) {
                    // IMPORTANT: hiding the view is not enough; we must actually stop the players
                    // otherwise audio keeps playing behind the Game screen.
                    stopHomeFeedAudioAndHidePlayers();
                    homeFragViewPager.setCurrentItem(3);
                }
            } else {
                CommonFun.INSTANCE.showLoginBottomsheet(
                        context,
                        getParentFragmentManager(),
                        TAG,
                        () -> {
                            Log.e(TAG, "Login Game");
                            return null;
                        }
                );
            }
        });

        HomePagerAdapter pagerAdapter = new HomePagerAdapter(mScreenOffsetListener);
        homeFragViewPager.setAdapter(pagerAdapter);
        homeFragViewPager.setOffscreenPageLimit(1);

        homeFragViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                Log.e("pppp", "onPageScrolled: " + position);

                if (previousPosition == 0) {
                    if (positionOffset > 1) {

                    } else {
                        ForYouDiv.setDividerThickness(6);
                        ForYouDiv.setDividerColor(getResources().getColor(R.color.colorPrimary));
                        ForAudio.setDividerThickness(2);
                        ForAudio.setDividerColor(getResources().getColor(R.color.colorWhite));
                        ForGame.setDividerThickness(2);
                        ForGame.setDividerColor(getResources().getColor(R.color.colorWhite));
                        btnAudio.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        btnGame.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        followingDiv.setDividerThickness(2);
                        followingDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                        tvForYou.setTextColor(context.getResources().getColor(R.color.colorPrimary));
                        tvFollowing.setTextColor(context.getResources().getColor(R.color.colorWhite));

                    }
                } else if (previousPosition == 1) {
                    if (positionOffset > 1) {

                    } else {
                        followingDiv.setDividerThickness(6);
                        followingDiv.setDividerColor(getResources().getColor(R.color.colorPrimary));
                        ForYouDiv.setDividerThickness(2);
                        ForYouDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                        ForAudio.setDividerThickness(2);
                        ForAudio.setDividerColor(getResources().getColor(R.color.colorWhite));
                        ForGame.setDividerThickness(2);
                        ForGame.setDividerColor(getResources().getColor(R.color.colorWhite));
                        tvForYou.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        btnAudio.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        btnGame.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        tvFollowing.setTextColor(context.getResources().getColor(R.color.colorPrimary));
                    }
                } else if (previousPosition == 2) {
                    if (positionOffset > 1) {

                    } else {
                        ForAudio.setDividerThickness(6);
                        ForAudio.setDividerColor(getResources().getColor(R.color.colorPrimary));
                        ForGame.setDividerThickness(2);
                        ForGame.setDividerColor(getResources().getColor(R.color.colorWhite));
                        ForYouDiv.setDividerThickness(2);
                        ForYouDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                        followingDiv.setDividerThickness(2);
                        followingDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                        tvFollowing.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        tvForYou.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        btnAudio.setTextColor(context.getResources().getColor(R.color.colorPrimary));
                        btnGame.setTextColor(context.getResources().getColor(R.color.colorWhite));
                    }
                }else{
                    if (positionOffset > 1) {

                    } else {
                        ForGame.setDividerThickness(6);
                        ForGame.setDividerColor(getResources().getColor(R.color.colorPrimary));
                        ForAudio.setDividerThickness(2);
                        ForAudio.setDividerColor(getResources().getColor(R.color.colorWhite));
                        ForYouDiv.setDividerThickness(2);
                        ForYouDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                        followingDiv.setDividerThickness(2);
                        followingDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                        tvFollowing.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        tvForYou.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        btnAudio.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        btnGame.setTextColor(context.getResources().getColor(R.color.colorPrimary));
                    }
                }
            }

            //new
            @Override
            public void onPageSelected(int position) {

              //  resetTabs(); // 👈 important

                if (position == 0) {

                    ForYouDiv.setDividerThickness(6);
                    ForYouDiv.setDividerColor(getResources().getColor(R.color.colorPrimary));
                    tvForYou.setTextColor(getResources().getColor(R.color.colorPrimary));

                } else if (position == 1) {

                    if (GetSet.isLogged()) {
                        followingDiv.setDividerThickness(6);
                        followingDiv.setDividerColor(getResources().getColor(R.color.colorPrimary));
                        tvFollowing.setTextColor(getResources().getColor(R.color.colorPrimary));
                    }

                } else if (position == 2) { //  AUDIO

                    ForAudio.setDividerThickness(6);
                    ForAudio.setDividerColor(getResources().getColor(R.color.colorPrimary));
                    btnAudio.setTextColor(getResources().getColor(R.color.colorPrimary));

                } else if (position == 3) { //  GAME

                    ForGame.setDividerThickness(6);
                    ForGame.setDividerColor(getResources().getColor(R.color.colorPrimary));
                    btnGame.setTextColor(getResources().getColor(R.color.colorPrimary));
                    // Entering Game tab: ensure feed audio is stopped.
                    stopHomeFeedAudioAndHidePlayers();
                }

                previousPosition = position;
            }

            //old
           /* @Override
            public void onPageSelected(int position) {


                if (position == 0) {
                    Log.e(TAG, "onPageSelected: ::::crash issue 1");
                    ForYouDiv.setDividerThickness(6);
                    ForYouDiv.setDividerColor(getResources().getColor(R.color.colorPrimary));
                    followingDiv.setDividerThickness(2);
                    followingDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                    tvForYou.setTextColor(context.getResources().getColor(R.color.colorPrimary));
                    tvFollowing.setTextColor(context.getResources().getColor(R.color.colorWhite));
                } else if (position == 1) {
                    Log.e(TAG, "onPageSelected: ::::crash issue 2");
                    if (GetSet.isLogged()) {
                        Log.e(TAG, "onPageSelected: ::::crash issue 3");
                        followingDiv.setDividerThickness(6);
                        followingDiv.setDividerColor(getResources().getColor(R.color.colorPrimary));
                        ForYouDiv.setDividerThickness(2);
                        ForYouDiv.setDividerColor(getResources().getColor(R.color.colorWhite));
                        tvForYou.setTextColor(context.getResources().getColor(R.color.colorWhite));
                        tvFollowing.setTextColor(context.getResources().getColor(R.color.colorPrimary));
                    } else {
                        Log.e(TAG, "onPageSelected: ::::crash issue 4");
                        CommonFun.INSTANCE.showLoginBottomsheet(
                                context,
                                getParentFragmentManager(),
                                TAG,
                                new Function0<Unit>() {
                                    @Override
                                    public Unit invoke() {
                                        Log.e(TAG, "invoke: ::::::Login HomeFrag2");
                                        return null;
                                    }
                                }
                        );
                    }
                }

                previousPosition = position;

            }*/

            @Override
            public void onPageScrollStateChanged(int state) {

            }


        });


    }

    private void stopHomeFeedAudioAndHidePlayers() {
        try {
            if (homeForYou != null && homeForYou.getForYouVideoFragment() != null
                    && homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou != null) {
                homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
                homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.playVideo(false);
                homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setExoPlayView(View.GONE);
            }
        } catch (Exception e) {
            Log.w(TAG, "stopHomeFeedAudio: ForYou: " + e.getMessage());
        }
        try {
            if (homeFollowing != null && homeFollowing.getFollowingVideoFragment() != null
                    && homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView != null) {
                homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setPlayControl(false);
                homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.playVideo(false);
                homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setExoPlayView(View.GONE);
            }
        } catch (Exception e) {
            Log.w(TAG, "stopHomeFeedAudio: Following: " + e.getMessage());
        }
    }

    @Override
    public void onSwipe(String type) {
        Toast.makeText(context, "" + type, Toast.LENGTH_SHORT).show();
    }


    public class HomePagerAdapter extends FragmentStateAdapter {
        private final ScreenOffsetListener mScreenOffsetListener;


        public HomePagerAdapter(ScreenOffsetListener screenOffsetListener) {
            super(HomeFragment.this);
            this.mScreenOffsetListener = screenOffsetListener;
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            Timber.d("getItem: %d", position);

            switch (position) {
                case 0:
                default: {
                    Log.e(TAG, "onPageSelected: ::::crash issue 5");
                    homeForYou = HomeForYou.newInstance(mScreenOffsetListener);
                    Bundle bundle = new Bundle();
                    bundle.putString(Constants.TAG_TYPE, Constants.TAG_FOR_YOU);
                    bundle.putString(Constants.TAG_VIDEO_ID, null);
                    bundle.putString(Constants.TAG_TAGID, null);
                    homeForYou.setArguments(bundle);
                    return homeForYou;

                }
                case 1: {
                    homeFollowing = HomeFollowing.newInstance(mScreenOffsetListener);
                    Bundle bundle = new Bundle();
                    bundle.putString(Constants.TAG_TYPE, Constants.TAG_FOLLOWING);
                    bundle.putString(Constants.TAG_VIDEO_ID, null);
                    bundle.putString(Constants.TAG_TAGID, null);
                    homeFollowing.setArguments(bundle);
                    return homeFollowing;
                }
                case 2: {
                    audioRoomListFragment = AudioRoomListFragment.newInstance("", "");
                    return audioRoomListFragment;
                }

                case 3: {
                    gameScreenShareFragment = GameScreenShareFragment.newInstance("", "");
                    return gameScreenShareFragment;
                }
            }
        }

        @Override
        public int getItemCount() {
            return PAGER_COUNT;
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }


    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        try {
            pauseVideoPlayed();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pauseVideoPlayed() {
        try {
            if (homeFragViewPager != null && homeFragViewPager.getCurrentItem() == 0) {
                Log.e(TAG, "onPageSelected: ::::crash issue 9");
                if (homeForYou != null)
                    homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
            } else if (homeFragViewPager != null && homeFragViewPager.getCurrentItem() == 1) {
                Log.e(TAG, "onPageSelected: ::::crash issue 10");
                if (GetSet.isLogged()) {
                    Log.e(TAG, "onPageSelected: ::::crash issue 11");
                    if (homeFollowing != null)
                        homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setPlayControl(false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
