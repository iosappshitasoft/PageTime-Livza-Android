package com.cashgate.chobi.chobi;

import static com.cashgate.chobi.chobi.App.pauseExternalAudio;
import static com.cashgate.chobi.chobi.App.preventMultipleClick;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.airbnb.lottie.LottieAnimationView;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.addon.livestream.PlayerActivity;
import com.cashgate.chobi.addon.livestream.external.avloading.AVLoadingIndicatorView2;
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamRequest;
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamResponse;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.livedata.MessageLiveModel;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.AdminMessageResponse;
import com.cashgate.chobi.model.ChatResponse;
import com.cashgate.chobi.model.GetSet;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatFragment extends BaseFragmentActivity implements AppWebSocket.WebSocketChannelEvents {
    LinearLayoutManager layoutManager;
    private static String TAG = ChatFragment.class.getSimpleName();
    ApiInterface apiInterface;
    private com.cashgate.chobi.addon.livestream.external.utils.ApiInterface apiInterfaces;

    ImageView btnBack;

    TextView txtTitle;
    TextView txtFriends;

    RecyclerView recyclerView;

    SwipeRefreshLayout swipeRefreshLayout;

    AdView adView;

    LottieAnimationView noDataImage;

    RecyclerView recyler_live;

    private Context mContext;
    LinearLayoutManager mLayoutManager;
    ChatAdapter adapter;
    private boolean isLoading = true;
    private int visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold = 20;
    int currentPage = 0, limit = 20;
    private DBHelper dbHelper;
    private MessageLiveModel liveModel;
    private List<ChatResponse> messageList = new ArrayList<>();
    Handler handler = new Handler();
    int delay = 15000; //milliseconds
    Runnable onlineRunnable = new Runnable() {
        @Override
        public void run() {
            if (NetworkReceiver.isConnected()) {
                try {
                    if (messageList.size() > 0) {
                        JSONObject jsonObject = new JSONObject();
                        JSONArray jsonArray = new JSONArray();
                        for (ChatResponse chatResponse : messageList) {
                            jsonObject.put(Constants.TAG_TYPE, Constants._ONLINE_LIST);
                            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                            if (chatResponse.getChatType() != null && !chatResponse.getChatType().equals(Constants.TAG_ADMIN)
                                    && !chatResponse.getBlockStatus())
                                jsonArray.put(chatResponse.getUserId());
                        }

                        jsonObject.put(Constants.TAG_USERS_LIST, jsonArray);
                        if (jsonArray.length() > 0) {
                            Logging.i(TAG, "getOnlineStatus: " + jsonObject);
                            AppWebSocket.getInstance(mContext).send(jsonObject.toString());
                        }

                    }
                } catch (JSONException e) {
                    Logging.e(TAG, "getOnlineStatus: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            handler.postDelayed(onlineRunnable, delay);
        }
    };
    private Observer<List<ChatResponse>> observer;

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }
/*
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }*/

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
      //  CommonFun.INSTANCE.changesStatusBarColor(this,true);
        setContentView(R.layout.fragment_chat);

        Window window = getWindow();

        // Set your status and nav bar color
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.surface_color));
        window.setNavigationBarColor(ContextCompat.getColor(this, R.color.surface_color));

        // Ensure light/dark icons based on background
        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(window, window.getDecorView());

        // For white icons on dark status bar
        insetsController.setAppearanceLightStatusBars(false);
        mContext = this;
//      ViewGroup rootView = (ViewGroup) inflater.inflate(
//                R.layout.fragment_chat, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(mContext).create(ApiInterface.class);
        apiInterfaces = ApiClient.INSTANCE.getClient(mContext).create(com.cashgate.chobi.addon.livestream.external.utils.ApiInterface.class);

        dbHelper = DBHelper.getInstance(mContext);
        liveModel = new ViewModelProvider(ChatFragment.this).get(MessageLiveModel.class);
        initView();
    }

    private void initView() {

        btnBack=findViewById(R.id.btnBack);
        txtTitle=findViewById(R.id.toolBarTitle);
        txtFriends=findViewById(R.id.recentLiveTV);
        recyclerView=findViewById(R.id.recyclerView);
        swipeRefreshLayout=findViewById(R.id.swipeRefreshLayout);
        adView=findViewById(R.id.adView);
        noDataImage=findViewById(R.id.noDataImage);
        recyler_live = findViewById(R.id.recyler_live);

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
//        btnBack.setVisibility(View.GONE);

        btnBack.setOnClickListener(v->{
            App.preventMultipleClick(v);
            finish();
        });

        liveStreamAdapter = new LiveStreamAdapter(mContext, streamLists);
        layoutManager = new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false);
        recyler_live.setLayoutManager(layoutManager);
        recyler_live.setAdapter(liveStreamAdapter);

        recyler_live.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                Log.e(TAG,"scrolled");
                // Check if the user scrolled to the end of the list
                if (!recyclerView.canScrollHorizontally(1)) {
                    // Load more data with the offset
                    currentPage_live ++;
                    getLiveStreams(currentPage_live);
                }
            }
        });



        swipeRefreshLayout.setBackgroundColor(getResources().getColor(R.color.colorWhite));
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);

        txtTitle.setText(getString(R.string.messages));

        adapter = new ChatAdapter(mContext);
        mLayoutManager = new LinearLayoutManager(mContext);

        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(adapter);
        adapter.notifyDataSetChanged();
        removeBlinkAnimationWhenNewItemAdded();

        observer = new Observer<List<ChatResponse>>() {
            @Override
            public void onChanged(List<ChatResponse> chatResponses) {
                /*if (chatResponses != null && chatResponses.size() == 0) {
                    noDataImage.setAnimationFromJson("no_data");
                    noDataImage.playAnimation();
                    noDataImage.setVisibility(View.VISIBLE);
                } else {
                    noDataImage.cancelAnimation();
                    noDataImage.setVisibility(View.GONE);
                }*/

                adapter.setData(chatResponses);
            }
        };

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getAdminMessages();
            }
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
                        getMessageList(currentPage);
                        isLoading = true;
                    }
                }
            }
        });
    }


    private void loadAd() {
        if (AdminData.isAdEnabled()) {
//            MobileAds.initialize(context, AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
            adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    super.onAdFailedToLoad(loadAdError);
                }

                @Override
                public void onAdOpened() {
                    // Code to be executed when an ad opens an overlay that
                    // covers the screen.
                }

                @Override
                public void onAdClicked() {
                    // Code to be executed when the user clicks on an ad.
                }

                @Override
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                }
            });
        }
    }

    public void getMessageList(int offset) {
        if (offset > 0) {
            adapter.showLoading(true);
        }
        if (liveModel != null) {
            liveModel.getRecentChats(limit, offset * 20).observe(ChatFragment.this, observer);
        }
        if (offset == 0) {
            getOnlineStatus();
        }
        if (swipeRefreshLayout.isRefreshing()) {
            swipeRefresh(false);
            isLoading = true;
        }
        adapter.showLoading(false);
    }

    @Override
    public void onResume() {
        super.onResume();
        getAdminMessages();
        streamLists.clear();
        getLiveStreams(0);
        AppWebSocket.setCallEvents(ChatFragment.this);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfileLoaded(String userId) {
        getMessageList(currentPage = 0);
    }

    public void getOnlineStatus() {
        handler.post(onlineRunnable);
    }

    private void getAdminMessages() {
        if (GetSet.getUserId() != null && GetSet.getCreatedAt() != null) {
            if (NetworkReceiver.isConnected()) {
                long lastTime = 0L;
                ChatResponse lastMessage;
                lastMessage = dbHelper.getLastAdminMessage();
                if (lastMessage != null && lastMessage.getCreatedAt() != null) {
                    lastTime = Long.parseLong(lastMessage.getCreatedAt());
                }
                Call<AdminMessageResponse> call = apiInterface.getAdminMessages(GetSet.getUserId(), Constants.TAG_ANDROID, GetSet.getCreatedAt(), lastTime);
                call.enqueue(new Callback<AdminMessageResponse>() {
                    @Override
                    public void onResponse(Call<AdminMessageResponse> call, Response<AdminMessageResponse> response) {
                        if (response.isSuccessful()) {
                            if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                for (AdminMessageResponse.MessageData messageData : response.body().getMessageData()) {
                                    if (messageData.getMsgPlatform()!=null){
                                        if (messageData.getMsgPlatform().equals(Constants.TAG_ANDROID)) {
                                            dbHelper.addAdminMessage(messageData);
                                            int unseenCount = dbHelper.getUnseenMessagesCount(GetSet.getUserId());
                                            unseenCount = unseenCount + 1;
                                            dbHelper.addAdminRecentMessage(messageData, unseenCount);
                                        }
                                    }

                                }
                            }
                        }
                        getMessageList(currentPage = 0);
                    }

                    @Override
                    public void onFailure(Call<AdminMessageResponse> call, Throwable t) {
                        call.cancel();
                        getMessageList(currentPage = 0);
                    }
                });
            } else {
                getMessageList(currentPage = 0);
                //Toasty.error(getContext(), getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(onlineRunnable);
        AppWebSocket.setCallEvents(null);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

   /* @Override
    public void onNetworkChanged(boolean isConnected) {
        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
        }
    }*/


  /*  public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnBack:
                App.preventMultipleClick(btnBack);
                // onBackPressed();
                break;
            case R.id.btnSettings:
                App.preventMultipleClick(btnSettings);
                break;
        }
    }*/

    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
    }

    @Override
    public void onWebSocketConnected() {

    }

    @Override
    public void onWebSocketMessage(String message) {
        JSONObject jsonObject = null;
        try {
            jsonObject = new JSONObject(message);
            String type = jsonObject.getString(Constants.TAG_TYPE);
            switch (type) {
                case Constants.TAG_lISTEN_TYPING:
                    liveModel.changeTypingStatus(jsonObject);
                    break;
                case Constants.TAG_ONLINE_LIST_STATUS:
                    JSONArray usersArray = jsonObject.getJSONArray(Constants.TAG_USERS_LIST);
                    liveModel.changeLiveStatus(usersArray);
                    break;
                case Constants.TAG_RECEIVE_CHAT:
                    liveModel.getRecents();
                    break;
                case Constants.TAG_OFFLINE_CHATS:
                    liveModel.getRecents();
                    break;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onWebSocketClose() {

    }

    @Override
    public void onWebSocketError(String description) {

    }


    public class ChatAdapter extends RecyclerView.Adapter {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_ADMIN = 1;
        private final int VIEW_TYPE_FOOTER = 2;
        private final Context context;

        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public ChatAdapter(Context context) {
            this.context = context;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_chat, parent, false);
                viewHolder = new MyViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_ADMIN) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_admin_message, parent, false);
                viewHolder = new AdminViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                ChatResponse chat = messageList.get(position);
                ((MyViewHolder) holder).iconPhoto.setVisibility(View.VISIBLE);
                if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_IMAGE)) {
                    ((MyViewHolder) holder).iconPhoto.setImageDrawable(context.getDrawable(R.drawable.image_placeholder));
                } else if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_MISSED)) {
                    ((MyViewHolder) holder).iconPhoto.setImageDrawable(context.getDrawable(R.drawable.missed));
                } else if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_LIVE)) {
                    ((MyViewHolder) holder).iconPhoto.setImageDrawable(context.getDrawable(R.drawable.my_video));
                } else {
                    ((MyViewHolder) holder).iconPhoto.setVisibility(View.GONE);
                }

                ((MyViewHolder) holder).iconOnline.setVisibility(chat.getOnlineStatus() ? View.VISIBLE : View.INVISIBLE);
//                ((MyViewHolder) holder).iconOnline.setImageDrawable(chat.getOnlineStatus() ? context.getDrawable(R.drawable.online) : null);

                if (chat.getTypingStatus() == null) {
                    ((MyViewHolder) holder).txtTyping.setVisibility(View.GONE);
                    ((MyViewHolder) holder).msgLay.setVisibility(View.VISIBLE);
                } else if (chat.getTypingStatus().equals(Constants.TAG_TYPING)) {
                    ((MyViewHolder) holder).txtTyping.setVisibility(View.VISIBLE);
                    ((MyViewHolder) holder).msgLay.setVisibility(View.INVISIBLE);
                } else {
                    ((MyViewHolder) holder).txtTyping.setVisibility(View.GONE);
                    ((MyViewHolder) holder).msgLay.setVisibility(View.VISIBLE);
                }
                Glide.with(context)
                        .load(chat.getUserImage())
                        .listener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                ((MyViewHolder) holder).profileImage.setImageDrawable(resource);
                                return false;
                            }
                        }).apply(new RequestOptions().error(R.mipmap.ic_launcher).placeholder(R.mipmap.ic_launcher).dontAnimate())
                        .into(((MyViewHolder) holder).profileImage);

                if (dbHelper.getUnseenMessagesCount(chat.getChatId()) > 0) {
                    ((MyViewHolder) holder).txtName.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                    ((MyViewHolder) holder).txtMessage.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                    ((MyViewHolder) holder).txtChatTime.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                } else {
                    ((MyViewHolder) holder).txtName.setTextColor(ContextCompat.getColor(context, R.color.colorWhite));
                    ((MyViewHolder) holder).txtMessage.setTextColor(ContextCompat.getColor(context, R.color.colorWhite));
                    ((MyViewHolder) holder).txtChatTime.setTextColor(ContextCompat.getColor(context, R.color.colorWhite));
                }
                Log.i(TAG, "onBindViewHolder: " + chat.getUserName());
                ((MyViewHolder) holder).txtName.setText(chat.getUserName());
                if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_MISSED)) {
                    ((MyViewHolder) holder).txtMessage.setText(getString(R.string.missed_call));
                } else if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_LIVE)) {
                    ((MyViewHolder) holder).txtName.setText(chat.getUserName());
                    ((MyViewHolder) holder).txtMessage.setText(getString(R.string.shared_a_stream));
                } else {
                    ((MyViewHolder) holder).txtMessage.setText(chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_IMAGE) ? getString(R.string.image) : chat.getMessage());
                }

                //Addon Voice Message and Emoji & Gif in chat
                if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_IMAGE)) {
                    ((MyViewHolder) holder).txtMessage.setText(chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_IMAGE) ? getString(R.string.image) : chat.getMessage());
                } else if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_AUDIO)) {
                    ((MyViewHolder) holder).txtMessage.setText(getString(R.string.audio));
                } else if (chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_GIF)) {
                    ((MyViewHolder) holder).txtMessage.setText(getString(R.string.gif));
                }

                if (TextUtils.isEmpty(("" + ((MyViewHolder) holder).txtMessage.getText()).trim())) {
                    ((MyViewHolder) holder).txtChatTime.setVisibility(View.GONE);
                } else {
                    ((MyViewHolder) holder).txtChatTime.setVisibility(View.VISIBLE);
                    ((MyViewHolder) holder).txtChatTime.setText(AppUtils.getTimeAgo(context, chat.getChatTime()));
                }

            } else if (holder instanceof AdminViewHolder) {
                ChatResponse chat = messageList.get(position);
                ((AdminViewHolder) holder).iconPhoto.setVisibility(chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_IMAGE) ? View.VISIBLE : View.GONE);
//                ((AdminViewHolder) holder).adminImage.setImageDrawable(context.getDrawable(R.mipmap.ic_launcher));
                Glide.with(context)
                        .load(context.getDrawable(R.mipmap.ic_launcher))
                        .apply(new RequestOptions().dontAnimate().error(R.mipmap.ic_launcher).placeholder(R.mipmap.ic_launcher))
                        .into(((AdminViewHolder) holder).adminImage);
                int count = dbHelper.getUnseenMessagesCount(chat.getChatId());
                if (count > 0) {
                    ((AdminViewHolder) holder).txtName.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                    ((AdminViewHolder) holder).txtMessage.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                    ((AdminViewHolder) holder).txtChatTime.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                } else {
                    ((AdminViewHolder) holder).txtName.setTextColor(ContextCompat.getColor(context, R.color.colorWhite));
                    ((AdminViewHolder) holder).txtMessage.setTextColor(ContextCompat.getColor(context, R.color.colorWhite));
                    ((AdminViewHolder) holder).txtChatTime.setTextColor(ContextCompat.getColor(context, R.color.colorWhite));
                }
                ((AdminViewHolder) holder).txtName.setText(chat.getUserName());
                ((AdminViewHolder) holder).txtMessage.setText(chat.getMessageType() != null && chat.getMessageType().equals(Constants.TAG_IMAGE) ? getString(R.string.image) : chat.getMessage());
                if (chat.getMessage() == null || chat.getMessage().equals("")) {
                    ((AdminViewHolder) holder).txtChatTime.setVisibility(View.INVISIBLE);
                } else {
                    ((AdminViewHolder) holder).txtChatTime.setVisibility(View.VISIBLE);
                    ((AdminViewHolder) holder).txtChatTime.setText(AppUtils.getTimeAgo(context, chat.getChatTime()));
                }

            } else if (holder instanceof FooterViewHolder) {
                FooterViewHolder footerHolder = (FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            else if (messageList.get(position).getChatType() != null && messageList.get(position).getChatType().equals(Constants.TAG_ADMIN))
                return VIEW_TYPE_ADMIN;
            else
                return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = messageList.size();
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

        public void setData(List<ChatResponse> newData) {
            /*if (messageList != null) {
                PostDiffCallback postDiffCallback = new PostDiffCallback(messageList, newData);
                DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(postDiffCallback);
                messageList.clear();
                messageList.addAll(newData);
                diffResult.dispatchUpdatesTo(adapter);
            } else {
                // first initialization
                messageList = newData;
            }*/

            messageList.clear();
            messageList.addAll(newData);
            adapter.notifyDataSetChanged();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {

            RoundedImageView profileImage;

            TextView txtName;

            TextView txtMessage;

            TextView txtChatTime;

            LinearLayout itemLay;

            ImageView iconPhoto;

            LinearLayout msgLay;

            TextView txtTyping;

            ImageView iconOnline;

            public MyViewHolder(View view) {
                super(view);
                itemLay = view.findViewById(R.id.itemLay);
                profileImage = view.findViewById(R.id.profileImage);
                txtName = view.findViewById(R.id.txtName);
                txtMessage = view.findViewById(R.id.txtMessage);
                txtChatTime = view.findViewById(R.id.txtChatTime);
                iconPhoto = view.findViewById(R.id.iconPhoto);
                msgLay = view.findViewById(R.id.msgLay);
                txtTyping = view.findViewById(R.id.txtTyping);
                iconOnline = view.findViewById(R.id.iconOnline);

                itemLay.setOnClickListener(v->{
                    App.preventMultipleClick(itemLay);
                    if (getAdapterPosition() != -1) {
                        Intent chatIntent = new Intent(mContext, ChatActivity.class);
                        chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        chatIntent.putExtra(Constants.TAG_PARTNER_ID, messageList.get(getAdapterPosition()).getUserId());
                        chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, messageList.get(getAdapterPosition()).getUserImage());
                        chatIntent.putExtra(Constants.TAG_PARTNER_NAME, messageList.get(getAdapterPosition()).getUserName());
                        startActivity(chatIntent);

                    }
                });
                profileImage.setOnClickListener(v->{
                      /*Intent profile = new Intent(context, OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_PARTNER_ID, messageList.get(getAdapterPosition()).getUserId());
                        profile.putExtra(Constants.TAG_PARTNER_NAME, messageList.get(getAdapterPosition()).getUserName());
                        profile.putExtra(Constants.TAG_PARTNER_IMAGE, messageList.get(getAdapterPosition()).getUserImage());
                        profile.putExtra(Constants.TAG_FROM, Constants.TAG_MESSAGE);
                        startActivity(profile);*/
                    if (getAdapterPosition() != -1) {
                        App.preventMultipleClick(profileImage);
                        Intent profile = new Intent(mContext, OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_ID, messageList.get(getAdapterPosition()).getUserId());
                        profile.putExtra(Constants.TAG_USER_IMAGE, messageList.get(getAdapterPosition()).getUserImage());
                        startActivity(profile);
                    }
                });

            }

        }

        public class AdminViewHolder extends RecyclerView.ViewHolder {

            ImageView adminImage;

            TextView txtName;

            ImageView iconPhoto;

            TextView txtMessage;

            LinearLayout msgLay;

            TextView txtChatTime;

            RelativeLayout contentLay;

            LinearLayout itemLay;

            public AdminViewHolder(View parent) {
                super(parent);
                itemLay = parent.findViewById(R.id.itemLay);
                adminImage = parent.findViewById(R.id.adminImage);
                contentLay = parent.findViewById(R.id.contentLay);
                txtName = parent.findViewById(R.id.txtName);
                msgLay = parent.findViewById(R.id.msgLay);
                iconPhoto = parent.findViewById(R.id.iconPhoto);
                txtMessage = parent.findViewById(R.id.txtMessage);
                txtChatTime = parent.findViewById(R.id.txtChatTime);

                itemLay.setOnClickListener(v->{
                    if (getAdapterPosition() != -1) {
                        App.preventMultipleClick(itemLay);
                        Intent chatIntent = new Intent(mContext, ChatActivity.class);
                        chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        chatIntent.putExtra(Constants.TAG_FROM, Constants.TAG_ADMIN);
                        chatIntent.putExtra(Constants.TAG_PARTNER_NAME, messageList.get(getAbsoluteAdapterPosition()).getUserName());
                        startActivity(chatIntent);
                    }
                });
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {


            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                progressBar = parent.findViewById(R.id.progressBar);
            }
        }
    }

    private void removeBlinkAnimationWhenNewItemAdded() {
        RecyclerView.ItemAnimator animator = recyclerView.getItemAnimator();
        if (animator != null) {
            animator.setChangeDuration(0);
            if (animator instanceof SimpleItemAnimator) {
                ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
            }
            animator.endAnimations();
        }
    }
    private List<Call<LiveStreamResponse>> liveStreamApiCall = new ArrayList<>();
    int currentPage_live = 0;
    private List<StreamDetails> streamLists = new ArrayList<>();
    private LiveStreamAdapter liveStreamAdapter;

    public void getLiveStreams(int offset) {
        if (NetworkReceiver.isConnected()) {
            LiveStreamRequest request = new LiveStreamRequest();
            request.setUserId(SharedPref.getString(SharedPref.USER_ID,""));
            request.setProfileId(SharedPref.getString(SharedPref.USER_ID,""));
            request.setSortBy(StreamConstants.TAG_RECENT);
            request.setLimit("" + StreamConstants.MAX_LIMIT);
            request.setOffset("" + (StreamConstants.MAX_LIMIT * offset));
            request.setType("following");
            Log.e(TAG, "getLiveStreamsParams: " + new Gson().toJson(request));
            Call<LiveStreamResponse> call = apiInterfaces.getCurrentStreams(request);
            liveStreamApiCall.add(call);
            call.enqueue(new Callback<LiveStreamResponse>() {
                @Override
                public void onResponse(Call<LiveStreamResponse> call, Response<LiveStreamResponse> response) {
                    Log.e(TAG, "getLiveStreamsRes: " + new Gson().toJson(response.body()));
                /*    try{
                        if (response.isSuccessful()) {
                            if (response.body().getStatus().equals(com.cashgate.chobi.addon.livestream.external.utils.Constants.TAG_TRUE)) {
                                recyler_live.setVisibility(View.VISIBLE);
                                streamLists.addAll(response.body().getResult());
                                txtFriends.setVisibility(View.VISIBLE);

                            }else if (response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast(getString(R.string.Account_block));
                                com.cashgate.chobi.model.GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(getApplicationContext()).clearDB();
                                Intent logout = new Intent(getApplicationContext(), MainActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(logout);
                            }else{
                                if(streamLists.isEmpty()){
                                    txtFriends.setVisibility(View.GONE);
                                }else {

                                }

                            }
                        }
                    }catch (NullPointerException e){
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }

                    liveStreamAdapter.showLoading(false);
                    liveStreamAdapter.notifyDataSetChanged();*/

                    if (response.isSuccessful()) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            recyler_live.setVisibility(View.VISIBLE);
                            txtFriends.setVisibility(View.VISIBLE);

                            List<StreamDetails> newList = response.body().getResult();
                            try{
                                if (newList != null && !newList.isEmpty()) {
                                    recyler_live.post(() -> {
                                        if (offset == 0) {
                                            liveStreamAdapter.updateData(newList); // replace old data
                                        } else {
                                            streamLists.addAll(newList); // append for pagination
                                            liveStreamAdapter.notifyItemRangeInserted(streamLists.size() - newList.size(), newList.size());
                                        }
                                        liveStreamAdapter.showLoading(false);
                                    });
                                } else if (streamLists.isEmpty()) {
                                    txtFriends.setVisibility(View.GONE);
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            // handle block
                            App.makeToast(getString(R.string.Account_block));
                            com.cashgate.chobi.model.GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(getApplicationContext()).clearDB();
                            Intent logout = new Intent(getApplicationContext(), MainActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        } else {
                            if (streamLists.isEmpty()) {
                                txtFriends.setVisibility(View.GONE);
                            }
                        }
                    }

                }

                @Override
                public void onFailure(Call<LiveStreamResponse> call, Throwable t) {
                    call.cancel();
                    Log.e(TAG, "getLiveStreams: " + t.getMessage());
                    if (currentPage_live != 0)
                        currentPage_live--;
                }
            });
        } else {
            if (currentPage_live != 0)
                currentPage_live--;
            if (!swipeRefreshLayout.isRefreshing()) {
                liveStreamAdapter.showLoading(false);
            } else {
                swipeRefresh(false);
            }
        }
    }



    public class LiveStreamAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private List<StreamDetails> streamLists;
        private boolean showLoading = false;
        private final Context context;

        public LiveStreamAdapter(Context context, List<StreamDetails> streamLists) {
            this.context = context;
            this.streamLists = new ArrayList<>(streamLists);
        }

        public void updateData(List<StreamDetails> newList) {
            if (newList != null) {
                this.streamLists.clear();
                this.streamLists.addAll(newList);
                notifyDataSetChanged();
            }
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = inflater.inflate(R.layout.item_chat_live, parent, false);
                return new MyViewHolder(itemView);
            } else {
                View view = inflater.inflate(R.layout.livestreaming_progress, parent, false);
                return new LoadingViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {
            if (viewHolder instanceof LoadingViewHolder || position >= streamLists.size()) return;

            StreamDetails stream = streamLists.get(position);
            MyViewHolder holder = (MyViewHolder) viewHolder;

            holder.txtName.setText(stream.getPostedBy());
            holder.txtLive.setText(stream.type);

            Glide.with(context)
                    .load(stream.getPublisherImage())
                    .apply(new RequestOptions().placeholder(R.mipmap.ic_launcher))
                    .into(holder.profileImage);

            holder.parentLay.setOnClickListener(view -> {
                preventMultipleClick(view);
                pauseExternalAudio(context);

                if (StreamConstants.TAG_LIVE.equals(stream.type)) {
                    if ("false".equals(stream.streamblock)) {
                        if ("false".equals(stream.streamkickout)) {
                            ZEGOLiveStreamingManager.getInstance().init();

                            Intent intent = new Intent(context, PkLiveStreamingActivity.class);
                            intent.putExtra("from", "viewer");
                            intent.putExtra("fans", "true");
                            intent.putExtra("type", stream.getStreamType());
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
                            intent.putExtra("profile_verified", stream.getProfile_verified());
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            context.startActivity(intent);
                        } else {
                            Toast.makeText(context, context.getString(R.string.stream_kickOut_aleart), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(context, context.getString(R.string.stream_block_alert), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Intent intent = new Intent(context, PlayerActivity.class);
                    intent.putExtra(StreamConstants.TAG_STREAM_DATA, stream);
                    intent.putExtra(com.cashgate.chobi.addon.livestream.external.utils.Constants.TAG_FROM, StreamConstants.TAG_RECENT);
                    ((Activity) context).startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
                }
            });
        }

        private void pauseExternalAudio(Context context) {
            AudioManager manager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (manager != null && manager.isMusicActive()) {
                com.cashgate.chobi.addon.livestream.external.utils.Constants.isExternalPlay = true;
                Intent i = new Intent("com.android.music.musicservicecommand");
                i.putExtra("command", "pause");
                context.sendBroadcast(i);
            }
        }

        @Override
        public int getItemViewType(int position) {
            return (showLoading && isPositionFooter(position)) ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            return showLoading ? streamLists.size() + 1 : streamLists.size();
        }

        private boolean isPositionFooter(int position) {
            return position == getItemCount() - 1;
        }

        public void showLoading(boolean value) {
            this.showLoading = value;
        }

        static class LoadingViewHolder extends RecyclerView.ViewHolder {
            AVLoadingIndicatorView2 progress;
            FrameLayout progressLay;

            LoadingViewHolder(View view) {
                super(view);
                progress = view.findViewById(R.id.progress);
                progressLay = view.findViewById(R.id.progressLay);
            }
        }

        static class MyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView profileImage;
            TextView txtName, txtLive;
            ConstraintLayout parentLay;

            MyViewHolder(View view) {
                super(view);
                txtName = view.findViewById(R.id.txtName);
                profileImage = view.findViewById(R.id.profileImage);
                txtLive = view.findViewById(R.id.txtLive);
                parentLay = view.findViewById(R.id.parentLay);
            }
        }

        private void preventMultipleClick(View view) {
            view.setEnabled(false);
            view.postDelayed(() -> view.setEnabled(true), 1000);
        }
    }


    // change By Prakash
//    public class LiveStreamAdapter extends RecyclerView.Adapter {
//
//        private final int VIEW_TYPE_ITEM = 0;
//        private final int VIEW_TYPE_FOOTER = 1;
//        List<StreamDetails> streamLists;
//        private boolean showLoading = false;
//        Context context;
//        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
//
//        public LiveStreamAdapter(Context context, List<StreamDetails> streamLists) {
//            this.streamLists = streamLists;
//            this.context = context;
//        }
//
//        public void updateData(List<StreamDetails> newList) {
//            try{
//                streamLists.clear();
//                streamLists.addAll(newList);
//                notifyDataSetChanged();
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//
//        }
//
//        @Override
//        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
//            if (viewType == VIEW_TYPE_ITEM) {
//                View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_live, parent, false);
//                return new LiveStreamAdapter.MyViewHolder(itemView);
//            } else if (viewType == VIEW_TYPE_FOOTER) {
//                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livestreaming_progress, parent, false);
//                return new LiveStreamAdapter.LoadingViewHolder(view);
//            }
//            return null;
//        }
//
//        @Override
//        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, final int position) {
//
//            if (viewHolder instanceof LoadingViewHolder) {
//                // No binding needed for footer
//                return;
//            }
//
//            if (position >= streamLists.size()) {
//                // Defensive check to prevent IndexOutOfBoundsException
//                return;
//            }
//
//            if (viewHolder instanceof LiveStreamAdapter.MyViewHolder) {
//                final StreamDetails stream = streamLists.get(position);
//                LiveStreamAdapter.MyViewHolder holder = (LiveStreamAdapter.MyViewHolder) viewHolder;
//
//                holder.txtName.setText(stream.getPostedBy());
//                holder.txtLive.setText(stream.type);
//                Glide.with(context).load(stream.getPublisherImage())
//                        .apply(new RequestOptions()
//                                .placeholder(R.mipmap.ic_launcher))
//                        .into(holder.profileImage);
//
//                String type = stream.getStreamType();
//
//                holder.parentLay.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        preventMultipleClick(view);
//
//                        Log.e(TAG,stream.type);
//                        if (stream.type.equals(StreamConstants.TAG_LIVE)) {
//
//                            pauseExternalAudio(context);
//                            //  Intent intent = new Intent(context, MLSActivityNew.class);
//                            Log.e(TAG,"ENTERS HERE1");
//                            if(stream.streamblock.equals("false")){
//                                if(stream.streamkickout.equals("false")) {
//                                    ZEGOLiveStreamingManager.getInstance().init();
//                                    Intent intent = new Intent(context, PkLiveStreamingActivity.class);
//                                    intent.putExtra("from", "viewer"); //from this page
//                                    intent.putExtra("fans","true");
//                                    intent.putExtra("type", type);
//                                    intent.putExtra("publisherName", stream.getPostedBy());
//                                    intent.putExtra(StreamConstants.TAG_TITLE, stream.getTitle());
//                                    intent.putExtra(StreamConstants.TAG_STREAM_NAME, stream.getName());
//                                    intent.putExtra(StreamConstants.TAG_INVITE_LINK, stream.getInviteLink());
//                                    intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
//                                    intent.putExtra("hostId", stream.publisherId);
//                                    intent.putExtra("hostName", stream.postedBy);
//                                    intent.putExtra("hostImage", stream.publisherImage);
//                                    intent.putExtra("host", false);
//                                    intent.putExtra("liveID", stream.getName());
//                                    intent.putExtra("profile_verified", stream.getProfile_verified());
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    startActivity(intent);
//                                }else {
//                                    Toast.makeText(context, getString(R.string.stream_kickOut_aleart), Toast.LENGTH_SHORT).show();
//                                }
//                            }else {
//                                Toast.makeText(context, getString(R.string.stream_block_alert), Toast.LENGTH_SHORT).show();
//                            }
//
//                        } else {
//                            pauseExternalAudio(context);
//                            Intent intent = new Intent(context, PlayerActivity.class);
//                            intent.putExtra(StreamConstants.TAG_STREAM_DATA, stream);
//                            intent.putExtra(com.cashgate.chobi.addon.livestream.external.utils.Constants.TAG_FROM, StreamConstants.TAG_RECENT);
//                            startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
//                        }
//                    }
//                });
//            }
//        }
//
//        public void pauseExternalAudio(Context context) {
//            AudioManager manager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
//            if (manager.isMusicActive()) {
//                com.cashgate.chobi.addon.livestream.external.utils.Constants.isExternalPlay = true;
//                Intent i = new Intent("com.android.music.musicservicecommand");
//                i.putExtra("command", "pause");
//                context.sendBroadcast(i);
//            }
//        }
//
//        @Override
//        public int getItemViewType(int position) {
//            if (showLoading && isPositionFooter(position))
//                return VIEW_TYPE_FOOTER;
//            return VIEW_TYPE_ITEM;
//        }
//
//        @Override
//        public int getItemCount() {
//            int itemCount = streamLists.size();
//            if (showLoading)
//                itemCount++;
//            return itemCount;
//        }
//
//        public boolean isPositionFooter(int position) {
//            return position == getItemCount() - 1 && showLoading;
//        }
//
//        public void showLoading(boolean value) {
//            showLoading = value;
//        }
//
//        public class LoadingViewHolder extends RecyclerView.ViewHolder {
//            AVLoadingIndicatorView2 progress;
//            FrameLayout progressLay;
//
//            public LoadingViewHolder(View view) {
//                super(view);
//                progress = view.findViewById(R.id.progress);
//                progressLay = view.findViewById(R.id.progressLay);
//            }
//        }
//
//        public class MyViewHolder extends RecyclerView.ViewHolder {
//            RoundedImageView profileImage;
//            TextView txtName,txtLive;
//            ConstraintLayout parentLay;
//
//            public MyViewHolder(View view) {
//                super(view);
//                txtName = view.findViewById(R.id.txtName);
//                profileImage = view.findViewById(R.id.profileImage);
//                parentLay = view.findViewById(R.id.parentLay);
//                txtLive = view.findViewById(R.id.txtLive);
//            }
//        }
//    }

    // Updated ChatFragment.java to fix IndexOutOfBoundsException using DiffUtil in LiveStreamAdapter

 /*   public class LiveStreamAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private List<StreamDetails> streamLists;
        private boolean showLoading = false;
        private final Context context;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();

        public LiveStreamAdapter(Context context, List<StreamDetails> streamLists) {
            this.streamLists = new ArrayList<>(streamLists);
            this.context = context;
        }

        public void updateData(List<StreamDetails> newList) {
            try {
                List<StreamDetails> oldList = new ArrayList<>(this.streamLists);
                this.streamLists.clear();
                this.streamLists.addAll(newList);
                DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new StreamDiffCallback(oldList, newList));
                diffResult.dispatchUpdatesTo(this);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_live, parent, false);
                return new MyViewHolder(itemView);
            } else {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.livestreaming_progress, parent, false);
                return new LoadingViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {
            if (position >= streamLists.size()) return;
            if (viewHolder instanceof MyViewHolder) {
                final StreamDetails stream = streamLists.get(position);
                MyViewHolder holder = (MyViewHolder) viewHolder;
                holder.txtName.setText(stream.getPostedBy());
                holder.txtLive.setText(stream.type);
                Glide.with(context).load(stream.getPublisherImage())
                        .apply(new RequestOptions().placeholder(R.mipmap.ic_launcher))
                        .into(holder.profileImage);

                holder.parentLay.setOnClickListener(view -> {
                    preventMultipleClick(view);
                    if (stream.type.equals(StreamConstants.TAG_LIVE)) {
                        pauseExternalAudio(context);
                        ZEGOLiveStreamingManager.getInstance().init();
                        Intent intent = new Intent(context, PkLiveStreamingActivity.class);
                        intent.putExtra("from", "viewer");
                        intent.putExtra("fans", "true");
                        intent.putExtra("type", stream.getStreamType());
                        intent.putExtra(StreamConstants.TAG_TITLE, stream.getTitle());
                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, stream.getName());
                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, stream.getInviteLink());
                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                        intent.putExtra("hostId", stream.publisherId);
                        intent.putExtra("hostName", stream.postedBy);
                        intent.putExtra("hostImage", stream.publisherImage);
                        intent.putExtra("host", false);
                        intent.putExtra("liveID", stream.getName());
                        intent.putExtra("profile_verified", stream.getProfile_verified());
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        context.startActivity(intent);
                    } else {
                        pauseExternalAudio(context);
                        Intent intent = new Intent(context, PlayerActivity.class);
                        intent.putExtra(StreamConstants.TAG_STREAM_DATA, stream);
                        intent.putExtra(com.cashgate.chobi.addon.livestream.external.utils.Constants.TAG_FROM, StreamConstants.TAG_RECENT);
                        ((Activity) context).startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
                    }
                });
            }
        }

        @Override
        public int getItemViewType(int position) {
            return showLoading && isPositionFooter(position) ? VIEW_TYPE_FOOTER : VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            return showLoading ? streamLists.size() + 1 : streamLists.size();
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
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
            RoundedImageView profileImage;
            TextView txtName, txtLive;
            ConstraintLayout parentLay;

            public MyViewHolder(View view) {
                super(view);
                txtName = view.findViewById(R.id.txtName);
                profileImage = view.findViewById(R.id.profileImage);
                parentLay = view.findViewById(R.id.parentLay);
                txtLive = view.findViewById(R.id.txtLive);
            }
        }

        public static class StreamDiffCallback extends DiffUtil.Callback {
            private final List<StreamDetails> oldList;
            private final List<StreamDetails> newList;

            public StreamDiffCallback(List<StreamDetails> oldList, List<StreamDetails> newList) {
                this.oldList = oldList;
                this.newList = newList;
            }

            @Override
            public int getOldListSize() { return oldList.size(); }

            @Override
            public int getNewListSize() { return newList.size(); }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return oldList.get(oldItemPosition).getName().equals(newList.get(newItemPosition).getName());
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                return oldList.get(oldItemPosition).equals(newList.get(newItemPosition));
            }
        }
    }

*/
}


