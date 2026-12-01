package com.cashgate.chobi.chobi.home;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Pair;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.external.TimeAgo;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.VideoCommentResponse;
import com.cashgate.chobi.view.CustomSpannableTextView;
import com.makeramen.roundedimageview.RoundedImageView;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private static final String TAG = CommentAdapter.class.getSimpleName();
    Context mContext;
    ArrayList<VideoCommentResponse.Result> commendList;
    String getVideoId, publisherId;
    int getPosition;
    TimeAgo timeAgo;
    private AdapterItemClickListener clickListener;
    private String loadMoreCheckVideoCommand = "initial";

    public CommentAdapter(Context mContext, ArrayList<VideoCommentResponse.Result> commendList, String publisherId, String videoId, int adapterPosition, AdapterItemClickListener clickListener) {
        this.mContext = mContext;
        this.commendList = commendList;
        this.getVideoId = videoId;
        this.getPosition = adapterPosition;
        this.publisherId = publisherId;
        this.clickListener = clickListener;
        timeAgo = new TimeAgo(mContext);
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        return new CommentViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video_comment, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int pos) {
        int position = holder.getAbsoluteAdapterPosition();
        Glide.with(mContext)
                .load(commendList.get(position).getUserImage())
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.profileImage);

        Log.e("onBindViewHolder", "onBindViewHolder: "+ new Gson().toJson(commendList) );

        playGiftAnimation(commendList.get(position).getIs_crown_url(),mContext,holder.svgaImageView);

        holder.userName.setText(commendList.get(position).getName());
        /*holder.userComment.setText(commendList.get(position).getComment());*/

        holder.verified.setVisibility(commendList.get(position).getProfile_verified().equals("1")?View.VISIBLE:View.GONE);

        String timeText = timeAgo.timeAgo(AppUtils.utcToMillis(commendList.get(position).getCommentPostedTime()));
        String getHash = commendList.get(position).getComment();

        holder.userComment.setText(getHash + "\t" + " " + timeText);
        VideoCommentResponse.Result data = getItem(position);
        final List<Pair<String, View.OnClickListener>> tagsList = new ArrayList<>();
        for (int i = 0; i < data.getTaggedUser().size(); i++) {
            String tagItem = data.getTaggedUser().get(i);
            if (!TextUtils.isEmpty(tagItem)) {
                tagsList.add(Pair.create("@" + tagItem, v -> {
                    clickListener.onItemClicked(tagItem, position, Constants.TAG_USER_NAME);
                }));
            }
        }
        if (tagsList.size() > 0) {
            holder.userComment.makeLinks(tagsList);
        }


        if (commendList.get(position).getUserId().equals(GetSet.getUserId()) || publisherId.equals(GetSet.getUserId()))
            holder.deleteIcon.setVisibility(View.VISIBLE);
        else holder.deleteIcon.setVisibility(View.GONE);

        /*holder.profileImage.setOnClickListener(v -> {
            if(commendList !=null) {
                clickListener.onItemClicked(commendList.get(position).getUserId(), position, Constants.TAG_USERS);
            }
        });*/

        holder.profileImage.setOnClickListener(v -> {
            int poss = holder.getAdapterPosition();

            if (poss == RecyclerView.NO_POSITION || commendList == null) return;

            if (poss >= commendList.size()) return;

            VideoCommentResponse.Result item = commendList.get(poss);

            if (item == null) return;

            clickListener.onItemClicked(
                    item.getUserId(),
                    poss,
                    Constants.TAG_USERS
            );
        });

        /*holder.userName.setOnClickListener(v -> {
            try {
                clickListener.onItemClicked(commendList.get(position).getUserId(), position, Constants.TAG_USERS);
            } catch (Exception e) {
                Log.e(TAG, "onBindViewHolder: "+e.getMessage() );
            }
        });*/

        holder.userName.setOnClickListener(v -> {
            int poss = holder.getAdapterPosition();

            if (poss == RecyclerView.NO_POSITION || commendList == null) return;

            if (poss < 0 || poss >= commendList.size()) return;

            VideoCommentResponse.Result item = commendList.get(poss);

            if (item == null) return;

            clickListener.onItemClicked(
                    item.getUserId(),
                    poss,
                    Constants.TAG_USERS
            );
        });


    }

    private VideoCommentResponse.Result getItem(int position) {
        return commendList.get(position);
    }

    @Override
    public int getItemCount() {
        return commendList.size();
    }

    private void playGiftAnimation(String isCrownUrl, Context context, SVGAImageView svgaImageView2) {

        Log.e("playGiftAnimation", "playGiftAnimation: "+ isCrownUrl);

        svgaImageView2.setVisibility(View.VISIBLE);
        SVGAParser parser = new SVGAParser(context);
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

    public class CommentViewHolder extends RecyclerView.ViewHolder {

        RoundedImageView profileImage;
        ImageView deleteIcon,verified;
        TextView userName;
        CustomSpannableTextView userComment;

        SVGAImageView svgaImageView;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);

            profileImage = itemView.findViewById(R.id.profileImage);
            verified = itemView.findViewById(R.id.verified);
            deleteIcon = itemView.findViewById(R.id.deleteIcon);
            userName = itemView.findViewById(R.id.userName);
            userComment = itemView.findViewById(R.id.userComment);
            svgaImageView = itemView.findViewById(R.id.svgaImage);

            deleteIcon.setOnClickListener(v -> {
                App.preventMultipleClick(deleteIcon);

                int position = getAbsoluteAdapterPosition();
                if (position == RecyclerView.NO_POSITION || position < 0 || position >= commendList.size()) {
                    Timber.e("Invalid adapter position: %s, list size: %s", position, commendList.size());
                    return; // stop if invalid
                }

                if (NetworkReceiver.isConnected()) {
                    Map<String, String> map = new HashMap<>();
                    map.put("user_id", GetSet.getUserId());
                    map.put("token", GetSet.getAuthToken());
                    map.put("video_id", getVideoId);
                    map.put("comment_id", commendList.get(position).getCommentId());

                    Timber.d("delete Comments: params %s", map);

                    loadMoreCheckVideoCommand = "initial";
                    ApiInterface apiInterface = ApiClient.INSTANCE.getClient(mContext).create(ApiInterface.class);

                    Call<Map<String, String>> call3 = apiInterface.deleteComment(map);
                    call3.enqueue(new Callback<Map<String, String>>() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void onResponse(@NonNull Call<Map<String, String>> call, @NonNull Response<Map<String, String>> response) {
                            try {
                                Map<String, String> data = response.body();
                                Timber.d("delete onResponse: %s", new Gson().toJson(response.body()));

                                if (data != null && "true".equals(data.get(Constants.TAG_STATUS))) {
                                    if (position < commendList.size()) { // double-check before removing
                                        commendList.remove(position);
                                        notifyItemRemoved(position);
                                        notifyItemRangeChanged(position, commendList.size());
                                    }
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, String>> call, Throwable t) {
                            call.cancel();
                            Timber.d("onFailure: %s", "response- failure");
                        }
                    });
                } else {
                    Toasty.error(mContext, mContext.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
                }
            });


//            deleteIcon.setOnClickListener(v -> {
//                App.preventMultipleClick(deleteIcon);
//                if (NetworkReceiver.isConnected()) {
//                    Map<String, String> map = new HashMap<>();
//                    map.put("user_id", GetSet.getUserId());
//                    map.put("token", GetSet.getAuthToken());
//                    map.put("video_id", getVideoId);
//                    map.put("comment_id", commendList.get(getAbsoluteAdapterPosition()).getCommentId());
//
//
//                    Timber.d("delete Comments: params %s", map);
//
//                    loadMoreCheckVideoCommand = "initial";
//                     ApiInterface apiInterface = ApiClient.INSTANCE.getClient(mContext).create(ApiInterface.class);
//
//                    //  clickListener.onItemClicked(true, getAbsoluteAdapterPosition(), "refresh");
//                    Call<Map<String, String>> call3 = apiInterface.deleteComment(map);
//                    call3.enqueue(new Callback<Map<String, String>>() {
//                        @SuppressLint("SetTextI18n")
//                        @Override
//                        public void onResponse(@NonNull Call<Map<String, String>> call, @NonNull Response<Map<String, String>> response) {
//                            try {
//
//                                Map<String, String> data = response.body();
//
//                                Timber.d("delete onResponse: %s", new Gson().toJson(response.body()));
//
//                                if (data != null && data.get(Constants.TAG_STATUS).equals("true")) {
//                                    commendList.remove(getAbsoluteAdapterPosition());
//                                    /*commendAdapter.notifyItemRemoved(getAdapterPosition());*/
//                                    notifyItemRangeRemoved(getAbsoluteAdapterPosition(), 1);
//
//                                }
//
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
//
//                        @Override
//                        public void onFailure(Call<Map<String, String>> call, Throwable t) {
//                            call.cancel();
//                            Timber.d("onFailure: %s", "response- failure");
//                        }
//                    });
//
//                } else {
//                    Toasty.error(mContext, mContext.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
//                }
//            });

            /*profileImage.setOnClickListener(v -> {
                clickListener.onItemClicked(commendList.get(getAbsoluteAdapterPosition()), getAbsoluteAdapterPosition(), Constants.TAG_USERS);
            });

            userName.setOnClickListener(v -> {
                clickListener.onItemClicked(commendList.get(getAbsoluteAdapterPosition()), getAbsoluteAdapterPosition(), Constants.TAG_USERS);
            });*/
        }
    }
}