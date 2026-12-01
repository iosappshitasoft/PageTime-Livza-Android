package com.cashgate.chobi.chobi;

import android.os.Bundle;
import android.util.Log;

import androidx.fragment.app.FragmentContainerView;

import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.home.HomeForYou;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.ScreenOffsetListener;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.Objects;

public class MultipleVideoActivity extends BaseFragmentActivity {

    private static final String TAG = MultipleVideoActivity.class.getSimpleName();
    FragmentContainerView fragmentContainer;
    private String type, videoId, tagId, comment_open = null, from = null;
    private int position = -1;
    private HomeForYou homeForYou;
    private SlidrInterface slidrInterface;

    int currentOffset=0;
    private final ScreenOffsetListener mScreenOffsetListener = visible -> {
        if (visible.equals("visible")) {
            slidrInterface.unlock();
        } else {
            slidrInterface.lock();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.multiple_video_activity);
        type = getIntent().getStringExtra(Constants.TAG_TYPE);
        Log.e(TAG, "type: "+type);
        videoId = getIntent().getStringExtra(Constants.TAG_VIDEO_ID);

        if (getIntent().hasExtra(Constants.TAG_TAGID)) {
            tagId = getIntent().getStringExtra(Constants.TAG_TAGID);
        }
        if (getIntent().hasExtra(Constants.TAG_FROM)) {
            from = getIntent().getStringExtra(Constants.TAG_FROM);
        }
        if (getIntent().hasExtra(Constants.TAG_POSITION)) {
            position = getIntent().getIntExtra(Constants.TAG_POSITION, -1);
        }
        if (getIntent().hasExtra(Constants.TAG_COMMENT_OPEN)) {
            comment_open = getIntent().getStringExtra(Constants.TAG_COMMENT_OPEN);
        }

        if (getIntent().hasExtra("offset")) {
            currentOffset = getIntent().getIntExtra("offset", 0);
        }

        fragmentContainer = findViewById(R.id.fragmentContainer);

        SlidrConfig config = new SlidrConfig.Builder()
                .primaryColor(getResources().getColor(R.color.colorBlack))
                .secondaryColor(getResources().getColor(R.color.colorBlack))
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        slidrInterface = Slidr.attach(this, config);

        Bundle bundle = new Bundle();
        bundle.putString(Constants.TAG_TYPE, type);
        bundle.putString(Constants.TAG_FROM, from != null ? from : Constants.TAG_VIDEO);
        if (comment_open != null) {
            bundle.putString(Constants.TAG_COMMENT_OPEN, Constants.TAG_COMMENT_OPEN);
        }
        bundle.putString(Constants.TAG_VIDEO_ID, videoId);
        bundle.putString(Constants.TAG_TAGID, tagId);
        bundle.putInt(Constants.TAG_POSITION, 1/*position*/);
        bundle.putInt("pos", position);
        bundle.putInt("offset", currentOffset);
        homeForYou = HomeForYou.newInstance(mScreenOffsetListener);
        homeForYou.setArguments(bundle);
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(false)
                .add(R.id.fragmentContainer, homeForYou)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (homeForYou != null && homeForYou.viewPager != null && homeForYou.viewPager.getCurrentItem() != 0) {
            homeForYou.viewPager.setCurrentItem(0);
        } else {
            getSupportFragmentManager().beginTransaction().remove(Objects.requireNonNull(getSupportFragmentManager().findFragmentById(R.id.fragmentContainer))).commit();
            super.onBackPressed();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
    }

}
