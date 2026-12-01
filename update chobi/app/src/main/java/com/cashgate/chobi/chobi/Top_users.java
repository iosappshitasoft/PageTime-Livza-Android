package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.profile.MyProfileActivity;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.model.FollowersResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.StreamEndModel;
import com.cashgate.chobi.utils.Constants;
import com.makeramen.roundedimageview.RoundedImageView;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class Top_users extends AppCompatActivity {
    private FollowersAdapter adapter;
    private TopViewerAdapter topViewerAdapter;
    private LinearLayoutManager mLayoutManager;
    private RecyclerView recyclerView;
    TextView txtTitle , txtError;
    ImageView btnBack;
    String type;
    List<StreamEndModel.Live_creators> liveCreatorsList = new ArrayList<>();
    List<StreamEndModel.top_viewers> top_viewerslist = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_top_users);
        recyclerView = findViewById(R.id.recyclerView);
        txtTitle = findViewById(R.id.txtTitle);
        btnBack = findViewById(R.id.btnBack);
        txtError = findViewById(R.id.txtError);
        type = getIntent().getStringExtra("type");
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        if (type.equals("live_creator")){
            txtTitle.setText(getString(R.string.ended_livecreator));
            Intent intent = getIntent();
            if (intent != null) {
                ArrayList<StreamEndModel.Live_creators> receivedList = (ArrayList<StreamEndModel.Live_creators>) intent.getSerializableExtra("creator_list");
                if (receivedList != null) {
                    // Use the received list here
                    liveCreatorsList.addAll(receivedList);
                    if (liveCreatorsList.size()==0){
                        txtError.setText(getString(R.string.no_ended_livecreator));
                        txtError.setVisibility(View.VISIBLE);
                    }else{
                        txtError.setVisibility(View.GONE);
                    }
                }
            }
            adapter = new FollowersAdapter(getApplication(), liveCreatorsList);
            mLayoutManager=new LinearLayoutManager(getApplication(),RecyclerView.VERTICAL,false);
            recyclerView.setLayoutManager(mLayoutManager);
            recyclerView.setAdapter(adapter);
            adapter.notifyDataSetChanged();
        }else{
            txtTitle.setText(getString(R.string.ended_topviewers));
            Intent intent = getIntent();
            if (intent != null) {
                ArrayList<StreamEndModel.top_viewers> receivedList = (ArrayList<StreamEndModel.top_viewers>) intent.getSerializableExtra("creator_list");
                if (receivedList != null) {
                    // Use the received list here
                    top_viewerslist.addAll(receivedList);
                    if (top_viewerslist.size()==0){
                        txtError.setText(getString(R.string.no_ended_topviewers));
                        txtError.setVisibility(View.VISIBLE);
                    }else{
                        txtError.setVisibility(View.GONE);
                    }
                }
            }
            topViewerAdapter = new TopViewerAdapter(getApplication(), top_viewerslist);
            mLayoutManager=new LinearLayoutManager(getApplication(),RecyclerView.VERTICAL,false);
            recyclerView.setLayoutManager(mLayoutManager);
            recyclerView.setAdapter(topViewerAdapter);
            topViewerAdapter.notifyDataSetChanged();
        }
    }
    public class FollowersAdapter extends RecyclerView.Adapter{
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;

        private List<StreamEndModel.Live_creators> itemList = new ArrayList<>();
        private List<StreamEndModel.Live_creators> filteredList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public FollowersAdapter(Context context, List<StreamEndModel.Live_creators> followersList) {
            this.context = context;
            this.itemList = followersList;
            this.filteredList=followersList;
        }
        public void setItems(List<StreamEndModel.Live_creators> items) {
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
                final StreamEndModel.Live_creators follower = itemList.get(position);

                ((MyViewHolder) holder).txtName.setText(follower.getUser_name());
                ((MyViewHolder) holder).txtName.setTextColor(getColor(R.color.colorBlack));
                Log.d("TAG", "onBindViewHolder_userName: "+follower.getUser_name());

                if (follower.getVerified_user()!=null&&follower.getVerified_user().equals("1")) {
                    ((MyViewHolder) holder).verified.setVisibility(View.VISIBLE);
                } else {
                    ((MyViewHolder) holder).verified.setVisibility(View.GONE);
                }

                Glide.with(context)
                        .load(follower.getUser_image())
                        .apply(new RequestOptions().error(R.drawable.default_profile_image).placeholder(R.drawable.default_profile_image))
                        .into(((MyViewHolder) holder).userImage);


                ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (itemList.get(position).getUser_id().equals(GetSet.getUserId())) {
                            Intent profile = new Intent(getApplication(), MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
                            startActivity(profile);
                        } else {
                            Intent profile = new Intent(getApplication(), OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, itemList.get(position).getUser_id());
                            profile.putExtra(Constants.TAG_USER_IMAGE, itemList.get(position).getUser_image());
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
            TextView txtName;
            RelativeLayout itemLay;
            TextView followBtn;
            public MyViewHolder(View view) {
                super(view);
                followBtn = view.findViewById(R.id.followBtn);
                verified = view.findViewById(R.id.verified);
                itemLay = view.findViewById(R.id.itemLay);
                userImage = view.findViewById(R.id.userImage);
                txtName = view.findViewById(R.id.txtName);


                DisplayMetrics displayMetrics = new DisplayMetrics();
                Top_users.this.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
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

    public class TopViewerAdapter extends RecyclerView.Adapter{
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;

        private List<StreamEndModel.top_viewers> itemList = new ArrayList<>();
        private List<StreamEndModel.top_viewers> filteredList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public TopViewerAdapter(Context context, List<StreamEndModel.top_viewers> followersList) {
            this.context = context;
            this.itemList = followersList;
            this.filteredList=followersList;
        }
        public void setItems(List<StreamEndModel.top_viewers> items) {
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
                final StreamEndModel.top_viewers follower = itemList.get(position);

                ((MyViewHolder) holder).txtName.setText(follower.getUser_name());
                ((MyViewHolder) holder).txtName.setTextColor(getColor(R.color.colorBlack));
                Log.d("TAG", "onBindViewHolder_userNamee: "+follower.getUser_name());

                Glide.with(context)
                        .load(follower.getUser_image())
                        .apply(new RequestOptions().error(R.drawable.default_profile_image).placeholder(R.drawable.default_profile_image))
                        .into(((MyViewHolder) holder).userImage);


                ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (itemList.get(position).getUser_id().equals(GetSet.getUserId())) {
                            Intent profile = new Intent(getApplication(), MyProfileActivity.class);
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE_FANS_FOLLOWERS);
                            startActivity(profile);
                        } else {
                            Intent profile = new Intent(getApplication(), OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, itemList.get(position).getUser_id());
                            profile.putExtra(Constants.TAG_USER_IMAGE, itemList.get(position).getUser_image());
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

            TextView txtName;
            RelativeLayout itemLay;
            TextView followBtn;
            public MyViewHolder(View view) {
                super(view);
                followBtn = view.findViewById(R.id.followBtn);
                verified = view.findViewById(R.id.verified);
                itemLay = view.findViewById(R.id.itemLay);
                userImage = view.findViewById(R.id.userImage);
                txtName = view.findViewById(R.id.txtName);
                DisplayMetrics displayMetrics = new DisplayMetrics();
                Top_users.this.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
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