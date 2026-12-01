package com.app.pagetime.zego.pkbattle.messages;

import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;
import java.util.List;

public class PkLiveMessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int COMMENT_NAME_COLOR = Color.parseColor("#14E1E4");

    private final List<PkLiveMessageModel> items = new ArrayList<>();

    public void setItems(List<PkLiveMessageModel> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    public void addMessage(PkLiveMessageModel model) {
        if (model == null) {
            return;
        }
        items.add(model);
        notifyItemInserted(items.size() - 1);
    }

    /** Snapshot of current rows (e.g. preserve live joins across history reload). */
    @NonNull
    public List<PkLiveMessageModel> snapshot() {
        return new ArrayList<>(items);
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == PkLiveMessageModel.TYPE_JOIN) {
            return new JoinHolder(inflater.inflate(R.layout.item_pk_live_message_join, parent, false));
        }
        if (viewType == PkLiveMessageModel.TYPE_COMMENT) {
            return new CommentHolder(inflater.inflate(R.layout.item_pk_live_message_comment, parent, false));
        }
        if (viewType == PkLiveMessageModel.TYPE_GIFT) {
            return new GiftHolder(inflater.inflate(R.layout.item_pk_live_message_gift, parent, false));
        }
        return new TipHolder(inflater.inflate(R.layout.item_pk_live_message_tip, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        PkLiveMessageModel model = items.get(position);
        if (holder instanceof TipHolder) {
            ((TipHolder) holder).bind(model);
        } else if (holder instanceof JoinHolder) {
            ((JoinHolder) holder).bind(model);
        } else if (holder instanceof CommentHolder) {
            ((CommentHolder) holder).bind(model);
        } else if (holder instanceof GiftHolder) {
            ((GiftHolder) holder).bind(model);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TipHolder extends RecyclerView.ViewHolder {
        private final ImageView imgIcon;
        private final TextView txtTitle;
        private final TextView txtBody;

        TipHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgMessageIcon);
            txtTitle = itemView.findViewById(R.id.txtMessageTitle);
            txtBody = itemView.findViewById(R.id.txtMessageBody);
        }

        void bind(PkLiveMessageModel model) {
            int icon = model.getIconRes();
            if (icon == R.drawable.ic_pk_live_shield) {
                itemView.setBackgroundResource(R.drawable.bg_pk_live_tip_community);
                txtBody.setTextColor(Color.WHITE);
            } else if (icon == R.drawable.ic_pk_live_gift) {
                itemView.setBackgroundResource(R.drawable.bg_pk_live_tip_supporters);
                txtBody.setTextColor(Color.parseColor("#E6E6E6"));
            } else {
                itemView.setBackgroundResource(R.drawable.bg_pk_live_tip_ai);
                txtBody.setTextColor(Color.parseColor("#BDBDBD"));
            }
            imgIcon.setImageResource(icon);
            txtTitle.setText(model.getTitle() != null ? model.getTitle() : "");
            txtTitle.setTextColor(model.getTitleColor() != 0 ? model.getTitleColor() : Color.WHITE);
            txtBody.setText(model.getBody() != null ? model.getBody() : "");
        }
    }

    static class JoinHolder extends RecyclerView.ViewHolder {
        private final TextView txtJoin;

        JoinHolder(@NonNull View itemView) {
            super(itemView);
            txtJoin = itemView.findViewById(R.id.txtJoinMessage);
        }

        void bind(PkLiveMessageModel model) {
            String prefix = model.getJoinPrefix() != null ? model.getJoinPrefix() : "";
            String user = model.getJoinUserName() != null ? model.getJoinUserName() : "";
            String suffix = model.getJoinSuffix() != null ? model.getJoinSuffix() : "";
            String full = prefix + user + suffix;
            SpannableString spannable = new SpannableString(full);
            if (!TextUtils.isEmpty(user)) {
                int start = prefix.length();
                int end = start + user.length();
                spannable.setSpan(
                        new ForegroundColorSpan(model.getJoinUserColor() != 0
                                ? model.getJoinUserColor()
                                : Color.parseColor("#FF5252")),
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            txtJoin.setText(spannable);
        }
    }

    static class CommentHolder extends RecyclerView.ViewHolder {
        private final TextView txtComment;

        CommentHolder(@NonNull View itemView) {
            super(itemView);
            txtComment = itemView.findViewById(R.id.txtCommentMessage);
        }

        void bind(PkLiveMessageModel model) {
            String name = model.getCommentUserName() != null ? model.getCommentUserName() : "";
            String message = model.getCommentMessage() != null ? model.getCommentMessage() : "";
            String namePart = TextUtils.isEmpty(name) ? "" : (name + ": ");
            String full = namePart + message;
            SpannableString spannable = new SpannableString(full);
            if (!TextUtils.isEmpty(namePart)) {
                spannable.setSpan(new ForegroundColorSpan(COMMENT_NAME_COLOR),
                        0, namePart.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new StyleSpan(Typeface.BOLD),
                        0, namePart.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (!TextUtils.isEmpty(message)) {
                spannable.setSpan(new ForegroundColorSpan(Color.WHITE),
                        namePart.length(), full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            txtComment.setText(spannable);
        }
    }

    static class GiftHolder extends RecyclerView.ViewHolder {
        private final TextView txtGiftMessage;
        private final ImageView imgGiftIcon;

        GiftHolder(@NonNull View itemView) {
            super(itemView);
            txtGiftMessage = itemView.findViewById(R.id.txtGiftMessage);
            imgGiftIcon = itemView.findViewById(R.id.imgGiftMessageIcon);
        }

        void bind(PkLiveMessageModel model) {
            String name = model.getGiftSenderName() != null ? model.getGiftSenderName() : "";
            String body = model.getGiftBody() != null ? model.getGiftBody() : "";
            String namePart = TextUtils.isEmpty(name) ? "" : (name + ": ");
            String full = namePart + body;
            SpannableString spannable = new SpannableString(full);
            if (!TextUtils.isEmpty(namePart)) {
                spannable.setSpan(new ForegroundColorSpan(COMMENT_NAME_COLOR),
                        0, namePart.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new StyleSpan(Typeface.BOLD),
                        0, namePart.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (!TextUtils.isEmpty(body)) {
                spannable.setSpan(new ForegroundColorSpan(Color.WHITE),
                        namePart.length(), full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            txtGiftMessage.setText(spannable);

            String iconUrl = model.getGiftIconUrl();
            Glide.with(imgGiftIcon.getContext())
                    .load(iconUrl)
                    .apply(new RequestOptions()
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .placeholder(R.drawable.gift)
                            .error(R.drawable.gift))
                    .into(imgGiftIcon);
        }
    }
}
