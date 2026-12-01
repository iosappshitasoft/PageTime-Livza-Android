package com.cashgate.chobi.chobi.home;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.callback.AdapterItemClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.Gift;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import timber.log.Timber;

public class GiftAdapter extends RecyclerView.Adapter {
    private final int VIEW_TYPE_ITEM = 0;
    private final int VIEW_TYPE_FOOTER = 1;
    private final Context context;
    private final List<Gift> giftList;
    private boolean showLoading = false;
    private RecyclerView.ViewHolder viewHolder;
    private AdapterItemClickListener clickListener;
    //   private String selectedGiftId = "";
    private int selectedPosition = RecyclerView.NO_POSITION;

    public GiftAdapter(Context context, List<Gift> giftList, AdapterItemClickListener clickListener) {
        Timber.d("GiftAdapter: instance %s", new Gson().toJson(giftList));
        this.context = context;
        this.giftList = giftList;
        this.clickListener = clickListener;
    }

    @Override
    public RecyclerView.@NotNull ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.item_gifts, parent, false);
            viewHolder = new MyViewHolder(itemView);
        } else if (viewType == VIEW_TYPE_FOOTER) {
            View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
            viewHolder = new FooterViewHolder(v);
        }

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.@NotNull ViewHolder holder, int position) {

        final Gift gift = giftList.get(position);


        if (holder instanceof MyViewHolder) {

            ((MyViewHolder) holder).progressBar.setVisibility(View.VISIBLE);
            ((MyViewHolder) holder).giftImage.setVisibility(View.INVISIBLE);


            Glide.with(context)
                    .load(AdminData.mediaURL+gift.getGiftIcon())
                    .apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.ALL))
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            ((MyViewHolder) holder).progressBar.setVisibility(View.GONE);
                            ((MyViewHolder) holder).giftImage.setImageDrawable(context.getDrawable(R.drawable.gift_primary));
                            ((MyViewHolder) holder).giftImage.setVisibility(View.VISIBLE);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            ((MyViewHolder) holder).progressBar.setVisibility(View.GONE);
                            ((MyViewHolder) holder).giftImage.setImageDrawable(resource);
                            ((MyViewHolder) holder).giftImage.setVisibility(View.VISIBLE);
                            return false;
                        }
                    }).apply(new RequestOptions().error(R.drawable.gift_primary))
                    .into(((MyViewHolder) holder).giftImage);


            ((MyViewHolder) holder).txtGiftPrice.setText((GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) ? "" + gift.getGiftGemsPrime() : "" + gift.getGiftGems());

            // Update selection state
            if (selectedPosition == position) {
                ((MyViewHolder) holder).itemLay.setBackground(context.getDrawable(R.drawable.bg_red_ouline));
            } else {
                ((MyViewHolder) holder).itemLay.setBackground(null);
            }

            ((MyViewHolder) holder).itemLay.setOnClickListener(v->{

                if (selectedPosition != position) {
                    int previousPosition = selectedPosition;
                    selectedPosition = position;
                    notifyItemChanged(previousPosition);  // Reset previous selection
                    notifyItemChanged(selectedPosition); // Highlight new selection
                }
                Log.e("TAG", "send gift onBindViewHolder: ::::::"+position );
                Log.e("TAG", "GetSet.getGems(): ::::::"+GetSet.getGems() +"test" );
                if ((GetSet.getPremiumMember().equals(Constants.TAG_TRUE) &&
                        GetSet.getGems() >= giftList.get(position).getGiftGemsPrime()) ||
                        (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE) &&
                                GetSet.getGems() >= giftList.get(position).getGiftGems())) {
                    clickListener.onItemClicked(giftList.get(position), position, Constants.TAG_GIFT);
                } else {
                    App.makeToast(context.getString(R.string.not_enough_gems));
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
        int itemCount = giftList.size();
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

        ImageView giftImage;

        TextView txtGiftPrice;

        RelativeLayout itemLay;

        ProgressBar progressBar;


        RelativeLayout selectionBackgroundLay;


        public MyViewHolder(View view) {
            super(view);
            giftImage = view.findViewById(R.id.giftImage);
            txtGiftPrice = view.findViewById(R.id.txtGiftPrice);
            itemLay = view.findViewById(R.id.itemLay);
            progressBar = view.findViewById(R.id.progressBar);
            selectionBackgroundLay = view.findViewById(R.id.selectionBackgroundLay);
            ViewGroup.LayoutParams params = itemLay.getLayoutParams();
            // Changes the height and width to the specified *pixels*
            params.width = DevicePref.getInstance(context).getInt(DevicePref.SCREEN_WIDTH, 0) / 4;
//            itemLay.setLayoutParams(params);
        }


       /* @OnClick(R.id.itemLay)
        public void onViewClicked() {
            if ((GetSet.getPremiumMember().equals(Constants.TAG_TRUE) &&
                    GetSet.getGems() >= giftList.get(getAbsoluteAdapterPosition()).getGiftGemsPrime()) ||
                    (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE) &&
                            GetSet.getGems() >= giftList.get(getAbsoluteAdapterPosition()).getGiftGems())) {
                clickListener.onItemClicked(giftList.get(getAbsoluteAdapterPosition()), getAbsoluteAdapterPosition(), Constants.TAG_GIFT);
            } else {
                App.makeToast(context.getString(R.string.not_enough_gems));
            }
        }*/
    }

    public class FooterViewHolder extends RecyclerView.ViewHolder {


        ProgressBar progressBar;

        public FooterViewHolder(View parent) {
            super(parent);
           progressBar = parent.findViewById(R.id.progressBar);
        }
    }
}