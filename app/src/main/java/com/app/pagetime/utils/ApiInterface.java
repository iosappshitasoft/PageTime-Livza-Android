package com.app.pagetime.utils;

import com.app.pagetime.model.AddDeviceRequest;
import com.app.pagetime.model.AdminMessageResponse;
import com.app.pagetime.model.AppDefaultResponse;
import com.app.pagetime.model.CohostListRequest;
import com.app.pagetime.model.CohostListResponse;
import com.app.pagetime.model.CommonResponse;
import com.app.pagetime.model.ConvertGiftRequest;
import com.app.pagetime.model.ConvertGiftResponse;
import com.app.pagetime.model.CountryResponse;
import com.app.pagetime.model.ExploreStreamResponse;
import com.app.pagetime.model.FollowRequest;
import com.app.pagetime.model.FollowResponse;
import com.app.pagetime.model.FollowersResponse;
import com.app.pagetime.model.GemsPurchaseRequest;
import com.app.pagetime.model.GemsPurchaseResponse;
import com.app.pagetime.model.GemsStoreResponse;
import com.app.pagetime.model.HashTagRequest;
import com.app.pagetime.model.HashTagResponse;
import com.app.pagetime.model.HelpResponse;
import com.app.pagetime.model.LiveStreamRequest;
import com.app.pagetime.model.LiveStreamResponse;
import com.app.pagetime.model.MutualListResponse;
import com.app.pagetime.model.ProfileRequest;
import com.app.pagetime.model.ProfileResponse;
import com.app.pagetime.model.RecentHistoryResponse;
import com.app.pagetime.model.ReferFriendResponse;
import com.app.pagetime.model.RemoveAllCohostRequestsRequest;
import com.app.pagetime.model.RemoveCohostRequest;
import com.app.pagetime.model.RenewalRequest;
import com.app.pagetime.model.ReportRequest;
import com.app.pagetime.model.ReportResponse;
import com.app.pagetime.model.SearchUserResponse;
import com.app.pagetime.model.SignInRequest;
import com.app.pagetime.model.SignInResponse;
import com.app.pagetime.model.StartStreamResponse;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.model.SubscriptionRequest;
import com.app.pagetime.model.SubscriptionResponse;
import com.app.pagetime.model.TermsResponse;
import com.app.pagetime.model.TrendingStreamResponse;
import com.app.pagetime.model.UpdateStreamRequest;
import com.app.pagetime.model.UserList;
import com.app.pagetime.pagetime.ZegoLivestream.model.StreamEndSummaryResponse;

import java.util.HashMap;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiInterface {


    @Multipart
    @POST("accounts/upmychat")
    Call<Map<String, String>> uploadAudio(@Part MultipartBody.Part image,
                                          @Part("user_id") RequestBody user_id,
                                          @Part("type") RequestBody type,
                                          @Part("extension") RequestBody extension);

    @POST("giftconversions/gifttomoneyconversion")
    Call<ConvertGiftResponse> convertToMoney(@Body ConvertGiftRequest request);

    @GET("activities/appdefaults/{platform}")
    Call<AppDefaultResponse> getAppDefaultData(@Path("platform") String platform);

    @POST("accounts/signin")
    Call<SignInResponse> callSignIn(@Body SignInRequest request);

    @POST("accounts/signup")
    Call<SignInResponse> callSignUp(@Body SignInRequest request);

    @Multipart
    @POST("accounts/uploadprofile")
    Call<Map<String, String>> uploadProfileImage(@Part MultipartBody.Part image, @Part("user_id") RequestBody user_id);

    @Multipart
    @POST("accounts/upmychat")
    Call<Map<String, String>> uploadChatImage(@Part MultipartBody.Part image, @Part("user_id") RequestBody user_id);

    @POST("devices/register")
    Call<Map<String, String>> pushSignIn(@Body AddDeviceRequest request);

    @DELETE("devices/unregister/{device_id}")
    Call<HashMap<String, String>> pushSignOut(@Path("device_id") String deviceId);

    @POST("accounts/profile")
    Call<ProfileResponse> getProfile(@Body ProfileRequest request);

    @GET("accounts/deleteaccount/{user_id}")
    Call<HashMap<String, String>> deleteAccount(@Path("user_id") String userId);

    @GET("activities/followerslist/{user_id}/{offset}/{limit}")
    Call<FollowersResponse> getFollowers(@Path("user_id") String userId, @Path("offset") int offset, @Path("limit") int limit);

    @GET("activities/followingslist/{user_id}/{offset}/{limit}")
    Call<FollowersResponse> getFollowings(@Path("user_id") String userId, @Path("offset") int offset, @Path("limit") int limit);

    @POST("activities/follow")
    Call<FollowResponse> followUser(@Body FollowRequest followRequest);

    @POST("activities/mutualfollowers")
    Call<MutualListResponse> getMutualList(@Body LiveStreamRequest request);

    @GET("activities/blockeduserslist/{user_id}/{offset}/{limit}")
    Call<SearchUserResponse> getBlockedList(@Path("user_id") String userId, @Path("offset") int offset, @Path("limit") int limit);

    @FormUrlEncoded
    @POST("activities/blockuser")
    Call<HashMap<String, String>> blockUser(@FieldMap HashMap<String, String> requestMap);

    @FormUrlEncoded
    @POST("activities/unlockinterest")
    Call<HashMap<String, String>> unlockUser(@FieldMap HashMap<String, String> requestMap);

    @FormUrlEncoded
    @POST("accounts/searchuser")
    Call<SearchUserResponse> searchByUserName(@FieldMap HashMap<String, String> requestMap);

    @GET("helps/loginterms")
    Call<TermsResponse> getTerms();

    @GET("helps/allterms")
    Call<HelpResponse> getHelps();

    @GET("accounts/isActive/{user_id}")
    Call<HashMap<String, String>> isActive(@Path("user_id") String userId);

    @GET("chats/recentvideochats/{user_id}/{offset}/{limit}")
    Call<RecentHistoryResponse> getRecentHistory(@Path("user_id") String userId, @Path("offset") int offset, @Path("limit") int limit);

    @POST("activities/reportuser")
    Call<ReportResponse> reportUser(@Body ReportRequest request);

    @Multipart
    @POST("activities/uploadreport")
    Call<CommonResponse> reportScreenUpload(@Part MultipartBody.Part image, @Part("report_id") RequestBody reportId);

    @Multipart
    @POST("accounts/upmyvideo")
    Call<CommonResponse> chatScreenUpload(@Part MultipartBody.Part image, @Part("user_id") RequestBody userId, @Part("partner_id") RequestBody partnerId);

    @GET("activities/gemstore/{user_id}/{platform}/{offset}/{limit}")
    Call<GemsStoreResponse> getGemsList(@Path("user_id") String userId, @Path("platform") String platform, @Path("offset") int offset, @Path("limit") int limit);

    @POST("payments/subscription")
    Call<SubscriptionResponse> paySubscription(@Body SubscriptionRequest request);

    @POST("payments/purchasegems")
    Call<GemsPurchaseResponse> buyGems(@Body GemsPurchaseRequest request);

    @POST("activities/gifttogems")
    Call<ConvertGiftResponse> convertGifts(@Body ConvertGiftRequest request);

    @GET("accounts/invitecredits/{referal_code}")
    Call<ReferFriendResponse> updateReferal(@Path("referal_code") String referalCode);

    @GET("accounts/rewardvideo/{user_id}")
    Call<Map<String, String>> updateVideoGems(@Path("user_id") String userId);

    @GET("activities/adminmessages/{user_id}/{platform}/{update_from}/{timestamp}")
    Call<AdminMessageResponse> getAdminMessages(@Path("user_id") String userId, @Path("platform") String platform, @Path("update_from") String updateFrom, @Path("timestamp") long currentTimeMillis);

    @GET("chats/clearvideochats/{user_id}")
    Call<HashMap<String, String>> clearRecentHistory(@Path("user_id") String userId);

    @GET("accounts/chargecalls/{user_id}")
    Call<HashMap<String, String>> chargeCalls(@Path("user_id") String userId);

    @POST("payments/renewalsubscription")
    Call<HashMap<String, String>> verifyPayment(@Body RenewalRequest renewalRequest);

    @POST("livestreams")
    Call<LiveStreamResponse> getCurrentStreams(@Body LiveStreamRequest request);

    @GET("activities/watchhistory/{user_id}/{offset}/{limit}")
    Call<LiveStreamResponse> getRecentWatched(@Path("user_id") String userId, @Path("limit") String limit, @Path("offset") String offset);

    @POST("accounts/showall")
    Call<UserList> getUsers(@Body LiveStreamRequest request);

    @FormUrlEncoded
    @POST("livestreams/streamdetails")
    Call<StreamDetails> getStreamDetails(@Field(Constants.TAG_USER_ID) String userId, @Field(Constants.TAG_NAME) String streamName);

    /** Guest / co-host list for multistream (current guests + pending requests). */
    @POST("livestreams/cohostlist")
    Call<CohostListResponse> getCohostList(@Body CohostListRequest request);

    /** Remove an accepted cohost from multi-live. */
    @POST("livestreams/removecohost")
    Call<CommonResponse> removeCohost(@Body RemoveCohostRequest request);

    /** Clear all pending cohost join requests. */
    @POST("livestreams/removeallcohostrequests")
    Call<CommonResponse> removeAllCohostRequests(@Body RemoveAllCohostRequestsRequest request);

    @GET("livestreams/createstream/{publisher_id}")
    Call<HashMap<String, String>> getStreamName(@Path("publisher_id") String publisherId);

    @FormUrlEncoded
    @POST("livestreams/startstream")
    Call<StartStreamResponse> startStream(@FieldMap Map<String, String> params);

    @POST("livestreams/publishersinglelivelist")
    Call<com.app.pagetime.model.StreamersListResponse> getPublisherSingleLiveList(@Body com.app.pagetime.model.PublisherSingleLiveRequest request);

    @POST("sendMsg")
    Call<CommonResponse> sendPusherMsg(@Body Map<String, Object> body);

    @POST("declinematch")
    Call<CommonResponse> declinematchPusher(@Body Map<String, Object> body);

    @POST("livestreams/updatestreamdynamic")
    Call<CommonResponse> updateStreamDynamic(@Body Map<String, Object> body);

    @FormUrlEncoded
    @POST("livestreams/initiatebattle")
    Call<com.app.pagetime.model.InitiateBattleResponse> initiateBattle(@FieldMap Map<String, String> params);

    @POST("livestreams/sendTwoxgem")
    Call<CommonResponse> sendTwoxgem(@Body Map<String, Object> body);

    @POST("livestreams/sendThreexgem")
    Call<CommonResponse> sendThreexgem(@Body Map<String, Object> body);

    @POST("livestreams/sendBlastlike")
    Call<CommonResponse> sendBlastlike(@Body Map<String, Object> body);

    @POST("livestreams/streamleft")
    Call<CommonResponse> streamleft(@Body Map<String, Object> body);

    /**
     * Multi-live: mark stream as multiple / register cohost.
     * Body: stream_id, type=multiple, user_id, user_name, user_type.
     */
    @POST("livestreams/updatestream")
    Call<CommonResponse> updateStream(@Body UpdateStreamRequest request);

    @FormUrlEncoded
    @POST("livestreams/stopstream")
    Call<Map<String, String>> stopStream(@FieldMap Map<String, String> params);

    /** Same endpoint as {@link #stopStream}; named to match Chobi {@code stopStreamNew}. */
    @FormUrlEncoded
    @POST("livestreams/stopstream")
    Call<Map<String, String>> stopStreamNew(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("livestreams/streamendsummary")
    Call<StreamEndSummaryResponse> getStreamEndSummary(@FieldMap Map<String, String> params);

    @Multipart
    @POST("livestreams/uploadstream")
    Call<Map<String, String>> uploadStreamImage(@Part MultipartBody.Part image, @Part("publisher_id") RequestBody publisherId, @Part("name") RequestBody streamName);

    @FormUrlEncoded
    @POST("livestreams/reportstream")
    Call<Map<String, String>> reportStream(@FieldMap Map<String, String> params);

    @DELETE("livestreams/deletestream/{user_id}/{name}")
    Call<Map<String, String>> deleteVideo(@Path(Constants.TAG_USER_ID) String userId, @Path(Constants.TAG_NAME) String streamName);

    @FormUrlEncoded
    @POST("activities/updatewatchcount")
    Call<HashMap<String, String>> updateWatchCount(@FieldMap Map<String, String> params);

    @DELETE("activities/clearwatchhistory/{user_id}")
    Call<Map<String, String>> clearWatched(@Path(Constants.TAG_USER_ID) String userId);

    @POST("activities/hashtags")
    Call<HashTagResponse> getHashTags(@Body HashTagRequest request);

    @POST("activities/explorestreams")
    Call<ExploreStreamResponse> exploreStreams(@Body HashTagRequest request);

    @GET("activities/popularcountries/{popularType}")
    Call<CountryResponse> getPopularCountries(@Path("popularType") String popularType);

    @GET("activities/trendinghashtags")
    Call<TrendingStreamResponse> getTrendingHashTags();

    @FormUrlEncoded
    @POST("livestreams/sharestream")
    Call<Map<String, String>> shareStreams(@FieldMap Map<String, String> request);

}
