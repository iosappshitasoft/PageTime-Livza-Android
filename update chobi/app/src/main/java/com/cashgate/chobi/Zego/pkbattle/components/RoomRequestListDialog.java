package com.cashgate.chobi.Zego.pkbattle.components;


import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.CohostRequest;
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.PusherViewModel;
import com.cashgate.chobi.databinding.DialogRoomReqestListBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestExtendedData;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.IZIMEventHandler;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequest;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class RoomRequestListDialog extends BottomSheetDialog {

    private DialogRoomReqestListBinding binding;
    private RoomRequestListAdapter roomRequestListAdapter;
    private IZIMEventHandler incomingRoomRequestListener;
    private IExpressEngineEventHandler roomUserChangeListener;
    private int roomRequestType;

    private PusherViewModel pusherViewModel;
    private List<CohostRequest> cohostRequest;


    public RoomRequestListDialog(@NonNull Context context, @NonNull PusherViewModel pusherViewModel, @NonNull List<CohostRequest> cohostRequests) {
        super(context, R.style.TransparentDialog);
        this.pusherViewModel = pusherViewModel;
        this.cohostRequest = cohostRequests;
    }



    public RoomRequestListDialog(@NonNull Context context,@NonNull List<CohostRequest> cohostRequests){
        super(context);
        this.cohostRequest = cohostRequests;
        Log.e("RoomRequestListDialog", "RoomRequestListDialog: "+new Gson().toJson(cohostRequests));
    }


    public RoomRequestListDialog(@NonNull Context context, int theme) {
        super(context, theme);
    }

    protected RoomRequestListDialog(@NonNull Context context, boolean cancelable, OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }

    public void setRoomRequestType(int roomRequestType) {
        this.roomRequestType = roomRequestType;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogRoomReqestListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        Window window = getWindow();
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.dimAmount = 0.1f;
        lp.gravity = Gravity.BOTTOM;
        window.setAttributes(lp);
        setCanceledOnTouchOutside(true);
        window.setBackgroundDrawable(new ColorDrawable());

        // both need setPeekHeight & setLayoutParams
        DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();
        int height = (int) (displayMetrics.heightPixels * 0.6f);
        getBehavior().setPeekHeight(height);
        CoordinatorLayout.LayoutParams params = new CoordinatorLayout.LayoutParams(-1, height);
        binding.liveRequestListLayout.setLayoutParams(params);

        binding.requestRecyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        roomRequestListAdapter = new RoomRequestListAdapter(pusherViewModel);
        binding.requestRecyclerview.setAdapter(roomRequestListAdapter);

        if (cohostRequest != null) {
            for (int i = 0; i < cohostRequest.size(); i++) {
                if (cohostRequest.get(i).getResponse_type().equals("cohost_request")) {
                    roomRequestListAdapter.addItem(cohostRequest.get(i));
                } else {
                    roomRequestListAdapter.removeItem(cohostRequest.get(i));
                }
            }
        }
            incomingRoomRequestListener = new IZIMEventHandler() {
                @Override
                public void onInComingRoomRequestReceived(String requestID, String extendedData) {
                    Log.e("KingNerasu", extendedData);
                    Log.e("KingNerasu", requestID);
                    RoomRequestExtendedData data = RoomRequestExtendedData.parse(extendedData);
                    Log.e("KingNerasu", "onInComingRoomRequestReceived1: " + new Gson().toJson(data));
                    Log.e("KingNerasu", "onInComingRoomRequestReceived1: " + roomRequestType);
                    if (data != null && data.roomRequestType == roomRequestType) {
                        RoomRequest request = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(requestID);
                        if (request != null) {
                            //roomRequestListAdapter.addItem(request.sender);
                        }
                    }
                }

                @Override
                public void onInComingRoomRequestCancelled(String requestID, String extendedData) {
                    RoomRequestExtendedData data = RoomRequestExtendedData.parse(extendedData);
                    if (data != null && data.roomRequestType == roomRequestType) {
                        RoomRequest request = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(requestID);
                        if (request != null) {
                            //roomRequestListAdapter.removeItem(request.sender);
                        }
                    }
                }

                @Override
                public void onAcceptIncomingRoomRequest(int errorCode, String requestID, String extendedData) {
                    RoomRequestExtendedData data = RoomRequestExtendedData.parse(extendedData);
                    if (data != null && data.roomRequestType == roomRequestType) {
                        RoomRequest request = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(requestID);
                        if (request != null) {
                            // roomRequestListAdapter.removeItem(request.receiver);
                        }
                    }
                }

                @Override
                public void onRejectIncomingRoomRequest(int errorCode, String requestID, String extendedData) {
                    RoomRequestExtendedData data = RoomRequestExtendedData.parse(extendedData);
                    if (data != null && data.roomRequestType == roomRequestType) {
                        RoomRequest request = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(requestID);
                        if (request != null) {
                            //roomRequestListAdapter.removeItem(request.receiver);
                        }
                    }
                }
            };


            roomUserChangeListener = new IExpressEngineEventHandler() {
                @Override
                public void onUserLeft(List<ZEGOSDKUser> userList) {
                    for (ZEGOSDKUser zegosdkUser : userList) {
                        //roomRequestListAdapter.removeItem(zegosdkUser.userID);
                    }
                }

                @Override
                public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {

                }
            };

            setOnShowListener(dialog -> {
                List<String> requestUserList = new ArrayList<>();
                List<RoomRequest> myReceivedRoomRequests = ZEGOSDKManager.getInstance().zimService.getMyReceivedRoomRequests();
                for (RoomRequest roomRequest : myReceivedRoomRequests) {
                    RoomRequestExtendedData data = RoomRequestExtendedData.parse(roomRequest.extendedData);
                    if (data != null && data.roomRequestType == roomRequestType) {
                        requestUserList.add(roomRequest.sender);
                    }
                }
                //roomRequestListAdapter.setItems(requestUserList);
                ZEGOSDKManager.getInstance().expressService.addEventHandler(roomUserChangeListener);
                ZEGOSDKManager.getInstance().zimService.addEventHandler(incomingRoomRequestListener);
            });

            setOnDismissListener(dialog -> {
                ZEGOSDKManager.getInstance().zimService.removeEventHandler(incomingRoomRequestListener);
                ZEGOSDKManager.getInstance().expressService.removeEventHandler(roomUserChangeListener);
                // ✅ Remove LiveData observers when dialog closes
                pusherViewModel.getCohostRequestResult().removeObservers(RoomRequestListDialog.this);
            });
        }
    }
