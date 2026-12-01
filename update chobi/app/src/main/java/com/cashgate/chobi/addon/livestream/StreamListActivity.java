package com.cashgate.chobi.addon.livestream;

import static android.Manifest.permission.BLUETOOTH_CONNECT;
import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.INTERNET;
import static android.Manifest.permission.MODIFY_AUDIO_SETTINGS;
import static android.Manifest.permission.READ_PHONE_STATE;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WAKE_LOCK;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;
import static android.os.Build.VERSION.SDK_INT;
import static com.cashgate.chobi.chobi.App.pauseExternalAudio;
import static com.cashgate.chobi.chobi.App.preventMultipleClick;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.StartLiveActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.SwipeLiveActivity;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.addon.livestream.external.avloading.AVLoadingIndicatorView2;
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamRequest;
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamResponse;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.addon.livestream.external.utils.Constants;
import com.cashgate.chobi.addon.livestream.external.utils.GetSet;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.addon.livestream.liveVideoPlayer.UserVideoActivity;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.BaseFragmentActivity;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.Okay_CancelCallback;
import com.cashgate.chobi.helper.PermissionsUtils;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.Util;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.CommonApi;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StreamListActivity extends BaseFragmentActivity implements View.OnClickListener {

    private static final String TAG = "StreamListActivity";

    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private FloatingActionButton btnAddStream;
    private LinearLayout nullLay;
    private AppCompatImageView nullImage;
    private TextView nullText, txtTitle;
    public static final String[] MANDATORY_PERMISSIONSFORANDROID12 = {MODIFY_AUDIO_SETTINGS,
            RECORD_AUDIO, INTERNET, CAMERA, WAKE_LOCK, BLUETOOTH_CONNECT, READ_PHONE_STATE};
    int currentPage = 0;
    private List<StreamDetails> streamLists = new ArrayList<>();
    private int visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold = 10;
    private GridLayoutManager mLayoutManager;
    private ApiInterface apiInterface;
    ProfileResponse profileResponse;
    private static final int PERMISSIONS_REQUEST_CODE = 0x1;
    private boolean mPermissionsGranted = false;
    private final String[] mRequiredPermissions = new String[]{
            CAMERA,
            RECORD_AUDIO,
            WRITE_EXTERNAL_STORAGE
    };

    private boolean isLoading = true;
    private String from;
    private Long selectedPosition;
    private List<Call<LiveStreamResponse>> liveStreamApiCall = new ArrayList<>();
    private Context context;
    private ActivityResultLauncher<String[]> gallerypermissionResult;
    private LiveStreamAdapter adapter;
    private ActivityResultLauncher<String[]> phonepermissionresult;

    SharedPreferences pref;
    SharedPreferences.Editor editor;

    String getstreamUrl;

    ImageView btnBack, btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stream_list);

        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        //for arabic
        LocaleManager.updateResources(StreamListActivity.this, LocaleManager.getLanguageCode(StreamListActivity.this));

        gallerypermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {

                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(StreamListActivity.this, x.getKey())) {
                                gallerypermissionResult.launch(result.keySet().toArray(new String[result.size()]));

                            } else {
                                /*PermissionsUtils.openPermissionDialogg(getApplicationContext(), new OkayCancelCallback() {
                                    @Override
                                    public void onOkayClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, ChatActivity.this.getString(R.string.storage_error));*/
                            }
                            break;
                        }
                    }
                }

            }
        });

        phonepermissionresult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {

                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    int i = 0;
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        i++;
                        Log.d(TAG, "onActivityResult: " + i);
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(StreamListActivity.this, x.getKey())) {
                                phonepermissionresult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                openPermissionDialog(context, new Okay_CancelCallback() {
                                    @Override
                                    public void onOkayClicked(Object o) {
                                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                        startActivity(i);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, context.getString(R.string.storage_error));
                            }
                            break;
                        }
                    }
                }

            }
        });

        context = this;
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);

        findViews();
        getFromIntent();
        initView();

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

//        ZEGOSDKManager.getInstance().initSDK(getApplication(), ZEGOSDKKeyCenter.appID, ZEGOSDKKeyCenter.appSign);
        //  ZEGOLiveStreamingManager.getInstance().addUserLoginListeners();
//        ZEGOLiveStreamingManager.getInstance().init();

        String userId = GetSet.getUserId();
        if (userId != null && !userId.isEmpty()) {
            signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (err, msg) -> {
                Log.e(TAG, "onClick: ::::::StreamList ZEGo login :::" + err + "::::" + msg);
            });
        }else{
            signInZEGOSDK(com.cashgate.chobi.model.GetSet.getUserId(), com.cashgate.chobi.model.GetSet.getUserName(), (err, msg) -> {
                Log.e(TAG, "onClick: ::::::StreamList ZEGo login :::" + err + "::::" + msg);
            });
        }



        CommonApi.getAppDefaultData(StreamListActivity.this);
    }

    public static void openPermissionDialog(Context mContext, Okay_CancelCallback callback, String description) {
        new AlertDialog.Builder(mContext)
                .setMessage("Enable Phone Permission")
                .setPositiveButton(mContext.getString(R.string.okay), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        callback.onOkayClicked("");
                        dialog.dismiss();
                    }
                })
                .setNegativeButton(mContext.getString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        callback.onCancelClicked("");
                        dialog.cancel();
                    }
                })
                .create()
                .show();
    }

    private void findViews() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerView = findViewById(R.id.recyclerView);
        btnAddStream = findViewById(R.id.btnAddStream);
        nullLay = findViewById(R.id.nullLay);
        nullImage = findViewById(R.id.nullImage);
        nullText = findViewById(R.id.nullText);

        btnBack = findViewById(R.id.btnBack);
        btnSettings = findViewById(R.id.btnSettings);


        btnBack.setVisibility(View.VISIBLE);
        btnSettings.setVisibility(View.GONE);

        //  btnSettings.setImageResource(R.drawable.profile_home);
        if(com.cashgate.chobi.model.GetSet.isLogged()) {
            initProfile();
        }
        //  text_test.setVisibility(View.GONE);

        btnBack.setOnClickListener(this);
        btnSettings.setOnClickListener(this);
        btnAddStream.setOnClickListener(this);
        Log.d(TAG, "findViews: ");
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        //Aug4 crash fixes
        if (!TextUtils.isEmpty(userID)) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        }


    }
    public void getProfile() {
        if (NetworkReceiver.isConnected()) {
            if (com.cashgate.chobi.model.GetSet.getUserId() != null) {
                ProfileRequest request = new ProfileRequest();
                request.setUserId(GetSet.getUserId());
                request.setProfileId(GetSet.getUserId());
                Call<ProfileResponse> call = apiInterface.getProfile(request);
                call.enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                        Log.e("Profile Response", new Gson().toJson(response.body()));
                        if(response.body() != null) {
                            ProfileResponse profile = response.body();

                            try{
                                if (profile != null){
                                    // crash log fixes
                                    if (profile.getStatus() != null && profile.getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                                        /* if (profile.getAllow_livestream().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE) || profile.getFollowers()>=AdminData.LIVE_ALLOW_COUNT){
                                         */
                                        if (profile.getAllow_livestream().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                                            checkAllowLiveStream(profile);
                                        } else {
                                            if (profile.getFollowers() >= AdminData.LIVE_ALLOW_COUNT) {
                                                checkAllowLiveStream(profile);
                                            } else {
                                                Toast.makeText(context, getString(R.string.only_people_with_more_than_100_followers_can_post_live, "" + AdminData.LIVE_ALLOW_COUNT), Toast.LENGTH_SHORT).show();
//                                  btnAddStream.setVisibility(View.GONE);
                                            }
                                        }

                          /*  if (profile.getFollowers()>=AdminData.LIVE_ALLOW_COUNT){
                                if (AdminData.is_livestream.equalsIgnoreCase("1")) {

                                    if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        if (ContextCompat.checkSelfPermission(StreamListActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(StreamListActivity.this, RECORD_AUDIO)
                                                != PackageManager.PERMISSION_GRANTED) {
                                            ActivityCompat.requestPermissions(StreamListActivity.this, new String[]{CAMERA, RECORD_AUDIO}, 100);
                                        } else if (ContextCompat.checkSelfPermission(StreamListActivity.this, BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                                            ActivityCompat.requestPermissions(StreamListActivity.this, new String[]{BLUETOOTH_CONNECT}, 100);
                                        } else {
                                            pauseExternalAudio(StreamListActivity.this);
                                            Intent stream = new Intent(context, StartLiveActivity.class);
                                            stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                            startActivity(stream)
;
                                        }
                                    }
                                    else if (SDK_INT >= Build.VERSION_CODES.S) {
                                        if (isPermissionsGranted(MANDATORY_PERMISSIONSFORANDROID12)) {
                                            Intent stream = new Intent(context, StartLiveActivity.class);
                                            stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                            startActivity(stream)
;
                                        } else {
                                            Toast.makeText(StreamListActivity.this, getString(R.string.read_phone_state_permission_forandroid12), Toast.LENGTH_LONG).show();
                                            request(MANDATORY_PERMISSIONSFORANDROID12);
                                        }
                                    } else if (SDK_INT >= Build.VERSION_CODES.M) {
                                        mPermissionsGranted = hasPermissions(StreamListActivity.this, mRequiredPermissions);
                                        if (!mPermissionsGranted) {
                                            ActivityCompat.requestPermissions(StreamListActivity.this, mRequiredPermissions, PERMISSIONS_REQUEST_CODE);
                                        } else {
                                            Intent stream = new Intent(context, StartLiveActivity.class);
                                            stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                            startActivity(stream)
;
                                        }
                                    } else {
                                        Intent stream = new Intent(context, StartLiveActivity.class);
                                        stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                        startActivity(stream)
;
                                    }
                                }else{
                                    Toast.makeText(context, getString(R.string.live_stream_service_unavailable), Toast.LENGTH_SHORT).show();
                                }
                            }else{
                                Toast.makeText(context, getString(R.string.only_people_with_more_than_100_followers_can_post_live,""+AdminData.LIVE_ALLOW_COUNT), Toast.LENGTH_SHORT).show();
                            }*/
                                    }

                                }
                            }catch (NullPointerException e){
                                e.printStackTrace();
                            }


                        }
                    }

                    @Override
                    public void onFailure(Call<ProfileResponse> call, Throwable t) {
                        t.printStackTrace();
                        Log.e(TAG, "onFailure: :::::::profile::::" + t.getMessage());
                    }
                });
            }
        }
    }


    private void checkAllowLiveStream(ProfileResponse profile) {
        if (AdminData.is_livestream.equalsIgnoreCase("1")) {

            if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(StreamListActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(StreamListActivity.this, RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(StreamListActivity.this, new String[]{CAMERA, RECORD_AUDIO}, 100);
                } else if (ContextCompat.checkSelfPermission(StreamListActivity.this, BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(StreamListActivity.this, new String[]{BLUETOOTH_CONNECT}, 100);
                } else {
                    pauseExternalAudio(StreamListActivity.this);
                    Intent stream = new Intent(context, StartLiveActivity.class);
                    stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(stream)
                    ;
                }
            } else if (SDK_INT >= Build.VERSION_CODES.S) {
                if (isPermissionsGranted(MANDATORY_PERMISSIONSFORANDROID12)) {
                    Intent stream = new Intent(context, StartLiveActivity.class);
                    stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(stream)
                    ;
                } else {
                    Toast.makeText(StreamListActivity.this, getString(R.string.read_phone_state_permission_forandroid12), Toast.LENGTH_LONG).show();
                    request(MANDATORY_PERMISSIONSFORANDROID12);
                }
            } else if (SDK_INT >= Build.VERSION_CODES.M) {
                mPermissionsGranted = hasPermissions(StreamListActivity.this, mRequiredPermissions);
                if (!mPermissionsGranted) {
                    ActivityCompat.requestPermissions(StreamListActivity.this, mRequiredPermissions, PERMISSIONS_REQUEST_CODE);
                } else {
                    Intent stream = new Intent(context, StartLiveActivity.class);
                    stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(stream)
                    ;
                }
            } else {
                Intent stream = new Intent(context, StartLiveActivity.class);
                stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(stream);
            }
        } else {
            Toast.makeText(context, getString(R.string.live_stream_service_unavailable), Toast.LENGTH_SHORT).show();
        }
    }

    private void initProfile() {
        if (com.cashgate.chobi.model.GetSet.getUserId() != null) {
            profileResponse = new ProfileResponse();
            profileResponse.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
            /*profileResponse.setLoginId(GetSet.getLoginId());*/
            profileResponse.setName(com.cashgate.chobi.model.GetSet.getName());
            profileResponse.setUserName(com.cashgate.chobi.model.GetSet.getUserName());
            profileResponse.setUserImage(com.cashgate.chobi.model.GetSet.getUserImage());
            profileResponse.setDob(com.cashgate.chobi.model.GetSet.getDob());
            profileResponse.setGender(com.cashgate.chobi.model.GetSet.getGender());
            /*profileResponse.setAge(GetSet.getAge());*/
            profileResponse.setFollowings(Integer.valueOf(com.cashgate.chobi.model.GetSet.getFollowingCount()));
            profileResponse.setFollowers(Integer.valueOf(com.cashgate.chobi.model.GetSet.getFollowersCount()));
            /*profileResponse.setLocation(GetSet.getLocation());
            profileResponse.setLoginId(GetSet.getLoginId());*/
            profileResponse.setAvailableGems(String.valueOf(com.cashgate.chobi.model.GetSet.getGems()));

            //   profileResponse.setAvailableGems(com.app.chobi.model.GetSet.getGems());
            profileResponse.setAvailableGifts(Integer.valueOf("" + com.cashgate.chobi.model.GetSet.getGifts()));
            profileResponse.setVideosCount(Integer.valueOf("" + com.cashgate.chobi.model.GetSet.getVideos()));
            /*profileResponse.setWatchedCount(GetSet.getVideosHistory());*/
            profileResponse.setPremiumMember(com.cashgate.chobi.model.GetSet.getPremiumMember());
            profileResponse.setPremiumExpiryDate(com.cashgate.chobi.model.GetSet.getPremiumExpiry());
            /*profileResponse.setPrivacyAge(GetSet.getPrivacyAge());*/
            /*profileResponse.setUserCanMessage(GetSet.geti());*/
            profileResponse.setBio(com.cashgate.chobi.model.GetSet.getBio());
            profileResponse.setLikes(com.cashgate.chobi.model.GetSet.getLikes());
            profileResponse.setAge(Integer.valueOf(com.cashgate.chobi.model.GetSet.getAge()));
            setProfile(profileResponse);
        }
    }


    private void getFromIntent() {
        /*  GetSet.setUserId("602bae83c241cdfb3a95248c");
        GetSet.setUserName("test raj");
        GetSet.setToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhY2N0X3Bob3RvIjoicHJvZmlsZV9pbWFnZS0xNjEzNDg4MDc1MjE3IiwiYWNjdF9saXZlIjoiMCIsImFjY3RfbWVtYmVyc2hpcCI6InN1YiIsImFjY3RfbG9jYXRpb24iOiJnbG9iYWwiLCJhY2N0X3N0YXR1cyI6MSwiYWNjdF9nZW1zIjo0MjkzLjc1LCJhY2N0X2dpZnRzIjowLCJhY2N0X2dpZnRfZWFybmluZ3MiOjAsImFjY3Rfc2hvd19hZ2UiOmZhbHNlLCJhY2N0X3Nob3dfY29udGFjdG1lIjpmYWxzZSwiYWNjdF9mb2xsb3dfYWxlcnQiOnRydWUsImFjY3RfY2hhdF9hbGVydCI6dHJ1ZSwiYWNjdF9hbGVydCI6ZmFsc2UsImFjY3RfZm9sbG93ZXJzX2NvdW50IjoxMSwiYWNjdF9mb2xsb3dpbmdzX2NvdW50IjoxLCJhY2N0X3N0cmVhbXMiOjMsImFjY3Rfd2F0Y2hlZF9jb3VudCI6MCwiYWNjdF91bnJlYWRfYnJvYWRjYXN0cyI6ZmFsc2UsImFjY3RfaW50ZXJlc3RzIjpbXSwidmlkZW9saWtlc19nb3QiOjIyLCJjb21tZW50X3ByaXZhY3kiOiJPZmYiLCJtZXNzYWdlX3ByaXZhY3kiOiJPZmYiLCJfaWQiOiI2MDJiYWU4M2MyNDFjZGZiM2E5NTI0OGMiLCJhY2N0X25hbWUiOiJBcnVuIiwiYWNjdF9hZ2UiOjE4LCJhY2N0X2JpcnRoZGF5IjoiMjAwMy0wMi0xNlQwMDowMDowMC4wMDBaIiwiYWNjdF9nZW5kZXIiOiJtYWxlIiwiYWNjdF91c2VybmFtZSI6IkFydW5fbXhBNGsiLCJhY2N0X2JpbyI6IkhUUyIsImFjY3RfZmFjZWJvb2tpZCI6IjIzOTkxNjg4NDcwNDQ2NzkiLCJhY2N0X21haWxpZCI6InNvY2lhbGFwcHNAaGl0YXNvZnQuY29tIiwiYWNjdF9yZWZlcnJhbF9jb2RlIjoiSDlMVUlSbkkiLCJhY2N0X21lbWJlcnNoaXBfdGlsbCI6IjIwMjEtMDMtMTZUMTM6MTA6MDYuOTY5WiIsImFjY3RfcGxhdGZvcm0iOiJhbmRyb2lkIiwiaWF0IjoxNjE0NDEzMjYzfQ.LhPN0YraC2Oj4_NBCnryLMl3ikmmTXNxymmiFE0RJks");
        GetSet.setImageUrl("profile_image-1613488075217");
        getstreamUrl = "rtmp://media.hitasoft.in/LiveApp/";
        editor.putString(StreamConstants.TAG_STREAM_BASE_URL, getstreamUrl);*/


        GetSet.setUserId(getIntent().getStringExtra(StreamConstants.TAG_USER_ID));
        GetSet.setUserName(getIntent().getStringExtra(StreamConstants.TAG_USER_NAME));
        GetSet.setToken(getIntent().getStringExtra(StreamConstants.TAG_TOKEN));
        GetSet.setImageUrl(getIntent().getStringExtra(StreamConstants.TAG_USER_IMAGE));
        getstreamUrl = getIntent().getStringExtra(StreamConstants.TAG_STREAM_BASE_URL);
        GetSet.setStream_base_url(getstreamUrl);

        Log.d(TAG, "getFromIntent: " + getstreamUrl);

    }

    private void initView() {
        nullImage.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.no_video));
        swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(this, R.color.colorPrimary), ContextCompat.getColor(this, R.color.colorPrimary));

        adapter = new LiveStreamAdapter(context, streamLists);
        mLayoutManager = new GridLayoutManager(context, 2);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setAdapter(adapter);

        adapter.notifyDataSetChanged();
        mLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.isPositionFooter(position) ? mLayoutManager.getSpanCount() : 1;
            }
        });

        swipeRefreshLayout.setOnRefreshListener(() -> {
            swipeRefreshLayout.setRefreshing(true);
            adapter.showLoading(false);
            streamLists.clear();
            adapter.notifyDataSetChanged();
            for (Call<LiveStreamResponse> liveStreamResponseCall : liveStreamApiCall) {
                liveStreamResponseCall.cancel();
            }
            liveStreamApiCall = new ArrayList<>();
            previousTotal = 0;
            currentPage = 0;
            totalItemCount = 0;
            visibleItemCount = 0;
            firstVisibleItem = 0;
            getLiveStreams(currentPage);
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(final RecyclerView recyclerView, final int newState) {
                super.onScrollStateChanged(recyclerView, newState);

            }

            @Override
            public void onScrolled(final RecyclerView rv, final int dx, final int dy) {
                visibleItemCount = recyclerView.getChildCount();
                totalItemCount = mLayoutManager.getItemCount();
                firstVisibleItem = mLayoutManager.findFirstVisibleItemPosition();
                if (dy > 0) {//check for scroll down
                    if (isLoading) {
                        if (totalItemCount > previousTotal) {
                            isLoading = false;
                            previousTotal = totalItemCount;
                            currentPage++;
                        }
                    }

                    if (!isLoading && (totalItemCount - visibleItemCount)
                            <= (firstVisibleItem + visibleThreshold)) {
                        // End has been reached
                        isLoading = true;
                        Log.i(TAG, "onScrolled: " + currentPage);
                        getLiveStreams(currentPage);
                    }
                }
            }
        });

        /*To load first ten items*/
        swipeRefresh(true);

    }

    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            previousTotal = 0;
            currentPage = 0;
            totalItemCount = 0;
            visibleItemCount = 0;
            firstVisibleItem = 0;
            getLiveStreams(currentPage);
        }
    }

    public void getLiveStreams(int offset) {
        if (NetworkReceiver.isConnected()) {
            nullLay.setVisibility(View.GONE);
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(true);
            }

            LiveStreamRequest request = new LiveStreamRequest();
            request.setUserId(SharedPref.getString(SharedPref.USER_ID, ""));
            request.setProfileId(SharedPref.getString(SharedPref.USER_ID, ""));
            request.setSortBy(StreamConstants.TAG_RECENT);
            request.setLimit("" + StreamConstants.MAX_LIMIT);
            request.setOffset("" + (StreamConstants.MAX_LIMIT * offset));
            request.setType(StreamConstants.TAG_LIVE);
            Log.e(TAG, "getLiveStreamsParams: " + new Gson().toJson(request));
            Call<LiveStreamResponse> call = apiInterface.getCurrentStreams(/*GetSet.getToken(),*/ request);
            liveStreamApiCall.add(call);
            call.enqueue(new Callback<LiveStreamResponse>() {
                @Override
                public void onResponse(Call<LiveStreamResponse> call, Response<LiveStreamResponse> response) {
                    Log.e(TAG, "getLiveStreamsRes: " + new Gson().toJson(response.body()));
                    try {
                        if (response.isSuccessful()) {
                            if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                nullLay.setVisibility(View.GONE);
//                            streamLists.clear();
                                streamLists.addAll(response.body().getResult());
                                streamName = response.body().getResult().get(0).getName();
                            } else if (response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast(getString(R.string.Account_block));
                                com.cashgate.chobi.model.GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(StreamListActivity.this).clearDB();
                                Intent logout = new Intent(StreamListActivity.this, MainActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(logout);
                            }
                        }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }

                    if (streamLists.size() == 0) {
                        nullImage.setImageResource(R.drawable.no_video);
                        nullText.setText(getString(R.string.no_videos));
                        nullLay.setVisibility(View.VISIBLE);
                    } else {
                        nullLay.setVisibility(View.GONE);
                    }

                    if (swipeRefreshLayout.isRefreshing()) {
                        swipeRefresh(false);
                        isLoading = true;
                    }
                    adapter.showLoading(false);
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onFailure(Call<LiveStreamResponse> call, Throwable t) {
                    call.cancel();
                    Log.e(TAG, "getLiveStreams: " + t.getMessage());
                    if (currentPage != 0)
                        currentPage--;
                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(false);
            } else {
                if (streamLists.size() == 0) {
                    nullLay.setVisibility(View.VISIBLE);
                    nullText.setText(getString(R.string.no_internet_connection));
                }
                swipeRefresh(false);
            }
        }
    }

    private void setProfile(ProfileResponse profile) {
        Glide.with(this)
                .load(profile.getUserImage())
                .error(R.drawable.profile_home)
                .placeholder(R.drawable.profile_home)
                .into(btnSettings);
    }

    Handler handler = new Handler();
    Runnable runnable;
    int delay = 5000;

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        try{
            String userId = GetSet.getUserId();
            if (userId != null && !userId.isEmpty()) {
                signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (err, msg) -> {
                    Log.e(TAG, "onClick: ::::::StreamList ZEGo login :::" + err + "::::" + msg);
                });
            }else{
                signInZEGOSDK(com.cashgate.chobi.model.GetSet.getUserId(), com.cashgate.chobi.model.GetSet.getUserName(), (err, msg) -> {
                    Log.e(TAG, "onClick: ::::::StreamList ZEGo login :::" + err + "::::" + msg);
                });
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        swipeRefreshLayout.setRefreshing(true);
        adapter.showLoading(false);
        streamLists.clear();
        adapter.notifyDataSetChanged();
        for (Call<LiveStreamResponse> liveStreamResponseCall : liveStreamApiCall) {
            liveStreamResponseCall.cancel();
        }
        liveStreamApiCall = new ArrayList<>();
        previousTotal = 0;
        currentPage = 0;
        totalItemCount = 0;
        visibleItemCount = 0;
        firstVisibleItem = 0;
        getLiveStreams(currentPage);
        CommonApi.getAppDefaultData(StreamListActivity.this);

    }

    String streamName, streamNamecompare;

    public void getLiveStreams() {
        if (NetworkReceiver.isConnected()) {
            LiveStreamRequest request = new LiveStreamRequest();
            request.setUserId(SharedPref.getString(SharedPref.USER_ID, ""));
            request.setProfileId(SharedPref.getString(SharedPref.USER_ID, ""));
            request.setSortBy(StreamConstants.TAG_RECENT);
            request.setLimit("" + StreamConstants.MAX_LIMIT);
            request.setOffset("" + (StreamConstants.MAX_LIMIT * 0));
            request.setType(StreamConstants.TAG_LIVE);
            Log.e(TAG, "getLiveStreamsParams: " + new Gson().toJson(request));
            Call<LiveStreamResponse> call = apiInterface.getCurrentStreams(/*GetSet.getToken(),*/ request);
            liveStreamApiCall.add(call);
            call.enqueue(new Callback<LiveStreamResponse>() {
                @Override
                public void onResponse(Call<LiveStreamResponse> call, Response<LiveStreamResponse> response) {
                    Log.e(TAG, "getLiveStreamsRes: " + new Gson().toJson(response.body()));
                    if (response.isSuccessful()) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            if (response.body().getResult().size() > 0) {
                                Log.e(TAG, response.body().getResult().get(0).getName());
                                if (streamName != null && !streamName.equals(response.body().getResult().get(0).getName())) {
                                    swipeRefreshLayout.setRefreshing(true);
                                    adapter.showLoading(false);
//                                    streamLists.clear();
                                    adapter.notifyDataSetChanged();
                                    for (Call<LiveStreamResponse> liveStreamResponseCall : liveStreamApiCall) {
                                        liveStreamResponseCall.cancel();
                                    }
                                    liveStreamApiCall = new ArrayList<>();
                                    previousTotal = 0;
                                    currentPage = 0;
                                    totalItemCount = 0;
                                    visibleItemCount = 0;
                                    firstVisibleItem = 0;
                                    getLiveStreams(currentPage);
                                }
                            }
                        }
                    }

                }

                @Override
                public void onFailure(Call<LiveStreamResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    public void deleteWatchHistory() {

    }

    @Override
    public void onClick(View view) {

        if (view.getId() == R.id.btnBack) {
            finish();
        }

        if (view.getId() == R.id.btnSettings) {
            Intent myVideos = new Intent(StreamListActivity.this, UserVideoActivity.class);
            myVideos.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(myVideos);

        } else if (view.getId() == R.id.text_test) {
            Intent myVideos = new Intent(StreamListActivity.this, UserVideoActivity.class);
            myVideos.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(myVideos);

        } else if (view.getId() == R.id.btnAddStream) {
            App.preventMultipleClick(view);
            getProfile();
        }
    }

    private void requestStoragePermissionss() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gallerypermissionResult.launch(PermissionsUtils.READ_STORAGE_camera_PERMISSION13);
        }
    }

    private static boolean hasPermissions(Context context, String[] permissions) {
        for (String permission : permissions)
            if (context.checkCallingOrSelfPermission(permission) != PackageManager.PERMISSION_GRANTED)
                return false;

        return true;
    }

    private void request(String[] permissions) {
        if (phonepermissionresult != null) {
            runOnUiThread(() -> phonepermissionresult.launch(permissions));
        } else {
            // Fallback if launcher not registered (e.g., lifecycle edge case)
            try {
                ActivityCompat.requestPermissions(StreamListActivity.this, permissions, PERMISSIONS_REQUEST_CODE);
            } catch (Exception ignore) {
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[],
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        mPermissionsGranted = true;
        if (requestCode == 100) {
            if (checkPermissions(permissions, StreamListActivity.this)) {
                //  ImagePicker.pickImage(this, getString(R.string.select_your_image));
            } else {
                if (shouldShowRationale(permissions, StreamListActivity.this)) {
                    ActivityCompat.requestPermissions(StreamListActivity.this, permissions, 100);
                } else {
                    Toast.makeText(getApplicationContext(), getString(R.string.need_publish_permission_to_access), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivityForResult(intent, 100);
                }
            }
        }
        switch (requestCode) {
            case PERMISSIONS_REQUEST_CODE: {
                if (hasPermissions(this, mRequiredPermissions)) {

                } else {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                            Manifest.permission.CAMERA) ||
                            ActivityCompat.shouldShowRequestPermissionRationale(this,
                                    Manifest.permission.MODIFY_AUDIO_SETTINGS) ||
                            ActivityCompat.shouldShowRequestPermissionRationale(this,
                                    Manifest.permission.RECORD_AUDIO)) {

                    } else {
                        new AlertDialog.Builder(StreamListActivity.this)
                                .setTitle(R.string.permission)
                                .setMessage(getString(R.string.app_doesnot_work_without_permissions))
                                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {

                                        try {
                                            //Open the specific App Info page:
                                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                            intent.setData(Uri.parse("package:" + getApplicationContext().getPackageName()));
                                            startActivity(intent);

                                        } catch (ActivityNotFoundException e) {
                                            //e.printStackTrace();

                                            //Open the generic Apps page:
                                            Intent intent = new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
                                            startActivity(intent);

                                        }
                                    }
                                })
                                .show();
                    }
                }
            }
        }
    }

    private boolean checkPermissions(String[] permissionList, StreamListActivity activity) {
        boolean isPermissionsGranted = false;
        for (String permission : permissionList) {
            if (ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_GRANTED) {
                isPermissionsGranted = true;
            } else {
                isPermissionsGranted = false;
                break;
            }
        }
        return isPermissionsGranted;
    }

    private boolean shouldShowRationale(String[] permissions, StreamListActivity activity) {
        boolean showRationale = false;
        for (String permission : permissions) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)) {
                showRationale = true;
            } else {
                showRationale = false;
                break;
            }
        }
        return showRationale;
    }


    public boolean isPermissionsGranted(String[] permissions) {
        boolean isGranted = false;
        for (String permission : permissions) {
            if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                isGranted = false;
                break;
            } else {
                isGranted = true;
            }
        }
        return isGranted;
    }


    //Changes By Prakash
    public class LiveStreamAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;

        private List<StreamDetails> streamLists;
        private boolean showLoading = false;
        private final Context context;

        public LiveStreamAdapter(Context context, List<StreamDetails> streamLists) {
            this.context = context;
            this.streamLists = streamLists != null ? streamLists : new ArrayList<>();
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_addon, parent, false);
                return new MyViewHolder(itemView);
            } else {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livestreaming_progress, parent, false);
                return new LoadingViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull final RecyclerView.ViewHolder viewHolder, final int position) {
            if (getItemViewType(position) == VIEW_TYPE_FOOTER) {
                return; // no binding needed
            }

            if (position >= streamLists.size()) {
                Log.w("LiveStreamAdapter", "Invalid position: " + position + " >= list size: " + streamLists.size());
                return;
            }

            final StreamDetails stream = streamLists.get(position);
            MyViewHolder holder = (MyViewHolder) viewHolder;

            holder.txtTitle.setText(stream.getTitle());
            Glide.with(context).load(stream.getPublisherImage())
                    .apply(new RequestOptions().placeholder(R.mipmap.ic_launcher))
                    .into(holder.imageThumbnail);

            if ("live".equals(stream.type)) {
                holder.txtDuration.setVisibility(View.GONE);
                holder.txtLive.setVisibility(View.VISIBLE);
                if ("private".equalsIgnoreCase(stream.mode)) {
                    float newSize = 10f;
                    holder.txtLive.setTextSize(TypedValue.COMPLEX_UNIT_SP, newSize);
                    holder.txtLive.setText("single".equals(stream.streamType) ? "Pri Live" : "Pri " + stream.streamType);
                } else {
                    holder.txtLive.setText("single".equals(stream.streamType) ? "Live" : stream.streamType);
                }
            } else {
                holder.txtDuration.setVisibility(View.VISIBLE);
                holder.txtDuration.setText(stream.getPlayBackDuration());
                holder.txtLive.setVisibility(View.GONE);
            }

            holder.verified.setVisibility("1".equals(stream.getProfile_verified()) ? View.VISIBLE : View.GONE);
            holder.txtUserName.setText(stream.getPostedBy());

            try {
                holder.txtViewCount.setText(Util.formatNumberToAbbreviation(Long.parseLong(stream.getWatchCount())));
            } catch (Exception e) {
                holder.txtViewCount.setText("0");
            }

            holder.parentLay.setOnClickListener(view -> {
                pauseExternalAudio(context);
                if (StreamConstants.TAG_LIVE.equals(stream.type)) {
                    ZEGOLiveStreamingManager.getInstance().init();
                    signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (err, msg) -> {
                        Log.e("LiveStreamAdapter", "ZEGOSDK login: " + err + " - " + msg);
                    });

                    if ("false".equals(stream.streamblock)) {
                        if ("false".equals(stream.streamkickout)) {
                            Intent intent = new Intent(context, SwipeLiveActivity.class);
                            intent.putExtra("from", "viewer");
                            intent.putExtra("type", stream.streamType);
                            intent.putExtra("publisherName", stream.getPostedBy());
                            intent.putExtra(StreamConstants.TAG_TITLE, stream.getTitle());
                            intent.putExtra(StreamConstants.TAG_STREAM_NAME, stream.getName());
                            intent.putExtra(StreamConstants.TAG_INVITE_LINK, stream.getInviteLink());
                            intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                            intent.putExtra("hostId", stream.publisherId);
                            intent.putExtra("hostName", stream.postedBy);
                            intent.putExtra("hostImage", stream.publisherImage);
                            intent.putExtra("host", false);
                            intent.putExtra("liveID", stream.getName());
                            intent.putExtra("follow_sts", stream.getFollow());
                            intent.putExtra("host_level", stream.getUser_level());
                            intent.putExtra("last_gifted_date", stream.getLast_gifted_date());
                            intent.putExtra("profile_verified", stream.getProfile_verified());
                            intent.putExtra("main_stream_name", stream.getMainStreamName());

                            context.startActivity(intent);
                            ((Activity) context).finish();
                        } else {
                            Toast.makeText(context, context.getString(R.string.stream_kickOut_aleart), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(context, context.getString(R.string.stream_block_alert), Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Intent intent = new Intent(context, PlayerActivity.class);
                    intent.putExtra(StreamConstants.TAG_STREAM_DATA, stream);
                    intent.putExtra(Constants.TAG_FROM, StreamConstants.TAG_RECENT);
                    ((Activity) context).startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
                }
            });
        }

        private void pauseExternalAudio(Context context) {
            AudioManager manager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (manager != null && manager.isMusicActive()) {
                Constants.isExternalPlay = true;
                Intent i = new Intent("com.android.music.musicservicecommand");
                i.putExtra("command", "pause");
                context.sendBroadcast(i);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position)) {
                return VIEW_TYPE_FOOTER;
            }

            if (position >= streamLists.size()) {
                Log.w("LiveStreamAdapter", "Unexpected position for item view: " + position);
            }

            return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int size = streamLists != null ? streamLists.size() : 0;
            return showLoading ? size + 1 : size;
        }

        private boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
            notifyDataSetChanged(); // Refresh for footer visibility
        }

        public void updateList(List<StreamDetails> newList) {
            if (newList != null) {
                this.streamLists = new ArrayList<>(newList);
            } else {
                this.streamLists = new ArrayList<>();
            }
            notifyDataSetChanged();
        }

        public static class LoadingViewHolder extends RecyclerView.ViewHolder {
            AVLoadingIndicatorView2 progress;
            FrameLayout progressLay;

            public LoadingViewHolder(View view) {
                super(view);
                progress = view.findViewById(R.id.progress);
                progressLay = view.findViewById(R.id.progressLay);
            }
        }

        public static class MyViewHolder extends RecyclerView.ViewHolder {
            ImageView imageThumbnail, iconView, verified;
            TextView txtViewCount, txtDuration, txtLive, txtTitle, txtUserName;
            RelativeLayout statusLay, parentLay;
            LinearLayout layoutBackground;

            public MyViewHolder(View view) {
                super(view);
                imageThumbnail = view.findViewById(R.id.imageThumbnail);
                iconView = view.findViewById(R.id.iconView);
                verified = view.findViewById(R.id.verified);
                txtViewCount = view.findViewById(R.id.txtViewCount);
                txtDuration = view.findViewById(R.id.txtDuration);
                txtTitle = view.findViewById(R.id.txtTitle);
                txtUserName = view.findViewById(R.id.txtUserName);
                txtLive = view.findViewById(R.id.txtLive);
                parentLay = view.findViewById(R.id.parentLay);
                layoutBackground = view.findViewById(R.id.container_streamDetails);
            }
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == StreamConstants.DELETE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            if (selectedPosition != null) {
                streamLists.remove(selectedPosition.intValue());
                adapter.notifyItemRemoved(selectedPosition.intValue());
                adapter.notifyItemRangeChanged(selectedPosition.intValue(), (adapter.getItemCount() - selectedPosition.intValue()));
                selectedPosition = null;
            }
        }
    }


}
