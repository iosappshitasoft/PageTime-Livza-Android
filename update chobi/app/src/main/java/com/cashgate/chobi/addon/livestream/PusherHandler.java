package com.cashgate.chobi.addon.livestream;

import android.util.Log;
import android.widget.Toast;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.ExpressManager;
import com.cashgate.chobi.addon.livestream.external.utils.GetSet;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.pusher.client.Pusher;
import com.pusher.client.PusherOptions;
import com.pusher.client.channel.Channel;
import com.pusher.client.channel.ChannelEventListener;
import com.pusher.client.channel.PrivateChannel;
import com.pusher.client.channel.PrivateChannelEventListener;
import com.pusher.client.channel.PusherEvent;
import com.pusher.client.channel.SubscriptionEventListener;
import com.pusher.client.util.HttpChannelAuthorizer;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

public class PusherHandler {
    private static final String PUSHER_KEY = "4d5e6805106e0febc3b4";
    private static final String BASE_URL = "http://dev.chobi.live:8083/";
    private final PusherService pusherService;
    private Pusher pusher;
    PrivateChannel channel;
    public PusherHandler() {
        HttpChannelAuthorizer channelAuthorizer = new HttpChannelAuthorizer("http://dev.chobi.live:8083/auth");
        Log.e("Pusher authorization:", channelAuthorizer.toString());
        PusherOptions options = new PusherOptions().setCluster("mt1").setChannelAuthorizer(channelAuthorizer);
        pusher = new Pusher(PUSHER_KEY, options);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        pusherService = retrofit.create(PusherService.class);
    }

    public interface PusherService {
        @POST("trigger")
        Call<HashMap<String, String>> triggerEvent(@Body JsonObject eventData);
    }


    public void triggerEvent() {
       JsonObject eventData = new JsonObject();
        eventData.addProperty("socket_id", pusher.getConnection().getSocketId());
        Log.e("pusher socket id : ",pusher.getConnection().getSocketId() +"test" );
        Call<HashMap<String, String>> call = pusherService.triggerEvent(eventData);
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                Log.e("Pusher success",new Gson().toJson(response.body()));
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                Log.e("Pusher onFailure",t.getMessage());
            }
        });
    }


    public void connect() {
        pusher.connect();
        Log.e("PusherHandler:" ,"connected");
    }

    public void disconnect() {
        pusher.disconnect();
    }

    public void subscribe(String channelName, final PusherEventListener eventListener) {
         channel = pusher.subscribePrivate(channelName, new PrivateChannelEventListener() {
                    @Override
                    public void onEvent(PusherEvent event) {
                        Log.e("pusher Handler subscribe: ","onevent :" + new Gson().toJson(event.toJson()));
                        eventListener.onEvent(new Gson().toJson(event.toJson()));
                    }

                    @Override
                    public void onError(String message, Exception e) {
                        PrivateChannelEventListener.super.onError(message, e);
                        Log.e("pusher error: ",message + e.getMessage());
                    }

                    @Override
                    public void onSubscriptionSucceeded(String channelName) {
                        Log.e("pusher subscribe: ","subcribed");
                         triggerEvent();
                        //  channel.trigger("client-event","My name is sivashankari");
                    }

                    @Override
                    public void onAuthenticationFailure(String message, Exception e) {
                        System.out.println(
                                String.format("Authentication failure due to [%s], exception was [%s]", message, e)
                        );
                    }

                    // Other ChannelEventListener methods
                }, new String[]{});

        channel.bind("client-event", new PrivateChannelEventListener() {
            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("pusher onSubscriptionSucceeded: ",channelName);

            }

            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("pusher onAuthenticationFailure: ",message);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e("pusher Handler myevent:" , new Gson().toJson(event.toJson()) + "test");
                eventListener.onEvent(new Gson().toJson(event.toJson()));
            }

        });
    }

    public void triggerEvent(String channelName, String eventName, JSONObject eventData) {
     //   pusher.trigger(channelName, eventName, eventData.toString());
    }

    public interface PusherEventListener {
        void onEvent(String eventData);
    }
}