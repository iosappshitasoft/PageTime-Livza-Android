package com.app.pagetime.pagetime.home;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.app.pagetime.R;
import com.bumptech.glide.Glide;
import com.google.android.material.transition.platform.MaterialArcMotion;
import com.google.android.material.transition.platform.MaterialContainerTransform;
import com.google.android.material.transition.platform.MaterialContainerTransformSharedElementCallback;
import com.makeramen.roundedimageview.RoundedImageView;

/**
 * Full-screen story viewer. Uses Material Container Transform on enter/return —
 * same motion pattern as Flutter's {@code animations} OpenContainer / container transform.
 */
public class StoryViewerActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_AVATAR = "extra_avatar";
    public static final String EXTRA_IS_LIVE = "extra_is_live";
    public static final String EXTRA_IS_OWN = "extra_is_own";
    public static final String EXTRA_TRANSITION_NAME = "extra_transition_name";
    public static final String TRANSITION_NAME = "story_container_transform";

    private ProgressBar storyProgress;
    private TextView storyDurationSec;
    private CountDownTimer timer;
    private long totalDuration = 30000; // 30 seconds
    private long remainingTime = 30000;
    private boolean isPaused = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setEnterSharedElementCallback(new MaterialContainerTransformSharedElementCallback());
        getWindow().setSharedElementEnterTransition(buildContainerTransform(true));
        getWindow().setSharedElementReturnTransition(buildContainerTransform(false));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story_viewer);

        View storyRoot = findViewById(R.id.storyRoot);
        String transitionName = getIntent().getStringExtra(EXTRA_TRANSITION_NAME);
        if (transitionName == null || transitionName.isEmpty()) {
            transitionName = TRANSITION_NAME;
        }
        storyRoot.setTransitionName(transitionName);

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
        View storyMessageBar = findViewById(R.id.storyMessageBar);
        final EditText storyMessageInput = findViewById(R.id.storyMessageInput);
        ImageView storySend = findViewById(R.id.storySend);

        storyClose.setOnClickListener(v -> finishAfterTransition());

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
            Glide.with(this)
                    .load("https://picsum.photos/id/1035/1080/1920")
                    .centerCrop()
                    .into(storyImage);
        }

        storyMessageBar.setVisibility(View.VISIBLE);
        storyMessageInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                pauseTimer();
            } else {
                resumeTimer();
            }
        });
        storyMessageInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN)) {
                sendStoryMessage(storyMessageInput);
                return true;
            }
            return false;
        });
        storySend.setOnClickListener(v -> sendStoryMessage(storyMessageInput));

        startTimer(totalDuration);

        storyTouchZone.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (storyMessageInput.hasFocus()) {
                        storyMessageInput.clearFocus();
                    }
                    pauseTimer();
                    return true;
                case MotionEvent.ACTION_UP:
                    resumeTimer();
                    return true;
            }
            return false;
        });
    }

    private void sendStoryMessage(EditText input) {
        CharSequence text = input.getText();
        if (text == null || TextUtils.isEmpty(text.toString().trim())) {
            return;
        }
        input.setText("");
        input.clearFocus();
        Toast.makeText(this, R.string.short_story_message_sent, Toast.LENGTH_SHORT).show();
        resumeTimer();
    }

    private MaterialContainerTransform buildContainerTransform(boolean entering) {
        MaterialContainerTransform transform = new MaterialContainerTransform();
        transform.addTarget(R.id.storyRoot);
        transform.setAllContainerColors(Color.BLACK);
        transform.setScrimColor(Color.BLACK);
        transform.setDuration(entering ? 380L : 300L);
        transform.setPathMotion(new MaterialArcMotion());
        transform.setInterpolator(new FastOutSlowInInterpolator());
        transform.setFadeMode(MaterialContainerTransform.FADE_MODE_IN);
        transform.setFitMode(MaterialContainerTransform.FIT_MODE_AUTO);
        return transform;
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
                finishAfterTransition();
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
    public void onBackPressed() {
        finishAfterTransition();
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
