package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.callbacks.UnfollowCallback;
import com.cashgate.chobi.model.FollowRequest;
import com.cashgate.chobi.model.StreamEndModel;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.profile.MyProfileActivity;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.FollowersResponse;
import com.cashgate.chobi.model.GetSet;
import com.makeramen.roundedimageview.RoundedImageView;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FollowersFragment extends Fragment {

    private static final String TAG = FollowersFragment.class.getSimpleName();
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView txtError;

    private Context context;
    private ApiInterface apiInterface;
    int currentPage = 0, limit = 20;
    private final List<FollowersResponse.FollowersList> followersList = new ArrayList<>();
    private final List<FollowersResponse.FollowersList> filteredList = new ArrayList<>();
    List<StreamEndModel.Live_creators> Live_creatorslist = new ArrayList<>();
    private FollowersAdapter adapter;
    private CreatorAdapter creatorAdapter;
    private final int visibleThreshold = 10;
    private int visibleItemCount;
    private int totalItemCount;
    private int firstVisibleItem;
    private int previousTotal;
    private LinearLayoutManager mLayoutManager;
    String partnerId , comming_from;
    private boolean isLoading = true;

    EditText searchView;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_followers, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        partnerId = getArguments().getString(Constants.TAG_PARTNER_ID);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findViews(view);
        initView();
    }

    private void findViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        txtError = view.findViewById(R.id.txtError);
        searchView = view.findViewById(R.id.search);
    }

    private void initView() {

        swipeRefreshLayout.setBackgroundColor(getResources().getColor(R.color.surface_color));
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);

        adapter = new FollowersAdapter(getActivity(), followersList);
//        mLayoutManager = new GridLayoutManager(getActivity(), 2);
        mLayoutManager=new LinearLayoutManager(getActivity(),RecyclerView.VERTICAL,false);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setAdapter(adapter);
        adapter.notifyDataSetChanged();
/*
        mLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.isPositionFooter(position) ? mLayoutManager.getSpanCount() : 1;
            }
        });
*/

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                currentPage = 0;
                getFollowersList(currentPage);
            }
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(final RecyclerView recyclerView, final int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(final RecyclerView rv, final int dx, final int dy) {
                visibleItemCount = recyclerView.getChildCount();
                totalItemCount = mLayoutManager.getItemCount();
                firstVisibleItem = mLayoutManager.findFirstVisibleItemPosition();
                if (dy > 0) {//check for scroll down
                    if (isLoading) {
                        if (totalItemCount > previousTotal) {
                            isLoading = false;
                            previousTotal = totalItemCount;
                            currentPage++;
                        }
                    }

                    if (!isLoading && (totalItemCount - visibleItemCount)
                            <= (firstVisibleItem + visibleThreshold)) {
                        // End has been reached
                        getFollowersList(currentPage);
                        isLoading = true;
                    }
                }
            }
        });

        /*To load first ten items*/
        swipeRefresh(true);
        getFollowersList(currentPage = 0);

        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
                adapter.setItems(filteredList);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }


    private void filterList(String query) {
        filteredList.clear();

        for (FollowersResponse.FollowersList item : followersList) {
            if (item.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(item);
            }
        }
    }


    private void getFollowersList(int offset) {
        if (NetworkReceiver.isConnected()) {
            txtError.setVisibility(View.GONE);
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(true);
            }
            Call<FollowersResponse> call;
            call = apiInterface.getFollowers(partnerId, offset * 20, limit);
            call.enqueue(new Callback<FollowersResponse>() {
                @Override
                public void onResponse(@NotNull Call<FollowersResponse> call, @NotNull Response<FollowersResponse> response) {
                    if (swipeRefreshLayout.isRefreshing()) {
                        followersList.clear();
                    }
                    if (response.isSuccessful()) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            txtError.setVisibility(View.GONE);
//                            Timber.d("onResponse: %s", App.getGsonPrettyInstance().toJson(response.body().getFollowersList()));
                            followersList.addAll(response.body().getFollowersList());
                        }
                    }
                    txtError.setVisibility(followersList.size() == 0 ? View.VISIBLE : View.GONE);
                    recyclerView.setVisibility(followersList.size() > 0 ? View.VISIBLE : View.GONE);
                    txtError.setText(context.getString(R.string.no_followers_yet));
                    if (swipeRefreshLayout.isRefreshing()) {
                        adapter.showLoading(false);
                        swipeRefresh(false);
                        adapter.notifyDataSetChanged();
                        isLoading = true;
                    } else {
                        adapter.showLoading(false);
                        adapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onFailure(Call<FollowersResponse> call, Throwable t) {
                    call.cancel();
                    if (currentPage != 0)
                        currentPage--;
                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
            if (!swipeRefreshLayout.isRefreshing()) {
                adapter.showLoading(false);
            } else {
                if (followersList.size() == 0) {
                    txtError.setVisibility(View.VISIBLE);
                    txtError.setText(context.getString(R.string.no_internet_connection));
                }
                swipeRefresh(false);
            }
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (FollowersActivity.hasInterestChange) {
            FollowersActivity.hasInterestChange = false;
            swipeRefresh(true);
            getFollowersList(currentPage = 0);
        }
    }

    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
    }

    public class FollowersAdapter extends RecyclerView.Adapter{
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;

        private List<FollowersResponse.FollowersList> itemList = new ArrayList<>();
        private List<FollowersResponse.FollowersList> filteredList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public FollowersAdapter(Context context, List<FollowersResponse.FollowersList> followersList) {
            this.context = context;
            this.itemList = followersList;
            this.filteredList=followersList;
        }
        public void setItems(List<FollowersResponse.FollowersList> items) {
            this.itemList = items;
            notifyDataSetChanged();
        }
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_followers, parent, false);
                viewHolder = new MyViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(RecyclerView.@NotNull ViewHolder holder, int pos) {
            if (holder instanceof MyViewHolder) {
                int position = holder.getAbsoluteAdapterPosition();
                final FollowersResponse.FollowersList follower = itemList.get(position);

                ((MyViewHolder) holder).txtName.setText(follower.getName());

                ((MyViewHolder)holder).followBtn.setText(follower.getFollow().equalsIgnoreCase("true")?getString(R.string.unfollow):getString(R.string.follow_back));

                if (GetSet.getUserId().equalsIgnoreCase(partnerId)){
                    ((MyViewHolder) holder).followBtn.setVisibility(View.VISIBLE);
                }else {
                    ((MyViewHolder) holder).followBtn.setVisibility(View.GONE);
                }

                if (follower.getFollow().equalsIgnoreCase("true")){
                    ((MyViewHolder) holder).followBtn.setBackgroundResource(R.drawable.curved_accent);
//                    ((MyViewHolder) holder).followBtn.setBackgroundColor(getContext().getResources().getColor(R.color.colorWhiteLt));
                }else{
                    ((MyViewHolder) holder).followBtn.setBackgroundResource(R.drawable.curved_gradient);

                }
                if (follower.getProfile_verified()!=null&&follower.getProfile_verified().equals("1")) {
                    ((MyViewHolder) holder).verified.setVisibility(View.VISIBLE);
                } else {
                    ((MyViewHolder) holder).verified.setVisibility(View.GONE);
                }


                ((MyViewHolder)holder).followBtn.setOnClickListener(v->{
                    if(follower.isFriend()){
                        App.showUnfollowDialog(requireContext(), "", getString(R.string.unfollow_description_friends), getResources().getColor(R.color.textPrimary), new UnfollowCallback() {
                            @Override
                            public void unFollowClicked() {
                                followUnFollowUser(follower.getUserId(),follower.getFollow());
                                follower.setFollow(follower.getFollow().equals("true")?"false":"true");
                                notifyDataSetChanged();
                                follower.setFriend(false);
                            }
                        });
                    }else{
                        followUnFollowUser(follower.getUserId(),follower.getFollow());
                        follower.setFollow(follower.getFollow().equals("true")?"false":"true");
                        notifyDataSetChanged();
                        follower.setFriend(true);
                    }

                });
/*
                if (follower.getGender().equals(Constants.TAG_MALE)) {
                    ((MyViewHolder) holder).genderImage.setImageDrawable(context.getDrawable(R.drawable.men));
                } else {
                    ((MyViewHolder) holder).genderImage.setImageDrawable(context.getDrawable(R.drawable.women));
                }*/
               /* ((MyViewHolder) holder).premiumImage.setVisibility(follower.getPremiumMember().equals(Constants.TAG_TRUE) ?
                        View.VISIBLE : View.GONE);*/
              /*  ((MyViewHolder) holder).userLay.setVisibility(View.VISIBLE);
                ((MyViewHolder) holder).lockedLay.setVisibility(View.GONE);*/

                Glide.with(context)
                        .load(follower.getUserImage())
                        .apply(new RequestOptions().error(R.drawable.default_profile_image).placeholder(R.drawable.default_profile_image))
                        .into(((MyViewHolder) holder).userImage);

                playGiftAnimation(itemList.get(position).getIs_crown_url(),holder.itemView.getContext(),((MyViewHolder) holder).svgaImageView);


                ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                    /*FollowersResponse.FollowersList item = itemList.get(position);
                    Intent intent = new Intent(getActivity(), OthersProfileActivity.class);
                    intent.putExtra(Constants.TAG_PARTNER_ID, item.getUserId());
                    intent.putExtra(Constants.TAG_PARTNER_NAME, item.getName());
                    intent.putExtra(Constants.TAG_AGE, "" + item.getAge());
                    intent.putExtra(Constants.TAG_PARTNER_IMAGE, item.getUserImage());
                    intent.putExtra(Constants.TAG_GENDER, item.getGender());
                    intent.putExtra(Constants.TAG_BLOCKED_BY_ME, "");
                    intent.putExtra(Constants.TAG_LOCATION, item.getLocation());
                    intent.putExtra(Constants.TAG_PRIVACY_AGE, item.getPrivacyAge());
                    intent.putExtra(Constants.TAG_PRIVACY_CONTACT_ME, item.getPrivacyContactMe());
                    intent.putExtra(Constants.TAG_FOLLOWERS, "-");
                    intent.putExtra(Constants.TAG_FOLLOWINGS, "-");
                    intent.putExtra(Constants.TAG_PREMIUM_MEBER, item.getPremiumMember());
                    intent.putExtra(Constants.TAG_FROM, Constants.TAG_INTEREST);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);*/

                        if (itemList.get(position).getUserId().equals(GetSet.getUserId())) {
                            Intent profile = new Intent(getActivity(), MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
                            startActivity(profile);
                        } else {
                            Intent profile = new Intent(getActivity(), OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, itemList.get(position).getUserId());
                            profile.putExtra(Constants.TAG_USER_IMAGE, itemList.get(position).getUserImage());
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
                            startActivity(profile);
                        }
                    }
                });

            } else if (holder instanceof FooterViewHolder) {
                FooterViewHolder footerHolder = (FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = itemList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
        }


        public class MyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage,verified;
            SVGAImageView svgaImageView;
            //            ImageView premiumImage;
            TextView txtName;
            //            TextView txtAge;
//            ImageView genderImage;
//            LinearLayout userLay;
            RelativeLayout itemLay;
            //            LottieAnimationView iconLock;
//            FrameLayout lockedLay;
            TextView followBtn;
            public MyViewHolder(View view) {
                super(view);
                followBtn = view.findViewById(R.id.followBtn);
                verified = view.findViewById(R.id.verified);
                itemLay = view.findViewById(R.id.itemLay);
                userImage = view.findViewById(R.id.userImage);
                svgaImageView = view.findViewById(R.id.svgaImage);
//                userLay = view.findViewById(R.id.userLay);
//                premiumImage = view.findViewById(R.id.premiumImage);
                txtName = view.findViewById(R.id.txtName);
//                txtAge = view.findViewById(R.id.txtAge);
//                genderImage = view.findViewById(R.id.genderImage);
//                lockedLay = view.findViewById(R.id.lockedLay);
//                iconLock = view.findViewById(R.id.iconLock);

                DisplayMetrics displayMetrics = new DisplayMetrics();
                getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
                txtName.setMaxWidth((int) (displayMetrics.widthPixels * 0.20));
            }

        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {

            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                progressBar = parent.findViewById(R.id.progressBar);
            }
        }
    }

    private void goToPrime() {
        Intent prime = new Intent(context, PrimeActivity.class);
        prime.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivityForResult(prime, Constants.PRIME_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.PRIME_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            swipeRefresh(true);
            getFollowersList(currentPage = 0);
        }
    }


    private void playGiftAnimation(String isCrownUrl, Context context, SVGAImageView svgaImageView) {
        svgaImageView.setVisibility(View.VISIBLE);
        SVGAParser parser = new SVGAParser(context);
        try {
            parser.decodeFromURL(
                    new URL(isCrownUrl),
                    new SVGAParser.ParseCompletion() {

                        @Override
                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                            SVGADrawable drawable = new SVGADrawable(videoItem);
                            svgaImageView.setImageDrawable(drawable);
                            svgaImageView.startAnimation();
                        }

                        @Override
                        public void onError() {
                            svgaImageView.setVisibility(View.INVISIBLE);
                        }
                    },
                    null   // ✅ REQUIRED third argument
            );

        } catch (MalformedURLException e) {
            e.printStackTrace();
            svgaImageView.setVisibility(View.INVISIBLE);
        }

    }

    private boolean followUnFollowUser(String userId,String follow) {
        final boolean[] isSuccess = new boolean[1];
        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            /* if (userId != null) */followRequest.setUserId(userId);
//            else followRequest.setUser_name(profileUserName);
            followRequest.setFollowerId(GetSet.getUserId());

            if (follow.equals(Constants.TAG_FALSE))
                followRequest.setType(Constants.TAG_FOLLOW_USER);
            else
                followRequest.setType(Constants.TAG_UNFOLLOW_USER);

            Call<Map<String, String>> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    try{

                        Map<String, String> followResponse = response.body();
                        if (response.isSuccessful() && followResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {

                            if (followResponse.get(Constants.TAG_MESSAGE).equals("Followed successfully")) {
                                isSuccess[0] =true;
                            } else if (followResponse.get(Constants.TAG_MESSAGE).equals("Unfollowed successfully")) {
                                isSuccess[0] =false;
                            }
                        }else{
                            isSuccess[0] =false;
                        }
                    }catch(NullPointerException e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure
                        (@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    call.cancel();
                    isSuccess[0] =false;
                }
            });
        }
        Log.e(TAG, "followUnFollowUser: ::::::::::"+isSuccess[0] );
        return isSuccess[0];
    }

    public class CreatorAdapter extends RecyclerView.Adapter{
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;

        private List<FollowersResponse.FollowersList> itemList = new ArrayList<>();
        private List<FollowersResponse.FollowersList> filteredList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public CreatorAdapter(Context context, List<FollowersResponse.FollowersList> followersList) {
            this.context = context;
            this.itemList = followersList;
            this.filteredList=followersList;
        }
        public void setItems(List<FollowersResponse.FollowersList> items) {
            this.itemList = items;
            notifyDataSetChanged();
        }
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_followers, parent, false);
                viewHolder = new MyViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(RecyclerView.@NotNull ViewHolder holder, int pos) {
            if (holder instanceof MyViewHolder) {
                int position = holder.getAbsoluteAdapterPosition();
                final FollowersResponse.FollowersList follower = itemList.get(position);

                ((MyViewHolder) holder).txtName.setText(follower.getName());

                ((MyViewHolder)holder).followBtn.setText(follower.getFollow().equalsIgnoreCase("true")?getString(R.string.unfollow):getString(R.string.follow_back));

                if (GetSet.getUserId().equalsIgnoreCase(partnerId)){
                    ((MyViewHolder) holder).followBtn.setVisibility(View.VISIBLE);
                }else {
                    ((MyViewHolder) holder).followBtn.setVisibility(View.GONE);
                }

                if (follower.getFollow().equalsIgnoreCase("true")){
                    ((MyViewHolder) holder).followBtn.setBackgroundResource(R.drawable.curved_accent);
//                    ((MyViewHolder) holder).followBtn.setBackgroundColor(getContext().getResources().getColor(R.color.colorWhiteLt));
                }else{
                    ((MyViewHolder) holder).followBtn.setBackgroundResource(R.drawable.curved_gradient);

                }
                if (follower.getProfile_verified()!=null&&follower.getProfile_verified().equals("1")) {
                    ((MyViewHolder) holder).verified.setVisibility(View.VISIBLE);
                } else {
                    ((MyViewHolder) holder).verified.setVisibility(View.GONE);
                }


                ((MyViewHolder)holder).followBtn.setOnClickListener(v->{
                    followUnFollowUser(follower.getUserId(),follower.getFollow());
                    follower.setFollow(follower.getFollow().equals("true")?"false":"true");
                    notifyDataSetChanged();
                });
/*
                if (follower.getGender().equals(Constants.TAG_MALE)) {
                    ((MyViewHolder) holder).genderImage.setImageDrawable(context.getDrawable(R.drawable.men));
                } else {
                    ((MyViewHolder) holder).genderImage.setImageDrawable(context.getDrawable(R.drawable.women));
                }*/
               /* ((MyViewHolder) holder).premiumImage.setVisibility(follower.getPremiumMember().equals(Constants.TAG_TRUE) ?
                        View.VISIBLE : View.GONE);*/
              /*  ((MyViewHolder) holder).userLay.setVisibility(View.VISIBLE);
                ((MyViewHolder) holder).lockedLay.setVisibility(View.GONE);*/

                Glide.with(context)
                        .load(follower.getUserImage())
                        .apply(new RequestOptions().error(R.drawable.default_profile_image).placeholder(R.drawable.default_profile_image))
                        .into(((MyViewHolder) holder).userImage);


                ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                    /*FollowersResponse.FollowersList item = itemList.get(position);
                    Intent intent = new Intent(getActivity(), OthersProfileActivity.class);
                    intent.putExtra(Constants.TAG_PARTNER_ID, item.getUserId());
                    intent.putExtra(Constants.TAG_PARTNER_NAME, item.getName());
                    intent.putExtra(Constants.TAG_AGE, "" + item.getAge());
                    intent.putExtra(Constants.TAG_PARTNER_IMAGE, item.getUserImage());
                    intent.putExtra(Constants.TAG_GENDER, item.getGender());
                    intent.putExtra(Constants.TAG_BLOCKED_BY_ME, "");
                    intent.putExtra(Constants.TAG_LOCATION, item.getLocation());
                    intent.putExtra(Constants.TAG_PRIVACY_AGE, item.getPrivacyAge());
                    intent.putExtra(Constants.TAG_PRIVACY_CONTACT_ME, item.getPrivacyContactMe());
                    intent.putExtra(Constants.TAG_FOLLOWERS, "-");
                    intent.putExtra(Constants.TAG_FOLLOWINGS, "-");
                    intent.putExtra(Constants.TAG_PREMIUM_MEBER, item.getPremiumMember());
                    intent.putExtra(Constants.TAG_FROM, Constants.TAG_INTEREST);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);*/

                        if (itemList.get(position).getUserId().equals(GetSet.getUserId())) {
                            Intent profile = new Intent(getActivity(), MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
                            startActivity(profile);
                        } else {
                            Intent profile = new Intent(getActivity(), OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, itemList.get(position).getUserId());
                            profile.putExtra(Constants.TAG_USER_IMAGE, itemList.get(position).getUserImage());
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
                            startActivity(profile);
                        }
                    }
                });

            } else if (holder instanceof FooterViewHolder) {
                FooterViewHolder footerHolder = (FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = itemList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
        }


        public class MyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage,verified;
            //            ImageView premiumImage;
            TextView txtName;
            //            TextView txtAge;
//            ImageView genderImage;
//            LinearLayout userLay;
            RelativeLayout itemLay;
            //            LottieAnimationView iconLock;
//            FrameLayout lockedLay;
            TextView followBtn;
            public MyViewHolder(View view) {
                super(view);
                followBtn = view.findViewById(R.id.followBtn);
                verified = view.findViewById(R.id.verified);
                itemLay = view.findViewById(R.id.itemLay);
                userImage = view.findViewById(R.id.userImage);
//                userLay = view.findViewById(R.id.userLay);
//                premiumImage = view.findViewById(R.id.premiumImage);
                txtName = view.findViewById(R.id.txtName);
//                txtAge = view.findViewById(R.id.txtAge);
//                genderImage = view.findViewById(R.id.genderImage);
//                lockedLay = view.findViewById(R.id.lockedLay);
//                iconLock = view.findViewById(R.id.iconLock);

                DisplayMetrics displayMetrics = new DisplayMetrics();
                getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
                txtName.setMaxWidth((int) (displayMetrics.widthPixels * 0.20));
            }

        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {

            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                progressBar = parent.findViewById(R.id.progressBar);
            }
        }
    }

}



