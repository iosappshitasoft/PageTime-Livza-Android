package com.app.pagetime.pagetime.home;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.app.pagetime.R;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * Dark "Select Audience" bottom sheet matching the create-flow mockup.
 */
public final class SelectAudienceHelper {

    public static final int AUDIENCE_PUBLIC = 0;
    public static final int AUDIENCE_FOLLOWERS = 1;
    public static final int AUDIENCE_CLOSE_FRIENDS = 2;
    public static final int AUDIENCE_ONLY_ME = 3;

    public interface Listener {
        void onAudienceSelected(int audienceType, @NonNull String label);
    }

    private SelectAudienceHelper() {
    }

    public static void show(@NonNull final Context context, int currentAudience,
                            @Nullable final Listener listener) {
        final BottomSheetDialog dialog = new BottomSheetDialog(context, R.style.Bottom_StreamDialog);
        final View sheet = LayoutInflater.from(context)
                .inflate(R.layout.bottom_sheet_select_audience, null);
        dialog.setContentView(sheet);

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                FrameLayout bottomSheet = dialog.findViewById(
                        com.google.android.material.R.id.design_bottom_sheet);
                if (bottomSheet == null) {
                    return;
                }
                bottomSheet.setBackgroundResource(android.R.color.transparent);
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setSkipCollapsed(true);
                behavior.setPeekHeight(BottomSheetBehavior.PEEK_HEIGHT_AUTO);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });

        final ImageView radioPublic = sheet.findViewById(R.id.radioPublic);
        final ImageView radioFollowers = sheet.findViewById(R.id.radioFollowers);
        final ImageView radioCloseFriends = sheet.findViewById(R.id.radioCloseFriends);
        final ImageView radioOnlyMe = sheet.findViewById(R.id.radioOnlyMe);

        updateRadios(currentAudience, radioPublic, radioFollowers, radioCloseFriends, radioOnlyMe);

        sheet.findViewById(R.id.btnCloseAudience).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        sheet.findViewById(R.id.audiencePublic).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectAndDismiss(dialog, listener, AUDIENCE_PUBLIC,
                        context.getString(R.string.short_public));
            }
        });
        sheet.findViewById(R.id.audienceFollowers).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectAndDismiss(dialog, listener, AUDIENCE_FOLLOWERS,
                        context.getString(R.string.short_followers_only));
            }
        });
        sheet.findViewById(R.id.audienceCloseFriends).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectAndDismiss(dialog, listener, AUDIENCE_CLOSE_FRIENDS,
                        context.getString(R.string.short_close_friends));
            }
        });
        sheet.findViewById(R.id.audienceOnlyMe).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectAndDismiss(dialog, listener, AUDIENCE_ONLY_ME,
                        context.getString(R.string.short_only_me));
            }
        });

        dialog.show();
    }

    private static void selectAndDismiss(BottomSheetDialog dialog, @Nullable Listener listener,
                                         int type, String label) {
        if (listener != null) {
            listener.onAudienceSelected(type, label);
        }
        dialog.dismiss();
    }

    private static void updateRadios(int selected, ImageView publicRadio, ImageView followers,
                                     ImageView closeFriends, ImageView onlyMe) {
        publicRadio.setImageResource(selected == AUDIENCE_PUBLIC
                ? R.drawable.ic_audience_radio_selected : R.drawable.ic_audience_radio_unselected);
        followers.setImageResource(selected == AUDIENCE_FOLLOWERS
                ? R.drawable.ic_audience_radio_selected : R.drawable.ic_audience_radio_unselected);
        closeFriends.setImageResource(selected == AUDIENCE_CLOSE_FRIENDS
                ? R.drawable.ic_audience_radio_selected : R.drawable.ic_audience_radio_unselected);
        onlyMe.setImageResource(selected == AUDIENCE_ONLY_ME
                ? R.drawable.ic_audience_radio_selected : R.drawable.ic_audience_radio_unselected);
    }
}
