package com.cashgate.chobi.Zego.pkbattle.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.Adapter.GemAdapter;
import com.cashgate.chobi.Zego.pkbattle.Adapter.GemAdapterForPk;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GiftBottomSheetDialogForPk extends BottomSheetDialogFragment {

    private ArrayList<StreamDetails> pkViewList;
    private GemAdapterForPk adapter;
    private ArrayList<String> selectedUserIds = new ArrayList<>();
    private OnSendGiftListener onSendGiftListener;
    private boolean allSelected = false;
    private ImageView selectAllBtn;
    private String type;

    public interface OnSendGiftListener {
        void onSendGift(List<String> selectedIds);
    }

    public GiftBottomSheetDialogForPk(ArrayList<StreamDetails> pkViewList, OnSendGiftListener listener) {
        this.onSendGiftListener = listener;
        this.pkViewList = pkViewList;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_gift_btmsheet, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        selectAllBtn = view.findViewById(R.id.selectAllBtn);
        Button sendGiftBtn = view.findViewById(R.id.sendGiftBtn);

        adapter = new GemAdapterForPk(getContext(), pkViewList, selectedUserIds, new GemAdapterForPk.OnItemChangedListener() {
            @Override
            public void onSelectionChangedForPk(StreamDetails.StreamCohost user, boolean isSelected) {
                String userId = user.getUserId();
                if (isSelected) {
                    if (!selectedUserIds.contains(userId)) {
                        selectedUserIds.add(userId);
                    }
                } else {
                    selectedUserIds.remove(userId);
                }

                if (selectedUserIds.size() == pkViewList.size()) {
                    allSelected = true;
                    selectAllBtn.setImageResource(R.drawable.check_box);
                } else {
                    allSelected = false;
                    selectAllBtn.setImageResource(R.drawable.unchecked);
                }
            }

            @Override
            public boolean isUserSelectedForPk(StreamDetails.StreamCohost user) {
                return selectedUserIds.contains(user.getUserId());
            }

            @Override
            public void onItemRemoved(StreamDetails.StreamCohost user) {
                selectedUserIds.remove(user.getUserId());

                Iterator<StreamDetails> iterator = pkViewList.iterator();
                while (iterator.hasNext()) {
                    StreamDetails detail = iterator.next();
                    if (!detail.getStreamCohostList().isEmpty() &&
                            detail.getStreamCohostList().get(0).getUserId().equals(user.getUserId())) {
                        iterator.remove();
                        break;
                    }
                }

                adapter.notifyDataSetChanged();
                if (selectedUserIds.size() != getTotalValidCohostCount()) {
                    allSelected = false;
                    selectAllBtn.setImageResource(R.drawable.unchecked);
                }
            }
        });


        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setAdapter(adapter);

        selectAllBtn.setOnClickListener(v -> {
            allSelected = !allSelected;
            adapter.selectAll(allSelected);
            selectAllBtn.setImageResource(allSelected ? R.drawable.check_box : R.drawable.unchecked);
        });


        sendGiftBtn.setOnClickListener(v -> {
            if (onSendGiftListener != null) {
                onSendGiftListener.onSendGift(selectedUserIds);
            }
            dismiss();
        });

        return view;
    }

    private int getTotalValidCohostCount() {
        int count = 0;
        for (StreamDetails detail : pkViewList) {
            if (!detail.getStreamCohostList().isEmpty()) {
                count++;
            }
        }
        return count;
    }
}
