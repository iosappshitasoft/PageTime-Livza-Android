package com.app.pagetime.pagetime.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.app.pagetime.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

/**
 * Story compose screen opened from top "+" (Add New Story) or Your Story.
 */
public class CreateStoryActivity extends AppCompatActivity {

    private static final String[] PRESET_URLS = {
            "https://picsum.photos/id/1015/800/1400",
            "https://picsum.photos/id/1016/800/1400",
            "https://picsum.photos/id/1025/800/1400",
            "https://picsum.photos/id/1036/800/1400",
            "https://picsum.photos/id/1040/800/1400",
            "https://picsum.photos/id/1043/800/1400"
    };

    private RoundedImageView preview;
    private LinearLayout thumbs;
    private TextView audienceLabel;
    private int selectedPreset;
    private int audienceType = SelectAudienceHelper.AUDIENCE_PUBLIC;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_story);
        applyDarkChrome();

        preview = findViewById(R.id.createStoryPreview);
        thumbs = findViewById(R.id.createStoryThumbs);
        audienceLabel = findViewById(R.id.btnYourStoryAudience);

        findViewById(R.id.createStoryClose).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        findViewById(R.id.btnYourStory).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAudienceSheet();
            }
        });

        findViewById(R.id.btnCloseFriends).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                audienceType = SelectAudienceHelper.AUDIENCE_CLOSE_FRIENDS;
                audienceLabel.setText(R.string.short_close_friends);
                Toast.makeText(CreateStoryActivity.this, R.string.short_story_shared, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        findViewById(R.id.btnStoryNext).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(CreateStoryActivity.this, R.string.short_story_shared, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        buildThumbs();
        selectPreset(0);
    }

    private void openAudienceSheet() {
        SelectAudienceHelper.show(this, audienceType, new SelectAudienceHelper.Listener() {
            @Override
            public void onAudienceSelected(int type, String label) {
                audienceType = type;
                if (type == SelectAudienceHelper.AUDIENCE_CLOSE_FRIENDS) {
                    audienceLabel.setText(R.string.short_close_friends);
                } else if (type == SelectAudienceHelper.AUDIENCE_ONLY_ME) {
                    audienceLabel.setText(R.string.short_private);
                } else {
                    audienceLabel.setText(label);
                }
            }
        });
    }

    private void buildThumbs() {
        thumbs.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < PRESET_URLS.length; i++) {
            final int index = i;
            View item = inflater.inflate(R.layout.item_create_thumb, thumbs, false);
            ImageView image = item.findViewById(R.id.thumbImage);
            View border = item.findViewById(R.id.thumbBorder);
            Glide.with(this).load(PRESET_URLS[i]).centerCrop().into(image);
            border.setVisibility(i == selectedPreset ? View.VISIBLE : View.GONE);
            item.setTag(border);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectPreset(index);
                }
            });
            thumbs.addView(item);
        }
    }

    private void selectPreset(int index) {
        selectedPreset = index;
        Glide.with(this)
                .load(PRESET_URLS[index])
                .centerCrop()
                .into(preview);
        for (int i = 0; i < thumbs.getChildCount(); i++) {
            View child = thumbs.getChildAt(i);
            View border = child.findViewById(R.id.thumbBorder);
            if (border != null) {
                border.setVisibility(i == index ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void applyDarkChrome() {
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.short_create_screen_bg));
        getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.short_create_screen_bg));
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                getWindow(), getWindow().getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }
    }
}
