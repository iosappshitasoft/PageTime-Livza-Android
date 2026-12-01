package com.app.pagetime.pagetime.ZegoLivestream;

import android.graphics.Typeface;
import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.app.pagetime.R;

public class ReadyLiveAgreeActivity extends AppCompatActivity {

    private CheckBox cbAgree;
    private Button btnGotIt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ready_live_agree);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, windowInsets) -> {
                Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
                v.setPadding(
                        systemBars.left,
                        systemBars.top,
                        systemBars.right,
                        systemBars.bottom
                );
                return windowInsets;
            });
        }

        ImageButton btnClose = findViewById(R.id.btnClose);
        cbAgree = findViewById(R.id.cbAgree);
        btnGotIt = findViewById(R.id.btnGotIt);
        TextView txtAgree = findViewById(R.id.txtAgree);

        bindGuideline(
                R.id.itemRespect,
                R.drawable.ic_ready_live_community,
                R.string.ready_live_guideline_respect_title,
                R.string.ready_live_guideline_respect_desc);
        bindGuideline(
                R.id.itemAdult,
                R.drawable.ic_ready_live_adult,
                R.string.ready_live_guideline_adult_title,
                R.string.ready_live_guideline_adult_desc);
        bindGuideline(
                R.id.itemHarassment,
                R.drawable.ic_ready_live_harassment,
                R.string.ready_live_guideline_harassment_title,
                R.string.ready_live_guideline_harassment_desc);
        bindGuideline(
                R.id.itemIllegal,
                R.drawable.ic_ready_live_illegal,
                R.string.ready_live_guideline_illegal_title,
                R.string.ready_live_guideline_illegal_desc);
        bindGuideline(
                R.id.itemMinors,
                R.drawable.ic_ready_live_minors,
                R.string.ready_live_guideline_minors_title,
                R.string.ready_live_guideline_minors_desc);

        setupAgreeText(txtAgree);
        updateGotItState(cbAgree.isChecked());

        cbAgree.setOnCheckedChangeListener((buttonView, isChecked) -> updateGotItState(isChecked));

        btnClose.setOnClickListener(v -> finish());

        btnGotIt.setOnClickListener(v -> {
            if (!cbAgree.isChecked()) {
                Toast.makeText(this, R.string.ready_live_agree_text, Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(ReadyLiveAgreeActivity.this, GoLiveActivity.class));
            finish();
        });
    }

    private void bindGuideline(
            int includeId,
            @DrawableRes int iconRes,
            @StringRes int titleRes,
            @StringRes int descRes) {
        View item = findViewById(includeId);
        ImageView icon = item.findViewById(R.id.imgGuidelineIcon);
        TextView title = item.findViewById(R.id.txtGuidelineTitle);
        TextView desc = item.findViewById(R.id.txtGuidelineDesc);
        icon.setImageResource(iconRes);
        title.setText(titleRes);
        desc.setText(descRes);
    }

    private void setupAgreeText(TextView txtAgree) {
        String full = getString(R.string.ready_live_agree_text);
        String community = getString(R.string.ready_live_agree_community_guidelines);
        String policy = getString(R.string.ready_live_agree_live_streaming_policy);

        SpannableString spannable = new SpannableString(full);
        int white = ContextCompat.getColor(this, R.color.white);

        applyBoldLink(spannable, full, community, white, () -> {
            // Hook Community Guidelines screen/url when available
        });
        applyBoldLink(spannable, full, policy, white, () -> {
            // Hook Live Streaming Policy screen/url when available
        });

        txtAgree.setText(spannable);
        txtAgree.setMovementMethod(LinkMovementMethod.getInstance());
        txtAgree.setHighlightColor(ContextCompat.getColor(this, android.R.color.transparent));
    }

    private void applyBoldLink(
            SpannableString spannable,
            String full,
            String target,
            int color,
            Runnable onClick) {
        int start = full.indexOf(target);
        if (start < 0) {
            return;
        }
        int end = start + target.length();
        spannable.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                onClick.run();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                ds.setColor(color);
                ds.setTypeface(Typeface.DEFAULT_BOLD);
            }
        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void updateGotItState(boolean enabled) {
        btnGotIt.setEnabled(enabled);
        btnGotIt.setAlpha(enabled ? 1f : 0.45f);
    }
}
