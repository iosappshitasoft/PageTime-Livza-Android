package com.cashgate.chobi.utils.api;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.model.Gift;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.google.gson.Gson;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.AppDefaultResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ReportRequest;
import com.cashgate.chobi.model.ReportResponse;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class CommonApi {

//    Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void getAppDefaultData(Context context) {
        ExecutorService mExecutorService = Executors.newSingleThreadExecutor();
        if (NetworkReceiver.isConnected()) {
            mExecutorService.execute(new Runnable() {
                public void run() {
                    ApiInterface apiInterface = ApiClient.INSTANCE.getClient(context).create(ApiInterface.class);
                    Call<AppDefaultResponse> call = apiInterface.getAppDefaultData(Constants.TAG_ANDROID);
                    call.enqueue(new Callback<AppDefaultResponse>() {
                        @Override
                        public void onResponse(Call<AppDefaultResponse> call, Response<AppDefaultResponse> response) {
                            if (response.isSuccessful() && response.body()!=null && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                AppDefaultResponse defaultData = response.body();
                                try {
                                    Log.e(TAG, "App Defaults:::::::" + new Gson().toJson(response.body()) + "");
                                } catch (Exception e) {
                                    Log.e(TAG, "App Defaults::: (serialization failed) " + e.getMessage());
                                }
//                              Timber.d("getAppDefaultData: %s", App.getGsonPrettyInstance().toJson(defaultData));
                                AdminData.resetData();
                                if(defaultData.getForceUpdate()!=null
                                        &&
                                        defaultData.getForceUpdate().equals("1")
                                        &&
                                        GetSet.isLogged()
                                        &&
                                        (GetSet.getUserId()!=null)){
                                    updateAuthToken(apiInterface,context);
                                }
                                AdminData.freeGems = defaultData.getFreeGems();
                                AdminData.is_livestream = defaultData.getIs_livestream();
                                AdminData.is_wallet = defaultData.getIs_wallet();
                                AdminData.last_gifted_date_limit = defaultData.getMinimum_days_for_nongifting_users();
                                AdminData.profile_name_update_day_limit = defaultData.getUsername_updation_days_limit();
                                AdminData.LIVE_ALLOW_COUNT = Integer.parseInt(defaultData.getLive_allow_count() != null ? defaultData.getLive_allow_count() : AdminData.LIVE_ALLOW_COUNT + "");
                                AdminData.mediaURL = defaultData.getMedia_url() + "";
                                List<Gift> shortGifts = new ArrayList<>();
                                List<Gift> liveGifts = new ArrayList<>();
                                for (Gift gift : defaultData.getGifts()) {
                                    if (gift.getType().equalsIgnoreCase("short_video")) {
                                        shortGifts.add(gift);
                                    } else {
                                        liveGifts.add(gift);
                                    }
                                }

                                AdminData.live_giftList = liveGifts;
                                AdminData.giftList = shortGifts;


//                                AdminData.giftList = defaultData.getGifts();
                                AdminData.two_x_duration = defaultData.getTwoXDuration();
                                AdminData.three_x_duration = defaultData.getThreeXDuration();
                                AdminData.two_x_duration_gapseconds = defaultData.getTwoXDuration();
                                AdminData.three_x_duration_gapseconds = defaultData.getThreeXDuration();

                                AdminData.battle_durations = defaultData.getBattle_durations();
                                AdminData.aws_pinpoint_status = defaultData.getAws_pinpoint_status();

                                Log.e("user_id", GetSet.getUserId() + "");
                                Log.e("two_x_duration_gapseconds", AdminData.two_x_duration_gapseconds + "");
                                Log.e("three_x_duration_gapseconds", AdminData.three_x_duration_gapseconds + "");
                                int giftList = defaultData.getGifts().size();
                                Log.e(TAG, "Gift Size : " + giftList + "");
                                for (int i = 0; i < giftList; i++) {
                                    if (defaultData.getGifts().get(i).getIconType().equals("html")) {

                                        String url = AdminData.mediaURL + defaultData.getGifts().get(i).getGftHtmlIcon();
                                        String file_name = url.substring(url.lastIndexOf('/') + 1);
                                        String path = getStorageDirectory(context) + "/Chobi/Gift/Animated/" + file_name;
//                                        Log.e(TAG, "Step 2, getFile , filename : " + file_name + "file path : " + path + "");
                                        File file = new File(path);
                                        if (!file.exists()) {
//                                            Log.e("url and file name : ", url + "," + file_name);
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);

                                        } else {
//                                            Log.e(TAG,"file already available");
                                        }


                                        String audio_url = AdminData.mediaURL + defaultData.getGifts().get(i).getGft_html_wav();
                                        String audio_file_name = audio_url.substring(audio_url.lastIndexOf('/') + 1);
//                                        Log.e("audio url and file: ", audio_url + "," + audio_file_name);

                                        if (!audio_url.contains("gifts/undefined")) {
                                            String audioPath = getStorageDirectory(context) + "/Chobi/Gift/Audio/" + audio_file_name;
                                            File audioFile = new File(audioPath);
                                            if (audioFile.exists()) {
//                                                Log.e(TAG,"Audio file there");
                                                // The audio file exists
                                                // You can perform further actions here
                                            } else {
                                                // The audio file doesn't exist
                                                // You can handle this situation here
                                                FileDownloaderTaskForAudio downloaderTaskForAudio = new FileDownloaderTaskForAudio(context);
                                                downloaderTaskForAudio.execute(audio_url, audio_file_name);
                                            }

                                            //here need to check one condition


                                        }

                                    } else if (defaultData.getGifts().get(i).getIconType().equals("svga")) {
                                        String url = defaultData.getGifts().get(i).getGftSvgaIcon();
                                        String file_name = url.substring(url.lastIndexOf('/') + 1);
//                                        Log.e("url and file name : ", url + "," + file_name);
                                        FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                        downloaderTask.execute(url, file_name);

                                    } else {
                                        String url = AdminData.mediaURL + defaultData.getGifts().get(i).getGft_mp4_url();
                                        String file_name = url.substring(url.lastIndexOf('/') + 1);
                                        String path = getStorageDirectory(context) + "/Chobi/Gift/Animated/" + file_name;
//                                        Log.e(TAG, "Step 2, getFile , filename : " + file_name + "file path : " + path + "");
                                        File file = new File(path);
                                        if (!file.exists()) {
//                                            Log.e("url and file name : ", url + "," + file_name);
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);

                                        } else {
//                                            Log.e(TAG,"file already available");
                                        }
                                    }
                                }
                                downloadHtmlFile();

                              /*  if(GetSet.getUserId() == null ) {

                                    int giftList = defaultData.getGifts().size();
                                    Log.e(TAG, "Gift Size : " + giftList + "");
                                    for (int i = 0; i < giftList; i++) {
                                        if (defaultData.getGifts().get(i).getIconType().equals("html")) {
                                            String url = defaultData.getGifts().get(i).getGftHtmlIcon();
                                            String file_name = url.substring(url.lastIndexOf('/') + 1);
                                            Log.e("url and file name : ", url + "," + file_name);
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);

                                            String audio_url = defaultData.getGifts().get(i).getGft_html_wav();
                                            String audio_file_name = audio_url.substring(audio_url.lastIndexOf('/') + 1);
                                            Log.e("audio url and file: ", audio_url + "," + audio_file_name);
                                            FileDownloaderTaskForAudio downloaderTaskForAudio = new FileDownloaderTaskForAudio(context);
                                            downloaderTaskForAudio.execute(audio_url, audio_file_name);


                                        } else if (defaultData.getGifts().get(i).getIconType().equals("svga")) {
                                            String url = defaultData.getGifts().get(i).getGftSvgaIcon();
                                            String file_name = url.substring(url.lastIndexOf('/') + 1);
                                            Log.e("url and file name : ", url + "," + file_name);
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);

                                        } else {

                                        }
                                    }
                                    downloadHtmlFile();
                                }*/
                             /*   int giftList = defaultData.getGifts().size();
                                Log.e(TAG, "Gift Size : " + giftList + "");
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    downloadFile(context);
                                }else {

                                    for (int i = 0; i < giftList; i++) {
                                        if (defaultData.getGifts().get(i).getIconType().equals("html")) {
                                            String url = defaultData.getGifts().get(i).getGftHtmlIcon();
                                            String file_name = url.substring(url.lastIndexOf('/') + 1);
                                            Log.e("url and file name : ", url + "," + file_name);
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);

                                            String audio_url = defaultData.getGifts().get(i).getGft_html_wav();
                                            String audio_file_name = audio_url.substring(audio_url.lastIndexOf('/') + 1);
                                            Log.e("audio url and file: ", audio_url + "," + audio_file_name);
                                            FileDownloaderTaskForAudio downloaderTaskForAudio = new FileDownloaderTaskForAudio(context);
                                            downloaderTaskForAudio.execute(audio_url, audio_file_name);


                                        } else if (defaultData.getGifts().get(i).getIconType().equals("svga")) {
                                            String url = defaultData.getGifts().get(i).getGftSvgaIcon();
                                            String file_name = url.substring(url.lastIndexOf('/') + 1);
                                            Log.e("url and file name : ", url + "," + file_name);
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);

                                        } else {

                                        }
                                    }
                                    downloadHtmlFile();
                                }
                             */
                                AdminData.giftsDetails = defaultData.getGiftsDetails();
                                AdminData.primeDetails = defaultData.getPrimeDetails();
                                AdminData.reportList = defaultData.getReports();
                                AdminData.userReportList = defaultData.getUserReports();
                                Log.d(TAG, "onResponse_userReport: " + AdminData.userReportList);
                                AdminData.livestream_reports = defaultData.getLivestream_reports();
                                Log.d(TAG, "onResponse_livestream_reports: " + defaultData.getLivestream_reports());
                                /*Add first item as Select all location filter*/
                                /*AdminData.locationList = new ArrayList<>();
                                AdminData.locationList.add(getString(R.string.select_all));
                                AdminData.locationList.addAll(defaultData.getLocations());*/
                                AdminData.membershipList = defaultData.getMembershipPackages();
                                AdminData.filterGems = defaultData.getFilterGems();
                                AdminData.filterOptions = defaultData.getFilterOptions();
                                AdminData.inviteCredits = defaultData.getInviteCredits();
                                AdminData.showAds = defaultData.getShowAds();
                                AdminData.showVideoAd = defaultData.getVideoAds();
                                AdminData.welcomeMessage = defaultData.getWelcomeMessage();
                                AdminData.videoAdsDuration = defaultData.getVideoAdsDuration();
                                AdminData.postAuthorizeMessage = defaultData.getPostAuthorizeMessage();
                                AdminData.galleryUpload = defaultData.isGalleryUpload();
                                AdminData.downloadVideo = defaultData.isDownloadVideo();
                                AdminData.uploadSound = defaultData.isUploadSound();
                                AdminData.contactEmail = defaultData.getContactEmail();
                                AdminData.paypalConnectUrl = defaultData.getPaypal_connect_url();
                                AdminData.showMoneyConversion = defaultData.getShowMoneyConversion();
                                AdminData.audioCategory = defaultData.getAudioCategory();
                                AdminData.max_sound_duration = defaultData.getMaxSoundDuration();
                                AdminData.max_video_duration = defaultData.getMaxVideoDuration();

                                AdminData.api_key = defaultData.getApi_key().trim();

//                                AdminData.minimumCashValue = defaultData.getMinimum_cash_value();
                                AdminData.minimum_cash_withdraw_amount = defaultData.getMinimum_cash_withdraw_amount();
                                AdminData.withDrawl = defaultData.getWith_drawl();

                                GetSet.setMax_sound_duration(defaultData.getMaxSoundDuration());
                                GetSet.setMax_video_duration(defaultData.getMaxVideoDuration());

                                if (AdminData.membershipList != null && AdminData.membershipList.size() > 0) {
                                    SharedPref.putString(SharedPref.DEFAULT_SUBS_SKU, AdminData.membershipList.get(0).getSubsTitle());
                                } else {
                                    SharedPref.putString(SharedPref.DEFAULT_SUBS_SKU, Constants.DEFAULT_SUBS_SKU);
                                }

                                //Addon Live Stream
                                if (Constants.ADDON_LIVE_STREAM) {
                                    AdminData.streamDetails = defaultData.getStreamConnectionInfo();
                                    GetSet.setStreamBaseUrl(defaultData.getStreamConnectionInfo().getStreamBaseUrl());
                                    SharedPref.putString(SharedPref.STREAM_BASE_URL, defaultData.getStreamConnectionInfo().getStreamBaseUrl());
                                    SharedPref.putString(SharedPref.STREAM_WEBSOCKET_URL, defaultData.getStreamConnectionInfo().getWebSocketUrl());
                                    SharedPref.putString(SharedPref.STREAM_VOD_URL, defaultData.getStreamConnectionInfo().getStreamVodUrl());
                                    SharedPref.putString(SharedPref.STREAM_API_URL, defaultData.getStreamConnectionInfo().getStreamApiUrl());
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<AppDefaultResponse> call, Throwable t) {
                            call.cancel();
                        }
                    });
                }
            });
        }
    }

    private static void updateAuthToken(ApiInterface apiInterface, Context context) {
        if(SharedPref.getString("refresh_token", GetSet.getRefreshToken())!=null
                &&
                SharedPref.getString(SharedPref.USER_ID, GetSet.getUserId())!=null) {
            TokenAuthendicatior.TokenRequest request = new TokenAuthendicatior.TokenRequest(
                    SharedPref.getString("refresh_token", GetSet.getRefreshToken()),
                    SharedPref.getString(SharedPref.USER_ID, GetSet.getUserId())
            );
            apiInterface.refreshToken(request)
                    .enqueue(new Callback<TokenAuthendicatior.TokenResponse>() {
                        @Override
                        public void onResponse(Call<TokenAuthendicatior.TokenResponse> call, Response<TokenAuthendicatior.TokenResponse> response) {
                            if (response.isSuccessful()) {
                                Log.e(TAG, "onResponse: :::forceUpdate AUthToken " + new Gson().toJson(response.body()));
                                if (response.body() != null) {
                                    GetSet.setAuthToken(response.body().getAccessToken());
                                    SharedPref.putString(SharedPref.AUTH_TOKEN, GetSet.getAuthToken());
                                    SharedPref.putString(SharedPref.TAG_ACCESS_TOKENS, GetSet.getAuthToken());
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<TokenAuthendicatior.TokenResponse> call, Throwable t) {
                            Log.e(TAG, "onFailure: :::::forceUpdate AUthToken ", t);
                        }
                    });
        }
    }

    public static class FileDownloaderTask extends AsyncTask<String, Void, Boolean> {
        private Context context;

        public FileDownloaderTask(Context context) {
            this.context = context;
        }

        @Override
        protected Boolean doInBackground(String... params) {
            String fileUrl = params[0];
            String fileName = params[1];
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
//                Log.e("CommonAPI", "File downloaded successfully");
            } else {
//                Log.e("CommonAPI", "File download failed");
            }
        }


    }


    public static String getStorageDirectory(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContextCompat.getExternalFilesDirs(context, null)[0].getPath();
        } else {
            return Environment.getExternalStorageDirectory().getPath();
        }
    }

    public static class FileDownloaderTaskForAudio extends AsyncTask<String, Void, Boolean> {
        private Context context;

        public FileDownloaderTaskForAudio(Context context) {
            this.context = context;
        }

        @Override
        protected Boolean doInBackground(String... params) {
            String fileUrl = params[0];
            String fileName = params[1];
            String directoryPath = getStorageDirectory(context) + File.separator + "/Chobi/Gift/Audio/";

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
//                Log.e("TAG", "File Audio downloaded successfully");
            } else {
//                Log.e("TAG", "File Audio download failed");
            }
        }


    }

    public static void downloadHtmlFile() {
        File file = new File(Environment.getExternalStorageDirectory() + "/Chobi");
        boolean success = true;
        if (!file.exists()) {
//            Log.e(TAG,"Directory does not exist, create it");
        }
        if (success) {
//            Log.e(TAG,"Directory created");
        } else {
//            Log.e(TAG,"Failed to create Directory");
        }
    }

    public static void reportUser(Context context,String partnerId, String title, ApiCallback apiCallback) {
        if (NetworkReceiver.isConnected()) {
            ReportRequest request = new ReportRequest();
            request.setUserId(partnerId);
            request.setReportBy(GetSet.getUserId());
            request.setReport(title);
            ApiInterface apiInterface = ApiClient.INSTANCE.getClient(context).create(ApiInterface.class);
            Call<ReportResponse> call = apiInterface.reportUser(request);
            call.enqueue(new Callback<ReportResponse>() {
                @Override
                public void onResponse(Call<ReportResponse> call, Response<ReportResponse> response) {
                    apiCallback.onResponse(response);
                }

                @Override
                public void onFailure(Call<ReportResponse> call, Throwable t) {
                    call.cancel();
                    apiCallback.onFailure(t);
                }
            });
        }
    }

    public static void reportVideo(Context context,String videoId, String title, boolean report, ApiCallback apiCallback) {
        HashMap<String, String> map = new HashMap<>();
        map.put(Constants.TAG_USER_ID, GetSet.getUserId());
        map.put(Constants.TAG_NAME, videoId);
        if (report) {
            map.put(Constants.TAG_REPORT, title);
        }
        Timber.d("sendReport: %s", new Gson().toJson(map));

        ApiInterface apiInterface = ApiClient.INSTANCE.getClient(context).create(ApiInterface.class);
        Call<Map<String, String>> call = apiInterface.reportStream(map);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                apiCallback.onResponse(response);
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
                apiCallback.onFailure(t);
            }
        });
    }

    public static void getProfile(Context context,String profileId) {
        ProfileRequest request = new ProfileRequest();
        request.setUserId(GetSet.getUserId());
        request.setProfileId(profileId);

        Timber.d("getProfile: %s", new Gson().toJson(request));
        ApiInterface apiInterface = ApiClient.INSTANCE.getClient(context).create(ApiInterface.class);
        Call<ProfileResponse> call = apiInterface.getProfile(request);
        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {

                try {
                    if (response.isSuccessful() && response.body() != null && response.body().getStatus() != null)
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                            Timber.d("getProfile: %s", new Gson().toJson(response.body()));

                            ProfileResponse profile = response.body();
                            GetSet.setUserId(profile.getUserId());
                            /*GetSet.setLoginId(profile.getLoginId());*/
                            GetSet.setName(profile.getName());
                            GetSet.setUser_name_updated_on(profile.getUser_name_updated_on());
                            GetSet.setUserName(profile.getUserName());
                            GetSet.setDob(profile.getDob());
                            GetSet.setAge(String.valueOf(profile.getAge()));
                            GetSet.setGender(profile.getGender());
                            GetSet.setUserImage(profile.getUserImage());
                            GetSet.setIdDocumentFilename(profile.getIdDocumentFilename());
                            GetSet.setIsProfileVerified(profile.isProfileVerified());
                            GetSet.setVerified_user(profile.getVerified_user());
                            GetSet.setLevel(profile.getLevel());
                            GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                            GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                            GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                            GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));
                            GetSet.setLast_gifted_date(profile.getLast_gifted_date());
                            GetSet.setIsPhoneVerified(profile.isPhoneVerified());
                            GetSet.setIsEmailVerified(profile.isEmailVerified());
                            GetSet.setIsPhotoVerified(profile.isPhotoVerified());
                            GetSet.setIsIDVerified(profile.isIDVerified());
                            GetSet.setPhoneNumber(profile.getPhoneNumber());
                            GetSet.setEmail(profile.getAcct_mailid());
                            GetSet.setInstaId(profile.getInsta_id());
                            GetSet.setFacebookId(profile.getFacebook_id());
                            GetSet.setCoinPurchaseCount(profile.getCoin_purchase_count());
                            GetSet.setCrown_url(profile.getIs_crown_url());
                            /*GetSet.setLocation(profile.getLocation());*/
                            GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                            GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                            GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0L);
                            GetSet.setGems(profile.getAvailableGems() != null ? Float.valueOf((profile.getAvailableGems())) : 0F);
                            GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(String.valueOf(profile.getVideosCount())) : 0L);
                            /*GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0L);*/
                            GetSet.setPremiumMember(profile.getPremiumMember());
                            GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                            /*GetSet.setPrivacyAge(profile.getPrivacyAge());*/
                            GetSet.setPrivacyContactMe(String.valueOf(profile.getUserCanMessage()));
                            /*GetSet.setShowNotification(profile.getShowNotification());*/
                            GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                            GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                            GetSet.setGiftEarnings(String.format("%.0f", profile.getGiftEarnings()));
                            GetSet.setAvailableGems(String.valueOf(profile.getAvailableGems()));
                            GetSet.setReferalLink(profile.getReferalLink());
                            GetSet.setCreatedAt(profile.getCreatedAt());
                            GetSet.setBio(profile.getBio());
                            GetSet.setBioLink(profile.getBioLink());
                            GetSet.setSnapchatId(profile.getSnapchatLink());
                            GetSet.setLikes(profile.getLikes());
                            GetSet.setCurrencySymbol(profile.getMoneyCurrencySymbol());

                            GetSet.setAge(String.valueOf(profile.getAge()));
                            GetSet.setPostCommand(profile.getCommentPrivacy());
                            GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                            GetSet.setSendMessage(profile.getMessagePrivacy());

                            GetSet.setDebitedAmountFor24Hour(profile.getDebited_amount_for_24hr());
                            GetSet.setMaximumWithDrawlAmountFor24Hour(profile.getMaximum_withdraw_amount_per_24hr());

                            // Gift to money
                            GetSet.setPaypal_id(profile.getPaypalId());
                            SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());

                            SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                            SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                            SharedPref.putString(SharedPref.NAME, GetSet.getName());
                            SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                            SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                            SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                            SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                            SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                            /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                            SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                            SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                            SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                            SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                            SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                            SharedPref.putLong(SharedPref.VIDEOS_HISTORY, GetSet.getVideosHistory());
                            SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                            SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                            SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                            SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                            SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                            SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                            SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                            SharedPref.putBoolean(SharedPref.INTEREST_NOTIFICATION, GetSet.getInterestNotification());
                            SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings());
                            SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink());
                            SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt());
                            SharedPref.putString(SharedPref.INTEREST_LIST, profile.getInterestList());

                            SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                            SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());


                        }

                } catch (NullPointerException e) {
                    e.printStackTrace();
                }

            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                Log.e(TAG, "getProfile: " + t.getMessage());
                call.cancel();
            }
        });
    }


    public static void getAppDefaultDataForGifts(Context context) {
        ExecutorService mExecutorService = Executors.newSingleThreadExecutor();
        if (NetworkReceiver.isConnected()) {
            mExecutorService.execute(new Runnable() {
                public void run() {
                    ApiInterface apiInterface = ApiClient.INSTANCE.getClient(context).create(ApiInterface.class);
                    Call<AppDefaultResponse> call = apiInterface.getAppDefaultData(Constants.TAG_ANDROID);
                    call.enqueue(new Callback<AppDefaultResponse>() {
                        @Override
                        public void onResponse(Call<AppDefaultResponse> call, Response<AppDefaultResponse> response) {
                            if (response.isSuccessful() && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                AppDefaultResponse defaultData = response.body();
                                Log.e(TAG, "App Defaults:::::::" + new Gson().toJson(response.body()) + "");

                                int giftList = defaultData.getGifts().size();
                                for (int i = 0; i < giftList; i++) {
                                    if (defaultData.getGifts().get(i).getIconType().equals("html")) {

                                        String url = AdminData.mediaURL + defaultData.getGifts().get(i).getGftHtmlIcon();
                                        String file_name = url.substring(url.lastIndexOf('/') + 1);
                                        String path = getStorageDirectory(context) + "/Chobi/Gift/Animated/" + file_name;
                                        File file = new File(path);
                                        if (!file.exists()) {
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);
                                        } else {
//                                            Log.e(TAG,"file already available");
                                        }

                                        String audio_url = AdminData.mediaURL + defaultData.getGifts().get(i).getGft_html_wav();
                                        String audio_file_name = audio_url.substring(audio_url.lastIndexOf('/') + 1);
                                        if (!audio_url.contains("gifts/undefined")) {
                                            String audioPath = getStorageDirectory(context) + "/Chobi/Gift/Audio/" + audio_file_name;
                                            File audioFile = new File(audioPath);
                                            if (audioFile.exists()) {
//                                                Log.e(TAG,"Audio file there");
                                            } else {
                                                FileDownloaderTaskForAudio downloaderTaskForAudio = new FileDownloaderTaskForAudio(context);
                                                downloaderTaskForAudio.execute(audio_url, audio_file_name);
                                            }
                                        }

                                    } else if (defaultData.getGifts().get(i).getIconType().equals("svga")) {
                                        String url = defaultData.getGifts().get(i).getGftSvgaIcon();
                                        String file_name = url.substring(url.lastIndexOf('/') + 1);
                                        FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                        downloaderTask.execute(url, file_name);

                                    } else {
                                        String url = AdminData.mediaURL + defaultData.getGifts().get(i).getGft_mp4_url();
                                        String file_name = url.substring(url.lastIndexOf('/') + 1);
                                        String path = getStorageDirectory(context) + "/Chobi/Gift/Animated/" + file_name;
//                                        Log.e(TAG, "Step 2, getFile , filename : " + file_name + "file path : " + path + "");
                                        File file = new File(path);
                                        if (!file.exists()) {
//                                            Log.e("url and file name : ", url + "," + file_name);
                                            FileDownloaderTask downloaderTask = new FileDownloaderTask(context);
                                            downloaderTask.execute(url, file_name);

                                        } else {
//                                            Log.e(TAG,"file already available");
                                        }
                                    }
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<AppDefaultResponse> call, Throwable t) {
                            call.cancel();
                        }
                    });
                }
            });
        }
    }
}
