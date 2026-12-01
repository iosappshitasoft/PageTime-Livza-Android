package com.app.pagetime.zego.pkbattle.leaderboard;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.makeramen.roundedimageview.RoundedImageView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PkLeaderboardAdapter extends RecyclerView.Adapter<PkLeaderboardAdapter.Holder> {

    private final List<PkLeaderboardModel> items = new ArrayList<>();

    public void setItems(List<PkLeaderboardModel> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pk_leaderboard, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        private final ImageView imgRankCup;
        private final TextView txtRankNumber;
        private final RoundedImageView imgAvatar;
        private final LinearLayout layoutLiveBadge;
        private final TextView txtName;
        private final TextView txtLocation;
        private final TextView txtPoints;
        private final FrameLayout btnStar;
        private final ImageView imgStar;
        private final NumberFormat numberFormat;

        Holder(@NonNull View itemView) {
            super(itemView);
            imgRankCup = itemView.findViewById(R.id.imgRankCup);
            txtRankNumber = itemView.findViewById(R.id.txtRankNumber);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
            layoutLiveBadge = itemView.findViewById(R.id.layoutLiveBadge);
            txtName = itemView.findViewById(R.id.txtName);
            txtLocation = itemView.findViewById(R.id.txtLocation);
            txtPoints = itemView.findViewById(R.id.txtPoints);
            btnStar = itemView.findViewById(R.id.btnStar);
            imgStar = itemView.findViewById(R.id.imgStar);
            numberFormat = NumberFormat.getNumberInstance(Locale.US);
        }

        void bind(PkLeaderboardModel model) {
            int rank = model.getRank();
            if (rank <= 0) {
                int pos = getAdapterPosition();
                rank = pos >= 0 ? pos + 1 : 1;
            }

            // First 3 → cup; otherwise number circle
            if (rank == 1) {
                imgRankCup.setVisibility(View.VISIBLE);
                txtRankNumber.setVisibility(View.GONE);
                imgRankCup.setImageResource(R.drawable.ic_pk_leaderboard_cup_gold);
            } else if (rank == 2) {
                imgRankCup.setVisibility(View.VISIBLE);
                txtRankNumber.setVisibility(View.GONE);
                imgRankCup.setImageResource(R.drawable.ic_pk_leaderboard_cup_silver);
            } else if (rank == 3) {
                imgRankCup.setVisibility(View.VISIBLE);
                txtRankNumber.setVisibility(View.GONE);
                imgRankCup.setImageResource(R.drawable.ic_pk_leaderboard_cup_bronze);
            } else {
                imgRankCup.setVisibility(View.GONE);
                txtRankNumber.setVisibility(View.VISIBLE);
                txtRankNumber.setText(String.valueOf(rank));
            }

            txtName.setText(model.getName() != null ? model.getName() : "");
            txtLocation.setText(model.getLocation() != null ? model.getLocation() : "");
            txtPoints.setText(numberFormat.format(model.getPoints()));

            layoutLiveBadge.setVisibility(model.isLive() ? View.VISIBLE : View.GONE);

            imgStar.setBackgroundResource(0);
            imgStar.setImageTintList(null);
            imgStar.setColorFilter(null);
            imgStar.setImageResource(model.isStarred()
                    ? R.drawable.bg_pk_leaderboard_star_on
                    : R.drawable.ic_pk_leaderboard_star);

            RequestOptions options = new RequestOptions()
                    .circleCrop()
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher);

            if (!TextUtils.isEmpty(model.getAvatarUrl())) {
                Glide.with(imgAvatar.getContext())
                        .load(model.getAvatarUrl())
                        .apply(options)
                        .into(imgAvatar);
            } else {
                Glide.with(imgAvatar.getContext())
                        .load(R.mipmap.ic_launcher)
                        .apply(options)
                        .into(imgAvatar);
            }
        }
    }
}
