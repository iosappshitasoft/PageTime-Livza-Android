package com.cashgate.chobi.chobi.home;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Html;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.method.MovementMethod;
import android.text.style.ClickableSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.airbnb.lottie.LottieAnimationView;
import com.annimon.stream.Collectors;
import com.annimon.stream.Stream;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.SwipeInterface;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.SwipeLiveActivity;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.addon.livestream.StreamListActivity;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.chobi.MainActivity;
import com.cashgate.chobi.chobi.VideoListActivity;
import com.cashgate.chobi.chobi.home.eventbus.FollowingUpdateGiftMessageCount;
import com.cashgate.chobi.chobi.home.eventbus.ForYouVideoLike;
import com.cashgate.chobi.chobi.home.eventbus.VideoAutoScrollEnabled;
import com.cashgate.chobi.chobi.profile.MyProfileActivity;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.chobi.search.SearchFragmentActivity;
import com.cashgate.chobi.data.model.Mention2;
import com.cashgate.chobi.data.model.Tagged;
import com.cashgate.chobi.databinding.ContentLiveRvBinding;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.LinkEllipseTextView;
import com.cashgate.chobi.helper.MySpannable;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.OnSwipeTouchListener;
import com.cashgate.chobi.helper.OnVerticalScrollListener;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.helper.callback.NetworkResultCallback;
import com.cashgate.chobi.model.FollowRequest;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.Gift;
import com.cashgate.chobi.model.HomeResponse;
import com.cashgate.chobi.model.MusicListResponse;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.UserList;
import com.cashgate.chobi.model.UserMention;
import com.cashgate.chobi.model.VideoCommentResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.Util;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textview.MaterialTextView;
import com.google.common.base.CharMatcher;
import com.google.gson.Gson;
import com.hendraanggrian.appcompat.socialview.widget.MentionArrayAdapter;
import com.hendraanggrian.appcompat.socialview.widget.SocialAutoCompleteTextView;
import com.makeramen.roundedimageview.RoundedImageView;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;

import org.greenrobot.eventbus.EventBus;
import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import es.dmoral.toasty.Toasty;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import me.relex.circleindicator.CircleIndicator;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class HomeVideoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements AdapterItemClickListener {

    private final String TAG = HomeVideoAdapter.class.getSimpleName();

    private boolean globalAssetsVisible = true;
    boolean isAutoScroll = false;
    FragmentActivity mActivity;
    SwipeInterface onSwipe;
    private final int VIEW_TYPE_NORMAL = 0;
    private final int VIEW_TYPE_LOADING = 1;
    private ApiInterface apiInterface = ApiClient.INSTANCE.getClient(mActivity).create(ApiInterface.class);
    private final static int MAX_LINES_COLLAPSED = 3;
    private final boolean INITIAL_IS_COLLAPSED = true;
    private boolean isCollapsed = INITIAL_IS_COLLAPSED;
    private boolean longpress = false;
    private ProfileResponse profile;
    String block_status;
    private VideoAdapterListener adapterListener;
    private AdapterItemClickListener clickListener;
    ArrayList<HomeResponse.Result> mHomeApiResponse = new ArrayList<>();
    public int targetPosition;
    RequestManager requestManager;
    public Boolean likePrevent = false;
    private boolean loading;
    private String apiType;

    /*GiftLayout*/
    public LinearLayoutManager layoutManager;
    private LinearLayout sendLay;
    private TextView txtAttachmentName, txtSend;
    private int giftPosition = 0;
    private BottomSheetDialog giftDialog;
    private ViewPager viewPager;
    private CircleIndicator pagerIndicator;
    private final int ITEM_LIMIT = 8;
    private RecyclerView recyclerView;
    private RelativeLayout giftNullLay;
    private ImageView giftNullImage;
    private TextView giftNullText;
    List<Gift> tempGiftList = new ArrayList<>();
    GiftAdapter giftAdapter;
    LinearLayoutManager stickerLayoutManager;
    private int SelectedVideoPosition = -1;

    /*Comment List*/
    private ArrayList<VideoCommentResponse.Result> commentList = new ArrayList<>();
    private boolean searchUser = true;
    private String tagged_user_id = null, tagged_user_name = null, tagcomment = null;
    public ArrayList<String> list_tagged_user_names = new ArrayList<>();
    public ArrayList<String> list_tagged_user_ids = new ArrayList<>();
    private LinearLayout noCommentLay;
    private TextView commentCount, sendComment, noCommands, addComment;
    public BottomSheetDialog commentListDialog, commentEditDialog;
    private SocialAutoCompleteTextView mCommentsEditText;
    private RecyclerView commentRec;
    private CommentAdapter commendAdapter;
    private LinearLayoutManager linearLayoutManager;
    // Bottomsheet
    private RelativeLayout sendCommCommentsEditTextLay, sendCommentLay;
    private LinearLayout rootView;
    private FrameLayout headerBottom;
    private SwipeRefreshLayout mSwipeVideoComment = null;
    private OnVerticalScrollListener videoScrollListener;
    private int lastOffsetVideo = -1;
    private String loadMoreCheckVideoCommand = "initial";
    private int currentPage = 0;
    private final ArrayList<Mention2> mentionsCache = new ArrayList<>();

    boolean isVisible = false;
    private List<String> permissions;
    private RequestCallback requestCallback;
    List<String> liveStreams = new ArrayList<>();
    private StreamDetails streamData;
    private ProgressDialog pd;

    public HomeVideoAdapter(FragmentActivity mActivity, ArrayList<HomeResponse.Result> homeApiResponse, RequestManager requestManager, String apiType, AdapterItemClickListener clickListener, boolean isAutoScroll, List<String> lives) {
        this.mActivity = mActivity;
        this.mHomeApiResponse = homeApiResponse;
        this.requestManager = requestManager;
        this.clickListener = clickListener;
        this.apiType = apiType;
        this.isAutoScroll = isAutoScroll;
        this.liveStreams = lives;
    }

    public boolean isLoading() {
        return loading;
    }

    public void hideView() {
        isVisible = true;
        notifyDataSetChanged();
    }

    public void unhideView() {
        isVisible = false;
        notifyDataSetChanged();
    }

    public void showLoader() {
        if (isLoading()) {
            IllegalStateException e = new IllegalStateException("Already loading");
            Log.w(TAG, e.getMessage(), e);
            return;
        }
        loading = true;
        // Hide after loaded
        notifyItemInserted(mHomeApiResponse.size());
    }

    public void hideLoader() {
        if (!loading) {
            IllegalStateException e = new IllegalStateException("Not currently loading");
            Log.w(TAG, e.getMessage(), e);
            return;
        }
        loading = false;
        notifyItemRemoved(mHomeApiResponse.size() + 1);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_NORMAL) {
            return new VideoViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video_foryou, parent, false));
        } else {
            return new LoadingViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loading_holder, parent, false));
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (isLoadingView(position)) {
            return VIEW_TYPE_LOADING;
        } else {
            return VIEW_TYPE_NORMAL;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
        int position = holder.getAbsoluteAdapterPosition();
        if (holder instanceof VideoViewHolder) {
            List<HomeResponse.Result> result = new ArrayList<>();
            for (HomeResponse.Result res : mHomeApiResponse) {
                res.setVisible(true);
                result.add(res);
            }
            isCollapsed = INITIAL_IS_COLLAPSED;
            ((VideoViewHolder) holder).onBind(mHomeApiResponse.get(position), isVisible);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos, @NonNull List<Object> payloads) {
        super.onBindViewHolder(holder, pos, payloads);
        if (holder instanceof VideoViewHolder) {
            int position = holder.getAbsoluteAdapterPosition();
            VideoViewHolder videoViewHolder = ((VideoViewHolder) holder);
            if (mHomeApiResponse.get(position).getPlaytype() == null || mHomeApiResponse.get(position).getPlaytype().equals("ad")) {

                if (mHomeApiResponse.get(position).getLink_type().equals("Images")) {
                    if (mHomeApiResponse.get(position).getImages() != null && mHomeApiResponse.get(position).getImages().size() > 0) {
                        videoViewHolder.bottomPagerAdapter = new RecyclerViewAdapter(mHomeApiResponse.get(position).getImages(), mHomeApiResponse.get(position).getAndroidUrl());
                        layoutManager = new LinearLayoutManager(mActivity, LinearLayoutManager.HORIZONTAL, false);
                        videoViewHolder.bottomPager.setLayoutManager(layoutManager);
                        videoViewHolder.bottomPager.setAdapter(videoViewHolder.bottomPagerAdapter);
                        videoViewHolder.bottomPager.setHasFixedSize(true);
                        videoViewHolder.bottomPagerAdapter.notifyDataSetChanged();
                    }
                }

            }
            if (payloads.size() > 0) {
                Bundle payload = (Bundle) payloads.get(0);

                Timber.tag(TAG).d("onBindViewHolder pay: %s", payload);

                final String likesCount = payload.getString("likes_count", null);
                final String likesStatus = payload.getString("likes_status", null);
                final String giftCount = payload.getString("gift_count", null);
                final String updateGiftCount = payload.getString("update_gift_count", null);
                final String videoCommentCount = payload.getString("video_comment_count", null);
                final String follow = payload.getString("follow", null);
                final String Report = payload.getString("Report", null);
                final String Fav = payload.getString("Fav", null);
                final String FavCount = payload.getString("FavCount", null);
                final String videoDescription = payload.getString("video_description", null);
                final String publishMode = payload.getString("mode", null);

                if (likesCount != null) {
                    if (likesStatus.equals("true")) {
                        ((VideoViewHolder) holder).heart.setImageResource(R.drawable.ic_liked_home);
                    } else {
                        ((VideoViewHolder) holder).heart.setImageResource(R.drawable.ic_like_home);
                    }
                    ((VideoViewHolder) holder).heartAni.cancelAnimation();
                    ((VideoViewHolder) holder).heartAni.clearAnimation();
                    ((VideoViewHolder) holder).heartAni.setVisibility(GONE);
                    ((VideoViewHolder) holder).txt_heart_count.setText(likesCount);
                    ((VideoViewHolder) holder).heart.setVisibility(VISIBLE);
                    ((VideoViewHolder) holder).txt_heart_count.setVisibility(VISIBLE);

                } else if (giftCount != null) {

                    ((VideoViewHolder) holder).giftLay.clearAnimation();

                    ObjectAnimator anim = ObjectAnimator
                            .ofFloat(((VideoViewHolder) holder).giftLay, "translationX", 0, 25, -25, 25, -25, 15, -15, 10, -6, 0)
                            .setDuration(2000);
                    anim.addListener(new AnimatorListenerAdapter() {

                        @Override
                        public void onAnimationStart(Animator animation) {
                            super.onAnimationStart(animation);
                            ((VideoViewHolder) holder).giftLay.startAnimation(AnimationUtils.loadAnimation(mActivity, R.anim.anim_zoom_out_length));
                            Glide.with(mActivity)
                                    .load(tempGiftList.get(giftPosition).getGiftIcon())
                                    .into(((VideoViewHolder) holder).giftImageView);
                        }

                        @SuppressLint("UseCompatLoadingForDrawables")
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            super.onAnimationEnd(animation);

                            /*   holder.giftLay.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));*/

                            ((VideoViewHolder) holder).giftImageView.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.home_gift));

                        }
                    });
                    anim.start();
                    ((VideoViewHolder) holder).txt_gift_count.setText(giftCount);

                } else if (videoCommentCount != null) {
                    ((VideoViewHolder) holder).txt_comment_count.setText(videoCommentCount);
                } else if (follow != null) {
                    if (follow.equals("true"))
                        ((VideoViewHolder) holder).profileFollowIcon.setVisibility(GONE);
                    else
                        ((VideoViewHolder) holder).profileFollowIcon.setVisibility(VISIBLE);
                } else if (updateGiftCount != null)
                    ((VideoViewHolder) holder).txt_gift_count.setText(updateGiftCount);
                else if (!TextUtils.isEmpty(videoDescription)) {
                    String getHash = videoDescription;
                    ((VideoViewHolder) holder).txt_description.setIsLinkable(true);
                    ((VideoViewHolder) holder).txt_description.setText(getHash);
                    MovementMethod m = ((VideoViewHolder) holder).txt_description.getMovementMethod();
                    if ((m == null) || !(m instanceof LinkMovementMethod)) {
                        if (((VideoViewHolder) holder).txt_description.getLinksClickable()) {
                            ((VideoViewHolder) holder).txt_description.setMovementMethod(LinkMovementMethod.getInstance());
                        }
                    }

                    ((VideoViewHolder) holder).txt_description.setOnTextLinkClickListener(new LinkEllipseTextView.TextLinkClickListener() {
                        @Override
                        public void onTextLinkClick(View textView, String clickedString) {
                            if (clickedString.contains("@")) {
                            } else if (clickedString.contains("#")) {
                                String user_param = clickedString.replace("#", "");
                                Intent intent = new Intent(mActivity, VideoListActivity.class);
                                intent.putExtra(Constants.TAG_TITLE, user_param);
                                intent.putExtra(Constants.TAG_FROM, Constants.TAG_RELATED_HASHTAG);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                mActivity.startActivity(intent);
                                clickListener.onItemClicked(false, position, Constants.TAG_PLAYBACK);
                            }
                        }
                    });

                    ((VideoViewHolder) holder).txt_description.setOnTouchListener(new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(View view, MotionEvent motionEvent) {
                            view.getParent().requestDisallowInterceptTouchEvent(true);
                            switch (motionEvent.getAction()) {
                                case MotionEvent.ACTION_UP:
                                    view.getParent().requestDisallowInterceptTouchEvent(false);
                                    break;
                            }
                            return false;
                        }
                    });

                    DisplayMetrics displayMetrics = new DisplayMetrics();
                    mActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
               /* android.view.ViewGroup.LayoutParams layoutParams = txt_description.getLayoutParams();
                layoutParams.height = 80;
                txt_description.setLayoutParams(layoutParams);*/
                    int screenHalf = (displayMetrics.widthPixels * 35 / 100) - App.dpToPx(mActivity, 0);
                    ((VideoViewHolder) holder).txt_description.setMaxHeight(screenHalf);
                }else if(FavCount!=null){
                    ((VideoViewHolder) holder).txt_bookmark_count.setText(FavCount);
                }
            }
        }
    }

    private boolean isLoadingView(int position) {
        return loading && position == mHomeApiResponse.size();
    }

    @Override
    public int getItemCount() {
        return loading ? mHomeApiResponse.size() + 1 : mHomeApiResponse.size();
    }

    public void setLikePrevent(boolean b) {
        likePrevent = b;
    }
    Gift selectedGift=null;

    @Override
    public void onItemClicked(Object o, int position, String type) {
        if (type.equals(Constants.TAG_GIFT)) {
            Log.e(TAG, "onItemClicked: :::::::"+new Gson().toJson(o)+":::"+position+":::"+type );
             selectedGift = (Gift) o;
            giftPosition = position;
            sendLay.setVisibility(VISIBLE);
            txtSend.setVisibility(VISIBLE);
//            txtAttachmentName.setText(gift.getGiftTitle());
        } else if (type.equals(Constants.TAG_COMMENT)) {
            String tagItem = (String) o;
            Intent profile = new Intent(mActivity, OthersProfileActivity.class);
            profile.putExtra(Constants.TAG_USER_NAME, tagItem);
            profile.putExtra(Constants.TAG_USER_IMAGE, "");
            mActivity.startActivityForResult(profile, Constants.COMMENT_MUSIC_REQUEST_CODE);
        } else if (type.equals("refresh")) {
            mSwipeVideoComment.setEnabled(false);
            mSwipeVideoComment.setRefreshing(false);

            commentCount.setText(commentList.size() + " " + mActivity.getApplicationContext().getResources().getString(R.string.comments));
            commentCount.startAnimation(AnimationUtils.loadAnimation(mActivity.getApplicationContext(), R.anim.anim_zoom_out));
            Bundle payload = new Bundle();
            mHomeApiResponse.get(position).setVideoCommentCounts(String.valueOf(commentList.size()));
            payload.putString("video_comment_count", String.valueOf(commentList.size()));
            notifyItemChanged(position, payload);
            mSwipeVideoComment.setEnabled(true);
            mSwipeVideoComment.setRefreshing(true);
        } else if (type.equals(Constants.TAG_USERS)) {
            VideoCommentResponse.Result item = (VideoCommentResponse.Result) o;
            Intent profile;
            if (commentList.get(position).getUserId().equals(GetSet.getUserId())) {
                profile = new Intent(mActivity, MyProfileActivity.class);
            } else {
                profile = new Intent(mActivity, OthersProfileActivity.class);
                profile.putExtra(Constants.TAG_USER_ID, item.getUserId());
                profile.putExtra(Constants.TAG_USER_IMAGE, item.getUserImage());
            }
            mActivity.startActivityForResult(profile, Constants.COMMENT_MUSIC_REQUEST_CODE);
        }
    }

    private class LoadingViewHolder extends RecyclerView.ViewHolder {

        public LoadingViewHolder(@NonNull @NotNull View itemView) {
            super(itemView);
        }
    }


    public class VideoViewHolder extends RecyclerView.ViewHolder implements VideoAdapterListener {

        //private final ScaleAnimation scaleAnimation;
        public ConstraintLayout parentLay;
        public ProgressBar progressBar, progress_duration;
        LottieAnimationView battleAnim;
        public ImageView video_thumbnail, profileImage, video_play_pause, profileFollowIcon, verified , isLiveframe,hotStreams,downArrow;
        public TextView txt_title, txt_heart_count, txt_gift_count, txt_comment_count, txtAudioTitle, viewCount,txt_bookmark_count;
        public TextView seek_time_overlay;
        public LinkEllipseTextView txt_description;

        private LinearLayout musicLay;
//        public Button add_button;
        public LinearLayout heartLay, videoCommentLay, giftLay, moreLay, bottomLay, audioLay,bookmarkLay;
        public FrameLayout mediaContainer/*, frame*/;
        public LinearLayout leftSideView, leftSideVieww;
        public LottieAnimationView heartAni;
        public LottieAnimationView lottieAudio;
        public ShapeableImageView heart, giftImageView;
        public LottieAnimationView icFavHeart;
        public RoundedImageView /*liveStreaming,*/search;
        RelativeLayout mainLay;
        FrameLayout likeLay,adLayView;
        public String audio_url;
        RecyclerView bottomPager;
        RecyclerViewAdapter bottomPagerAdapter;

        LinearLayout autoScrollLay;
        ShapeableImageView autoScrollIV;
        MaterialTextView txt_scroll;
        SVGAImageView svgaImageView;

        boolean isShowDescription = false;
        public SeekBar progress_duration_time;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);

            itemView.setTag(this);
            viewCount = itemView.findViewById(R.id.tv_view_count);
            mainLay = itemView.findViewById(R.id.mainLay);
            verified = itemView.findViewById(R.id.verified);
            likeLay = itemView.findViewById(R.id.likeLay);
            adLayView = itemView.findViewById(R.id.adLayView);
            icFavHeart = itemView.findViewById(R.id.ic_fav_heart);
            mediaContainer = itemView.findViewById(R.id.mediaContainer);
            video_thumbnail = itemView.findViewById(R.id.mediaCoverImage);
            txt_description = itemView.findViewById(R.id.txt_description);
            musicLay = itemView.findViewById(R.id.musicLay);
            profileImage = itemView.findViewById(R.id.profileImage);
            isLiveframe = itemView.findViewById(R.id.isLiveframe);
            battleAnim = itemView.findViewById(R.id.battleAnim);
            txt_title = itemView.findViewById(R.id.txt_title);
            txt_heart_count = itemView.findViewById(R.id.txt_heart_count);
            txt_bookmark_count = itemView.findViewById(R.id.txt_bookmark_count);
            txt_gift_count = itemView.findViewById(R.id.txt_gift_count);
            txt_comment_count = itemView.findViewById(R.id.txt_comment_count);
            giftLay = itemView.findViewById(R.id.giftLay);
            heartLay = itemView.findViewById(R.id.heartLay);
            videoCommentLay = itemView.findViewById(R.id.commentLay);
            video_play_pause = itemView.findViewById(R.id.video_play_pause);
            progressBar = itemView.findViewById(R.id.progressBar);
            parentLay = itemView.findViewById(R.id.parentLay);
            progress_duration = itemView.findViewById(R.id.progress_duration);
            progress_duration_time = itemView.findViewById(R.id.progress_duration_time);
            profileFollowIcon = itemView.findViewById(R.id.profileFollowIcon);
            leftSideView = itemView.findViewById(R.id.leftSideView);
            leftSideVieww = itemView.findViewById(R.id.leftSideVieww);
            moreLay = itemView.findViewById(R.id.moreLay);
            heartAni = itemView.findViewById(R.id.heartAni);
            heart = itemView.findViewById(R.id.heart);
            giftImageView = itemView.findViewById(R.id.giftImageView);
            txtAudioTitle = itemView.findViewById(R.id.txtAudioTitle);
            search = itemView.findViewById(R.id.search);
            seek_time_overlay = itemView.findViewById(R.id.seek_time_overlay);
            lottieAudio = itemView.findViewById(R.id.lottieAudio);
            audioLay = itemView.findViewById(R.id.audioLay);
            bottomLay = itemView.findViewById(R.id.bottomLay);
            autoScrollLay = itemView.findViewById(R.id.scrollLay);
            autoScrollIV = itemView.findViewById(R.id.scrollIV);
            txt_scroll = itemView.findViewById(R.id.txt_scroll);
            hotStreams = itemView.findViewById(R.id.hotStreams);
            downArrow = itemView.findViewById(R.id.downArrow);
            bookmarkLay = itemView.findViewById(R.id.bookmarkLay);
            svgaImageView = itemView.findViewById(R.id.svgaCommenter);
            txt_description.setVisibility(VISIBLE);


//            downArrow.setOnClickListener(v->{
//                isShowDescription = !isShowDescription;
//                if (isShowDescription){
//                    downArrow.setRotation(0);
//                    txt_description.setVisibility(VISIBLE);
//                    audioLay.setVisibility(VISIBLE);
//                }else{
//                    downArrow.setRotation(180);
//                txt_description.setVisibility(GONE);
//                audioLay.setVisibility(GONE);
//            }});

           /* add_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.hitasoft.in/fundoo_webrtcupdate/"));
                        mActivity.startActivity(browserIntent);
                    } catch (Exception e) {
                        Toasty.error(mActivity, R.string.not_valid_url, Toasty.LENGTH_SHORT).show();
                    }
                }
            });*/
            autoScrollLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (isAutoScroll) {
                        isAutoScroll = false;
                        Toast.makeText(mActivity, mActivity.getString(R.string.auto_scroll_off), Toast.LENGTH_SHORT).show();
                    } else {
                        isAutoScroll = true;
                        Toast.makeText(mActivity, mActivity.getString(R.string.auto_scroll_on), Toast.LENGTH_SHORT).show();
                    }
                    SharedPref.putBoolean(SharedPref.isAUTO_SCROLL, isAutoScroll);
                    Bundle payload = new Bundle();
                    payload.putBoolean("auto_scroll", isAutoScroll);
                    for (int i = 0; i < mHomeApiResponse.size(); i++) {
                        if (i != getAbsoluteAdapterPosition())
                            notifyItemChanged(i, payload);
                    }
                    EventBus.getDefault().post(new VideoAutoScrollEnabled(isAutoScroll));
                    /*AutoScrollAPI(isAutoScroll, getAdapterPosition());
                    updateAutoScrollUI();*/
                    updateAutoScrollUI();
                }
            });

        }

        private void updateAutoScrollUI() {
            int tintColor = isAutoScroll ? mActivity.getResources().getColor(R.color.colorPrimary) : mActivity.getResources().getColor(R.color.colorWhite);
            autoScrollIV.setColorFilter(tintColor);
            txt_scroll.setText(isAutoScroll ? mActivity.getString(R.string.disable_auto_scroll) : mActivity.getString(R.string.auto_scroll));
        }

        public void makeTextViewResizable(final TextView tv, final int maxLine, final String expandText, final boolean viewMore) {

            if (tv.getTag() == null) {
                tv.setTag(tv.getText());
            }
            ViewTreeObserver vto = tv.getViewTreeObserver();
            vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {

                @SuppressWarnings("deprecation")
                @Override
                public void onGlobalLayout() {

                    ViewTreeObserver obs = tv.getViewTreeObserver();
                    obs.removeGlobalOnLayoutListener(this);
                    if (maxLine == 0) {
                        int lineEndIndex = tv.getLayout().getLineEnd(0);
                        String text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + expandText;
                        tv.setText(text);
                        tv.setMovementMethod(LinkMovementMethod.getInstance());
                        tv.setText(
                                addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, maxLine, expandText,
                                        viewMore), TextView.BufferType.SPANNABLE);
                    } else if (maxLine > 0 && tv.getLineCount() >= maxLine) {
                        int lineEndIndex = tv.getLayout().getLineEnd(maxLine - 1);
                        String text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + expandText;
                        tv.setText(text);
                        tv.setMovementMethod(LinkMovementMethod.getInstance());
                        tv.setText(
                                addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, maxLine, expandText,
                                        viewMore), TextView.BufferType.SPANNABLE);
                    } else {
                        int lineEndIndex = tv.getLayout().getLineEnd(tv.getLayout().getLineCount() - 1);
                        String text = tv.getText().subSequence(0, lineEndIndex) + " " + expandText;
                        tv.setText(text);
                        tv.setMovementMethod(LinkMovementMethod.getInstance());
                        tv.setText(
                                addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, lineEndIndex, expandText,
                                        viewMore), TextView.BufferType.SPANNABLE);
                    }
                }
            });

        }


        private SpannableStringBuilder addClickablePartTextViewResizable(final Spanned strSpanned, final TextView tv,
                                                                         final int maxLine, final String spanableText, final boolean viewMore) {
            String str = strSpanned.toString();
            SpannableStringBuilder ssb = new SpannableStringBuilder(strSpanned);

            if (str.contains(spanableText)) {


                ssb.setSpan(new MySpannable(false) {
                    @Override
                    public void onClick(View widget) {
                        if (viewMore) {
                            tv.setLayoutParams(tv.getLayoutParams());
                            tv.setText(tv.getTag().toString(), TextView.BufferType.SPANNABLE);
                            tv.invalidate();
                            makeTextViewResizable(tv, -1, "See Less", false);
                        } else {
                            tv.setLayoutParams(tv.getLayoutParams());
                            tv.setText(tv.getTag().toString(), TextView.BufferType.SPANNABLE);
                            tv.invalidate();
                            makeTextViewResizable(tv, 3, ".. See More", true);
                        }
                    }
                }, str.indexOf(spanableText), str.indexOf(spanableText) + spanableText.length(), 0);

            }
            return ssb;

        }


        void onBind(HomeResponse.Result videoItem, boolean isVisible) {
            updateAutoScrollUI();
            if (videoItem.getPlaytype() == null || videoItem.getPlaytype().equals("ad")) {
                if (videoItem.getLink_type().equals("Images")) {
                    if (videoItem.getImages() != null && videoItem.getImages().size() > 0) {
                        bottomPagerAdapter = new RecyclerViewAdapter(videoItem.getImages(), videoItem.getAndroidUrl());
                        layoutManager = new LinearLayoutManager(mActivity, LinearLayoutManager.HORIZONTAL, false);
                        bottomPager.setLayoutManager(layoutManager);
                        bottomPager.setAdapter(bottomPagerAdapter);
                        bottomPager.setHasFixedSize(true);
                        bottomPagerAdapter.notifyDataSetChanged();
                    }
                }

            }

            if (/*videoItem.isAssetsVisible()*/globalAssetsVisible) {
                leftSideView.setVisibility(View.VISIBLE);
                bottomLay.setVisibility(View.VISIBLE);
//                progress_duration.setVisibility(View.VISIBLE);
                progress_duration_time.setVisibility(View.VISIBLE);
            } else {
                leftSideView.setVisibility(View.GONE);
                bottomLay.setVisibility(View.GONE);
               // progress_duration.setVisibility(View.GONE);
                progress_duration_time.setVisibility(View.GONE);
            }


//            Timber.tag(TAG).d("onBind: %s", App.getGsonPrettyInstance().toJson(videoItem));
            Timber.tag(TAG).d("apiType: onBind: %s", apiType);
            RelativeLayout.LayoutParams progressParams = (RelativeLayout.LayoutParams) progress_duration.getLayoutParams();
            if (mActivity instanceof MainActivity) {
                progressParams.bottomMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 0/*56*/, mActivity.getResources().getDisplayMetrics());
            } else {
                progressParams.bottomMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, mActivity.getResources().getDisplayMetrics());
            }
            progress_duration.setLayoutParams(progressParams);
            if ((videoItem.getPlaytype() == null || videoItem.getPlaytype().equals(Constants.TAG_VIDEO))) {
                if (videoItem.getVideoType().equals("gallery") || videoItem.getVideoType().equals("ad")) {
                    requestManager
                            .load(videoItem.getStreamThumbnail())
                            .fitCenter()
                            .into(video_thumbnail);
                } else {
                    requestManager
                            .load(videoItem.getStreamThumbnail())
                            .centerCrop()
                            .into(video_thumbnail);
                }

                if (videoItem.isVisible()) {
                    leftSideView.setVisibility(VISIBLE);
                    leftSideVieww.setVisibility(VISIBLE);
                  //  hotStreams.setVisibility(VISIBLE);
                    bottomLay.setVisibility(VISIBLE);
                } else {
                    leftSideVieww.setVisibility(GONE);
                    leftSideView.setVisibility(GONE);
                  //  hotStreams.setVisibility(GONE);
                    bottomLay.setVisibility(GONE);
                }
                adLayView.setVisibility(GONE);

                mainLay.setOnTouchListener(new OnSwipeTouchListener(mActivity) {

                    @Override
                    public void doubleTab() {
                        super.doubleTab();
                        Toast.makeText(mActivity, "double", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void singleTab() {
                        super.singleTab();
                        Toast.makeText(mActivity, "single", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onSwipeRight() {
                        super.onSwipeRight();
//                    Toast.makeText(mActivity, "1", Toast.LENGTH_SHORT).show();
                        videoItem.setVisible(true);
                        globalAssetsVisible = true;
                        leftSideView.setVisibility(VISIBLE);
                    //    hotStreams.setVisibility(VISIBLE);
                        bottomLay.setVisibility(VISIBLE);
                        search.setVisibility(VISIBLE);
//
                    }

                    @Override
                    public void onSwipeLeft() {
                        super.onSwipeLeft();
                        videoItem.setVisible(false);
                        globalAssetsVisible = false;
                        leftSideView.setVisibility(GONE);
                       // hotStreams.setVisibility(GONE);
                        bottomLay.setVisibility(GONE);
                        search.setVisibility(GONE);
                    }
                });


//              leftSideView.setVisibility(VISIBLE);
//              leftSideVieww.setVisibility(VISIBLE);
//                add_button.setVisibility(GONE);
//                frame.setVisibility(GONE);

                if (GetSet.getUserId().equals(videoItem.getPublisherId())) {
                    profileFollowIcon.setVisibility(GONE);
                } else {
                    if (videoItem.getFollowedUser()) // If API come true that user already follow
                        profileFollowIcon.setVisibility(GONE);
                    else{

                    }
                      //  profileFollowIcon.setVisibility(VISIBLE);
                    if (videoItem.getStream_name()!=null && !videoItem.getStream_name().equals("")){
                        profileFollowIcon.setVisibility(GONE);
                    }else{
                        profileFollowIcon.setVisibility(VISIBLE);
                    }

                }

                //new feature
                Log.d(TAG, "onBind_streamName: "+videoItem.getStream_name());

                Glide.with(isLiveframe.getContext())
                        .asGif()
                        .load(R.drawable.test)// Example: R.drawable.your_gif
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .into(isLiveframe);

                if (videoItem.getStream_name()!=null && !videoItem.getStream_name().equals("")){
                   // isLiveframe.setVisibility(VISIBLE);
                    battleAnim.setVisibility(VISIBLE);
                    profileFollowIcon.setVisibility(GONE);
                }else{
                  //  isLiveframe.setVisibility(GONE);
                    battleAnim.setVisibility(GONE);
//                    profileFollowIcon.setVisibility(VISIBLE);
                }

                Glide.with(itemView.getContext())
                        .load(videoItem.getPublisherImage())
                        .placeholder(R.drawable.default_profile_image)
                        .into(profileImage);

                playGiftAnimation(videoItem.getCrown_url(),svgaImageView,itemView.getContext());

                if (videoItem.getIsLiked()!=null&&videoItem.getIsLiked()) {
                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_liked_home));
                } else {
                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_like_home));
                }


                txt_title.setText(String.format("@%s", videoItem.getPostedBy()));

//                verified.setVisibility(VISIBLE);
//                verified.setVisibility(videoItem.getProfile_verified().equalsIgnoreCase("1") ? VISIBLE : GONE);

                txt_heart_count.setText(videoItem.getLikes());
                Log.e(TAG, "onBind: "+videoItem.getFav_count() );
                txt_bookmark_count.setText(videoItem.getFav_count()+"");
                txt_gift_count.setText(videoItem.getVideoGiftCounts());
                txt_comment_count.setText(videoItem.getVideoCommentCounts());
//                viewCount.setText(videoItem.getWatch_count()+"");
                viewCount.setText(Util.formatNumberToAbbreviation(videoItem.getWatch_count()) + "");
                String getHash = videoItem.getVideoDescription();
                txt_description.setIsLinkable(true);
                txt_description.setText(getHash);
                MovementMethod m = txt_description.getMovementMethod();
                if ((m == null) || !(m instanceof LinkMovementMethod)) {
                    if (txt_description.getLinksClickable()) {
                        txt_description.setMovementMethod(LinkMovementMethod.getInstance());
                    }
                }

                txt_description.setOnTextLinkClickListener(new LinkEllipseTextView.TextLinkClickListener() {
                    @Override
                    public void onTextLinkClick(View textView, String clickedString) {
                        if (clickedString.contains("@")) {
                        } else if (clickedString.contains("#")) {
                            if(GetSet.isLogged()) {
                                String user_param = clickedString.replace("#", "");
                                Intent intent = new Intent(mActivity, VideoListActivity.class);
                                intent.putExtra(Constants.TAG_TITLE, user_param);
                                intent.putExtra(Constants.TAG_FROM, Constants.TAG_RELATED_HASHTAG);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                mActivity.startActivity(intent);
                                clickListener.onItemClicked(false, getAbsoluteAdapterPosition(), Constants.TAG_PLAYBACK);
                            }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                        }
                    }
                });

                txt_description.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        view.getParent().requestDisallowInterceptTouchEvent(true);
                        switch (motionEvent.getAction()) {
                            case MotionEvent.ACTION_UP:
                                view.getParent().requestDisallowInterceptTouchEvent(false);
                                break;
                        }
                        return false;
                    }
                });


                DisplayMetrics displayMetrics = new DisplayMetrics();
                mActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
               /* android.view.ViewGroup.LayoutParams layoutParams = txt_description.getLayoutParams();
                layoutParams.height = 80;
                txt_description.setLayoutParams(layoutParams);*/
                int screenHalf = (displayMetrics.widthPixels * 35 / 100) - App.dpToPx(mActivity, 0);
                txt_description.setMaxHeight(screenHalf);

                // TODO: add double-tap heart
                final GestureDetector gestureDetector = new GestureDetector(itemView.getContext(), new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDoubleTap(MotionEvent e) {
                        if(GetSet.isLogged()) {
                            if (!videoItem.getIsLiked()) {
                                if (!likePrevent) {
                                    likePrevent = true;
                                    clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_LIKE);
                                    heartFun(getAbsoluteAdapterPosition());
                                /*txt_heart_count.setVisibility(View.INVISIBLE);
                                heart.setVisibility(View.GONE);
                                heartAni.setVisibility(View.VISIBLE);
                                heartAni.playAnimation();
                                heartAni.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));*/
                                }

                            }
                            icFavHeart.setVisibility(VISIBLE);
                        /*icFavHeart.playAnimation();
                        icFavHeart.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.heart_animation));*/

                            icFavHeart.addAnimatorListener(new Animator.AnimatorListener() {
                                @Override
                                public void onAnimationStart(Animator animation) {
                                    Timber.i("onAnimationStart:");
                                }

                                @Override
                                public void onAnimationEnd(Animator animation) {
                                    Timber.i("onAnimationEnd");
                                    icFavHeart.clearAnimation();
                                    icFavHeart.setVisibility(GONE);
                                }

                                @Override
                                public void onAnimationCancel(Animator animation) {
                                    Timber.i("onAnimationCancel");
                                    icFavHeart.clearAnimation();
                                    icFavHeart.setVisibility(GONE);

                                }

                                @Override
                                public void onAnimationRepeat(Animator animation) {
                                    Timber.i("onAnimationRepeat");
                                }
                            });

                            icFavHeart.post(() -> {
                                icFavHeart.playAnimation();
                                icFavHeart.startAnimation(AnimationUtils.loadAnimation(itemView.getContext(), R.anim.heart_animation)); // need clear animation
                            });
                        }

                        return super.onDoubleTap(e);
                    }

                    @Override
                    public boolean onSingleTapConfirmed(MotionEvent e) {
                        if (icFavHeart.getVisibility() != VISIBLE) {
                            clickListener.onItemClicked(null, 0, Constants.TAG_SINGLE_TAP);
                        }
                        return super.onSingleTapConfirmed(e);
                    }
                });

/*                itemView.setOnTouchListener((v, event) -> {
                    return gestureDetector.onTouchEvent(event);
                });*/

                likeLay.setOnTouchListener((v, event) -> {
                        gestureDetector.onTouchEvent(event);
                        return true;
                });

                audioLay.setVisibility(GONE);
                txtAudioTitle.setSelected(false);

                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) bottomLay.getLayoutParams();
                if (!TextUtils.isEmpty(videoItem.getSoundtracks().getSoundId())) {
                    params.bottomMargin = 0;
//                    if(isShowDescription){audioLay.setVisibility(VISIBLE);}
                    txtAudioTitle.setSelected(true);
                    String soundName;
                    if (!TextUtils.isEmpty(videoItem.getSoundtracks().getSoundBy())) {
                        soundName = mActivity.getResources().getString(R.string.original_audio_by) + " " +
                                videoItem.getSoundtracks().getSoundBy();
                    } else {
                        soundName = videoItem.getSoundtracks().getTitle();
                    }
                    LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) txtAudioTitle.getLayoutParams();
                    if (soundName.length() <= 30) {
                        layoutParams.width = (int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0) * 0.4);
//                        txtAudioTitle.setMaxWidth((int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0) * 0.4));
                    } else {
                        layoutParams.width = (int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0) * 0.6);
//                        txtAudioTitle.setMaxWidth((int) (DevicePref.getInstance(mActivity).getInt(DevicePref.SCREEN_WIDTH, 0)));
                    }
                    txtAudioTitle.setLayoutParams(layoutParams);
                    txtAudioTitle.setText(soundName);
                } else {
                    params.bottomMargin = (int) mActivity.getResources().getDimension(R.dimen.activity_vertical_margin);
                }
                bottomLay.setLayoutParams(params);

                giftLay.setOnClickListener(v -> {
                    if(GetSet.isLogged()) {

                        if (GetSet.getUserId().equals(videoItem.getPublisherId())) {
                        /*Intent giftIntent = new Intent(mActivity, ConvertGiftActivity.class);
                        giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        mActivity.startActivity(giftIntent);*/
                        } else {
                            App.preventMultipleClick(giftLay);
                            clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_GIFT);
                            SelectedVideoPosition = getAbsoluteAdapterPosition();
                            openGiftDialog();
                        }
                    }else{
                        showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                    }
                });

               /* if (videoItem.getComment_mode() != null) {
                    switch (videoItem.getComment_mode()) {
                        case "public":
                            videoCommentLay.setEnabled(true);
                            break;
                        case "fans":
                            if (videoItem.getFollowedUser()) {
                                videoCommentLay.setEnabled(true);
                            } else {
                                videoCommentLay.setEnabled(false);
                                videoCommentLay.setAlpha(0.5f);
                            }
                            break;
                        default:
                            videoCommentLay.setEnabled(false);
                            videoCommentLay.setAlpha(0.5f);
                    }
                } else {
                    videoCommentLay.setEnabled(true);
                }*/

                videoCommentLay.setOnClickListener(v -> {
                    App.preventMultipleClick(videoCommentLay);

                    if (clickListener != null) {
                        App.preventMultipleClick(videoCommentLay);
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_COMMENT);
                        openCommentList(videoItem.getPublisherId(),
                                videoItem.getVideoId(), getAbsoluteAdapterPosition());
                    }

                });

                bookmarkLay.setOnClickListener(v->{
                    App.preventMultipleClick(v);
                    if(GetSet.isLogged()) {
                        favApi(mHomeApiResponse, getAbsoluteAdapterPosition(), "video", adapterListener);
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });

                heartLay.setOnClickListener(v -> {
                    if (GetSet.isLogged()) {
                        int position = getAbsoluteAdapterPosition();
                        if (position == RecyclerView.NO_POSITION) {
                            return; // item is not bound anymore → skip click
                        }

                        String abcc = videoItem.getLikes();
                        int inumm = Integer.parseInt(abcc);

                        Bundle payload = new Bundle();
                        if (!likePrevent) {
                            String abc = videoItem.getLikes();
                            int inum = Integer.parseInt(abc);

                            clickListener.onItemClicked(videoItem, position, Constants.TAG_LIKE);
                            likePrevent = true;
                            heartFun(position);

                            if (!videoItem.getIsLiked()) {
                                if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.ic_like_home))) {
                                    heart.setVisibility(View.GONE);
                                    heartAni.setVisibility(View.VISIBLE);
                                    heartAni.playAnimation();
                                    String aq = String.valueOf(inum + 1);
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_liked_home));
                                    txt_heart_count.setText(aq);
                                    txt_heart_count.setVisibility(View.INVISIBLE);
                                } else {
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_like_home));
                                    txt_heart_count.setText(String.valueOf(inum));
                                }

                                mHomeApiResponse.get(position).setIsLiked(true);
                                payload.putString("likes_status", "true");
                            } else {
                                if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.ic_liked_home))) {
                                    String aq = String.valueOf(inum - 1);
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_like_home));
                                    txt_heart_count.setText(aq);
                                } else {
                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_liked_home));
                                    txt_heart_count.setText(String.valueOf(inum));

                                    txt_heart_count.setVisibility(View.INVISIBLE);
                                    heart.setVisibility(View.GONE);
                                    heartAni.setVisibility(View.VISIBLE);
                                    heartAni.playAnimation();
                                }

                                mHomeApiResponse.get(position).setIsLiked(false);
                                payload.putString("likes_status", "false");
                            }

                            notifyItemChanged(position, payload);
                        }
                    } else {
                        showLoginBtmsheet(mActivity, mActivity.getSupportFragmentManager());
                    }
                });


//                heartLay.setOnClickListener(v -> {
//                    if(GetSet.isLogged()) {
//                        String abcc = videoItem.getLikes();
//                        int inumm = Integer.parseInt(abcc);
//                   /* if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.home_like))) {
//                        String aq = String.valueOf(inumm + 1);
//                        heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.home_liked));
//                        txt_heart_count.setText(aq);
//                    } else if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.home_liked))) {
//                        String aq = String.valueOf(inumm - 1);
//                        heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.home_like));
//                        txt_heart_count.setText(aq);
//                    }*/
//                        Bundle payload = new Bundle();
//                        if (!likePrevent) {
//                            String abc = videoItem.getLikes();
//                            int inum = Integer.parseInt(abc);
//                            clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_LIKE);
//                            likePrevent = true;
//                            heartFun(getAbsoluteAdapterPosition());
//                            if (!videoItem.getIsLiked()) {
//                                // txt_heart_count.setVisibility(View.INVISIBLE);
//
//                                // txt_heart_count.setVisibility(View.INVISIBLE);
//
//                                if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.ic_like_home))) {
//
//                                    heart.setVisibility(View.GONE);
//                                    heartAni.setVisibility(View.VISIBLE);
//                                    heartAni.playAnimation();
////                                heartAni.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));
//
//                                    String aq = String.valueOf(inum + 1);
//                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_liked_home));
//                                    txt_heart_count.setText(aq);
//
//                                    txt_heart_count.setVisibility(View.INVISIBLE);
//                                    heart.setVisibility(View.GONE);
//                                    heartAni.setVisibility(View.VISIBLE);
//                                    heartAni.playAnimation();
////                                heartAni.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));
//
//                                } else {
//                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_like_home));
//                                    txt_heart_count.setText(String.valueOf(inum));
//                                }
//
////                            EventBus.getDefault().post(new ForYouVideoLike((mHomeApiResponse.get(getAbsoluteAdapterPosition()).getVideoId()), "liked", response.body().get("likecount")));
//                                mHomeApiResponse.get(getAbsoluteAdapterPosition()).setIsLiked(true);
//                                payload.putString("likes_status", "true");
//
//                            } else {
//                                if (heart.getDrawable().equals(mActivity.getResources().getDrawable(R.drawable.ic_liked_home))) {
//                                    String aq = String.valueOf(inum - 1);
//                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_like_home));
//                                    txt_heart_count.setText(aq);
//                                } else {
//                                    heart.setImageDrawable(mActivity.getResources().getDrawable(R.drawable.ic_liked_home));
//                                    txt_heart_count.setText(String.valueOf(inum));
//
//                                    txt_heart_count.setVisibility(View.INVISIBLE);
//                                    heart.setVisibility(View.GONE);
//                                    heartAni.setVisibility(View.VISIBLE);
//                                    heartAni.playAnimation();
////                                heartAni.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));
//                                }
////                            EventBus.getDefault().post(new ForYouVideoLike((mHomeApiResponse.get(getAbsoluteAdapterPosition()).getVideoId()), "unliked", response.body().get("likecount")));
//                                mHomeApiResponse.get(getAbsoluteAdapterPosition()).setIsLiked(false);
//                                payload.putString("likes_status", "false");
//                            }
//
//                 /*       payload.putString("likes_count", response.body().get("likecount"));
//                        mHomeApiResponse.get(adapterPosition).setLikes(response.body().get("likecount"));*/
//                            notifyItemChanged(getAbsoluteAdapterPosition(), payload);
//                      /*  heartAni.cancelAnimation();
//                        heartAni.clearAnimation();
//                        heartAni.setVisibility(View.GONE);
//                        heart.setVisibility(View.VISIBLE);
//                        txt_heart_count.setVisibility(View.VISIBLE);*/
//                        }
//
//
//                        //   }
//
//                    }else{
//                        showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
//                    }
//                });

                parentLay.setOnLongClickListener(v -> {
                    moreLay.performClick();
                    return false;
                });

//                liveStreaming.setVisibility(Constants.ADDON_LIVE_STREAM ? VISIBLE : GONE);

                if (mActivity != null && mActivity.getClass().getSimpleName().equalsIgnoreCase("MultipleVideoActivity")) {
                  //  hotStreams.setVisibility(GONE);
                } else {
                  //  hotStreams.setVisibility(VISIBLE);
                }

                //Addon Live Stream
              /*  liveStreaming.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    Intent liveStreaming = new Intent(mActivity, StreamListActivity.class);
                    liveStreaming.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                    liveStreaming.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                    liveStreaming.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                    liveStreaming.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                    liveStreaming.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                    mActivity.startActivity(liveStreaming);
                });*/

                hotStreams.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    if(GetSet.isLogged()) {
                        if(AdminData.is_livestream.equals("0")){
                            Toast.makeText(mActivity,mActivity.getString(R.string.live_stream_service_unavailable),Toast.LENGTH_SHORT).show();
                        }else {
//                    Toast.makeText(mActivity, "hello "+mActivity.getClass().getSimpleName(), Toast.LENGTH_SHORT).show();
                            List<String> permissions = Arrays.asList(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO);
                            requestPermissionIfNeeded(permissions, new RequestCallback() {

                                @Override
                                public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                                     @NonNull List<String> deniedList) {
                                    if (allGranted) {
                                        //July9 recent changes...remove streamlist and then go to pklive...
                                       /* Intent liveStreaming = new Intent(mActivity, StreamListActivity.class);
                                        liveStreaming.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                                        liveStreaming.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                                        liveStreaming.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                                        liveStreaming.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                                        liveStreaming.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                                        mActivity.startActivity(liveStreaming);*/

                                        Intent intent = new Intent(mActivity, SwipeLiveActivity.class);
                                        intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                                        mActivity.startActivity(intent);
                                    }
                                }
                            });
                        }
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });

                search.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    // Ignore accidental click-throughs when Home activity is not the active foreground window.
                    if (mActivity == null
                            || mActivity.isFinishing()
                            || mActivity.isDestroyed()
                            || !mActivity.hasWindowFocus()
                            || !mActivity.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
                        return;
                    }
                    if(GetSet.isLogged()) {
                        Intent intent = new Intent(mActivity, SearchFragmentActivity.class);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_BROADCAST);
                        mActivity.startActivity(intent);
                    /*SearchFragmentsearchFragment = new SearchFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString(Constants.TAG_FROM, Constants.TAG_BROADCAST);
                    searchFragment.setArguments(bundle);*/
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });

                moreLay.setOnClickListener(v -> {
                    App.preventMultipleClick(moreLay);
                    if(GetSet.isLogged()) {
                        HomeBottomDialog bottomDialog = new HomeBottomDialog(mActivity);
                        bottomDialog.openMenu(mHomeApiResponse, getAbsoluteAdapterPosition(), this);
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });

                if (videoItem.getSoundtracks().getSoundId() == null)
                    lottieAudio.setVisibility(GONE);
                else if (videoItem.getSoundtracks().getSoundId().equals(""))
                    lottieAudio.setVisibility(GONE);
                else
                    lottieAudio.setVisibility(VISIBLE);

                lottieAudio.setOnClickListener(v -> {
                    App.preventMultipleClick(lottieAudio);
                    if(GetSet.isLogged()) {
                    /*if (videoItem.getPublisherId() != null) {
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), "sound");
                    }*/

                        if (videoItem.getSoundtracks().isUseAudio()) {
                            HomeResponse.Result item = videoItem;
                            //    clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_SOUND);
                            MusicListResponse.Result musicItem = new MusicListResponse().new Result();
                            musicItem.setSoundId(item.getSoundtracks().getSoundId());
                            musicItem.setSoundBy(item.getSoundtracks().getSoundBy());
                            musicItem.setTitle(item.getSoundtracks().getTitle());
                            musicItem.setSoundUrl(item.getSoundtracks().getSoundUrl());
                            musicItem.setIsFavorite(item.getSoundtracks().getIsFavorite());
                            musicItem.setCoverImage(item.getSoundtracks().getCoverImage());
                            musicItem.setDuration(item.getSoundtracks().getDuration());
                            Intent intent = new Intent(mActivity, VideoListActivity.class);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_MUSIC);
                            intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(musicItem));
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivityForResult(intent, Constants.MUSIC_REQUEST_CODE);
                        } else {
                            App.makeToast(mActivity.getString(R.string.audio_disabled_description));
                        }
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });



                musicLay.setOnClickListener(v -> {
                    App.preventMultipleClick(lottieAudio);
                    if(GetSet.isLogged()) {
                        if (videoItem.getSoundtracks().isUseAudio()) {
                            HomeResponse.Result item = videoItem;
                            //    clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_SOUND);
                            MusicListResponse.Result musicItem = new MusicListResponse().new Result();
                            musicItem.setSoundId(item.getSoundtracks().getSoundId());
                            musicItem.setSoundBy(item.getSoundtracks().getSoundBy());
                            musicItem.setTitle(item.getSoundtracks().getTitle());
                            musicItem.setSoundUrl(item.getSoundtracks().getSoundUrl());
                            musicItem.setIsFavorite(item.getSoundtracks().getIsFavorite());
                            musicItem.setCoverImage(item.getSoundtracks().getCoverImage());
                            musicItem.setDuration(item.getSoundtracks().getDuration());
                            Intent intent = new Intent(mActivity, VideoListActivity.class);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_MUSIC);
                            intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(musicItem));
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivityForResult(intent, Constants.MUSIC_REQUEST_CODE);
                        } else {
                            App.makeToast(mActivity.getString(R.string.audio_disabled_description));
                        }
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });

                profileFollowIcon.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    if(GetSet.isLogged()) {
                        getProfile(GetSet.getUserId(), videoItem.getPublisherId(), profileFollowIcon, videoItem, getAbsoluteAdapterPosition());
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });
                profileImage.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    if(GetSet.isLogged()) {
                        if (videoItem.getStream_name() != null && !videoItem.getStream_name().equals("")) {
                            showProgressDialog();
                            getStreamDetails(videoItem.getStream_name());

                        } else {
                            if (videoItem.getPublisherId() != null) {
//                            if (getAbsoluteAdapterPosition() == 0) {
                                Intent profile = new Intent(mActivity, OthersProfileActivity.class);
                                profile.putExtra(Constants.TAG_USER_ID, videoItem.getPublisherId());
                                profile.putExtra(Constants.TAG_USER_IMAGE, videoItem.getPublisherImage());
                                mActivity.startActivity(profile);
                            /*} else {
                                clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                            }*/
//                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                            }
                        }
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());

                });

                txt_title.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    if(GetSet.isLogged()) {
                        if (videoItem.getPublisherId() != null) {
//                        if (getAbsoluteAdapterPosition() == 0) {
                            Intent profile = new Intent(mActivity, OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, videoItem.getPublisherId());
                            profile.putExtra(Constants.TAG_USER_IMAGE, videoItem.getPublisherImage());
                            mActivity.startActivity(profile);
                       /* } else {
                            clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                        }*/
//                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                        }
                    /*App.preventMultipleClick(v);
                    if (apiType.equals(Constants.FOR_YOU)) {
                        if (videoItem.getPlaytype().equals("video"))
                            clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                    } else {
                        Log.e(TAG, "onItemClicked: :::::::::for1" );
                        clickListener.onItemClicked(videoItem, getAbsoluteAdapterPosition(), Constants.TAG_PROFILE);
                    }*/
                    }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
                });

            }
            else {
                icFavHeart.setVisibility(GONE);
                audioLay.setVisibility(GONE);
                requestManager
                        .load(videoItem.getStreamThumbnail() != null ? videoItem.getStreamThumbnail() : R.drawable.video_placeholder)
                        .centerCrop()
                        .into(video_thumbnail);
                leftSideView.setVisibility(GONE);
                leftSideVieww.setVisibility(GONE);
                bottomLay.setVisibility(GONE);

              /*  mainLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoItem.getAndroidUrl()));
                        mActivity.startActivity(browserIntent);
                    }
                });*/
                adLayView.setVisibility(VISIBLE);
                adLayView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //App.makeToast(mActivity.getString(R.string.delete));
                        try {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoItem.getAndroidUrl()));
                            mActivity.startActivity(browserIntent);
                        } catch (Exception e) {
                            Log.e(TAG, "onClick: "+e.getMessage() );
                        }
                    }
                });

                if (videoItem.getLink_type().equals("Button")) {
                    parentLay.setOnLongClickListener(v -> {
                        return false;
                    });
                    txt_title.setOnClickListener(v -> {
                        return;
                    });


//                    add_button.setVisibility(VISIBLE);
                    Log.d(TAG, "onBind: textcolor" + videoItem.getText_color());
//                    add_button.setTextColor(Color.parseColor(videoItem.getText_color()));
//                    add_button.setBackgroundColor(Color.parseColor(videoItem.getButton_color()));
//                    frame.setVisibility(GONE);
                } else {
                    parentLay.setOnLongClickListener(v -> {
                        return false;
                    });
                    txt_title.setOnClickListener(v -> {
                        return;
                    });
//                    frame.setVisibility(VISIBLE);
//                    add_button.setVisibility(GONE);
                }

                txt_title.setText(videoItem.getPostedBy());
                txt_description.setText(videoItem.getVideoDescription());

                audio_url = videoItem.getAndroidUrl();
                Log.d(TAG, "onBind_audio_url: " + audio_url);
            }


//            add_button.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    try {
//                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoItem.getAndroidUrl()));
//                        mActivity.startActivity(browserIntent);
//                        Log.d(TAG, "onClick_browserIntent: " + browserIntent);
//                    } catch (Exception e) {
//                        Toasty.error(mActivity, R.string.not_valid_url, Toasty.LENGTH_SHORT).show();
//                    }
//                }
//            });

        }

        void hideViewsOnZoom(float scaleLeve) {
            int visibility;
            if (scaleLeve > 1)
                visibility = GONE;
            else
                visibility = VISIBLE;

            progress_duration_time.setVisibility(visibility);
            leftSideView.setVisibility(visibility);
        }

        private void addReadMore(final String text, final LinkEllipseTextView textView) {
            SpannableString ss = new SpannableString(text.substring(0, 100) + "... Read more");
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(View view) {
                    addReadLess(text, textView);
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        ds.setColor(mActivity.getResources().getColor(R.color.colorAccent));
                    } else {
                        ds.setColor(mActivity.getResources().getColor(R.color.colorAccent));
                    }
                }
            };
            ss.setSpan(clickableSpan, ss.length() - 10, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            textView.setText(ss);
            textView.setMovementMethod(LinkMovementMethod.getInstance());
        }

        private void addReadLess(final String text, final LinkEllipseTextView textView) {
            SpannableString ss = new SpannableString(text + " Read less");
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(View view) {
                    addReadMore(text, textView);
                }
                @Override
                public void updateDrawState(TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        ds.setColor(mActivity.getResources().getColor(R.color.colorAccent));
                    } else {
                        ds.setColor(mActivity.getResources().getColor(R.color.colorAccent));
                    }
                }
            };
            ss.setSpan(clickableSpan, ss.length() - 10, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            textView.setText(ss);
            textView.setMovementMethod(LinkMovementMethod.getInstance());
        }

        @Override
        public void setFavourite(boolean favourite, ArrayList<HomeResponse.Result> result, int adapterPosition) {
            mHomeApiResponse.get(adapterPosition).setVideoIsFavorite(favourite);
//            notifyItemChanged(adapterPosition);
        }

        @Override
        public void setPlayback(boolean b, int adapterPosition, String tagPlayback) {
            clickListener.onItemClicked(b, adapterPosition, Constants.TAG_PLAYBACK);
        }

        @Override
        public void setVideoReport(boolean b, int adapterPosition) {
            mHomeApiResponse.get(adapterPosition).setIsVideoReported(b);
//            notifyItemChanged(adapterPosition);
        }

        @Override
        public void checkStoragePermissions() {
            clickListener.onItemClicked(true, getAbsoluteAdapterPosition(), Constants.TAG_PERMISSION);
        }

        @Override
        public void moveToIntent(Intent intent) {
//            clickListener.onItemClicked(intent, getAbsoluteAdapterPosition(), Constants.TAG_INTENT);
            if (intent.hasExtra(Constants.TAG_EDIT)) {
                clickListener.onItemClicked(intent, getAbsoluteAdapterPosition(), Constants.TAG_EDIT);
            } else {
                mActivity.startActivity(intent);
            }
        }

        @Override
        public void setVideoDeleted(boolean isDeleted, String videoId) {
            if (isDeleted) {
                clickListener.onItemClicked(videoId, getAbsoluteAdapterPosition(), Constants.TAG_DELETE);
            }
        }
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
    }


    private void openGiftDialog() {

        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_gift_home, null);
        giftDialog = new BottomSheetDialog(mActivity, R.style.BottomSheetDialog); // Style here
        giftDialog.setContentView(sheetView);

        giftDialog.setOnDismissListener(dialogInterface -> {

        });

        viewPager = sheetView.findViewById(R.id.view);
        sendLay = sheetView.findViewById(R.id.sendLay);
        txtAttachmentName = sheetView.findViewById(R.id.txtAttachmentName);
        txtSend = sheetView.findViewById(R.id.txtSend);
        pagerIndicator = sheetView.findViewById(R.id.pagerIndicator);
        giftNullLay = sheetView.findViewById(R.id.nullLay);
        giftNullImage = sheetView.findViewById(R.id.nullImage);
        giftNullText = sheetView.findViewById(R.id.nullText);

        giftNullText.setText(mActivity.getString(R.string.no_gift_founded));
        giftNullText.setTextColor(ContextCompat.getColor(mActivity, R.color.colorWhite));
        giftNullImage.setImageDrawable(ContextCompat.getDrawable(mActivity, R.drawable.home_gift));
        txtSend.setVisibility(GONE);

        setViewPager();
        giftDialog.show();

        txtSend.setOnClickListener(view -> {
            if (selectedGift!=null) {
                sendGift();
                txtSend.setVisibility(GONE);
            }
//            txtAttachmentName.setText("");
        });
    }

    private void setViewPager() {
        int count;
        if (AdminData.giftList.size() <= ITEM_LIMIT) {
            count = 1;
        } else {
            count = AdminData.giftList.size() % ITEM_LIMIT == 0 ? AdminData.giftList.size() / ITEM_LIMIT : (AdminData.giftList.size() / ITEM_LIMIT) + 1;
        }


        if (giftNullLay != null) {
            if (!AdminData.giftList.isEmpty()) {
                viewPager.setVisibility(VISIBLE);
                giftNullLay.setVisibility(GONE);
                pagerIndicator.setVisibility(VISIBLE);
            } else {
                giftNullLay.setVisibility(VISIBLE);
                viewPager.setVisibility(View.INVISIBLE);
                pagerIndicator.setVisibility(GONE);
            }
        }

        ViewPagerAdapter pagerAdapter = new ViewPagerAdapter(mActivity, count, Constants.TYPE_GIFTS);
        viewPager.setAdapter(pagerAdapter);
        pagerIndicator.setViewPager(viewPager);
        viewPager.setCurrentItem(0);

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                loadItems();
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    public class ViewPagerAdapter extends PagerAdapter {
        private final Context context;
        private int count = 0;
        private String type = "";

        public ViewPagerAdapter(Context context, int count, String type) {
            this.context = context;
            this.type = type;
            this.count = count;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.layout_stickers, container, false);
            recyclerView = itemView.findViewById(R.id.recyclerView);

            loadItems();

            container.addView(itemView, 0);
            return itemView;
        }

        @Override
        public int getCount() {
            return count;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup view, int position, @NonNull Object object) {
            view.removeView((View) object);
        }
    }

    private void loadItems() {
        /*Set Array list by 8*/
        int start = viewPager.getCurrentItem() * ITEM_LIMIT;
        int end = start + (ITEM_LIMIT - 1);

        if (end > AdminData.giftList.size()) {
            end = AdminData.giftList.size() - 1;
        } else if (AdminData.giftList.size() <= end) {
            end = AdminData.giftList.size() - 1;
        }
        loadGifts(start, end);
    }

    private void loadGifts(int start, int end) {

        tempGiftList = new ArrayList<>();

        /*tempGiftList used only for display, For send AdminData.giftList used*/

        for (int i = start; i <= end; i++) {
            tempGiftList.add(AdminData.giftList.get(i));
        }
        giftAdapter = new GiftAdapter(mActivity, tempGiftList, this);
        Timber.d("loadGifts: %s", new Gson().toJson(tempGiftList));
        stickerLayoutManager = new GridLayoutManager(mActivity, 2, GridLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(stickerLayoutManager);
        ((SimpleItemAnimator) Objects.requireNonNull(recyclerView.getItemAnimator())).setSupportsChangeAnimations(false);
        recyclerView.setAdapter(giftAdapter);
        giftAdapter.notifyDataSetChanged();

    }

    public void sendGift() {

        if (NetworkReceiver.isConnected()) {
            if (SelectedVideoPosition >= 0) {
                Log.e(TAG, "sendGift: ::::::"+new Gson().toJson(selectedGift) );
                HashMap<String, String> map = new HashMap<>();
                map.put(Constants.TAG_USER_ID, GetSet.getUserId());
                map.put(Constants.TAG_VIDEO_ID, String.valueOf(mHomeApiResponse.get(SelectedVideoPosition).getVideoId()));
                map.put(Constants.TAG_GIFT_ID, selectedGift.getGiftId());
                map.put(Constants.TAG_GEMS_EARNINGS, "" + selectedGift.getGiftGems());
                map.put(Constants.TAG_GEMS_COUNT, /*"1"*/ + (SharedPref.getString(SharedPref.IS_PREMIUM_MEMBER, "false").equals("true") ?
                        AdminData.giftList.get(giftPosition).getGiftGemsPrime() : AdminData.giftList.get(giftPosition).getGiftGems()) +"");
                Timber.d("sendGift: %s", App.getGsonPrettyInstance().toJson(map));

                Call<Map<String, String>> call = apiInterface.sendGift(map);
                call.enqueue(new Callback<Map<String, String>>() {

                    @Override
                    public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                        if (response.isSuccessful()) {
                            if (response.body() != null && response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                                Timber.d("onResponse: %s", App.getGsonPrettyInstance().toJson(response.body()));
                                giftDialog.dismiss();
                                selectedGift=null;
                                // update home following video
                                EventBus.getDefault().post(new FollowingUpdateGiftMessageCount(mHomeApiResponse.get(SelectedVideoPosition).getVideoId(), "gift", response.body().get("giftcount")));

                                Bundle payload = new Bundle();
                                payload.putString("gift_count", response.body().get("giftcount"));
                                mHomeApiResponse.get(SelectedVideoPosition).setVideoGiftCounts(response.body().get("giftcount"));
                                notifyItemChanged(SelectedVideoPosition, payload);


                            } else if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast("Account is blocked");
                                GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(mActivity).clearDB();
                                Intent logout = new Intent(mActivity, LoginActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mActivity.startActivity(logout);
                            }
                        }
                    }

                    @Override

                    public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {

                    }
                });
            }

        } else {
            Toasty.error(mActivity, mActivity.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void openCommentList(String publisherId, String videoId, int adapterPosition) {

        commentList.clear();
        tagged_user_id = "";
        tagged_user_name = "";
        list_tagged_user_ids.clear();
        list_tagged_user_names.clear();

        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_video_commend_view, null);
        commentListDialog = new BottomSheetDialog(mActivity, R.style.VideoCommentDialog); // Style here

        commentListDialog.setContentView(sheetView);

        commentListDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);

        addComment = sheetView.findViewById(R.id.addComment);
        commentCount = sheetView.findViewById(R.id.commentCount);
        commentRec = sheetView.findViewById(R.id.commentRec);
        sendCommentLay = sheetView.findViewById(R.id.sendCommentLay);
        rootView = sheetView.findViewById(R.id.rootView);
        headerBottom = sheetView.findViewById(R.id.headerBottom);
        mSwipeVideoComment = sheetView.findViewById(R.id.mSwipeVideoComment);
        ImageView btnClose = sheetView.findViewById(R.id.btnClose);
        noCommands = sheetView.findViewById(R.id.noCommands);
        noCommentLay = sheetView.findViewById(R.id.noCommentLay);
        mSwipeVideoComment.setColorSchemeColors(ContextCompat.getColor(mActivity.getApplicationContext(), R.color.colorPrimary));
        commentListDialog.show();

        commendAdapter = new CommentAdapter(mActivity.getApplicationContext(), commentList, publisherId, videoId, adapterPosition, new AdapterItemClickListener() {
            @Override
            public void onItemClicked(Object o, int position, String type) {
                if(GetSet.isLogged()) {
                    if (type.equals(Constants.TAG_USER_NAME)) {
                        String userName = (String) o;
                        if (userName.equals(GetSet.getUserName())) {
                            Intent profile = new Intent(mActivity.getApplicationContext(), MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_EDIT, true);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        } else {
                            Intent profile = new Intent(mActivity.getApplicationContext(), OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_NAME, userName);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            mActivity.startActivity(profile);
                        }
                        clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                    } else {
                        clickListener.onItemClicked(false, adapterPosition, Constants.TAG_PLAYBACK);
                        if (type.equals(Constants.TAG_USERS)) {
                            String userId = (String) o;
                            if (userId.equals(GetSet.getUserId())) {
                                Intent profile = new Intent(mActivity, MyProfileActivity.class);
                                profile.putExtra(Constants.TAG_EDIT, true);
                                profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                mActivity.startActivity(profile);
                            } else {
                                Intent profile = new Intent(mActivity, OthersProfileActivity.class);
                                profile.putExtra(Constants.TAG_USER_ID, userId);
                                profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                mActivity.startActivity(profile);
                            }
                        }
                    }
                }else showLoginBtmsheet(mActivity,mActivity.getSupportFragmentManager());
            }
        });
        linearLayoutManager = new LinearLayoutManager(mActivity.getApplicationContext());
        commentRec.setLayoutManager(linearLayoutManager);
        commentRec.setAdapter(commendAdapter);

        /*mSwipeVideoComment.setOnRefreshListener(() -> swipeRefresh(true, videoId, adapterPosition));*/


        //addComment.setVisibility(View.INVISIBLE/);
        videoScrollListener = new OnVerticalScrollListener() {
            @Override
            public void onScrolledToBottom() {
                super.onScrolledToBottom();
                if (commentList.size() <= lastOffsetVideo) return;
                else lastOffsetVideo = commentList.size();

                loadMoreCheckVideoCommand = "loadmore";
                Log.e("videoDialog", "-" + "cmmentapicall");
                getCommand(lastOffsetVideo, videoId, adapterPosition);

            }
        };
        commentRec.addOnScrollListener(videoScrollListener);


        sendCommentLay.setVisibility(View.INVISIBLE);
        swipeRefresh(true, videoId, adapterPosition);

        btnClose.setOnClickListener(v -> {
            if (mCommentsEditText != null)
                addComment.setText(mCommentsEditText.getText().toString());
            loadMoreCheckVideoCommand = "initial";
            commentList.clear();
            clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            commentListDialog.setDismissWithAnimation(true);
            if (commentListDialog.isShowing()) commentListDialog.dismiss();
            if (commentEditDialog != null && commentEditDialog.isShowing())
                commentEditDialog.dismiss();
        });

        sendCommentLay.setOnClickListener(v -> {
            topBottomSheet(videoId, adapterPosition, addComment.getText().toString());
        });

        commentListDialog.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
//                    Timber.i("keyCode check %s" , VideoCommentSentDialog.isShowing());
                if (commentEditDialog != null && commentEditDialog.isShowing()) {
                    commentEditDialog.dismiss();
                    return true;
                } else {
                    return false;
                }
            }
            Timber.i("keyCode check %s", "return");
            return false;
        });

        commentListDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                clickListener.onItemClicked(true, adapterPosition, Constants.TAG_PLAYBACK);
            }
        });
    }

    private void topBottomSheet(String videoId, int adapterPosition, String setText) {

        View commentSentDialog = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_comment_sent, null);
        commentEditDialog = new BottomSheetDialog(mActivity, R.style.SecondaryBottomSheet);

        commentEditDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        commentEditDialog.setContentView(commentSentDialog);
        commentEditDialog.getBehavior().setHideable(true);
        commentEditDialog.setCanceledOnTouchOutside(true);

        mCommentsEditText = commentSentDialog.findViewById(R.id.socialAutoCompleteTextView);
        sendComment = commentSentDialog.findViewById(R.id.sendComment);

        mCommentsEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                commentEditDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            } else {
                commentEditDialog.dismiss();
            }
        });
        lastOffsetVideo = 0;
        mCommentsEditText.requestFocus();
        MentionArrayAdapter<UserMention> adapter = new MentionArrayAdapter<>(mActivity);
//        mCommentsEditText.setMentionAdapter(adapter);
        ListView mentionsList = commentSentDialog.findViewById(R.id.userListView);
        mentionsList.setAdapter(adapter);
        Toast[] singleTonToast = new Toast[1];

        Handler mainHandler = new Handler(Looper.getMainLooper());
        final long[] lastEdited = {0};
        Runnable inputFinishChecker = new Runnable() {
            @Override
            public void run() {
                if (System.currentTimeMillis() > lastEdited[0] + 500 - 200) {
                    if (!TextUtils.isEmpty(mCommentsEditText.getText()) && searchUser) {
                        String s = mCommentsEditText.getText().toString();
                        if ((s.length() - s.replaceAll("@", "").length()) > 5) {
                            if (singleTonToast.length > 0 && singleTonToast[0] != null)
                                singleTonToast[0].cancel();
                            singleTonToast[0] = Toasty.info(mActivity.getApplicationContext(),
                                    "Only 5 tags allowed");
                            singleTonToast[0].show();
                            return;
                        }
                        final String q = getMentionsSuggestionQuery(s, mCommentsEditText.getSelectionEnd());
                        if (q.length() > 0) {
                            // TODO: fetch users for q
                            getLiveUsersForQuery(q, result -> {
//                                mentionsCache.clear();
                                adapter.clear();
                                adapter.notifyDataSetChanged();
                                mentionsCache.addAll(
                                        Stream.of(result)
                                                .map(result1 -> {
                                                            // for some difficulties we have to send the Mention
                                                            adapter.add(new UserMention(result1.getUserId(), result1.getUsername(),
                                                                    result1.getDisplayname(), result1.getAvatar()));
                                                            return new Mention2(result1.getUserId(), result1.getUsername(),
                                                                    result1.getName(), result1.getAvatar());
                                                        }
                                                )
                                                .collect(Collectors.toList())
                                );
                                Timber.d("getLiveUsersForQuery: %s", new Gson().toJson(mentionsCache));
                                if (adapter.getCount() > 0) {
                                    adapter.getFilter().filter(q);
                                    adapter.notifyDataSetChanged();
                                    mentionsList.setVisibility(VISIBLE);
                                } else {
                                    mentionsList.setVisibility(GONE);
                                }
                            });
                        } else {
                            adapter.clear();
                            adapter.notifyDataSetChanged();
                            mentionsList.setVisibility(GONE);
                        }
                    } else {
                        adapter.clear();
                        adapter.notifyDataSetChanged();
                        mentionsList.setVisibility(GONE);
                    }
                }
            }
        };

            /*mCommentsEditText.setThreshold(1);
            mCommentsEditText.setDropDownAnchor(R.id.rootView);
            mCommentsEditText.setDropDownHeight(0);  // don't show popup*/

        mCommentsEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {


            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mainHandler.removeCallbacks(inputFinishChecker);
                if (s.toString().length() >= 250) {
                    Toasty.info(mActivity.getApplicationContext(), R.string.max_reached, Toasty.LENGTH_SHORT).show();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                lastEdited[0] = System.currentTimeMillis();
                mainHandler.postDelayed(inputFinishChecker, 500);
            }
        });

        mentionsList.setOnItemClickListener((parent, view, position, id) -> {
            final String selected = adapter.getItem(position).toString();
//            Timber.d("setOnItemClickListener: selected %s, %s", position, selected);
            if (mCommentsEditText.getMentions().contains(selected)) {
                Toasty.info(mActivity.getApplicationContext(),
                        mActivity.getString(R.string.already_tagged)).show();
                return;
            }
            getReplacedText(mCommentsEditText, selected, mCommentsEditText.getSelectionEnd());
            mentionsList.setVisibility(GONE);
            mainHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    searchUser = true;
                }
            }, 1000);
        });

//            userRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//            commentUserAdapter = new CommentUserAdapter(liveUser);
//            userRecyclerView.setAdapter(commentUserAdapter);
//            userRecyclerView.setHasFixedSize(true);

        mCommentsEditText.setText(setText);
        InputMethodManager imm = (InputMethodManager) mActivity.getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(mCommentsEditText, InputMethodManager.SHOW_IMPLICIT);
        lastOffsetVideo = 0;
        if (mActivity != null && !mActivity.isFinishing()) {
            commentEditDialog.show();
        }
        mCommentsEditText.requestFocus();

        sendComment.setOnClickListener(v -> {
            if (!Objects.requireNonNull(mCommentsEditText.getText()).toString().isEmpty()) {
                postComments(mCommentsEditText.getText().toString(), videoId, adapterPosition);
                mCommentsEditText.setText("");
                addComment.setText("");
            }
        });

        commentEditDialog.setOnCancelListener(dialog -> {
            if (mCommentsEditText != null)
                addComment.setText(mCommentsEditText.getText().toString());
            loadMoreCheckVideoCommand = "initial";
            commentList.clear();
            App.hideKeyboardActivity(mActivity);
            /*videoCommandBottomDialog.setDismissWithAnimation(true);
            videoCommandBottomDialog.dismiss();*/
            commentEditDialog.dismiss();
        });
    }

    @NonNull
    private String getMentionsSuggestionQuery(@NonNull String s, int position) {
        final int end = position;
        int start = -1;
        position--;
        while (position >= 0) {
            char c = s.charAt(position);
            if (CharMatcher.whitespace().matches(c)) {
                return "";  // User just typed space, we don't show suggestions
            } else if (c == '@') {
                if (start != -1) return s.substring(start, end);
                else return "";
            } else {
                start = position;
                position--;
            }
        }
        return "";
    }

    public void getLiveUsersForQuery(
            @NonNull String q,
            @NonNull NetworkResultCallback<List<UserList.Result>> callback
    ) {
        if (NetworkReceiver.isConnected()) {
            Map<String, String> map = new HashMap<>();
            map.put("user_id", GetSet.getUserId());
            map.put("token", GetSet.getAuthToken());
            map.put("search_key", q);

            Call<UserList> call = apiInterface.getUsers(map);
            call.enqueue(new Callback<UserList>() {
                @Override
                public void onResponse(@NonNull Call<UserList> call, @NonNull Response<UserList> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Success
                        if (response.body().getResult() != null)
                            callback.onResult(response.body().getResult());
                    } else {
                        onFailure(call, new Exception(String.format(Locale.ENGLISH, "Unexpected response %d", response.code())));
                    }
                }

                @Override
                public void onFailure(@NonNull Call<UserList> call, @NonNull Throwable t) {
                    call.cancel();
                    // Handle err
                    Timber.e(t);
                }
            });
        }
    }

    public void getReplacedText(EditText editText, String selected,
                                int lastCursorPosition) {
        String toString = editText.getText().toString();
        StringBuilder builder = new StringBuilder(toString);
        int end = lastCursorPosition;
        int start = -1;
        lastCursorPosition--;
        while (lastCursorPosition >= 0) {
            char c = toString.charAt(lastCursorPosition);
            if (c == '@') {
                if (start == -1) start = lastCursorPosition;
                break;
            } else {
                start = lastCursorPosition;
                lastCursorPosition--;
            }
        }
        builder.replace(start, end, selected);
        editText.setText(builder.toString());
        editText.setSelection(builder.toString().length());
        searchUser = false;
    }

    public void getCommand(int currentPage, String videoId, int adapterPosition) {

        if (noCommentLay.getVisibility() == VISIBLE) noCommentLay.setVisibility(GONE);

        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_VIDEO_ID, videoId);
            map.put(Constants.TAG_OFFSET, String.valueOf(currentPage));
            map.put(Constants.TAG_LIMIT, "20");

            Timber.d("getCommentParams: %s", new Gson().toJson(map));

            Call<VideoCommentResponse> call = apiInterface.getVideoComments(map);
            call.enqueue(new Callback<VideoCommentResponse>() {
                @Override
                public void onResponse(@NotNull Call<VideoCommentResponse> call, @NotNull Response<VideoCommentResponse> response) {

                    if (response.isSuccessful()&&response.body()!=null&&response.body().getStatus() != null) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            try{
                                noCommentLay.setVisibility(GONE);
                                commentRec.setVisibility(VISIBLE);

                                if (response.body().getIsUserCanComment()) {
                                    sendCommentLay.setVisibility(VISIBLE);
                                } else {
                                    sendCommentLay.setVisibility(View.INVISIBLE);
                                }

                                if (loadMoreCheckVideoCommand.equals("initial")) {
                                    commentList.clear();
                                    commentList.addAll(response.body().getResult());
                                    swipeRefresh(false, videoId, adapterPosition);
                                    mSwipeVideoComment.setEnabled(false);
                                    commentRec.addOnScrollListener(videoScrollListener);

                                    Bundle payload = new Bundle();
                                    mHomeApiResponse.get(adapterPosition).setVideoCommentCounts(String.valueOf(response.body().getCommentcount()));
                                    payload.putString("video_comment_count", String.valueOf(response.body().getCommentcount()));
                                    notifyItemChanged(adapterPosition, payload);

                                    commentCount.setText(response.body().getCommentcount() + " " + mActivity.getResources().getString(R.string.comments));
                                    //commentCount.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));

                                } else if (loadMoreCheckVideoCommand.equals("loadmore")) {
                                    commentList.addAll(response.body().getResult());
                                }

                                commendAdapter.notifyDataSetChanged();

                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        } else if (response.body().getStatus().equals(Constants.TAG_FALSE)) {
                            swipeRefresh(false, videoId, adapterPosition);
                            mSwipeVideoComment.setEnabled(false);

                            /*if (response.body().getIsUserCanComment()) {
                                sendCommentLay.setVisibility(VISIBLE);
                                Timber.d("getcommand onResponse: true");
                            } else {
                                Timber.d("getcommand  onResponse: false");
                                sendCommentLay.setVisibility(View.INVISIBLE);
                            }*/

                            //sep1 newly added
                            Boolean canComment = response.body().getIsUserCanComment();
                            if (Boolean.TRUE.equals(canComment)) {
                                sendCommentLay.setVisibility(View.VISIBLE);
                            } else {
                                sendCommentLay.setVisibility(View.INVISIBLE);
                            }

                            if (commentList.size() == 0) {
                                noCommentLay.setVisibility(VISIBLE);
                                commentRec.setVisibility(GONE);
                            }
                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast("Account is blocked");
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mActivity).clearDB();
                            Intent logout = new Intent(mActivity, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mActivity.startActivity(logout);
                        }
                    }
                }

                @Override
                public void onFailure(@NotNull Call<VideoCommentResponse> call, @NotNull Throwable t) {
                    call.cancel();
                    App.makeToast(mActivity.getString(R.string.something_went_wrong));
                }
            });
        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void swipeRefresh(final boolean refresh, String videoId, int adapterPosition) {

        mSwipeVideoComment.setRefreshing(refresh);

        if (refresh) {
            lastOffsetVideo = 0;
            currentPage = 0;
            loadMoreCheckVideoCommand = "initial";
            getCommand(currentPage, videoId, adapterPosition);
        }
    }

    public void postComments(final String comments, String videoId, int adapterPosition) {

        if (NetworkReceiver.isConnected()) {
            Tagged tagged = getTagged(mentionsCache, mCommentsEditText.getMentions());
            Timber.d("Mentions: ids=%s names=%s", tagged.getCommaSeparatedTaggedIdList(),
                    tagged.getCommaSeparatedTaggedNameList());
                    /*tagged_user_id = getTaggedUserIds(mentionsCache, mCommentsEditText.getMentions());
                    tagged_user_name = getTaggedUserNames(mentionsCache, mCommentsEditText.getMentions());*/
            Map<String, String> map = new HashMap<>();
            map.put("user_id", GetSet.getUserId());
            map.put("video_id", videoId);
            map.put("tagged_user_id", tagged.getCommaSeparatedTaggedNameList());
            map.put("tagged_id", tagged.getCommaSeparatedTaggedIdList());
            map.put("token", GetSet.getAuthToken());
            map.put("comment", comments);
            Timber.d("postComments: params %s", App.getGsonPrettyInstance().toJson(map));

            loadMoreCheckVideoCommand = "initial";
            mSwipeVideoComment.setEnabled(true);
            mSwipeVideoComment.setRefreshing(false); //changed for comment refresh
            commentEditDialog.dismiss();

            Call<Map<String, String>> call3 = apiInterface.postComments(map);
            call3.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NonNull Call<Map<String, String>> call, @NonNull Response<Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        Map<String, String> data = response.body();
//                        Timber.d("onResponse: %s", new Gson().toJson(response.body()));
                        if (data != null && data.get(Constants.TAG_STATUS).equals("true")) {
                            list_tagged_user_ids.clear();
                            list_tagged_user_names.clear();
                            tagcomment = "";
                            tagcomment = "";
                            tagged_user_name = "";
                            tagged_user_id = "";

                            lastOffsetVideo = 0;
                            currentPage = 0;

                            Bundle payload = new Bundle();
                            mHomeApiResponse.get(adapterPosition).setVideoCommentCounts(data.get("commentcount"));
                            payload.putString("video_comment_count", data.get("commentcount"));
                            notifyItemChanged(adapterPosition, payload);

                            commentRec.clearOnScrollListeners();
                            commentRec.scrollToPosition(0);
                            loadMoreCheckVideoCommand = "initial";
                            getCommand(0, videoId, adapterPosition);

                            commentCount.setText(data.get("commentcount") + " " + mActivity.getApplicationContext().getResources().getString(R.string.comments));
                            commentCount.startAnimation(AnimationUtils.loadAnimation(mActivity.getApplicationContext(), R.anim.anim_zoom_out));

                        }
                    }
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    call.cancel();
                    Timber.d("onFailure: %s", "response- failure");
                }
            });

        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    public static Tagged getTagged(ArrayList<Mention2> mentionsCache, List<String> mentions) {
        Timber.d("getTagged: %s %s", new Gson().toJson(mentionsCache), mentions);
        final Tagged tagged = new Tagged();
        ArrayList<Mention2> tempList = new ArrayList<Mention2>(new LinkedHashSet<Mention2>(mentionsCache));
        for (String name : mentions) {
            Timber.d("Comparing: %s with %s", tempList, name);
            for (Mention2 mention2 : tempList) {
                if (name.equals(mention2.getUsername().toString().trim())) {
                    if (!tagged.getTaggedIdsList().contains(mention2)) {
                        final Mention2 m2 = mention2;
                        tagged.addTaggedEntry(m2.getId(), m2.getUsername().toString());
                    }
                }
            }
        }
        return tagged;
    }

    private void followAPI(String publisherId, String publisherImage, ImageView
            profileFollowIcon, HomeResponse.Result videoItem, int position) {

        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(publisherId);
            followRequest.setFollowerId(GetSet.getUserId());
            followRequest.setType(Constants.TAG_FOLLOW_USER);


            Timber.d("followUnfollowUser: %s", App.getGsonPrettyInstance().toJson(followRequest));

            Call<Map<String, String>> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {


                    try{
                        Map<String, String> followResponse = response.body();

                        if (followResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {

                            String userType = "";
                            if (GetSet.getUserId() != null) {
                                userType = (publisherId).equals(GetSet.getUserId()) ? "" : publisherId;
                                Timber.i("userType %s", userType);
                            }

                            EventBus.getDefault().post(new FollowingProfileUpdate(publisherId, publisherImage, userType));

                            Timber.d("onResponse: %s=> ", App.getGsonPrettyInstance().toJson(followResponse));
                            clickListener.onItemClicked(videoItem, position, Constants.TAG_FOLLOWFROM_OTHERS);
                            profileFollowIcon.clearAnimation();

                            Bundle payload = new Bundle();
                            for (int i = 0; i < mHomeApiResponse.size(); i++) {
                                if (mHomeApiResponse.get(i).getPublisherId().equals(publisherId)) {
                                    mHomeApiResponse.get(i).setFollowedUser(true);
                                    payload.putString("follow", "true");
                                    notifyItemChanged(i, payload);
                                }
                            }
                        }
                    }catch(NullPointerException e){
                        e.printStackTrace();
                    }


                }

                @Override
                public void onFailure
                        (@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void getProfile(String getUserId, String publisherId, ImageView
            profileFollowIcon, HomeResponse.Result videoItem, int position) {

        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(publisherId);
            Timber.d("getProfilechat params: %s", App.getGsonPrettyInstance().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);

            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {

                    try{
                        if (response.isSuccessful()) {
                            profile = response.body();
                            if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                                block_status = profile.getBlockedByMe();
                                Log.d(TAG, "onResponse_block_status: " + block_status);
                                if (block_status.equals("true")) {
                                    Toast.makeText(mActivity, "User Blocked...", Toast.LENGTH_SHORT).show();
                                } else {
                                    profileFollowIcon.startAnimation(AnimationUtils.loadAnimation(mActivity, R.anim.anim_zoom_out));
                                    followAPI(videoItem.getPublisherId(), videoItem.getPublisherImage(), profileFollowIcon, videoItem, position);
                                    clickListener.onItemClicked(videoItem, position, Constants.TAG_FOLLOW);
                                }
                            }
                        }

                    }catch(NullPointerException e){
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        }
    }


    private void favApi(ArrayList<HomeResponse.Result> mHomeApiResponse, int adapterPosition, String type, HomeVideoAdapter.VideoAdapterListener adapterListener) {
        if (NetworkReceiver.isConnected()) {
            if (mHomeApiResponse == null || mHomeApiResponse.isEmpty() || adapterPosition < 0 || adapterPosition >= mHomeApiResponse.size()) {
                Timber.e("favApi: invalid position or empty list. Position: %d, size: %d", adapterPosition, mHomeApiResponse == null ? 0 : mHomeApiResponse.size());
                return;
            }
            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_TOKEN, GetSet.getAuthToken());
            map.put(Constants.TAG_ADDIDTOFAV, mHomeApiResponse.get(adapterPosition).getVideoId());
            map.put(Constants.TAG_FAV_TYPE, type);
            Timber.d("sendReport: %s", new Gson().toJson(map));

            Call<Map<String, String>> call = apiInterface.setFav(map);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    if (mHomeApiResponse == null || mHomeApiResponse.isEmpty() || adapterPosition < 0 || adapterPosition >= mHomeApiResponse.size()) {
                        Timber.e("favApi onResponse: stale position, ignoring. Position: %d, size: %d", adapterPosition, mHomeApiResponse == null ? 0 : mHomeApiResponse.size());
                        return;
                    }
                    if (response.isSuccessful()) {
                        Bundle payload = new Bundle();
                        int favCount =mHomeApiResponse.get(adapterPosition).getFav_count();
                        Map<String, String> reportResponse = response.body();
                        if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            if (reportResponse.get(Constants.TAG_MESSAGE).equals(Constants.TAG_UNN_FAV)) {
                                mHomeApiResponse.get(adapterPosition).setVideoIsFavorite(false);
                                payload.putString("Fav", "false");
//                                adapterListener.setFavourite(false, mHomeApiResponse, adapterPosition);
//                                App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.add_fav_video_removed), mActivity.getApplicationContext().getResources().getColor(R.color.colorBlack));
                            } else {
                                mHomeApiResponse.get(adapterPosition).setVideoIsFavorite(true);
                                payload.putString("Fav", "true");
//                                adapterListener.setFavourite(true, mHomeApiResponse, adapterPosition);
//                                App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.add_fav_video_success), mActivity.getApplicationContext().getResources().getColor(R.color.color_green));
                            }
                            payload.putString("FavCount", response.body().get("fave_count"));
                            mHomeApiResponse.get(adapterPosition).setFav_count(Integer.parseInt(
                                    (response.body().get("fave_count")!=null)? response.body().get("fave_count"):"1" ));
                            notifyItemChanged(adapterPosition, payload);
//                            EventBus.getDefault().post(new FollowingProfileUpdate(mHomeApiResponse.get(adapterPosition).getPublisherId(), mHomeApiResponse.get(adapterPosition).getPublisherImage(), userType));

                        } else if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast("Account is block");
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mActivity).clearDB();
                            Intent logout = new Intent(mActivity, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mActivity.startActivity(logout);
                        }
                        else
                            App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                    } else {
                        App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                    }

                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    call.cancel();
                    App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                }
            });
        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }


    private void heartFun(int adapterPosition) {
        if (NetworkReceiver.isConnected()) {

            // Prevent crash
            if (mHomeApiResponse == null || mHomeApiResponse.isEmpty() || adapterPosition < 0 || adapterPosition >= mHomeApiResponse.size()) {
                Timber.e("Invalid adapterPosition or empty list. Position: %d, List size: %d", adapterPosition, mHomeApiResponse == null ? 0 : mHomeApiResponse.size());
                return;
            }

            Map<String, String> map = new HashMap<>();
            map.put("user_id", GetSet.getUserId());
            map.put("video_id", mHomeApiResponse.get(adapterPosition).getVideoId());
            map.put("token", GetSet.getAuthToken());



            Call<Map<String, String>> call = apiInterface.getHeartStatus(map);

            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {

                    Timber.d("onResponse: %s", response.body());
                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()  && response.body().get(Constants.TAG_STATUS) != null){
                        if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {

                            try{
                                Timber.d("onResponse: %s", response.body());
                                likePrevent = false;

                                String userType = "";
                                String publisherId = mHomeApiResponse.get(adapterPosition).getPublisherId();

                                if (GetSet.getUserId() != null) {
                                    userType = (publisherId).equals(GetSet.getUserId()) ? "" : publisherId;
                                    Timber.i("userType %s", userType);
                                }

                                Bundle payload = new Bundle();
                                if (response.body().get("message").equals("UnLiked Successfully")) {
                                    EventBus.getDefault().post(new ForYouVideoLike((mHomeApiResponse.get(adapterPosition).getVideoId()), "unliked", response.body().get("likecount")));
                                    mHomeApiResponse.get(adapterPosition).setIsLiked(false);
                                    payload.putString("likes_status", "false");
                                } else {
                                    EventBus.getDefault().post(new ForYouVideoLike((mHomeApiResponse.get(adapterPosition).getVideoId()), "liked", response.body().get("likecount")));
                                    mHomeApiResponse.get(adapterPosition).setIsLiked(true);
                                    payload.putString("likes_status", "true");
                                }
                                payload.putString("likes_count", response.body().get("likecount"));
                                mHomeApiResponse.get(adapterPosition).setLikes(response.body().get("likecount"));
                                notifyItemChanged(adapterPosition, payload);
                                EventBus.getDefault().post(new FollowingProfileUpdate(mHomeApiResponse.get(adapterPosition).getPublisherId(), mHomeApiResponse.get(adapterPosition).getPublisherImage(), userType));
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                        } else if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast("Account is blocked");
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mActivity).clearDB();
                            Intent logout = new Intent(mActivity, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mActivity.startActivity(logout);
                        }
                }
                }

                @Override
                public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {


                }
            });

        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void addReadMore(final String text, final LinkEllipseTextView textView) {
        SpannableString ss = new SpannableString(text.substring(0, 100) + " " + mActivity.getString(R.string.read_more));
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View view) {
                addReadLess(text, textView);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ds.setColor(ContextCompat.getColor(mActivity, R.color.colorPrimary));
                } else {
                    ds.setColor(mActivity.getResources().getColor(R.color.colorPrimary));
                }
            }
        };
        ss.setSpan(clickableSpan, ss.length() - 10, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(ss);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void addReadLess(final String text, final LinkEllipseTextView textView) {
        SpannableString ss = new SpannableString(text + " " + mActivity.getString(R.string.read_less));
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View view) {
                addReadMore(text, textView);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ds.setColor(ContextCompat.getColor(mActivity, R.color.colorPrimary));
                } else {
                    ds.setColor(mActivity.getResources().getColor(R.color.colorPrimary));
                }
            }
        };
        ss.setSpan(clickableSpan, ss.length() - 10, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        Log.d(TAG, "addReadLess: " + ss);
        textView.setText(ss);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    public interface VideoAdapterListener {

        void setFavourite(boolean favourite, ArrayList<HomeResponse.Result> result, int adapterPosition);

        void setPlayback(boolean b, int adapterPosition, String tagPlayback);

        void setVideoReport(boolean b, int adapterPosition);

        void checkStoragePermissions();

        void moveToIntent(Intent intent);

        void setVideoDeleted(boolean isDeleted, String videoId);

    }

    public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder> {
        List<HomeResponse.Image> mHomeApiResponse = new ArrayList<>();

        String androidUrl = "";

        public RecyclerViewAdapter(List<HomeResponse.Image> mHomeApiResponse, String url) {
            this.mHomeApiResponse = mHomeApiResponse;
            androidUrl = url;
        }

        @Override
        public RecyclerViewAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.recycleview_bottom, parent, false);
            return new RecyclerViewAdapter.MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final RecyclerViewAdapter.MyViewHolder holder, int pos) {
            int position = holder.getAbsoluteAdapterPosition();
            ((MyViewHolder) holder).onBind(mHomeApiResponse.get(position));
            //  HomeResponse.Result item = mHomeApiResponse.get(position);
            if (holder instanceof MyViewHolder) {
                HomeResponse.Image itemm = mHomeApiResponse.get(holder.getAbsoluteAdapterPosition());

               /* String url =itemm.getAndroidUrl();
                Log.d(TAG, "onClick_itemurl: "+url);*/

                /*Glide.with(mActivity)
                        .load("https://developer.hitasoft.in/fundoo_webrtcupdate/public/img/advertisement/1674036332image3.jpg")
                        .placeholder(R.drawable.video_placeholder)
                        .error(R.drawable.video_placeholder)
                        .into(holder.add_image);*/


                /*if(mHomeApiResponse.get(pos).getLink_type()!=null && mHomeApiResponse.get(pos).getLink_type().equals("Images")){
                    Log.d(TAG, "onBindViewHolder:imagesize " + mHomeApiResponse.get(pos).getImages().size());
                    if(mHomeApiResponse.get(pos).getImages().size() > 0){
                        for (int i=0; i < mHomeApiResponse.get(pos).getImages().size(); i++){
                            Log.d(TAG, "onBindViewHolder:image " + mHomeApiResponse.get(pos).getImages().get(i).getImage_url());
                            Glide.with(mActivity)
                                    .load(mHomeApiResponse.get(pos).getImages().get(i).getImage_url())
                                    .placeholder(R.drawable.video_placeholder)
                                    .error(R.drawable.video_placeholder)
                                    .into(holder.add_image);
                        }
                    }
                }*/


                holder.add_image.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "onClick: " + androidUrl);
                        try {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                                    Uri.parse(androidUrl));
                            mActivity.startActivity(browserIntent);
                            //  Log.d(TAG, "onClick_item: "+item.getAndroidUrl());
                        } catch (Exception e) {
                            Toasty.error(mActivity, R.string.not_valid_url, Toasty.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        }

        private final int limit = 2;

        @Override
        public int getItemCount() {
          /*  if(mHomeApiResponse.size() > limit){
                return limit;
            }
            else
            {*/
            return mHomeApiResponse.size();
            //  }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

            ImageView add_image;

            public MyViewHolder(View view) {
                super(view);

                add_image = view.findViewById(R.id.add_image);
            }


            @Override
            public void onClick(View view) {

            }

            void onBind(HomeResponse.Image videoItem) {

                Glide.with(mActivity)
                        .load(videoItem.getImage_url())
                        .placeholder(R.drawable.image_placeholderads)
                        .error(R.drawable.image_placeholderads)
                        .override(200, 150) // resizes the image to these dimensions (in pixel)
                        .centerCrop()
                        //   .apply(new RequestOptions().override(150, 150))
                        .into(add_image);
                Log.d(TAG, "onBind_getImage_url: " + videoItem.getImage_url());
                /*if(videoItem.getLink_type()!=null && videoItem.getLink_type().equals("Images")){
                    Log.d(TAG, "onBindViewHolder:imagesize " + videoItem.getImages().size());
                    if(videoItem.getImages().size() > 0){
                        for (int i=0; i < videoItem.getImages().size(); i++){
                            Log.d(TAG, "onBindViewHolder:image " + videoItem.getImages().get(i).getImage_url());

                        }
                    }
                }*/
            }
        }
    }

    /*
        public class OnSwipeTouchListener implements View.OnTouchListener {

            private GestureDetector gestureDetector;
            Context context;

            public OnSwipeTouchListener(Context c) {
                context=c;
                gestureDetector = new GestureDetector(c, new GestureListener());
            }

            public boolean onTouch(final View view, final MotionEvent motionEvent) {
                return gestureDetector.onTouchEvent(motionEvent);
            }

            private final class GestureListener extends GestureDetector.SimpleOnGestureListener {

                private static final int SWIPE_THRESHOLD = 100;
                private static final int SWIPE_VELOCITY_THRESHOLD = 100;

                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                // Determines the fling velocity and then fires the appropriate swipe event accordingly
                @Override
                public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                    boolean result = false;
                    try {
                        float diffY = e2.getY() - e1.getY();
                        float diffX = e2.getX() - e1.getX();
                        if (Math.abs(diffX) > Math.abs(diffY)) {
                            if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                                if (diffX > 0) {
                                    onSwipeRight();
                                } else {
                                    onSwipeLeft();
                                }
                            }
                        } else {
                            if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                                if (diffY > 0) {
                                    onSwipeDown();
                                } else {
                                    onSwipeUp();
                                }
                            }
                        }
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                    return result;
                }
            }

            public void onSwipeRight() {
                unhideView();
    //            Toast.makeText(context, "1", Toast.LENGTH_SHORT).show();
            }

            public void onSwipeLeft() {
                hideView();
    //            Toast.makeText(context, "2", Toast.LENGTH_SHORT).show();
            }

            public void onSwipeUp() {
    //            Toast.makeText(context, "3", Toast.LENGTH_SHORT).show();
            }

            public void onSwipeDown() {
    //            Toast.makeText(context, "4", Toast.LENGTH_SHORT).show();
            }
        }
    */
    private void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        this.permissions = permissions;
        this.requestCallback = requestCallback;
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(mActivity, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        PermissionX.init(mActivity).permissions(permissions).onExplainRequestReason((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = mActivity.getString(R.string.permission_explain_camera);
                } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                    message = mActivity.getString(R.string.permission_explain_mic);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = mActivity.getString(R.string.permission_explain_camera);
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = mActivity.getString(R.string.permission_explain_mic);
                    }
                } else {
                    message = mActivity.getString(R.string.permission_explain_camera_mic);
                }
            }
            scope.showRequestReasonDialog(deniedList, message, mActivity.getString(R.string.ok));
        }).onForwardToSettings((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = mActivity.getString(R.string.settings_camera);
                } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                    message = mActivity.getString(R.string.settings_mic);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = mActivity.getString(R.string.settings_camera);
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = mActivity.getString(R.string.settings_mic);
                    }
                } else {
                    message = mActivity.getString(R.string.settings_camera_mic);
                }
            }
            scope.showForwardToSettingsDialog(deniedList, message, mActivity.getString(R.string.settings),
                    mActivity.getString(R.string.cancel));
        }).request(new RequestCallback() {
            @Override
            public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                 @NonNull List<String> deniedList) {
                if (requestCallback != null) {
                    requestCallback.onResult(allGranted, grantedList, deniedList);
                }
            }
        });
    }


    public class LiveRVAdapter extends RecyclerView.Adapter<LiveRVAdapter.LiveViewHolder> {

        List<String> list = new ArrayList<>();

        public LiveRVAdapter(List<String> list) {
            this.list = list;
//        Collections.reverse(this.list);
        }

        @NonNull
        @Override
        public LiveViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ContentLiveRvBinding bind = ContentLiveRvBinding.inflate(LayoutInflater.from(mActivity), parent, false);
            return new LiveViewHolder(bind);
        }

        @Override
        public void onBindViewHolder(@NonNull LiveViewHolder holder, int position) {
            Collections.reverse(list);
            String res = list.get(position);
            Glide.with(mActivity)
                    .load(res + "")
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(holder.bind.imageView);
            View itemView = holder.itemView;

            if (position == 2) {
                // First item, make it the biggest
                itemView.setScaleX(1.0f);
                itemView.setScaleY(1.0f);
                itemView.setTranslationY(0.0f);
            } else if (position == 1) {
                // Second item, smaller than the first
                itemView.setScaleX(0.8f);
                itemView.setScaleY(0.8f);
                itemView.setTranslationY(-10.0f);
//            itemView.setTranslationY(-10.0f);
            } else if (position == 0) {
                // Third item, smaller than the second
                itemView.setScaleX(0.6f);
                itemView.setScaleY(0.6f);
                itemView.setTranslationY(-20.0f);
//            itemView.setTranslationY(-20.0f);
            } else {
                // Handle other items if needed
            }
        }

        @Override
        public int getItemCount() {
            return Math.min(list.size(), 3);
        }

        public class LiveViewHolder extends RecyclerView.ViewHolder {
            ContentLiveRvBinding bind;

            public LiveViewHolder(@NonNull ContentLiveRvBinding itemView) {
                super(itemView.getRoot());
                bind = itemView;
            }
        }
    }

    public class OverlapItemDecoration extends RecyclerView.ItemDecoration {
        private final int overlap; // Adjust this value for the desired overlap

        public OverlapItemDecoration(int overlap) {
            this.overlap = overlap;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            if (position == 0) {
                // First item, no overlap
                outRect.set(0, 20, 0, 0);
            } else if (position == 1) {
                outRect.set(0, 10, -overlap, 0);

            } else {
                // Overlap the previous item
                outRect.set(0, 0, -overlap, 0);
            }
        }
    }



/*
    public class OverlappingLayoutManager extends LinearLayoutManager {
        private static final int OVERLAP_AMOUNT = 30; // Adjust this value as needed

        public OverlappingLayoutManager(Context context) {
            super(context);
        }

        public OverlappingLayoutManager(Context context, int orientation, boolean reverseLayout) {
            super(context, orientation, reverseLayout);
        }

        @Override
        public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
            super.onLayoutChildren(recycler, state);

            // Adjust the position and size of the first three items
            if (liveStreams.size() > 0) {
                for (int i = 0; i < 3; i++) {
                    View child = recycler.getViewForPosition(i);
                    if (i == 0) {
                        // First item is the largest
                        layoutItem(child, 0, 0);
                    } else if (i == 1) {
                        // Second item is smaller than the first
                        layoutItem(child, OVERLAP_AMOUNT, OVERLAP_AMOUNT);
                    } else {
                        // Third item is smaller than the second
                        layoutItem(child, OVERLAP_AMOUNT * 2, OVERLAP_AMOUNT * 2);
                    }
                }
            }
        }

        private void layoutItem(View child, int dx, int dy) {
            if (child != null) {
                final RecyclerView.LayoutParams lp = (RecyclerView.LayoutParams) child.getLayoutParams();
                child.layout(dx, dy, dx + getDecoratedMeasuredWidth(child), dy + getDecoratedMeasuredHeight(child));
                addView(child);
                layoutDecoratedWithMargins(child, dx, dy, dx + getDecoratedMeasuredWidth(child), dy + getDecoratedMeasuredHeight(child));
            }
        }
    }
*/

    //StreamDetails Api
    public void getStreamDetails(String stream_name) {
        Call<StreamDetails> call3 = apiInterface.getStreamDetailsLive(SharedPref.getString(SharedPref.USER_ID,""), stream_name);
        call3.enqueue(new Callback<StreamDetails>() {
            @Override
            public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                if (response.isSuccessful()) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        streamData = response.body();
                        //  Intent intent = new Intent(context, MLSActivityNew.class);
                        Log.e(TAG,"ENTERS HERE1");
                        if(streamData.streamblock.equals("false")){
                            if(streamData.streamkickout.equals("false")) {
                        ZEGOLiveStreamingManager.getInstance().init();
                        dismissProgressDialog();
                        Intent intent = new Intent(mActivity, SwipeLiveActivity.class);
                        intent.putExtra("from", "viewer"); //from this page
                        intent.putExtra("type", streamData.getStreamType());
                        intent.putExtra("publisherName", streamData.getPostedBy());
                        intent.putExtra(StreamConstants.TAG_TITLE, streamData.getTitle());
                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamData.getName());
                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, streamData.getInviteLink());
                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                        intent.putExtra("hostId", streamData.publisherId);
                        intent.putExtra("hostName", streamData.postedBy);
                        intent.putExtra("hostImage", streamData.publisherImage);
                        intent.putExtra("host", false);
                        intent.putExtra("liveID", streamData.getName());
                        intent.putExtra("host_level" , streamData.getUser_level());
                        intent.putExtra("last_gifted_date" , streamData.getLast_gifted_date());
                        intent.putExtra("follow_sts" , streamData.getFollow());
                        intent.putExtra("profile_verified", streamData.getProfile_verified());
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                mActivity.startActivity(intent);
                            }else{
                                Toast.makeText(mActivity, mActivity.getString(R.string.stream_kickOut_aleart), Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            Toast.makeText(mActivity, mActivity.getString(R.string.stream_block_alert), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<StreamDetails> call, Throwable t) {
                call.cancel();
                Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });

    }

    public void showProgressDialog() {
        if (pd == null) {
            pd = new ProgressDialog(mActivity , R.style.AppCompatAlertDialogStyle);
            pd.setIndeterminate(true);
            pd.setCancelable(false);
        }
        pd.setMessage(mActivity.getString(R.string.msg_please_wait));

        pd.show();
    }

    public void dismissProgressDialog() {
        if (pd != null) {
            pd.dismiss();
        }
    }

    private void showLoginBtmsheet(Context context, FragmentManager fm){
        CommonFun.INSTANCE.showLoginBottomsheet(context,fm,TAG,
                new Function0<Unit>() {
                    @Override
                    public Unit invoke() {
                        Log.e(TAG, "invoke: ::::::Login HomeVideoAdapter" );
                        return null;
                    }
                });
    }

    private void playGiftAnimation(
            String isCrownUrl,
            @Nullable SVGAImageView svgaImageView,
            Context context
    ) {
        if (svgaImageView != null) {
            svgaImageView.setVisibility(View.VISIBLE);
        }

        SVGAParser parser = new SVGAParser(context);

        try {
            parser.decodeFromURL(
                    new URL(isCrownUrl),
                    new SVGAParser.ParseCompletion() {

                        @Override
                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                            if (svgaImageView != null) {
                                SVGADrawable drawable = new SVGADrawable(videoItem);
                                svgaImageView.setImageDrawable(drawable);
                                svgaImageView.startAnimation();
                            }
                        }

                        @Override
                        public void onError() {
                            if (svgaImageView != null) {
                                svgaImageView.setVisibility(View.INVISIBLE);
                            }
                        }
                    },
                    null // ✅ required PlayCallback
            );
        } catch (MalformedURLException e) {
            e.printStackTrace();
            if (svgaImageView != null) {
                svgaImageView.setVisibility(View.INVISIBLE);
            }
        }
    }

}