package com.cashgate.chobi.Zego.pkbattle.activity;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RadioGroup;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.Model.LeaderBoardUser;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.addon.livestream.external.utils.GetSet;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.databinding.ActivityLeaderBoardBinding;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.model.AppDefaultResponse;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.Util;
import com.bumptech.glide.Glide;
import com.cashgate.chobi.utils.api.ApiClient;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LeaderBoardActivity extends BottomSheetDialogFragment {
    public static final String TAG=LeaderBoardActivity.class.getSimpleName();
    public static LeaderBoardActivity dialog;
    ActivityLeaderBoardBinding bind;
    ApiInterface apiInterface;
    String from,battle_id,stream_id,main_stream_name,loadType="pk", pkLiveType;
    String type="hourly";
    LeaderBoardAdapter adapter;
    private CountDownTimer counter;
    private Locale usLocale;

    String page_type="home";
    Context context;
    onCoHostClicked onCoHostClicked;

    //Sep1 newly added
    public LeaderBoardActivity() {
        // required empty constructor
    }

    public static LeaderBoardActivity getInstance(FragmentManager fragmentManager, String from, String battleId, String stream_id, String main_stream_name, Context context, onCoHostClicked onCoHostClicked, String pkLiveType){
        if (dialog == null){
            dialog = new LeaderBoardActivity(from,battleId,stream_id,main_stream_name,context,onCoHostClicked, pkLiveType);
        } else {
            // Ensure we update callback and parameters when reusing the dialog
            dialog.from = from;
            dialog.battle_id = battleId;
            dialog.stream_id = stream_id;
            dialog.main_stream_name = main_stream_name;
            dialog.context = context;
            dialog.onCoHostClicked = onCoHostClicked;
            dialog.pkLiveType = pkLiveType;
        }
        //Aug4 added for crashing
        // Only show if it's not already added
        if (!dialog.isAdded() && !fragmentManager.isStateSaved()) {
            dialog.show(fragmentManager, TAG);
        }
        //dialog.show(fragmentManager,TAG);
        return dialog;
    }



    public LeaderBoardActivity(String from, String battle_id, String stream_id, String main_stream_name, Context context, onCoHostClicked onCoHostClicked, String pkLiveType) {
        this.from = from;
        this.battle_id = battle_id;
        this.stream_id = stream_id;
        this.main_stream_name = main_stream_name;
        this.context = context;
        this.onCoHostClicked=onCoHostClicked;
        this.pkLiveType=pkLiveType;
    }



    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.SimpleBottomDialog1);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        bind=ActivityLeaderBoardBinding.inflate(getLayoutInflater());
        View view = bind.getRoot();
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        bind.progrssBar.setIndeterminate(true);
        Log.e(TAG, "onCreateView: ::::::::::::"+from);
        LocaleManager.updateResources(requireActivity(),LocaleManager.getLanguageCode(requireActivity()));

        try {
            bind.pageType.getTabAt(0).setText(requireContext().getString(R.string.txt_gifters_ranking));
            bind.pageType.getTabAt(1).setText(requireActivity().getString(R.string.txt_creators_ranking));
        } catch (Exception e) {
            Log.e(TAG, "onCreateView: "+e.getMessage() );
        }



        if(LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
            bind.toolbarTitle.setText("مجلس الزعيم");
            //bind.ptContributors.setText("ترتيب الهدايا");
            //bind.ptLeader.setText("تصنيف المبدعين");
            bind.pageType.getTabAt(0).setText("ترتيب الهدايا");
            bind.pageType.getTabAt(1).setText("تصنيف المبدعين");
            bind.lbHourly.setText("ساعيا");
            bind.lbToday.setText("يوميًا");
            bind.lbWeek.setText("أسبوع");
            bind.lbMonth.setText("شهر");
            bind.leaderBoardRV.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            // changeLanguage("ar"); // Change to Arabic or your desired language
        }

        bind.close.setOnClickListener(v -> {
            cancelDialog();
        });

        /*if (ZEGOLiveStreamingManager.getInstance().getPKInfo()!=null){
            page_type="battle";
        }else */ page_type = "home";

        if (from !=null && from.equals("hour")){
            loadType="mls";
            Log.e(TAG, "onCreateView: ::::::::1" );
            bind.pageType.getTabAt(1).select();
            bind.pageType.removeTabAt(0);
            bind.pageType.selectTab( bind.pageType.getTabAt(0));
            //bind.ptLeader.setChecked(true);
            //bind.ptContributors.setChecked(false);
            //need to call profile api
            //getProfile();
            getTabsfromAdminPanel();
          /* jan31 bind.lbHourly.setChecked(true);
            bind.lbToday.setVisibility(VISIBLE);
            bind.lbWeek.setVisibility(VISIBLE);
            bind.lbMonth.setVisibility(GONE);
            type="hourly";
//            calculateResetTime();
            getLeaderBoard(type,"oncreate");*/

        }else {
            Log.e(TAG, "onCreateView: ::::::::2" );
            loadType="pk";
            type="monthly";
            bind.pageType.getTabAt(0).select();
            bind.pageType.removeTabAt(1);
            bind.pageType.selectTab( bind.pageType.getTabAt(0));
            //bind.ptLeader.setChecked(false);
            //bind.ptContributors.setChecked(true);
            bind.lbHourly.setVisibility(GONE);
//            getContributers("monthly", "home","oncreate");
            getContributers("days", "home","oncreate");
        }
      /*  if (from.equals("mls")){
            if(com.app.chobi.helper.LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
                bind.toolbarTitle.setText("مجلس الزعيم");
            }
            //  bind.toolbarTitle.setText("Leader board");
            getLeaderBoard(type);
        }else{
            if(com.app.chobi.helper.LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
                bind.toolbarTitle.setText("القادة المساهمين");
            }
            // bind.toolbarTitle.setText("Contributor Leaders");
            getContributers(type,page_type);
        }*/



        bind.pageType.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();

                switch (position){
                    case 0 -> {
                        loadType="pk";
                        bind.lbHourly.setVisibility(GONE);
                        bind.lbToday.setVisibility(View.GONE);
                        bind.lbWeek.setVisibility(View.GONE);
                        bind.lbMonth.setVisibility(View.VISIBLE);
                        bind.lbMonth.setChecked(true);
                        type="days";
                        if(LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
                            bind.toolbarTitle.setText("القادة المساهمين");
                        }
                        getContributers(type,page_type,"pgtype");
                        break;
                    }
                    case 1 -> {
                        loadType="mls";
                        bind.lbMonth.setVisibility(View.GONE);
                      /*  bind.lbToday.setVisibility(View.VISIBLE);
                        bind.lbWeek.setVisibility(View.VISIBLE);
                        bind.lbHourly.setVisibility(View.VISIBLE);
                        bind.lbToday.setChecked(true);
                        type="daily";
                        getLeaderBoard(type,"pgtype");*/
                        if(LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
                            bind.toolbarTitle.setText("مجلس الزعيم");
                        }
                        //getProfile();
                        getTabsfromAdminPanel();
                        break;
                    }
                    default -> {
                        break;
                    }
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

//        bind.pageType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(RadioGroup group, int checkedId) {
//                bind.ptLeader.setOnClickListener(v->{
//
//                    loadType="mls";
//                    bind.lbMonth.setVisibility(View.GONE);
//                      /*  bind.lbToday.setVisibility(View.VISIBLE);
//                        bind.lbWeek.setVisibility(View.VISIBLE);
//                        bind.lbHourly.setVisibility(View.VISIBLE);
//                        bind.lbToday.setChecked(true);
//                        type="daily";
//                        getLeaderBoard(type,"pgtype");*/
//                    if(com.cashgate.chobi.helper.LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
//                        bind.toolbarTitle.setText("مجلس الزعيم");
//                    }
//                    //getProfile();
//                    getTabsfromAdminPanel();
//                });
//
//                bind.ptContributors.setOnClickListener(v->{
//                    loadType="pk";
//                    bind.lbHourly.setVisibility(GONE);
//                    bind.lbToday.setVisibility(View.GONE);
//                    bind.lbWeek.setVisibility(View.GONE);
//                    bind.lbMonth.setVisibility(View.VISIBLE);
//                    bind.lbMonth.setChecked(true);
//                    type="days";
//                    if(com.cashgate.chobi.helper.LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
//                        bind.toolbarTitle.setText("القادة المساهمين");
//                    }
//                    getContributers(type,page_type,"pgtype");
//                });
//
//              /*  if (from.equals("mls")){
//
//                    //  bind.toolbarTitle.setText("Leader board");
//
//                }else{
//
//                    // bind.toolbarTitle.setText("Contributor Leaders");
//                    getContributers(type,page_type);
//                }*/
////                bind.lbType.clearCheck();
//            }
//        });

        bind.lbType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if(checkedId == R.id.lb_hourly){
                    type="hourly";
                    if (loadType.equalsIgnoreCase("mls")) {
//                            calculateResetTime();
                    }
                }else if(checkedId == R.id.lb_week){
                    if (counter!=null){
                        counter.cancel();
                    }
//                        if (loadType.equalsIgnoreCase("mls")){
                    bind.resetTimerTV.setText("00:00");
                    bind.resetTimerTV.setVisibility(GONE);
                    bind.nextUpdateText.setVisibility(GONE);
//                }
                    type="weekly";
                }else if(checkedId == R.id.lb_today){
                    if (counter!=null){
                        counter.cancel();
                    }
//                        if (loadType.equalsIgnoreCase("mls")){
                    bind.resetTimerTV.setText("00:00");
                    bind.resetTimerTV.setVisibility(GONE);
                    bind.nextUpdateText.setVisibility(GONE);
//                        }

                    type="daily";
                }else {
                    if (counter!=null){
                        counter.cancel();
                    }
//                        if (loadType.equalsIgnoreCase("mls")){
                    bind.resetTimerTV.setText("00:00");
                    bind.resetTimerTV.setVisibility(GONE);
                    bind.nextUpdateText.setVisibility(GONE);
//                        }

                    type="days";
                }

                if (loadType.equals("mls")){
                    if (LocaleManager.isRTL()) {
                        bind.toolbarTitle.setText("مجلس الزعيم");
                    }
                    //  bind.toolbarTitle.setText("Leader board");
                    getLeaderBoard(type,"lbtype");
                }else{
                    if (LocaleManager.isRTL()) {
                        bind.toolbarTitle.setText("القادة المساهمين");
                    }
                    /*if(com.cashgate.chobi.helper.LocaleManager.getLanguageCode(getActivity()).equalsIgnoreCase("ar")){
                    }*/
                    // bind.toolbarTitle.setText("Contributor Leaders");
                    getContributers(type,page_type,"lbtype");
                }

            }
        });


        bind.back.setOnClickListener(v->
                cancelDialog()
        );

        return view;
    }



    private void getContributers(String type,String page_type,String from) {
        Log.e(TAG, "getContributers: :::::::::from:::"+from );
        showLoading();
        Call<LeaderBoardUser> call = apiInterface.contributorleaderboard(GetSet.getUserId(),type,battle_id,stream_id,main_stream_name,page_type,10);
        call.enqueue(new Callback<LeaderBoardUser>() {
            @Override
            public void onResponse(Call<LeaderBoardUser> call, Response<LeaderBoardUser> response) {
               Log.e(TAG,"getcontributors : " + new Gson().toJson(response.body()));
                if (response.isSuccessful()){
                    if (response.body()!=null){
                        LeaderBoardUser leaderBoardUser=response.body();
                        if (leaderBoardUser.getStatus().equals("true")){

                            bind.lbLay.topLay.setVisibility(View.VISIBLE);
                            bind.leaderBoardRV.setVisibility(VISIBLE);

                            calculateResetTime(leaderBoardUser.getRemaining_next_rounded_time());


                            for (LeaderBoardUser.Result result:leaderBoardUser.getResult()){
                                // Assuming responseJson is the JSON response string you received

                                Gson gson = new Gson();
                                JsonObject jsonResponse = gson.fromJson(new Gson().toJson(result), JsonObject.class);

                                // Check if the "stream" object exists and has values
                                if (jsonResponse.has("stream")) {
                                    JsonObject streamObject = jsonResponse.getAsJsonObject("stream");

                                    // Check if the "stream" object has values
                                    if (streamObject.size() > 0) {
                                        // The "stream" object has values
                                        // You can access its fields using streamObject.get("fieldName").getAsType()
                                        // Access other fields as needed
                                        if (streamObject.get("type").getAsString().equalsIgnoreCase("live")){
                                            result.setIsLive("true");
                                            result.setStream(new Gson().fromJson(streamObject, LeaderBoardUser.Stream.class));
                                        }else{
                                            result.setIsLive("false");
                                        }
                                    } else {
                                        result.setIsLive("false");
                                        // The "stream" object is empty
                                        // Handle the case where the "stream" object exists but has no values
                                    }
                                } else {
                                    result.setIsLive("false");
                                    // The "stream" object is not present in the JSON response
                                    // Handle the case where the "stream" object is missing
                                }
                            }

                            List<LeaderBoardUser.Result> firstThreeList = new ArrayList<>();
                            List<LeaderBoardUser.Result> remainingList = new ArrayList<>();

                            if (leaderBoardUser.getResult().size() > 3) {
                                firstThreeList = leaderBoardUser.getResult().subList(0, 3);
                                remainingList = leaderBoardUser.getResult().subList(3, leaderBoardUser.getResult().size());
                            } else {
                                firstThreeList = leaderBoardUser.getResult();
                                remainingList = new ArrayList<>();
                            }

                            if (getActivity()!=null){
                                try {
                                    if (isAdded()) {
                                        setFirstThreeViews(firstThreeList);
                                        setRemainingList(remainingList);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }}

                        logLeaderBoardResponseSummary("contributorleaderboard", response.body());

                    }
                }

                hideLoading();
            }

            @Override
            public void onFailure(Call<LeaderBoardUser> call, Throwable t) {
                bind.lbLay.topLay.setVisibility(View.GONE);
                hideLoading();
                Log.e(TAG, "onFailure: ::::;::contributorleaderboard::::"+t );
            }
        });
    }

    private void setRemainingList(List<LeaderBoardUser.Result> remainingList) {
        LinearLayoutManager layoutManager=new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL,false);
        bind.leaderBoardRV.setLayoutManager(layoutManager);
        adapter=new LeaderBoardAdapter(getActivity(),remainingList,onCoHostClicked,"", pkLiveType);
        bind.leaderBoardRV.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    private void setFirstThreeViews(List<LeaderBoardUser.Result> firstThreeList) {
        switch(firstThreeList.size()){
            case 3:
                bind.lbLay.top1Lay.setVisibility(View.VISIBLE);
                bind.lbLay.top2Lay.setVisibility(View.VISIBLE);
                bind.lbLay.top3Lay.setVisibility(View.VISIBLE);
                bind.lbLay.top1username.setText(firstThreeList.get(0).getUser_name());
                Glide.with(this)
                        .load(firstThreeList.get(0).getUser_image())
                        .error(R.mipmap.ic_launcher)
                        .into(bind.lbLay.top1IV);
                bind.lbLay.top1count.setText(Util.formatNumberToAbbreviation(Long.parseLong(firstThreeList.get(0).getEarned_point())));
                playGiftAnimation(firstThreeList.get(0).getIs_crown_url(),bind.lbLay.svgaImage);
                bind.lbLay.top2username.setText(firstThreeList.get(1).getUser_name());
                Glide.with(this)
                        .load(firstThreeList.get(1).getUser_image())
                        .error(R.mipmap.ic_launcher)
                        .into(bind.lbLay.top2IV);
                bind.lbLay.top2count.setText(Util.formatNumberToAbbreviation(Long.parseLong(firstThreeList.get(1).getEarned_point())));
                playGiftAnimation(firstThreeList.get(1).getIs_crown_url(),bind.lbLay.top2Svga);
                bind.lbLay.top3username.setText(firstThreeList.get(2).getUser_name());
                Glide.with(this)
                        .load(firstThreeList.get(2).getUser_image())
                        .error(R.mipmap.ic_launcher)
                        .into(bind.lbLay.top3IV);
                playGiftAnimation(firstThreeList.get(2).getIs_crown_url(),bind.lbLay.top3Svga);
                bind.lbLay.top3count.setText(Util.formatNumberToAbbreviation(Long.parseLong(firstThreeList.get(2).getEarned_point())));

                bind.lbLay.top1Lay.setOnClickListener(v->{
                    App.preventMultipleClick(v);
                    if (onCoHostClicked != null) {
                        onCoHostClicked.onLeaderBoardClick(firstThreeList.get(0).getStream(),firstThreeList.get(0).getIsLive().equalsIgnoreCase("true")?"leader":"profile",firstThreeList.get(0).getUser_id());
                    } else {
                        Log.e(TAG, "onCoHostClicked is null on top1Lay click");
                    }
                });
                bind.lbLay.top2Lay.setOnClickListener(v->{
                    try {
                        App.preventMultipleClick(v);
                        onCoHostClicked.onLeaderBoardClick(firstThreeList.get(1).getStream(),firstThreeList.get(1).getIsLive().equalsIgnoreCase("true")?"leader":"profile",firstThreeList.get(1).getUser_id());
                    } catch (Exception e) {
                        Log.e(TAG, "setFirstThreeViews: "+e.getMessage());
                    }
                });
                bind.lbLay.top3Lay.setOnClickListener(v->{
                    App.preventMultipleClick(v);
                    if (onCoHostClicked != null) {
                        onCoHostClicked.onLeaderBoardClick(firstThreeList.get(2).getStream(),firstThreeList.get(2).getIsLive().equalsIgnoreCase("true")?"leader":"profile",firstThreeList.get(2).getUser_id());
                    } else {
                        Log.e(TAG, "onCoHostClicked is null on top3Lay click");
                    }
                });


                if (firstThreeList.get(0).getIsLive().equalsIgnoreCase("true")&&firstThreeList.get(0).getStream().getType().equalsIgnoreCase("live")){
                    bind.lbLay.top1isLive.setVisibility(VISIBLE);
                }else{
                    bind.lbLay.top1isLive.setVisibility(GONE);
                }
                if (firstThreeList.get(1).getIsLive().equalsIgnoreCase("true")&&firstThreeList.get(1).getStream().getType().equalsIgnoreCase("live")){
                    bind.lbLay.top2isLive.setVisibility(VISIBLE);
                }else{
                    bind.lbLay.top2isLive.setVisibility(GONE);
                }
                if (firstThreeList.get(2).getIsLive().equalsIgnoreCase("true")&&firstThreeList.get(2).getStream().getType().equalsIgnoreCase("live")){
                    bind.lbLay.top3isLive.setVisibility(VISIBLE);
                }else{
                    bind.lbLay.top3isLive.setVisibility(GONE);
                }


                break;

            case 2:
                bind.lbLay.top1Lay.setVisibility(View.VISIBLE);
                bind.lbLay.top2Lay.setVisibility(View.VISIBLE);
                bind.lbLay.top3Lay.setVisibility(View.INVISIBLE);

                /*bind.lbLay.firstPlace.setVisibility(View.VISIBLE);
                bind.lbLay.secondPlace.setVisibility(View.VISIBLE);
                bind.lbLay.thirdPlace.setVisibility(View.GONE);*/

                bind.lbLay.top1username.setText(firstThreeList.get(0).getUser_name());
                Glide.with(this)
                        .load(firstThreeList.get(0).getUser_image())
                        .error(R.mipmap.ic_launcher)
                        .into(bind.lbLay.top1IV);
                bind.lbLay.top1count.setText(Util.formatNumberToAbbreviation(Long.parseLong(firstThreeList.get(0).getEarned_point())));

                bind.lbLay.top2username.setText(firstThreeList.get(1).getUser_name());
                Glide.with(this)
                        .load(firstThreeList.get(1).getUser_image())
                        .error(R.mipmap.ic_launcher)
                        .into(bind.lbLay.top2IV);
                playGiftAnimation(firstThreeList.get(1).getIs_crown_url(),bind.lbLay.top2Svga);
                bind.lbLay.top2count.setText(Util.formatNumberToAbbreviation(Long.parseLong(firstThreeList.get(1).getEarned_point())));
                bind.lbLay.top1Lay.setOnClickListener(v->{
                    App.preventMultipleClick(v);
                    onCoHostClicked.onLeaderBoardClick(firstThreeList.get(0).getStream(),firstThreeList.get(0).getIsLive().equalsIgnoreCase("true")?"leader":"profile",firstThreeList.get(0).getUser_id());
                });
                bind.lbLay.top2Lay.setOnClickListener(v->{
                    App.preventMultipleClick(v);
                    onCoHostClicked.onLeaderBoardClick(firstThreeList.get(1).getStream(),firstThreeList.get(1).getIsLive().equalsIgnoreCase("true")?"leader":"profile",firstThreeList.get(1).getUser_id());
                });


                if (firstThreeList.get(0).getIsLive().equalsIgnoreCase("true")&&firstThreeList.get(0).getStream().getType().equalsIgnoreCase("live")){
                    bind.lbLay.top1isLive.setVisibility(VISIBLE);
                }else{
                    bind.lbLay.top1isLive.setVisibility(GONE);
                }
                if (firstThreeList.get(1).getIsLive().equalsIgnoreCase("true")&&firstThreeList.get(1).getStream().getType().equalsIgnoreCase("live")){
                    bind.lbLay.top2isLive.setVisibility(VISIBLE);
                }else{
                    bind.lbLay.top2isLive.setVisibility(GONE);
                }


                break;
            case 1:
                bind.lbLay.top1Lay.setVisibility(View.VISIBLE);
                bind.lbLay.top2Lay.setVisibility(View.INVISIBLE);
                bind.lbLay.top3Lay.setVisibility(View.INVISIBLE);

                /*bind.lbLay.firstPlace.setVisibility(View.VISIBLE);
                bind.lbLay.secondPlace.setVisibility(View.GONE);
                bind.lbLay.thirdPlace.setVisibility(View.GONE);*/
                bind.lbLay.top1username.setText(firstThreeList.get(0).getUser_name());
                Glide.with(this)
                        .load(firstThreeList.get(0).getUser_image())
                        .error(R.mipmap.ic_launcher)
                        .into(bind.lbLay.top1IV);
                playGiftAnimation(firstThreeList.get(0).getIs_crown_url(),bind.lbLay.svgaImage);
                bind.lbLay.top1count.setText(Util.formatNumberToAbbreviation(Long.parseLong(firstThreeList.get(0).getEarned_point())));

                bind.lbLay.top1Lay.setOnClickListener(v->{
                    App.preventMultipleClick(v);
                    onCoHostClicked.onLeaderBoardClick(firstThreeList.get(0).getStream(),firstThreeList.get(0).getIsLive().equalsIgnoreCase("true")?"leader":"profile",firstThreeList.get(0).getUser_id());
                });

                if (firstThreeList.get(0).getIsLive().equalsIgnoreCase("true")&&firstThreeList.get(0).getStream().getType().equalsIgnoreCase("live")){
                    bind.lbLay.top1isLive.setVisibility(VISIBLE);
                }else{
                    bind.lbLay.top1isLive.setVisibility(GONE);
                }
                break;

            default:
                bind.lbLay.top1Lay.setVisibility(View.GONE);
                bind.lbLay.top2Lay.setVisibility(View.GONE);
                bind.lbLay.top3Lay.setVisibility(View.GONE);

                /*bind.lbLay.firstPlace.setVisibility(View.GONE);
                bind.lbLay.secondPlace.setVisibility(View.GONE);
                bind.lbLay.thirdPlace.setVisibility(View.GONE);*/
        }

    }

    private void getLeaderBoard(String type,String from) {
        Log.e(TAG, "getLeaderBoard: ::::::from::::"+from );
        showLoading();
        Log.e(TAG,"userid : " + GetSet.getUserId() + "," +type );
        Call<LeaderBoardUser> call = apiInterface.leaderboard(GetSet.getUserId(),type, TimeZone.getDefault().getID());
        call.enqueue(new Callback<LeaderBoardUser>() {
            @Override
            public void onResponse(Call<LeaderBoardUser> call, Response<LeaderBoardUser> response) {
                logLeaderBoardResponseSummary("getLeaderBoard", response.body());

                if (response.isSuccessful()){
                    if (response.body()!=null){
                        LeaderBoardUser leaderBoardUser=response.body();
                        if (leaderBoardUser.getStatus().equals("true")){
                            bind.lbLay.topLay.setVisibility(View.VISIBLE);
                            bind.leaderBoardRV.setVisibility(VISIBLE);

                            if (/*from.equals("hour")&&*/type.equals("hourly") || type.equals("daily") || type.equals("weekly")){
                                calculateResetTime(leaderBoardUser.getRemaining_next_rounded_time());
                            }

                            if(leaderBoardUser.getResult()==null&&leaderBoardUser.getResult().isEmpty()){
                                bind.lbLay.top1Lay.setVisibility(View.GONE);
                                bind.lbLay.top2Lay.setVisibility(View.GONE);
                                bind.lbLay.top3Lay.setVisibility(View.GONE);

                                /*bind.lbLay.firstPlace.setVisibility(View.GONE);
                                bind.lbLay.secondPlace.setVisibility(View.GONE);
                                bind.lbLay.thirdPlace.setVisibility(View.GONE);*/
                            }else{
                                for (LeaderBoardUser.Result result:leaderBoardUser.getResult()){
                                    // Assuming responseJson is the JSON response string you received

                                    Gson gson = new Gson();
                                    JsonObject jsonResponse = gson.fromJson(new Gson().toJson(result), JsonObject.class);

// Check if the "stream" object exists and has values
                                    if (jsonResponse.has("stream")) {
                                        JsonObject streamObject = jsonResponse.getAsJsonObject("stream");

                                        // Check if the "stream" object has values
                                        if (streamObject.size() > 0) {
                                            // The "stream" object has values
                                            // You can access its fields using streamObject.get("fieldName").getAsType()
                                            // Access other fields as needed
                                            if (streamObject.get("type").getAsString().equalsIgnoreCase("live")){
                                                result.setIsLive("true");
                                                result.setStream(new Gson().fromJson(streamObject, LeaderBoardUser.Stream.class));
                                            }else{
                                                result.setIsLive("false");
                                            }
                                        } else {
                                            result.setIsLive("false");
                                            // The "stream" object is empty
                                            // Handle the case where the "stream" object exists but has no values
                                        }
                                    } else {
                                        result.setIsLive("false");
                                        // The "stream" object is not present in the JSON response
                                        // Handle the case where the "stream" object is missing
                                    }
                                }


                                List<LeaderBoardUser.Result> firstThreeList = new ArrayList<>();
                                List<LeaderBoardUser.Result> remainingList = new ArrayList<>();

                       /*         for (int i = 0; i < leaderBoardUser.getResult().size(); i++) {
                                    if (i < 3) {
                                        firstThreeList.add(leaderBoardUser.getResult().get(i));
                                    } else {
                                        remainingList.add(leaderBoardUser.getResult().get(i));
                                    }
                                }*/
                                if (leaderBoardUser.getResult().size() > 3) {
                                    firstThreeList = leaderBoardUser.getResult().subList(0, 3);
                                    remainingList = leaderBoardUser.getResult().subList(3, leaderBoardUser.getResult().size());
                                } else {
                                    firstThreeList = leaderBoardUser.getResult();
                                    remainingList = new ArrayList<>();
                                }
                                if (getActivity()!=null){
                                    try {
                                        if (isAdded()) {
                                            setFirstThreeViews(firstThreeList);
                                            setRemainingList(remainingList);
//                                        setRemainingList(leaderBoardUser.getResult());
                                        }

                                    } catch (Exception e) {
//                                    throw new RuntimeException(e);
                                        e.printStackTrace();
                                    }
                                }}

                        }


                        logLeaderBoardResponseSummary("getLeaderBoard:onResponse", response.body());

                    }
                }
                hideLoading();
            }

            @Override
            public void onFailure(Call<LeaderBoardUser> call, Throwable t) {
                Log.e(TAG, "onFailure: ::::;::getLedaerBoard::::"+t );
                bind.lbLay.topLay.setVisibility(View.GONE);
                hideLoading();
            }
        });
    }


    private void logLeaderBoardResponseSummary(String source, LeaderBoardUser body) {
        if (body == null) {
            Log.e(TAG, source + " response body is null");
            return;
        }
        int resultCount = body.getResult() != null ? body.getResult().size() : 0;
        Log.e(TAG, source + " status=" + body.getStatus() + ", resultCount=" + resultCount);
    }


    private void cancelDialog(){

        type="hourly";
        bind.lbWeek.setChecked(false);
        bind.lbToday.setChecked(false);
        bind.lbHourly.setChecked(true);
        bind.lbMonth.setChecked(false);
        if (getActivity() != null)
            getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        dismiss();
        dialog=null;
    }

    public void calculateResetTime(String remaining){
        if (counter!=null){
            counter.cancel();
        }

        long milliseconds = Long.parseLong(remaining);
        // Get the current time
      /*  Calendar currentTime = Calendar.getInstance();

        // Get the current hour and minute
        int currentHour = currentTime.get(Calendar.HOUR_OF_DAY);
        int currentMinute = currentTime.get(Calendar.MINUTE);

        // Calculate the remaining time to the next full hour
        int remainingMinutes = 60 - currentMinute;
        int remainingSeconds = 60 - currentTime.get(Calendar.SECOND);

        int remainingHours=remainingMinutes/60;

        // Display the remaining time
        System.out.println("Remaining Hours: " + remainingMinutes/60);
        System.out.println("Remaining Minutes: " + remainingMinutes%60);
        System.out.println("Remaining Seconds: " + remainingSeconds);
        Log.e(TAG, "calculateRemain: ::::::::"+remainingHours+":"+remainingMinutes+":"+remainingSeconds);

startCountDown(remainingHours, remainingMinutes, remainingSeconds);

*/
        int hours = (int) (milliseconds / 3600);
        int minutes = (int) ((milliseconds % 3600) / 60);
        int seconds = (int) (milliseconds % 60);

       // startCountDown(hours,minutes,seconds);
        startCountDown1(hours,minutes,seconds);
    }

    private void startCountDown(int hour, int mints, int secon) {
        bind.resetTimerTV.setVisibility(VISIBLE);
        bind.nextUpdateText.setVisibility(VISIBLE);

        // 1 hour 60mins
        // here (60(1 Hour) * 60)
        // int interval = (int) ((60  60)  1000);

        hour = ((hour * 60) * 60) * 1000;
        mints = (mints * 60) * 1000;
        secon = secon * 1000;

        int interval = hour + mints + secon;
        Log.e(TAG, "start time" + interval + "");

        if (/*from.equals("pkStart") &&*/ counter != null) {
            counter.cancel();
        }

        counter = new CountDownTimer(interval, 1000) {
            public void onTick(long millisUntilFinished) {

                long secondsRemaining = millisUntilFinished / 1000;
                // Log.e(TAG, "remaining : " + secondsRemaining + " ,");

                // Used for formatting digit to be in 2 digits only
                NumberFormat f = new DecimalFormat("00");
                usLocale = new Locale("en", "US");
                f = f.getInstance(usLocale);

                long hour = (millisUntilFinished / 3600000) % 24;
                long min = (millisUntilFinished / 60000) % 60;
                long sec = (millisUntilFinished / 1000) % 60;
                String hours, mins, secs;
                long hour_final = Long.parseLong(f.format(hour));
                if (hour_final > 9) {
                    // nothing
                    hours = hour_final + "";
                } else {
                    hours = "0" + hour_final;
                }

                long hour_mins = Long.parseLong(f.format(min));
                if (hour_mins > 9) {
                    mins = hour_mins + "";
                } else {
                    mins = "0" + hour_mins;
                }

                long hour_secs = Long.parseLong(f.format(sec));
                if (hour_secs > 9) {
                    secs = hour_secs + "";
                } else {
                    secs = "0" + hour_secs;
                }

                bind.resetTimerTV.setText(/*context.getString(R.string.reset_on) +*/ mins + ":" + secs);

            }



            // When the task is over it will print 00:00:00 there
            public void onFinish() {
                type="hourly";
                Log.e("aug19", "countdown reached");
                getLeaderBoard(type,"count");
                bind.resetTimerTV.setText("00:00");
                bind.resetTimerTV.setVisibility(GONE);
                bind.nextUpdateText.setVisibility(GONE);
            }
        }.start();
    }

    private void startCountDown1(int hour, int mints, int secon) {
        bind.resetTimerTV.setVisibility(VISIBLE);
        bind.nextUpdateText.setVisibility(VISIBLE);

        long totalMillis = ((hour * 3600L) + (mints * 60L) + secon) * 1000L;

        if (counter != null) {
            counter.cancel();
        }

        counter = new CountDownTimer(totalMillis, 1000) {
            public void onTick(long millisUntilFinished) {
                long totalSeconds = millisUntilFinished / 1000;

                long days = totalSeconds / (24 * 3600);
                long hours = (totalSeconds % (24 * 3600)) / 3600;
                long minutes = (totalSeconds % 3600) / 60;
                long seconds = totalSeconds % 60;

                String timeFormatted;

                if (days > 0) {
                    timeFormatted = days + "d " + hours + "h " + String.format(Locale.US, "%02d:%02d", minutes, seconds);
                } else if (hours > 0) {
                    timeFormatted = hours + "h " + String.format(Locale.US, "%02d:%02d", minutes, seconds);
                } else {
                    timeFormatted = String.format(Locale.US, "%02d:%02d", minutes, seconds);
                }

                bind.resetTimerTV.setText(timeFormatted);
            }

            public void onFinish() {
                type = "hourly";
                Log.e("aug19", "countdown reached");
                getLeaderBoard(type, "count");
                bind.resetTimerTV.setText("00:00");
                bind.resetTimerTV.setVisibility(GONE);
                bind.nextUpdateText.setVisibility(GONE);
            }
        }.start();
    }



    public void showLoading() {
        bind.progrssBar.setVisibility(View.VISIBLE);
        if (getActivity() != null)
            getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);

    }

    public void hideLoading() {
        bind.progrssBar.setVisibility(View.GONE);
        if (getActivity() != null)
            getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        Glide.with(this).clear(bind.lbLay.top1IV);
        Glide.with(this).clear(bind.lbLay.top2IV);
        Glide.with(this).clear(bind.lbLay.top3IV);
        if (counter!=null){
            counter.cancel();
        }
        dialog=null;
    }

    private void getTabsfromAdminPanel(){
        Call<AppDefaultResponse> call = apiInterface.getAppDefaultData(Constants.TAG_ANDROID);
        call.enqueue(new Callback<AppDefaultResponse>() {
            @Override
            public void onResponse(Call<AppDefaultResponse> call, Response<AppDefaultResponse> response) {
                if (response.isSuccessful() && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                    AppDefaultResponse defaultData = response.body();
                    Log.e(TAG, "App Defaults:::::::" + new Gson().toJson(response.body()) + "");

                    bind.lbMonth.setVisibility(GONE);
                    Log.e(TAG,response.body().getHide_leaderboard_hourly() +"," + defaultData.getHide_leaderboard_hourly()+"tes");

                    if (response.body().getHide_leaderboard_hourly().equals("false") && defaultData.getHide_leaderboard_daily().equals("false") && defaultData.getHide_leaderboard_weekly().equals("false")){
                        bind.lbHourly.setChecked(true);
                        bind.lbHourly.setVisibility(VISIBLE);
                        bind.lbToday.setVisibility(VISIBLE);
                        bind.lbWeek.setVisibility(VISIBLE);
                        bind.lbWeek.setText(R.string._10_days);
                        type="hourly";
                        getLeaderBoard(type,"oncreate1");
                    }else if (defaultData.getHide_leaderboard_hourly().equals("false") && defaultData.getHide_leaderboard_daily().equals("false") && defaultData.getHide_leaderboard_weekly().equals("true")){
                        bind.lbHourly.setChecked(true);
                        bind.lbHourly.setVisibility(VISIBLE);
                        bind.lbToday.setVisibility(VISIBLE);
                        bind.lbWeek.setVisibility(GONE);
                        type="hourly";
                        getLeaderBoard(type,"oncreate2");
                    }else if (defaultData.getHide_leaderboard_hourly().equals("false") && defaultData.getHide_leaderboard_daily().equals("true") && defaultData.getHide_leaderboard_weekly().equals("true")){
                        bind.lbHourly.setChecked(true);
                        bind.lbHourly.setVisibility(VISIBLE);
                        bind.lbToday.setVisibility(GONE);
                        bind.lbWeek.setVisibility(GONE);
                        type="hourly";
                        getLeaderBoard(type,"oncreate3");
                    }else if (defaultData.getHide_leaderboard_hourly().equals("false") && defaultData.getHide_leaderboard_daily().equals("true") && defaultData.getHide_leaderboard_weekly().equals("false")){
                        bind.lbHourly.setChecked(true);
                        bind.lbHourly.setVisibility(VISIBLE);
                        bind.lbToday.setVisibility(GONE);
                        bind.lbWeek.setVisibility(VISIBLE);

                        bind.lbWeek.setText(R.string._10_days);
                        type="hourly";
                        getLeaderBoard(type,"oncreate4");
                    } else if (defaultData.getHide_leaderboard_hourly().equals("true") && defaultData.getHide_leaderboard_daily().equals("false") && defaultData.getHide_leaderboard_weekly().equals("false")){
                        bind.lbToday.setChecked(true);
                        bind.lbHourly.setVisibility(GONE);
                        bind.lbToday.setVisibility(VISIBLE);
                        bind.lbWeek.setVisibility(VISIBLE);
                        bind.lbWeek.setText(R.string._10_days);
                        type="dialy";
                        getLeaderBoard(type,"oncreate5");
                    }else if (defaultData.getHide_leaderboard_hourly().equals("true") && defaultData.getHide_leaderboard_daily().equals("false") && defaultData.getHide_leaderboard_weekly().equals("true")){
                        bind.lbToday.setChecked(true);
                        bind.lbHourly.setVisibility(GONE);
                        bind.lbToday.setVisibility(VISIBLE);
                        bind.lbWeek.setVisibility(GONE);
                        type="daily";
                        getLeaderBoard(type,"oncreate6");
                    } else if (defaultData.getHide_leaderboard_hourly().equals("true") && defaultData.getHide_leaderboard_daily().equals("true") && defaultData.getHide_leaderboard_weekly().equals("false")){
                        bind.lbWeek.setChecked(true);
                        bind.lbHourly.setVisibility(GONE);
                        bind.lbToday.setVisibility(GONE);
                        bind.lbWeek.setVisibility(VISIBLE);
                        bind.lbWeek.setText(R.string._10_days);
                        type="weekly";
                        getLeaderBoard(type,"oncreate7");
                    }else if (defaultData.getHide_leaderboard_hourly().equals("true") && defaultData.getHide_leaderboard_daily().equals("true") && defaultData.getHide_leaderboard_weekly().equals("true")){
                        //all values are true
                        bind.lbHourly.setVisibility(GONE);
                        bind.lbToday.setVisibility(GONE);
                        bind.lbWeek.setVisibility(GONE);

                        bind.progrssBar.setVisibility(View.GONE);

                        bind.lbLay.topLay.setVisibility(GONE);
                        bind.leaderBoardRV.setVisibility(GONE);

                    }
                }
            }

            @Override
            public void onFailure(Call<AppDefaultResponse> call, Throwable t) {
                call.cancel();
            }
        });
    }

    private void playGiftAnimation(String isCrownUrl, SVGAImageView svgaImageView2) {
        Log.e("playGiftAnimation_1", "playGiftAnimation: "+isCrownUrl );
        svgaImageView2.setVisibility(View.VISIBLE);
        SVGAParser parser = new SVGAParser(requireActivity());
        try {
            parser.decodeFromURL(
                    new URL(isCrownUrl),
                    new SVGAParser.ParseCompletion() {

                        @Override
                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                            SVGADrawable drawable = new SVGADrawable(videoItem);
                            svgaImageView2.setImageDrawable(drawable);
                            svgaImageView2.startAnimation();
                        }

                        @Override
                        public void onError() {
                            svgaImageView2.setVisibility(View.INVISIBLE);
                        }
                    },
                    null   // ✅ REQUIRED third argument
            );

        } catch (MalformedURLException e) {
            e.printStackTrace();
            svgaImageView2.setVisibility(View.INVISIBLE);
        }

    }

    private void getProfile() {
        Log.e(TAG,GetSet.getUserId()+"");
        if (GetSet.getUserId() != null && apiInterface != null) {

            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());
            Log.e(TAG,"userprofile : " + GetSet.getUserId()+""  );
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    try{
                        Log.e(TAG,"user profile res : " + new Gson().toJson(response.body()));
                        if (response.isSuccessful() && response.body().getStatus() != null && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            ProfileResponse profile = response.body();

                            //bind.lbHourly.setVisibility(profile.getHide_leaderboard_hourly().equals("false")? VISIBLE : GONE);
                            bind.lbMonth.setVisibility(GONE);

                            if (profile.getHide_leaderboard_hourly().equals("false") && profile.getHide_leaderboard_daily().equals("false") && profile.getHide_leaderboard_weekly().equals("false")){
                                bind.lbHourly.setChecked(true);
                                bind.lbHourly.setVisibility(VISIBLE);
                                bind.lbToday.setVisibility(VISIBLE);
                                bind.lbWeek.setVisibility(VISIBLE);
                                type="hourly";
                                getLeaderBoard(type,"oncreate");
                            }else if (profile.getHide_leaderboard_hourly().equals("false") && profile.getHide_leaderboard_daily().equals("false") && profile.getHide_leaderboard_weekly().equals("true")){
                                bind.lbHourly.setChecked(true);
                                bind.lbHourly.setVisibility(VISIBLE);
                                bind.lbToday.setVisibility(VISIBLE);
                                bind.lbWeek.setVisibility(GONE);
                                type="hourly";
                                getLeaderBoard(type,"oncreate");
                            }else if (profile.getHide_leaderboard_hourly().equals("false") && profile.getHide_leaderboard_daily().equals("true") && profile.getHide_leaderboard_weekly().equals("true")){
                                bind.lbHourly.setChecked(true);
                                bind.lbHourly.setVisibility(VISIBLE);
                                bind.lbToday.setVisibility(GONE);
                                bind.lbWeek.setVisibility(GONE);
                                type="hourly";
                                getLeaderBoard(type,"oncreate");
                            }else if (profile.getHide_leaderboard_hourly().equals("false") && profile.getHide_leaderboard_daily().equals("true") && profile.getHide_leaderboard_weekly().equals("false")){
                                bind.lbHourly.setChecked(true);
                                bind.lbHourly.setVisibility(VISIBLE);
                                bind.lbToday.setVisibility(GONE);
                                bind.lbWeek.setVisibility(VISIBLE);
                                type="hourly";
                                getLeaderBoard(type,"oncreate");
                            }

                            else if (profile.getHide_leaderboard_hourly().equals("true") && profile.getHide_leaderboard_daily().equals("false") && profile.getHide_leaderboard_weekly().equals("false")){
                                bind.lbToday.setChecked(true);
                                bind.lbHourly.setVisibility(GONE);
                                bind.lbToday.setVisibility(VISIBLE);
                                bind.lbWeek.setVisibility(VISIBLE);
                                type="dialy";
                                getLeaderBoard(type,"oncreate");
                            }else if (profile.getHide_leaderboard_hourly().equals("true") && profile.getHide_leaderboard_daily().equals("false") && profile.getHide_leaderboard_weekly().equals("true")){
                                bind.lbToday.setChecked(true);
                                bind.lbHourly.setVisibility(GONE);
                                bind.lbToday.setVisibility(VISIBLE);
                                bind.lbWeek.setVisibility(GONE);
                                type="daily";
                                getLeaderBoard(type,"oncreate");
                            }

                            else if (profile.getHide_leaderboard_hourly().equals("true") && profile.getHide_leaderboard_daily().equals("true") && profile.getHide_leaderboard_weekly().equals("false")){
                                bind.lbWeek.setChecked(true);
                                bind.lbHourly.setVisibility(GONE);
                                bind.lbToday.setVisibility(GONE);
                                bind.lbWeek.setVisibility(VISIBLE);
                                type="weekly";
                                getLeaderBoard(type,"oncreate");
                            }else if (profile.getHide_leaderboard_hourly().equals("true") && profile.getHide_leaderboard_daily().equals("true") && profile.getHide_leaderboard_weekly().equals("true")){
                                //all values are true
                                bind.lbHourly.setVisibility(GONE);
                                bind.lbToday.setVisibility(GONE);
                                bind.lbWeek.setVisibility(GONE);
                            }

                        }
                    }catch (NullPointerException e){
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }
}
