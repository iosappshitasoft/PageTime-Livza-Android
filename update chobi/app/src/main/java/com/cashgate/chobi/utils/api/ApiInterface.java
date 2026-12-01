package com.cashgate.chobi.utils.api;

import com.cashgate.chobi.Zego.TokenResponse;
import com.cashgate.chobi.Zego.game.GameResponse;
import com.cashgate.chobi.chobi.profile.LevelsModel;
import com.cashgate.chobi.model.ExchangeRequest;
import com.cashgate.chobi.model.ExchangeResponse;
import com.cashgate.chobi.model.GeneralResponse;
import com.cashgate.chobi.model.GetFilterResponse;
import com.cashgate.chobi.model.GetcodeResponse;
import com.cashgate.chobi.model.Request.DiscoverSoundRequest;
import com.cashgate.chobi.model.Request.GetVideosRequest;
import com.cashgate.chobi.model.Request.HomeRequest;
import com.cashgate.chobi.model.Request.InterestRequest;
import com.cashgate.chobi.model.coin_exchange.CoinExchange;
import com.cashgate.chobi.model.payfort.PayFortCreateSDKToken;
import com.cashgate.chobi.model.purchase_history.PurchaseHistory;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.model.AddDeviceRequest;
import com.cashgate.chobi.model.AdminMessageResponse;
import com.cashgate.chobi.model.ItemListingResponse;
import com.cashgate.chobi.model.AppDefaultResponse;
import com.cashgate.chobi.model.CommonResponse;
import com.cashgate.chobi.model.ConvertGiftRequest;
import com.cashgate.chobi.model.ConvertGiftResponse;
import com.cashgate.chobi.model.CountryResponse;
import com.cashgate.chobi.model.DiscoverSoundResponse;
import com.cashgate.chobi.model.ExploreStreamResponse;
import com.cashgate.chobi.model.FavSoundResponse;
import com.cashgate.chobi.model.FavVideoResponse;
import com.cashgate.chobi.model.FollowRequest;
import com.cashgate.chobi.model.FollowersResponse;
import com.cashgate.chobi.model.GemsPurchaseRequest;
import com.cashgate.chobi.model.GemsPurchaseResponse;
import com.cashgate.chobi.model.GemsStoreResponse;
import com.cashgate.chobi.model.GetVideosResponse;
import com.cashgate.chobi.model.HashTagRequest;
import com.cashgate.chobi.model.HashTagResponse;
import com.cashgate.chobi.model.HelpResponse;
import com.cashgate.chobi.model.HomeResponse;
import com.cashgate.chobi.model.InterestResponse;
import com.cashgate.chobi.model.LiveStreamRequest;
import com.cashgate.chobi.model.LiveStreamResponse;
import com.cashgate.chobi.model.MusicListResponse;
import com.cashgate.chobi.model.MutualListResponse;
import com.cashgate.chobi.model.NotificationResponse;
import com.cashgate.chobi.model.PostHashTagRes;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.RecentHistoryResponse;
import com.cashgate.chobi.model.ReferFriendResponse;
import com.cashgate.chobi.model.RenewalRequest;
import com.cashgate.chobi.model.ReportRequest;
import com.cashgate.chobi.model.ReportResponse;
import com.cashgate.chobi.model.SearchHashTagRes;
import com.cashgate.chobi.model.SearchPageResponse;
import com.cashgate.chobi.model.SearchSoundRes;
import com.cashgate.chobi.model.SearchUserResponse;
import com.cashgate.chobi.model.SignInRequest;
import com.cashgate.chobi.model.SignInResponse;
import com.cashgate.chobi.model.SingleVideoResponse;
import com.cashgate.chobi.model.StartStreamResponse;
import com.cashgate.chobi.model.StreamDetails;
import com.cashgate.chobi.model.SubscriptionRequest;
import com.cashgate.chobi.model.SubscriptionResponse;
import com.cashgate.chobi.model.TermsResponse;
import com.cashgate.chobi.model.TrendingStreamResponse;
import com.cashgate.chobi.model.UserList;
import com.cashgate.chobi.model.VideoCommentResponse;
import com.cashgate.chobi.model.VideoListResponse;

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
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
import retrofit2.http.Path;

public interface ApiInterface {

        @GET("livestreams/streamtoken/{user_id}")
        Call<TokenResponse> getStreamToken(@Path("user_id") String userId);

        @GET("activities/appdefaults/{platform}")
        Call<AppDefaultResponse> getAppDefaultData(@Path("platform") String platform);

        @POST("giftconversions/gifttomoneyconversion")
        Call<ConvertGiftResponse> convertToMoney(@Body ConvertGiftRequest request);

        @POST("accounts/signin")
        Call<SignInResponse> callSignIn(@Body SignInRequest request);

        @FormUrlEncoded
        @POST("accounts/paypal_verify")
        Call<CommonResponse> payPalVerification(@Field("user_id") String user_id, @Field("email") String email);

        @FormUrlEncoded
        @POST("accounts/coinexchange")
        Call<CoinExchange> coinExchange(@Field("user_id") String user_id, @Field("type") String type,
                        @Field("coins") String coins, @Field("amount") String amount,
                        @Field("earnings_type") String filter_type);

        @POST("accounts/signup")
        Call<SignInResponse> callSignUp(@Body SignInRequest request);

        @Multipart
        @POST("accounts/uploadprofile")
        Call<Map<String, String>> uploadProfileImage(@Part MultipartBody.Part image,
                        @Part("user_id") RequestBody user_id);

        @Multipart
        @POST("accounts/uploadidentity")
        Call<Map<String, String>> uploadIdentity(@Part MultipartBody.Part image, @Part("user_id") RequestBody user_id);

        @Multipart
        @POST("accounts/upmychat")
        Call<Map<String, String>> uploadChatImage(@Part MultipartBody.Part image, @Part("user_id") RequestBody user_id);

        @Multipart
        @POST("accounts/upmychat")
        Call<Map<String, String>> uploadAudio(@Part MultipartBody.Part image, @Part("user_id") RequestBody user_id);

        @POST("devices/register")
        Call<Map<String, String>> pushSignIn(@Body AddDeviceRequest request);

        @DELETE("devices/unregister/{device_id}/{refresh_token}")
        Call<HashMap<String, String>> pushSignOut(@Path("device_id") String deviceId,
                        @Path("refresh_token") String refresh_token);

        @GET("accounts/deleteaccount/{user_id}")
        Call<HashMap<String, String>> delete_account(@Path("user_id") String userId);

        @POST("accounts/profile")
        Call<ProfileResponse> getProfile(@Body ProfileRequest request);

        @GET("activities/followerslist/{user_id}/{offset}/{limit}")
        Call<FollowersResponse> getFollowers(@Path("user_id") String userId, @Path("offset") int offset,
                        @Path("limit") int limit);

        @GET("activities/followingslist/{user_id}/{offset}/{limit}")
        Call<FollowersResponse> getFollowings(@Path("user_id") String userId, @Path("offset") int offset,
                        @Path("limit") int limit);

        @POST("activities/follow")
        Call<Map<String, String>> followUser(@Body FollowRequest followRequest);

        @POST("activities/mutualfollowers")
        Call<MutualListResponse> getMutualList(@Body LiveStreamRequest request);

        /*
         * @GET("activities/blockeduserslist/{user_id}/{offset}/{limit}")
         * Call<SearchUserResponse> getBlockedList(@Path("user_id") String
         * userId, @Path("offset") int offset, @Path("limit") int limit);
         */

        @GET("activities/blockeduserslist/{user_id}/")
        Call<SearchUserResponse> getBlockedList(@Path("user_id") String userId/*
                                                                               * , @Path("offset") int
                                                                               * offset, @Path("limit") int limit
                                                                               */);

        @FormUrlEncoded
        @POST("activities/blockuser")
        Call<HashMap<String, String>> blockUser(@FieldMap HashMap<String, String> requestMap);

        @FormUrlEncoded
        @POST("activities/updatewatchvideo")
        Call<HashMap<String, String>> updateWatchVideo(@FieldMap HashMap<String, String> requestMap);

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
        Call<RecentHistoryResponse> getRecentHistory(@Path("user_id") String userId, @Path("offset") int offset,
                        @Path("limit") int limit);

        @POST("activities/reportuser")
        Call<ReportResponse> reportUser(@Body ReportRequest request);

        @Multipart
        @POST("activities/uploadreport")
        Call<CommonResponse> reportScreenUpload(@Part MultipartBody.Part image,
                        @Part("report_id") RequestBody reportId);

        @Multipart
        @POST("accounts/upmyvideo")
        Call<CommonResponse> chatScreenUpload(@Part MultipartBody.Part image, @Part("user_id") RequestBody userId,
                        @Part("partner_id") RequestBody partnerId);

        @GET("activities/gemstore/{user_id}/{platform}/{offset}/{limit}")
        Call<GemsStoreResponse> getGemsList(@Path("user_id") String userId, @Path("platform") String platform,
                        @Path("offset") int offset, @Path("limit") int limit);

        @POST("payments/subscription")
        Call<SubscriptionResponse> paySubscription(@Body SubscriptionRequest request);

        // PayFort APis
        @FormUrlEncoded
        @POST("payments/transaction_history")
        Call<PurchaseHistory> getPurchaseHistory(@Field("user_id") String user_id,
                        @Field("filter_type") String filter_type,
                        @Field("time_zone") String time_zone);

        @FormUrlEncoded
        @POST("accounts/verify_request")
        Call<GeneralResponse> verifyUserRequest(@Field("user_id") String user_id,
                        @Field("verify_type") String verify_type);

        @FormUrlEncoded
        @POST("payments/create_sdktoken")
        Call<PayFortCreateSDKToken> createPayFortSDKToken(@Field("device_id") String device_id,
                        @Field("user_id") String user_id);

        @POST("payments/purchasegems")
        Call<GemsPurchaseResponse> buyGems(@Body GemsPurchaseRequest request);

        @POST("payments/androidverifyReceipt")
        Call<GemsPurchaseResponse> androidverifyReceipt(@Body GemsPurchaseRequest request);

        @POST("activities/gifttogems")
        Call<ConvertGiftResponse> convertGifts(@Body ConvertGiftRequest request);

        @POST("/api/accounts/converttogems")
        Call<ExchangeResponse> convertGems(@Body ExchangeRequest request);

        @GET("accounts/invitecredits/{referal_code}")
        Call<ReferFriendResponse> updateReferal(@Path("referal_code") String referalCode);

        @GET("accounts/rewardvideo/{user_id}")
        Call<Map<String, String>> updateVideoGems(@Path("user_id") String userId);

        @GET("activities/adminmessages/{user_id}/{platform}/{update_from}/{timestamp}")
        Call<AdminMessageResponse> getAdminMessages(@Path("user_id") String userId, @Path("platform") String platform,
                        @Path("update_from") String updateFrom, @Path("timestamp") long currentTimeMillis);

        @GET("chats/clearvideochats/{user_id}")
        Call<HashMap<String, String>> clearRecentHistory(@Path("user_id") String userId);

        @GET("accounts/chargecalls/{user_id}")
        Call<HashMap<String, String>> chargeCalls(@Path("user_id") String userId);

        @POST("payments/renewalsubscription")
        Call<HashMap<String, String>> verifyPayment(@Body RenewalRequest renewalRequest);

        @POST("livestreams")
        Call<LiveStreamResponse> getCurrentStreams(@Body LiveStreamRequest request);

        @GET("activities/watchhistory/{user_id}/{offset}/{limit}")
        Call<LiveStreamResponse> getRecentWatched(@Path("user_id") String userId, @Path("limit") String limit,
                        @Path("offset") String offset);

        @FormUrlEncoded
        @POST("accounts/showall")
        Call<UserList> getUsers(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("livestreams/streamdetails")
        Call<StreamDetails> getStreamDetails(@Field(Constants.TAG_USER_ID) String userId,
                        @Field(Constants.TAG_NAME) String streamName);

        @GET("livestreams/createstream/{publisher_id}")
        Call<HashMap<String, String>> getStreamName(@Path("publisher_id") String publisherId);

        @FormUrlEncoded
        @POST("livestreams/startstream")
        Call<StartStreamResponse> startStream(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("livestreams/stopstream")
        Call<Map<String, String>> stopStream(@FieldMap Map<String, String> params);

        @Multipart
        @POST("livestreams/uploadstream")
        Call<Map<String, String>> uploadStreamImage(@Part MultipartBody.Part image,
                        @Part("publisher_id") RequestBody publisherId,
                        @Part("name") RequestBody streamName);

        @Multipart
        @POST("activities/albumimage")
        Call<Map<String, String>> uploadAlbumImage(@Part MultipartBody.Part image,
                        @Part("user_id") RequestBody userId,
                        @Part("sound_id") RequestBody soundId);

        @Multipart
        @POST("activities/uploadsound")
        Call<Map<String, String>> uploadAudio(@Part MultipartBody.Part file,
                        @Part("user_id") RequestBody userId,
                        @Part("token") RequestBody token,
                        @Part("title") RequestBody title,
                        @Part("duration") RequestBody duration);

        @Multipart
        @POST("livestreams/uploadstream")
        Call<Map<String, String>> uploadCoverPhoto(@Part MultipartBody.Part file,
                        @Part("video_id") RequestBody videoId);

        @Multipart
        @POST("livestreams/postvideo")
        Call<Map<String, String>> postVideo(@Part MultipartBody.Part file, @PartMap() Map<String, RequestBody> partMap);

        @FormUrlEncoded
        @PATCH("livestreams/updatevideo")
        Call<Map<String, String>> updateVideo(@FieldMap() Map<String, String> requestMap);

        @DELETE("livestreams/deletevideo/{user_id}/{video_id}")
        Call<Map<String, String>> deleteVideoId(@Path(Constants.TAG_USER_ID) String userId,
                        @Path(Constants.TAG_VIDEO_ID) String videoId);

        @FormUrlEncoded
        @POST("livestreams/reportstream")
        Call<Map<String, String>> reportStream(@FieldMap Map<String, String> params);

        @DELETE("livestreams/deletestream/{user_id}/{name}")
        Call<Map<String, String>> deleteStream(@Path(Constants.TAG_USER_ID) String userId,
                        @Path(Constants.TAG_NAME) String streamName);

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

        /* Fundoo */
        @FormUrlEncoded
        @POST("activities/isMutualfollow")
        Call<Map<String, String>> mutualcontact(@FieldMap Map<String, String> request);

        @FormUrlEncoded
        @POST("accounts/messagecheck")
        Call<Map<String, String>> messagecheck(@FieldMap Map<String, String> request);

        @GET("accounts/getInterests")
        Call<InterestResponse> getInterestList();

        @POST("accounts/saveinterest")
        Call<Map<String, String>> saveInterest(@Body InterestRequest interestRequest);

        @POST("livestreams/home")
        Call<HomeResponse> getHomeData(@Body HomeRequest homeRequest);

        @POST("livestreams/home")
        Call<HomeResponse> getFollowingHomeData(@Body HomeRequest homeRequest);

        @FormUrlEncoded
        @POST("livestreams/singlevideo")
        Call<SingleVideoResponse> getSingleVideo(@FieldMap Map<String, String> request);

        @POST("livestreams/getallvideos")
        Call<HomeResponse> getAllVideos(@Body HomeRequest homeRequest);

        @FormUrlEncoded
        @POST("activities/homesearch")
        Call<SearchPageResponse> getSearchList(
                        /* @Header("Authorization") String user_token, */ @FieldMap Map<String, String> request);

        /*
         * @FormUrlEncoded
         * 
         * @POST("activities/homesearch")
         * Observable<SearchPageResponse> getSearchList(@FieldMap Map<String, String>
         * request);
         */

        @FormUrlEncoded
        @POST("activities/search")
        Call<UserList> getSearchUser(@FieldMap Map<String, String> request);

        @FormUrlEncoded
        @POST("activities/search")
        Call<VideoListResponse> getSearchVideo(@FieldMap Map<String, String> request);

        @FormUrlEncoded
        @POST("activities/search")
        Call<SearchSoundRes> getSearchSound(@FieldMap Map<String, String> request);

        @FormUrlEncoded
        @POST("activities/search")
        Call<SearchHashTagRes> getSearchHash(@FieldMap Map<String, String> request);

        @FormUrlEncoded
        @POST("livestreams/heart")
        Call<Map<String, String>> getHeartStatus(@FieldMap Map<String, String> request);

        @FormUrlEncoded
        @POST("activities/addfavorite")
        Call<Map<String, String>> setFav(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("livestreams/sendgift")
        Call<Map<String, String>> sendGift(@FieldMap Map<String, String> params);

        @POST("activities/findsounds")
        Call<DiscoverSoundResponse> getSound(@Body DiscoverSoundRequest soundRequest);

        @POST("livestreams/getvideos")
        Call<VideoListResponse> getvideos(@Body GetVideosRequest getVideoRequest);

        @FormUrlEncoded
        @POST("livestreams/getvideos")
        Call<GetVideosResponse> getRelatedSoundVideos(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("livestreams/getvideos")
        Call<VideoListResponse> getSoundVideos(@FieldMap Map<String, String> params);

        @POST("activities/getfavorites")
        Call<FavVideoResponse> getfavvideos(@Body GetVideosRequest getVideoRequest);

        @POST("activities/getfavorites")
        Call<FavSoundResponse> getfavsounds(@Body GetVideosRequest getVideoRequest);

        @FormUrlEncoded
        @POST("chats/getcomment")
        Call<VideoCommentResponse> getVideoComments(@FieldMap Map<String, String> request);

        @FormUrlEncoded
        @POST("activities/notifications")
        Call<NotificationResponse> getNotifications(@FieldMap Map<String, String> request);

        /*
         * @FormUrlEncoded
         * 
         * @POST("chats/postcomment")
         * Call<VideoCommentResponse> postComments(@FieldMap Map<String, String>
         * request);
         */

        @FormUrlEncoded
        @POST("chats/postcomment")
        Call<Map<String, String>> postComments(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("chats/deletecomment")
        Call<Map<String, String>> deleteComment(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("activities/hashtags")
        Call<PostHashTagRes> getPostHashTags(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("activities/categorysearch")
        Call<UserList> getUsersList(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("activities/categorysearch")
        Call<VideoListResponse> getVideoList(@FieldMap Map<String, String> params);

        @FormUrlEncoded
        @POST("activities/categorysearch")
        Call<MusicListResponse> getMusicList(@FieldMap Map<String, String> params);

        @POST("accounts/getotp")
        Call<SignInResponse> callSignOtp(@Body SignInRequest request);

        @POST("accounts/verifyotp")
        Call<SignInResponse> verifyOtp(@Body SignInRequest request);

        @FormUrlEncoded
        @POST("accounts/my_levels")
        Call<LevelsModel> getLevels(@Field("user_id") String user_id);

        @FormUrlEncoded
        @POST("livestreams/streamdetails")
        Call<com.cashgate.chobi.addon.livestream.external.model.StreamDetails> getStreamDetailsLive(
                        @Field(Constants.TAG_USER_ID) String userId, @Field(Constants.TAG_NAME) String streamName);

        @POST("accounts/refresh-token")
        Call<TokenAuthendicatior.TokenResponse> refreshToken(@Body TokenAuthendicatior.TokenRequest request);

        @GET("sudgame/game_list")
        Call<GameResponse> getGamesList();


        //New games
        @GET("bhaishungame/gamelist")
        Call<GameResponse> newGamesList();

        @FormUrlEncoded
        @POST("bhaishungame/get_code")
        Call<GetcodeResponse> getcodes(@Field("user_id")String user_id);

        @GET("accounts/item_listings/{userId}")
        Call<ItemListingResponse> getItemListings(@Path("userId") String userId);

        @POST("accounts/purchase_item")
        Call<ItemListingResponse.PurchaseItemResponse> purchaseItem(
                        @Body ItemListingResponse.PurchaseItemRequest request);

        @GET("accounts/purchased_items/{userId}")
        Call<ItemListingResponse> getPurchasedItems(@Path("userId") String userId);

        @POST("accounts/select_item")
        Call<ItemListingResponse.SelectItemResponse> selectItem(
                        @Body ItemListingResponse.SelectItemRequest request);

        //Live stream Filters
      //  https://dev.chobi.live/api/activities/getfilters
        @GET("activities/getfilters")
        Call<GetFilterResponse> GetFiltersApi();
}
