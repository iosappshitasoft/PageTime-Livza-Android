package com.app.pagetime.helper;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.app.pagetime.R;
import com.app.pagetime.apprtc.util.AppRTCUtils;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.ChatActivity;
import com.app.pagetime.pagetime.MainActivity;
import com.app.pagetime.pagetime.VideoCallActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.model.AddDeviceRequest;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.event.RecentStreamEvent;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.DeviceTokenPref;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.SharedPref;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import org.greenrobot.eventbus.EventBus;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = MyFirebaseMessagingService.class.getSimpleName();
    ApiInterface apiInterface;
    DBHelper dbHelper;
    Context mContext;
    AppUtils appUtils;

    @Override
    public void onNewToken(String deviceToken) {
        super.onNewToken(deviceToken);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Logging.i(TAG, "onNewToken: " + deviceToken);
        DeviceTokenPref.getInstance(this).saveDeviceToken(deviceToken);
        if (SharedPref.getBoolean(SharedPref.IS_LOGGED, false)) {
            GetSet.setLogged(true);
            addDeviceId();
        }
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Logging.i(TAG, "onMessageReceived getData: " + remoteMessage.getData());
        Logging.i(TAG, "onMessageReceived getNotification: " + remoteMessage.getNotification());
        dbHelper = DBHelper.getInstance(this);
        mContext = this;
        appUtils = new AppUtils(this);
        Map<String, String> map = remoteMessage.getData();
        String scope = map.get(Constants.TAG_SCOPE);
        if (scope != null) {
            switch (scope) {
                case Constants.TAG_TEXT_CHAT:
                    setChatNotification(map);
                    break;
                case Constants.TAG_VIDEO_CALL:
                case Constants.TAG_ENDED:
                    if (App.getCurrentActivity() == null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            if (ContextCompat.checkSelfPermission(mContext, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_DENIED) {
                                Looper.prepare();
                                App.makeToast("Please Enable Phone Settings");
                                mContext.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + mContext.getPackageName())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                            }
                            else{
                                onCalReceived(map, scope);
                            }
                        }else{
                            onCalReceived(map, scope);
                        }
                    }
                    /*onCalReceived(map, scope);*/


                    break;
                case Constants.TAG_FOLLOW:
                    if (GetSet.getFollowNotification().equals(Constants.TAG_TRUE))
                        setFollowNotification(map);
                    break;
                case Constants.TAG_ADMIN:
                    setAdminNotification(map);
                    break;
                case Constants.TAG_INTEREST:
                case Constants.TAG_MATCH:
                    if (GetSet.getInterestNotification())
                        setInterestNotification(map);
                    break;
                case Constants.TAG_FOLLOWER_ON_LIVE:
                case Constants.TAG_STREAM_INVITATION:
                    setNewLiveNotification(map);
                    break;
            }
        }
    }

    private void onCalReceived(Map<String, String> map, String scope) {
        String userId = map.get(Constants.TAG_USER_ID);
        String userName = map.get(Constants.TAG_USER_NAME);
        String userImage = map.get(Constants.TAG_USER_IMAGE);
        String receiverId = map.get(Constants.TAG_RECEIVER_ID);
        String chatType = map.get(Constants.TAG_CHAT_TYPE);
        String utcTime = map.get(Constants.TAG_CREATED_AT);
        String callType = map.get(Constants.TAG_CALL_TYPE);
        String roomId = map.get(Constants.TAG_ROOM_ID);
        String platform = map.get(Constants.TAG_PLATFORM);

        Log.i(TAG, "myfionCalReceive: "+utcTime);
        long diffInMs = System.currentTimeMillis() - AppUtils.getTimeFromUTC(mContext, utcTime);
        long diffSeconds = diffInMs / 1000;
        Log.i(TAG, "myfionCalReceived: "+diffInMs);
        if (diffSeconds < 30 && scope.equalsIgnoreCase(Constants.TAG_VIDEO_CALL)) {
            TelephonyManager telephony = (TelephonyManager) mContext.getSystemService(Context.TELEPHONY_SERVICE);
            int isPhoneCallOn = telephony.getCallState();
            if (!Constants.isInRandomCall && !Constants.isInStream && !VideoCallActivity.isInCall && isPhoneCallOn == 0) {
                VideoCallActivity.isInCall = true;
                AppRTCUtils appRTCUtils = new AppRTCUtils(getApplicationContext());
                Intent intent = appRTCUtils.connectToRoom(userId, Constants.TAG_RECEIVE, chatType);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra(Constants.TAG_ROOM_ID, roomId);
                intent.putExtra(Constants.TAG_PLATFORM, platform);
                intent.putExtra(Constants.TAG_USER_ID, userId);
                intent.putExtra(Constants.TAG_USER_NAME, userName);
                intent.putExtra(Constants.TAG_USER_IMAGE, userImage);
                intent.putExtra(Constants.TAG_RECEIVER_ID, receiverId);
                startActivity(intent);
            }
        } else if (scope.equalsIgnoreCase(Constants.TAG_ENDED)) {

            Log.i(TAG, "firebaseonCalReceived: "+scope);
            Log.i(TAG, "firebaseonCalReceivedapp: "+App.getCurrentActivity());
            if (App.getCurrentActivity() instanceof VideoCallActivity) {
                Log.i(TAG, "firebaseonCalReceived: "+scope);
                Log.i(TAG, "firebaseonCalReceivedi: "+userId);
                String iosUserId=userId.replaceAll("Optional","");
                String ios=iosUserId.replace("(\")","");
                Log.i(TAG, "firebaseonCalReceivedif: "+iosUserId);
                Log.i(TAG, "firebaseonCalReceivediff: "+ios);
                VideoCallActivity activity = (VideoCallActivity) App.getCurrentActivity();
//                stopService(new Intent(getBaseContext(), CallNotificationService.class));
                if (activity.isSender) {
                    if (activity.receiverId.equals(userId)) {
                        activity.finishAndRemoveTask();
                    }
                } else {
                    if (activity.userId.equals(userId)) {
                        Log.i(TAG, "firebaseonCalReceivedifff: "+userId);
                        activity.finishAndRemoveTask();

                    }
                }
               /* if (userId.contains("Optional")){
                    Log.i(TAG, "firebaseonCalReceivediffoptio: "+userId);
                    activity.finishActivity();
                    activity.finish();
                }*/

            }
            else {
                Log.i(TAG, "firebaseonCalReceivedelse: "+scope);
                if(VideoCallActivity.activity != null)
                    VideoCallActivity.activity.finishAndRemoveTask();
            }
        }
    }
    private PendingIntent setIntent(Intent intent) {
        int uniqueInt = (int) (System.currentTimeMillis() & 0xfffffff);

        return PendingIntent.getActivity(this, uniqueInt, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    public NotificationCompat.Builder createSingleNotificationBuilder() {


        return new NotificationCompat.Builder(this, getString(R.string.notification_channel_id))
                .setChannelId(getString(R.string.notification_channel_id))
                .setTicker(getString(R.string.app_name))
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(this, R.color.colorAccent))
                .setAutoCancel(true);
    }


    private void setChatNotification(Map<String, String> data) {
        Intent intent = new Intent();
        if (Constants.RANDOU_ENABLED) {
            if (!Constants.isInRandomCall && !Constants.isInVideoCall) {
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_PROFILE);
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.TAG_PARTNER_ID, data.get(Constants.TAG_USER_ID));
                intent.putExtra(Constants.TAG_PARTNER_NAME, data.get(Constants.TAG_USER_NAME));
                intent.putExtra(Constants.TAG_PARTNER_IMAGE, data.get(Constants.TAG_USER_IMAGE));
            }
        } else {
            if (!Constants.isInVideoCall) {
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_PROFILE);
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.TAG_PARTNER_ID, data.get(Constants.TAG_USER_ID));
                intent.putExtra(Constants.TAG_PARTNER_NAME, data.get(Constants.TAG_USER_NAME));
                intent.putExtra(Constants.TAG_PARTNER_IMAGE, data.get(Constants.TAG_USER_IMAGE));
            }
        }
        String messageType = "";
        messageType = data.get(Constants.TAG_MSG_TYPE);
        if (GetSet.getChatNotification().equals(Constants.TAG_TRUE)) {
            Log.i(TAG, "setChatNotificationa: "+messageType);
            if (App.getCurrentActivity() instanceof ChatActivity) {
                ChatActivity activity = (ChatActivity) App.getCurrentActivity();
                if (activity.getPartnerId() != null && !activity.getPartnerId().equals(data.get(Constants.TAG_USER_ID))) {
                    if (messageType.equals(Constants.TAG_TEXT)) {
                        sendNotification(1, data.get(Constants.TAG_USER_NAME), AppUtils.decryptMessage(data.get(Constants.TAG_MESSAGE)), intent);
                    }else if(messageType.equals(Constants.TAG_GIF)){
                        sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.gif), intent);
                    } else if(messageType.equals(Constants.TAG_AUDIO)){
                        Log.i(TAG, "setChatNotificationau: "+messageType);
                        sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.audio), intent);
                    }else if (!messageType.equals(Constants.TAG_MISSED)) {
                        sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.image), intent);
                    }
                }
            } else {
                if (messageType.equals(Constants.TAG_TEXT)) {
                    sendNotification(1, data.get(Constants.TAG_USER_NAME), AppUtils.decryptMessage(data.get(Constants.TAG_MESSAGE)), intent);
                }else if(messageType.equals(Constants.TAG_GIF)){
                    sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.gif), intent);
                } else if(messageType.equals(Constants.TAG_AUDIO)){
                    Log.i(TAG, "setChatNotificationaud: "+messageType);
                    sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.audio), intent);
                } else if (!messageType.equals(Constants.TAG_MISSED)) {
                    sendNotification(1, data.get(Constants.TAG_USER_NAME), getString(R.string.image), intent);
                }
                Log.i(TAG, "setChatNotificationaudi: "+messageType);

            }
        }
    }

    private void setFollowNotification(Map<String, String> data) {
        Intent intent = new Intent();
        if (Constants.RANDOU_ENABLED) {
            if (!Constants.isInRandomCall && !Constants.isInVideoCall) {
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_FOLLOW);
                intent.putExtra(Constants.TAG_PARTNER_ID, data.get(Constants.TAG_USER_ID));
            }
        } else {
            if (!Constants.isInVideoCall) {
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_FOLLOW);
                intent.putExtra(Constants.TAG_PARTNER_ID, data.get(Constants.TAG_USER_ID));
            }
        }
        String appName = getString(R.string.app_name);
        if (GetSet.getFollowNotification().equals(Constants.TAG_TRUE)) {
            sendNotification(2, appName, data.get(Constants.TAG_MESSAGE), intent);
        }
    }

    private void setAdminNotification(Map<String, String> data) {
        if(App.getCurrentActivity() instanceof  ChatActivity){
            ChatActivity activity = (ChatActivity) App.getCurrentActivity();
            Log.e("logMsgg","working");
            activity.getAdminMessages();
        }
        if(App.getCurrentActivity() instanceof MainActivity){
            MainActivity activity = (MainActivity) App.getCurrentActivity();
            activity.chatFragment.getAdminMessages();
        }
        Intent intent = new Intent();
        if (Constants.RANDOU_ENABLED) {
            if (!Constants.isInRandomCall && !Constants.isInVideoCall) {
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_ADMIN);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_ADMIN);
            }
        } else {
            if (!Constants.isInVideoCall) {
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.NOTIFICATION, Constants.TAG_ADMIN);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_ADMIN);
            }
        }
        String appName = getString(R.string.app_name);
        sendNotification(0, appName, data.get(Constants.TAG_MESSAGE), intent);
    }

    private void setInterestNotification(Map<String, String> data) {
        Intent intent = new Intent();
        if (Constants.RANDOU_ENABLED) {
            if (!Constants.isInRandomCall && !Constants.isInVideoCall) {
                intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
                intent.putExtra(Constants.NOTIFICATION, data.get(Constants.TAG_SCOPE));
            }
        }
        String appName = getString(R.string.app_name);
        sendNotification(0, appName, data.get(Constants.TAG_MESSAGE), intent);
    }

    private void setNewLiveNotification(Map<String, String> data) {
        RecentStreamEvent streamEvent = new RecentStreamEvent();
        streamEvent.setUserId(GetSet.getUserId());
        EventBus.getDefault().post(streamEvent);

        Intent intent = new Intent();
        intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(Constants.NOTIFICATION, Constants.TAG_LIVE);
        intent.putExtra(StreamConstants.TAG_STREAM_NAME, data.get(StreamConstants.TAG_STREAM_NAME));
        intent.putExtra(Constants.TAG_FROM_FOREGROUND, App.isOnAppForegrounded());
        String appName = getString(R.string.app_name);
        sendNotification(0, appName, data.get(Constants.TAG_MESSAGE), intent);
    }

    private void sendNotification(int notifyId, String title, String message, Intent intent) {
        int uniqueInt = (int) (System.currentTimeMillis() & 0xfffffff);
        long when = System.currentTimeMillis();
        String CHANNEL_ID = getString(R.string.notification_channel_id);
        CharSequence channelName = getString(R.string.app_name);
       /* PendingIntent resultPendingIntent =
                PendingIntent.getActivity(this, uniqueInt, intent, PendingIntent.FLAG_UPDATE_CURRENT);
*/

        PendingIntent resultPendingIntent;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            resultPendingIntent = PendingIntent.getActivity(this, uniqueInt, intent,
                    PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_ONE_SHOT);
        } else {
            resultPendingIntent = PendingIntent.getActivity(this, uniqueInt, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_ONE_SHOT);
        }
        NotificationManager mNotifyManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, channelName, importance);
            mNotifyManager.createNotificationChannel(notificationChannel);
        }

     /*   NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this, CHANNEL_ID);

        mBuilder.setChannelId(CHANNEL_ID)
                .setContentText(message)
                .setContentTitle(title)
                .setContentIntent(resultPendingIntent)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(this, R.color.colorPrimary))
                .setAutoCancel(true);
        mNotifyManager.notify(getString(R.string.app_name), notifyId, mBuilder.build());*/
       /* Notification summaryNotification =
                new NotificationCompat.Builder(this, getString(R.string.notification_channel_id))
                        .setChannelId(getString(R.string.notification_channel_id))
                        .setContentTitle(getString(R.string.app_name))
                        .setContentText(message)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentIntent(resultPendingIntent)
                        .setAutoCancel(true)
                        .setColor(ContextCompat.getColor(this, R.color.colorPrimary))
                        .build();
        showNotification(summaryNotification, 0, "Livza");
*/
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this)
                .setSmallIcon(R.drawable.ic_notification)
                .setChannelId(CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setContentIntent(resultPendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        notificationManager.notify(notifyId , notificationBuilder.build());
    }

    private void showNotification(Notification notification, int id, String tag) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        manager.notify(id, notification);
        // NotificationManagerCompat.from(this).notify(id, notification);
    }


    private void addDeviceId() {
        final String token = DeviceTokenPref.getInstance(getApplicationContext()).getDeviceToken();
        final String deviceId = android.provider.Settings.Secure.getString(getApplicationContext().getContentResolver(),
                android.provider.Settings.Secure.ANDROID_ID);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());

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