package com.cashgate.chobi.Zego.pkbattle.activity;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.cashgate.chobi.addon.livestream.external.utils.Constants.TwoXTwo;

import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.Model.LeaderBoardUser;
import com.cashgate.chobi.addon.livestream.external.utils.Constants;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.databinding.ContentLbItemsBinding;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.Util;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Objects;

public class LeaderBoardAdapter extends RecyclerView.Adapter<LeaderBoardAdapter.LeaderVH> {

    Context context;
    List<LeaderBoardUser.Result> list;
    onCoHostClicked onCoHostClicked;
    String from;
    String pkLiveType;

    public LeaderBoardAdapter(Context context, List<LeaderBoardUser.Result> list, onCoHostClicked onCoHostClicked, String from, String pkLiveType) {
        this.context = context;
        this.list = list;
        this.onCoHostClicked = onCoHostClicked;
        this.from = from;
        this.pkLiveType = pkLiveType;
    }

    public void updateList(List<LeaderBoardUser.Result> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void updateContibutorList(List<LeaderBoardUser.Result> list) {
        Log.e("Adeel", new Gson().toJson(list));
        if (!list.isEmpty()) {
            this.list = list;
            notifyDataSetChanged();
        } else {
            Toast.makeText(context, context.getString(R.string.no_contributors_found_yet) + "", Toast.LENGTH_SHORT).show();
        }
    }

    @NonNull
    @Override
    public LeaderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ContentLbItemsBinding bind = ContentLbItemsBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new LeaderVH(bind);
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderVH holder, int position) {
        LeaderBoardUser.Result result = list.get(position);

        if ("viewer".equalsIgnoreCase(from)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                holder.bind.mcv.setCardBackgroundColor(context.getColor(android.R.color.transparent));
            }
//            holder.bind.pointsTV.setText("");
//            holder.bind.rankTV.setVisibility(GONE);
//            holder.bind.userNameTV.setTextColor(Color.WHITE);
            if (TwoXTwo.equals(pkLiveType)) {
                holder.bind.rankBadge.setVisibility(GONE);
                holder.bind.rankTV.setVisibility(VISIBLE);
                holder.bind.rankTV.setText((position + 1) + "");
                holder.bind.pointsTV.setText(result.getContribution() != null ? Util.formatNumberToAbbreviation(Long.parseLong(result.getContribution())) : "0");
            }
        } else {
            holder.bind.rankTV.setVisibility(VISIBLE);
            holder.bind.rankTV.setText(/*result.getUser_rank()*/(4 + position) + "");
            holder.bind.pointsTV.setText(result.getEarned_point() != null ? Util.formatNumberToAbbreviation(Long.parseLong(result.getEarned_point())) : "0");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                holder.bind.mcv.setCardBackgroundColor(Color.parseColor("#FFEFEA"));
            }
//            holder.bind.userNameTV.setTextColor(Color.BLACK);
        }
        if (!TwoXTwo.equals(pkLiveType)) {
            holder.bind.rankTV.setText((4 + position) + "");
            holder.bind.pointsTV.setText(result.getEarned_point() != null ? Util.formatNumberToAbbreviation(Long.parseLong(result.getEarned_point())) : "0");
        }

        if ("viewer1".equalsIgnoreCase(from)) {
            holder.bind.rankBadge.setVisibility(GONE);
            holder.bind.rankTV.setVisibility(VISIBLE);
            holder.bind.rankTV.setText((position + 1) + "");
            holder.bind.pointsTV.setText(result.getContribution() != null ? Util.formatNumberToAbbreviation(Long.parseLong(result.getContribution())) : "0");

        }

//        holder.bind.verified.setVisibility(result.getVerified_user().equalsIgnoreCase("1")?VISIBLE:GONE);
//        holder.bind.pointsTV.setText(result.getEarned_point()+"");
        Log.d("LeaderBoardAdapter", "onBindViewHolder: user image " + result.getUser_image() + "  pppp " + from);
        Glide.with(context)
                .load(
                        "viewer1".equalsIgnoreCase(from)
                                ? AdminData.mediaURL + result.getUser_image()
                                : "viewer".equalsIgnoreCase(from)
                                ? AdminData.mediaURL + result.getUser_image()  // 👈 replace with correct field
                                : result.getUser_image()
                )
                .error(R.mipmap.ic_launcher)
                .into(holder.bind.profilePic);


        playGiftAnimation(result.getIs_crown_url(), context, holder.bind.svgaImage);
        holder.bind.userNameTV.setText(result.getUser_name() + "");

        holder.bind.itemLay.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            onCoHostClicked.onLeaderBoardClick(result.getStream(),
                    (result.getIsLive() != null && result.getIsLive().equalsIgnoreCase("true")) ? "leader" : "profile",
                    result.getUser_id());
        });

        if (result.getIsLive() != null && !Objects.equals(result.getIsLive(), "") && "true".equalsIgnoreCase(result.getIsLive())
                && result.getStream() != null && result.getStream().getType() != null && "live".equalsIgnoreCase(result.getStream().getType())) {
            holder.bind.isLive.setVisibility(VISIBLE);
        } else {
            holder.bind.isLive.setVisibility(GONE);
        }


        if(result.getIs_crown_url().isEmpty()) {
            if (result != null && result.getLevel() != null && result.getLevel() >= 60) {
                Log.e("badgeIv", String.valueOf(result.getLevel()));
                holder.bind.badgeIv.setVisibility(VISIBLE);
                Glide.with(context)
                        .load(R.drawable.level_60)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.bind.badgeIv);
            } else if (result != null && result.getLevel() != null && result.getLevel() >= 40) {
                Log.e("badgeIv", String.valueOf(result.getLevel()));
                holder.bind.badgeIv.setVisibility(VISIBLE);
                Glide.with(context)
                        .load(R.drawable.level_f)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.bind.badgeIv);
            } else {
                holder.bind.badgeIv.setVisibility(GONE);
            }
        }else{
            holder.bind.badgeIv.setVisibility(GONE);
        }

        if ("viewer".equalsIgnoreCase(from)) {
            holder.bind.rankTV.setText(String.valueOf(position + 4));
        } else if ("viewer1".equalsIgnoreCase(from)) {
            holder.bind.rankTV.setText(String.valueOf(position + 1));
        } else {
            holder.bind.rankTV.setText(String.valueOf(position + 4));
        }

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class LeaderVH extends RecyclerView.ViewHolder {
        ContentLbItemsBinding bind;

        public LeaderVH(@NonNull ContentLbItemsBinding itemView) {
            super(itemView.getRoot());
            bind = itemView;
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
}
