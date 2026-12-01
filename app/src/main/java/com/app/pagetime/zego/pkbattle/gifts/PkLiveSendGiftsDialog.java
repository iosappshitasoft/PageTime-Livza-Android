package com.app.pagetime.zego.pkbattle.gifts;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.AppDefaultResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.Gift;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.Constants;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * iOS-matching Gifts bottom sheet. Loads {@code gifts} from appdefaults and lets the user pick one.
 * Insufficient diamonds → warning + disabled send (same as iOS screenshot).
 */
public final class PkLiveSendGiftsDialog {

    private static final String TAG = "PkLiveSendGifts";
    /** Match iOS gifts list endpoint used by host/viewer live. */
    private static final String PLATFORM_ANDOID = "android";

    public interface OnSendGiftListener {
        void onSendGift(@NonNull Gift gift);
    }

    /** Optional: prefetch selected gift MP4 while sheet is open. */
    public interface OnGiftSelectedListener {
        void onGiftSelected(@NonNull Gift gift);
    }

    private PkLiveSendGiftsDialog() {
    }

    public static void show(@NonNull Activity activity, @Nullable OnSendGiftListener listener) {
        show(activity, listener, null);
    }

    public static void show(@NonNull Activity activity,
                            @Nullable OnSendGiftListener listener,
                            @Nullable OnGiftSelectedListener selectedListener) {
        if (activity.isFinishing()) {
            return;
        }
        try {
            View sheet = LayoutInflater.from(activity).inflate(R.layout.dialog_pk_send_gifts, null, false);
            BottomSheetDialog dialog = new BottomSheetDialog(activity, R.style.Bottom_PkStreamerSettings);
            dialog.setContentView(sheet);

            TextView txtGems = sheet.findViewById(R.id.txtGemsBalance);
            RecyclerView rvGifts = sheet.findViewById(R.id.rvGifts);
            ProgressBar progress = sheet.findViewById(R.id.progressGifts);
            TextView txtEmpty = sheet.findViewById(R.id.txtGiftsEmpty);
            View layInsufficient = sheet.findViewById(R.id.layGiftInsufficient);
            TextView txtInsufficient = sheet.findViewById(R.id.txtGiftInsufficient);
            LinearLayout btnSend = sheet.findViewById(R.id.btnSendGift);
            TextView txtSendBtn = sheet.findViewById(R.id.txtSendGiftBtn);
            ImageView imgSendDiamond = sheet.findViewById(R.id.imgSendGiftDiamond);

            final long[] gemsBalance = {
                    GetSet.getGems() != null ? GetSet.getGems() : 0L
            };
            if (txtGems != null) {
                txtGems.setText(String.valueOf(gemsBalance[0]));
            }

            PkLiveSendGiftsAdapter adapter = new PkLiveSendGiftsAdapter();
            if (rvGifts != null) {
                rvGifts.setLayoutManager(new GridLayoutManager(activity, 4));
                rvGifts.setAdapter(adapter);
            }

            Runnable refreshSendState = () -> updateSendState(
                    activity, adapter.getSelected(), gemsBalance[0],
                    layInsufficient, txtInsufficient, btnSend, txtSendBtn, imgSendDiamond);

            adapter.setOnGiftClickListener((gift, position) -> {
                refreshSendState.run();
                if (selectedListener != null && gift != null) {
                    // Only prefetch when user can actually send.
                    if (canAfford(gift, gemsBalance[0])) {
                        selectedListener.onGiftSelected(gift);
                    }
                }
            });

            if (btnSend != null) {
                btnSend.setOnClickListener(v -> {
                    Gift selected = adapter.getSelected();
                    if (selected == null) {
                        Toast.makeText(activity, R.string.pk_send_gift_select, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!canAfford(selected, gemsBalance[0])) {
                        refreshSendState.run();
                        return;
                    }
                    // Must call listener BEFORE dismiss — sheet.post after dismiss is dropped
                    // when the view detaches, so emit + animation never ran.
                    if (listener != null) {
                        listener.onSendGift(selected);
                    } else {
                        Toast.makeText(activity,
                                activity.getString(R.string.pk_send_gift_selected, selected.getGiftTitle()),
                                Toast.LENGTH_SHORT).show();
                    }
                    dialog.dismiss();
                });
            }

            refreshSendState.run();

            dialog.setOnShowListener(dialogInterface -> {
                BottomSheetDialog d = (BottomSheetDialog) dialogInterface;
                View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                if (bottomSheet == null) {
                    return;
                }
                bottomSheet.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setSkipCollapsed(true);
                behavior.setHideable(true);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            });

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            dialog.show();
            loadGifts(activity, adapter, progress, txtEmpty, rvGifts, refreshSendState);
        } catch (Exception e) {
            Log.e(TAG, "show failed", e);
            Toast.makeText(activity, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    /** Gift cost for current user (prime vs normal). */
    public static int giftCost(@Nullable Gift gift) {
        if (gift == null) {
            return 0;
        }
        int cost = Constants.TAG_TRUE.equals(GetSet.getPremiumMember())
                ? gift.getGiftGemsPrime()
                : gift.getGiftGems();
        if (cost <= 0) {
            cost = gift.getGiftGems();
        }
        return Math.max(0, cost);
    }

    public static boolean canAfford(@Nullable Gift gift, long gemsBalance) {
        return gift != null && gemsBalance >= giftCost(gift);
    }

    private static void updateSendState(@NonNull Activity activity,
                                        @Nullable Gift selected,
                                        long gemsBalance,
                                        @Nullable View layInsufficient,
                                        @Nullable TextView txtInsufficient,
                                        @Nullable LinearLayout btnSend,
                                        @Nullable TextView txtSendBtn,
                                        @Nullable ImageView imgSendDiamond) {
        boolean hasSelection = selected != null;
        boolean enough = hasSelection && canAfford(selected, gemsBalance);
        boolean showInsufficient = hasSelection && !enough;

        if (layInsufficient != null) {
            layInsufficient.setVisibility(showInsufficient ? View.VISIBLE : View.GONE);
        }
        if (txtInsufficient != null && showInsufficient) {
            txtInsufficient.setText(activity.getString(
                    R.string.pk_not_enough_diamonds_detail,
                    giftCost(selected),
                    (int) Math.max(0, gemsBalance)));
        }

        if (btnSend == null || txtSendBtn == null) {
            return;
        }
        if (showInsufficient) {
            btnSend.setBackgroundResource(R.drawable.bg_pk_send_gift_btn_disabled);
            btnSend.setEnabled(false);
            btnSend.setClickable(false);
            txtSendBtn.setText(R.string.pk_not_enough_diamonds_btn);
            txtSendBtn.setTextColor(Color.parseColor("#99FFFFFF"));
            if (imgSendDiamond != null) {
                imgSendDiamond.setVisibility(View.VISIBLE);
            }
        } else {
            btnSend.setBackgroundResource(R.drawable.bg_pk_send_gift_btn);
            btnSend.setEnabled(true);
            btnSend.setClickable(true);
            txtSendBtn.setText(R.string.pk_send_gift_btn);
            txtSendBtn.setTextColor(Color.WHITE);
            if (imgSendDiamond != null) {
                imgSendDiamond.setVisibility(View.GONE);
            }
        }
    }

    private static void loadGifts(@NonNull Activity activity,
                                  @NonNull PkLiveSendGiftsAdapter adapter,
                                  @Nullable ProgressBar progress,
                                  @Nullable TextView txtEmpty,
                                  @Nullable RecyclerView rvGifts,
                                  @Nullable Runnable onApplied) {
        if (!NetworkReceiver.isConnected()) {
            applyGifts(AdminData.giftList, adapter, progress, txtEmpty, rvGifts, onApplied);
            Toast.makeText(activity, R.string.no_internet_connection, Toast.LENGTH_SHORT).show();
            return;
        }
        if (progress != null) {
            progress.setVisibility(View.VISIBLE);
        }
        if (txtEmpty != null) {
            txtEmpty.setVisibility(View.GONE);
        }

        ApiInterface api = ApiClient.getClient().create(ApiInterface.class);
        api.getAppDefaultData(PLATFORM_ANDOID).enqueue(new Callback<AppDefaultResponse>() {
            @Override
            public void onResponse(@NonNull Call<AppDefaultResponse> call,
                                   @NonNull Response<AppDefaultResponse> response) {
                if (activity.isFinishing()) {
                    return;
                }
                List<Gift> gifts = null;
                AppDefaultResponse body = response.body();
                if (response.isSuccessful() && body != null
                        && Constants.TAG_TRUE.equalsIgnoreCase(body.getStatus())) {
                    gifts = body.getGifts();
                    if (gifts != null) {
                        AdminData.giftList = new ArrayList<>(gifts);
                    }
                }
                applyGifts(gifts, adapter, progress, txtEmpty, rvGifts, onApplied);
            }

            @Override
            public void onFailure(@NonNull Call<AppDefaultResponse> call, @NonNull Throwable t) {
                if (activity.isFinishing()) {
                    return;
                }
                Log.w(TAG, "loadGifts failed: " + t.getMessage());
                applyGifts(AdminData.giftList, adapter, progress, txtEmpty, rvGifts, onApplied);
            }
        });
    }

    private static void applyGifts(@Nullable List<Gift> gifts,
                                   @NonNull PkLiveSendGiftsAdapter adapter,
                                   @Nullable ProgressBar progress,
                                   @Nullable TextView txtEmpty,
                                   @Nullable RecyclerView rvGifts,
                                   @Nullable Runnable onApplied) {
        if (progress != null) {
            progress.setVisibility(View.GONE);
        }
        List<Gift> safe = gifts != null ? gifts : new ArrayList<>();
        adapter.submit(safe);
        boolean empty = safe.isEmpty();
        if (txtEmpty != null) {
            txtEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
        if (rvGifts != null) {
            rvGifts.setVisibility(empty ? View.INVISIBLE : View.VISIBLE);
        }
        if (onApplied != null) {
            onApplied.run();
        }
    }
}
