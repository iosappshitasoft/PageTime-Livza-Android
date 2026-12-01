package com.cashgate.chobi.helper;

import static com.cashgate.chobi.utils.Constants.TAG_STREAM_HOST;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.ChatActivity;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.chobi.MainActivity;
import com.cashgate.chobi.chobi.SingleVideoActivity;
import com.cashgate.chobi.chobi.profile.MyProfileActivity;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.InfoUtils;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.Util;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.model.AddDeviceRequest;
import com.cashgate.chobi.model.ChatResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.PostviedoRefresh;
import com.cashgate.chobi.model.event.AdminMessageEvent;

import org.greenrobot.eventbus.EventBus;

import java.util.Map;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = MyFirebaseMessagingService.class.getSimpleName();
    ApiInterface apiInterface;
    DBHelper dbHelper;
    Context mContext;
    AppUtils appUtils;


    @Override
    public void onNewToken(String deviceToken) {
        super.onNewToken(deviceToken);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        Logging.i(TAG, "onNewToken: " + deviceToken);
        DevicePref.getInstance(this).saveDeviceToken(deviceToken);
        if (SharedPref.getBoolean(SharedPref.IS_LOGGED, false)) {
            GetSet.setLogged(true);
            addDeviceId();
        }
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Timber.tag(TAG).d("onMessageReceived getNotification: %s", new Gson().toJson(remoteMessage.getNotification()));
        Timber.tag(TAG).d("onMessageReceived: received payload: %s", new Gson().toJson(remoteMessage.getData()));
        dbHelper = DBHelper.getInstance(this);
        mContext = this;
        appUtils = new AppUtils(this);
        Map<String, String> map = remoteMessage.getData();
        String scope = map.get(Constants.TAG_SCOPE);

       /* Log.e(TAG,"TAG_STREAM_HOST : " + TAG_STREAM_HOST);
        if (TAG_STREAM_HOST) {
                String title = getString(R.string.app_name);
                String message = map.get(Constants.TAG_MESSAGE);
                showNonClickableNotification(title, message);
                return;
        }*/

        if (scope != null) {
            if(!TAG_STREAM_HOST) {
                switch (scope) {
                    case "streamended":
                        EventBus.getDefault().post(new PostviedoRefresh(true));
                        Log.e("push_msg", "test");
                        break;
                    case "streamblocked":
                        if (App.getCurrentActivity() != null && App.getCurrentActivity() instanceof PkLiveStreamingActivity) {

                            Intent intent = new Intent("streamBlocked");
                            // You can add extra data to the intent if needed
                            // intent.putExtra("key", "value");
                            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
                        }
                        break;
                    case "userblocked":
                        if (App.getCurrentActivity()!=null) {
//                        App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(mContext, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                        break;
                    case "battleinvitation":
                        setNewBattleLiveNotification(map);
                        break;
                    case Constants.TAG_TEXT_CHAT:
                        setChatNotification(map);
                        break;
                    case Constants.TAG_POSTVIDEO_NOTIFICATION:
                        setNewpostvideoNotification(map);
                        break;
                    case Constants.TAG_FOLLOW:
                        if (GetSet.getFollowNotification().equals(Constants.TAG_TRUE)) {
                            setFollowNotification(map);
                        }
                        break;
                    case Constants.TAG_ADMIN:
                        setAdminNotification(map);
                        break;
                    case Constants.TAG_FOLLOWER_ON_POST:
                        setLivePostNotification(map);
                        break;
                    case Constants.TAG_INTEREST:
                        if (GetSet.getInterestNotification())
                            setInterestNotification(map);
                        break;
                    case Constants.TAG_MATCH:
                        if (GetSet.getInterestNotification())
                            setInterestNotification(map);
                        break;

                    case Constants.TAG_FOLLOWER_ON_LIVE:
                    case Constants.TAG_STREAM_INVITATION:
                        setNewLiveNotification(map);
                        break;
                    case Constants.TAG_LIKE:
                    case Constants.TAG_GIFT:
                    case Constants.TAG_COMMENT:
                    case Constants.TAG_MENTION:
                        setFollowNotification(map);
                        break;
                }
            }

        }
        /*if (scope != null) {
            switch (scope) {
                case "streamended":
                    EventBus.getDefault().post(new PostviedoRefresh(true));
                    Log.e("push_msg", "test");
                    break;
                case "streamblocked":
                    if (App.getCurrentActivity() != null && App.getCurrentActivity() instanceof PkLiveStreamingActivity) {

                        Intent intent = new Intent("streamBlocked");
                        // You can add extra data to the intent if needed
                        // intent.putExtra("key", "value");
                        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
                    }
                    break;
                case "userblocked":
                    if (App.getCurrentActivity()!=null) {
//                        App.makeToast(getString(R.string.Account_block));
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(mContext).clearDB();
                        Intent logout = new Intent(mContext, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                    }
                    break;
                case "battleinvitation":
                    setNewBattleLiveNotification(map);
                    break;
                case Constants.TAG_TEXT_CHAT:
                    setChatNotification(map);
                    break;
                case Constants.TAG_POSTVIDEO_NOTIFICATION:
                    setNewpostvideoNotification(map);
                    break;
                case Constants.TAG_FOLLOW:
                    if (GetSet.getFollowNotification().equals(Constants.TAG_TRUE)) {
                        setFollowNotification(map);
                    }
                    break;
               case Constants.TAG_ADMIN:
                    setAdminNotification(map);
                    break;
                case Constants.TAG_FOLLOWER_ON_POST:
                    setLivePostNotification(map);
                    break;
                case Constants.TAG_INTEREST:
                    if (GetSet.getInterestNotification())
                        setInterestNotification(map);
                    break;
                case Constants.TAG_MATCH:
                    if (GetSet.getInterestNotification())
                        setInterestNotification(map);
                    break;

                case Constants.TAG_FOLLOWER_ON_LIVE:
                case Constants.TAG_STREAM_INVITATION:
                    if(!TAG_STREAM_HOST) {
                        setNewLiveNotification(map);
                    }
                    break;
                case Constants.TAG_LIKE:
                case Constants.TAG_GIFT:
                case Constants.TAG_COMMENT:
                case Constants.TAG_MENTION:
                    setFollowNotification(map);
                    break;
            }
        }*/
    }

    private void showNonClickableNotification(String title, String message) {
        String channelId = "no_click_channel";
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "No Click Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.notifyicon) // Use your app's icon here
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true);
        // 👇 No PendingIntent = No action on click

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void setChatNotification(Map<String, String> data) {
        Intent intent = new Intent();
        intent = new Intent(getApplicationContext(), ChatActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(Constants.NOTIFICATION, Constants.TAG_PROFILE);
        intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
        intent.putExtra(Constants.TAG_PARTNER_ID, data.get(Constants.TAG_USER_ID));
        intent.putExtra(Constants.TAG_PARTNER_NAME, data.get(Constants.TAG_USER_NAME));
        intent.putExtra(Constants.TAG_PARTNER_IMAGE, data.get(Constants.TAG_USER_IMAGE));
        App.isAppOpened = true;
        String messageType = "";
        messageType = data.get(Constants.TAG_MSG_TYPE);
        if (GetSet.getChatNotification()!=null){
            if (GetSet.getChatNotification().equals(Constants.TAG_TRUE)) {
                if (App.getCurrentActivity() instanceof ChatActivity) {
                    ChatActivity activity = (ChatActivity) App.getCurrentActivity();
                    if (activity.getPartnerId() != null && !activity.getPartnerId().equals(data.get(Constants.TAG_USER_ID))) {
                        if (messageType.equals(Constants.TAG_TEXT)) {
                            sendNotification(1, data.get(Constants.TAG_USER_NAME), AppUtils.decryptMessage(data.get(Constants.TAG_MESSAGE)), intent);
                        } else if (messageType.equals(Constants.TAG_GIF)) {
                            if (LocaleManager.isRTL()){
                                sendNotification(1, data.get(Constants.TAG_USER_NAME), "GIF", intent);
                            }else{
                                sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.gif), intent);
                            }
                        } else if (messageType.equals(Constants.TAG_AUDIO)) {
                            Log.i(TAG, "setChatNotificationau: " + messageType);

                            if (LocaleManager.isRTL()){
                                sendNotification(1, data.get(Constants.TAG_USER_NAME), "صوتي", intent);
                            }else{
                                sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.audio), intent);
                            }

                        } else if (!messageType.equals(Constants.TAG_MISSED)) {
                            if (LocaleManager.isRTL()){
                                sendNotification(1, data.get(Constants.TAG_USER_NAME), "صورة", intent);
                            }else{
                                sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.image), intent);
                            }

                        }
                    }
                } else {
                    if (messageType.equals(Constants.TAG_TEXT)) {
                        sendNotification(1, data.get(Constants.TAG_USER_NAME), AppUtils.decryptMessage(data.get(Constants.TAG_MESSAGE)), intent);
                    } else if (messageType.equals(Constants.TAG_GIF)) {
                        if (LocaleManager.isRTL()){
                            sendNotification(1, data.get(Constants.TAG_USER_NAME), "GIF", intent);
                        }else{
                            sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.gif), intent);
                        }
                    } else if (messageType.equals(Constants.TAG_AUDIO)) {
                        if (LocaleManager.isRTL()){
                            sendNotification(1, data.get(Constants.TAG_USER_NAME), "صوتي", intent);
                        }else{
                            sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.audio), intent);
                        }
                    } else if (!messageType.equals(Constants.TAG_MISSED)) {
                        if (LocaleManager.isRTL()){
                            sendNotification(1, data.get(Constants.TAG_USER_NAME), "صورة", intent);
                        }else{
                            sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.image), intent);
                        }
                    }

                }
            }
        }

    }

    private void setLivePostNotification(Map<String, String> data) {
        Intent intent = new Intent();
        if (data != null) {
            final String scope = Util.getEmptyIfNull(data.get("scope"));
            final Pattern mainLaunchPattern = Pattern.compile("followerpostvideo");
            Timber.d("setPostLiveNotification: %b", scope.matches(mainLaunchPattern.pattern()));
            if (scope.matches(mainLaunchPattern.pattern())) {
                intent = new Intent(getApplicationContext(), SingleVideoActivity.class);
                intent.putExtra(Constants.TAG_VIDEO_ID, data.get(Constants.TAG_VIDEO_ID));
//                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(Constants.TAG_SCOPE, data.get(Constants.TAG_SCOPE));
                intent.putExtra(Constants.TAG_VIDEO_ID, data.get(Constants.TAG_STREAM_NAME));
                intent.putExtra(Constants.TAG_USER_ID, data.get(Constants.TAG_USER_ID));
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_NOTIFICATION_PAGE);
            }
        }
        String appName = getString(R.string.app_name);

        String message = data.get(Constants.TAG_MESSAGE);
        String check = "";
        String post_video_username = data.get(Constants.TAG_USER_NAME);
        Log.d(TAG, "setFollowNotification_livename: "+post_video_username);
        if (LocaleManager.isRTL()){
            if (message.equalsIgnoreCase("posted a new video")){
                check =(post_video_username + " "+"نشر فيديو جديد");
            }
        }else {
            if (message.equalsIgnoreCase("posted a new video")) {
                check = (post_video_username + " " + data.get(Constants.TAG_MESSAGE));
            }
        }
        sendNotification(2, appName, check, intent);
    }

    private void setFollowNotification(Map<String, String> data) {
        Intent intent = new Intent();
        if (data != null) {
            final String scope = Util.getEmptyIfNull(data.get("scope"));
            final Pattern mainLaunchPattern = Pattern.compile("like|gift|comment|mention|follow");
            Timber.d("setFollowNotification: %b", scope.matches(mainLaunchPattern.pattern()));
            if (scope.matches(mainLaunchPattern.pattern())) {
//                intent = new Intent(getApplicationContext(), SingleVideoActivity.class);
//                intent.putExtra(Constants.TAG_VIDEO_ID, data.get(Constants.TAG_VIDEO_ID));
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(Constants.TAG_SCOPE, data.get(Constants.TAG_SCOPE));
                if (data.containsKey(Constants.TAG_VIDEO_ID)) {
                    intent.putExtra(Constants.TAG_VIDEO_ID, data.get(Constants.TAG_VIDEO_ID));
                }
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_NOTIFICATION_PAGE);
            }
        } else {
            intent = new Intent(getApplicationContext(), OthersProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
            intent.putExtra(Constants.NOTIFICATION, Constants.TAG_FOLLOW);
            intent.putExtra(Constants.TAG_PARTNER_ID, data.get(Constants.TAG_USER_ID));
        }
        String appName = getString(R.string.app_name);
        if (GetSet.getFollowNotification().equals(Constants.TAG_TRUE)) {
            String message = data.get(Constants.TAG_MESSAGE);
            String check = "";
            String user_name = data.get(Constants.TAG_USER_NAME);
            Log.d(TAG, "setFollowNotification_user_name: "+user_name);
            if (LocaleManager.isRTL()){
                if (message.equalsIgnoreCase("starts following you")){
                    check =(user_name + " "+"يبدأ بمتابعتك");
                } else if (message.equalsIgnoreCase("liked your video")){
                    check =(user_name + " "+"أحب الفيديو الخاص بك");
                }else if (message.equalsIgnoreCase("commented on your video")){
                    check =(user_name + " "+"علق على الفيديو الخاص بك");
                }else if (message.equalsIgnoreCase("sent a gift to you")){
                    check =(user_name + " "+"أرسل هدية لك");
                }else if (message.equalsIgnoreCase("mentioned you in a video")){
                    check =(user_name + " "+"ذكرك في مقطع فيديو");
                }
            }else{
                Log.d(TAG, "setFollowNotification: "+message);
                if (message.equalsIgnoreCase("starts following you")){
                    check =(user_name + " "+data.get(Constants.TAG_MESSAGE));
                }else if (message.equalsIgnoreCase("liked your video")){
                    check =(user_name + " "+data.get(Constants.TAG_MESSAGE));
                }else if (message.equalsIgnoreCase("commented on your video")){
                    check =(user_name + " "+data.get(Constants.TAG_MESSAGE));
                }else if (message.equalsIgnoreCase("sent a gift to you")){
                    check =(user_name + " "+data.get(Constants.TAG_MESSAGE));
                }else if (message.equalsIgnoreCase("mentioned you in a video")){
                    check =(user_name + " "+data.get(Constants.TAG_MESSAGE));
                }
            }
            sendNotification(2, appName, check, intent);
        }
    }


    private void setAdminNotification(Map<String, String> data) {
        Intent intent = new Intent();
        intent = new Intent(getApplicationContext(), ChatActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
        intent.putExtra(Constants.NOTIFICATION, Constants.TAG_ADMIN);
        intent.putExtra(Constants.TAG_FROM, Constants.TAG_ADMIN);
        ChatResponse adminChat = dbHelper.getAdminChat(GetSet.getUserId());
        intent.putExtra(Constants.TAG_PARTNER_NAME, adminChat.getUserName());
        Log.d(TAG, "setAdminNotification: " + adminChat.getUserName());
        App.isAppOpened = true;

        if (App.getCurrentActivity() instanceof ChatActivity) {
            ChatActivity activity = (ChatActivity) App.getCurrentActivity();
            if (!activity.isAdminChat) {
                String appName = getString(R.string.app_name);
                sendNotification(0, appName, data.get(Constants.TAG_MESSAGE), intent);
            } else {
                EventBus.getDefault().post(new AdminMessageEvent(true));
            }
        } else {
            String appName = getString(R.string.app_name);
            sendNotification(0, appName, data.get(Constants.TAG_MESSAGE), intent);
        }
    }

    private void setInterestNotification(Map<String, String> data) {
        Intent intent = new Intent();
        intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
        intent.putExtra(Constants.NOTIFICATION, data.get(Constants.TAG_SCOPE));
        String appName = getString(R.string.app_name);
        sendNotification(0, appName, data.get(Constants.TAG_MESSAGE), intent);
    }

    public static void clearAllNotifications(Context context) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancelAll();
        }
    }

    private void setNewLiveNotification(Map<String, String> data) {
        Log.e(TAG,"SETNEWLIVENOTIFICATION: "+ TAG_STREAM_HOST);
      /*  if(!TAG_STREAM_HOST) {*/
            Intent intent = new Intent();
            intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra(Constants.NOTIFICATION, Constants.TAG_LIVE);
            intent.putExtra(StreamConstants.TAG_STREAM_NAME, data.get(StreamConstants.TAG_STREAM_NAME));
            intent.putExtra("stream_type", data.get("stream_type"));
            Log.d(TAG, "setNewLiveNotification_streamType: "+ data.get("stream_type"));
            intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
            String appName = getString(R.string.app_name);

            String message = data.get(Constants.TAG_MESSAGE);
            String check = "";
            String liveuser_name = data.get(Constants.TAG_USER_NAME);
            Log.d(TAG, "setFollowNotification_livename: "+liveuser_name);
            if (LocaleManager.isRTL()){
                if (message.contains("is on live now.")){

                }
            }else {
                if (message.contains("is on live now.")) {

                }

            }

            check = (data.get(Constants.TAG_MESSAGE));
            sendNotification(0, appName, check, intent);
       // }
       /* Intent intent = new Intent();
        intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(Constants.NOTIFICATION, Constants.TAG_LIVE);
        intent.putExtra(StreamConstants.TAG_STREAM_NAME, data.get(StreamConstants.TAG_STREAM_NAME));
        Log.d(TAG, "setNewLiveNotification: "+ data.get(StreamConstants.TAG_STREAM_NAME));
        intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
        String appName = getString(R.string.app_name);

        String message = data.get(Constants.TAG_MESSAGE);
        String check = "";
        String liveuser_name = data.get(Constants.TAG_USER_NAME);
        Log.d(TAG, "setFollowNotification_livename: "+liveuser_name);
        if (LocaleManager.isRTL()){
            if (message.contains("is on live now.")){

            }
        }else {
            if (message.contains("is on live now.")) {

            }

        }

        check = (data.get(Constants.TAG_MESSAGE));
        sendNotification(0, appName, check, intent);*/
    }

    private void setNewBattleLiveNotification(Map<String, String> data) {

        Intent intent = new Intent();
        intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(Constants.NOTIFICATION, "battle");
        intent.putExtra(StreamConstants.TAG_STREAM_NAME, data.get(StreamConstants.TAG_STREAM_NAME));
        Log.d(TAG, "setNewBattleLiveNotification: "+ data.get(StreamConstants.TAG_STREAM_NAME));
        intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
        String appName = getString(R.string.app_name);

        String message = data.get(Constants.TAG_MESSAGE);
        String check = message;
        String liveuser_name = data.get(Constants.TAG_USER_NAME);
//        Log.d(TAG, "setFollowNotification_livename: "+liveuser_name);
        if (LocaleManager.isRTL()){
            if (message.contains("invited for stream battle")){
                check =("أنت مدعو إلى معركة الدفق");
            }
        }else {

                check = ( data.get(Constants.TAG_MESSAGE));

        }
        sendNotification(0, appName, check, intent);
    }

    private void setNewpostvideoNotification(Map<String, String> data) {
        EventBus.getDefault().post(new PostviedoRefresh(true));
        Intent intent = new Intent();
        intent = new Intent(getApplicationContext(), MyProfileActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        String appName = getString(R.string.app_name);

        String message = data.get(Constants.TAG_MESSAGE);
        String check = "";
        if (LocaleManager.isRTL()){
            if (message.equalsIgnoreCase(" Your post posted successfully")){
                check ="تم نشر رسالتك بنجاح";
            }
        }else {
            if (message.equalsIgnoreCase(" Your post posted successfully")) {
                check = data.get(Constants.TAG_MESSAGE);
            }
        }
        sendNotification(0, appName, check, intent);
    }

    private void sendNotification(int notifyId, String title, String message, Intent intent) {
        int uniqueInt = (int) (System.currentTimeMillis() & 0xfffffff);
        long when = System.currentTimeMillis();
        String CHANNEL_ID = getString(R.string.notification_channel_id);
        CharSequence channelName = getString(R.string.app_name);
        PendingIntent resultPendingIntent;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            resultPendingIntent = PendingIntent.getActivity(this, uniqueInt, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT);
        } else {
            resultPendingIntent = PendingIntent.getActivity(this, uniqueInt, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_ONE_SHOT);
        }

        NotificationManager mNotifyManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, channelName, importance);
            if (mNotifyManager != null) {
                mNotifyManager.createNotificationChannel(notificationChannel);
            }
        } /*else {*/
        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this, CHANNEL_ID);

        mBuilder.setChannelId(CHANNEL_ID)
                .setContentText(message)
                .setContentTitle(title)
                .setContentIntent(resultPendingIntent)
                .setSmallIcon(R.mipmap.notifyicon)
                .setColor(ContextCompat.getColor(this, R.color.colorPrimary))
                .setAutoCancel(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            mBuilder.setFullScreenIntent(resultPendingIntent, true);
        }
        mNotifyManager.notify(getString(R.string.app_name), notifyId, mBuilder.build());

    }

    private void addDeviceId() {
        final String token = DevicePref.getInstance(getApplicationContext()).getDeviceToken();
        final String deviceId = android.provider.Settings.Secure.getString(getApplicationContext().getContentResolver(),
                android.provider.Settings.Secure.ANDROID_ID);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());

        request.setAppVersion( InfoUtils.INSTANCE.getVersionName(this));
        Call<Map<String, String>> call3 = apiInterface.pushSignIn(request);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {

            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();

            }
        });

    }
}
