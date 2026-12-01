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
 * New Post compose screen opened from top "+" → Add New Post.
 */
public class CreatePostActivity extends AppCompatActivity {

    private static final String[] PRESET_URLS = {
            "https://picsum.photos/id/1015/600/600",
            "https://picsum.photos/id/1016/600/600",
            "https://picsum.photos/id/1025/600/600",
            "https://picsum.photos/id/1036/600/600",
            "https://picsum.photos/id/1040/600/600",
            "https://picsum.photos/id/1043/600/600"
    };

    private RoundedImageView media;
    private LinearLayout presets;
    private TextView txtAudience;
    private TextView txtLocation;
    private int selectedPreset;
    private int audienceType = SelectAudienceHelper.AUDIENCE_PUBLIC;
    private TextView selectedTag;
    private TextView selectedLocationChip;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);
        applyDarkChrome();

        media = findViewById(R.id.createPostMedia);
        presets = findViewById(R.id.createPostPresets);
        txtAudience = findViewById(R.id.txtAudience);
        txtLocation = findViewById(R.id.txtLocation);

        TextView tagged = findViewById(R.id.txtTaggedPeople);
        tagged.setText(getString(R.string.short_people_tagged, 3));

        findViewById(R.id.createPostClose).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        View.OnClickListener shareClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(CreatePostActivity.this, R.string.short_post_shared, Toast.LENGTH_SHORT).show();
                finish();
            }
        };
        findViewById(R.id.createPostShare).setOnClickListener(shareClick);
        findViewById(R.id.btnShareToFeed).setOnClickListener(shareClick);

        findViewById(R.id.rowAudience).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SelectAudienceHelper.show(CreatePostActivity.this, audienceType,
                        new SelectAudienceHelper.Listener() {
                            @Override
                            public void onAudienceSelected(int type, String label) {
                                audienceType = type;
                                txtAudience.setText(label);
                            }
                        });
            }
        });

        wireTags();
        wireLocations();
        buildPresets();
        selectPreset(0);
    }

    private void wireTags() {
        final TextView tagPageTime = findViewById(R.id.tagPageTime);
        final TextView tagAesthetic = findViewById(R.id.tagAesthetic);
        final TextView tagPhotography = findViewById(R.id.tagPhotography);
        final TextView tagCreative = findViewById(R.id.tagCreative);
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTag((TextView) v);
            }
        };
        tagPageTime.setOnClickListener(listener);
        tagAesthetic.setOnClickListener(listener);
        tagPhotography.setOnClickListener(listener);
        tagCreative.setOnClickListener(listener);
        selectTag(tagPageTime);
    }

    private void selectTag(TextView tag) {
        if (selectedTag != null) {
            selectedTag.setBackgroundResource(R.drawable.bg_create_chip);
            selectedTag.setTextColor(ContextCompat.getColor(this, R.color.short_create_accent));
        }
        selectedTag = tag;
        selectedTag.setBackgroundResource(R.drawable.bg_create_chip_selected);
        selectedTag.setTextColor(0xFFFFFFFF);
    }

    private void wireLocations() {
        final TextView locTokyo = findViewById(R.id.locTokyo);
        final TextView locSf = findViewById(R.id.locSf);
        final TextView locNy = findViewById(R.id.locNy);
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectLocationChip((TextView) v);
            }
        };
        locTokyo.setOnClickListener(listener);
        locSf.setOnClickListener(listener);
        locNy.setOnClickListener(listener);
        selectedLocationChip = locTokyo;
    }

    private void selectLocationChip(TextView chip) {
        if (selectedLocationChip != null) {
            selectedLocationChip.setBackgroundResource(R.drawable.bg_create_chip);
            selectedLocationChip.setTextColor(ContextCompat.getColor(this, R.color.short_create_accent));
        }
        selectedLocationChip = chip;
        selectedLocationChip.setBackgroundResource(R.drawable.bg_create_chip_selected);
        selectedLocationChip.setTextColor(0xFFFFFFFF);
        txtLocation.setText(chip.getText());
    }

    private void buildPresets() {
        presets.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < PRESET_URLS.length; i++) {
            final int index = i;
            View item = inflater.inflate(R.layout.item_create_thumb, presets, false);
            ImageView image = item.findViewById(R.id.thumbImage);
            View border = item.findViewById(R.id.thumbBorder);
            Glide.with(this).load(PRESET_URLS[i]).centerCrop().into(image);
            border.setVisibility(i == selectedPreset ? View.VISIBLE : View.GONE);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectPreset(index);
                }
            });
            presets.addView(item);
        }
    }

    private void selectPreset(int index) {
        selectedPreset = index;
        Glide.with(this)
                .load(PRESET_URLS[index])
                .centerCrop()
                .into(media);
        for (int i = 0; i < presets.getChildCount(); i++) {
            View child = presets.getChildAt(i);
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
