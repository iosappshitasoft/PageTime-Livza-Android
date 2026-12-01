package com.app.pagetime.pagetime.home;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.app.pagetime.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

public class StoryViewerActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_AVATAR = "extra_avatar";
    public static final String EXTRA_IS_LIVE = "extra_is_live";
    public static final String EXTRA_IS_OWN = "extra_is_own";

    private ProgressBar storyProgress;
    private TextView storyDurationSec;
    private CountDownTimer timer;
    private long totalDuration = 30000; // 30 seconds
    private long remainingTime = 30000;
    private boolean isPaused = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story_viewer);

        String username = getIntent().getStringExtra(EXTRA_NAME);
        String avatarUrl = getIntent().getStringExtra(EXTRA_AVATAR);
        boolean isLive = getIntent().getBooleanExtra(EXTRA_IS_LIVE, false);
        boolean isOwn = getIntent().getBooleanExtra(EXTRA_IS_OWN, false);

        ImageView storyImage = findViewById(R.id.storyImage);
        RoundedImageView storyAvatar = findViewById(R.id.storyAvatar);
        TextView storyUsername = findViewById(R.id.storyUsername);
        TextView storyLiveBadge = findViewById(R.id.storyLiveBadge);
        TextView storyTime = findViewById(R.id.storyTime);
        storyDurationSec = findViewById(R.id.storyDurationSec);
        storyProgress = findViewById(R.id.storyProgress);
        ImageView storyClose = findViewById(R.id.storyClose);
        View storyTouchZone = findViewById(R.id.storyTouchZone);

        storyClose.setOnClickListener(v -> finish());

        if (isOwn) {
            storyUsername.setText("Your Story");
            storyTime.setText("Just now");
            storyAvatar.setImageResource(R.drawable.logo_app);
            Glide.with(this)
                    .load("https://picsum.photos/id/1018/1080/1920")
                    .centerCrop()
                    .into(storyImage);
        } else {
            storyUsername.setText(username != null ? username : "Story");
            storyTime.setText(isLive ? "Live now" : "2 hours ago");
            if (avatarUrl != null) {
                Glide.with(this).load(avatarUrl).circleCrop().into(storyAvatar);
            }
            storyLiveBadge.setVisibility(isLive ? View.VISIBLE : View.GONE);
            // Load scenic story photo
            Glide.with(this)
                    .load("https://picsum.photos/id/1035/1080/1920")
                    .centerCrop()
                    .into(storyImage);
        }

        startTimer(totalDuration);

        // Pause on touch and hold, resume on release, tap to finish
        storyTouchZone.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    pauseTimer();
                    return true;
                case MotionEvent.ACTION_UP:
                    resumeTimer();
                    return true;
            }
            return false;
        });
    }

    private void startTimer(long duration) {
        if (timer != null) {
            timer.cancel();
        }
        timer = new CountDownTimer(duration, 50) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingTime = millisUntilFinished;
                long elapsed = totalDuration - millisUntilFinished;
                int progress = (int) ((elapsed * 1000) / totalDuration);
                storyProgress.setProgress(progress);
                int sec = (int) (millisUntilFinished / 1000);
                storyDurationSec.setText(sec + "s");
            }

            @Override
            public void onFinish() {
                storyProgress.setProgress(1000);
                storyDurationSec.setText("0s");
                finish();
            }
        }.start();
    }

    private void pauseTimer() {
        if (timer != null) {
            timer.cancel();
            isPaused = true;
        }
    }

    private void resumeTimer() {
        if (isPaused) {
            isPaused = false;
            startTimer(remainingTime);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        pauseTimer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isPaused) {
            resumeTimer();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}
