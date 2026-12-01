/*
package com.cashgate.chobi.Zego.LiveStreaming;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.MODIFY_AUDIO_SETTINGS;
import static android.Manifest.permission.READ_MEDIA_AUDIO;
import static android.Manifest.permission.READ_MEDIA_IMAGES;
import static android.Manifest.permission.READ_MEDIA_VIDEO;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.hardware.Camera;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.AppCenter;
import com.cashgate.chobi.Zego.ExpressManager;
import com.cashgate.chobi.Zego.Model.CohostListModel;
import com.cashgate.chobi.Zego.Model.GiftList;
import com.cashgate.chobi.Zego.Model.Viewer;
import com.cashgate.chobi.Zego.ZegoDeviceUpdateType;
import com.cashgate.chobi.Zego.ZegoMediaOptions;
import com.cashgate.chobi.Zego.ZegoParticipant;
import com.cashgate.chobi.addon.livestream.external.heartlayout.HeartLayout;
import com.cashgate.chobi.addon.livestream.external.helper.CustomLayoutManager;
import com.cashgate.chobi.addon.livestream.external.helper.LocaleManager;
import com.cashgate.chobi.addon.livestream.external.helper.SocketIO;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.addon.livestream.external.utils.Constants;
import com.cashgate.chobi.addon.livestream.external.utils.GetSet;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.databinding.MlsActivityLivestreamingNewBinding;
import com.cashgate.chobi.databinding.MlsLivestreamingNewBinding;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.FollowRequest;
import com.cashgate.chobi.model.FollowResponse;
import com.cashgate.chobi.model.Gift;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.StartStreamResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;
import com.opensource.svgaplayer.SVGACallback;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.permissionx.guolindev.PermissionX;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutionException;


import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.callback.IZegoRoomLoginCallback;
import im.zego.zegoexpress.constants.ZegoRoomStateChangedReason;
import im.zego.zegoexpress.constants.ZegoUpdateType;
import im.zego.zegoexpress.entity.ZegoRoomExtraInfo;
import im.zego.zegoexpress.entity.ZegoStream;
import im.zego.zegoexpress.entity.ZegoUser;
import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MLSActivityNew extends AppCompatActivity implements View.OnClickListener , SocketIO.SocketEvents,
        GestureDetector.OnGestureListener, GestureDetector.OnDoubleTapListener{

    private static final String TAG = "MLS";
    Context context;
    private int resultCode = RESULT_CANCELED;
    int displayHeight, displayWidth;
    ArrayList<String> liveUsersList = new ArrayList<>();
    ArrayList<String> liveUsersListName = new ArrayList<>();
    public static final String HOST_ID = "hostID";
    private CommentsAdapter commentsAdapter;
    private CustomLayoutManager commentLayoutManager;
    private LinearLayoutManager linearLayoutManager;
    RecyclerView rv_comments,rvViewers;
    private ViewerListViewAdapter viewerListAdapter;
    ViewersAdapter viewersAdapter;
    ViewersTestAdapter viewersTestAdapter;
    LinearLayout lay_view;
    TextView tv_lottie_count;
    RelativeLayout relative_lottie_view;
    ArrayList<StreamDetails.LiveViewers> viewersList = new ArrayList<>();
    ArrayList<StreamDetails.LiveViewers> tempViewList = new ArrayList<>();
    ArrayList<Viewer> list_viewer = new ArrayList<Viewer>();
    ArrayList<HashMap<String, String>> commentList = new ArrayList<HashMap<String, String>>();
    EditText edtMessage;
    private int giftPosition = 0, finalGiftPosition = -1;
    String icon_type, svga_file, likes_count = "0", html_video_file, html_audio_file;
    int selected_gift_id = 0;
    String  publisherName,selected_userId_forGift = "", selected_userName_forGift = "", currentDuration = null, inviteApiLink = null, inviteSocketLink = null, hostName, hostImage, user_type, userId,userName,  camerastatus, from = "", hostID = "", type, streamName, streamImage, publisherId,title, streamToken, streamLink, task_id, streamId, streamId_final , hostId;
    private SocketIO socketIO;
    private Socket mSocket;
    private HeartLayout heartLay;
    private String userLikeColor;
    private ListenableFuture<ProcessCameraProvider> cameraProviderFuture;
    private int lensFacing = Camera.CameraInfo.CAMERA_FACING_FRONT;
    private int publisherColor;
    private ApiInterface apiInterface;
    private com.cashgate.chobi.utils.api.ApiInterface apiInterfaceforProfile;
    RelativeLayout mainLay;
    ImageView img_animation_gif;
    RelativeLayout lay_relative_single,lay_relative_multiple;
    LinearLayout linear_one,linear_two,linear_three, lay_invite;
    LinearLayout linear_ll1_,linear_ll2_;
    LinearLayout linear_ll11,linear_ll12,linear_ll13;
    LinearLayout linear_ll21,linear_ll22,linear_ll23;
    LinearLayout linear_ll31,linear_ll32,linear_ll33;
    LinearLayout handsJoinLay;
    TextureView texture_view_single,texture_view_ll11,texture_view_ll12,texture_view_ll13;
    TextureView texture_view_ll21,texture_view_ll22,texture_view_ll23;
    TextureView texture_view_ll31,texture_view_ll32,texture_view_ll33;
    TextView tv_name_11,tv_diamond_11,tv_diamond_11_host,tv_name_12,tv_diamond_12, tv_username_21,tv_diamond_21, tv_diamond_22, tv_name_22, tv_name_13, tv_diamond_13;
    TextView tv_diamond_23,tv_name_23, tv_name_31, tv_diamond_31, tv_name_32, tv_diamond_32, tv_name_33, tv_diamond_33;
    ToggleButton toggle_all_host,idSwitch_11_single,idSwitch_12,idSwitch_13,idSwitch_21,idSwitch_22,idSwitch_23,idSwitch_31,idSwitch_32,idSwitch_33;
    ImageView btnGift, btnSend, img_close_;
    RoundedImageView userProfileImage, userProfileImageNew;
    private StreamDetails streamInfo;
    private StreamDetails streamData;
    BottomSheetDialog bottomDialogAccept,bottomDialogForGift,bottomDialogViewers;
    RelativeLayout layout_linear_main;
    TextView tv_header_text;
    RecyclerView recycler_viewers;
    TextView txtViewCountTwo, txtView_Heading, txtView_Heading_new;

    ImageView img_11_mic_on_only_host,img_11_mic_off_only_host,img_11_video_off_only_host,img_11_video_on_only_host,img_11_camera_front_only_host,img_11_camera_back_only_host;
    ImageView img_11_mic_on,img_11_mic_off,img_11_video_on,img_11_video_off,img_11_camera_front,img_11_camera_back;
    ImageView img_12_mic_on,img_12_mic_off,img_12_video_on,img_12_video_off,img_12_camera_front,img_12_camera_back;
    ImageView img_13_mic_on,img_13_mic_off,img_13_video_on,img_13_video_off,img_13_camera_front,img_13_camera_back;
    ImageView img_21_mic_on,img_21_mic_off,img_21_video_on,img_21_video_off,img_21_camera_front,img_21_camera_back;
    ImageView img_22_mic_on,img_22_mic_off,img_22_video_on,img_22_video_off,img_22_camera_front,img_22_camera_back;
    ImageView img_23_mic_on,img_23_mic_off,img_23_video_on,img_23_video_off,img_23_camera_front,img_23_camera_back;
    ImageView img_31_mic_on,img_31_mic_off,img_31_video_on,img_31_video_off,img_31_camera_front,img_31_camera_back;
    ImageView img_32_mic_on,img_32_mic_off,img_32_video_on,img_32_video_off,img_32_camera_front,img_32_camera_back;
    ImageView img_33_mic_on,img_33_mic_off,img_33_video_on,img_33_video_off,img_33_camera_front,img_33_camera_back;

    LinearLayout lay_one, lay_21, lay_12, lay_22, lay_13, lay_23, lay_31, lay_32, lay_33;
    SVGAImageView svgaImageView;
    WebView webView;
    MediaPlayer mediaPlayer;
    SVGAParser parser;
    TextView textView_likecount;
    ImageView img_11_mic_on_single,img_11_mic_off_single,img_11_video_on_single,img_11_video_off_single,img_11_camera_front_single,img_11_camera_back_single;
    TextView tv_diamond_11_single,tv_diamond;
    HeartLayout heartLay_single;
    ProgressBar progressBar;
    private final int REQUEST_EXTERNAL_STORAGE = 1;
    LottieAnimationView lottieCountDown;
    LinearLayout lay_only_host, lay_all_host,lay_host_, linear_seat_host_bottom_diamond_host, linear_seat_host_bottom_diamond;

    private MlsLivestreamingNewBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        binding = DataBindingUtil.setContentView(this, R.layout.mls_livestreaming_new);

        ExpressManager.getInstance().createEngine(getApplication(), AppCenter.appID);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN |
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        apiInterfaceforProfile =  com.cashgate.chobi.utils.api.ApiClient.getClient().create(com.cashgate.chobi.utils.api.ApiInterface.class);
        context = MLSActivityNew.this;
        this.cameraProviderFuture = ProcessCameraProvider.getInstance(MLSActivityNew.this);
        for (int i=0;i<9;i++){
            gemsUpdatearray.add(0);
        }

        initView();
        initSocket();

        Intent in = getIntent();
        from = in.getStringExtra(Constants.TAG_FROM);
        type = in.getStringExtra(Constants.TAG_TYPE);
        title = in.getStringExtra(StreamConstants.TAG_TITLE);
        streamName = in.getStringExtra(StreamConstants.TAG_STREAM_NAME);
        streamLink = in.getStringExtra(StreamConstants.TAG_INVITE_LINK);
        streamToken = in.getStringExtra(StreamConstants.TAG_TOKEN);
        publisherName = in.getStringExtra("publisherName");


        txtView_Heading.setText(title);
        txtView_Heading_new.setText(publisherName);
        getStreamDetails();
        parser = new SVGAParser(MLSActivityNew.this);
        tv_name_11.setText(publisherName);
        mediaPlayer = new MediaPlayer();


        if(from.equals("host")){
            user_type = "host";
            hostId = GetSet.getUserId();
            userId = GetSet.getUserId();
            camerastatus = getIntent().getStringExtra("cameraStatus");
            handsJoinLay.setVisibility(GONE);
            lay_invite.setVisibility(VISIBLE);
            img_11_camera_front.setVisibility(VISIBLE);
            img_11_video_on.setVisibility(VISIBLE);
            btnGift.setVisibility(VISIBLE);
            if(camerastatus.equals("0")){
                ZegoExpressEngine.getEngine().useFrontCamera(false);
            }else {
                ZegoExpressEngine.getEngine().useFrontCamera(true);
            }
            Glide.with(MLSActivityNew.this).load(GetSet.getImageUrl())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.drawable.default_profile_image)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(userProfileImageNew);

            if(!liveUsersList.contains(hostId)){
                liveUsersList.add(hostId);
                liveUsersListName.add(publisherName);
            }

            onJoinRoomClicked(true);

        }else if(from.equals("cohost")){

            hostId = in.getStringExtra("hostId");
            hostName = in.getStringExtra("hostName");
            hostImage = in.getStringExtra("hostImage");
            userId = GetSet.getUserId();
            user_type = "cohost";

            img_close_.setImageResource(R.drawable.mls_icon_close);
            if(!liveUsersList.contains(hostId)){
                liveUsersList.add(hostId);
                requestData(hostId);
                liveUsersListName.add(publisherName);
            }

            Glide.with(MLSActivityNew.this).load(hostImage)
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.drawable.default_profile_image)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(userProfileImageNew);

            onJoinRoomClicked(true);

        }else {

            user_type = "viewer";
            hostId = in.getStringExtra("hostId");
            hostName = in.getStringExtra("hostName");
            hostImage = in.getStringExtra("hostImage");
            userId = GetSet.getUserId();
            img_close_.setImageResource(R.drawable.mls_icon_close);

            Glide.with(MLSActivityNew.this)
                    .load(hostImage)
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image)
                    .into(userProfileImageNew);

            if(!liveUsersList.contains(hostId)){
                liveUsersList.add(hostId);
                liveUsersListName.add(publisherName);
            }

            onJoinRoomClicked(false);

        }

        initBottomViewersDialog();

        ExpressManager.getInstance().setExpressHandler(new ExpressManager.ExpressManagerHandler() {
            @Override
            public void onRoomUserUpdate(String roomID, ZegoUpdateType updateType, ArrayList<ZegoUser> userList) {
                Log.e(TAG,"onRoomUserUpdate : " + updateType +", size : " +userList.size());

                if (updateType == ZegoUpdateType.ADD) {
                    //Host Side
                    //when new user added, enters here.

                    for (int i = 0; i < userList.size(); i++) {
                        ZegoUser user = userList.get(i);
                        // Log.e(TAG," onRoomUserUpdate userId & userName: "+ user.userID +", " + user.userName);
                    }
                } else {
                    //onRoomUserUpdate : DELETE
                    ZegoParticipant localParticipant = ExpressManager.getInstance().getLocalParticipant();

                    //Host side
                    //when user exits this will calls.
                    for (int i = 0; i < userList.size(); i++) {
                        ZegoUser user = userList.get(i);
                        Log.e(TAG," Exited userId & userName: "+ user.userID +", " + user.userName);

                        if(liveUsersList.contains(user.userID)){
                            //   Log.e(TAG,"before size :" +liveUsersList.size() +"test");
                            liveUsersList.remove(user.userID);
                            liveUsersListName.remove(user.userName);
                            //   Log.e(TAG,"after size  :"+liveUsersList.size() +"test");
                            resetView("delete");
                        }
                    }

                }

            }

            @Override
            public void onRoomStreamUpdate(String roomID, ZegoUpdateType updateType, ArrayList<ZegoStream> streamList) {
                Log.e(TAG,"onRoomStreamUpdate : " + updateType +" Size : " + streamList.size());
                if (updateType == ZegoUpdateType.ADD) {
                    for(int i=0; i< streamList.size(); i++){
                        ZegoStream user = streamList.get(i);

                        if (!liveUsersList.contains(user.user.userID)) {
                            liveUsersList.add(streamList.get(i).user.userID);
                            requestData(streamList.get(i).user.userID);
                            liveUsersListName.add(streamList.get(i).user.userName.replace(streamList.get(i).user.userID,""));
                            Log.e(TAG, "added userId & name :" + streamList.get(i).user.userID + " , " + streamList.get(i).user.userName);
                            resetView("remote");
                        }
                    }
                }else {

                    for (int i = 0; i < streamList.size(); i++) {
                        ZegoStream user = streamList.get(i);
                        //this function for other users when host decides to close this current live
                        if(user.user.userID.equals(hostId)){
                            unSubscribeStream();
                            ExpressManager.getInstance().leaveRoom();
                            Toast.makeText(context, getString(R.string.text_end_stream), Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        if(liveUsersList.contains(user.user.userID)){
                            liveUsersList.remove(user.user.userID);
                            liveUsersListName.remove(user.user.userName);
                            resetView("delete");
                        }
                    }
                }

            }

            @Override
            public void onRoomUserDeviceUpdate(ZegoDeviceUpdateType updateType, String userID, String userName, String roomID) {
                Log.e(TAG, "onRoomUserDeviceUpdate() called with: updateType = [" + updateType + "], userID = [" + userID
                        + "], roomID = [" + roomID + "]" + "userId :" +userId +" / hostId : " + hostID);

                int array_size = liveUsersList.size();
                if (updateType == ZegoDeviceUpdateType.cameraOpen) {
                    if(array_size == 1){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        }

                    } else if(array_size == 2){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() + 0.5f);
                        }
                    } else if(array_size == 3){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() + 0.5f);
                        }
                    }else if(array_size == 4){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll21.setAlpha(texture_view_ll21.getAlpha() + 0.5f);
                        }
                    }else if(array_size == 5){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() + 0.5f);
                        }
                    }else if(array_size == 6){

                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() + 0.5f);
                        }
                    }else if(array_size == 7){

                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(6).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() + 0.5f);
                        }
                    }else if(array_size == 8){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(6).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(7).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() + 0.5f);
                        }
                    }else if(array_size == 9){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() + 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(6).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(7).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() + 0.5f);
                        }else if(liveUsersList.get(8).equals(userID)){
                            texture_view_ll21.setAlpha(texture_view_ll21.getAlpha() + 0.5f);
                        }
                    }

                }
                else if (updateType == ZegoDeviceUpdateType.cameraClose)  {

                    if(array_size == 1){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        }
                    } else if(array_size == 2){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() - 0.5f);
                        }
                    } else if(array_size == 3){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() - 0.5f);
                        }
                    }else if(array_size == 4){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll21.setAlpha(texture_view_ll21.getAlpha() - 0.5f);
                        }
                    }else if(array_size == 5){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() - 0.5f);
                        }
                    }else if(array_size == 6){


                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() - 0.5f);
                        }
                    }else if(array_size == 7){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(6).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() - 0.5f);
                        }
                    }else if(array_size == 8){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(6).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(7).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() - 0.5f);
                        }
                    }else if(array_size == 9){
                        if(liveUsersList.get(0).equals(userID)){
                            texture_view_ll11.setAlpha(texture_view_ll11.getAlpha() - 0.5f);
                        } else if(liveUsersList.get(1).equals(userID)){
                            texture_view_ll13.setAlpha(texture_view_ll13.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(2).equals(userID)){
                            texture_view_ll31.setAlpha(texture_view_ll31.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(3).equals(userID)){
                            texture_view_ll32.setAlpha(texture_view_ll32.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(4).equals(userID)){
                            texture_view_ll33.setAlpha(texture_view_ll33.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(5).equals(userID)){
                            texture_view_ll23.setAlpha(texture_view_ll23.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(6).equals(userID)){
                            texture_view_ll12.setAlpha(texture_view_ll12.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(7).equals(userID)){
                            texture_view_ll22.setAlpha(texture_view_ll22.getAlpha() - 0.5f);
                        }else if(liveUsersList.get(8).equals(userID)){
                            texture_view_ll21.setAlpha(texture_view_ll21.getAlpha() - 0.5f);
                        }
                    }


                }
                else if(updateType == ZegoDeviceUpdateType.micMute){
                    if(userID.equals(hostId)){
                        img_11_mic_on.setVisibility(GONE);
                        img_11_mic_off.setVisibility(VISIBLE);
                    }

                    if(array_size == 1){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        }
                    } else if(array_size == 2){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(GONE);
                            img_12_mic_off.setVisibility(VISIBLE);
                        }
                    } else if(array_size == 3){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(GONE);
                            img_12_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_22_mic_on.setVisibility(GONE);
                            img_22_mic_off.setVisibility(VISIBLE);
                        }
                    }else if(array_size == 4){

                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(GONE);
                            img_12_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_21_mic_on.setVisibility(GONE);
                            img_21_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(3).equals(userID)){
                            img_22_mic_on.setVisibility(GONE);
                            img_22_mic_off.setVisibility(VISIBLE);
                        }
                    }else if(array_size == 5){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(GONE);
                            img_12_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(GONE);
                            img_31_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(GONE);
                            img_32_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(GONE);
                            img_33_mic_off.setVisibility(VISIBLE);
                        }
                    }else if(array_size == 6){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(GONE);
                            img_13_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(GONE);
                            img_31_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(GONE);
                            img_32_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(GONE);
                            img_33_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(GONE);
                            img_23_mic_off.setVisibility(VISIBLE);
                        }
                    }else if(array_size == 7){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(GONE);
                            img_13_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(GONE);
                            img_31_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(GONE);
                            img_32_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(GONE);
                            img_33_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(GONE);
                            img_23_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(6).equals(userID)){
                            img_12_mic_on.setVisibility(GONE);
                            img_12_mic_off.setVisibility(VISIBLE);
                        }
                    }else if(array_size == 8){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(GONE);
                            img_13_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(GONE);
                            img_31_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(GONE);
                            img_32_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(GONE);
                            img_33_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(GONE);
                            img_23_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(6).equals(userID)){
                            img_12_mic_on.setVisibility(GONE);
                            img_12_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(7).equals(userID)){
                            img_22_mic_on.setVisibility(GONE);
                            img_22_mic_off.setVisibility(VISIBLE);
                        }
                    }else if(array_size == 9){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(GONE);
                            img_11_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(GONE);
                            img_13_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(GONE);
                            img_31_mic_off.setVisibility(VISIBLE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(GONE);
                            img_32_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(GONE);
                            img_33_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(GONE);
                            img_23_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(6).equals(userID)){
                            img_12_mic_on.setVisibility(GONE);
                            img_12_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(7).equals(userID)){
                            img_22_mic_on.setVisibility(GONE);
                            img_22_mic_off.setVisibility(VISIBLE);
                        }else if(liveUsersList.get(8).equals(userID)){
                            img_21_mic_on.setVisibility(GONE);
                            img_21_mic_off.setVisibility(VISIBLE);
                        }
                    }
                }
                else if(updateType == ZegoDeviceUpdateType.micUnmute){
                    if(userID.equals(hostID)){
                        img_11_mic_on.setVisibility(VISIBLE);
                        img_11_mic_off.setVisibility(GONE);
                    }


                    if(array_size == 1){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 2){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(VISIBLE);
                            img_12_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 3){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(VISIBLE);
                            img_12_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_22_mic_on.setVisibility(VISIBLE);
                            img_22_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 4){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(VISIBLE);
                            img_12_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_21_mic_on.setVisibility(VISIBLE);
                            img_21_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(3).equals(userID)){
                            img_22_mic_on.setVisibility(VISIBLE);
                            img_22_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 5){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_12_mic_on.setVisibility(VISIBLE);
                            img_12_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(VISIBLE);
                            img_31_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(VISIBLE);
                            img_32_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(VISIBLE);
                            img_33_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 6){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(VISIBLE);
                            img_13_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(VISIBLE);
                            img_31_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(VISIBLE);
                            img_32_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(VISIBLE);
                            img_33_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(VISIBLE);
                            img_23_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 7){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(VISIBLE);
                            img_13_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(VISIBLE);
                            img_31_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(VISIBLE);
                            img_32_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(VISIBLE);
                            img_33_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(VISIBLE);
                            img_23_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(6).equals(userID)){
                            img_12_mic_on.setVisibility(VISIBLE);
                            img_12_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 8){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(VISIBLE);
                            img_13_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(VISIBLE);
                            img_31_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(VISIBLE);
                            img_32_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(VISIBLE);
                            img_33_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(VISIBLE);
                            img_23_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(6).equals(userID)){
                            img_12_mic_on.setVisibility(VISIBLE);
                            img_12_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(7).equals(userID)){
                            img_22_mic_on.setVisibility(VISIBLE);
                            img_22_mic_off.setVisibility(GONE);
                        }
                    }else if(array_size == 9){
                        if(liveUsersList.get(0).equals(userID)){
                            img_11_mic_on.setVisibility(VISIBLE);
                            img_11_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(1).equals(userID)){
                            img_13_mic_on.setVisibility(VISIBLE);
                            img_13_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(2).equals(userID)){
                            img_31_mic_on.setVisibility(VISIBLE);
                            img_31_mic_off.setVisibility(GONE);
                        } else if(liveUsersList.get(3).equals(userID)){
                            img_32_mic_on.setVisibility(VISIBLE);
                            img_32_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(4).equals(userID)){
                            img_33_mic_on.setVisibility(VISIBLE);
                            img_33_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(5).equals(userID)){
                            img_23_mic_on.setVisibility(VISIBLE);
                            img_23_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(6).equals(userID)){
                            img_12_mic_on.setVisibility(VISIBLE);
                            img_12_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(7).equals(userID)){
                            img_22_mic_on.setVisibility(VISIBLE);
                            img_22_mic_off.setVisibility(GONE);
                        }else if(liveUsersList.get(8).equals(userID)){
                            img_21_mic_on.setVisibility(VISIBLE);
                            img_21_mic_off.setVisibility(GONE);
                        }
                    }
                }
            }


            @Override
            public void onRoomTokenWillExpire(String roomID, int remainTimeInSecond) {

            }

            @Override
            public void onRoomExtraInfoUpdate(String roomID, ArrayList<ZegoRoomExtraInfo> roomExtraInfoList) {
                Log.e(TAG,"onRoomExtraInfoUpdate : " + roomID +"");
                for (ZegoRoomExtraInfo info : roomExtraInfoList) {
                    Log.e(TAG, "onRoomExtraInfoUpdate() called with: info.key = [" + info.key + "], info.value = ["
                            + info.value + "]");
                    if (HOST_ID.equals(info.key)) {
                        hostID = info.value;
                        hostId = info.value;
                        ExpressManager.getInstance().setRemoteVideoView_Single(hostID, texture_view_ll11);

                    }
                }
            }

            @Override
            public void onRoomStateChanged(String roomID, ZegoRoomStateChangedReason reason, int errorCode, JSONObject extendedData) {
                Log.e(TAG,"onRoomStateChanged : " + roomID +"");

                if(liveUsersList.size() == 1){
                    RelativeLayout.LayoutParams llp = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
                    layout_linear_main.setLayoutParams(llp);
                }
            }
        });

        Log.d(TAG, "onCreate: "+com.cashgate.chobi.helper.LocaleManager.getLanguageCode(MLSActivityNew.this).equalsIgnoreCase("ar"));

        if(com.cashgate.chobi.helper.LocaleManager.getLanguageCode(MLSActivityNew.this).equalsIgnoreCase("ar")){
            edtMessage.setHint("اكتب رسالتك");
            rv_comments.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

    }

    public void checkStreamType(String from){
        if(liveUsersList.size() == 1){
            lay_only_host.setVisibility(VISIBLE);
            lay_all_host.setVisibility(GONE);
            linear_seat_host_bottom_diamond.setVisibility(GONE);
            if(!from.equals("host")){
                lay_host_.setVisibility(GONE);
            }
        }else{
            lay_only_host.setVisibility(GONE);
            lay_all_host.setVisibility(VISIBLE);
            linear_seat_host_bottom_diamond.setVisibility(VISIBLE);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ZegoExpressEngine.getEngine().enableCamera(false);

    }

    @Override
    protected void onResume() {
        super.onResume();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ZegoExpressEngine.getEngine().enableCamera(true);

    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        ExpressManager.getInstance().leaveRoom();

        if (mSocket != null && mSocket.connected()) {
            mSocket.disconnect();
            mSocket.off(Socket.EVENT_CONNECT, onConnect);
            mSocket.off(StreamConstants.TAG_MESSAGE_RECEIVED, _msgReceived);
            mSocket.off(StreamConstants.TAG_STREAM_INFO, _streamInfo);
            mSocket.off(StreamConstants.TAG_SUBSCRIBER_LEFT, _subscriberLeft);
            mSocket.off(StreamConstants.TAG_STREAM_BLOCKED, _streamBlocked);
            mSocket.off(StreamConstants.TAG_SEND_GIFT_STATUS,_giftStatus);
        }
        try{
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer.reset();
                mediaPlayer = null;
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        handler.removeCallbacks(runnable);

    }

    //zego_cloud livestream
    private void onJoinRoomClicked(boolean asHost) {
        PermissionX.init(this)
                .permissions(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                .request((allGranted, grantedList, deniedList) -> {
                    if (allGranted) {

                        if(from.equals("host")){

                            joinRoom(streamName ,asHost, new IZegoRoomLoginCallback() {
                                @Override
                                public void onRoomLoginResult(int errorCode, JSONObject jsonObject) {
                                    ZegoParticipant localParticipant = ExpressManager.getInstance().getLocalParticipant();

                                    ExpressManager.getInstance().setRoomExtraInfo(HOST_ID, localParticipant.userID);
                                    hostId = localParticipant.userID;
                                    hostID = localParticipant.userID;
                                    userId = localParticipant.userID;
                                    userName = localParticipant.name;
                                    user_type = "host";
                                    checkStreamType("host");
                                    ExpressManager.getInstance().setLocalVideoView(texture_view_ll11);


                                    // TODO ->app link is now bychatt.link , need to change this
                                    Task<ShortDynamicLink> shortLinkTask = getStreamShareLink(streamLink);
                                    Log.e(TAG,"shank : " +shortLinkTask.toString());
                                    shortLinkTask.addOnCompleteListener(MLSActivityNew.this, new OnCompleteListener<ShortDynamicLink>() {
                                        @Override
                                        public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                                            if (task.isSuccessful()) {
                                                Uri shortLink = task.getResult().getShortLink();
                                                inviteApiLink = "" + shortLink;
                                                inviteSocketLink = GetSet.getUserName() + " " + getString(R.string.stream_share_description) + " " + shortLink;
                                                startStream();

                                            }else {
                                                inviteApiLink = streamLink;
                                                startStream();
                                            }
                                        }
                                    }).addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            inviteApiLink = streamLink;
                                            startStream();

                                        }
                                    });

                                }
                            });

                        }else if(from.equals("cohost")){
                            joinRoom(streamName ,asHost, new IZegoRoomLoginCallback() {
                                @Override
                                public void onRoomLoginResult(int errorCode, JSONObject jsonObject) {
                                    ZegoParticipant localParticipant = ExpressManager.getInstance().getLocalParticipant();
                                    userId = localParticipant.userID;
                                    userName = localParticipant.name;
                                    liveUsersList.add(localParticipant.userID);
                                    requestData(localParticipant.userID);
                                    liveUsersListName.add(localParticipant.name);
                                    img_close_.setImageResource(R.drawable.mls_icon_close);
                                    user_type = "cohost";
                                    checkStreamType("cohost");
                                    getStreamInfo(streamName);
                                    subscribeStream();
                                    handsJoinLay.setVisibility(GONE);
                                    btnGift.setVisibility(VISIBLE);
                                    resetView("local");

                                }
                            });
                        }else {
                            joinRoom(streamName ,asHost, new IZegoRoomLoginCallback() {
                                @Override
                                public void onRoomLoginResult(int errorCode, JSONObject jsonObject) {
                                    user_type = "viewer";
                                    checkStreamType("viewer");
                                    subscribeStream();
                                    sendUserJoined();
                                    getStreamInfo(streamName);
                                    btnGift.setVisibility(VISIBLE);
                                    getStreamDetails();
                                }
                            });
                        }
                    }
                });
    }


    public Task<ShortDynamicLink> getStreamShareLink(String shareLink) {

        String url = Constants.APP_SHARE_URL + "/" + shareLink;
        Task<ShortDynamicLink> shortLinkTask = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLink(Uri.parse(url))
                .setDomainUriPrefix("https://" + context.getString(R.string.dynamic_link_filter) + "/")
                .setIosParameters(new DynamicLink.IosParameters.Builder(context.getString(R.string.ios_bundle_id))
                        .setAppStoreId(context.getString(R.string.ios_app_store_id))
                        .setCustomScheme(context.getString(R.string.ios_bundle_id))
                        .build())
                .setAndroidParameters(new DynamicLink.AndroidParameters.Builder(BuildConfig.APPLICATION_ID)
                        .build())
                .setSocialMetaTagParameters(
                        new DynamicLink.SocialMetaTagParameters.Builder()
                                .setTitle("CHOBI")
                                .setDescription("This link works whether the app is installed or not!")
                                .setImageUrl(Uri.parse("https://firebasestorage.googleapis.com/v0/b/hiddy-89381.appspot.com/o/Untitled%202.png?alt=media&token=5662a93b-1764-43ab-8aee-9e12ab64337b"))
                                .build())
                .buildShortDynamicLink();

        return shortLinkTask;
    }

    public void startStream() {

        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put(StreamConstants.TAG_TITLE, title);
        map.put(StreamConstants.TAG_NAME,streamName);
        map.put(Constants.TAG_TYPE,type);
        map.put(StreamConstants.TAG_STREAM_TOKEN, com.cashgate.chobi.model.GetSet.getStreamToken());
        map.put(StreamConstants.TAG_INVITE_LINK, inviteApiLink+ "");
        map.put(StreamConstants.TAG_RECORDING, "" + true);
        Call<StartStreamResponse> call3 = apiInterface.startStream(*/
/*GetSet.getToken(),*//*
 map);
        call3.enqueue(new Callback<StartStreamResponse>() {
            @Override
            public void onResponse(Call<StartStreamResponse> call, Response<StartStreamResponse> response) {
                if (response.body().getStatus().equals("true")) {
                    publishStream();
                    getStreamInfo(streamName);
                    task_id = response.body().getTaskId();
                }
            }

            @Override
            public void onFailure(Call<StartStreamResponse> call, Throwable t) {
                // Log.e(TAG, "onFailure: " + t.getMessage());
                call.cancel();
            }
        });

    }

    private void publishStream() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(Constants.TAG_TYPE, type);
            if (mSocket.connected()) {
                mSocket.emit(StreamConstants.TAG_PUBLISH_STREAM, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    //zego_cloud
    private void joinRoom(String roomID, boolean joinAsHost , IZegoRoomLoginCallback callback) {
        Random random = new Random(System.currentTimeMillis());
        String token = com.cashgate.chobi.model.GetSet.getStreamToken();
        String userID = GetSet.getUserId();
        String username = GetSet.getUserName();
        ZegoUser user = new ZegoUser(userID, username);
        int mediaOptions = ZegoMediaOptions.autoPlayAudio | ZegoMediaOptions.autoPlayVideo;
        if (joinAsHost) {
            mediaOptions = mediaOptions |
                    ZegoMediaOptions.publishLocalAudio | ZegoMediaOptions.publishLocalVideo;
        }
        ExpressManager.getInstance().joinRoom(streamName, user, mediaOptions, token, new IZegoRoomLoginCallback() {
            @Override
            public void onRoomLoginResult(int errorCode, JSONObject jsonObject) {
                if (callback != null) {
                    callback.onRoomLoginResult(errorCode, jsonObject);
                }
            }
        });
    }

    public void resetView(String from){
        //from = local / remote
        int i = liveUsersList.size();
        if(liveUsersList.size() > 1){
            RelativeLayout.LayoutParams llp = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            llp.addRule(RelativeLayout.BELOW, R.id.lay_stream_details);
            llp.height = (int) (displayHeight * 0.5);
            lay_relative_multiple.setLayoutParams(llp);
            lay_only_host.setVisibility(GONE);
            lay_all_host.setVisibility(VISIBLE);
            linear_seat_host_bottom_diamond.setVisibility(VISIBLE);
        }else {
            RelativeLayout.LayoutParams llp = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            lay_relative_multiple.setLayoutParams(llp);
            lay_only_host.setVisibility(VISIBLE);
            lay_all_host.setVisibility(GONE);
            linear_seat_host_bottom_diamond.setVisibility(GONE);
        }


        if(i == 1){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.GONE);
            linear_three.setVisibility(View.GONE);
            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.GONE);
            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.GONE);
            linear_ll21.setVisibility(View.GONE);
            linear_ll22.setVisibility(View.GONE);
            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }
            tv_name_11.setText(liveUsersListName.get(0));

            if(from.equals("remote")){
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(0), texture_view_ll11);
            }else if(from.equals("local")){
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(0), texture_view_ll11);
            }else if(from.equals("delete")){
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
            }

        }else if(i == 2){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.GONE);
            linear_three.setVisibility(View.GONE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.VISIBLE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.GONE);
            linear_ll22.setVisibility(View.GONE);

            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_video_on.setVisibility(VISIBLE);
                idSwitch_12.setVisibility(VISIBLE);
            }

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_12.setText(liveUsersListName.get(1));

            if(from.equals("remote")){
                //  ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(1), texture_view_ll12);
            }else if(from.equals("local")){
                // ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(1), texture_view_ll12);
            }else if(from.equals("delete")){
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll12);
            }

        }else if(i == 3){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.GONE);
            linear_three.setVisibility(View.GONE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.VISIBLE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.GONE);
            linear_ll22.setVisibility(View.VISIBLE);


            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_video_on.setVisibility(VISIBLE);
                idSwitch_12.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(2).equals(userId)){
                img_22_camera_front.setVisibility(VISIBLE);
                img_22_video_on.setVisibility(VISIBLE);
                idSwitch_22.setVisibility(VISIBLE);
            }

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_12.setText(liveUsersListName.get(1));
            tv_name_22.setText(liveUsersListName.get(2));

            if(from.equals("remote")){
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(2), texture_view_ll22);
            }else if(from.equals("local")){
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(2), texture_view_ll22);
            }else if(from.equals("delete")){
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(2), texture_view_ll22);
            }
        }else if(i == 4){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.GONE);
            linear_three.setVisibility(View.GONE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.VISIBLE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.VISIBLE);
            linear_ll22.setVisibility(View.VISIBLE);

            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_video_on.setVisibility(VISIBLE);
                idSwitch_12.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(2).equals(userId)){
                img_22_camera_front.setVisibility(VISIBLE);
                img_22_video_on.setVisibility(VISIBLE);
                idSwitch_22.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(3).equals(userId)){
                img_21_camera_front.setVisibility(VISIBLE);
                img_21_video_on.setVisibility(VISIBLE);
                idSwitch_21.setVisibility(VISIBLE);
            }

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_12.setText(liveUsersListName.get(1));
            tv_name_22.setText(liveUsersListName.get(2));
            tv_username_21.setText(liveUsersListName.get(3));


            if(from.equals("remote")){
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(3), texture_view_ll21);
            }else if(from.equals("local")){
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(3), texture_view_ll21);
            }else if(from.equals("delete")){
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(2), texture_view_ll22);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(3), texture_view_ll21);
            }
        }else if(i == 5){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.GONE);
            linear_three.setVisibility(View.VISIBLE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.VISIBLE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.GONE);
            linear_ll22.setVisibility(View.GONE);

            linear_ll31.setVisibility(View.VISIBLE);
            linear_ll32.setVisibility(View.VISIBLE);
            linear_ll33.setVisibility(View.VISIBLE);

            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_video_on.setVisibility(VISIBLE);
                idSwitch_12.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(2).equals(userId)){
                img_31_camera_front.setVisibility(VISIBLE);
                img_31_video_on.setVisibility(VISIBLE);
                idSwitch_31.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(3).equals(userId)){
                img_32_camera_front.setVisibility(VISIBLE);
                img_32_video_on.setVisibility(VISIBLE);
                idSwitch_32.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(4).equals(userId)){
                img_33_camera_front.setVisibility(VISIBLE);
                img_33_video_on.setVisibility(VISIBLE);
                idSwitch_33.setVisibility(VISIBLE);
            }

            unBindCamera();

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_12.setText(liveUsersListName.get(1));
            tv_name_31.setText(liveUsersListName.get(2));
            tv_name_32.setText(liveUsersListName.get(3));
            tv_name_33.setText(liveUsersListName.get(4));

            if(from.equals("remote")){

                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(1), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(4), texture_view_ll33);
            }else if(from.equals("local")){
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(1), texture_view_ll12);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(4), texture_view_ll33);
            }else if(from.equals("delete")){
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(4), texture_view_ll33);

            }
        }else if(i == 6){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.VISIBLE);
            linear_three.setVisibility(View.VISIBLE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.GONE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.GONE);
            linear_ll13.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.GONE);
            linear_ll22.setVisibility(View.GONE);
            linear_ll23.setVisibility(View.VISIBLE);

            linear_ll31.setVisibility(View.VISIBLE);
            linear_ll32.setVisibility(View.VISIBLE);
            linear_ll33.setVisibility(View.VISIBLE);


            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_13_camera_front.setVisibility(VISIBLE);
                img_13_video_on.setVisibility(VISIBLE);
                idSwitch_13.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(2).equals(userId)){
                img_31_camera_front.setVisibility(VISIBLE);
                img_31_video_on.setVisibility(VISIBLE);
                idSwitch_31.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(3).equals(userId)){
                img_32_camera_front.setVisibility(VISIBLE);
                img_32_video_on.setVisibility(VISIBLE);
                idSwitch_32.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(4).equals(userId)){
                img_33_camera_front.setVisibility(VISIBLE);
                img_33_video_on.setVisibility(VISIBLE);
                idSwitch_33.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(5).equals(userId)){
                img_23_camera_front.setVisibility(VISIBLE);
                img_23_video_on.setVisibility(VISIBLE);
                idSwitch_23.setVisibility(VISIBLE);
            }

            unBindCamera();

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_13.setText(liveUsersListName.get(1));
            tv_name_31.setText(liveUsersListName.get(2));
            tv_name_32.setText(liveUsersListName.get(3));
            tv_name_33.setText(liveUsersListName.get(4));
            tv_name_23.setText(liveUsersListName.get(5));

            if(from.equals("remote")){

                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(5), texture_view_ll23);

            }else if(from.equals("local")){

                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(5), texture_view_ll23);

            }else if(from.equals("delete")){

                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(5), texture_view_ll23);


            }
        }else if(i == 7){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.VISIBLE);
            linear_three.setVisibility(View.VISIBLE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.VISIBLE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.VISIBLE);
            linear_ll13.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.GONE);
            linear_ll22.setVisibility(View.GONE);
            linear_ll23.setVisibility(View.VISIBLE);

            linear_ll31.setVisibility(View.VISIBLE);
            linear_ll32.setVisibility(View.VISIBLE);
            linear_ll33.setVisibility(View.VISIBLE);


            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_13_camera_front.setVisibility(VISIBLE);
                img_13_video_on.setVisibility(VISIBLE);
                idSwitch_13.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(2).equals(userId)){
                img_31_camera_front.setVisibility(VISIBLE);
                img_31_video_on.setVisibility(VISIBLE);
                idSwitch_31.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(3).equals(userId)){
                img_32_camera_front.setVisibility(VISIBLE);
                img_32_video_on.setVisibility(VISIBLE);
                idSwitch_32.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(4).equals(userId)){
                img_33_camera_front.setVisibility(VISIBLE);
                img_33_video_on.setVisibility(VISIBLE);
                idSwitch_33.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(5).equals(userId)){
                img_23_camera_front.setVisibility(VISIBLE);
                img_23_video_on.setVisibility(VISIBLE);
                idSwitch_23.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(6).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_video_on.setVisibility(VISIBLE);
                idSwitch_12.setVisibility(VISIBLE);
            }

            unBindCamera();

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_13.setText(liveUsersListName.get(1));
            tv_name_31.setText(liveUsersListName.get(2));
            tv_name_32.setText(liveUsersListName.get(3));
            tv_name_33.setText(liveUsersListName.get(4));
            tv_name_23.setText(liveUsersListName.get(5));
            tv_name_12.setText(liveUsersListName.get(6));

            if(from.equals("remote")){
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(6), texture_view_ll12);

            }else if(from.equals("local")){

                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(6), texture_view_ll12);


            }else if(from.equals("delete")){

                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(6), texture_view_ll12);


            }
        }else if(i == 8){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.VISIBLE);
            linear_three.setVisibility(View.VISIBLE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.VISIBLE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.VISIBLE);
            linear_ll13.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.GONE);
            linear_ll22.setVisibility(View.VISIBLE);
            linear_ll23.setVisibility(View.VISIBLE);

            linear_ll31.setVisibility(View.VISIBLE);
            linear_ll32.setVisibility(View.VISIBLE);
            linear_ll33.setVisibility(View.VISIBLE);

            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_13_camera_front.setVisibility(VISIBLE);
                img_13_video_on.setVisibility(VISIBLE);
                idSwitch_13.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(2).equals(userId)){
                img_31_camera_front.setVisibility(VISIBLE);
                img_31_video_on.setVisibility(VISIBLE);
                idSwitch_31.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(3).equals(userId)){
                img_32_camera_front.setVisibility(VISIBLE);
                img_32_video_on.setVisibility(VISIBLE);
                idSwitch_32.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(4).equals(userId)){
                img_33_camera_front.setVisibility(VISIBLE);
                img_33_video_on.setVisibility(VISIBLE);
                idSwitch_33.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(5).equals(userId)){
                img_23_camera_front.setVisibility(VISIBLE);
                img_23_video_on.setVisibility(VISIBLE);
                idSwitch_23.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(6).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_video_on.setVisibility(VISIBLE);
                idSwitch_12.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(7).equals(userId)){
                img_22_camera_front.setVisibility(VISIBLE);
                img_22_video_on.setVisibility(VISIBLE);
                idSwitch_22.setVisibility(VISIBLE);
            }

            unBindCamera();

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_13.setText(liveUsersListName.get(1));
            tv_name_31.setText(liveUsersListName.get(2));
            tv_name_32.setText(liveUsersListName.get(3));
            tv_name_33.setText(liveUsersListName.get(4));
            tv_name_23.setText(liveUsersListName.get(5));
            tv_name_12.setText(liveUsersListName.get(6));
            tv_name_22.setText(liveUsersListName.get(7));

            if(from.equals("remote")){
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(6), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(7), texture_view_ll22);

            }else if(from.equals("local")){

                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(6), texture_view_ll12);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(7), texture_view_ll22);

            }else if(from.equals("delete")){

                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(6), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(7), texture_view_ll22);

            }
        }else if(i == 9){
            linear_one.setVisibility(View.VISIBLE);
            linear_two.setVisibility(View.VISIBLE);
            linear_three.setVisibility(View.VISIBLE);

            linear_ll1_.setVisibility(View.VISIBLE);
            linear_ll2_.setVisibility(View.VISIBLE);

            linear_ll11.setVisibility(View.VISIBLE);
            linear_ll12.setVisibility(View.VISIBLE);
            linear_ll13.setVisibility(View.VISIBLE);

            linear_ll21.setVisibility(View.VISIBLE);
            linear_ll22.setVisibility(View.VISIBLE);
            linear_ll23.setVisibility(View.VISIBLE);

            linear_ll31.setVisibility(View.VISIBLE);
            linear_ll32.setVisibility(View.VISIBLE);
            linear_ll33.setVisibility(View.VISIBLE);

            if(liveUsersList.get(0).equals(userId)){
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_video_on.setVisibility(VISIBLE);
                toggle_all_host.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(1).equals(userId)){
                img_13_camera_front.setVisibility(VISIBLE);
                img_13_video_on.setVisibility(VISIBLE);
                idSwitch_13.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(2).equals(userId)){
                img_31_camera_front.setVisibility(VISIBLE);
                img_31_video_on.setVisibility(VISIBLE);
                idSwitch_31.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(3).equals(userId)){
                img_32_camera_front.setVisibility(VISIBLE);
                img_32_video_on.setVisibility(VISIBLE);
                idSwitch_32.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(4).equals(userId)){
                img_33_camera_front.setVisibility(VISIBLE);
                img_33_video_on.setVisibility(VISIBLE);
                idSwitch_33.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(5).equals(userId)){
                img_23_camera_front.setVisibility(VISIBLE);
                img_23_video_on.setVisibility(VISIBLE);
                idSwitch_23.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(6).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_video_on.setVisibility(VISIBLE);
                idSwitch_12.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(7).equals(userId)){
                img_22_camera_front.setVisibility(VISIBLE);
                img_22_video_on.setVisibility(VISIBLE);
                idSwitch_22.setVisibility(VISIBLE);
            }

            if(liveUsersList.get(8).equals(userId)){
                img_21_camera_front.setVisibility(VISIBLE);
                img_21_video_on.setVisibility(VISIBLE);
                idSwitch_21.setVisibility(VISIBLE);
            }


            unBindCamera();

            tv_name_11.setText(liveUsersListName.get(0));
            tv_name_13.setText(liveUsersListName.get(1));
            tv_name_31.setText(liveUsersListName.get(2));
            tv_name_32.setText(liveUsersListName.get(3));
            tv_name_33.setText(liveUsersListName.get(4));
            tv_name_23.setText(liveUsersListName.get(5));
            tv_name_12.setText(liveUsersListName.get(6));
            tv_name_22.setText(liveUsersListName.get(7));
            tv_username_21.setText(liveUsersListName.get(8));


            if(from.equals("remote")){
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(6), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(7), texture_view_ll22);
                ExpressManager.getInstance().setRemoteVideoView_Single(liveUsersList.get(8), texture_view_ll21);

            }else if(from.equals("local")){

                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(6), texture_view_ll12);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(7), texture_view_ll22);
                ExpressManager.getInstance().setLocalVideoView(liveUsersList.get(8), texture_view_ll21);

            }else if(from.equals("delete")){

                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(0), texture_view_ll11);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(1), texture_view_ll13);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(2), texture_view_ll31);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(3), texture_view_ll32);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(4), texture_view_ll33);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(5), texture_view_ll23);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(6), texture_view_ll12);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(7), texture_view_ll22);
                ExpressManager.getInstance().setRemoteVideoViewTest(liveUsersList.get(8), texture_view_ll21);

            }
        }

    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        int pos = 0;
        int listsize = liveUsersList.size();
        if (id == R.id.btnSend) {
            if (TextUtils.isEmpty(edtMessage.getText())) {
                App.makeToast(getString(R.string.enter_your_message));
            } else {
                sendChat();
            }
        }else if(id == R.id.lay_view){
            //likes_count = textView_likecount.getText().toString();
            if (bottomCommentsDialog != null && !bottomCommentsDialog.isShowing()) {
                // likes_count = textView_likecount.getText().toString();
                bottomCommentsDialog.show();
                bottomLikesCount.setText(textView_likecount.getText().toString()+"");
            }
        }else if(id == R.id.lay_invite){
            openLiveViewers();
        }else if(id == R.id.img_close_){
            if(from.equals("host")){
                closeConfirmDialog(getString(R.string.stop_publish_description));
            }else {
                closeConfirmDialog(getString(R.string.really_want_exit));
            }
        }else if(id == R.id.handsJoinLay){
            if(!hostId.equals(GetSet.getUserId())){
                if(liveUsersList.size() >= 9){
                    Toast.makeText(MLSActivityNew.this, getString(R.string.text_seat_filled), Toast.LENGTH_SHORT).show();
                }else {
                    sendRequestAsCohost("viewer", GetSet.getUserName(), GetSet.getUserId(), "");
                }
            }
        }else if(id == R.id.btnGift){
            Log.e(TAG,liveUsersList.get(0) +"test");
            selected_userId_forGift = liveUsersList.get(0);
            selected_userName_forGift = liveUsersListName.get(0);
            openGiftDialog("11");
        }else if(id == R.id.texture_view_ll11){
            sendLikeNew();
        }else if(id == R.id.texture_view_single){
           */
/*if(!GetSet.getUserId().equals(hostId)){
                sendLikeNew();
            }*//*

            sendLikeNew();
        }else if(id == R.id.texture_view_ll12){

            if(liveUsersList.size() <= 4){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }

            selected_userId_forGift = liveUsersList.get(pos);
            selected_userName_forGift = liveUsersListName.get(pos);
            openGiftDialog("12");

        }else if(id == R.id.texture_view_ll13){
            selected_userId_forGift = liveUsersList.get(1);
            selected_userName_forGift = liveUsersListName.get(1);
            openGiftDialog("13");
        }else if(id == R.id.texture_view_ll21){
            if(liveUsersList.size() <= 4){
                pos = 3;
            }else if(liveUsersList.size() > 4){
                pos = 8;
            }
            selected_userId_forGift = liveUsersList.get(pos);
            selected_userName_forGift = liveUsersListName.get(pos);
            openGiftDialog("21");
        }else if(id == R.id.texture_view_ll22){
            if(liveUsersList.size() <= 4){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            selected_userId_forGift = liveUsersList.get(pos);
            selected_userName_forGift = liveUsersListName.get(pos);

            openGiftDialog("22");
        }else if(id == R.id.texture_view_ll23){
            selected_userId_forGift = liveUsersList.get(5);
            selected_userName_forGift = liveUsersListName.get(5);
            openGiftDialog("23");
        }else if(id == R.id.texture_view_ll31){
            selected_userId_forGift = liveUsersList.get(2);
            selected_userName_forGift = liveUsersListName.get(2);
            openGiftDialog("31");
        }else if(id == R.id.texture_view_ll32){
            selected_userId_forGift = liveUsersList.get(3);
            selected_userName_forGift = liveUsersListName.get(3);
            openGiftDialog("32");
        }else if(id == R.id.texture_view_ll33){
            selected_userId_forGift = liveUsersList.get(4);
            selected_userName_forGift = liveUsersListName.get(4);
            openGiftDialog("33");
        }else if(id == R.id.img_11_mic_on){
            if(hostId.equals(userId)){
                img_11_mic_on.setVisibility(GONE);
                img_11_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", userId);
            }else {
                Toast.makeText(context, getString(R.string.text_host_mute), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_mic_off){
            if(hostId.equals(userId)){
                img_11_mic_on.setVisibility(VISIBLE);
                img_11_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute",userId);
            }else {
                Toast.makeText(context, getString(R.string.text_host_unmute), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_video_on){
            if(hostId.equals(userId)){
                img_11_video_on.setVisibility(GONE);
                img_11_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_video_off){
            if(hostId.equals(userId)){
                img_11_video_on.setVisibility(VISIBLE);
                img_11_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_camera_front){
            if(hostId.equals(userId)){
                unBindCamera();
                img_11_camera_front.setVisibility(GONE);
                img_11_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_camera_back){
            if(hostId.equals(userId)){
                unBindCamera();
                img_11_camera_front.setVisibility(VISIBLE);
                img_11_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }
        //new thing
        else if(id == R.id.img_11_mic_on_single){
            if(hostId.equals(userId)){
                img_11_mic_on_single.setVisibility(GONE);
                img_11_mic_off_single.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", userId);
            }else {
                Toast.makeText(context, getString(R.string.text_host_mute), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_mic_off_single){
            if(hostId.equals(userId)){
                img_11_mic_on_single.setVisibility(VISIBLE);
                img_11_mic_off_single.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", userId);
            }else {
                Toast.makeText(context, getString(R.string.text_host_unmute), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_video_on_single){
            if(hostId.equals(userId)){
                img_11_video_on_single.setVisibility(GONE);
                img_11_video_off_single.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_video_off_single){
            if(hostId.equals(userId)){
                img_11_video_on_single.setVisibility(VISIBLE);
                img_11_video_off_single.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_camera_front_single){
            if(hostId.equals(userId)){
                unBindCamera();
                img_11_camera_front_single.setVisibility(GONE);
                img_11_camera_back_single.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_camera_back_single){
            if(hostId.equals(userId)){
                unBindCamera();
                img_11_camera_front_single.setVisibility(VISIBLE);
                img_11_camera_back_single.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }

        else if(id == R.id.img_11_mic_on_only_host){
            if(hostId.equals(userId)){
                img_11_mic_on_only_host.setVisibility(GONE);
                img_11_mic_off_only_host.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMic("mic","mute");
            }else {
                Toast.makeText(context, getString(R.string.text_host_mute), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_mic_off_only_host){
            if(hostId.equals(userId)){
                img_11_mic_on_only_host.setVisibility(VISIBLE);
                img_11_mic_off_only_host.setVisibility(GONE);
                hostMicFunction(false);
                sendMic("mic","unmute");
            }else {
                Toast.makeText(context, getString(R.string.text_host_unmute), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_video_on_only_host){
            if(hostId.equals(userId)){
                img_11_video_on_only_host.setVisibility(GONE);
                img_11_video_off_only_host.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_video_off_only_host){
            if(hostId.equals(userId)){
                img_11_video_on_only_host.setVisibility(VISIBLE);
                img_11_video_off_only_host.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_camera_front_only_host){
            if(hostId.equals(userId)){
                unBindCamera();
                img_11_camera_front_only_host.setVisibility(GONE);
                img_11_camera_back_only_host.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_11_camera_back_only_host){
            if(hostId.equals(userId)){
                unBindCamera();
                img_11_camera_front_only_host.setVisibility(VISIBLE);
                img_11_camera_back_only_host.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }
        else if(id == R.id.img_12_mic_on){
            if(liveUsersList.size() <= 5){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }
            if(liveUsersList.get(pos).equals(GetSet.getUserId())){
                img_12_mic_on.setVisibility(GONE);
                img_12_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(pos));
            }else if(GetSet.getUserId().equals(hostId)){
                img_12_mic_on.setVisibility(GONE);
                img_12_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(pos));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_12_mic_off){
            if(liveUsersList.size() <= 5){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }
            if(GetSet.getUserId().equals(liveUsersList.get(pos)) || GetSet.getUserId().equals(hostId)){
                img_12_mic_on.setVisibility(VISIBLE);
                img_12_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(pos));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_12_video_on){
            if(liveUsersList.size() <= 5){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_12_video_on.setVisibility(GONE);
                img_12_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_12_video_off){
            if(liveUsersList.size() <= 5){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_12_video_on.setVisibility(VISIBLE);
                img_12_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_12_camera_front){
            if(liveUsersList.size() <= 5){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_12_camera_front.setVisibility(GONE);
                img_12_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_12_camera_back){
            if(liveUsersList.size() <= 5){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_12_camera_front.setVisibility(VISIBLE);
                img_12_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_22_mic_on){
            if(liveUsersList.size() <= 5){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            if(liveUsersList.get(pos).equals(GetSet.getUserId()) || GetSet.getUserId().equals(hostId)){
                img_22_mic_on.setVisibility(GONE);
                img_22_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(pos));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_22_mic_off){
            if(liveUsersList.size() <= 5){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            if(GetSet.getUserId().equals(liveUsersList.get(pos)) || GetSet.getUserId().equals(hostId)){
                img_22_mic_on.setVisibility(VISIBLE);
                img_22_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(pos));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_22_video_on){
            if(liveUsersList.size() <= 5){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_22_video_on.setVisibility(GONE);
                img_22_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_22_video_off){
            if(liveUsersList.size() <= 5){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_22_video_on.setVisibility(VISIBLE);
                img_22_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_22_camera_front){
            if(liveUsersList.size() <= 5){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_22_camera_front.setVisibility(GONE);
                img_22_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_22_camera_back){
            if(liveUsersList.size() <= 5){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_22_camera_front.setVisibility(VISIBLE);
                img_22_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_21_mic_on){
            if(liveUsersList.size() <= 5){
                pos = 3;
            }else if(liveUsersList.size() > 5){
                pos = 8;
            }
            if(liveUsersList.get(pos).equals(GetSet.getUserId()) || GetSet.getUserId().equals(hostId)){
                img_21_mic_on.setVisibility(GONE);
                img_21_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(pos));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_21_mic_off){
            if(liveUsersList.size() <= 5){
                pos = 3;
            }else if(liveUsersList.size() > 5){
                pos = 8;
            }
            if(GetSet.getUserId().equals(liveUsersList.get(pos)) || GetSet.getUserId().equals(hostId)){
                img_21_mic_on.setVisibility(VISIBLE);
                img_21_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(pos));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_21_video_on){
            if(liveUsersList.size() <= 5){
                pos = 3;
            }else if(liveUsersList.size() > 5){
                pos = 8;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_21_video_on.setVisibility(GONE);
                img_21_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_21_video_off){
            if(liveUsersList.size() <= 5){
                pos = 3;
            }else if(liveUsersList.size() > 5){
                pos = 8;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_21_video_on.setVisibility(VISIBLE);
                img_21_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_21_camera_front){
            if(liveUsersList.size() <= 5){
                pos = 3;
            }else if(liveUsersList.size() > 5){
                pos = 8;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_21_camera_front.setVisibility(GONE);
                img_21_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_21_camera_back){
            if(liveUsersList.size() <= 5){
                pos = 3;
            }else if(liveUsersList.size() > 5){
                pos = 8;
            }
            if(liveUsersList.get(pos).equals(userId)){
                img_21_camera_front.setVisibility(VISIBLE);
                img_21_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }
        else if(id == R.id.img_31_mic_on){
            if(liveUsersList.size() > 4){
                pos = 2;
            }
            if(liveUsersList.get(2).equals(GetSet.getUserId()) || GetSet.getUserId().equals(hostId)){
                img_31_mic_on.setVisibility(GONE);
                img_31_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(2));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_31_mic_off){
            if(GetSet.getUserId().equals(liveUsersList.get(2)) || GetSet.getUserId().equals(hostId)){
                img_31_mic_on.setVisibility(VISIBLE);
                img_31_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(2));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_31_video_on){
            if(liveUsersList.get(2).equals(userId)){
                img_31_video_on.setVisibility(GONE);
                img_31_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_31_video_off){
            if(liveUsersList.get(2).equals(userId)){
                img_31_video_on.setVisibility(VISIBLE);
                img_31_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_31_camera_front){
            if(liveUsersList.get(2).equals(userId)){
                img_31_camera_front.setVisibility(GONE);
                img_31_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_31_camera_back){
            if(liveUsersList.get(2).equals(userId)){
                img_31_camera_front.setVisibility(VISIBLE);
                img_31_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }

        else if(id == R.id.img_32_mic_on){
            if(liveUsersList.get(3).equals(GetSet.getUserId()) || GetSet.getUserId().equals(hostId)){
                img_32_mic_on.setVisibility(GONE);
                img_32_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(3));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_32_mic_off){
            if(GetSet.getUserId().equals(liveUsersList.get(3)) || GetSet.getUserId().equals(hostId)){
                img_32_mic_on.setVisibility(VISIBLE);
                img_32_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(3));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_32_video_on){
            if(liveUsersList.get(3).equals(userId)){
                img_32_video_on.setVisibility(GONE);
                img_32_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_32_video_off){
            if(liveUsersList.get(3).equals(userId)){
                img_32_video_on.setVisibility(VISIBLE);
                img_32_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_32_camera_front){
            if(liveUsersList.get(3).equals(userId)){
                img_32_camera_front.setVisibility(GONE);
                img_32_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_32_camera_back){
            if(liveUsersList.get(3).equals(userId)){
                img_32_camera_front.setVisibility(VISIBLE);
                img_32_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        } else if(id == R.id.img_33_mic_on){
            if(liveUsersList.get(4).equals(GetSet.getUserId()) || GetSet.getUserId().equals(hostId)){
                img_33_mic_on.setVisibility(GONE);
                img_33_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(4));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_33_mic_off){
            if(GetSet.getUserId().equals(liveUsersList.get(4)) || GetSet.getUserId().equals(hostId)){
                img_33_mic_on.setVisibility(VISIBLE);
                img_33_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(4));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_33_video_on){
            if(liveUsersList.get(4).equals(userId)){
                img_33_video_on.setVisibility(GONE);
                img_33_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_33_video_off){
            if(liveUsersList.get(4).equals(userId)){
                img_33_video_on.setVisibility(VISIBLE);
                img_33_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_33_camera_front){
            if(liveUsersList.get(4).equals(userId)){
                img_33_camera_front.setVisibility(GONE);
                img_33_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_33_camera_back){
            if(liveUsersList.get(4).equals(userId)){
                img_33_camera_front.setVisibility(VISIBLE);
                img_33_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }

        else if(id == R.id.img_13_mic_on){
            if(liveUsersList.size() > 5){
                pos = 1;
            }
            if(liveUsersList.get(1).equals(GetSet.getUserId())|| GetSet.getUserId().equals(hostId)){
                img_13_mic_on.setVisibility(GONE);
                img_13_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(1));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_13_mic_off){

            if(GetSet.getUserId().equals(liveUsersList.get(1))|| GetSet.getUserId().equals(hostId)){
                img_13_mic_on.setVisibility(VISIBLE);
                img_13_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(1));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_13_video_on){

            if(liveUsersList.get(1).equals(userId)){
                img_13_video_on.setVisibility(GONE);
                img_13_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_13_video_off){

            if(liveUsersList.get(1).equals(userId)){
                img_13_video_on.setVisibility(VISIBLE);
                img_13_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_13_camera_front){

            if(liveUsersList.get(1).equals(userId)){
                img_13_camera_front.setVisibility(GONE);
                img_13_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_13_camera_back){

            if(liveUsersList.get(1).equals(userId)){
                img_13_camera_front.setVisibility(VISIBLE);
                img_13_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }


        else if(id == R.id.img_23_mic_on){
            if(liveUsersList.get(5).equals(GetSet.getUserId())|| GetSet.getUserId().equals(hostId)){
                img_23_mic_on.setVisibility(GONE);
                img_23_mic_off.setVisibility(VISIBLE);
                hostMicFunction(true);
                sendMicUPdate("mic","mute", liveUsersList.get(5));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_23_mic_off){

            if(GetSet.getUserId().equals(liveUsersList.get(5))|| GetSet.getUserId().equals(hostId)){
                img_23_mic_on.setVisibility(VISIBLE);
                img_23_mic_off.setVisibility(GONE);
                hostMicFunction(false);
                sendMicUPdate("mic","unmute", liveUsersList.get(5));
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_23_video_on){

            if(liveUsersList.get(5).equals(userId)){
                img_23_video_on.setVisibility(GONE);
                img_23_video_off.setVisibility(VISIBLE);
                hostTurnCameraFuntion(false);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_23_video_off){

            if(liveUsersList.get(5).equals(userId)){
                img_23_video_on.setVisibility(VISIBLE);
                img_23_video_off.setVisibility(GONE);
                hostTurnCameraFuntion(true);
                sendMic("camera","on");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_23_camera_front){

            if(liveUsersList.get(5).equals(userId)){
                img_23_camera_front.setVisibility(GONE);
                img_23_camera_back.setVisibility(VISIBLE);
                hostSwitchCameraFuntion(false);
                sendMic("cameratype","front");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }else if(id == R.id.img_23_camera_back){

            if(liveUsersList.get(5).equals(userId)){
                img_23_camera_front.setVisibility(VISIBLE);
                img_23_camera_back.setVisibility(GONE);
                hostSwitchCameraFuntion(true);
                sendMic("cameratype","back");
            }else {
                Toast.makeText(context, getString(R.string.text_permission), Toast.LENGTH_SHORT).show();
            }
        }

        else if(id == R.id.lay_one){
            openFreindsProfileDialog(hostId);
        }else if(id == R.id.lay_21){
            if(liveUsersList.size() <= 5){
                pos = 3;
            }else if(liveUsersList.size() > 5){
                pos = 8;
            }
            openFreindsProfileDialog(liveUsersList.get(pos));
        }else if(id == R.id.lay_12){
            if(liveUsersList.size() <= 5){
                pos = 1;
            }else if(liveUsersList.size() > 5){
                pos = 6;
            }
            openFreindsProfileDialog(liveUsersList.get(pos));
        }else if(id == R.id.lay_22){
            if(liveUsersList.size() <= 5){
                pos = 2;
            }else if(liveUsersList.size() > 5){
                pos = 7;
            }
            openFreindsProfileDialog(liveUsersList.get(pos));
        }else if(id == R.id.lay_13){
            openFreindsProfileDialog(liveUsersList.get(1));
        }else if(id == R.id.lay_23){
            openFreindsProfileDialog(liveUsersList.get(5));
        }else if(id == R.id.lay_31){
            openFreindsProfileDialog(liveUsersList.get(2));
        }else if(id == R.id.lay_32){
            openFreindsProfileDialog(liveUsersList.get(3));
        }else if(id == R.id.lay_33){
            openFreindsProfileDialog(liveUsersList.get(4));
        }
    }

    private void sendMicUPdate(String from, String type, String USER_ID) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_MIC_UPDATE);
            jsonObject.put(StreamConstants.TAG_MIC_TYPE, type);
            jsonObject.put(Constants.TAG_USER_ID, USER_ID);
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);

            if (mSocket.connected()) {
                Log.e(TAG, "sendMic: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            Log.e(TAG, "sendMic: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void sendMic(String from, String type) {
        JSONObject jsonObject = new JSONObject();
        try {
            if(from.equals("mic")){//mute/unmute
                jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_MIC_UPDATE);
                jsonObject.put(StreamConstants.TAG_MIC_TYPE, type);
            }else if(from.equals("camera")){ //on/off
                jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_CAMERA);
                jsonObject.put(StreamConstants.TAG_CAMERA_TYPE, type);
            }else if(from.equals("cameratype")){ //front/back
                jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_CAMERA_UPDATE);
                jsonObject.put(StreamConstants.TAG_CAMERA_TYPE, type);
            }

            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);

            if (mSocket.connected()) {
                Log.e(TAG, "sendMic: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            Log.e(TAG, "sendMic: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void hostMicFunction(boolean b){
        ZegoExpressEngine.getEngine().muteMicrophone(b);
    }

    public void hostTurnCameraFuntion(boolean b){
        ZegoExpressEngine.getEngine().enableCamera(b);
    }

    public void hostSwitchCameraFuntion(boolean b){
        ZegoExpressEngine.getEngine().useFrontCamera(b);
    }

    private void sendLikeNew() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_LIKE);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(StreamConstants.TAG_LIKE_COLOR, userLikeColor);
            jsonObject.put("host_id",hostId);
            jsonObject.put("host_name",publisherName);
            jsonObject.put("like_to",hostId);
            jsonObject.put("user_type",user_type);
            heartLay.addHeart(Color.parseColor(userLikeColor));
            if (mSocket.connected()) {
                Log.e(TAG,"SHANKARI send like" +  new Gson().toJson(jsonObject));
                mSocket.emit(StreamConstants.TAG_SENDLIKE, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    private void sendLike() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_LIKED);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(StreamConstants.TAG_LIKE_COLOR, userLikeColor);
            jsonObject.put("total_like_count",total_like_count+"");
            heartLay.addHeart(Color.parseColor(userLikeColor));
            if (mSocket.connected()) {
                Log.e(TAG,"SHANKARI SENDLIKE" + new Gson().toJson(jsonObject));
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        closeConfirmDialog(getString( R.string.really_want_exit));
    }

 */
/*   @Override
    public void onNetworkChanged(boolean isConnected) {

    }*//*


    private void closeConfirmDialog(String message) {
        //Log.e(TAG,"final from : " + from);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage(message);
        builder.setPositiveButton(getString( R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if(from.equals("host")){
                    stopStream();
                }else if(from.equals("cohost")) {
                    liveUsersList.clear();
                    liveUsersListName.clear();
                    gemsUpdatearray.clear();
                    unSubscribeStream();
                    ExpressManager.getInstance().leaveRoom();
                    dialog.cancel();
                    setResult(resultCode);
                    finish();
                }else{
                    liveUsersList.clear();
                    liveUsersListName.clear();
                    gemsUpdatearray.clear();
                    unSubscribeStream();
                    ExpressManager.getInstance().leaveRoom();
                    dialog.cancel();
                    setResult(resultCode);
                    finish();
                }
            }
        });
        builder.setNegativeButton(getString( R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont( R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }

    public void stopStream() {
        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put("TaskId", task_id+ "");
        map.put(StreamConstants.TAG_NAME,streamName);

        Call<Map<String, String>> call3 = apiInterface.stopStream(GetSet.getToken(),map);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                try{if (mediaPlayer != null) {
                    mediaPlayer.stop();
                    mediaPlayer.reset();
                    mediaPlayer.release();
                    mediaPlayer = null;
                }}catch (IllegalArgumentException | SecurityException | IllegalStateException e) {
                }
                liveUsersList.clear();
                livestopstream();
                liveUsersListName.clear();
                gemsUpdatearray.clear();
                Toast.makeText(context, getString(R.string.host_stream_end_description), Toast.LENGTH_SHORT).show();
                ExpressManager.getInstance().leaveRoom();
                setResult(resultCode);
                finish();
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                liveUsersList.clear();
                Toast.makeText(context, getString(R.string.host_stream_end_description), Toast.LENGTH_SHORT).show();
                ExpressManager.getInstance().leaveRoom();
                setResult(resultCode);
                finish();
            }
        });
    }

    private void livestopstream() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, "livestopstream");
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put("host_id",hostId);
            if (mSocket.connected()) {
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sendChat() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put("host_id",hostId);
            jsonObject.put(Constants.TAG_MESSAGE, "" + edtMessage.getText());
            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            map.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
            map.put(StreamConstants.TAG_STREAM_NAME, streamName);
            map.put(Constants.TAG_MESSAGE, "" + edtMessage.getText());
            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
            addComment(map);
            edtMessage.getText().clear();
            if (mSocket.connected()) {
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onSingleTapConfirmed(@NonNull MotionEvent motionEvent) {
        return false;
    }

    @Override
    public boolean onDoubleTap(@NonNull MotionEvent motionEvent) {
        return false;
    }

    @Override
    public boolean onDoubleTapEvent(@NonNull MotionEvent motionEvent) {
        return false;
    }

    @Override
    public boolean onDown(@NonNull MotionEvent motionEvent) {
        return false;
    }

    @Override
    public void onShowPress(@NonNull MotionEvent motionEvent) {

    }

    @Override
    public boolean onSingleTapUp(@NonNull MotionEvent motionEvent) {
        return false;
    }

    @Override
    public boolean onScroll(@NonNull MotionEvent motionEvent, @NonNull MotionEvent motionEvent1, float v, float v1) {
        return false;
    }

    @Override
    public void onLongPress(@NonNull MotionEvent motionEvent) {

    }

    @Override
    public boolean onFling(@NonNull MotionEvent motionEvent, @NonNull MotionEvent motionEvent1, float v, float v1) {
        return false;
    }



    public void unBindCamera() {
        ProcessCameraProvider cameraProvider = null;
        try {
            cameraProvider = cameraProviderFuture.get();// Must unbind the use-cases before rebinding them
            cameraProvider.unbindAll();
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void bindCameraUseCases() {

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                bindPreview(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
                // No errors need to be handled for this Future.
                // This should never be reached.
            }
        }, ContextCompat.getMainExecutor(this));
    }

    void bindPreview(@NonNull ProcessCameraProvider cameraProvider) {
        Preview preview = new Preview.Builder()
                .build();

        int lensfac = 0;
        if(lensFacing == Camera.CameraInfo.CAMERA_FACING_FRONT){
            lensfac = CameraSelector.LENS_FACING_FRONT;             //for front camera
        } else{
            lensfac = CameraSelector.LENS_FACING_BACK;             //for back camera
        }

        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(lensfac)
                .build();

        // preview.setSurfaceProvider(previewView.createSurfaceProvider());

        cameraProvider.bindToLifecycle((LifecycleOwner) context, cameraSelector, preview);
    }

    private int clickCount = 1, new_count = 0;;
    int old_count = 0;
    private Runnable removeLayoutRunnable;
    private void initView() {

        mainLay = (RelativeLayout) findViewById(R.id.mainLay);
        linear_one = findViewById(R.id.linear_one);
        linear_two = findViewById(R.id.linear_two);
        lay_relative_multiple = findViewById(R.id.lay_relative_multiple);
        lay_relative_single = findViewById(R.id.lay_relative_single);
        linear_three = findViewById(R.id.linear_three);
        texture_view_single = findViewById(R.id.texture_view_single);
        linear_ll1_ = findViewById(R.id.linear_ll1_);
        linear_ll2_ = findViewById(R.id.linear_ll2_);
        linear_ll11 = findViewById(R.id.linear_ll11);
        linear_ll12 = findViewById(R.id.linear_ll12);
        linear_ll13 = findViewById(R.id.linear_ll13);
        linear_ll21 = findViewById(R.id.linear_ll21);
        linear_ll22 = findViewById(R.id.linear_ll22);
        linear_ll23 = findViewById(R.id.linear_ll23);
        linear_ll31 = findViewById(R.id.linear_ll31);
        linear_ll32 = findViewById(R.id.linear_ll32);
        linear_ll33 = findViewById(R.id.linear_ll33);
        lay_invite = findViewById(R.id.lay_invite);
        progressBar = findViewById(R.id.progressBar);
        lay_view = findViewById(R.id.lay_view);
        svgaImageView = findViewById(R.id.svgaImage);
        webView = findViewById(R.id.webView);
        textView_likecount = findViewById(R.id.textView_likecount);
        lay_only_host = findViewById(R.id. lay_only_host);
        lottieCountDown = findViewById(R.id.lottieCountDown);
        lay_all_host = findViewById(R.id. lay_all_host);
        lay_host_ = findViewById(R.id.lay_host_);
        linear_seat_host_bottom_diamond_host = findViewById(R.id.linear_seat_host_bottom_diamond_host);
        linear_seat_host_bottom_diamond = findViewById(R.id.linear_seat_host_bottom_diamond);

        texture_view_ll11 = findViewById(R.id.texture_view_ll11);
        texture_view_ll12 = findViewById(R.id.texture_view_ll12);
        texture_view_ll13 = findViewById(R.id.texture_view_ll13);
        texture_view_ll21 = findViewById(R.id.texture_view_ll21);
        texture_view_ll22 = findViewById(R.id.texture_view_ll22);
        texture_view_ll23 = findViewById(R.id.texture_view_ll23);
        texture_view_ll31 = findViewById(R.id.texture_view_ll31);
        texture_view_ll32 = findViewById(R.id.texture_view_ll32);
        texture_view_ll33 = findViewById(R.id.texture_view_ll33);
        idSwitch_11_single = findViewById(R.id.idSwitch_host_single);
        toggle_all_host = findViewById(R.id.toggle_all_host);

        idSwitch_12 = findViewById(R.id.idSwitch_12);
        idSwitch_13 = findViewById(R.id.idSwitch_13);
        idSwitch_21 = findViewById(R.id.idSwitch_21);
        idSwitch_22 = findViewById(R.id.idSwitch_22);
        idSwitch_23 = findViewById(R.id.idSwitch_23);
        idSwitch_31 = findViewById(R.id.idSwitch_31);
        idSwitch_32 = findViewById(R.id.idSwitch_32);
        idSwitch_33 = findViewById(R.id.idSwitch_33);

        rv_comments = (RecyclerView) findViewById(R.id.rv_comments);
        rvViewers = (RecyclerView) findViewById(R.id.rv_viewers);
        userProfileImage = findViewById(R.id.userProfileImage);
        userProfileImageNew = findViewById(R.id.userProfileImageNew);
        txtView_Heading = findViewById(R.id.txtView_Heading);
        txtView_Heading_new = findViewById(R.id.txtView_Heading_new);

        edtMessage = (EditText) findViewById(R.id.edtMessage);
        btnSend = (ImageView) findViewById(R.id.btnSend);
        btnGift = (ImageView) findViewById(R.id.btnGift);
        handsJoinLay = (LinearLayout) findViewById(R.id.handsJoinLay);
        img_close_ = (ImageView) findViewById(R.id.img_close_);
        layout_linear_main = (RelativeLayout) findViewById(R.id.layout_linear_main);
        txtViewCountTwo = (TextView) findViewById(R.id.txtViewCountTwo);
        heartLay = findViewById( R.id.heartLay);
        img_animation_gif = findViewById(R.id.img_animation_gif);
        tv_lottie_count = findViewById(R.id.tv_lottie_count);
        relative_lottie_view = findViewById(R.id.relative_lottie_view);

        img_11_mic_on_only_host = (ImageView) findViewById(R.id.img_11_mic_on_only_host);
        img_11_mic_off_only_host = (ImageView) findViewById(R.id.img_11_mic_off_only_host);
        img_11_video_off_only_host = (ImageView) findViewById(R.id.img_11_video_off_only_host);
        img_11_video_on_only_host = (ImageView) findViewById(R.id.img_11_video_on_only_host);
        img_11_camera_front_only_host = (ImageView) findViewById(R.id.img_11_camera_front_only_host);
        img_11_camera_back_only_host = (ImageView) findViewById(R.id.img_11_camera_back_only_host);


        tv_name_11 = (TextView) findViewById(R.id.tv_name_11);
        tv_diamond_11 = (TextView) findViewById(R.id.tv_diamond_11);
        tv_diamond_11_host = (TextView) findViewById(R.id.tv_diamond_11_host);
        tv_name_12 = (TextView) findViewById(R.id.tv_name_12);
        tv_diamond_12 = (TextView) findViewById(R.id.tv_diamond_12);
        tv_name_13 = (TextView) findViewById(R.id.tv_name_13);
        tv_diamond_13 = (TextView) findViewById(R.id.tv_diamond_13);
        tv_username_21 = (TextView) findViewById(R.id.tv_username_21);
        tv_diamond_21 = (TextView) findViewById(R.id.tv_diamond_21);
        tv_name_22 = (TextView) findViewById(R.id.tv_name_22);
        tv_diamond_22 = (TextView) findViewById(R.id.tv_diamond_22);
        tv_name_23 = (TextView) findViewById(R.id.tv_name_23);
        tv_diamond_23 = (TextView) findViewById(R.id.tv_diamond_23);
        tv_name_31 = (TextView) findViewById(R.id.tv_name_31);
        tv_diamond_31 = (TextView) findViewById(R.id.tv_diamond_31);
        tv_name_32 = (TextView) findViewById(R.id.tv_name_32);
        tv_diamond_32 = (TextView) findViewById(R.id.tv_diamond_32);
        tv_name_33 = (TextView) findViewById(R.id.tv_name_33);
        tv_diamond_33 = (TextView) findViewById(R.id.tv_diamond_33);

        img_11_mic_on = (ImageView) findViewById(R.id.img_11_mic_on);
        img_11_mic_off = (ImageView) findViewById(R.id.img_11_mic_off);
        img_11_video_on = (ImageView) findViewById(R.id.img_11_video_on);
        img_11_video_off = (ImageView) findViewById(R.id.img_11_video_off);
        img_11_camera_front = (ImageView) findViewById(R.id.img_11_camera_front);
        img_11_camera_back = (ImageView) findViewById(R.id.img_11_camera_back);

        img_12_mic_on = (ImageView) findViewById(R.id.img_12_mic_on);
        img_12_mic_off = (ImageView) findViewById(R.id.img_12_mic_off);
        img_12_video_on = (ImageView) findViewById(R.id.img_12_video_on);
        img_12_video_off = (ImageView) findViewById(R.id.img_12_video_off);
        img_12_camera_front = (ImageView) findViewById(R.id.img_12_camera_front);
        img_12_camera_back = (ImageView) findViewById(R.id.img_12_camera_back);

        img_13_mic_on = (ImageView) findViewById(R.id.img_13_mic_on);
        img_13_mic_off = (ImageView) findViewById(R.id.img_13_mic_off);
        img_13_video_on = (ImageView) findViewById(R.id.img_13_video_on);
        img_13_video_off = (ImageView) findViewById(R.id.img_13_video_off);
        img_13_camera_front = (ImageView) findViewById(R.id.img_13_camera_front);
        img_13_camera_back = (ImageView) findViewById(R.id.img_13_camera_back);

        img_21_mic_on = (ImageView) findViewById(R.id.img_21_mic_on);
        img_21_mic_off = (ImageView) findViewById(R.id.img_21_mic_off);
        img_21_video_on = (ImageView) findViewById(R.id.img_21_video_on);
        img_21_video_off = (ImageView) findViewById(R.id.img_21_video_off);
        img_21_camera_front = (ImageView) findViewById(R.id.img_21_camera_front);
        img_21_camera_back = (ImageView) findViewById(R.id.img_21_camera_back);

        img_22_mic_on = (ImageView) findViewById(R.id.img_22_mic_on);
        img_22_mic_off = (ImageView) findViewById(R.id.img_22_mic_off);
        img_22_video_on = (ImageView) findViewById(R.id.img_22_video_on);
        img_22_video_off = (ImageView) findViewById(R.id.img_22_video_off);
        img_22_camera_front = (ImageView) findViewById(R.id.img_22_camera_front);
        img_22_camera_back = (ImageView) findViewById(R.id.img_22_camera_back);

        img_23_mic_on = (ImageView) findViewById(R.id.img_23_mic_on);
        img_23_mic_off = (ImageView) findViewById(R.id.img_23_mic_off);
        img_23_video_on = (ImageView) findViewById(R.id.img_23_video_on);
        img_23_video_off = (ImageView) findViewById(R.id.img_23_video_off);
        img_23_camera_front = (ImageView) findViewById(R.id.img_23_camera_front);
        img_23_camera_back = (ImageView) findViewById(R.id.img_23_camera_back);

        img_31_mic_on = (ImageView) findViewById(R.id.img_31_mic_on);
        img_31_mic_off = (ImageView) findViewById(R.id.img_31_mic_off);
        img_31_video_on = (ImageView) findViewById(R.id.img_31_video_on);
        img_31_video_off = (ImageView) findViewById(R.id.img_31_video_off);
        img_31_camera_front = (ImageView) findViewById(R.id.img_31_camera_front);
        img_31_camera_back = (ImageView) findViewById(R.id.img_31_camera_back);

        img_32_mic_on = (ImageView) findViewById(R.id.img_32_mic_on);
        img_32_mic_off = (ImageView) findViewById(R.id.img_32_mic_off);
        img_32_video_on = (ImageView) findViewById(R.id.img_32_video_on);
        img_32_video_off = (ImageView) findViewById(R.id.img_32_video_off);
        img_32_camera_front = (ImageView) findViewById(R.id.img_32_camera_front);
        img_32_camera_back = (ImageView) findViewById(R.id.img_32_camera_back);

        img_33_mic_on = (ImageView) findViewById(R.id.img_33_mic_on);
        img_33_mic_off = (ImageView) findViewById(R.id.img_33_mic_off);
        img_33_video_on = (ImageView) findViewById(R.id.img_33_video_on);
        img_33_video_off = (ImageView) findViewById(R.id.img_33_video_off);
        img_33_camera_front = (ImageView) findViewById(R.id.img_33_camera_front);
        img_33_camera_back = (ImageView) findViewById(R.id.img_33_camera_back);


        lay_one = (LinearLayout) findViewById(R.id.lay_one);
        lay_21 = (LinearLayout) findViewById(R.id.lay_21);
        lay_12 = (LinearLayout) findViewById(R.id.lay_12);
        lay_22 = (LinearLayout) findViewById(R.id.lay_22);
        lay_13 = (LinearLayout) findViewById(R.id.lay_13);
        lay_23 = (LinearLayout) findViewById(R.id.lay_23);
        lay_31 = (LinearLayout) findViewById(R.id.lay_31);
        lay_32 = (LinearLayout) findViewById(R.id.lay_32);
        lay_33 = (LinearLayout) findViewById(R.id.lay_33);

        img_11_mic_on_single = (ImageView) findViewById(R.id.img_11_mic_on_single);
        img_11_mic_off_single = (ImageView) findViewById(R.id.img_11_mic_off_single);
        img_11_video_on_single = (ImageView) findViewById(R.id.img_11_video_on_single);
        img_11_video_off_single = (ImageView) findViewById(R.id.img_11_video_off_single);
        img_11_camera_front_single = (ImageView) findViewById(R.id.img_11_camera_front_single);
        img_11_camera_back_single = (ImageView) findViewById(R.id.img_11_camera_back_single);
        tv_diamond_11_single = (TextView) findViewById(R.id.tv_diamond_11_single);
        heartLay_single = (HeartLayout) findViewById(R.id.heartLay_single);
        tv_diamond = (TextView) findViewById(R.id.tv_diamond);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
            webView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        webView.getSettings().setJavaScriptEnabled(true);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webView.clearCache(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setSupportZoom(false);
        webView.setBackgroundColor(Color.TRANSPARENT);

        relative_lottie_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

             */
/*   clickCount++;
                new_count = clickCount;
                touch_count++;
                tv_lottie_count.setText(clickCount+"");
                Log.e(TAG,"relative_lottie_view" + touch_count);
           //     sendGift(finalGiftPosition);
                handler.removeCallbacks(removeLayoutRunnable);
                startTimer();*//*


                clickCount++;
                new_count = clickCount;
                touch_count ++;
                tv_lottie_count.setText(clickCount+"");
                handler.removeCallbacks(removeLayoutRunnable);
                startTimer();
            }
        });

        img_11_mic_on_single.setOnClickListener(this);
        img_11_mic_off_single.setOnClickListener(this);
        img_11_video_on_single.setOnClickListener(this);
        img_11_video_off_single.setOnClickListener(this);
        img_11_camera_front_single.setOnClickListener(this);
        img_11_camera_back_single.setOnClickListener(this);
        texture_view_single.setOnClickListener(this);

        img_11_mic_on_only_host.setOnClickListener(this);
        img_11_mic_off_only_host.setOnClickListener(this);
        img_11_video_off_only_host.setOnClickListener(this);
        img_11_video_on_only_host.setOnClickListener(this);
        img_11_camera_front_only_host.setOnClickListener(this);
        img_11_camera_back_only_host.setOnClickListener(this);

        lay_view.setOnClickListener(this);
        lay_one.setOnClickListener(this);
        lay_21.setOnClickListener(this);
        lay_12.setOnClickListener(this);
        lay_22.setOnClickListener(this);
        lay_13.setOnClickListener(this);
        lay_23.setOnClickListener(this);
        lay_31.setOnClickListener(this);
        lay_32.setOnClickListener(this);
        lay_33.setOnClickListener(this);

        btnSend.setOnClickListener(this);
        btnGift.setOnClickListener(this);
        img_close_.setOnClickListener(this);
        handsJoinLay.setOnClickListener(this);
        texture_view_ll11.setOnClickListener(this);
        texture_view_ll12.setOnClickListener(this);
        texture_view_ll13.setOnClickListener(this);
        texture_view_ll21.setOnClickListener(this);
        texture_view_ll22.setOnClickListener(this);
        texture_view_ll23.setOnClickListener(this);
        texture_view_ll31.setOnClickListener(this);
        texture_view_ll32.setOnClickListener(this);
        texture_view_ll33.setOnClickListener(this);
        lay_invite.setOnClickListener(this);

        img_11_mic_on.setOnClickListener(this);
        img_11_mic_off.setOnClickListener(this);
        img_11_camera_front.setOnClickListener(this);
        img_11_camera_back.setOnClickListener(this);
        img_11_video_on.setOnClickListener(this);
        img_11_video_off.setOnClickListener(this);

        img_12_mic_on.setOnClickListener(this);
        img_12_mic_off.setOnClickListener(this);
        img_12_camera_front.setOnClickListener(this);
        img_12_camera_back.setOnClickListener(this);
        img_12_video_on.setOnClickListener(this);
        img_12_video_off.setOnClickListener(this);

        img_13_mic_on.setOnClickListener(this);
        img_13_mic_off.setOnClickListener(this);
        img_13_camera_front.setOnClickListener(this);
        img_13_camera_back.setOnClickListener(this);
        img_13_video_on.setOnClickListener(this);
        img_13_video_off.setOnClickListener(this);


        img_21_mic_on.setOnClickListener(this);
        img_21_mic_off.setOnClickListener(this);
        img_21_camera_front.setOnClickListener(this);
        img_21_camera_back.setOnClickListener(this);
        img_21_video_on.setOnClickListener(this);
        img_21_video_off.setOnClickListener(this);

        img_22_mic_on.setOnClickListener(this);
        img_22_mic_off.setOnClickListener(this);
        img_22_camera_front.setOnClickListener(this);
        img_22_camera_back.setOnClickListener(this);
        img_22_video_on.setOnClickListener(this);
        img_22_video_off.setOnClickListener(this);

        img_23_mic_on.setOnClickListener(this);
        img_23_mic_off.setOnClickListener(this);
        img_23_camera_front.setOnClickListener(this);
        img_23_camera_back.setOnClickListener(this);
        img_23_video_on.setOnClickListener(this);
        img_23_video_off.setOnClickListener(this);

        img_31_mic_on.setOnClickListener(this);
        img_31_mic_off.setOnClickListener(this);
        img_31_camera_front.setOnClickListener(this);
        img_31_camera_back.setOnClickListener(this);
        img_31_video_on.setOnClickListener(this);
        img_31_video_off.setOnClickListener(this);

        img_32_mic_on.setOnClickListener(this);
        img_32_mic_off.setOnClickListener(this);
        img_32_camera_front.setOnClickListener(this);
        img_32_camera_back.setOnClickListener(this);
        img_32_video_on.setOnClickListener(this);
        img_32_video_off.setOnClickListener(this);

        img_33_mic_on.setOnClickListener(this);
        img_33_mic_off.setOnClickListener(this);
        img_33_camera_front.setOnClickListener(this);
        img_33_camera_back.setOnClickListener(this);
        img_33_video_on.setOnClickListener(this);
        img_33_video_off.setOnClickListener(this);

        Random random = new Random();
        int i1 = random.nextInt(StreamConstants.LIKE_COLOR.length);
        publisherColor = Color.argb(60, random.nextInt(255), random.nextInt(255), random.nextInt(255));
        userLikeColor = StreamConstants.LIKE_COLOR[i1].trim();

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayHeight = displayMetrics.heightPixels;
        displayWidth = displayMetrics.widthPixels;

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        rvViewers.setLayoutManager(linearLayoutManager);
        // viewerListAdapter = new ViewerListViewAdapter(this, viewersList);
        viewerListAdapter = new ViewerListViewAdapter(this, tempViewList);
        rvViewers.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        rvViewers.addItemDecoration(new OverlapDecoration());
        rvViewers.setHasFixedSize(true);
        rvViewers.setAdapter(viewerListAdapter);
        viewerListAdapter.notifyDataSetChanged();

        commentsAdapter = new CommentsAdapter(this, commentList);
        commentLayoutManager = new CustomLayoutManager(this);
        commentLayoutManager.setScrollEnabled(true);
        rv_comments.setLayoutManager(commentLayoutManager);
        rv_comments.setAdapter(commentsAdapter);
        commentsAdapter.notifyDataSetChanged();

        rvViewers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (bottomCommentsDialog != null && !bottomCommentsDialog.isShowing()) {
                    // likes_count = textView_likecount.getText().toString();
                    bottomCommentsDialog.show();
                }
            }
        });

        toggle_all_host.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(toggle_all_host.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(hostId)){

                        Log.e("HOst","enters here if");
                        img_11_mic_on.setEnabled(false);
                        img_11_mic_off.setEnabled(false);
                        img_11_video_on.setEnabled(false);
                        img_11_video_off.setEnabled(false);
                        img_11_camera_front.setEnabled(false);
                        img_11_camera_back.setEnabled(false);

                        img_11_mic_on.setVisibility(GONE);
                        img_11_mic_off.setVisibility(VISIBLE);

                        img_11_video_on.setVisibility(GONE);
                        img_11_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_11_camera_front.setVisibility(GONE);
                        img_11_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //   hostSwitchCameraFuntion(false);


                    }
                }
                else{
                    if(GetSet.getUserId().equals(hostId)){
                        Log.e("HOst","enters here else");
                        img_11_mic_on.setEnabled(true);
                        img_11_mic_off.setEnabled(true);
                        img_11_video_on.setEnabled(true);
                        img_11_video_off.setEnabled(true);
                        img_11_camera_front.setEnabled(true);
                        img_11_camera_back.setEnabled(true);

                        img_11_mic_on.setVisibility(VISIBLE);
                        img_11_mic_off.setVisibility(GONE);

                        img_11_video_on.setVisibility(VISIBLE);
                        img_11_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_11_camera_front.setVisibility(VISIBLE);
                        img_11_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        //   hostSwitchCameraFuntion(true);


                    }
                }
            }
        });

        idSwitch_11_single.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_11_single.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(hostId)){
                        Log.e("HOst","enters here if");
                        img_11_mic_on_only_host.setEnabled(false);
                        img_11_mic_off_only_host.setEnabled(false);
                        img_11_video_on_only_host.setEnabled(false);
                        img_11_video_off_only_host.setEnabled(false);
                        img_11_camera_front_only_host.setEnabled(false);
                        img_11_camera_back_only_host.setEnabled(false);

                        img_11_mic_on_only_host.setVisibility(GONE);
                        img_11_mic_off_only_host.setVisibility(VISIBLE);

                        img_11_video_on_only_host.setVisibility(GONE);
                        img_11_video_off_only_host.setVisibility(VISIBLE);

                        unBindCamera();
                        img_11_camera_front_only_host.setVisibility(GONE);
                        img_11_camera_back_only_host.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //  hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(hostId)){
                        Log.e("HOst","enters here else");
                        img_11_mic_on_only_host.setEnabled(true);
                        img_11_mic_off_only_host.setEnabled(true);
                        img_11_video_on_only_host.setEnabled(true);
                        img_11_video_off_only_host.setEnabled(true);
                        img_11_camera_front_only_host.setEnabled(true);
                        img_11_camera_back_only_host.setEnabled(true);

                        img_11_mic_on_only_host.setVisibility(VISIBLE);
                        img_11_mic_off_only_host.setVisibility(GONE);

                        img_11_video_on_only_host.setVisibility(VISIBLE);
                        img_11_video_off_only_host.setVisibility(GONE);

                        unBindCamera();
                        img_11_camera_front_only_host.setVisibility(VISIBLE);
                        img_11_camera_back_only_host.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        //  hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_12.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_12.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_12_mic_on.setEnabled(false);
                        img_12_mic_off.setEnabled(false);
                        img_12_video_on.setEnabled(false);
                        img_12_video_off.setEnabled(false);
                        img_12_camera_front.setEnabled(false);
                        img_12_camera_back.setEnabled(false);

                        img_12_mic_on.setVisibility(GONE);
                        img_12_mic_off.setVisibility(VISIBLE);

                        img_12_video_on.setVisibility(GONE);
                        img_12_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_12_camera_front.setVisibility(GONE);
                        img_12_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //   hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){
                        img_12_mic_on.setEnabled(true);
                        img_12_mic_off.setEnabled(true);
                        img_12_video_on.setEnabled(true);
                        img_12_video_off.setEnabled(true);
                        img_12_camera_front.setEnabled(true);
                        img_12_camera_back.setEnabled(true);

                        img_12_mic_on.setVisibility(VISIBLE);
                        img_12_mic_off.setVisibility(GONE);

                        img_12_video_on.setVisibility(VISIBLE);
                        img_12_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_12_camera_front.setVisibility(VISIBLE);
                        img_12_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        //  hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_13.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_13.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_13_mic_on.setEnabled(false);
                        img_13_mic_off.setEnabled(false);
                        img_13_video_on.setEnabled(false);
                        img_13_video_off.setEnabled(false);
                        img_13_camera_front.setEnabled(false);
                        img_13_camera_back.setEnabled(false);

                        img_13_mic_on.setVisibility(GONE);
                        img_13_mic_off.setVisibility(VISIBLE);

                        img_13_video_on.setVisibility(GONE);
                        img_13_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_13_camera_front.setVisibility(GONE);
                        img_13_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //   hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){

                        img_13_mic_on.setEnabled(true);
                        img_13_mic_off.setEnabled(true);
                        img_13_video_on.setEnabled(true);
                        img_13_video_off.setEnabled(true);
                        img_13_camera_front.setEnabled(true);
                        img_13_camera_back.setEnabled(true);

                        img_13_mic_on.setVisibility(VISIBLE);
                        img_13_mic_off.setVisibility(GONE);

                        img_13_video_on.setVisibility(VISIBLE);
                        img_13_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_13_camera_front.setVisibility(VISIBLE);
                        img_13_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        // hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_21.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_21.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_21_mic_on.setEnabled(false);
                        img_21_mic_off.setEnabled(false);
                        img_21_video_on.setEnabled(false);
                        img_21_video_off.setEnabled(false);
                        img_21_camera_front.setEnabled(false);
                        img_21_camera_back.setEnabled(false);

                        img_21_mic_on.setVisibility(GONE);
                        img_21_mic_off.setVisibility(VISIBLE);

                        img_21_video_on.setVisibility(GONE);
                        img_21_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_21_camera_front.setVisibility(GONE);
                        img_21_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //  hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){

                        img_21_mic_on.setEnabled(true);
                        img_21_mic_off.setEnabled(true);
                        img_21_video_on.setEnabled(true);
                        img_21_video_off.setEnabled(true);
                        img_21_camera_front.setEnabled(true);
                        img_21_camera_back.setEnabled(true);

                        img_21_mic_on.setVisibility(VISIBLE);
                        img_21_mic_off.setVisibility(GONE);

                        img_21_video_on.setVisibility(VISIBLE);
                        img_21_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_21_camera_front.setVisibility(VISIBLE);
                        img_21_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        // hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_22.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_22.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_22_mic_on.setEnabled(false);
                        img_22_mic_off.setEnabled(false);
                        img_22_video_on.setEnabled(false);
                        img_22_video_off.setEnabled(false);
                        img_22_camera_front.setEnabled(false);
                        img_22_camera_back.setEnabled(false);

                        img_22_mic_on.setVisibility(GONE);
                        img_22_mic_off.setVisibility(VISIBLE);

                        img_22_video_on.setVisibility(GONE);
                        img_22_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_22_camera_front.setVisibility(GONE);
                        img_22_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //   hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){

                        img_22_mic_on.setEnabled(true);
                        img_22_mic_off.setEnabled(true);
                        img_22_video_on.setEnabled(true);
                        img_22_video_off.setEnabled(true);
                        img_22_camera_front.setEnabled(true);
                        img_22_camera_back.setEnabled(true);

                        img_22_mic_on.setVisibility(VISIBLE);
                        img_22_mic_off.setVisibility(GONE);

                        img_22_video_on.setVisibility(VISIBLE);
                        img_22_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_22_camera_front.setVisibility(VISIBLE);
                        img_22_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        //   hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_23.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_23.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_23_mic_on.setEnabled(false);
                        img_23_mic_off.setEnabled(false);
                        img_23_video_on.setEnabled(false);
                        img_23_video_off.setEnabled(false);
                        img_23_camera_front.setEnabled(false);
                        img_23_camera_back.setEnabled(false);

                        img_23_mic_on.setVisibility(GONE);
                        img_23_mic_off.setVisibility(VISIBLE);

                        img_23_video_on.setVisibility(GONE);
                        img_23_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_23_camera_front.setVisibility(GONE);
                        img_23_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //  hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){

                        img_23_mic_on.setEnabled(true);
                        img_23_mic_off.setEnabled(true);
                        img_23_video_on.setEnabled(true);
                        img_23_video_off.setEnabled(true);
                        img_23_camera_front.setEnabled(true);
                        img_23_camera_back.setEnabled(true);

                        img_23_mic_on.setVisibility(VISIBLE);
                        img_23_mic_off.setVisibility(GONE);

                        img_23_video_on.setVisibility(VISIBLE);
                        img_23_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_23_camera_front.setVisibility(VISIBLE);
                        img_23_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        //   hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_31.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_31.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_31_mic_on.setEnabled(false);
                        img_31_mic_off.setEnabled(false);
                        img_31_video_on.setEnabled(false);
                        img_31_video_off.setEnabled(false);
                        img_31_camera_front.setEnabled(false);
                        img_31_camera_back.setEnabled(false);

                        img_31_mic_on.setVisibility(GONE);
                        img_31_mic_off.setVisibility(VISIBLE);

                        img_31_video_on.setVisibility(GONE);
                        img_31_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_31_camera_front.setVisibility(GONE);
                        img_31_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //  hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){

                        img_31_mic_on.setEnabled(true);
                        img_31_mic_off.setEnabled(true);
                        img_31_video_on.setEnabled(true);
                        img_31_video_off.setEnabled(true);
                        img_31_camera_front.setEnabled(true);
                        img_31_camera_back.setEnabled(true);

                        img_31_mic_on.setVisibility(VISIBLE);
                        img_31_mic_off.setVisibility(GONE);

                        img_31_video_on.setVisibility(VISIBLE);
                        img_31_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_31_camera_front.setVisibility(VISIBLE);
                        img_31_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        // hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_32.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_32.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_32_mic_on.setEnabled(false);
                        img_32_mic_off.setEnabled(false);
                        img_32_video_on.setEnabled(false);
                        img_32_video_off.setEnabled(false);
                        img_32_camera_front.setEnabled(false);
                        img_32_camera_back.setEnabled(false);

                        img_32_mic_on.setVisibility(GONE);
                        img_32_mic_off.setVisibility(VISIBLE);

                        img_32_video_on.setVisibility(GONE);
                        img_32_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_32_camera_front.setVisibility(GONE);
                        img_32_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //   hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){

                        img_32_mic_on.setEnabled(true);
                        img_32_mic_off.setEnabled(true);
                        img_32_video_on.setEnabled(true);
                        img_32_video_off.setEnabled(true);
                        img_32_camera_front.setEnabled(true);
                        img_32_camera_back.setEnabled(true);

                        img_32_mic_on.setVisibility(VISIBLE);
                        img_32_mic_off.setVisibility(GONE);

                        img_32_video_on.setVisibility(VISIBLE);
                        img_32_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_32_camera_front.setVisibility(VISIBLE);
                        img_32_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        //   hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

        idSwitch_33.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(idSwitch_33.isChecked()){
                    //Button is ON
                    if(GetSet.getUserId().equals(userId)){

                        img_33_mic_on.setEnabled(false);
                        img_33_mic_off.setEnabled(false);
                        img_33_video_on.setEnabled(false);
                        img_33_video_off.setEnabled(false);
                        img_33_camera_front.setEnabled(false);
                        img_33_camera_back.setEnabled(false);

                        img_33_mic_on.setVisibility(GONE);
                        img_33_mic_off.setVisibility(VISIBLE);

                        img_33_video_on.setVisibility(GONE);
                        img_33_video_off.setVisibility(VISIBLE);

                        unBindCamera();
                        img_33_camera_front.setVisibility(GONE);
                        img_33_camera_back.setVisibility(VISIBLE);

                        hostMicFunction(true);
                        hostTurnCameraFuntion(false);
                        //   hostSwitchCameraFuntion(false);
                    }
                }
                else{
                    if(GetSet.getUserId().equals(userId)){

                        img_33_mic_on.setEnabled(true);
                        img_33_mic_off.setEnabled(true);
                        img_33_video_on.setEnabled(true);
                        img_33_video_off.setEnabled(true);
                        img_33_camera_front.setEnabled(true);
                        img_33_camera_back.setEnabled(true);

                        img_33_mic_on.setVisibility(VISIBLE);
                        img_33_mic_off.setVisibility(GONE);

                        img_33_video_on.setVisibility(VISIBLE);
                        img_33_video_off.setVisibility(GONE);

                        unBindCamera();
                        img_33_camera_front.setVisibility(VISIBLE);
                        img_33_camera_back.setVisibility(GONE);

                        hostMicFunction(false);
                        hostTurnCameraFuntion(true);
                        //   hostSwitchCameraFuntion(true);
                    }
                }
            }
        });

    }


    public class ViewerListViewAdapter extends RecyclerView.Adapter<ViewerListViewAdapter.MyViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewersList;
        Context context;
        Random rnd;

        public ViewerListViewAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewersList) {
            this.viewersList = viewersList;
            this.context = context;
            rnd = new Random();
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate( R.layout.item_viewers, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final StreamDetails.LiveViewers viewer = viewersList.get(position);
            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            //  Log.e(TAG,"joined user image : " + viewer.getUserImage());

            Glide.with(MLSActivityNew.this).load(viewer.getUserImage())
                    .error(R.mipmap.ic_launcher)
                    .into(holder.userImage);
            holder.colorImage.setBackgroundColor(color);

            holder.itemLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                }
            });
        }

        @Override
        public int getItemCount() {
            return viewersList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            ImageView userImage;
            ImageView colorImage;
            RelativeLayout itemLay;

            public MyViewHolder(View view) {
                super(view);
                userImage = view.findViewById( R.id.userImage);
                colorImage = view.findViewById( R.id.colorImage);
                itemLay = view.findViewById( R.id.itemLay);
            }
        }

    }



    public class OverlapDecoration extends RecyclerView.ItemDecoration {

        private final static int vertOverlap = -30;

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            final int itemPosition = parent.getChildAdapterPosition(view);


            outRect.set(0, 0, vertOverlap, 0);


        }
    }

    public class CommentsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public final int VIEW_TYPE_JOIN = 0;
        public final int VIEW_TYPE_TEXT = 1;
        public final int VIEW_TYPE_GIFT = 2;
        public final int VIEW_TYPE_COHOST_ACCEPT = 3;
        public final int VIEW_TYPE_COHOST_REJECT = 4;
        public final int VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT = 5;

        ArrayList<HashMap<String, String>> commentList;
        Context context;

        public CommentsAdapter(Context context, ArrayList<HashMap<String, String>> commentList) {
            this.commentList = commentList;
            this.context = context;
        }

        @Override
        public int getItemCount() {
            return commentList.size();
        }

        @Override
        public int getItemViewType(int position) {
            if (commentList.get(position) != null) {
                String type = "" + commentList.get(position).get(Constants.TAG_TYPE);
                switch (type) {
                    case Constants.TAG_TEXT:
                        return VIEW_TYPE_TEXT;
                    case StreamConstants.TAG_STREAM_JOINED:
                        return VIEW_TYPE_JOIN;
                    case Constants.TAG_GIFT:
                        return VIEW_TYPE_GIFT;
                    case Constants.TAG_HAND_RAISE:
                        return VIEW_TYPE_COHOST_ACCEPT;
                    case Constants.TAG_HAND_RAISE_REJECT:
                        return VIEW_TYPE_COHOST_REJECT;
                    case Constants.TAG_HAND_RAISE_ACCEPT:
                        return VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT;
                }
            }
            return VIEW_TYPE_TEXT;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_JOIN) {
                View itemView = LayoutInflater.from(parent.getContext()).inflate( R.layout.mls_item_user_join, parent, false);
                return new JoiningViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_TEXT) {
                View view = LayoutInflater.from(parent.getContext()).inflate( R.layout.mls_item_comment_multihost, parent, false);
                return new MyViewHolder(view);
            } else if (viewType == VIEW_TYPE_GIFT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_item_live_gift_multiguest, parent, false);
                return new GiftViewHolder(view);
            }else if (viewType == VIEW_TYPE_COHOST_ACCEPT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request, parent, false);
                return new CohostRequestViewHolder(view);
            }else if (viewType == VIEW_TYPE_COHOST_REJECT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request, parent, false);
                return new CohostRequestRejectViewHolder(view);
            }else if (viewType == VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request, parent, false);
                return new CohostRequestAcceptSuccViewHolder(view);
            }
            return null;
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, int position) {

            if (viewHolder instanceof MyViewHolder) {
                final MyViewHolder holder = (MyViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);

                if(map.get(Constants.TAG_USER_ID).equals(hostId)){
                    holder.textviewhost.setVisibility(VISIBLE);
                }else {
                    holder.textviewhost.setVisibility(GONE);
                }
                holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE));
                holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME));
                holder.itemLay.setVisibility(VISIBLE);

                holder.txtUserName.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        openFreindsProfileDialog(map.get(Constants.TAG_USER_ID));
                    }
                });

                Glide.with(MLSActivityNew.this)
                        .load(map.get(Constants.TAG_USER_IMAGE))
                        .error(R.drawable.default_profile_image)
                        .placeholder(R.drawable.default_profile_image)
                        .into(holder.img_commenter);
            }
            else if (viewHolder instanceof JoiningViewHolder) {
                final JoiningViewHolder joinViewHolder = (JoiningViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);

                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    joinViewHolder.txt_joined_text.setText("انضم");
                }else{
                    joinViewHolder.txt_joined_text.setText("Joined");
                }

                joinViewHolder.txtJoined.setText("@" + map.get(Constants.TAG_USER_NAME));
                joinViewHolder.itemLay.setVisibility(VISIBLE);

                joinViewHolder.txtJoined.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        openFreindsProfileDialog(map.get(Constants.TAG_USER_ID));
                    }
                });
                //txt_joined_text

            }
            else if (viewHolder instanceof GiftViewHolder) {
                final GiftViewHolder holder = (GiftViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                //    Log.d(TAG,"GiftViewHolder   " + map.get(Constants.TAG_GIFT_ICON) );
                Glide.with(MLSActivityNew.this)
                        .load( map.get(Constants.TAG_GIFT_ICON))
                        .error(R.drawable.gift)
                        .placeholder(R.drawable.gift)
                        .into(holder.giftImage);

                if (LocaleManager.isRTL()) {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, 5));
                } else {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, -5));
                }

                Glide.with(MLSActivityNew.this)
                        .load(map.get(Constants.TAG_USER_IMAGE))
                        .error(R.drawable.default_profile_image)
                        .placeholder(R.drawable.default_profile_image)
                        .into(holder.img_commenter);
                //  String userName = "@" + map.get(Constants.TAG_USER_NAME) + " " + getString(R.string.text_sent_new)  ;
                String userName = "@" + map.get(Constants.TAG_USER_NAME) + " ";
                String giftTitle = "\"" + map.get(Constants.TAG_GIFT_TITLE) + "\"";
                */
/* String content = "sent a " + giftTitle + " gift to " + map.get("selected_user_name");*//*

                //   String content = " " +getString(R.string.text_sent)+" " + giftTitle + " " +  getString(R.string.text_gift_to)+" " + map.get("selected_user_name");
                String content = "";
                String count = map.get("gift_count");
                Log.e(TAG,"count : " + count);
                SpannableString word2 = new SpannableString(map.get("selected_user_name"));
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    if(count.equals("1")){
                        content = " أرسل أ " + giftTitle + " هدية ل " + map.get("selected_user_name");
                    }else {
                        content = " أرسل أ " + count + " x " + giftTitle + " هدية ل " + map.get("selected_user_name");
                    }
                }else{
                    if(count.equals("1")){
                        content = "" + getString(R.string.text_sent) + " " + giftTitle + " " + getString(R.string.text_gift_to) + " " + map.get("selected_user_name");
                    }else {
                        content = "" + getString(R.string.text_sent) + " " + count + " x " + giftTitle + " " + getString(R.string.text_gift_to) + " " + map.get("selected_user_name");
                    }
                }

                holder.txtUserName.setText(userName);
                holder.txtGiftName.setText(content);
                holder.giftLay.setVisibility(VISIBLE);

                holder.txtUserName.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openFreindsProfileDialog(map.get(Constants.TAG_GIFT_TO));
                    }
                });

                holder.txtGiftName.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openFreindsProfileDialog(map.get(Constants.TAG_GIFT_TO));
                    }
                });

            }
            else if (viewHolder instanceof CohostRequestViewHolder) {

                //if user_type - host (host send a request)
                final CohostRequestViewHolder cohostViewHolder = (CohostRequestViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);

                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    cohostViewHolder.txt_content.setText(" أرسل طلبًا لتكون في "  + map.get(Constants.TAG_USER_NAME) +  " فيديو مباشر ");
                    cohostViewHolder.txt_request_to_join.setText("طلب الانضمام");
                }else {
                    cohostViewHolder.txt_content.setText(" " + getString(R.string.text_send_request) + map.get(Constants.TAG_USER_NAME) +  " " + getString(R.string.text_live_video));
                }
                cohostViewHolder.itemLay.setVisibility(VISIBLE);

                cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        openFreindsProfileDialog(map.get("user_id"));
                    }
                });

                Glide.with(MLSActivityNew.this)
                        .load(map.get(Constants.TAG_USER_IMAGE))
                        .error(R.drawable.default_profile_image)
                        .placeholder(R.drawable.default_profile_image)
                        .into(cohostViewHolder.likedImage);

                cohostViewHolder.txt_request_to_join.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        //Accepted
                        //Rejected
                        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                            Log.e(TAG, "test : " + cohostViewHolder.txt_request_to_join.getText().toString());
                            if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase("قبلت")) {
                                //nothing to show
                            } else if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase("مرفوض")) {
                                //nothing to show
                            } else {
                                View bottomSheet = getLayoutInflater().inflate(R.layout.mls_layout_cohost_accept_reject, null);
                                bottomDialogAccept = new BottomSheetDialog(context, R.style.Bottom_HashTagDialog); // Style here
                                bottomDialogAccept.setContentView(bottomSheet);
                                bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                                bottomDialogAccept.show();
                                RoundedImageView likedImage = bottomSheet.findViewById(R.id.likedImage);
                                TextView txt_name = bottomSheet.findViewById(R.id.txt_name);
                                TextView txt_accept = bottomSheet.findViewById(R.id.txt_accept);
                                TextView txt_cancel = bottomSheet.findViewById(R.id.txt_cancel);
                                TextView text_req_tojoin = bottomSheet.findViewById(R.id.text_req_tojoin);

                                Glide.with(MLSActivityNew.this).load(map.get(Constants.TAG_USER_IMAGE))
                                        .apply(RequestOptions.circleCropTransform())
                                        .thumbnail(0.5f)
                                        .error(R.drawable.default_profile_image)
                                        .transition(new DrawableTransitionOptions().crossFade())
                                        .into(likedImage);

                                text_req_tojoin.setText("طلب الانضمام");
                                txt_accept.setText("يقبل");
                                txt_cancel.setText("يلغي");
                                txt_name.setText(map.get(Constants.TAG_USER_NAME));

                                txt_cancel.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        bottomDialogAccept.dismiss();
                                        cohostViewHolder.txt_request_to_join.setText("مرفوض");
                                        notifyDataSetChanged();
                                        sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "reject", map.get(Constants.USER_TYPE), position + "");
                                    }
                                });

                                txt_accept.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        bottomDialogAccept.dismiss();
                                        cohostViewHolder.txt_request_to_join.setText("قبلت");
                                        notifyDataSetChanged();
                                        sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "accept", map.get(Constants.USER_TYPE), position + "");
                                    }
                                });

                            }
                        }else {
                            Log.e(TAG, "test : " + cohostViewHolder.txt_request_to_join.getText().toString());
                            if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase(getString(R.string.text_accepted))) {
                                //nothing to show
                            } else if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase(getString(R.string.text_rejected))) {
                                //nothing to show
                            } else {
                                View bottomSheet = getLayoutInflater().inflate(R.layout.mls_layout_cohost_accept_reject, null);
                                bottomDialogAccept = new BottomSheetDialog(context, R.style.Bottom_HashTagDialog); // Style here
                                bottomDialogAccept.setContentView(bottomSheet);
                                bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                                bottomDialogAccept.show();
                                RoundedImageView likedImage = bottomSheet.findViewById(R.id.likedImage);
                                TextView txt_name = bottomSheet.findViewById(R.id.txt_name);
                                TextView txt_accept = bottomSheet.findViewById(R.id.txt_accept);
                                TextView txt_cancel = bottomSheet.findViewById(R.id.txt_cancel);

                                Glide.with(MLSActivityNew.this).load(map.get(Constants.TAG_USER_IMAGE))
                                        .apply(RequestOptions.circleCropTransform())
                                        .thumbnail(0.5f)
                                        .error(R.drawable.default_profile_image)
                                        .transition(new DrawableTransitionOptions().crossFade())
                                        .into(likedImage);

                                txt_name.setText(map.get(Constants.TAG_USER_NAME));

                                txt_cancel.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        bottomDialogAccept.dismiss();
                                        cohostViewHolder.txt_request_to_join.setText(getString(R.string.text_rejected));
                                        notifyDataSetChanged();
                                        sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "reject", map.get(Constants.USER_TYPE), position + "");
                                    }
                                });

                                txt_accept.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        bottomDialogAccept.dismiss();
                                        cohostViewHolder.txt_request_to_join.setText(getString(R.string.text_accepted));
                                        notifyDataSetChanged();
                                        sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "accept", map.get(Constants.USER_TYPE), position + "");
                                    }
                                });

                            }
                        }


                    }
                });

            } else if (viewHolder instanceof CohostRequestRejectViewHolder) {
                final CohostRequestRejectViewHolder cohostViewHolder = (CohostRequestRejectViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                cohostViewHolder.txt_request_to_join.setVisibility(GONE);
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) +  " رفض طلبك ");
                }else {
                    cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) +  " " + getString(R.string.text_rejected_your_request));
                }
                cohostViewHolder.itemLay.setVisibility(VISIBLE);

                cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        openFreindsProfileDialog(map.get("user_id"));
                    }
                });

            }else if (viewHolder instanceof CohostRequestAcceptSuccViewHolder) {
                final CohostRequestAcceptSuccViewHolder cohostViewHolder = (CohostRequestAcceptSuccViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                cohostViewHolder.txt_request_to_join.setVisibility(GONE);
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) + " قبل طلبك ");

                }else {
                    cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) + " " + getString(R.string.text_accepted_your_request));

                }
                cohostViewHolder.itemLay.setVisibility(VISIBLE);

                cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        openFreindsProfileDialog(map.get("user_id"));
                    }
                });

            }
        }

        public class JoiningViewHolder extends RecyclerView.ViewHolder {
            TextView txtJoined;
            LinearLayout itemLay;
            TextView txt_joined_text;

            public JoiningViewHolder(View view) {
                super(view);
                txtJoined = view.findViewById( R.id.txtJoined);
                itemLay = view.findViewById( R.id.itemLay);
                txt_joined_text = view.findViewById(R.id.txt_joined_text);

            }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.textviewhost)
            TextView textviewhost;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;
            @BindView(R.id.img_commenter)
            RoundedImageView img_commenter;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }

        public class GiftViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtGiftName)
            TextView txtGiftName;
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.giftImage)
            ImageView giftImage;
            @BindView(R.id.giftLay)
            LinearLayout giftLay;
            @BindView(R.id.img_commenter)
            RoundedImageView img_commenter;

            public GiftViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }

        public class CohostRequestViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txt_content)
            TextView txt_content;
            @BindView(R.id.txt_request_to_join)
            TextView txt_request_to_join;
            @BindView(R.id.itemLay)
            LinearLayout itemLay;
            @BindView(R.id.likedImage)
            RoundedImageView likedImage;

            public CohostRequestViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }

        public class CohostRequestRejectViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txt_content)
            TextView txt_content;
            @BindView(R.id.txt_request_to_join)
            TextView txt_request_to_join;
            @BindView(R.id.itemLay)
            LinearLayout itemLay;

            public CohostRequestRejectViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }

        public class CohostRequestAcceptSuccViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txt_content)
            TextView txt_content;
            @BindView(R.id.txt_request_to_join)
            TextView txt_request_to_join;
            @BindView(R.id.itemLay)
            LinearLayout itemLay;

            public CohostRequestAcceptSuccViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }

    }

    private void sendRequestAsCohost(String from, String userName, String userId, String pos) {

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, Constants.TAG_HAND_RAISE);
            jsonObject.put(Constants.USER_TYPE,from); // 1) host // 2)viewer
            jsonObject.put(Constants.TAG_USER_ID, userId); // 1) selected user id
            jsonObject.put(Constants.TAG_HOST_ID, hostId);
            jsonObject.put(Constants.TAG_USER_NAME, userName);
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(Constants.TAG_USER_IMAGE,GetSet.getImageUrl());
            jsonObject.put("pos",pos+"");

            if (mSocket.connected()) {
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
                if(!from.equals("host")){
                    handsJoinLay.setVisibility(GONE);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sendConfirmationToCohost(String userId, String userName, String status, String userType, String position) {
        JSONObject jsonObject = new JSONObject();
        try {
            if(status.equals("accept")) {
                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_HAND_RAISE_ACCEPT);
            }else{
                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_HAND_RAISE_REJECT);
            }
            jsonObject.put(Constants.TAG_USER_ID, userId);
            jsonObject.put(Constants.TAG_HOST_ID, hostId);
            jsonObject.put(Constants.TAG_USER_NAME, userName);
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(Constants.USER_TYPE,userType);
            jsonObject.put("pos",position);
            mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);

            if(status.equals("accept")) {
                if (userType.equals("host")) {
                    from = "cohost";
                    unSubscribeStream();
                    onJoinRoomClicked(true);

                    HashMap<String, String> map = new HashMap<>();
                    map.put(Constants.TAG_USER_ID, GetSet.getUserId());
                    map.put(Constants.TAG_USER_NAME, GetSet.getUserName());
                    map.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
                    map.put(Constants.TAG_TYPE, "");
                    map.put(Constants.USER_TYPE, "cohost");
                    getStreamInfo(streamName);
                    addComment(map);

                    getCohostList();

                    JSONObject jsonObject1 = new JSONObject();
                    try {
                        jsonObject1.put(Constants.TAG_TYPE, "newcohostjoin");
                        jsonObject1.put(Constants.TAG_USER_ID, GetSet.getUserId());
                        jsonObject1.put(Constants.TAG_USER_NAME, GetSet.getUserName());
                        jsonObject1.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
                        jsonObject1.put(StreamConstants.TAG_STREAM_NAME, streamName);
                        jsonObject1.put("host_id", hostId);
                        if (mSocket.connected()) {
                            mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject1);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void getCohostList(){

        Call<CohostListModel> call3 = apiInterface.cohostlist(hostId, streamName);
        call3.enqueue(new Callback<CohostListModel>() {
            @Override
            public void onResponse(Call<CohostListModel> call, Response<CohostListModel> response) {
                if (response.isSuccessful()) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        if(response.body().getUserList().size()>0){

                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<CohostListModel> call, Throwable t) {
                call.cancel();
                //  Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });

    }

    private void initSocket() {
        SocketIO.mSocket = null;
        socketIO = new SocketIO(context);
        mSocket = socketIO.getInstance();
        socketIO.setSocketEvents(MLSActivityNew.this);
        try {
            mSocket = IO.socket(StreamConstants.STREAM_SOCKET_IO_URL);
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
        mSocket.on(Socket.EVENT_CONNECT, onConnect);
        mSocket.on(StreamConstants.TAG_MESSAGE_RECEIVED, _msgReceived);
        mSocket.on(StreamConstants.TAG_STREAM_INFO, _streamInfo);
        mSocket.on(StreamConstants.TAG_SUBSCRIBER_LEFT, _subscriberLeft);
        mSocket.on(StreamConstants.TAG_STREAM_BLOCKED, _streamBlocked);
        mSocket.on(StreamConstants.TAG_SEND_GIFT_STATUS,_giftStatus);
        mSocket.on(StreamConstants.TAG_LIKERECEIVED,_likeReceived);
        mSocket.connect();

    }

    private final Emitter.Listener onConnect = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            // Log.e(TAG, "onConnect: " + "EVENT_CONNECTED");
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    getStreamInfo(streamName);
                    try{
                        if(user_type.equals("viewer")){
                            subscribeStream();
                            getStreamInfo(streamName);
                            sendUserJoined();
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }
            });
        }
    };

    int total_like_count;
    private final Emitter.Listener _likeReceived = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    JSONObject data = (JSONObject) args[0];
                    Log.e(TAG,"SHANKARI _likeReceived : " +new Gson().toJson(data));
                    HashMap<String, String> map = new HashMap<>();
                    total_like_count = data.optInt("total_like_count");
                    textView_likecount.setText(total_like_count+"");
                    sendLike();
                }
            });
        }
    };

    private final Emitter.Listener _giftStatus = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    JSONObject data = (JSONObject) args[0];
                    Log.e(TAG,"_giftstatus : " +new Gson().toJson(data));
                    HashMap<String, String> map = new HashMap<>();
                    String status = data.optString(Constants.TAG_STATUS);
                    if (status.equals(Constants.TAG_TRUE)) {
                        tv_lottie_count.setText(clickCount+"");
                        com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(data.optString(Constants.TAG_TOTAL_GEMS)));
                        int gift_pos =  finalGiftPosition ;
                        Gift gift = AdminData.giftList.get(gift_pos);
                        map.put(Constants.TAG_GIFT_ID, gift.getGiftId());
                        map.put(Constants.TAG_USER_ID, GetSet.getUserId());
                        map.put(Constants.TAG_USER_NAME, GetSet.getUserName());
                        map.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
                        map.put(Constants.TAG_GIFT_TITLE, gift.getGiftTitle());
                        map.put(Constants.TAG_GIFT_ICON, gift.getGiftIcon());
                        map.put("gift_totalearning",total_price+"");
                        map.put("selected_user_name",selected_userName_forGift);
                        map.put(Constants.TAG_GIFT_TO, selected_userId_forGift); // newly added
                        map.put(Constants.TAG_TYPE, Constants.TAG_GIFT);
                        map.put(StreamConstants.TAG_STREAM_NAME, streamName);
                        map.put("gift_count",touch_count +"");
                        */
/*   map.put("gift_count", "1");*//*

                        map.put("icon_typegift",icon_type);
                        if(icon_type.equals("svga")){
                            map.put("svgatype_url",svga_file);
                        }else if(icon_type.equals("html")){
                            map.put("html_video_url",gift.getGftHtmlIcon());
                            map.put("html_audio_url",gift.getGft_html_wav());
                        }
                        int tc = touch_count;
                        //int tc = 1;
                        Log.e(TAG,"Gift tc : " +tc);
                        sendGiftMessage(map);

                        if(icon_type.equals("svga")){
                            App.hideKeyboardActivity(MLSActivityNew.this);
                            giftLists.add(new GiftList(icon_type," "," ",svga_file, tc+"",0));
                            if(!giftEmpty){
                                if(giftShow){
                                    showGifts();
                                }
                            }

                        }else if(icon_type.equals("html")){
                            App.hideKeyboardActivity(MLSActivityNew.this);
                            loopcount = tc;
                            html_audio_file = html_audio_file.replace("\"", "");
                            html_video_file = html_video_file.replace("\"", "");
                            giftLists.add(new GiftList(icon_type,html_video_file,html_audio_file," ", tc+"",0));
                            if(!giftEmpty){
                                if(giftShow){
                                    showGifts();
                                }
                            }

                        }

                        addComment(map);

                        for(int i = 0 ; i< liveUsersList.size(); i++){
                            String id = selected_userId_forGift;
                            if(liveUsersList.get(i).equals(id)){

                                try {
                                    if (i == 0) {
                                        int value = Integer.parseInt(tv_diamond.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                        tv_diamond_11.setText(value + "");
                                        tv_diamond_11_host.setText(value + "");
                                        tv_diamond.setText(value+"");
                                    } else if (i == 1) {
                                        if (liveUsersList.size() < 4) {
                                            int value = Integer.parseInt(tv_diamond_12.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                            tv_diamond_12.setText(value+"");
                                        } else if (liveUsersList.size() > 4) {
                                            int value = Integer.parseInt(tv_diamond_13.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                            tv_diamond_13.setText(value+"");
                                        }
                                    } else if (i == 2) {
                                        if (liveUsersList.size() < 4) {
                                            int value = Integer.parseInt(tv_diamond_22.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                            tv_diamond_22.setText(value+"");
                                        } else if (liveUsersList.size() > 4) {
                                            int value = Integer.parseInt(tv_diamond_31.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                            tv_diamond_31.setText(value+"");
                                        }

                                    } else if (i == 3) {
                                        if (liveUsersList.size() <= 4) {
                                            int value = Integer.parseInt(tv_diamond_21.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                            tv_diamond_21.setText(value+"");
                                        } else if (liveUsersList.size() > 4) {
                                            int value = Integer.parseInt(tv_diamond_32.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                            tv_diamond_32.setText(value+"");
                                        }
                                    } else if (i == 4) {
                                        int value = Integer.parseInt(tv_diamond_33.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                        tv_diamond_33.setText(value+"");
                                    } else if (i == 5) {
                                        int value = Integer.parseInt(tv_diamond_23.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                        tv_diamond_23.setText(value+"");
                                    } else if (i == 6) {
                                        int value = Integer.parseInt(tv_diamond_12.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                        tv_diamond_12.setText(value+"");
                                    } else if (i == 7) {
                                        int value = Integer.parseInt(tv_diamond_22.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                        tv_diamond_22.setText(value+"");
                                    } else if (i == 8) {
                                        int value = Integer.parseInt(tv_diamond_21.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                                        tv_diamond_21.setText(value+"");
                                    }
                                }catch (Exception e){
                                    e.printStackTrace();
                                }
                            }
                        }

                        if(map.get(Constants.TAG_GIFT_ICON).contains(".gif")){
                            CountDownTimer timer = new CountDownTimer(3000, 1000) {

                                @Override
                                public void onTick(long millisUntilFinished) {
                                    img_animation_gif .setVisibility(VISIBLE);
                                    Glide.with(MLSActivityNew.this)
                                            .load( map.get(Constants.TAG_GIFT_ICON))
                                            .error(R.drawable.gift)
                                            .placeholder(R.drawable.gift)
                                            .into(img_animation_gif);
                                }

                                @Override
                                public void onFinish() {
                                    img_animation_gif .setVisibility(GONE);
                                }
                            }.start();
                        }


                    } else if (status.equals(Constants.TAG_FALSE)) {
                        int count = clickCount - 1;
                        tv_lottie_count.setText(count+"");
                        relative_lottie_view.setVisibility(GONE);
                        lottieCountDown.setVisibility(GONE);
                        Toast.makeText(context,data.optString("message"), Toast.LENGTH_SHORT).show();
                    } else {
                        relative_lottie_view.setVisibility(GONE);
                        lottieCountDown.setVisibility(GONE);
                        Toast.makeText(context, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    };
    boolean[] isWebViewFinishedLoading = {false};
    boolean[] isMediaPlayerPrepared = {false};
    Handler handler = new Handler();
    Runnable runnable;
    int count = 0;
    int loopcount = 0;
    String htmlContent = "";
    Handler handler1;

    public void loadWebView( int position, String audio_path, String video_path, String loop_count){

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowFileAccessFromFileURLs(true);
        webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webView.clearCache(true);
        webView.clearFormData();
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setSupportZoom(false);


        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(getApplicationContext(), RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(),READ_MEDIA_IMAGES ) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(),READ_MEDIA_AUDIO ) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(),READ_MEDIA_VIDEO ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(MLSActivityNew.this, new String[]{
                                CAMERA, READ_MEDIA_AUDIO,READ_MEDIA_IMAGES,RECORD_AUDIO,READ_MEDIA_VIDEO},
                        PERMISSIONS_REQUEST_CODE_STORAGE);
            }else{
                getFile(position, audio_path, video_path, loop_count);
            }

        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ) {
            // Permissions have not been granted, so request them
            ActivityCompat.requestPermissions(MLSActivityNew.this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQUEST_CODE_STORAGE);
        } else {
            // Permissions have already been granted, proceed with file operations
            getFile(position, audio_path, video_path, loop_count);
        }
    }

    public void getFile(int position, String audio_path, String video_path, String loop_countt){

        getAudioFile(audio_path, position, Integer.parseInt(loop_countt));
        String fileName = video_path.substring(video_path.lastIndexOf('/') + 1);
        String path = getStorageDirectory(context)+"/Chobi/Gift/Animated/" + fileName;
        Log.e(TAG,"Step 2, getFile , filename : " + fileName + "file path : " + path+"" );
        File file = new File( path);
        if (file.exists()) {
            htmlContent = "file://" + file.getAbsolutePath();
            Log.e(TAG,"Step 3 , MLS file exists" + htmlContent);
            webView.loadUrl(htmlContent);
        } else {
            Log.e(TAG, "File does not exist , need to download the file and store on internal storage");
            htmlContent = "";
            String file_name = video_path.substring(video_path.lastIndexOf('/') + 1);
            FileDownloaderTask downloaderTask = new FileDownloaderTask(context, position, loop_countt);
            downloaderTask.execute(video_path, file_name);

            String audio_file_name = audio_path.substring(audio_path.lastIndexOf('/') + 1);
            FileDownloaderTask downloaderTask_audio = new FileDownloaderTask(context, position, loop_countt);
            downloaderTask_audio.execute(audio_path, audio_file_name);

        }

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(final WebView view, final String url) {
                view.loadUrl(url);
                Log.e("MLS Test1", "shouldOverrideUrlLoading");
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                Log.e("MLS Test2", "onPageFinished");
                webView.setVisibility(VISIBLE);
                super.onPageFinished(view, url);
                isWebViewFinishedLoading[0] = true;

                if(giftLists.size() == 0){
                    Handler handler2 = new Handler();
                    Runnable finalRunnable = null;
                    Runnable finalRunnable1 = finalRunnable;
                    finalRunnable = new Runnable() {
                        @Override
                        public void run() {
                            webView.setVisibility(GONE);
                            handler2.removeCallbacks(finalRunnable1);
                        }
                    };
                    handler2.postDelayed(finalRunnable, 3000);
                }

            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap fav) {
                Log.e("MLS Test3", "onPageStarted");
                super.onPageStarted(view, url, fav);
                try{
                    mediaPlayer.start();
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });
    }

    public void getAudioFile(String html_audio_file, int pos, int loopcountt){
        Log.e(TAG,"Step 4 , before comple loopc " + count +", count from data:" + loopcountt +", pos : " +pos);

        String audiofileName = html_audio_file.substring(html_audio_file.lastIndexOf('/') + 1);
        String audioPath = getStorageDirectory(context) + "/Chobi/Gift/Audio/" + audiofileName;
        // Log.e(TAG," audiofileName:" + audiofileName +",, audio file path:" +audioPath +"" );
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(MLSActivityNew.this, Uri.parse(audioPath));
            mediaPlayer.prepare();
            //mediaPlayer.start();

            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    count++;
                    Log.e(TAG,"Step 4 , Loop function count " + count +", count from data:" + loopcountt +", pos : " +pos);
                    if(count == loopcountt){
                        Log.e(TAG,"Step 4, removed item :" + giftLists.get(pos).getType());
                        count = 0;
                        giftLists.remove(pos);
                        mediaPlayer.stop();
                        mediaPlayer.release();

                        webView.setVisibility(GONE);
                        webView.clearCache(true);
                        webView.clearFormData();


                        if(giftLists.size() == 0){
                            giftEmpty = false;
                            giftShow = true;
                            webView.setVisibility(GONE);
                        }else {
                            giftEmpty = false;
                            giftShow = false; //bcz array not showed completely
                            showGifts();
                        }

                        // btnGift.setEnabled(true);
                    }else {
                        mediaPlayer.seekTo(0);
                        mediaPlayer.start();
                    }

                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }


    }
    public class FileDownloaderTask extends AsyncTask<String, Void, Boolean> {
        private Context context;
        String fileUrl;
        String fileName;
        int position;
        String loop_count;

        public FileDownloaderTask(Context context, int pos , String loop_countt) {
            this.context = context;
            position = pos;
            loop_count = loop_countt;
        }

        @Override
        protected Boolean doInBackground(String... params) {
            fileUrl = params[0];
            fileName = params[1];
            String directoryPath = getStorageDirectory(context) + File.separator + "/Chobi/Gift/Animated/";

            File directory = new File(directoryPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            FileOutputStream outputStream = null;
            InputStream inputStream = null;

            try {
                URL url = new URL(fileUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                inputStream = connection.getInputStream();
                File file = new File(directory, fileName);
                outputStream = new FileOutputStream(file);

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                return true;
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    if (outputStream != null) {
                        outputStream.close();
                    }
                    if (inputStream != null) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            return false;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Log.e("TAG", "File downloaded successfully");
                getAudioFile(fileUrl, position, Integer.parseInt(loop_count));
                String path = getStorageDirectory(context)+"/Chobi/Gift/Animated/" + fileName;
                File file = new File( path);
                if (file.exists()) {
                    htmlContent = "file://" + file.getAbsolutePath();
                    Log.e(TAG,"file exists" + htmlContent);
                    webView.loadUrl(htmlContent);
                }
            } else {
                Log.e("TAG", "File download failed");
            }
        }


    }
    public String getStorageDirectory(Context context) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            return ContextCompat.getExternalFilesDirs(context, null)[0].getPath();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContextCompat.getExternalFilesDirs(context, null)[0].getPath();
        } else {
            return Environment.getExternalStorageDirectory().getPath();
        }
    }

    private void playMediaPlayer() {
        try {
            mediaPlayer.seekTo(0);
            mediaPlayer.start();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    ArrayList<GiftList> giftLists = new ArrayList<>();
    private final Emitter.Listener _msgReceived = new Emitter.Listener() {
        @Override
        public void call(final Object... args) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    JSONObject data = (JSONObject) args[0];
                    Log.e(TAG, "call: msgReceived: " + data);
                    String type = data.optString(Constants.TAG_TYPE);

                    switch (type) {


                        case StreamConstants.TAG_LIVE_STOP_STREAM:
                            if(data.optString(Constants.TAG_USER_ID).equals(hostId)){
                                unSubscribeStream();
                                ExpressManager.getInstance().leaveRoom();
                                Toast.makeText(context, getString(R.string.text_end_stream), Toast.LENGTH_SHORT).show();
                                finish();
                            }
                            break;
                        case StreamConstants.TAG_CAMERA_UPDATE:
                            //camera front/back
                            if(data.optString(StreamConstants.TAG_CAMERA_TYPE).equals("front")){
                                // img_cameraone_front.setVisibility(GONE);
                                // img_cameraone_back.setVisibility(VISIBLE);
                            }else {
                                // img_cameraone_front.setVisibility(VISIBLE);
                                // img_cameraone_back.setVisibility(GONE);
                            }
                            break;
                        case StreamConstants.TAG_CAMERA:
                            //camera off/on
                           */
/* if(data.optString(StreamConstants.TAG_CAMERA_TYPE).equals("on")){
                                img_seat_host_camera_on.setVisibility(GONE);
                                img_seat_host_camera_off.setVisibility(VISIBLE);
                            }else {
                                img_seat_host_camera_on.setVisibility(VISIBLE);
                                img_seat_host_camera_off.setVisibility(GONE);
                            }*//*

                            break;
                        case StreamConstants.TAG_REQUEST_DATA:
                            if(data.optString("host_id").equals(GetSet.getUserId())){
                                try{
                                    getGemData(data.optString(Constants.TAG_USER_ID));
                                }catch (Exception e){
                                    e.printStackTrace();
                                }

                            }*/
/*else if(data.optString("user_id").equals(GetSet.getUserId())){

                                Log.d(TAG, "run:before "+gemsUpdatearray);
                                int hostindex=liveUsersList.indexOf(data.optString("host_id"));
                                gemsUpdatearray.set(hostindex,Integer.valueOf(data.optString("gem")));
                                Log.d(TAG, "run:after "+gemsUpdatearray);
                            }*//*


                            break;
                        case StreamConstants.TAG_GEM_DATA:
                            if(data.optString("user_id").equals(GetSet.getUserId())){

                                Log.e(TAG, "run:before "+gemsUpdatearray);
                                try{
                                    int hostindex=liveUsersList.indexOf(data.optString("host_id"));
                                    gemsUpdatearray.set(hostindex,Integer.valueOf(data.optString("gem")));
                                    Log.e(TAG, "run:after "+gemsUpdatearray);
                                    updateGemView();
                                }catch (Exception e){
                                    e.printStackTrace();
                                }

                            }

                            break;
                        case StreamConstants.TAG_MIC_UPDATE:
                            String userID = (data.optString("user_id"));
                            int array_size = liveUsersList.size();

                            if(data.optString(StreamConstants.TAG_MIC_TYPE).equals("mute")){

                                if(array_size == 1){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                } else if(array_size == 2){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(GONE);
                                        img_12_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                } else if(array_size == 3){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(GONE);
                                        img_12_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_22_mic_on.setVisibility(GONE);
                                        img_22_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                }else if(array_size == 4){

                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(GONE);
                                        img_12_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_21_mic_on.setVisibility(GONE);
                                        img_21_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(3).equals(userID)){
                                        img_22_mic_on.setVisibility(GONE);
                                        img_22_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                }else if(array_size == 5){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(GONE);
                                        img_12_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(GONE);
                                        img_31_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(GONE);
                                        img_32_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(GONE);
                                        img_33_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                }else if(array_size == 6){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(GONE);
                                        img_13_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(GONE);
                                        img_31_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(GONE);
                                        img_32_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(GONE);
                                        img_33_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(GONE);
                                        img_23_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                }else if(array_size == 7){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(GONE);
                                        img_13_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(GONE);
                                        img_31_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(GONE);
                                        img_32_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(GONE);
                                        img_33_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(GONE);
                                        img_23_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(6).equals(userID)){
                                        img_12_mic_on.setVisibility(GONE);
                                        img_12_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                }else if(array_size == 8){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(GONE);
                                        img_13_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(GONE);
                                        img_31_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(GONE);
                                        img_32_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(GONE);
                                        img_33_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(GONE);
                                        img_23_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(6).equals(userID)){
                                        img_12_mic_on.setVisibility(GONE);
                                        img_12_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(7).equals(userID)){
                                        img_22_mic_on.setVisibility(GONE);
                                        img_22_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                }else if(array_size == 9){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(GONE);
                                        img_11_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(GONE);
                                        img_13_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(GONE);
                                        img_31_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(GONE);
                                        img_32_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(GONE);
                                        img_33_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(GONE);
                                        img_23_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(6).equals(userID)){
                                        img_12_mic_on.setVisibility(GONE);
                                        img_12_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(7).equals(userID)){
                                        img_22_mic_on.setVisibility(GONE);
                                        img_22_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }else if(liveUsersList.get(8).equals(userID)){
                                        img_21_mic_on.setVisibility(GONE);
                                        img_21_mic_off.setVisibility(VISIBLE);
                                        hostMicFunction(true);
                                    }
                                }
                            }
                            else if(data.optString(StreamConstants.TAG_MIC_TYPE).equals("unmute")){
                                if(array_size == 1){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 2){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(VISIBLE);
                                        img_12_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 3){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(VISIBLE);
                                        img_12_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_22_mic_on.setVisibility(VISIBLE);
                                        img_22_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 4){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(VISIBLE);
                                        img_12_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_21_mic_on.setVisibility(VISIBLE);
                                        img_21_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(3).equals(userID)){
                                        img_22_mic_on.setVisibility(VISIBLE);
                                        img_22_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 5){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_12_mic_on.setVisibility(VISIBLE);
                                        img_12_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(VISIBLE);
                                        img_31_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(VISIBLE);
                                        img_32_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(VISIBLE);
                                        img_33_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 6){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(VISIBLE);
                                        img_13_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(VISIBLE);
                                        img_31_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(VISIBLE);
                                        img_32_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(VISIBLE);
                                        img_33_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(VISIBLE);
                                        img_23_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 7){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(VISIBLE);
                                        img_13_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(VISIBLE);
                                        img_31_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(VISIBLE);
                                        img_32_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(VISIBLE);
                                        img_33_mic_off.setVisibility(GONE);
                                        hostMicFunction(false); hostMicFunction(false);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(VISIBLE);
                                        img_23_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(6).equals(userID)){
                                        img_12_mic_on.setVisibility(VISIBLE);
                                        img_12_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 8){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(VISIBLE);
                                        img_13_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(VISIBLE);
                                        img_31_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(VISIBLE);
                                        img_32_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(VISIBLE);
                                        img_33_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(VISIBLE);
                                        img_23_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(6).equals(userID)){
                                        img_12_mic_on.setVisibility(VISIBLE);
                                        img_12_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(7).equals(userID)){
                                        img_22_mic_on.setVisibility(VISIBLE);
                                        img_22_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }else if(array_size == 9){
                                    if(liveUsersList.get(0).equals(userID)){
                                        img_11_mic_on.setVisibility(VISIBLE);
                                        img_11_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(1).equals(userID)){
                                        img_13_mic_on.setVisibility(VISIBLE);
                                        img_13_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(2).equals(userID)){
                                        img_31_mic_on.setVisibility(VISIBLE);
                                        img_31_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    } else if(liveUsersList.get(3).equals(userID)){
                                        img_32_mic_on.setVisibility(VISIBLE);
                                        img_32_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(4).equals(userID)){
                                        img_33_mic_on.setVisibility(VISIBLE);
                                        img_33_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(5).equals(userID)){
                                        img_23_mic_on.setVisibility(VISIBLE);
                                        img_23_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(6).equals(userID)){
                                        img_12_mic_on.setVisibility(VISIBLE);
                                        img_12_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(7).equals(userID)){
                                        img_22_mic_on.setVisibility(VISIBLE);
                                        img_22_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }else if(liveUsersList.get(8).equals(userID)){
                                        img_21_mic_on.setVisibility(VISIBLE);
                                        img_21_mic_off.setVisibility(GONE);
                                        hostMicFunction(false);
                                    }
                                }
                            }
                            break;
                        case StreamConstants.TAG_STREAM_JOINED:
                            if (data.optString(StreamConstants.TAG_STREAM_NAME).equals(streamName)) {

                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                addComment(map);
                                getStreamInfo(streamName);
                            }
                            break;
                        case Constants.TAG_TEXT: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
                            map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                            addComment(map);
                            break;
                        }

                        case StreamConstants.TAG_STREAM_END: {
                            Log.e(TAG, "TAG_STREAM_END: ");

                        }

                        case Constants.TAG_GIFT: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            map.put(StreamConstants.TAG_STREAM_NAME, streamName);
                            map.put(Constants.TAG_GIFT_TITLE, data.optString(Constants.TAG_GIFT_TITLE));
                            map.put(Constants.TAG_GIFT_ICON, data.optString(Constants.TAG_GIFT_ICON));
                            map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                            map.put("selected_user_name",data.optString("selected_user_name"));
                            map.put(Constants.TAG_GIFT_TO, data.optString(Constants.TAG_GIFT_TO));
                            map.put("gift_totalearning",data.optString("gift_totalearning")+"");
                            map.put("gift_count",data.optString("gift_count").toString());
                            addComment(map);

                            String icon_typee = data.optString("icon_typegift");
                            int tcount = Integer.parseInt(data.optString("gift_count").toString());
                            int hostindex = liveUsersList.indexOf(data.optString(Constants.TAG_GIFT_TO));
                            Log.e(TAG, "run:beforelisten "+gemsUpdatearray);

                            //    Log.e(TAG, "run: "+data.optString("gift_totalearning")+" -  "+gemsUpdatearray.get(hostindex)+"  - "+Integer.valueOf(data.optString("gift_totalearning")+gemsUpdatearray.get(hostindex)));
                            try{
                                int gemupdate=Integer.valueOf(data.optString("gift_totalearning"))+gemsUpdatearray.get(hostindex);
                                gemsUpdatearray.set(hostindex,gemupdate);
                                Log.e(TAG, "run:afterlisten "+gemsUpdatearray);
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            updateGemView();

                            if(icon_typee.equals("svga")){
                                App.hideKeyboardActivity(MLSActivityNew.this);
                                String svga_filee = data.optString("svgatype_url");
                                giftLists.add(new GiftList(icon_typee," "," ",svga_filee, tcount+"",0));
                                if(!giftEmpty){
                                    if(giftShow){
                                        showGifts();
                                    }
                                }
                              */
/*  try {
                                    parser.parse(new URL(svga_filee), new SVGAParser.ParseCompletion() {
                                        @Override
                                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                                            svgaImageView.setVideoItem(videoItem);
                                            svgaImageView.setLoops(tcount);
                                            svgaImageView.startAnimation();
                                        }
                                        @Override
                                        public void onError() {
                                           svgaImageView.setVisibility(GONE);
                                        }
                                    });
                                } catch (MalformedURLException e) {
                                    throw new RuntimeException(e);
                                }*//*

                            }else if(icon_typee.equals("html")){
                                App.hideKeyboardActivity(MLSActivityNew.this);
                                html_audio_file = data.optString("gft_html_wav");
                                html_video_file = data.optString("gft_html_icon");

                                loopcount = tcount;
                                html_audio_file = html_audio_file.replace("\"", "");
                                html_video_file = html_video_file.replace("\"", "");
                                Log.e("audio and video : ",html_audio_file +" , " + html_video_file);
                                giftLists.add(new GiftList(icon_typee,html_video_file,html_audio_file," ", tcount+"",0));
                                if(!giftEmpty){
                                    if(giftShow){
                                        showGifts();
                                    }
                                }
                            }

                            if(map.get(Constants.TAG_GIFT_ICON).contains(".gif")){
                                CountDownTimer timer = new CountDownTimer(3000, 1000) {

                                    @Override
                                    public void onTick(long millisUntilFinished) {
                                        img_animation_gif .setVisibility(VISIBLE);
                                        Log.e(TAG, "onTick: "+map.get(Constants.TAG_GIFT_ICON));
                                        Glide.with(MLSActivityNew.this)
                                                .load( map.get(Constants.TAG_GIFT_ICON))
                                                .error(R.drawable.gift)
                                                .placeholder(R.drawable.gift)
                                                .into(img_animation_gif);
                                    }

                                    @Override
                                    public void onFinish() {
                                        img_animation_gif .setVisibility(GONE); //(or GONE)
                                    }
                                }.start();
                            }
                            getStreamInfo(streamName);
                            break;
                        }
                        case StreamConstants.TAG_DURATION:
                            currentDuration = data.optString(StreamConstants.TAG_TIME);
                            break;
                        case StreamConstants.TAG_HAND_RAISE:

                            if(data.optString(Constants.USER_TYPE).equals("host")){
                                if (data.optString(Constants.TAG_USER_ID).equals(GetSet.getUserId())) {
                                    HashMap<String, String> map = new HashMap<>();
                                    map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                    map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                    map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                    map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                    map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                    getStreamInfo(streamName);
                                    addComment(map);
                                }
                            }else {
                                if(hostId.equals(GetSet.getUserId())){
                                    HashMap<String, String> map = new HashMap<>();
                                    map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                    map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                    map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                    map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                    map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                    getStreamInfo(streamName);
                                    addComment(map);
                                }
                            }
                            break;
                        case StreamConstants.TAG_HAND_RAISE_REJECT:

                            try{
                                if(data.optString("user_type").equals("host")) {
                                    int pos = Integer.parseInt(data.optString("pos"));
                                    list_viewer.get(pos).setStatus("Send");
                                    viewersTestAdapter.notifyDataSetChanged();
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            if(data.optString(Constants.TAG_USER_ID).equals(GetSet.getUserId())){

                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                getStreamInfo(streamName);
                                addComment(map);

                                handsJoinLay.setVisibility(VISIBLE);
                            }
                            break;
                        case StreamConstants.TAG_HAND_RAISE_ACCEPT:
                            String user_id = data.optString(Constants.TAG_USER_ID);

                            if(user_id.equals(GetSet.getUserId())){

                                from = "cohost";
                                unSubscribeStream();
                                String stream_name = data.optString("stream_name");
                                onJoinRoomClicked(true);

                                try{
                                    int pos = Integer.parseInt(data.optString("pos"));
                                    list_viewer.remove(pos);
                                    viewersTestAdapter.notifyDataSetChanged();
                                }catch (Exception e){
                                    e.printStackTrace();
                                }

                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                getStreamInfo(streamName);
                                addComment(map);

                                JSONObject jsonObject = new JSONObject();
                                try {
                                    jsonObject.put(Constants.TAG_TYPE, "newcohostjoin");
                                    jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                                    jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
                                    jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
                                    jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
                                    jsonObject.put("host_id", hostId);
                                    if (mSocket.connected()) {
                                        mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }
                            break;
                        case StreamConstants.TAG_LIKED: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                            map.put(Constants.TAG_TYPE, Constants.TAG_MESSAGE);
                            textView_likecount.setText(data.optString("total_like_count"));
                            // likes_count = data.optString("total_like_count")+"";
                            try {
                                String userId = data.optString(Constants.TAG_USER_ID);
                                String likeColor = data.optString(StreamConstants.TAG_LIKE_COLOR);
                                heartLay.addHeart(Color.parseColor(likeColor));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        }
                    }
                }
            });
        }
    };

    boolean giftEmpty = false, giftShow = true;
    public void showGifts(){

        if(!giftEmpty){

            if(giftLists.size() > 0){

                giftEmpty = true;

                if(giftLists.get(0).getType().equals("svga")){
                    try {
                        int finalI = 0;
                        Log.e(TAG,"svgs :" +giftLists.get(finalI).getSvgaFile());
                        parser.parse(new URL(giftLists.get(finalI).getSvgaFile()), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                                int count = Integer.parseInt(giftLists.get(finalI).getLoopCount());
                                svgaImageView.setVideoItem(videoItem);
                                svgaImageView.setLoops(count);
                                svgaImageView.startAnimation();
                            }
                            @Override
                            public void onError() {
                                Log.e(TAG,"loop count reached");
                                giftLists.remove(finalI);
                                svgaImageView.setVisibility(GONE);
                            }
                        });


                        svgaImageView.setCallback(new SVGACallback() {
                            @Override
                            public void onPause() {
                                Log.e(TAG,"onPause");
                            }

                            @Override
                            public void onFinished() {
                                Log.e(TAG,"onFinished");
                                giftLists.remove(finalI);
                            */
/* commented for new gift ui
                                relative_lottie_view.setVisibility(GONE);
                                lottieCountDown.setVisibility(GONE);*//*


                                if(giftLists.size() == 0){
                                    giftEmpty = false;
                                    giftShow = true;
                                }else {
                                    giftEmpty = false;
                                    giftShow = false; //bcz array not showed completely
                                    showGifts();
                                }
                            }

                            @Override
                            public void onRepeat() {
                                Log.e(TAG,"onRepeat");
                            }

                            @Override
                            public void onStep(int i, double v) {
                                Log.e(TAG,"onStep" + i +"");
                            }
                        });
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                }
                else if(giftLists.get(0).getType().equals("html")){
                    tv_lottie_count.setText(giftLists.get(0).getLoopCount()+"");
                    loadWebView(0, giftLists.get(0).getAudioPath(), giftLists.get(0).getVideoPath(), giftLists.get(0).getLoopCount());
                }
            }

        }
    */
/*    for (int i = 0; i< giftLists.size(); i++){
            Log.e(TAG,"Step 1, showGifts , i : " + i + "giftSize : " + giftLists.size()+"");

            if(giftLists.get(i).getType().equals("svga")){
                try {
                    int finalI = i;
                    Log.e(TAG,"svgs :" +giftLists.get(finalI).getSvgaFile());
                    parser.parse(new URL(giftLists.get(finalI).getSvgaFile()), new SVGAParser.ParseCompletion() {
                        @Override
                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                            int count = Integer.parseInt(giftLists.get(finalI).getLoopCount());
                            svgaImageView.setVideoItem(videoItem);
                            svgaImageView.setLoops(count);
                            svgaImageView.startAnimation();
                            giftLists.remove(finalI);
                        }
                        @Override
                        public void onError() {
                            Log.e(TAG,"loop count reached");
                            giftLists.remove(finalI);
                            svgaImageView.setVisibility(GONE);
                        }
                    });
                } catch (MalformedURLException e) {
                    throw new RuntimeException(e);
                }
            }
            else if(giftLists.get(i).getType().equals("html")){
                tv_lottie_count.setText(giftLists.get(i).getLoopCount()+"");
                loadWebView(i, giftLists.get(i).getAudioPath(), giftLists.get(i).getVideoPath(), giftLists.get(i).getLoopCount());
            }
        }*//*

    }
    private void updateGemView(){
        for(int i = 0 ; i< liveUsersList.size(); i++){

            int value= gemsUpdatearray.get(i);
            Log.e(TAG,"val3 : " + value);
            if(i == 0){
                tv_diamond_11.setText(value +"");
                tv_diamond_11_host.setText(value + "");
                tv_diamond.setText(value+"");
            }else if( i == 1){
                if(liveUsersList.size() <= 4){
                    //     int value= Integer.parseInt(tv_diamond_12.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                    tv_diamond_12.setText(value +"");
                }else if(liveUsersList.size() > 4){
                    //   int value= Integer.parseInt(tv_diamond_13.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                    tv_diamond_13.setText(value +"");
                }
            }else if( i == 2){
                if(liveUsersList.size() <= 4){
                    //    int value= Integer.parseInt(tv_diamond_22.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                    tv_diamond_22.setText(value +"");
                }else if(liveUsersList.size() > 4){
                    //    int value= Integer.parseInt(tv_diamond_31.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                    tv_diamond_31.setText(value +"");
                }
            }else if( i == 3){
                if(liveUsersList.size() <= 4){
                    //     int value= Integer.parseInt(tv_diamond_21.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                    tv_diamond_21.setText(value+"");
                }else if(liveUsersList.size() > 4){
                    //    int value= Integer.parseInt(tv_diamond_32.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                    tv_diamond_32.setText(value+"");
                }
            }else if( i == 4){
                //  int value= Integer.parseInt(tv_diamond_33.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                tv_diamond_33.setText(value+"");
            }else if( i == 5){
                //  int value= Integer.parseInt(tv_diamond_23.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                tv_diamond_23.setText(value+"");
            }else if( i == 6){
                //   int value= Integer.parseInt(tv_diamond_12.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                tv_diamond_12.setText(value+"");
            }else if( i == 7){
                //   int value= Integer.parseInt(tv_diamond_22.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                tv_diamond_22.setText(value+"");
            }else if( i == 8){
                //   int value= Integer.parseInt(tv_diamond_21.getText().toString()) + Integer.parseInt(data.optString("gift_totalearning"));
                tv_diamond_21.setText(value+"");
            }
        }
        //}
    }

    private final Emitter.Listener _subscriberLeft = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    JSONObject data = (JSONObject) args[0];
                    //   Log.i(TAG, "_subscriberLeft: " + data);
                    getStreamInfo(data.optString(StreamConstants.TAG_STREAM_NAME));
                }
            });
        }
    };

    private Emitter.Listener _streamInfo = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            JSONObject data = (JSONObject) args[0];
            Log.e(TAG, "_streamInfo: " + data);
            //_streamInfo: {"status":"true","stream_id":"6450a9497acd2911fb8bc168","name":"Stream_Cc21UoQch7VG","mode":"public","group_members":[],"title":"helo","posted_by":"Suriya","publisher_id":"642d64c490434f8da936675e","likes":"0","stream_thumbnail":"https:\/\/chobi.live\/public\/img\/streams\/image.png","publisher_image":"https:\/\/chobi.live\/public\/img\/accounts\/profile_image-1680707004484","live_viewers":[],"watch_count":0,"follow":"false","reported":"false","live_gifts":[]}
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (data.optString("status").equals("false")) {
                        // TODO: stop the stream.
                        return;
                    }
                    Gson gson = new Gson();
                    StreamDetails tempDetails = gson.fromJson("" + data, StreamDetails.class);
                    streamInfo = tempDetails;
                    streamId = streamInfo.streamId;
                    publisherId = tempDetails.getPublisherId();


                    txtViewCountTwo.setText(tempDetails.getWatchCount() != null ? tempDetails.getWatchCount() : "");

                    viewersList.clear();
                    tempViewList.clear();
                    list_viewer.clear();

                    for(int j=0; j < tempDetails.getLiveViewers().size(); j++){

                        String id = tempDetails.getLiveViewers().get(j).getUserId();

                        if(!liveUsersList.contains(id)){
                            // Log.e("Log j", j +"");

                            if(!list_viewer.contains(id)) {
                                list_viewer.add(new Viewer(tempDetails.getLiveViewers().get(j).getUserName(),
                                        tempDetails.getLiveViewers().get(j).getUserImage(),
                                        tempDetails.getLiveViewers().get(j).getUserId(), "Send"));
                            }
                        }
                    }

                    viewersList.addAll(tempDetails.getLiveViewers());

                    if(viewersList.size()<=3){
                        tempViewList.addAll((viewersList));
                        viewerListAdapter.notifyDataSetChanged();
                    }else {
                        tempViewList.addAll(viewersList.subList(0,3));
                        viewerListAdapter.notifyDataSetChanged();
                    }


                    //viewerListAdapter.notifyDataSetChanged();
                    txtViewCountTwo.setText(tempDetails.getWatchCount() != null ? tempDetails.getWatchCount() : "");
                    // setBottomDialogUI(tempDetails);

                    try{
                        bottomViewerCount.setText(viewersList.size()+"");
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }
            });
        }
    };

    private final Emitter.Listener _streamBlocked = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            JSONObject data = (JSONObject) args[0];
            // Log.i(TAG, "_streamBlocked: " + data);
            try {
                Thread.sleep(3000);
            }
            catch (Exception e){
                e.getLocalizedMessage();
            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    unSubscribeStream();
                    Toast.makeText(getApplicationContext(), getString(R.string.your_broadcast_deactivated_by_admin), Toast.LENGTH_SHORT).show();
                }
            });
        }
    };

    private void getStreamInfo(String streamName) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (mSocket.connected()) {
                //   Log.e(TAG, "getStreamInfo: " + new Gson().toJson(jsonObject));
                mSocket.emit(StreamConstants.TAG_GET_STREAM_INFO, jsonObject);
            }
        } catch (JSONException e) {
            //   Log.d(TAG, "getStreamInfo: error=> " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void unSubscribeStream() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID,GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (mSocket.connected()) {
                mSocket.emit(StreamConstants.TAG_UNSUBSCRIBE_STREAM, jsonObject);
            }
        } catch (JSONException e) {

            e.printStackTrace();
        }
    }

    private void requestData(String host) {
        if(GetSet.getUserId()!= host){
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put(Constants.USER_TYPE, user_type);
                jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
                jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
                jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
                jsonObject.put(Constants.TAG_TYPE, "requestdata"); //gift
                jsonObject.put("host_id", host);
                Log.e(TAG, "request data params: " + jsonObject);
                if (mSocket.connected()) {
                    mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
                }
            } catch (JSONException e) {
                //   Log.e(TAG, "request: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void getGemData(String userId) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(Constants.TAG_USER_ID, userId);
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
            jsonObject.put(Constants.TAG_TYPE, "getgemdata"); //gift
            */
/* jsonObject.put("host_id", hostId);*//*

            jsonObject.put("host_id", GetSet.getUserId());
            int myindex = liveUsersList.indexOf(GetSet.getUserId());

            jsonObject.put("gem", gemsUpdatearray.get(myindex));
            Log.e(TAG, "gem data params: " + jsonObject);
            if (mSocket.connected()) {
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            Log.e(TAG, "request: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void subscribeStream() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.USER_TYPE, user_type);
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE,GetSet.getImageUrl());
            //  Log.e(TAG, "subscribeStream params: " + jsonObject);
            if (mSocket.connected()) {
                //  Log.e(TAG, "subscribeStream params if: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SUBSCRIBE_STREAM, jsonObject);
            }
        } catch (JSONException e) {
            // Log.e(TAG, "subscribeStream: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendUserJoined() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_STREAM_JOINED);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.put(Constants.TAG_USER_IMAGE,GetSet.getImageUrl());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration+"");
            if (mSocket.connected()) {
                //   Log.d(TAG, "sendUserJoined: " + new Gson().toJson(jsonObject));
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
                requestData(hostId);
            }
        } catch (JSONException e) {
            // Log.e(TAG, "sendUserJoined: " + e.getMessage());
            e.printStackTrace();
        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Log.d(TAG, "run: enter");
                getStreamInfo(streamName);
            }
        }, 1000);
    }

    private void sendGiftMessage(HashMap<String, String> map) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("host_id",hostId);
            jsonObject.put(Constants.TAG_TYPE, map.get(Constants.TAG_TYPE)); //gift
            jsonObject.put(Constants.TAG_USER_ID, map.get(Constants.TAG_USER_ID));
            jsonObject.put(Constants.TAG_USER_NAME, map.get(Constants.TAG_USER_NAME));
            jsonObject.put(Constants.TAG_USER_IMAGE, map.get(Constants.TAG_USER_IMAGE));
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, map.get(StreamConstants.TAG_STREAM_NAME));
            jsonObject.put(Constants.TAG_GIFT_ID, map.get(Constants.TAG_GIFT_ID));
            jsonObject.put(Constants.TAG_GIFT_TITLE, map.get(Constants.TAG_GIFT_TITLE));
            jsonObject.put(Constants.TAG_GIFT_ICON, map.get(Constants.TAG_GIFT_ICON));
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration);
            jsonObject.put("selected_user_name",selected_userName_forGift);
            jsonObject.put(Constants.TAG_GIFT_TO, selected_userId_forGift); // newly added
            jsonObject.put("gift_totalearning",total_price);
            jsonObject.put("icon_typegift",icon_type);
            jsonObject.put("gift_count",touch_count);
            jsonObject.put("gems_count",(total_price/touch_count));
            jsonObject.put("gems_earnings", (total_price/touch_count)+"");
         */
/*   jsonObject.put("gift_count",1);
            jsonObject.put("gems_count",(total_price/1));
            jsonObject.put("gems_earnings", (total_price/1)+"");*//*

            Log.e(TAG, "run:before "+gemsUpdatearray);
            int hostindex=liveUsersList.indexOf(selected_userId_forGift);
            int gemupdate=Integer.valueOf(total_price)+gemsUpdatearray.get(hostindex);
            gemsUpdatearray.set(hostindex,gemupdate);
            Log.e(TAG, "run:after "+gemsUpdatearray);
            updateGemView();
            // total_price = 0;
            if(icon_type.equals("svga")){
                jsonObject.put("svgatype_url",svga_file);
            }else if(icon_type.equals("html")){
                jsonObject.put("gft_html_icon",html_video_file);
                jsonObject.put("gft_html_wav",html_audio_file);
                jsonObject.put("svgatype_url","icon_typegift");
            }else{
                jsonObject.put("svgatype_url","icon_typegift");
            }
            Log.e(TAG, "sendreturnGiftMessage: " + jsonObject);
            if (mSocket.connected()) {
                Log.e(TAG, "sendGiftMessage: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
                getStreamInfo(streamName);
            }
            // finalGiftPosition = -1;
        } catch (JSONException e) {
            //  Log.e(TAG, "sendGiftMessage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void startLottieAnimate(){
        handler = new Handler();
        removeLayoutRunnable = new Runnable() {
            @Override
            public void run() {
                if(new_count == clickCount){
                    sendGift(finalGiftPosition);
                    relative_lottie_view.setVisibility(View.GONE);
                    lottieCountDown.setVisibility(GONE);
                }else if(clickCount > new_count){
                    relative_lottie_view.setVisibility(View.GONE);
                    lottieCountDown.setVisibility(GONE);
                }
            }
        };
        startTimer();
    }

    public void getStreamDetails() {
        Call<StreamDetails> call3 = apiInterface.getStreamDetails(SharedPref.getString(SharedPref.AUTH_TOKEN,""),GetSet.getUserId(), streamName);
        call3.enqueue(new Callback<StreamDetails>() {
            @Override
            public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                if (response.isSuccessful()) {
                    Log.e(TAG, "Stream details : " + new Gson().toJson(response.body()));
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        streamData = response.body();
                        textView_likecount.setText(streamData.getLikes()+"");
                        if (!streamData.getType().equals(Constants.TAG_LIVE)) {
                            finish();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<StreamDetails> call, Throwable t) {
                call.cancel();
                //  Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });

    }

    private void addComment(HashMap<String, String> map) {
        commentList.add(map);
        commentsAdapter.notifyItemInserted(commentList.size() - 1);
        rv_comments.scrollToPosition(commentList.size() - 1);
    }


    private final String[] mRequiredPermissions = new String[]{
            CAMERA,
            RECORD_AUDIO,
            WRITE_EXTERNAL_STORAGE
    };
    private static final int PERMISSIONS_REQUEST_CODE = 0x1;
    private static final int PERMISSIONS_REQUEST_CODE_STORAGE = 0x2;
    boolean mPermissionsGranted = false;
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case PERMISSIONS_REQUEST_CODE: {
                mPermissionsGranted = true;
                // Check the result of each permission granted
                for (int grantResult : grantResults) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        mPermissionsGranted = false;
                        break;
                    }
                }
                if (mPermissionsGranted) {
                    initView();
                    initSocket();
                    //  initWebRTCClient(streamName);
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (shouldShowRequestPermissionRationale(CAMERA) &&
                                shouldShowRequestPermissionRationale(RECORD_AUDIO) &&
                                shouldShowRequestPermissionRationale(MODIFY_AUDIO_SETTINGS)) {
                            requestPermissions(permissions, PERMISSIONS_REQUEST_CODE);
                        } else {
                            Intent intent = new Intent( Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:" + getApplication().getPackageName()));
                            intent.addCategory(Intent.CATEGORY_DEFAULT);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            App.makeToast(getString( R.string.camera_microphone_permission_error));
                            finish();
                        }
                    }
                }

            }
            break;
            case PERMISSIONS_REQUEST_CODE_STORAGE:

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (shouldShowRequestPermissionRationale(CAMERA) && shouldShowRequestPermissionRationale(READ_MEDIA_AUDIO) && shouldShowRequestPermissionRationale(READ_MEDIA_IMAGES)&& shouldShowRequestPermissionRationale(READ_MEDIA_AUDIO) && shouldShowRequestPermissionRationale(READ_MEDIA_VIDEO)) {
                        requestPermissions(permissions, PERMISSIONS_REQUEST_CODE_STORAGE);
                    }
                } else if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED && grantResults[1] == PackageManager.PERMISSION_GRANTED ) {

                } else {
                    // Permissions have been denied, handle accordingly (e.g., show an error message)
                }
                break;
        }
    }

    //Gifts section - starting point//
    //Select the gift
    //then select the user which you send gift
    //then select send button -
    //now call _sendGift socket
    //received listener response from _giftStatus socket
    //Now call sendMsg socket with type "gift"
    //again you will get respone from _msgReceived socket
    LinearLayout linear_gift_layout,lay_gift_slection;
    RecyclerView recycler_gifts;
    TextView tv_gift_name,tv_send_gift, tv_gift_count;
    private int ITEM_LIMIT = 8;
    List<Gift> tempGiftList = new ArrayList<>();

    List<Integer> gemsUpdatearray=new ArrayList();
    GiftAdapter giftAdapter;
    */
/*    private LinearLayoutManager giftsLayoutManager;*//*

    private GridLayoutManager giftsLayoutManager;

    public void openGiftDialog(String from_where) {

        touch_count = 0;
        gift_price = 0;
        clickCount = 1;
        new_count = 0;
        finalGiftPosition = -1;
        total_price = 0;
        tv_lottie_count.setText(clickCount +"");

        View bottomSheet = getLayoutInflater().inflate(R.layout.mls_layout_send_gift, null);
        bottomDialogForGift = new BottomSheetDialog(MLSActivityNew.this, R.style.BottomHashTagDialogNew); // Style here
        bottomDialogForGift.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;

        linear_gift_layout = bottomSheet.findViewById(R.id.linear_gift_layout);
        recycler_gifts = bottomSheet.findViewById(R.id.recycler_gifts);
        lay_gift_slection = bottomSheet.findViewById(R.id.lay_gift_slection);
        tv_gift_name = bottomSheet.findViewById(R.id.tv_gift_name);
        tv_gift_count = bottomSheet.findViewById(R.id.tv_gift_count);
        tv_send_gift = bottomSheet.findViewById(R.id.tv_send_gift);
        linear_gift_layout.setVisibility(VISIBLE);

     */
/*   if(!userId.equals(selected_userId_forGift)){
            bottomDialogForGift.show();
        }*//*

        bottomDialogForGift.show();
   */
/*
      tv_send_gift.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                relative_lottie_view.setVisibility(VISIBLE);
                lottieCountDown.setVisibility(VISIBLE);
                try {
                    bottomDialogForGift.dismiss();
                } catch (Exception e) {
                    e.printStackTrace();
                    bottomDialogForGift.dismiss();
                }

                if(finalGiftPosition == -1){
                    Toast.makeText(MLSActivityNew.this,getString(R.string.text_select_gift),Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    Log.e(TAG,"selected name :" + selected_userName_forGift +"," +selected_userId_forGift);
                    sendGift(finalGiftPosition);
                }

            }
        });*//*


        loadItems();

    }

    private void loadItems() {
        */
/*Set Array list by 8*//*

        ITEM_LIMIT = AdminData.giftList.size();
        int start = 0 * ITEM_LIMIT;
        int end = start + (ITEM_LIMIT - 1);
        */
/* Set last index *//*


        //  Log.e("GiftSize :", AdminData.giftList.size() +"test");
        if (end > AdminData.giftList.size()) {
            end = AdminData.giftList.size() - 1;
        } else if (AdminData.giftList.size() <= end) {
            end = AdminData.giftList.size() - 1;
        }
        loadGifts(start, end);
    }

    private void loadGifts(int start, int end) {

        tempGiftList = new ArrayList<>();
        */
/*tempGiftList used only for display, For send AdminData.giftList used*//*

        for (int i = start; i <= end; i++) {
            tempGiftList.add(AdminData.giftList.get(i));
        }


        giftAdapter = new GiftAdapter(MLSActivityNew.this, tempGiftList);
        giftsLayoutManager = new GridLayoutManager(this, 4, GridLayoutManager.VERTICAL, false);
        recycler_gifts.setLayoutManager(giftsLayoutManager);
        recycler_gifts.setAdapter(giftAdapter);
        giftAdapter.notifyDataSetChanged();

    }

    int touch_count = 0, new_touch_count = 0, total_price = 0, gift_price = 0;
    public class GiftAdapter extends RecyclerView.Adapter {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;
        private List<Gift> giftList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;
        int row_index = -1;

        public GiftAdapter(Context context, List<Gift> giftList) {
            this.context = context;
            this.giftList = giftList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_gifts, parent, false);
                viewHolder = new MyViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                final Gift gift = giftList.get(position);

                ((MyViewHolder) holder).progressBar.setVisibility(View.INVISIBLE);
                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);
               */
/*Log.e(TAG,"IMAGE URL GIF" +  gift.getGiftIcon());
                Log.e(TAG,"GIFT PRICE" + gift.getGiftGems());*//*



            */
/*    ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        if( selected_gift_id == position){
                            touch_count ++;
                            total_price = gift.getGiftGems() * touch_count;
                            tv_gift_name.setText(gift.getGiftTitle());
                            tv_gift_count.setText(touch_count+"");
                          //  ((MyViewHolder) holder).txtSendGft.setVisibility(VISIBLE);
                        }else {
                            selected_gift_id = position;
                            touch_count = 1;
                            total_price = gift.getGiftGems() * touch_count;
                            tv_gift_name.setText(gift.getGiftTitle());
                            tv_gift_count.setText(touch_count+"");
                          //((MyViewHolder) holder).txtSendGft.setVisibility(VISIBLE);
                        }
                        icon_type = gift.getIconType();
                        if(icon_type.equals("svga")){
                            svga_file = gift.getGftSvgaIcon();
                            Log.e(TAG,"svga_file : " + svga_file +"test");
                        }else if(icon_type.equals("html")){
                           html_video_file = gift.getGftHtmlIcon();
                           html_audio_file = gift.getGft_html_wav();
                        }
                        giftPosition = position;
                        row_index  = giftPosition;
                        notifyDataSetChanged();
                        finalGiftPosition = giftPosition;
                        Log.e(TAG,"finalGiftPosition : " + finalGiftPosition +"test");
                        lay_gift_slection.setVisibility(VISIBLE);

                    }
                });*//*


                ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        selected_gift_id = position;
                        touch_count = 1;
                        gift_price = gift.getGiftGems();
                        total_price = gift.getGiftGems() * 1;
                        tv_gift_name.setText(gift.getGiftTitle());
                        tv_gift_count.setText(touch_count+"");

                        icon_type = gift.getIconType();
                        if(icon_type.equals("svga")){
                            svga_file = gift.getGftSvgaIcon();
                            Log.e(TAG,"svga_file : " + svga_file +"test");
                        }else if(icon_type.equals("html")){
                            html_video_file = gift.getGftHtmlIcon();
                            html_audio_file = gift.getGft_html_wav();
                        }

                        giftPosition = position;
                        row_index  = giftPosition;
                        notifyDataSetChanged();
                        finalGiftPosition = giftPosition;
                        Log.e(TAG,"finalGiftPosition : " + finalGiftPosition +"test");
                    }
                });

                ((MyViewHolder) holder).txtSendGft.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.e(TAG,"Send gift 1");
                        relative_lottie_view.setVisibility(VISIBLE);
                        lottieCountDown.setVisibility(VISIBLE);

                        try {
                            bottomDialogForGift.dismiss();
                        } catch (Exception e) {
                            e.printStackTrace();
                            bottomDialogForGift.dismiss();
                        }
                        if(finalGiftPosition == -1){
                            Toast.makeText(MLSActivityNew.this,getString(R.string.text_select_gift),Toast.LENGTH_SHORT).show();
                            return;
                        } else {
                            Log.e(TAG,"selected name :" + selected_userName_forGift +"," +selected_userId_forGift);
                            //  sendGift(finalGiftPosition);
                            // startLottieAnimate();

                            handler = new Handler();
                            removeLayoutRunnable = new Runnable() {
                                @Override
                                public void run() {
                                    Log.e(TAG,"click count : " + clickCount +"," + "new count : " +new_count );
                                    if(new_count == clickCount){
                                        sendGift(finalGiftPosition);
                                        relative_lottie_view.setVisibility(View.GONE);
                                        lottieCountDown.setVisibility(GONE);
                                    }else if(clickCount > new_count){
                                        sendGift(finalGiftPosition);
                                        relative_lottie_view.setVisibility(View.GONE);
                                        lottieCountDown.setVisibility(GONE);
                                    }
                                }
                            };
                            startTimer();
                        }
                    }
                });

                if(row_index == position){
                    ((MyViewHolder) holder).itemLay.setBackgroundResource(R.color.grey_decor);
                    ((MyViewHolder) holder).txtSendGft.setVisibility(VISIBLE);
                }else {
                    ((MyViewHolder) holder).itemLay.setBackgroundResource(R.color.transparent);
                    ((MyViewHolder) holder).txtSendGft.setVisibility(GONE);
                }

                Glide.with(MLSActivityNew.this)
                        .load(gift.getGiftIcon())
                        .apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.ALL))
                        .listener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                ((MyViewHolder) holder).progressBar.setVisibility(GONE);
                                ((MyViewHolder) holder).giftImage.setImageDrawable(context.getDrawable(R.drawable.gift_primary));
                                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                                ((MyViewHolder) holder).progressBar.setVisibility(GONE);
                                ((MyViewHolder) holder).giftImage.setImageDrawable(resource);
                                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);
                                return false;
                            }
                        }).apply(new RequestOptions().error(R.drawable.gift_primary))
                        .into(((MyViewHolder) holder).giftImage);
                //   Log.e(TAG,"price : " + gift.getGiftGems()+"");
                ((MyViewHolder) holder).txtGiftPrice.setText(gift.getGiftGems()+"");
                ((MyViewHolder) holder).txtGiftName.setText(gift.getGiftTitle()+"");
            } else if (holder instanceof FooterViewHolder) {
                FooterViewHolder footerHolder = (FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = giftList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.giftImage)
            ImageView giftImage;
            @BindView(R.id.txtGiftPrice)
            TextView txtGiftPrice;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;
            @BindView(R.id.progressBar)
            ProgressBar progressBar;
            @BindView(R.id.txtGiftName)
            TextView txtGiftName;
            @BindView(R.id.txt_send_gft)
            TextView txtSendGft;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }


            @OnClick(R.id.itemLay)
            public void onViewClicked() {
                giftPosition = getAdapterPosition();
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {

            @BindView(R.id.progressBar)
            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                ButterKnife.bind(this, parent);
            }
        }
    }

    private void startTimer(){
        handler.postDelayed(removeLayoutRunnable, 1000);
    }

    private void sendGift(int giftPosition) {
        final Gift gift = AdminData.giftList.get(giftPosition);
        JSONObject jsonObject = new JSONObject();
        total_price = gift_price * touch_count;
        try {
            jsonObject.put(Constants.TAG_GIFT_FROM, GetSet.getUserId());
            jsonObject.put(Constants.TAG_GIFT_TO, selected_userId_forGift); //who we are slected host/cohost
            jsonObject.put("selected_user_name",selected_userName_forGift);
            jsonObject.put(Constants.TAG_GIFT_ID, gift.getGiftId());
            jsonObject.put(Constants.TAG_GIFT_TITLE, gift.getGiftTitle());
            jsonObject.put(Constants.TAG_GIFT_ICON, gift.getGiftIcon());
            jsonObject.put("gems_earnings", gift.getGiftGems());
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration);
            jsonObject.put(Constants.TAG_GIFT_POSITION, finalGiftPosition+"");
            */
/*jsonObject.put(Constants.TAG_GEMS_COUNT, gift.getGiftGems());*//*

            jsonObject.put(Constants.TAG_GEMS_COUNT, total_price);
            jsonObject.put(Constants.TAG_USER_NAME,GetSet.getUserName()); // sender user name
            jsonObject.put(Constants.TAG_USER_IMAGE,GetSet.getImageUrl());
            jsonObject.put("icon_type",gift.getIconType());
            jsonObject.put("gift_count",total_price);
            jsonObject.put("host_id",hostId);
            jsonObject.put("touch_count",touch_count+"");
            Log.e(TAG, "sendGift: " + jsonObject);

            if (mSocket.connected()) {
                //Log.i(TAG, "sendGift: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_GIFT, jsonObject);

            }

        } catch (JSONException e) {
            // Log.e(TAG, "sendGift: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void openLiveViewers() {

        View bottomSheet = getLayoutInflater().inflate(R.layout.mls_layout_send_gift_toselector, null);
        bottomDialogViewers = new BottomSheetDialog(MLSActivityNew.this, R.style.Bottom_HashTagDialog); // Style here
        bottomDialogViewers.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
        bottomDialogViewers.show();
        tv_header_text = bottomSheet.findViewById(R.id.tv_header_text);
        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
            tv_header_text.setText("مشاهدون مباشرون");
        }else {
            tv_header_text.setText(getString(R.string.text_live_viewers));
        }

        recycler_viewers = bottomSheet.findViewById(R.id.recycler_cohost);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recycler_viewers.setLayoutManager(linearLayoutManager);
        viewersTestAdapter = new ViewersTestAdapter(this, list_viewer);
        recycler_viewers.setAdapter(viewersTestAdapter);
        recycler_viewers.setHasFixedSize(true);
        viewersTestAdapter.notifyDataSetChanged();
    }

    public class ViewersTestAdapter extends RecyclerView.Adapter<ViewersTestAdapter.MyViewHolder> {

        ArrayList<Viewer> viewersList;
        Context context;
        Random rnd;
        int row_index = -1;


        public ViewersTestAdapter(Context context, ArrayList<Viewer> viewersList) {
            this.viewersList = viewersList;
            this.context = context;
            rnd = new Random();
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate( R.layout.mls_item_live_user, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final Viewer viewer = viewersList.get(position);
            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            Glide.with(MLSActivityNew.this).load(viewer.getUser_image())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.mipmap.ic_launcher)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(holder.userImage);

            holder.txt_viewer_name.setText(viewer.getUser_name());
            holder.txt_invite_send.setText(viewer.getStatus());

            if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                holder.txt_invite_send.setText("يرسل");
            }else {
                holder.txt_invite_send.setText("Send");
            }

            holder.txt_invite_send.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    bottomDialogViewers.dismiss();
                    if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                        if(holder.txt_invite_send.getText().toString().equalsIgnoreCase("يرسل")) {
                            row_index = position;
                            list_viewer.get(position).setStatus("تم ارسال الطلب");
                            sendRequestAsCohost("host", viewer.getUser_name(), viewer.getUser_id(), position+"");
                            notifyDataSetChanged();
                        }else if(holder.txt_invite_send.getText().toString().equalsIgnoreCase("تم ارسال الطلب")){
                            Toast.makeText(MLSActivityNew.this, "طلب إرسال وانتظار الموافقة", Toast.LENGTH_SHORT).show();
                        }
                    }else{
                        if(holder.txt_invite_send.getText().toString().equalsIgnoreCase("Send")) {
                            row_index = position;
                            list_viewer.get(position).setStatus("Request Sent");
                            sendRequestAsCohost("host", viewer.getUser_name(), viewer.getUser_id(), position+"");
                            notifyDataSetChanged();
                        }else if(holder.txt_invite_send.getText().toString().equalsIgnoreCase("Request Sent")){
                            Toast.makeText(MLSActivityNew.this, getString(R.string.text_request_send), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

            if(row_index == position){
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    holder.txt_invite_send.setText("تم ارسال الطلب");
                    list_viewer.get(position).setStatus("تم ارسال الطلب");
                }else{
                    holder.txt_invite_send.setText("Request Sent");
                    list_viewer.get(position).setStatus("Request Sent");
                }
            }
        }

        @Override
        public int getItemCount() {

            return list_viewer.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            LinearLayout item_lay;
            ImageView userImage;
            TextView txt_viewer_name,txt_invite_send;

            public MyViewHolder(View view) {
                super(view);
                item_lay = view.findViewById(R.id.item_lay);
                userImage = view.findViewById( R.id.userImage);
                txt_viewer_name = view.findViewById( R.id.txt_viewer_name);
                txt_invite_send = view.findViewById( R.id.txt_invite_send);
            }
        }

    }

    public class ViewersAdapter extends RecyclerView.Adapter<ViewersAdapter.MyViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewersList;
        Context context;
        Random rnd;
        int row_index = -1;


        public ViewersAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewersList) {
            this.viewersList = viewersList;
            this.context = context;
            rnd = new Random();
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate( R.layout.mls_item_live_user, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final StreamDetails.LiveViewers viewer = viewersList.get(position);
            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            Glide.with(MLSActivityNew.this).load(viewer.getUserImage())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.mipmap.ic_launcher)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(holder.userImage);

            holder.txt_viewer_name.setText(viewer.getUserName());

            holder.txt_invite_send.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                        if(holder.txt_invite_send.getText().toString().equalsIgnoreCase("يرسل")) {
                            row_index = position;
                            sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), position+"");
                            holder.txt_invite_send.setText("تم ارسال الطلب");
                            notifyDataSetChanged();
                        }else if(holder.txt_invite_send.getText().toString().equalsIgnoreCase("تم ارسال الطلب")){
                            Toast.makeText(MLSActivityNew.this, "طلب إرسال وانتظار الموافقة", Toast.LENGTH_SHORT).show();
                        }
                    }else{
                        if(holder.txt_invite_send.getText().toString().equalsIgnoreCase(getString(R.string.text_send))) {
                            row_index = position;
                            sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), position+"");
                            holder.txt_invite_send.setText(getString(R.string.text_req_send));
                            notifyDataSetChanged();
                        }else if(holder.txt_invite_send.getText().toString().equalsIgnoreCase(getString(R.string.text_req_send))){
                            Toast.makeText(MLSActivityNew.this, getString(R.string.text_request_send), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

            if(row_index == position){
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    holder.txt_invite_send.setText("تم ارسال الطلب");
                }else {
                    holder.txt_invite_send.setText(getString(R.string.text_req_send));
                }

            }
        }

        @Override
        public int getItemCount() {

            int size = Integer.parseInt(txtViewCountTwo.getText().toString());
            if(size > 3){
                return 3;
            }else {
                return viewersList.size();
            }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            LinearLayout item_lay;
            ImageView userImage;
            TextView txt_viewer_name,txt_invite_send;

            public MyViewHolder(View view) {
                super(view);
                item_lay = view.findViewById(R.id.item_lay);
                userImage = view.findViewById( R.id.userImage);
                txt_viewer_name = view.findViewById( R.id.txt_viewer_name);
                txt_invite_send = view.findViewById( R.id.txt_invite_send);
            }
        }

    }


    LinearLayout bottomViewersLay,bottomTopLay;
    AppCompatTextView bottomViewerCount,txtBottomDuration, bottomLikesCount;
    RecyclerView bottomRecyclerView;
    BottomSheetDialog bottomCommentsDialog;
    RelativeLayout bottomDurationLay;
    private BottomListAdapter bottomListAdapter;
    private void initBottomViewersDialog() {
        View bottomSheet = getLayoutInflater().inflate( R.layout.dialog_bottom_viewers, null);
        bottomCommentsDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomCommentsDialog.setContentView(bottomSheet);

        bottomViewersLay = bottomSheet.findViewById( R.id.bottomViewersLay);
        bottomViewerCount = bottomSheet.findViewById( R.id.bottomViewerCount);
        bottomRecyclerView = bottomSheet.findViewById( R.id.bottomRecyclerView);
        bottomTopLay = bottomSheet.findViewById( R.id.bottomTopLay);
        txtBottomDuration = bottomSheet.findViewById( R.id.txtBottomDuration);
        bottomDurationLay = bottomSheet.findViewById( R.id.bottomDurationLay);
        bottomLikesCount = bottomSheet.findViewById(R.id.bottomLikesCount);

        bottomDurationLay.setVisibility(GONE);

        bottomListAdapter = new BottomListAdapter(this, viewersList);
        bottomRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bottomRecyclerView.setAdapter(bottomListAdapter);
        bottomRecyclerView.setHasFixedSize(true);
        bottomListAdapter.notifyDataSetChanged();

        bottomViewerCount.setText(viewersList.size()+"");

        bottomCommentsDialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
            View bottomSheet1 = dialog.findViewById( R.id.design_bottom_sheet);
            BottomSheetBehavior.from(bottomSheet1).setState(BottomSheetBehavior.STATE_EXPANDED);
            BottomSheetBehavior.from(bottomSheet1).setSkipCollapsed(true);
            BottomSheetBehavior.from(bottomSheet1).setHideable(true);
        });

        bottomCommentsDialog.setOnDismissListener(dialogInterface -> {
            BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
            View bottomSheet12 = dialog.findViewById( R.id.design_bottom_sheet);
            BottomSheetBehavior.from(bottomSheet12).setState(BottomSheetBehavior.STATE_COLLAPSED);
            BottomSheetBehavior.from(bottomSheet12).setSkipCollapsed(true);
            BottomSheetBehavior.from(bottomSheet12).setHideable(true);
        });
    }

    public class BottomListAdapter extends RecyclerView.Adapter<BottomListAdapter.MyViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewerList;
        Context context;
        Random rnd;

        public BottomListAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewerList) {
            this.viewerList = viewerList;
            this.context = context;
            rnd = new Random();
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate( R.layout.item_viewer, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final StreamDetails.LiveViewers viewer = viewerList.get(position);

            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            Glide.with(MLSActivityNew.this).load("" + viewer.getUserImage())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.mipmap.ic_launcher)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(holder.userImage);
            holder.colorImage.setBackgroundColor(color);
            holder.txtUserName.setText(viewer.getUserName());
            holder.mainLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                }
            });
        }

        @Override
        public int getItemCount() {
            return viewerList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            RoundedImageView colorImage;
            TextView txtUserName;
            RelativeLayout mainLay;

            public MyViewHolder(View view) {
                super(view);

                userImage = view.findViewById( R.id.userImage);
                colorImage = view.findViewById( R.id.colorImage);
                txtUserName = view.findViewById( R.id.txtUserName);
                mainLay = view.findViewById( R.id.mainLay);

            }
        }
    }


    private BottomSheetDialog bottomDialogForFollowerProfile;
    RoundedImageView otherProfileImage;
    AppCompatButton btn_follow_status;
    TextView txtName, txtId, txtFollowersCount, txtFollowingsCount;
    public void openFreindsProfileDialog(String userId) {

        //  if (bottomDialogForFollowerProfile == null) {
        View bottomSheet = getLayoutInflater().inflate(R.layout.mls_bottomsheet_follower_profile, null);
        bottomDialogForFollowerProfile = new BottomSheetDialog(MLSActivityNew.this, R.style.Bottom_HashTagDialog); // Style here
        bottomDialogForFollowerProfile.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;

        otherProfileImage = bottomSheet.findViewById(R.id.profileImage);
        btn_follow_status = bottomSheet.findViewById(R.id.btn_follow_status);
        txtName = bottomSheet.findViewById(R.id.txtName);
        txtId = bottomSheet.findViewById(R.id.txtId);
        txtFollowersCount = bottomSheet.findViewById(R.id.txtFollowersCount);
        txtFollowingsCount = bottomSheet.findViewById(R.id.txtFollowingsCount);

        ProfileRequest request = new ProfileRequest();
        request.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
        request.setProfileId(userId);
        Call<ProfileResponse> call = apiInterfaceforProfile.getProfile(request);

        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                ProfileResponse profile = response.body();
                if (profile.getStatus().equals(Constants.TAG_TRUE)) {

                    Glide.with(getApplicationContext())
                            .load(profile.getUserImage())
                            .error(R.drawable.default_profile_image)
                            .into(otherProfileImage);

                    txtId.setText(AppUtils.formatWord(profile.getBio()));
                    txtName.setText(profile.getName());
                    txtFollowersCount.setText("" + profile.getFollowers());
                    txtFollowingsCount.setText("" + profile.getFollowings());

                    // "follow": "false",
                    //if follow equals to false means, need to show "follow"
                    if (profile.getFollow().equals(Constants.TAG_TRUE)) {
                        btn_follow_status.setText(getString(R.string.unfollow));
                        btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_white));
                        btn_follow_status.setTextColor(getResources().getColor(R.color.colorPrimaryTexts));
                    } else {
                        btn_follow_status.setText(getString(R.string.follow));
                        btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_primary));
                        btn_follow_status.setTextColor(getResources().getColor(R.color.white));
                    }

                    btn_follow_status.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (profile.getBlockedByMe().equals(Constants.TAG_TRUE)) {
                                App.makeToast(getString(R.string.unblock_follow_description));
                            } else {
                                App.preventMultipleClick(btn_follow_status);
                                followUnFollowUser(userId, profile);
                            }
                        }
                    });

                    if (!userId.equalsIgnoreCase(GetSet.getUserId())) {
                        if (!bottomDialogForFollowerProfile.isShowing()) {
                            bottomDialogForFollowerProfile.show();
                        }
                    }
                } else {

                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                // Log.e(TAG,t.getMessage());
            }
        });

    }


    private void followUnFollowUser(String partnerId, ProfileResponse profileResponse) {
        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(partnerId);
            followRequest.setFollowerId(GetSet.getUserId());
            if (profileResponse.getFollow().equals(Constants.TAG_TRUE)) {
                followRequest.setType(Constants.TAG_UNFOLLOW_USER);
            } else {
                followRequest.setType(Constants.TAG_FOLLOW_USER);
            }
            Call<FollowResponse> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<FollowResponse>() {
                @Override
                public void onResponse(Call<FollowResponse> call, Response<FollowResponse> response) {
                    FollowResponse followResponse = response.body();
                    if (followResponse.getStatus().equals(Constants.TAG_TRUE)) {
                        if (followRequest.getType().equals(Constants.TAG_FOLLOW_USER)) {
                            profileResponse.setFollow("" + Constants.TAG_TRUE);
                            btn_follow_status.setText(getString(R.string.unfollow));
                            btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_white));
                            btn_follow_status.setTextColor(getResources().getColor(R.color.colorPrimaryTexts));
                        } else {
                            profileResponse.setFollow("" + Constants.TAG_FALSE);
                            btn_follow_status.setText(getString(R.string.follow));
                            btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_primary));
                            btn_follow_status.setTextColor(getResources().getColor(R.color.white));
                        }
                    }
                }

                @Override
                public void onFailure(Call<FollowResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }
    public void hideKeyboard(AppCompatActivity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
*/
