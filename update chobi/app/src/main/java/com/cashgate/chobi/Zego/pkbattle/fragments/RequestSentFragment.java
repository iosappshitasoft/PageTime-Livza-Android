package com.cashgate.chobi.Zego.pkbattle.fragments;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.activity.onCoHostClicked;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestType;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequestCallback;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequest;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class RequestSentFragment extends Fragment {

    ApiInterface apiInterface;
    List<Map<String,String>> roomRequestList= new ArrayList<>();
    RecyclerView roomRequestRV;
    ArrayList<StreamDetails.LiveViewers> tempViewList = new ArrayList<>();
    String from;
    ViewersTestAdapter viewersTestAdapter;
    List<String> guestRequestedUsers = new ArrayList<>();
    onCoHostClicked onCoHostClick;

    public RequestSentFragment(ArrayList<StreamDetails.LiveViewers> tempViewListt, String fromm, List<Map<String, String>> roomRequestListt, List<String> guestRequestedUserss, onCoHostClicked onCoHostClicked) {
        this.tempViewList = tempViewListt;
        this.from = fromm;
        this.roomRequestList = roomRequestListt;
        this.guestRequestedUsers = guestRequestedUserss;
        this.onCoHostClick = onCoHostClicked;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);

        roomRequestRV = view.findViewById(R.id.roomRequestRV);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        roomRequestRV.setLayoutManager(linearLayoutManager);
        viewersTestAdapter = new ViewersTestAdapter(getContext(), tempViewList, from, onCoHostClick);
        roomRequestRV.setAdapter(viewersTestAdapter);
        roomRequestRV.setHasFixedSize(true);
        viewersTestAdapter.notifyDataSetChanged();

        return view;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        context = context;
    }

    public class ViewersTestAdapter extends RecyclerView.Adapter<ViewersTestAdapter.MyViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewersList;
        Context context;
        Random rnd;
        int row_index = -1;
        String from;
        onCoHostClicked coHostClicked;


        public ViewersTestAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewersList, String from, onCoHostClicked onCoHostClick) {
            this.viewersList = viewersList;
            this.context = context;
            rnd = new Random();
            this.from = from;
            this.coHostClicked = onCoHostClick;
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.mls_item_live_user, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final StreamDetails.LiveViewers viewer = viewersList.get(position);
            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            Glide.with(getActivity()).load(viewer.getUserImage())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.mipmap.ic_launcher)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(holder.userImage);


            holder.txt_viewer_name.setText(viewer.getUserName());
            holder.live_member_item_name.setText("Joined the live");

            if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                holder.txt_invite_send.setText("يرسل");
            } else {
                holder.txt_invite_send.setText("Invite");
            }

            Log.e("Reques sent from:" , from +"test");
            Log.e("Reques sent guestRequestedUsers:" , guestRequestedUsers.size() +"test");
            if (from.equals("request")) {
                holder.txt_invite_send.setVisibility(VISIBLE);
                for (String str : guestRequestedUsers) {
                    Log.e("RequestRequestedUsers:" , guestRequestedUsers.size() +"test");
                    if (str.equals(viewer.userId)) {
                       holder.txt_invite_send.setText(getString(R.string.text_req_send));
                       // holder.txt_invite_send.setText("Sent");
                        break;
                    }
                }
            } else {
                holder.txt_invite_send.setVisibility(GONE);
            }

            holder.item_lay.setOnClickListener(v->{
                App.preventMultipleClick(v);
               // getProfile(viewer.userId,"profile");
            });
            holder.txt_invite_send.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.e("value",checkUserInRequestList(viewer.getUserId())+"hi");
                    if (!checkUserInRequestList(viewer.getUserId())){
                       // bottomDialogViewers.dismiss();
                        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                            if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("يرسل")) {
                                row_index = position;
                               // sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), position + "");
                                coHostClicked.onSendRequest("host",viewer.getUserName(), viewer.getUserId(), position + "");

                                notifyDataSetChanged();
                            } else if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("تم ارسال الطلب")) {
                                Toast.makeText(getActivity(), "طلب إرسال وانتظار الموافقة", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("Sent")) {
                                row_index = position;
                                String[] mRoomRequestID = {null};
                                ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                                ZEGOSDKUser hostUser = ZEGOLiveStreamingManager.getInstance().getHostUser();
                                RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(mRoomRequestID[0]);
                                if (roomRequest == null) {
                                    JSONObject jsonObject = new JSONObject();
                                    try {
                                        jsonObject.put("room_request_type", RoomRequestType.INVITE_COHOST);
                                    } catch (JSONException e) {

                                    }
                                    ZEGOSDKManager.getInstance().zimService.sendRoomRequest(hostUser.userID, jsonObject.toString(),
                                            new RoomRequestCallback() {
                                                @Override
                                                public void onRoomRequestSend(int errorCode, String requestID) {
                                                    if (errorCode == 0) {
                                                        Toast.makeText(getActivity(), getString(R.string.request_send_successfully), Toast.LENGTH_SHORT).show();
                                                        mRoomRequestID[0] = requestID;
                                                        Log.e( "onRoomRequestSend:" , errorCode + ":::" + requestID);
                                                       // use interface here
                                                       // sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), position + "");
                                                        coHostClicked.onSendRequest("host",viewer.getUserName(), viewer.getUserId(), position + "");

                                                    }
                                                }
                                            });
                                }
                                notifyDataSetChanged();
                            } /*else if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("Request Sent")) {
                                Toast.makeText(getActivity(), getString(R.string.text_request_send), Toast.LENGTH_SHORT).show();
                            }*/else if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("Sent")) {
                                Toast.makeText(getActivity(), getString(R.string.text_request_send), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }else{
                        Toast.makeText(getActivity(), getString(R.string.already_request_received_from_this_guest), Toast.LENGTH_SHORT).show();
                    }

                }
            });

            if (row_index == position) {
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    holder.txt_invite_send.setText("تم ارسال الطلب");
                } else {
                 /*   holder.txt_invite_send.setText("Request Sent");*/
                    holder.txt_invite_send.setText("Sent");
                }
            }
        }

        @Override
        public int getItemCount() {
            return viewersList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            LinearLayout item_lay;
            ImageView userImage;
            TextView txt_viewer_name, txt_invite_send, live_member_item_name;

            public MyViewHolder(View view) {
                super(view);
                item_lay = view.findViewById(R.id.item_lay);
                userImage = view.findViewById(R.id.userImage);
                txt_viewer_name = view.findViewById(R.id.txt_viewer_name);
                txt_invite_send = view.findViewById(R.id.txt_invite_send);
                live_member_item_name = view.findViewById(R.id.live_member_item_name);
            }
        }

    }

    public boolean checkUserInRequestList(String user_id) {
        if (!roomRequestList.isEmpty()) {
            Log.e("Checkuserinrequest : " ,"enters");
            for (Map<String, String> map : roomRequestList) {
                if (map.get("user_id").equalsIgnoreCase(user_id)) {
                    return true;
                }
            }
        }
        return false;
    }
}
