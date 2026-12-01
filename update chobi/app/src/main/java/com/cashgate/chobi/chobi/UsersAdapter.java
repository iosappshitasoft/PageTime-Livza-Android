package com.cashgate.chobi.chobi;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.UserList;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.ViewHolder> {
    private static final String TAG = UsersAdapter.class.getSimpleName();
    private Context mContext;
    private List<UserList.Result> usersList = new ArrayList<>();
    private AdapterItemClickListener clickListener;

    public UsersAdapter(Context mContext, List<UserList.Result> usersList, AdapterItemClickListener clickListener) {
        this.mContext = mContext;
        this.usersList = usersList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public UsersAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_users, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int index) {
        int position = holder.getAbsoluteAdapterPosition();
        UserList.Result item = usersList.get(position);
        RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemLay.getLayoutParams();
        params.width = (int) (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_WIDTH, 0) / 4.2);
        int margin = (int) mContext.getResources().getDimension(R.dimen.activity_horizontal_margin);
        params.setMargins(margin, 0, 0, 0);
        if (position == usersList.size() - 1) {
            params.setMargins(margin, 0, margin, 0);
        }
        holder.itemLay.setLayoutParams(params);

        Glide.with(mContext)
                .load(item.getUserImage())
                .centerCrop()
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .into(holder.profileImage);
        playGiftAnimation(item.getIs_crown_url(),mContext,holder.SVGAImageView);

//        holder.premiumImage.setVisibility(item.isPrimeMember() ? View.VISIBLE : View.GONE);
        holder.verified.setVisibility(item.getProfile_verified().equals("1") ? View.VISIBLE : View.GONE);
        holder.txtName.setText(item.getName());

        if (item.getUserId().equals(GetSet.getUserId())) {
            holder.btnFollow.setSelected(false);
            holder.btnFollow.setText(mContext.getString(R.string.view));
        } else {
            holder.btnFollow.setSelected(item.isFollow());
            if (item.isFollow()) {
                holder.btnFollow.setText(mContext.getString(R.string.following));
            } else {
                holder.btnFollow.setText(mContext.getString(R.string.follow));
            }
        }


        holder.itemLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(holder.itemLay);
                clickListener.onItemClicked(item, position, Constants.TAG_USERS);
            }
        });

        holder.btnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NetworkReceiver.isConnected()) {
                    if (item.getUserId().equals(GetSet.getUserId())) {
                        clickListener.onItemClicked(item, position, Constants.TAG_USERS);
                    } else {
                        item.setFollow(!item.isFollow());
                        notifyItemChanged(position);
                        clickListener.onItemClicked(item, position, Constants.TAG_FOLLOW);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        FrameLayout itemLay;
        ImageView profileImage, premiumImage,verified;
        TextView txtName;
        Button btnFollow;
        ProgressBar progressBar;
        SVGAImageView SVGAImageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemLay = itemView.findViewById(R.id.itemLay);
            verified = itemView.findViewById(R.id.verified);
            profileImage = itemView.findViewById(R.id.profileImage);
            premiumImage = itemView.findViewById(R.id.premiumImage);
            txtName = itemView.findViewById(R.id.txtName);
            btnFollow = itemView.findViewById(R.id.btnFollow);
            progressBar = itemView.findViewById(R.id.progressBar);
            SVGAImageView = itemView.findViewById(R.id.svgaImage);
        }
    }

    private void playGiftAnimation(String isCrownUrl, Context context, SVGAImageView svgaImageView2) {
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
}
