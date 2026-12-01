package com.cashgate.chobi.Zego;

import android.os.Bundle;
import android.util.TypedValue;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.game.GameScreenShareFragment;
import com.cashgate.chobi.Zego.liveaudioroom.AudioRoomListFragment;
import com.cashgate.chobi.chobi.BaseActivity;
import com.google.android.material.divider.MaterialDivider;

public class ChooseLiveTypeActivity extends BaseActivity {

    private static final int TAB_LIVE = 0;
    private static final int TAB_AUDIO = 1;
    private static final int TAB_GAME = 2;

    private ViewPager2 viewPager;
    private TextView btnLive;
    private TextView btnAudio;
    private TextView btnGame;
    private MaterialDivider divLive;
    private MaterialDivider divAudio;
    private MaterialDivider divGame;

    private int colorPrimary;
    private int colorWhite;
    private int underlineSelectedPx;
    private int underlineUnselectedPx;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_live_type);

        colorPrimary = ContextCompat.getColor(this, R.color.colorPrimary);
        colorWhite = ContextCompat.getColor(this, R.color.white);
        underlineSelectedPx = dpToPx(4f);
        underlineUnselectedPx = dpToPx(2f);

        viewPager = findViewById(R.id.fragment_home_viewpager);
        ImageView backBtn = findViewById(R.id.choose_live_back);
        backBtn.setOnClickListener(v -> finish());

        btnLive = findViewById(R.id.btnlive);
        btnAudio = findViewById(R.id.btnAudio);
        btnGame = findViewById(R.id.btnGame);
        divLive = findViewById(R.id.forYouDiv);
        divAudio = findViewById(R.id.Audio);
        divGame = findViewById(R.id.Game);

        LinearLayout colLive = findViewById(R.id.tab_column_live);
        LinearLayout colAudio = findViewById(R.id.tab_column_audio);
        LinearLayout colGame = findViewById(R.id.tab_column_game);

        viewPager.setAdapter(new ChooseLiveTypePagerAdapter(this));
        viewPager.setOffscreenPageLimit(2);
        // Disable ViewPager2 Side swipe navigation; tabs control pages.
        viewPager.setUserInputEnabled(false);

        colLive.setOnClickListener(v -> selectTab(TAB_LIVE, true));
        colAudio.setOnClickListener(v -> selectTab(TAB_AUDIO, true));
        colGame.setOnClickListener(v -> selectTab(TAB_GAME, true));

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                applyTabVisuals(position);
            }
        });

        applyTabVisuals(viewPager.getCurrentItem());

    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    private void selectTab(int index, boolean smoothScroll) {
        viewPager.setCurrentItem(index, smoothScroll);
        applyTabVisuals(index);
    }

    private void applyTabVisuals(int selectedIndex) {
        setTabSelected(btnLive, divLive, selectedIndex == TAB_LIVE);
        setTabSelected(btnAudio, divAudio, selectedIndex == TAB_AUDIO);
        setTabSelected(btnGame, divGame, selectedIndex == TAB_GAME);
    }

    private void setTabSelected(TextView title, MaterialDivider underline, boolean selected) {
        title.setTextColor(selected ? colorPrimary : colorWhite);
        underline.setDividerColor(selected ? colorPrimary : colorWhite);
        underline.setDividerThickness(selected ? underlineSelectedPx : underlineUnselectedPx);
    }

    private int dpToPx(float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()));
    }

    private static class ChooseLiveTypePagerAdapter extends FragmentStateAdapter {

        ChooseLiveTypePagerAdapter(@NonNull FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case TAB_AUDIO:
                    return AudioRoomListFragment.newInstance("", "");
                case TAB_GAME:
                    return GameScreenShareFragment.newInstance("", "");
                case TAB_LIVE:
                default:
                    return ChoosePkLiveListFragment.newInstance("", "");
            }
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }

}
