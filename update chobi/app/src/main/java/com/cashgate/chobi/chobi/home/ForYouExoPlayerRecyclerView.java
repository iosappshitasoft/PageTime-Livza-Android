package com.cashgate.chobi.chobi.home;

import static com.cashgate.chobi.chobi.home.ForYouVideoFragment.updatedVideoList;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.net.Uri;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.Util;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.exoutils.ExoPlayerUtils;
import com.bumptech.glide.RequestManager;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.PlaybackParameters;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.Timeline;
import com.google.android.exoplayer2.TracksInfo;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.google.android.exoplayer2.video.VideoSize;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.callback.PlayerRecyclerListener;
import com.cashgate.chobi.model.HomeResponse;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class ForYouExoPlayerRecyclerView extends RecyclerView {

    private static final String TAG = ForYouExoPlayerRecyclerView.class.getSimpleName();

    /**
     * PlayerViewHolder UI component
     * Watch PlayerViewHolder class
     */
    private ImageView mediaCoverImage, volumeControl;
    private ProgressBar progressBar, progress_duration;
    private SeekBar progress_duration_time;
    private View viewHolderParent;
    private FrameLayout mediaContainer;
    private StyledPlayerView videoSurfaceView;
    private ExoPlayer videoPlayer;
    boolean isAutoScroll;
    private TextView viewCount;
    /**
     * variable declaration
     */
    SharedPreferences watchPref;
    // Media List
    private ArrayList<HomeResponse.Result> homepageResponseResult = new ArrayList<>();
    private DBHelper dbHelper;
    private int videoSurfaceDefaultHeight = 0;
    private int screenDefaultHeight = 0;
    public int targetPosition;
    private Context mContext;
    private int playPosition = -1;
    private boolean isVideoViewAdded;
    private PlayerRecyclerListener listener;
    private RequestManager requestManager;
    // controlling volume state
    private VolumeState volumeState;

    public RecyclerView recyclerView1;
    public PlayState videoState; // video pause and play
    Handler mHandler = new Handler();
    Runnable runnable;
    Runnable updateView;
    private boolean isUserSeeking = false;

    int currentPage = 0, visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold;


    private final View.OnClickListener videoViewClickListener = v -> {
        /*togglePlay();*/
    };
    private ApiInterface apiInterface;


    public ForYouExoPlayerRecyclerView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public ForYouExoPlayerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public void togglePlay() {
        if (homepageResponseResult == null || homepageResponseResult.isEmpty()) {
            Timber.e("togglePlay: list is null or empty");
            return;
        }

        if (targetPosition < 0 || targetPosition >= homepageResponseResult.size()) {
            Timber.e("togglePlay: invalid targetPosition=%s, listSize=%s", targetPosition, homepageResponseResult.size());
            return;
        }

        if (homepageResponseResult.get(targetPosition).getPlaytype().equals(Constants.TAG_VIDEO)) {
            if (videoPlayer != null) {
                if (videoState == PlayState.OFF) {
                    videoPlayer.setPlayWhenReady(true);
                    videoState = PlayState.ON;
                } else if (videoState == PlayState.ON) {
                    videoPlayer.setPlayWhenReady(false);
                    videoState = PlayState.OFF;
                }

                animatePlayControl();
            }
        } else {
            // If not a video, you can handle other play types safely
        /*try {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(homepageResponseResult.get(targetPosition).getAndroidUrl()));
            getContext().startActivity(browserIntent);
        } catch (Exception e) {
            Toasty.error(getContext(), R.string.not_valid_url, Toasty.LENGTH_SHORT).show();
        }*/
        }
    }



//    public void togglePlay() {
//
//        if ((homepageResponseResult.get(targetPosition).getPlaytype().equals(Constants.TAG_VIDEO))) {
//            if (videoPlayer != null) {
//                if (videoState == PlayState.OFF) {
//                    videoPlayer.setPlayWhenReady(true);
//                    videoState = PlayState.ON;
//                } else if (videoState == PlayState.ON) {
//                    videoPlayer.setPlayWhenReady(false);
//                    videoState = PlayState.OFF;
//                }
//
//                animatePlayControl();
//            }
//        } else {
//           /* try {
//                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(homepageResponseResult.get(targetPosition).getAndroidUrl()));
//                getContext().startActivity(browserIntent);
//            } catch (Exception e) {
//                Toasty.error(getContext(), R.string.not_valid_url, Toasty.LENGTH_SHORT).show();
//            }*/
//
//        }
//
//
//    }

    private void init(Context context) {
        this.mContext = context.getApplicationContext();
        dbHelper = DBHelper.getInstance(context);
        watchPref = getContext().getSharedPreferences("WatchVideo", Context.MODE_PRIVATE);
        apiInterface = ApiClient.INSTANCE.getClient(mContext).create(ApiInterface.class);
        Display display = ((WindowManager) Objects.requireNonNull(
                getContext().getSystemService(Context.WINDOW_SERVICE))).getDefaultDisplay();
        Point point = new Point();
        display.getSize(point);

        videoSurfaceDefaultHeight = point.x;
        screenDefaultHeight = point.y;

        videoSurfaceView = new StyledPlayerView(this.mContext);
        DefaultTrackSelector trackSelector = new DefaultTrackSelector(context);
        // Added new
        /*DefaultLoadControl loadControl = new DefaultLoadControl.Builder()
                .setBufferDurationsMs(5000, 10000, 5000, 5000)
                .build();*/
        trackSelector.setParameters(trackSelector.buildUponParameters().setMaxVideoSizeSd());
//        DefaultRenderersFactory renderersFactory = new DefaultRenderersFactory(context);
//        renderersFactory.setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER);
        videoPlayer = new ExoPlayer.Builder(context)
//                .setRenderersFactory(renderersFactory)
                .setTrackSelector(trackSelector)
//                .setLoadControl(loadControl)
                .build();

        // Disable Player Control
        videoSurfaceView.setUseController(false);
        // Bind the player to the view.
        videoSurfaceView.setPlayer(videoPlayer);
        // Turn on Volume
        setVolumeControl(VolumeState.ON);


        addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                recyclerView1=recyclerView;
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {

                    Timber.i("SCROLL_STATE_IDLE");

                    // There's a special case when the end of the list has been reached.
                    // Need to handle that with this bit of logic

                    if (volumeControl != null) volumeControl.setVisibility(GONE);

                    if (!recyclerView.canScrollVertically(1)) {
                        playVideo(true);
                    } else {
                        playVideo(false);
                        Timber.i("end of the list");
                    }
                } else if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    /*if (homepageResponseResult.size() > 0 && playPosition != -1)
                        EventBus.getDefault().post(new homeForYouSwipePrevent(true, "Ad")); // swipe disabled*/
                } else if (newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    Timber.i("SCROLL_STATE_SETTLING");
                    /*if (homepageResponseResult.size() > 0 && playPosition != -1 && homepageResponseResult.get(playPosition).getPlaytype().equals(Constants.TAG_VIDEO)) {
                        EventBus.getDefault().post(new homeForYouSwipePrevent(false, "")); // swipe enabled
                    } else
                        EventBus.getDefault().post(new homeForYouSwipePrevent(true, "Ad")); // swipe disabled*/
                }
            }


            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                recyclerView1=recyclerView;
                visibleItemCount = recyclerView.getChildCount();
                totalItemCount = ((LinearLayoutManager) getLayoutManager()).getItemCount();
                firstVisibleItem = ((LinearLayoutManager) getLayoutManager()).findFirstVisibleItemPosition();


            }
        });


        addOnChildAttachStateChangeListener(new OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(@NonNull View view) {

            }

            @Override
            public void onChildViewDetachedFromWindow(@NonNull View view) {
                if (viewHolderParent != null && viewHolderParent.equals(view)) {
                    resetVideoView();
                }
            }
        });

        videoPlayer.addListener(new Player.Listener() {

            @Override
            public void onTracksInfoChanged(TracksInfo tracksInfo) {
                Timber.d("onTracksInfoChanged: %s", new Gson().toJson(tracksInfo));
                Player.Listener.super.onTracksInfoChanged(tracksInfo);
                if (videoPlayer.getCurrentPosition() > 0) {
                    updatedVideoList.clear();
                    String watchStr = watchPref.getString(Constants.TAG_ID, "");
                    ArrayList<String> list = new ArrayList<>();
                    if (watchStr.equals("")) {
                    } else {
                        JsonParser jsonParser = new JsonParser();
                        jsonParser.parse(watchStr);
                        Gson gson = new Gson();
                        // below line is to get the type of our array list.
                        Type type = new TypeToken<ArrayList<String>>() {
                        }.getType();
                        list = gson.fromJson(watchStr, type);
                        Log.e("updateList", "-" + updatedVideoList);
                    }
                    try {
                        SharedPreferences.Editor editor = watchPref.edit();
                        ArrayList<String> templist = new ArrayList<>();
                        templist.add(homepageResponseResult.get(targetPosition).getVideoId());
                        templist.addAll(removeAlreadyList(list, homepageResponseResult.get(targetPosition).getVideoId()));
                        Gson gson = new Gson();
                        String gsonStr = gson.toJson(templist);
                        editor.putString(Constants.TAG_ID, gsonStr);
                        editor.commit();
                    } catch (ArrayIndexOutOfBoundsException e) {
                        Timber.e("onTracksInfoChanged: %s", e.getMessage());
                    }
                }
            }


            @Override
            public void onIsLoadingChanged(boolean isLoading) {
                Timber.d("onLoadingChanged: %s", isLoading);
            }

            @Override
            public void onTimelineChanged(Timeline timeline, int reason) {
                Timber.d("onTimelineChanged: %s", timeline);
            }

            @Override
            public void onVideoSizeChanged(VideoSize videoSize) {
                Player.Listener.super.onVideoSizeChanged(videoSize);
                Timber.d("onVideoSizeChanged: %s, %s, %s", videoSize.width, videoSize.height, videoSize.pixelWidthHeightRatio);
            }

            @Override
            public void onPlaybackStateChanged(int playbackState) {
                Timber.d("onPlaybackStateChanged: %s", playbackState);
                switch (playbackState) {

                    case Player.STATE_BUFFERING:
                        //videoPlayer.seekTo(0);
                        //mediaCoverImage.setAlpha(1f);
                        break;
                    case Player.STATE_ENDED:
                        isAutoScroll = SharedPref.getBoolean(SharedPref.isAUTO_SCROLL, false);
                        Log.e(TAG, "onPlaybackStateChanged: :::::::"+isAutoScroll );
                        if (isAutoScroll) {
                            recyclerView1.smoothScrollToPosition(targetPosition + 1);
                            videoPlayer.seekTo(0);
                        } else {
                            videoPlayer.seekTo(0);
                        }

                        if (homepageResponseResult.size() > 0 && playPosition != -1) {
                            dbHelper.insertVideoStatus(homepageResponseResult.get(playPosition).getVideoId());
                        }
//                        videoPlayer.seekTo(0);

                        break;
                    case Player.STATE_IDLE:

                        break;
                    case Player.STATE_READY: {
                       /* mediaCoverImage.animate().alpha(0f)
                                .setDuration(300).setStartDelay(250);*/
                        mediaCoverImage.animate().alpha(0f)
                                .setDuration(300).setStartDelay(100);

                        videoState = PlayState.ON;
                        volumeState = VolumeState.ON;

                        if (!isVideoViewAdded) {
                            addVideoView();
                            progressBar();
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if (homepageResponseResult!=null&&!homepageResponseResult.isEmpty()
                                            &&targetPosition!=-1 && targetPosition >= 0
                                            && targetPosition < homepageResponseResult.size()) {
                                        updateWatchCount(homepageResponseResult.get(targetPosition).getVideoId());
                                    }
                                }
                            },1000);


                        }
                    }
                    break;
                    default:
                        break;
                }
            }

            @Override
            public void onRepeatModeChanged(int repeatMode) {

            }

            @Override
            public void onShuffleModeEnabledChanged(boolean shuffleModeEnabled) {
                Log.e("updateList", "-" + shuffleModeEnabled);
            }

            @Override
            public void onPlayerError(PlaybackException error) {
                Timber.tag(TAG).e("onPlayerError: %s, %s, %s", error.getMessage(), error.errorCode, error.getErrorCodeName());
                Player.Listener.super.onPlayerError(error);
            }

            @Override
            public void onPlaybackParametersChanged(PlaybackParameters playbackParameters) {

            }
        });


    }


    public ArrayList<String> removeAlreadyList(ArrayList<String> list, String Id) {

        int pos = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(Id)) {
                pos = i;
            }
        }
        if (pos != -1)
            list.remove(pos);
        return list;
    }
    boolean isCheck =false;
    private void progressBar() {

        runnable = () -> {
            if (videoPlayer != null) {
                long duration = videoPlayer.getDuration();
                long position = videoPlayer.getCurrentPosition();
                if (duration > 0) {
                    int percent = (int) ((position * 100) / duration);
                    progress_duration.setProgress(percent);
                    if (progress_duration_time != null && !isUserSeeking) {
                        progress_duration_time.setProgress(percent);
                    }
                }
            }
            mHandler.postDelayed(runnable, 100);
        };
        runnable.run();

    }

    static String formatTime(long millis) {
        if (millis < 0) millis = 0;
        long totalSeconds = millis / 1000L;
        long seconds = totalSeconds % 60L;
        long minutes = (totalSeconds / 60L) % 60L;
        long hours = totalSeconds / 3600L;
        if (hours > 0) {
            return String.format(java.util.Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes, seconds);
        }
    }
    private void updateWatchCount(String videoId){
        if(GetSet.isLogged()&& GetSet.getUserId()!=null) {
//        JSONArray jsonArray=new JSONArray().put(videoId);
            HashMap<String, String> requestMap = new HashMap<>();
            requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
            requestMap.put("video_id", videoId);

            Log.e(TAG, "updateWatchCount: ::::::" + requestMap.toString());

            Call<HashMap<String, String>> call = apiInterface.updateWatchVideo(requestMap);
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        HashMap<String, String> responseMap = response.body();
                        if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                            Log.i(TAG, "onResponse: " + responseMap);
                        /*SharedPreferences.Editor editor = watchPref.edit();
                        editor.putString(Constants.TAG_ID, "");
                        editor.commit();*/
                            viewCount.setText(Util.formatNumberToAbbreviation(Long.parseLong(responseMap.get("watch_count"))) + "");
                        } else if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(mContext, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mContext.startActivity(logout);
                        }
                    } else {

                    }
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    call.cancel();
                    Log.e("onFailurewatch", "-" + t.toString());
                    t.printStackTrace();

                }
            });
        }
    }


    public void setPlayControl(boolean state) {
        Timber.d("setPlayControl: %s", state);
        videoPlayer.setPlayWhenReady(state);
        if (volumeControl != null && volumeControl.getVisibility() == VISIBLE)
            volumeControl.setVisibility(GONE);

    }

    public void playVideo(boolean isEndOfList) {
        if (!isEndOfList) {
            int startPosition = ((LinearLayoutManager) getLayoutManager()).findFirstCompletelyVisibleItemPosition();
            int endPosition = ((LinearLayoutManager) getLayoutManager()).findLastCompletelyVisibleItemPosition();
//            Timber.d("playVideo: %s, %s", startPosition, endPosition);
            // if there is more than 2 list-items on the screen, set the difference to be 1
            if (endPosition - startPosition > 1) {
                endPosition = startPosition + 1;
            }

            // something is wrong. return.
            if (startPosition < 0 || endPosition < 0) {
                return;
            }

            // if there is more than 1 list-item on the screen
            if (startPosition != endPosition) {
                int startPositionVideoHeight = getVisibleVideoSurfaceHeight(startPosition);
                int endPositionVideoHeight = getVisibleVideoSurfaceHeight(endPosition);

                targetPosition =
                        startPositionVideoHeight > endPositionVideoHeight ? startPosition : endPosition;
            } else {
                targetPosition = startPosition;
            }
        } else {
            targetPosition = homepageResponseResult.size() - 1;
        }

        Timber.d("playVideo: %s, %s", playPosition, targetPosition);
        // video is already playing so return
        if (targetPosition == playPosition) {
            return;
        }

        // set the position of the list-item that is to be played
        playPosition = targetPosition;
//        EventBus.getDefault().post(new VideoViewCounts(homepageResponseResult.get(targetPosition).getPlaytype()));

        /*if (playPosition >= 0) {
            if (homepageResponseResult.get(targetPosition).getPlaytype().equals(Constants.TAG_VIDEO)) {
                String userId = "";
                if (GetSet.getUserId() != null) {
                    userId = homepageResponseResult.get(targetPosition).getPublisherId();
                    Timber.i("userId: %s", userId);
                    if (TextUtils.isEmpty(userId)) {
                        EventBus.getDefault().post(new homeForYouSwipePrevent(true, "")); // swipe disabled
                    } else {
                        EventBus.getDefault().post(new homeForYouSwipePrevent(false, "")); // swipe enabled
//                        listener.onProfileUpdate(new FollowingProfileUpdate(homepageResponseResult.get(playPosition).getPublisherId(), homepageResponseResult.get(playPosition).getPublisherImage(), userId));
                    }
                }
            } else {
                EventBus.getDefault().post(new homeForYouSwipePrevent(true, "Ad")); // swipe disabled
            }
        }*/

        if (videoSurfaceView == null) {
            return;
        }

        // remove any old surface views from previously playing videos
        videoSurfaceView.setVisibility(INVISIBLE);
        removeVideoView(videoSurfaceView);

        int currentPosition = targetPosition - ((LinearLayoutManager) Objects.requireNonNull(getLayoutManager())).findFirstCompletelyVisibleItemPosition();

        View child = getChildAt(currentPosition);

        if (child == null) {
            return;
        }

        HomeVideoAdapter.VideoViewHolder holder = (HomeVideoAdapter.VideoViewHolder) child.getTag();

        if (holder == null) {
            playPosition = -1;
            return;
        }

        viewHolderParent = holder.itemView;
        mediaContainer = holder.mediaContainer;
        mediaCoverImage = holder.video_thumbnail;
        progressBar = holder.progressBar;
        volumeControl = holder.video_play_pause;
        progress_duration = holder.progress_duration;
        progress_duration_time = holder.progress_duration_time;
        if (progress_duration_time != null) {
            progress_duration_time.setMax(100);
            if (progress_duration_time.getThumb() != null) {
                progress_duration_time.getThumb().mutate().setAlpha(0);
            }
            progress_duration_time.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && holder.seek_time_overlay != null && videoPlayer != null) {
                        long duration = videoPlayer.getDuration();
                        if (duration > 0) {
                            long newPosition = (duration * progress) / 100L;
                            holder.seek_time_overlay.setText(formatTime(newPosition) + "/" + formatTime(duration));
                            holder.seek_time_overlay.setVisibility(VISIBLE);
                        }
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                    isUserSeeking = true;
                    if (holder.seek_time_overlay != null) {
                        if (videoPlayer != null) {
                            long duration = videoPlayer.getDuration();
                            long position = videoPlayer.getCurrentPosition();
                            holder.seek_time_overlay.setText(formatTime(position) + "/" + formatTime(duration));
                        }
                        holder.seek_time_overlay.setVisibility(VISIBLE);
                    }
                    if (progress_duration_time != null) {
                        progress_duration_time.setScaleY(1.1f);
                    }
                    if (progress_duration_time != null && progress_duration_time.getThumb() != null) {
                        progress_duration_time.getThumb().mutate().setAlpha(255);
                    }
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    isUserSeeking = false;
                    if (videoPlayer != null) {
                        long duration = videoPlayer.getDuration();
                        if (duration > 0) {
                            long newPosition = (duration * seekBar.getProgress()) / 100L;
                            videoPlayer.seekTo(newPosition);
                        }
                    }
                    if (holder.seek_time_overlay != null) {
                        holder.seek_time_overlay.setVisibility(GONE);
                    }
                    if (progress_duration_time != null) {
                        progress_duration_time.setScaleY(0.3f);
                    }
                    if (progress_duration_time != null && progress_duration_time.getThumb() != null) {
                        progress_duration_time.getThumb().mutate().setAlpha(0);
                    }
                }
            });
        }
        viewCount = holder.viewCount;
        videoSurfaceView.setPlayer(videoPlayer);
        if (targetPosition<=homepageResponseResult.size()-1) {
            HomeResponse.Result data = homepageResponseResult.get(targetPosition);
            if (Objects.equals(data.getVideoType(), "gallery") || (Objects.equals(data.getPlaytype(), "ad"))) {
                videoSurfaceView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
            } else {
                videoSurfaceView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM);
            }
        }
        String mediaUrl = null;
        Uri hlsUri = null;
        if (targetPosition<=homepageResponseResult.size()-1){
        if (homepageResponseResult.get(targetPosition).getPlaytype().equals(Constants.TAG_VIDEO)) {
            mediaUrl = homepageResponseResult.get(targetPosition).getPlaybackUrl();
            if (mediaUrl != null) {
                hlsUri = Uri.parse(mediaUrl);
            }
        } else {
            hlsUri = Uri.parse(homepageResponseResult.get(targetPosition).getAndroidVideo());
        }
            Timber.d("getMediaSource: %s", homepageResponseResult.get(targetPosition).getVideoId());
            Timber.d("getMediaSource: %s", hlsUri);
        }
//        hlsUri = Uri.parse("https://vodbucket.sfo3.digitaloceanspaces.com/video/videodata-1658843495443/videodata-1658843495443.m3u8");
//        hlsUri = Uri.parse("https://demo-fundoo.fra1.digitaloceanspaces.com/video/videodata-1660132305673/videodata-1660132305673.m3u8");

        /** Play from HlsMediaSource*/
        if (hlsUri!=null){
            if (("" + hlsUri).toLowerCase().endsWith(".m3u8")) {
                MediaSource mediaSource = ExoPlayerUtils.getHlsMediaSource(mContext, hlsUri);

                if (mediaSource.getMediaItem()!=null) {
                    videoPlayer.setMediaSource(mediaSource);
                    videoPlayer.prepare();
                    videoPlayer.setPlayWhenReady(true);
                }
            } else {
                MediaSource mediaSource = ExoPlayerUtils.getMp4MediaSource(hlsUri);
                if (mediaSource.getMediaItem()!=null) {
                    videoPlayer.setMediaSource(mediaSource);
                    videoPlayer.prepare();
                    videoPlayer.setPlayWhenReady(true);
                }
            }
        }else{
//            Toast.makeText(mContext, "hlo", Toast.LENGTH_SHORT).show
//             ();
        }


//        videoPlayer.setRepeatMode(Player.REPEAT_MODE_ALL);

    }


    /**
     * Returns the visible region of the video surface on the screen.
     * if some is cut off, it will return less than the @videoSurfaceDefaultHeight
     */
    private int getVisibleVideoSurfaceHeight(int playPosition) {

        int at = playPosition - ((LinearLayoutManager) Objects.requireNonNull(getLayoutManager())).findFirstCompletelyVisibleItemPosition();

        View child = getChildAt(at);
        if (child == null) {
            return 0;
        }

        int[] location = new int[2];
        child.getLocationInWindow(location);

        if (location[1] < 0) {
            return location[1] + videoSurfaceDefaultHeight;
        } else {
            return screenDefaultHeight - location[1];
        }
    }

    // Remove the old player
    private void removeVideoView(StyledPlayerView videoView) {
        ViewGroup parent = (ViewGroup) videoView.getParent();
        if (parent == null) {
            return;
        }

        int index = parent.indexOfChild(videoView);
        if (index >= 0) {
            parent.removeViewAt(index);
            isVideoViewAdded = false;
            viewHolderParent.setOnClickListener(null);
        }
    }

    private void addVideoView() {
        mediaContainer.addView(videoSurfaceView);
        isVideoViewAdded = true;
        videoSurfaceView.requestFocus();
        videoSurfaceView.setVisibility(VISIBLE);
        videoSurfaceView.setAlpha(1);
    }

    private void resetVideoView() {
        if (isVideoViewAdded) {
            mediaCoverImage.setAlpha(1f);
            playPosition = -1;
            removeVideoView(videoSurfaceView);
            videoSurfaceView.setVisibility(INVISIBLE);
        }
    }

    /*public void releasePlayer() {

        if (videoPlayer != null) {
            videoSurfaceView = null;
            videoPlayer.release();
            videoPlayer = null;
        }

        viewHolderParent = null;
    }*/

    public void onPausePlayer() {
        if (videoPlayer != null) {
            videoPlayer.stop();
            videoPlayer.clearMediaItems();
        }
    }


    private void animatePlayControl() {

        if (volumeControl != null) volumeControl.setVisibility(VISIBLE);

        try {
            if (videoPlayer != null) {
                if (videoState == PlayState.OFF) {

                    if (volumeControl != null) {
                        volumeControl.setImageResource(R.drawable.video_play);
                        volumeControl.animate().cancel();
                        volumeControl.setAlpha(1f);
                    }


                } else if (videoState == PlayState.ON) {
                    if (
                            volumeControl != null) {
                        volumeControl.setImageResource(R.drawable.video_play);

                        volumeControl.animate().cancel();
                        volumeControl.setAlpha(1f);
                        volumeControl.animate().alpha(0f)
                                .setDuration(300).setStartDelay(100);
                    }
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    //public void onRestartPlayer() {
    //  if (videoPlayer != null) {
    //   playVideo(true);
    //  }
    //}

    private void setVolumeControl(VolumeState state) {
        volumeState = state;
        if (state == VolumeState.OFF) {
            videoPlayer.setVolume(0f);
        } else if (state == VolumeState.ON) {
            videoPlayer.setVolume(1f);
        }
    }


    public void setMediaObjects(ArrayList<HomeResponse.Result> mHomepageResponseResult) {
        this.homepageResponseResult = mHomepageResponseResult;
    }

    public void setListener(PlayerRecyclerListener listener) {
        this.listener = listener;
    }

    public void resetPlayingPosition() {
        playPosition = -1;
    }

    public void setExoPlayView(int visible) {
        if (videoSurfaceView != null && videoSurfaceView.getVideoSurfaceView() != null) {
            videoSurfaceView.getVideoSurfaceView().setVisibility(visible);
        }
    }

    /**
     * Volume ENUM
     */
    private enum VolumeState {
        ON, OFF
    }

    public enum PlayState {ON, OFF}

}
