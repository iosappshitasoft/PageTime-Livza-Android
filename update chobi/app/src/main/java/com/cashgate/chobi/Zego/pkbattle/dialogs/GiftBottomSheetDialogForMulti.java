package com.cashgate.chobi.Zego.pkbattle.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.Adapter.GemAdapter;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

public class GiftBottomSheetDialogForMulti extends BottomSheetDialogFragment {

    private ArrayList<StreamDetails.StreamCohost> gemList;
    private GemAdapter adapter;
    private ArrayList<String> selectedUserIds = new ArrayList<>();
    private OnSendGiftListener onSendGiftListener;
    private boolean allSelected = false;
    private ImageView selectAllBtn;

    public interface OnSendGiftListener {
        void onSendGift(List<String> selectedIds);
    }

    public GiftBottomSheetDialogForMulti( ArrayList<StreamDetails.StreamCohost> gemList, OnSendGiftListener listener) {
        this.gemList = gemList;
        this.onSendGiftListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_gift_btmsheet, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        selectAllBtn = view.findViewById(R.id.selectAllBtn);
        AppCompatButton sendGiftBtn = view.findViewById(R.id.sendGiftBtn);

        adapter = new GemAdapter(getContext(),  gemList, selectedUserIds, new GemAdapter.OnItemChangedListener() {
            @Override
            public void onSelectionChanged(StreamDetails.StreamCohost user, boolean isSelected) {
                String userId = user.getUserId();
                if (isSelected) {
                    if (!selectedUserIds.contains(userId)) {
                        selectedUserIds.add(userId);
                    }
                } else {
                    selectedUserIds.remove(userId);
                }
                if (selectedUserIds.size() == gemList.size()) {
                    allSelected = true;
                    selectAllBtn.setImageResource(R.drawable.img_1_2);
                } else {
                    allSelected = false;
                    selectAllBtn.setImageResource(R.drawable.img_1_1);
                }
            }

            @Override
            public boolean isUserSelected(StreamDetails.StreamCohost user) {
                return selectedUserIds.contains(user.getUserId());
            }

            @Override
            public void onItemRemoved(StreamDetails.StreamCohost user) {
                selectedUserIds.remove(user.getUserId());
                gemList.remove(user);
                adapter.notifyDataSetChanged();

                if (selectedUserIds.size() != gemList.size()) {
                    allSelected = false;
                    selectAllBtn.setImageResource(R.drawable.img_1_1);
                }
            }
        });

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setAdapter(adapter);

        selectAllBtn.setOnClickListener(v -> {
            allSelected = !allSelected;
            selectedUserIds.clear();

            if (allSelected) {
                for (StreamDetails.StreamCohost user : gemList) {
                    selectedUserIds.add(user.getUserId());
                }
                selectAllBtn.setImageResource(R.drawable.img_1_2);
            } else {
                selectAllBtn.setImageResource(R.drawable.img_1_1);
            }

            adapter.notifyDataSetChanged();
        });

        sendGiftBtn.setOnClickListener(v -> {
            if (onSendGiftListener != null) {
                onSendGiftListener.onSendGift(selectedUserIds);
            }
            dismiss();
        });

        return view;
    }
}
