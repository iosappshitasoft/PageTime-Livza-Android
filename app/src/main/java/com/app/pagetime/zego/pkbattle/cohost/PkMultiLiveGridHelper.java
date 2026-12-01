package com.app.pagetime.zego.pkbattle.cohost;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.app.pagetime.R;
import com.app.pagetime.zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.app.pagetime.zego.pkbattle.internal.business.cohost.CoHostService;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.app.pagetime.zego.pkbattle.internal.sdk.components.express.ZEGOVideoView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Dynamic multi-live video grid supporting 1 Host + up to 8 Co-Hosts (2 to 9 total users).
 * Up to 4 people the live area is half the space under the header; 5 to 9 people it grows to three quarters.
 * Cell chrome matches reference:
 * - Co-hosts: mic icon (bottom-left), gift container (bottom-right), name below gift container, X (top-right).
 * - Host: Livza purple-cyan gradient border, Host tag (bottom-left), mic icon.
 */
public class PkMultiLiveGridHelper {

    private static final String TAG = "PkMultiLiveGrid";
    /** Flush tiles like reference (no gap between host / cohost panes). */
    private static final int CELL_GAP_DP = 0;
    /** Single-live comments stay a fixed overlay. Multi-live replaces this with the split. */
    private static final int SINGLE_MESSAGE_HEIGHT_DP = 230;
    private static final int MESSAGE_BOTTOM_MARGIN_DP = 8;
    /** Bumps so a late layout pass cannot apply a stale split after someone leaves. */
    private int splitRequest;

    public interface SeatActionListener {
        /** Host tapped X on a cohost seat, or local cohost tapped X on their own seat. */
        void onRemoveCohost(@NonNull String userId, @Nullable String userName);

        /** Mic icon tapped on a seat. */
        default void onMicClick(@NonNull String userId, boolean mutedNow) {
        }

        /** Tap on a cohost / host seat video cell. */
        default void onSeatClick(@NonNull String userId, @Nullable String userName) {
        }
    }

    private final Context context;
    private final FrameLayout container;
    @Nullable
    private final ZEGOVideoView singleHostView;

    private final LinkedHashMap<String, Seat> seats = new LinkedHashMap<>();
    private boolean multiActive;
    /** When true, show X on cohost seats (host side). */
    private boolean showRemoveControls;
    @Nullable
    private String localPreviewUserId;
    @Nullable
    private Runnable onMultiModeChanged;
    @Nullable
    private SeatActionListener seatActionListener;

    public PkMultiLiveGridHelper(@NonNull Context context,
                                 @NonNull FrameLayout container,
                                 @Nullable ZEGOVideoView singleHostView) {
        this.context = context;
        this.container = container;
        this.singleHostView = singleHostView;
        container.setVisibility(View.GONE);
    }

    public void setOnMultiModeChanged(@Nullable Runnable onMultiModeChanged) {
        this.onMultiModeChanged = onMultiModeChanged;
    }

    public void setSeatActionListener(@Nullable SeatActionListener listener) {
        this.seatActionListener = listener;
    }

    /** Host live: show remove (X) on cohost tiles. Viewer: hide except for local cohost tile. */
    public void setShowRemoveControls(boolean showRemoveControls) {
        this.showRemoveControls = showRemoveControls;
    }

    public boolean isMultiActive() {
        return multiActive;
    }

    public int getSeatCount() {
        return seats.size();
    }

    @Nullable
    public ZEGOSDKUser getOpponentUser() {
        for (Seat seat : seats.values()) {
            if (seat != null && seat.user != null && !TextUtils.isEmpty(seat.user.userID)) {
                if (!TextUtils.equals(seat.user.userID, localPreviewUserId)) {
                    return seat.user;
                }
            }
        }
        return null;
    }

    @NonNull
    public List<String> getConnectedCohostUserIds() {
        List<String> list = new ArrayList<>();
        ZEGOSDKUser host = ZEGOLiveStreamingManager.getInstance().getHostUser();
        String hostId = host != null ? host.userID : localPreviewUserId;
        for (String uid : seats.keySet()) {
            if (!TextUtils.isEmpty(uid) && !TextUtils.equals(uid, hostId)) {
                list.add(uid);
            }
        }
        return list;
    }

    public void setLocalPreviewUserId(@Nullable String localPreviewUserId) {
        this.localPreviewUserId = localPreviewUserId;
    }

    public void upsertUser(@NonNull ZEGOSDKUser user) {
        if (TextUtils.isEmpty(user.userID)) {
            return;
        }
        if (seats.size() >= CoHostService.MAX_MULTI_LIVE_USERS && !seats.containsKey(user.userID)) {
            Log.w(TAG, "upsertUser ignored — max " + CoHostService.MAX_MULTI_LIVE_USERS);
            return;
        }
        Seat existing = seats.get(user.userID);
        if (existing != null) {
            existing.user = user;
            if (existing.nameLabel != null) {
                String label = !TextUtils.isEmpty(user.userName) ? user.userName : user.userID;
                existing.nameLabel.setText(label);
            }
            bindSeatVideo(existing);
            return;
        }
        seats.put(user.userID, new Seat(user));
        rebuildGrid();
    }

    public void upsertUsers(@Nullable List<ZEGOSDKUser> users) {
        if (users == null) {
            return;
        }
        for (ZEGOSDKUser user : users) {
            if (user != null) {
                upsertUser(user);
            }
        }
    }

    public void removeUser(@Nullable String userId) {
        if (TextUtils.isEmpty(userId)) {
            return;
        }
        Seat removed = seats.remove(userId);
        if (removed == null) {
            return;
        }
        stopSeat(removed);
        if (seats.size() <= 1) {
            exitMultiToSingle();
        } else {
            rebuildGrid();
        }
    }

    public void clearAndExit() {
        for (Seat seat : new ArrayList<>(seats.values())) {
            stopSeat(seat);
        }
        seats.clear();
        exitMultiToSingle();
    }

    public void setMicStatus(@Nullable String userId, boolean open) {
        if (TextUtils.isEmpty(userId)) {
            return;
        }
        Seat seat = seats.get(userId);
        if (seat != null) {
            seat.muted = !open;
            updateMicIcon(seat);
        }
    }

    public boolean isSeatMuted(@Nullable String userId) {
        if (TextUtils.isEmpty(userId)) {
            return false;
        }
        Seat seat = seats.get(userId);
        return seat != null && seat.muted;
    }

    public void setGiftCount(@Nullable String userId, long giftCount) {
        if (TextUtils.isEmpty(userId)) {
            return;
        }
        Seat seat = seats.get(userId);
        if (seat != null) {
            seat.giftCount = Math.max(0L, giftCount);
            if (seat.txtGiftCount != null) {
                seat.txtGiftCount.setText(String.valueOf(seat.giftCount));
            }
            /*if (seat.layoutGiftContainer != null) {
                seat.layoutGiftContainer.setVisibility(View.VISIBLE);
            }*/
        }
    }

    public void incrementGiftCount(@Nullable String userId, long delta) {
        if (TextUtils.isEmpty(userId)) {
            return;
        }
        Seat seat = seats.get(userId);
        if (seat != null) {
            seat.giftCount += Math.max(1L, delta);
            if (seat.txtGiftCount != null) {
                seat.txtGiftCount.setText(String.valueOf(seat.giftCount));
            }
           /* if (seat.layoutGiftContainer != null) {
                seat.layoutGiftContainer.setVisibility(View.VISIBLE);
            }*/
        }
    }

    private void rebuildGrid() {
        if (seats.isEmpty()) {
            exitMultiToSingle();
            return;
        }
        if (seats.size() == 1) {
            Seat only = seats.values().iterator().next();
            ZEGOSDKUser host = ZEGOLiveStreamingManager.getInstance().getHostUser();
            boolean onlyHost = host != null && TextUtils.equals(only.user.userID, host.userID);
            boolean onlyLocalHost = TextUtils.equals(only.user.userID, localPreviewUserId)
                    && (host == null || TextUtils.equals(localPreviewUserId, host.userID));
            if (onlyHost || onlyLocalHost) {
                exitMultiToSingle();
                return;
            }
        }

        enterMultiMode();
        container.removeAllViews();

        List<Seat> ordered = orderedSeats();
        int count = Math.min(ordered.size(), CoHostService.MAX_MULTI_LIVE_USERS);

        View root;
        switch (count) {
            case 2:
                root = buildSideBySide(ordered);
                break;
            case 3:
                root = buildHostLeftTwoRight(ordered);
                break;
            case 4:
                root = buildTwoByTwo(ordered);
                break;
            case 5:
                root = buildHostLeftFourRight(ordered);
                break;
            case 6:
                root = buildHostLeftTwoRightPlusThreeBottom(ordered);
                break;
            case 7:
                root = buildHostLeftSixRight(ordered);
                break;
            case 8:
                root = buildHostLeftFourRightPlusThreeBottom(ordered);
                break;
            case 9:
                root = buildHostLeftEightRight(ordered);
                break;
            default:
                root = buildUniformGrid(ordered, count);
                break;
        }
        container.addView(root);
        applyLiveSplit(count);

        container.post(() -> {
            for (Seat seat : seats.values()) {
                bindSeatVideo(seat);
            }
        });
    }

    /** Host first, then cohosts — matches reference left-host layout. */
    private List<Seat> orderedSeats() {
        List<Seat> ordered = new ArrayList<>();
        ZEGOSDKUser host = ZEGOLiveStreamingManager.getInstance().getHostUser();
        String hostId = host != null ? host.userID : null;
        if (!TextUtils.isEmpty(hostId) && seats.containsKey(hostId)) {
            ordered.add(seats.get(hostId));
        }
        for (Seat seat : seats.values()) {
            if (hostId == null || !TextUtils.equals(seat.user.userID, hostId)) {
                ordered.add(seat);
            }
        }
        return ordered;
    }

    /** 1 Host + 1 Co-Host: 2 columns side by side (50% each). */
    private View buildSideBySide(List<Seat> ordered) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        int gap = dp(CELL_GAP_DP);
        for (int i = 0; i < ordered.size() && i < 2; i++) {
            FrameLayout cell = createCellFrame(ordered.get(i));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i == 0) {
                lp.setMarginEnd(gap);
            }
            cell.setLayoutParams(lp);
            row.addView(cell);
        }
        return row;
    }

    /** 1 Host + 2 Co-Hosts: Host left full height (50%), 2 cohosts stacked right (50% each). */
    private View buildHostLeftTwoRight(List<Seat> ordered) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout hostCell = createCellFrame(ordered.get(0));
        LinearLayout.LayoutParams hostLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        hostCell.setLayoutParams(hostLp);
        row.addView(hostCell);

        LinearLayout rightCol = new LinearLayout(context);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        rightCol.setLayoutParams(rightLp);

        FrameLayout g1 = createCellFrame(ordered.get(1));
        g1.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        rightCol.addView(g1);

        FrameLayout g2 = createCellFrame(ordered.get(2));
        g2.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        rightCol.addView(g2);

        row.addView(rightCol);
        return row;
    }

    /** 1 Host + 3 Co-Hosts: 2x2 grid (Host top-left, 3 cohosts). */
    private View buildTwoByTwo(List<Seat> ordered) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout c0 = createCellFrame(ordered.get(0));
        c0.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        topRow.addView(c0);

        FrameLayout c1 = createCellFrame(ordered.get(1));
        c1.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        topRow.addView(c1);
        root.addView(topRow);

        LinearLayout bottomRow = new LinearLayout(context);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout c2 = createCellFrame(ordered.get(2));
        c2.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        bottomRow.addView(c2);

        FrameLayout c3 = createCellFrame(ordered.get(3));
        c3.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        bottomRow.addView(c3);
        root.addView(bottomRow);

        return root;
    }

    /** 1 Host + 4 Co-Hosts: Host left full height (50%), Right side 4 cohosts in 2 cols x 2 rows. */
    private View buildHostLeftFourRight(List<Seat> ordered) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout hostCell = createCellFrame(ordered.get(0));
        hostCell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(hostCell);

        LinearLayout rightCol = build2ColGrid(ordered, 1, 2);
        rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(rightCol);

        return row;
    }

    /** 1 Host + 5 Co-Hosts: Upper 2/3 (Host left + 2 cohosts stacked right); Lower 1/3 (3 cohosts row). */
    private View buildHostLeftTwoRightPlusThreeBottom(List<Seat> ordered) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Upper section (weight 2f)
        LinearLayout topSection = new LinearLayout(context);
        topSection.setOrientation(LinearLayout.HORIZONTAL);
        topSection.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 2f));

        FrameLayout hostCell = createCellFrame(ordered.get(0));
        hostCell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        topSection.addView(hostCell);

        LinearLayout rightCol = new LinearLayout(context);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        FrameLayout g1 = createCellFrame(ordered.get(1));
        g1.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        rightCol.addView(g1);

        FrameLayout g2 = createCellFrame(ordered.get(2));
        g2.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        rightCol.addView(g2);

        topSection.addView(rightCol);
        root.addView(topSection);

        // Lower section (weight 1f) — 3 cohosts horizontally
        LinearLayout bottomRow = new LinearLayout(context);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        for (int i = 3; i < 6 && i < ordered.size(); i++) {
            FrameLayout c = createCellFrame(ordered.get(i));
            c.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            bottomRow.addView(c);
        }
        root.addView(bottomRow);

        return root;
    }

    /** 1 Host + 6 Co-Hosts: Host left full height (50%), Right side 6 cohosts in 2 cols x 3 rows. */
    private View buildHostLeftSixRight(List<Seat> ordered) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout hostCell = createCellFrame(ordered.get(0));
        hostCell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(hostCell);

        LinearLayout rightCol = build2ColGrid(ordered, 1, 3);
        rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(rightCol);

        return row;
    }

    /** 1 Host + 7 Co-Hosts: Upper 2/3 (Host left + 4 cohosts in 2x2 right); Lower 1/3 (3 cohosts row). */
    private View buildHostLeftFourRightPlusThreeBottom(List<Seat> ordered) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Upper section (weight 2f)
        LinearLayout topSection = new LinearLayout(context);
        topSection.setOrientation(LinearLayout.HORIZONTAL);
        topSection.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 2f));

        FrameLayout hostCell = createCellFrame(ordered.get(0));
        hostCell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        topSection.addView(hostCell);

        LinearLayout rightGrid = build2ColGrid(ordered, 1, 2);
        rightGrid.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        topSection.addView(rightGrid);
        root.addView(topSection);

        // Lower section (weight 1f) — 3 cohosts horizontally
        LinearLayout bottomRow = new LinearLayout(context);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        for (int i = 5; i < 8 && i < ordered.size(); i++) {
            FrameLayout c = createCellFrame(ordered.get(i));
            c.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            bottomRow.addView(c);
        }
        root.addView(bottomRow);

        return root;
    }

    /** 1 Host + 8 Co-Hosts: Host left full height (50%), Right side 8 cohosts in 2 cols x 4 rows. */
    private View buildHostLeftEightRight(List<Seat> ordered) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout hostCell = createCellFrame(ordered.get(0));
        hostCell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(hostCell);

        LinearLayout rightCol = build2ColGrid(ordered, 1, 4);
        rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(rightCol);

        return row;
    }

    /** Helper: builds a vertical column with N rows, each row containing 2 cells side by side. */
    private LinearLayout build2ColGrid(List<Seat> ordered, int startIndex, int numRows) {
        LinearLayout col = new LinearLayout(context);
        col.setOrientation(LinearLayout.VERTICAL);
        int current = startIndex;
        for (int r = 0; r < numRows; r++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            if (current < ordered.size()) {
                FrameLayout c1 = createCellFrame(ordered.get(current++));
                c1.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                row.addView(c1);
            }
            if (current < ordered.size()) {
                FrameLayout c2 = createCellFrame(ordered.get(current++));
                c2.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                row.addView(c2);
            }
            col.addView(row);
        }
        return col;
    }

    private View buildUniformGrid(List<Seat> ordered, int count) {
        GridLayout grid = new GridLayout(context);
        grid.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        int cols = columnsFor(count);
        int rows = (count + cols - 1) / cols;
        grid.setColumnCount(cols);
        grid.setRowCount(rows);
        int gap = dp(CELL_GAP_DP);

        for (int i = 0; i < count; i++) {
            FrameLayout cell = createCellFrame(ordered.get(i));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = 0;
            lp.columnSpec = GridLayout.spec(i % cols, 1f);
            lp.rowSpec = GridLayout.spec(i / cols, 1f);
            lp.setGravity(Gravity.FILL);
            int col = i % cols;
            int row = i / cols;
            lp.setMargins(col == 0 ? 0 : gap / 2, row == 0 ? 0 : gap / 2,
                    col == cols - 1 ? 0 : gap / 2, row == rows - 1 ? 0 : gap / 2);
            cell.setLayoutParams(lp);
            grid.addView(cell);
        }
        return grid;
    }

    private FrameLayout createCellFrame(@NonNull Seat seat) {
        FrameLayout cell = (FrameLayout) LayoutInflater.from(context)
                .inflate(R.layout.item_pk_multi_live_cell, container, false);

        ZEGOVideoView videoView = cell.findViewById(R.id.videoView);
        TextView name = cell.findViewById(R.id.txtSeatName);
        ImageView btnRemove = cell.findViewById(R.id.btnRemoveCohost);
        ImageView imgMic = cell.findViewById(R.id.imgMic);
        View hostBorder = cell.findViewById(R.id.viewHostGradientBorder);
        View layoutGiftContainer = cell.findViewById(R.id.layoutGiftContainer);
        TextView txtGiftCount = cell.findViewById(R.id.txtSeatGiftCount);
        View layoutHostTag = cell.findViewById(R.id.layoutHostTag);
        TextView txtHostTagName = cell.findViewById(R.id.txtHostTagName);

        seat.videoView = videoView;
        seat.nameLabel = name;
        seat.btnRemove = btnRemove;
        seat.imgMic = imgMic;
        seat.hostBorder = hostBorder;
        seat.layoutGiftContainer = layoutGiftContainer;
        seat.txtGiftCount = txtGiftCount;
        seat.layoutHostTag = layoutHostTag;

        String label = !TextUtils.isEmpty(seat.user.userName) ? seat.user.userName : seat.user.userID;
        if (name != null) {
            name.setText(label);
        }

        boolean isHostSeat = isHostSeat(seat.user.userID);
        boolean isLocalUser = !TextUtils.isEmpty(localPreviewUserId)
                && TextUtils.equals(localPreviewUserId, seat.user.userID);

        // Host tile: Livza purple-cyan gradient border + Host tag
        if (hostBorder != null) {
            hostBorder.setVisibility(isHostSeat ? View.VISIBLE : View.GONE);
            hostBorder.setClickable(false);
            hostBorder.setFocusable(false);
        }
        if (layoutHostTag != null) {
            layoutHostTag.setVisibility(isHostSeat ? View.VISIBLE : View.GONE);
            if (txtHostTagName != null) {
                txtHostTagName.setText("Host");
            }
        }

        // Gift container / count: initially display 0 (🎁 0)
        if (txtGiftCount != null) {
            txtGiftCount.setText(String.valueOf(seat.giftCount));
        }
       /* if (layoutGiftContainer != null) {
            layoutGiftContainer.setVisibility(View.VISIBLE);
        }*/
        if (name != null) {
            name.setVisibility(isHostSeat ? View.GONE : View.VISIBLE);
        }

        // Tap on seat cell
        cell.setClickable(true);
        cell.setFocusable(true);
        cell.setOnClickListener(v -> {
            if (seatActionListener != null) {
                seatActionListener.onSeatClick(seat.user.userID, seat.user.userName);
            }
        });

        // Microphone icon: visible for every participant and reflects real-time status
        if (imgMic != null) {
            imgMic.setVisibility(View.VISIBLE);
            updateMicIcon(seat);
            imgMic.setOnClickListener(v -> {
                boolean isLocal = TextUtils.equals(seat.user.userID, localPreviewUserId);
                if (isLocal) {
                    seat.muted = !seat.muted;
                    updateMicIcon(seat);
                    if (seatActionListener != null) {
                        seatActionListener.onMicClick(seat.user.userID, seat.muted);
                    }
                }
            });
        }

        // Remove button: visible on host screen for cohosts, or for local cohost on their own seat
       /* if (btnRemove != null) {
            boolean showX = (showRemoveControls && !isHostSeat) || (isLocalUser && !isHostSeat);
            btnRemove.setVisibility(showX ? View.VISIBLE : View.GONE);
            btnRemove.setOnClickListener(v -> {
                if (seatActionListener != null) {
                    seatActionListener.onRemoveCohost(seat.user.userID, seat.user.userName);
                }
            });
        }*/

        if (btnRemove != null) {

            boolean showX = (showRemoveControls && !isHostSeat)
                    || (isLocalUser && !isHostSeat);

            btnRemove.setVisibility(showX ? View.VISIBLE : View.GONE);

            btnRemove.setOnClickListener(v -> {

                // Show confirmation dialog instead of removing immediately
                Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.dialog_guest_removefromstream);
                if (dialog.getWindow() != null) {dialog.getWindow().setBackgroundDrawableResource(
                        android.R.color.transparent);

                    dialog.getWindow().setLayout(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

                    dialog.getWindow().setGravity(Gravity.CENTER);
                }

                TextView txtEndTitle = dialog.findViewById(R.id.txtEndTitle);
                TextView txtEndMessage = dialog.findViewById(R.id.txtEndMessage);
                TextView btnRemoveGuest = dialog.findViewById(R.id.btnRemoveGuest);
                ImageView btnCloseEndDialog = dialog.findViewById(R.id.btnCloseEndDialog);

                // Display the API guest name dynamically
                String guestName = seat.user.userName;
                txtEndTitle.setText(context.getString(R.string.pk_guests_remove_withname,guestName));
                txtEndMessage.setText(
                        context.getString(
                                R.string.pk_remove_guest_confirmation,
                                guestName
                        )
                );

                // Remove Guest button
                btnRemoveGuest.setOnClickListener(removeView -> {
                    dialog.dismiss();
                    if (seatActionListener != null) {
                        seatActionListener.onRemoveCohost(
                                seat.user.userID,
                                seat.user.userName
                        );
                    }
                });

                // Cancel button - close dialog without removing guest
                btnCloseEndDialog.setOnClickListener(cancelView -> {
                    dialog.dismiss();
                });

                dialog.show();

                // Apply dialog window size after showing
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawableResource(
                            android.R.color.transparent
                    );

                    dialog.getWindow().setLayout(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                }
            });
        }

        return cell;
    }

    private boolean isHostSeat(@Nullable String userId) {
        if (TextUtils.isEmpty(userId)) {
            return false;
        }
        ZEGOSDKUser host = ZEGOLiveStreamingManager.getInstance().getHostUser();
        return host != null && TextUtils.equals(host.userID, userId);
    }

    private void updateMicIcon(@NonNull Seat seat) {
        if (seat.imgMic == null) {
            return;
        }
        seat.imgMic.setImageResource(seat.muted
                ? R.drawable.ic_pk_guest_mic_off
                : R.drawable.ic_pk_multi_live_mic);
    }

    private void bindSeatVideo(@NonNull Seat seat) {
        if (seat.videoView == null || TextUtils.isEmpty(seat.user.userID)) {
            return;
        }
        String roomId = ZEGOSDKManager.getInstance().expressService.getCurrentRoomID();
        String mainStreamId = seat.user.getMainStreamID();

        String streamId;
        if (!TextUtils.isEmpty(mainStreamId) && mainStreamId.contains("_main_")) {
            streamId = mainStreamId;
        } else {
            String baseRoom = !TextUtils.isEmpty(mainStreamId) ? mainStreamId : roomId;
            if (TextUtils.isEmpty(baseRoom)) {
                baseRoom = seat.user.userID;
            }
            boolean isRoomMainHost = isHostSeat(seat.user.userID);
            streamId = baseRoom + "_" + seat.user.userID + (isRoomMainHost ? "_main_host" : "_main_cohost");
            seat.user.setStreamID(streamId);
        }

        seat.videoView.setUserID(seat.user.userID);
        seat.videoView.setStreamID(streamId);

        boolean local = !TextUtils.isEmpty(localPreviewUserId)
                && TextUtils.equals(localPreviewUserId, seat.user.userID);
        try {
            if (local) {
                if (seat.playingRemote) {
                    seat.videoView.stopPlayRemoteAudioVideo();
                    seat.playingRemote = false;
                }
                seat.videoView.startPreviewOnly();
                seat.previewing = true;
            } else {
                seat.previewing = false;
                seat.videoView.startPlayRemoteAudioVideo();
                seat.playingRemote = true;
            }
        } catch (Exception e) {
            Log.e(TAG, "bindSeatVideo: " + e.getMessage());
        }
    }

    private void stopSeat(@NonNull Seat seat) {
        if (seat.videoView == null) {
            return;
        }
        try {
            if (seat.playingRemote) {
                seat.videoView.stopPlayRemoteAudioVideo();
            }
        } catch (Exception ignored) {
        }
        seat.playingRemote = false;
        seat.previewing = false;
        seat.videoView = null;
    }

    private void enterMultiMode() {
        if (multiActive) {
            return;
        }
        multiActive = true;
        if (singleHostView != null) {
            try {
                singleHostView.stopPlayRemoteAudioVideo();
            } catch (Exception ignored) {
            }
            singleHostView.setVisibility(View.GONE);
        }
        container.setVisibility(View.VISIBLE);
        if (onMultiModeChanged != null) {
            onMultiModeChanged.run();
        }
        Log.e(TAG, "enterMultiMode seats=" + seats.size());
    }

    private void exitMultiToSingle() {
        boolean wasMulti = multiActive;
        multiActive = false;

        for (Seat seat : seats.values()) {
            if (seat != null && !TextUtils.equals(seat.user.userID, localPreviewUserId) && seat.playingRemote && seat.videoView != null) {
                try {
                    seat.videoView.stopPlayRemoteAudioVideo();
                } catch (Exception ignored) {
                }
                seat.playingRemote = false;
            }
        }

        container.removeAllViews();
        container.setVisibility(View.GONE);
        if (singleHostView != null) {
            singleHostView.setVisibility(View.VISIBLE);
        }
        if (singleHostView != null) {
            if (!TextUtils.isEmpty(localPreviewUserId)) {
                try {
                    singleHostView.setUserID(localPreviewUserId);
                    singleHostView.startPreviewOnly();
                } catch (Exception e) {
                    Log.e(TAG, "restore local preview: " + e.getMessage());
                }
            } else {
                // Audience / Viewers: resume remote host playback with audio & video
                ZEGOSDKUser host = ZEGOLiveStreamingManager.getInstance().getHostUser();
                if (host != null && !TextUtils.isEmpty(host.userID)) {
                    try {
                        String roomId = ZEGOSDKManager.getInstance().expressService.getCurrentRoomID();
                        String streamId = host.getMainStreamID();
                        if (TextUtils.isEmpty(streamId) && !TextUtils.isEmpty(roomId)) {
                            streamId = ZEGOLiveStreamingManager.getInstance()
                                    .generateUserStreamID(host.userID, roomId);
                        }
                        singleHostView.setUserID(host.userID);
                        singleHostView.setStreamID(streamId);
                        singleHostView.startPlayRemoteAudioVideo();
                    } catch (Exception e) {
                        Log.e(TAG, "restore viewer host play: " + e.getMessage());
                    }
                }
            }
        }
        if (wasMulti && onMultiModeChanged != null) {
            onMultiModeChanged.run();
        }
        restoreSingleLiveSplit();
        Log.e(TAG, "exitMultiToSingle");
    }

    /**
     * 1–4 people: live takes half the area between the header and the bottom bar, messages the rest.
     * 5–9 people: live grows to three quarters so the extra rows still fit.
     */
    private void applyLiveSplit(int participantCount) {
        final int request = ++splitRequest;
        container.post(() -> {
            if (request != splitRequest || !multiActive) {
                return;
            }
            if (!applyLiveSplitNow(participantCount)) {
                container.post(() -> {
                    if (request != splitRequest || !multiActive) {
                        return;
                    }
                    applyLiveSplitNow(participantCount);
                });
            }
        });
    }

    private boolean applyLiveSplitNow(int participantCount) {
        if (!(container.getParent() instanceof ConstraintLayout)) {
            return true;
        }
        ConstraintLayout root = (ConstraintLayout) container.getParent();
        View header = root.findViewById(R.id.layoutHeader);
        View bottom = root.findViewById(R.id.layoutBottomActions);
        View messages = root.findViewById(R.id.layoutMessages);
        if (header == null || bottom == null || messages == null) {
            return true;
        }
        int available = bottom.getTop() - header.getBottom();
        if (available <= 0) {
            return false;
        }
        ConstraintLayout.LayoutParams liveLp =
                (ConstraintLayout.LayoutParams) container.getLayoutParams();
        float fraction = participantCount >= 5 ? 0.75f : 0.50f;
        int chrome = liveLp.topMargin + liveLp.bottomMargin;
        int liveHeight = Math.round(available * fraction) - chrome;
        int maxLive = available - chrome - dp(88);
        liveHeight = Math.max(dp(120), Math.min(liveHeight, maxLive));
        liveLp.height = liveHeight;
        liveLp.topToBottom = R.id.layoutHeader;
        liveLp.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
        container.setLayoutParams(liveLp);

        ConstraintLayout.LayoutParams msgLp =
                (ConstraintLayout.LayoutParams) messages.getLayoutParams();
        msgLp.height = 0;
        View pkVideo = ((ConstraintLayout) container.getParent()).findViewById(R.id.pk_video_layout);
        if (pkVideo != null && pkVideo.getVisibility() == View.VISIBLE) {
            msgLp.topToBottom = R.id.pk_video_layout;
        } else {
            msgLp.topToBottom = R.id.multiLiveContainer;
        }
        msgLp.bottomToTop = R.id.layoutBottomActions;
        msgLp.bottomMargin = dp(MESSAGE_BOTTOM_MARGIN_DP);
        messages.setLayoutParams(msgLp);
        return true;
    }

    /** Single live: comments go back to a fixed strip over the full-screen video. */
    private void restoreSingleLiveSplit() {
        final int request = ++splitRequest;
        container.post(() -> {
            if (request != splitRequest || multiActive) {
                return;
            }
            if (!(container.getParent() instanceof ConstraintLayout)) {
                return;
            }
            ConstraintLayout.LayoutParams liveLp =
                    (ConstraintLayout.LayoutParams) container.getLayoutParams();
            liveLp.height = 0;
            liveLp.topToBottom = R.id.layoutHeader;
            liveLp.bottomToTop = R.id.layoutMessages;
            container.setLayoutParams(liveLp);

            View messages = ((ConstraintLayout) container.getParent()).findViewById(R.id.layoutMessages);
            if (messages == null
                    || !(messages.getLayoutParams() instanceof ConstraintLayout.LayoutParams)) {
                return;
            }
            ConstraintLayout.LayoutParams msgLp =
                    (ConstraintLayout.LayoutParams) messages.getLayoutParams();
            msgLp.height = dp(SINGLE_MESSAGE_HEIGHT_DP);
            msgLp.topToBottom = ConstraintLayout.LayoutParams.UNSET;
            msgLp.bottomToTop = R.id.layoutBottomActions;
            msgLp.bottomMargin = dp(MESSAGE_BOTTOM_MARGIN_DP);
            messages.setLayoutParams(msgLp);
        });
    }

    public void syncFromManager(@Nullable String preferLocalPreviewUserId) {
        if (!TextUtils.isEmpty(preferLocalPreviewUserId)) {
            localPreviewUserId = preferLocalPreviewUserId;
        }
        List<ZEGOSDKUser> all = new ArrayList<>();
        ZEGOSDKUser host = ZEGOLiveStreamingManager.getInstance().getHostUser();
        if (host != null) {
            all.add(host);
        }
        all.addAll(ZEGOLiveStreamingManager.getInstance().getCoHostUserList());
        List<String> keep = new ArrayList<>();
        for (ZEGOSDKUser u : all) {
            if (u != null && !TextUtils.isEmpty(u.userID)) {
                keep.add(u.userID);
                upsertUser(u);
            }
        }
        List<String> remove = new ArrayList<>();
        for (String id : seats.keySet()) {
            if (!keep.contains(id)) {
                remove.add(id);
            }
        }
        for (String id : remove) {
            Seat seat = seats.remove(id);
            if (seat != null) {
                stopSeat(seat);
            }
        }
        rebuildGrid();
    }

    private static int columnsFor(int count) {
        if (count <= 1) {
            return 1;
        }
        if (count == 2) {
            return 2;
        }
        if (count <= 4) {
            return 2;
        }
        return 3;
    }

    private int dp(int value) {
        float d = context.getResources().getDisplayMetrics().density;
        return Math.round(value * d);
    }

    private static final class Seat {
        @NonNull
        ZEGOSDKUser user;
        @Nullable
        ZEGOVideoView videoView;
        @Nullable
        TextView nameLabel;
        @Nullable
        ImageView btnRemove;
        @Nullable
        ImageView imgMic;
        @Nullable
        View hostBorder;
        @Nullable
        View layoutGiftContainer;
        @Nullable
        TextView txtGiftCount;
        @Nullable
        View layoutHostTag;
        long giftCount;
        boolean muted;
        boolean playingRemote;
        boolean previewing;

        Seat(@NonNull ZEGOSDKUser user) {
            this.user = user;
        }
    }
}
//Note I am hiding giftlayout layoutGiftContainer also in xml too