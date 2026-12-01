package com.cashgate.chobi.addon.livestream.external.utils;

import static com.cashgate.chobi.utils.Constants.IMAGE_DIRECTORY;

import android.content.Context;
import android.util.Log;
import android.view.View;

import com.cashgate.chobi.model.GetSet;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;


/**
 * Created by hitasoft on 12/3/18.
 */

public class Constants {

    public static final int LIVE_ALLOW_COUNT = 100;
    public static final boolean IS_PRODUCTION_SERVER = true; // Do false for Alpha Production Server
    public static final String PUSHER_KEY_LIVE = "367ee9c0762d11e3a076";  //live

    public static boolean check_bottleID = false;

    //New Dev
    public static final String SITE_URL_DEV_NEW = "https://dev.chobi.live"; // site main url
    public static final String DOMAIN_URL_DEV_NEW = "dev.chobi.live"; // site main url
    // public static final String DOMAIN_CERTIFICATE_DEV = SecurityUtils.INSTANCE.getApiSha256KeyDev(); // site main url
    public static final String DOMAIN_CERTIFICATE_DEV = "sha256/saSyFImS3RXDeuUAPyxqNYTnVqd66Ga4/DfFjBjHwkA="; // site main url

    public static final String API_URL_DEV_LIVE_NEW = SITE_URL_DEV_NEW + "/api/"; // base url for all api
    public static final String LIVE_SOCKET_DEV_URL_NEW = "https://dev.chobi.live/"; // socket for live streaming
    public static final String PUSHER_BASE_DEV_URL_NEW = "https://dev.chobi.live/pusher/";
    //  public static final String PUSHER_KEY_NEW_DEV = SecurityUtils.INSTANCE.pusherDevKey();
    public static final String PUSHER_KEY_NEW_DEV = "d35e1f4f62e43426bd86";
    public static final String PUSHER_AUTH_DEV_URL_NEW = "https://dev.chobi.live/pusher/user-auth";
    public static final String CHAT_SOCKET_DEV_URL_NEW = "wss://dev.chobi.live/ws/";

    //New Live
    public static final String SITE_URL_NEW = "https://chobi.live"; // site main url
    public static final String DOMAIN_URL_LIVE_NEW = "apihub.chobi.live"; // site main url
    //   public static final String DOMAIN_CERTIFICATE_LIVE= SecurityUtils.INSTANCE.getApiSha256KeyLive();
    public static final String DOMAIN_CERTIFICATE_LIVE = "sha256/kwkxZS/wJKlcSaUTM2gOcUkvmGrM4DVxOeO9rGA+/74=";
    public static final String API_URL_LIVE_NEW = "https://apihub.chobi.live/api/"; // base url for all api
    public static final String LIVE_SOCKET_URL_NEW = "https://apihub.chobi.live/"; // socket for live streaming
    public static final String PUSHER_BASE_URL_NEW = "https://apihub.chobi.live/pusher/";
    public static final String PUSHER_AUTH_URL_NEW = "https://apihub.chobi.live/pusher/user-auth";
    public static final String CHAT_SOCKET_URL_NEW = "wss://apihub.chobi.live/ws/";


    //Live
    public static final String SITE_URL = IS_PRODUCTION_SERVER ? SITE_URL_NEW : SITE_URL_DEV_NEW;
    public static final String DOMAIN = IS_PRODUCTION_SERVER ? DOMAIN_URL_LIVE_NEW : DOMAIN_URL_DEV_NEW;
    public static final String DOMAIN_CERTIFICATE = IS_PRODUCTION_SERVER ? DOMAIN_CERTIFICATE_LIVE : DOMAIN_CERTIFICATE_DEV;
    public static final String API_URL = IS_PRODUCTION_SERVER ? API_URL_LIVE_NEW : API_URL_DEV_LIVE_NEW;
    public static final String LIVE_SOCKET_URL = IS_PRODUCTION_SERVER ? LIVE_SOCKET_URL_NEW : LIVE_SOCKET_DEV_URL_NEW;
    public static final String PUSHER_KEY = IS_PRODUCTION_SERVER ? PUSHER_KEY_LIVE : PUSHER_KEY_NEW_DEV;
    public static final String PUSHER_BASE_URL = IS_PRODUCTION_SERVER ? PUSHER_BASE_URL_NEW : PUSHER_BASE_DEV_URL_NEW;
    public static final String PUSHER_AUTH_URL = IS_PRODUCTION_SERVER ? PUSHER_AUTH_URL_NEW : PUSHER_AUTH_DEV_URL_NEW;
    public static final String CHAT_SOCKET_URL = IS_PRODUCTION_SERVER ? CHAT_SOCKET_URL_NEW : CHAT_SOCKET_DEV_URL_NEW;


    //Dev
   /* public static final String SITE_URL = SITE_URL_DEV_NEW;
    public static final String DOMAIN = DOMAIN_URL_DEV_NEW;
    public static final String DOMAIN_CERTIFICATE = IS_PRODUCTION_SERVER ? DOMAIN_CERTIFICATE_LIVE : DOMAIN_CERTIFICATE_DEV;
    public static final String API_URL = API_URL_DEV_LIVE_NEW;
    public static final String LIVE_SOCKET_URL = LIVE_SOCKET_DEV_URL_NEW;
    public static final String PUSHER_KEY = PUSHER_KEY_NEW_DEV;
    public static final String PUSHER_BASE_URL = PUSHER_BASE_DEV_URL_NEW;
    public static final String PUSHER_AUTH_URL = PUSHER_AUTH_DEV_URL_NEW;
    public static final String CHAT_SOCKET_URL = CHAT_SOCKET_DEV_URL_NEW;*/


    /// /stage URL
 /*
 public static final String SITE_URL = "https://chobi.live"; // site main url
 public static final String API_URL = SITE_URL + ":3000/"; // base url for all api
 public static final String LIVE_SOCKET_URL = "https://chobi.live:8082/"; // socket for live streaming
 public static final String PUSHER_KEY = "047280993ddb9f018c6b";  //stage
 public static final String PUSHER_BASE_URL = "https://chobi.live:8083/";
 public static final String PUSHER_AUTH_URL = "https://chobi.live:8083/pusher/user-auth";
 public static final String CHAT_SOCKET_URL = "wss://chobi.live:8087/";
 */


    public static final String RTMP_URL = "";
    public final static String BASE_URL = "https://products.hitasoft.in:8989/";


    // public static final String PUSHER_KEY = "bfaf0ee46f0e40ad1037";  //live
    // public static final String PUSHER_KEY = "047280993ddb9f018c6b";  // staging
    //public static final String PUSHER_KEY = "f2d20866049e1d52c22d";  //dev

    //public static final String PUSHER_BASE_URL = "https://dev.chobi.live:8083/";
    //public static final String PUSHER_AUTH_URL = "https://dev.chobi.live:8083/pusher/user-auth";

    public static final String TAG_RECORDED = "recorded";
    public static final String APP_SHARE_URL = SITE_URL;

    /*Used for Intent and other purpose*/
    public static final String TAG_LANGUAGE_CODE = "language_code";
    public static final String TAG_TRANSLATE_LANGUAGE_CODE = "translate_language_code";
    public static final String LANGUAGE_ENGLISH = "en";
    public static final String LANGUAGE_FRENCH = "fr";
    public static final String TAG_DEFAULT_LANGUAGE_CODE = LANGUAGE_ENGLISH;
    public static final String TAG_TITLE = "title";

    public static final String TAG_REPORT = "report";
    public static final String TAG_FROM = "from";
    public static final String TAG_VIDEO = "video";

    // Table column name:
    public static final String TAG_STATUS = "status";
    public static final String TAG_OUT_OF_BALANCE_STATUS = "out_of_blance";

    public static String TAG_USER_NAME = "user_name";
    public static String TAG_USER_IMAGE = "user_image";
    public static final String TAG_USER_ID = "user_id";
    public static String TAG_RECEIVER_ID = "receiver_id";
    public static String TAG_MESSAGE = "message";
    public static String TAG_TYPE = "type";
    public static String TAG_SUCCESS = "success";
    public static final String TAG_IMAGE = "image";
    public static final String TAG_HISTORY = "history";
    public static final String TAG_TEXT = "text";
    public static final String TAG_VISIBILITY = "visibility";
    public static final String TAG_TRUE = "true";
    public static final String TAG_FALSE = "false";
    public static final String TAG_NAME = "name";
    public static final String TAG_OTHER_PROFILE = "other_profile";
    public static final String TAG_RECENT = "recent";
    public static final int MAX_LIMIT = 20;
    public static final String TAG_USER = "user";
    public static final String TAG_LIVE = "live";
    public static final String TAG_LIVE_STREAMING = "livestreaming";
    public static final String TAG_SUBSCRIBE = "subscribe";

    public static final String TAG_BATTLE_ID = "battle_id";
    public static final String TAG_STREAM_NAME = "stream_name";
    public static final String TAG_OPPONENT_STREAM_NAME = "opponent_stream_name";
    public static final String TAG_MULTIPLY_GEM_COUNT = "multiply_gem_count";


    /* minute * 1000 * seconds * milliseconds */
    public static final int CAMERA_REQUEST_CODE = 111;
    public static final int STREAM_REQUEST_CODE = 114;
    public static final int PUBLISH_REQUEST_CODE = 502;

    public static boolean isExternalPlay = false;
    public static boolean isInStream = false;

    public static String SHARED_PREFERENCE = "SavedPref";

    public static final String TAG_PARTNER_ID = "partner_id";
    public static final String TAG_PARTNER_NAME = "partner_name";
    public static final String TAG_PARTNER_IMAGE = "partner_image";
    public static final String IS_VIDEO_DELETED = "isVideoDeleted";
    public static final String TAG_VIDEO_TRIM = "videorecord";
    public static final String TAG_MIX_VIDEO = "audiomixvideo";
    public static final String TAG_MOV_AUDIO = "movaudio";
    public static final String TAG_VIDEO_THUMBNAIL = "coverpic";
    public static final String TAG_SINGLE_VIDEO = "singleVideo";

    public static final String TAG_GIFT_ID = "gift_id";
    public static final String TAG_GIFT = "gift";
    public static final String TAG_GIFT_ICON = "gift_icon";
    public static final String TAG_GIFT_TITLE = "gift_title";
    public static final String USER_TYPE = "user_type";
    public static final String TAG_TOTAL_GEMS = "total_gems";
    public static final String TAG_GIFT_FROM = "gift_from";
    public static final String TAG_GIFT_TO = "gift_to";
    public static final String TAG_GIFT_POSITION = "gift_position";
    public static final String TAG_GEMS_COUNT = "gems_count";
    public static final String TAG_HAND_RAISE = "handraise";
    public static final String TAG_HAND_RAISE_REJECT = "handraise_cancel";
    public static final String TAG_HAND_RAISE_ACCEPT = "handraise_accepted";
    public static final String TAG_HOST_ID = "host_id";
    public static final String TAG_FOLLOW_USER = "Follow";
    public static final String TAG_UNFOLLOW_USER = "Unfollow";
    public static final String TAG_INTENT_DATA = "intent_data";
    public static final String IMAGE_URL = SITE_URL + IMAGE_DIRECTORY + "/public/img/accounts/";
    public static final String TAG_PUBLISH = "publish";
    public static final String TAG_SHARE = "share";
    public static final String TAG_SEND_CHAT = "_sendChat";
    public static final String TAG_SEND = "send";
    public static final String TAG_USER_CHAT = "user_chat";
    public static final String TAG_CHAT_ID = "chat_id";
    public static String TAG_CHAT_TYPE = "chat_type";
    public static String TAG_MSG_TYPE = "msg_type";
    public static String TAG_MESSAGE_END = "message_end";
    public static final String TAG_THUMBNAIL = "thumbnail";
    public static String TAG_CHAT_TIME = "chat_time";
    public static final String TAG_MSG_ID = "msg_id";
    public static final String TAG_USERS_LIST = "users_list";

    public static final String OneXOne = "1on1";
    public static final String TwoXTwo = "2on2";
    public static final String TEAM_A = "TeamA";
    public static final String TEAM_B = "TeamB";
    public static boolean ROOM_NOT_EXIST = false;

    public static boolean isSendInvite = false;
    public static final String KEY_LAST_BG_TIME = "last_bg_time";
    public static final long TIMEOUT_MS = 80 * 1000;



    public static void playGiftAnimation2(Context context, SVGAImageView svgaImage) {
        Log.e("svgaImage", "playGiftAnimation2: "+GetSet.getIs_crown_url());
        if(!GetSet.getIs_crown_url().isEmpty()) {
            svgaImage.setVisibility(View.VISIBLE);
            SVGAParser parser = new SVGAParser(context);

            try {
                parser.decodeFromURL(
                        new URL(GetSet.getIs_crown_url()),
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
}
