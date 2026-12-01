package com.cashgate.chobi.Zego.pkbattle.components;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.liveaudioroom.LiveAudioRoomActivity;
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.CohostRequest;
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.PusherViewModel;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager;
import com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom.LiveAudioRoomSeat;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequest;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.api.ApiClient;
import com.makeramen.roundedimageview.RoundedImageView;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import im.zego.zim.ZIM;
import im.zego.zim.callback.ZIMRoomAttributesOperatedCallback;
import im.zego.zim.entity.ZIMError;
import im.zego.zim.entity.ZIMRoomAttributesSetConfig;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoomRequestListAdapter extends RecyclerView.Adapter<RoomRequestListAdapter.RoomRequestViewHolder> {

    private final List<CohostRequest> userIDList = new ArrayList<>();
    private final PusherViewModel pusherViewModel;
    private ApiInterface apiInterface;

    public RoomRequestListAdapter(PusherViewModel pusherViewModel) {
        this.pusherViewModel = pusherViewModel;
    }

    @NonNull
    @Override
    public RoomRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.layout_item_seatrequest, parent, false);

        int height = Utils.dp2px(70, parent.getContext().getResources().getDisplayMetrics());
        view.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));

        apiInterface = ApiClient.INSTANCE.getClient(parent.getContext()).create(ApiInterface.class);
        return new RoomRequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomRequestViewHolder holder, int position) {
        CohostRequest requestItem = userIDList.get(position);
        ZEGOSDKUser cloudUser = ZEGOSDKManager.getInstance().expressService.getUser(requestItem.getUser_id());
        if(cloudUser !=null) {
            RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestBySenderID(cloudUser.userID);
            holder.memberName.setText(cloudUser.userName);
            int pos = holder.getAdapterPosition();
            if(cloudUser.userName !=null && cloudUser.userName.isEmpty() ){
                if (pos != RecyclerView.NO_POSITION && pos < userIDList.size()) {
                    CohostRequest item = userIDList.get(pos);
                    pusherViewModel.removeCohostRequestByUserId(item.getUser_id());
                }
            }

            // load profile image via API
            ProfileRequest request = new ProfileRequest();
            request.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
            request.setProfileId(cloudUser.userID);

            getProfile(request, holder.memberImage, holder);

            holder.agree.setOnClickListener(v -> {
                if (pos != RecyclerView.NO_POSITION && pos < userIDList.size()) {
                    CohostRequest item = userIDList.get(pos);
                    LiveAudioRoomActivity.Companion.getRoomRequestButton().hideRedPoint();
                    ZIMRoomAttributesSetConfig config = new ZIMRoomAttributesSetConfig();
                    config.isForce = true;
                    config.isUpdateOwner = true;
                    ZEGOSDKManager.getInstance().zimService.setRoomAttributes(findAvailableSeatIndex().toString(),item.getUser_id(),config, new ZIMRoomAttributesOperatedCallback() {
                        @Override
                        public void onRoomAttributesOperated(String roomID, ArrayList<String> errorKeys, ZIMError errorInfo) {

                        }
                    });

                    pusherViewModel.sendCohostResponse(
                            item.getStream_name(),
                            item.getUser_id(),
                            item.getUser_name(),
                            "cohost_accepted"
                    );
                    removeItem(item);
                    pusherViewModel.removeCohostRequestByUserId(item.getUser_id());
                    clearItems();
                }
            });

            holder.disagree.setOnClickListener(v -> {
                if (pos != RecyclerView.NO_POSITION && pos < userIDList.size()) {
                    CohostRequest item = userIDList.get(pos);
                    LiveAudioRoomActivity.Companion.getRoomRequestButton().hideRedPoint();
                    ZEGOSDKManager.getInstance().zimService.rejectRoomRequest(item.getUser_id(), null);
                    pusherViewModel.sendCohostResponse(
                            item.getStream_name(),
                            item.getUser_id(),
                            item.getUser_name(),
                            "cohost_rejected"
                    );

                    pusherViewModel.removeCohostRequestByUserId(item.getUser_id());

                    removeItem(item);
                    clearItems();
                }
            });
        }else{

            // cloudUser == null -> schedule removal (don't call notifyDataSetChanged() here)
            holder.itemView.post(() -> {
                int idx = userIDList.indexOf(requestItem);
                if (idx != -1) {
                    userIDList.remove(idx);
                    notifyItemRemoved(idx);
                }
                // notify ViewModel after local removal
                LiveAudioRoomActivity.Companion.getRoomRequestButton().hideRedPoint();
                pusherViewModel.removeCohostRequestByUserId(requestItem.getUser_id());
            });
        }
    }


    @Override
    public int getItemCount() {
        return userIDList.size();
    }

    private Integer findAvailableSeatIndex() {
        List<LiveAudioRoomSeat> seatList = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList();
       // Log.e("Adapter", "findAvailableSeatIndex: " + new Gson().toJson(seatList));
        for (int i = 1; i < seatList.size(); i++) {
            if (seatList.get(i).getUser() == null) {
                return i;
            }
        }
        return null;
    }


    public void addItem(CohostRequest userID) {
        int position = userIDList.size();
        userIDList.add(userID);
        notifyItemInserted(position);
    }

    public void removeItem(CohostRequest userID) {
        int position = userIDList.indexOf(userID);
        if (position != -1) {
            userIDList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void clearItems() {
        userIDList.clear();
        notifyDataSetChanged();
    }

    public void setItems(List<CohostRequest> userIDList) {
        this.userIDList.clear();
        this.userIDList.addAll(userIDList);
        notifyDataSetChanged();
    }

    private void getProfile(ProfileRequest request, RoundedImageView memberImage, RoomRequestViewHolder holder) {
        apiInterface.getProfile(request).enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && com.cashgate.chobi.utils.Constants.TAG_TRUE.equals(response.body().getStatus())) {
                    Glide.with(holder.itemView.getContext())
                            .load(response.body().getUserImage())
                            .placeholder(R.mipmap.ic_launcher)
                            .error(R.mipmap.ic_launcher)
                            .into(memberImage);
                    playGiftAnimation2(holder.itemView.getContext(), holder.svgaCommenter, response.body().getIs_crown_url());
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                // ignore silently or log error
            }
        });
    }

    public static void playGiftAnimation2(Context context, SVGAImageView svgaImage, String crown_url) {
        if(!crown_url.isEmpty()) {
            svgaImage.setVisibility(View.VISIBLE);
            SVGAParser parser = new SVGAParser(context);

            try {
                parser.decodeFromURL(
                        new URL(crown_url),
                        new SVGAParser.ParseCompletion() {

                            @Override
                            public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                                SVGADrawable drawable = new SVGADrawable(videoItem);
                                svgaImage.setImageDrawable(drawable);
                                svgaImage.startAnimation();
                            }

                            @Override
                            public void onError() {
                                svgaImage.setVisibility(View.INVISIBLE);
                            }
                        },
                        null   // ✅ REQUIRED third argument
                );

            } catch (MalformedURLException e) {
                e.printStackTrace();
                svgaImage.setVisibility(View.INVISIBLE);
            }
        }
    }


    static class RoomRequestViewHolder extends RecyclerView.ViewHolder {
        TextView memberName, agree, disagree;
        RoundedImageView memberImage;

        SVGAImageView svgaCommenter ;

        public RoomRequestViewHolder(@NonNull View itemView) {
            super(itemView);
            memberName = itemView.findViewById(R.id.live_member_item_name);
            memberImage = itemView.findViewById(R.id.live_member_item_icon);
            agree = itemView.findViewById(R.id.live_member_item_agree);
            disagree = itemView.findViewById(R.id.live_member_item_disagree);
            svgaCommenter = itemView.findViewById(R.id.svgaCommenter);
        }
    }
}
