package com.cashgate.chobi.Zego.pkbattle.Adapter;

/*

public class MessageAdapter extends RecyclerView.Adapter<ViewHolder> {

    public final int VIEW_TYPE_JOIN = 0;
    public final int VIEW_TYPE_TEXT = 1;
    public final int VIEW_TYPE_GIFT = 2;
    public final int VIEW_TYPE_COHOST_ACCEPT = 3;
    public final int VIEW_TYPE_COHOST_REJECT = 4;
    public final int VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT = 5;

    ArrayList<HashMap<String, String>> commentList;
    Context context;
    String hostId, content = "";

    public MessageAdapter(Context context, ArrayList<HashMap<String, String>> commentList, String hostId) {
        this.commentList = commentList;
        this.context = context;
        this.hostId = hostId;
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (commentList.get(position) != null) {
            String type = "" + commentList.get(position).get(Constants.TAG_TYPE);
            switch (type) {
                case Constants.TAG_TEXT:
                    return VIEW_TYPE_TEXT;
                case StreamConstants.TAG_STREAM_JOINED:
                    return VIEW_TYPE_JOIN;
                case Constants.TAG_GIFT:
                    return VIEW_TYPE_GIFT;
                case Constants.TAG_HAND_RAISE:
                    return VIEW_TYPE_COHOST_ACCEPT;
                case Constants.TAG_HAND_RAISE_REJECT:
                    return VIEW_TYPE_COHOST_REJECT;
                case Constants.TAG_HAND_RAISE_ACCEPT:
                    return VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT;
            }
        }
        return VIEW_TYPE_TEXT;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_JOIN) {
            View itemView = LayoutInflater.from(parent.getContext()).inflate( R.layout.mls_item_user_join, parent, false);
            return new JoiningViewHolder(itemView);
        } else if (viewType == VIEW_TYPE_TEXT) {
            View view = LayoutInflater.from(parent.getContext()).inflate( R.layout.mls_item_comment_multihost, parent, false);
            return new MyViewHolder(view);
        }else if (viewType == VIEW_TYPE_GIFT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_item_live_gift_multiguest, parent, false);
            return new GiftViewHolder(view);
        }else if (viewType == VIEW_TYPE_COHOST_ACCEPT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request, parent, false);
            return new CohostRequestViewHolder(view);
        }else if (viewType == VIEW_TYPE_COHOST_REJECT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request, parent, false);
            return new CohostRequestRejectViewHolder(view);
        }else if (viewType == VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request, parent, false);
            return new CohostRequestAcceptSuccViewHolder(view);
        }
        return null;
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, int position) {

        if (viewHolder instanceof MyViewHolder) {
            final MyViewHolder holder = (MyViewHolder) viewHolder;
            final HashMap<String, String> map = commentList.get(position);

            if(map.get(Constants.TAG_USER_ID).equals(hostId)){
                holder.textviewhost.setVisibility(VISIBLE);
            }else {
                holder.textviewhost.setVisibility(GONE);
            }
            holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE));
            holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME));
            holder.itemLay.setVisibility(VISIBLE);

            holder.txtUserName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    // openFreindsProfileDialog(map.get(Constants.TAG_USER_ID));
                }
            });

            Glide.with(context)
                    .load(map.get(Constants.TAG_USER_IMAGE))
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image)
                    .into(holder.img_commenter);
        }
        else if (viewHolder instanceof JoiningViewHolder) {
            final JoiningViewHolder joinViewHolder = (JoiningViewHolder) viewHolder;
            final HashMap<String, String> map = commentList.get(position);

            if (com.app.chobi.helper.LocaleManager.isRTL()) {
                joinViewHolder.txt_joined_text.setText("انضم");
            }else{
                joinViewHolder.txt_joined_text.setText("Joined");
            }

            joinViewHolder.txtJoined.setText("@" + map.get(Constants.TAG_USER_NAME));
            joinViewHolder.itemLay.setVisibility(VISIBLE);

            joinViewHolder.txtJoined.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openFreindsProfileDialog(map.get(Constants.TAG_USER_ID));
                }
            });

        }
        else if (viewHolder instanceof GiftViewHolder) {
            final GiftViewHolder holder = (GiftViewHolder) viewHolder;
            final HashMap<String, String> map = commentList.get(position);
            //    Log.d(TAG,"GiftViewHolder   " + map.get(Constants.TAG_GIFT_ICON) );
            Glide.with(context)
                    .load( map.get(Constants.TAG_GIFT_ICON))
                    .error(R.drawable.gift)
                    .placeholder(R.drawable.gift)
                    .into(holder.giftImage);

            if (LocaleManager.isRTL()) {
                holder.giftImage.setTranslationX(AppUtils.dpToPx(context, 5));
            } else {
                holder.giftImage.setTranslationX(AppUtils.dpToPx(context, -5));
            }

            Glide.with(context)
                    .load(map.get(Constants.TAG_USER_IMAGE))
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image)
                    .into(holder.img_commenter);
            //  String userName = "@" + map.get(Constants.TAG_USER_NAME) + " " + getString(R.string.text_sent_new)  ;
            String userName = "@" + map.get(Constants.TAG_USER_NAME) + " ";
            String giftTitle = "\"" + map.get(Constants.TAG_GIFT_TITLE) + "\"";
            String content = "sent a " + giftTitle + " gift to " + map.get("selected_user_name");

            String count = map.get("gift_count");
            SpannableString word2 = new SpannableString(map.get("selected_user_name"));
            if (com.app.chobi.helper.LocaleManager.isRTL()) {
                if(count.equals("1")){
                    content = " أرسل أ " + giftTitle + " هدية ل " + map.get("selected_user_name");
                }else {
                    content = " أرسل أ " + count + " x " + giftTitle + " هدية ل " + map.get("selected_user_name");
                }
            }else{
                if(count.equals("1")){
                    content = "" + context.getString(R.string.text_sent) + " " + giftTitle + " " + context.getString(R.string.text_gift_to) + " " + map.get("selected_user_name");
                }else {
                    content = "" + context.getString(R.string.text_sent) + " " + count + " x " + giftTitle + " " + context.getString(R.string.text_gift_to) + " " + map.get("selected_user_name");
                }
            }

            holder.txtUserName.setText(userName);
            holder.txtGiftName.setText(content);
            holder.giftLay.setVisibility(VISIBLE);

            holder.txtUserName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openFreindsProfileDialog(map.get(Constants.TAG_GIFT_TO));
                }
            });

            holder.txtGiftName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openFreindsProfileDialog(map.get(Constants.TAG_GIFT_TO));
                }
            });

        }
        else if (viewHolder instanceof CohostRequestViewHolder) {

            //if user_type - host (host send a request)
            final CohostRequestViewHolder cohostViewHolder = (CohostRequestViewHolder) viewHolder;
            final HashMap<String, String> map = commentList.get(position);

            if (com.app.chobi.helper.LocaleManager.isRTL()) {
                cohostViewHolder.txt_content.setText(" أرسل طلبًا لتكون في "  + map.get(Constants.TAG_USER_NAME) +  " فيديو مباشر ");
                cohostViewHolder.txt_request_to_join.setText("طلب الانضمام");
            }else {
                cohostViewHolder.txt_content.setText(" " + context.getString(R.string.text_send_request) + map.get(Constants.TAG_USER_NAME) +  " " + context.getString(R.string.text_live_video));
            }
            cohostViewHolder.itemLay.setVisibility(VISIBLE);

            cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openFreindsProfileDialog(map.get("user_id"));
                }
            });

            Glide.with(context)
                    .load(map.get(Constants.TAG_USER_IMAGE))
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image)
                    .into(cohostViewHolder.likedImage);

            cohostViewHolder.txt_request_to_join.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //Accepted
                    //Rejected
                    if (com.app.chobi.helper.LocaleManager.isRTL()) {
                         if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase("قبلت")) {
                            //nothing to show
                        } else if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase("مرفوض")) {
                            //nothing to show
                        } else {
                            View bottomSheet = LayoutInflater.from(context).inflate(R.layout.mls_layout_cohost_accept_reject, null);
                            bottomDialogAccept = new BottomSheetDialog(context, R.style.Bottom_HashTagDialog); // Style here
                            bottomDialogAccept.setContentView(bottomSheet);
                            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                            bottomDialogAccept.show();
                            RoundedImageView likedImage = bottomSheet.findViewById(R.id.likedImage);
                            TextView txt_name = bottomSheet.findViewById(R.id.txt_name);
                            TextView txt_accept = bottomSheet.findViewById(R.id.txt_accept);
                            TextView txt_cancel = bottomSheet.findViewById(R.id.txt_cancel);
                            TextView text_req_tojoin = bottomSheet.findViewById(R.id.text_req_tojoin);

                            Glide.with(context).load(map.get(Constants.TAG_USER_IMAGE))
                                    .apply(RequestOptions.circleCropTransform())
                                    .thumbnail(0.5f)
                                    .error(R.drawable.default_profile_image)
                                    .transition(new DrawableTransitionOptions().crossFade())
                                    .into(likedImage);

                            text_req_tojoin.setText("طلب الانضمام");
                            txt_accept.setText("يقبل");
                            txt_cancel.setText("يلغي");
                            txt_name.setText(map.get(Constants.TAG_USER_NAME));

                            txt_cancel.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    bottomDialogAccept.dismiss();
                                    cohostViewHolder.txt_request_to_join.setText("مرفوض");
                                    notifyDataSetChanged();
                                    sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "reject", map.get(Constants.USER_TYPE), position + "");
                                }
                            });

                            txt_accept.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    bottomDialogAccept.dismiss();
                                    cohostViewHolder.txt_request_to_join.setText("قبلت");
                                    notifyDataSetChanged();
                                    sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "accept", map.get(Constants.USER_TYPE), position + "");
                                }
                            });

                        }
                    }else {
                        Log.e("test : " , cohostViewHolder.txt_request_to_join.getText().toString());
                        if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase(getString(R.string.text_accepted))) {
                            //nothing to show
                        } else if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase(getString(R.string.text_rejected))) {
                            //nothing to show
                        } else {
                            View bottomSheet = getLayoutInflater().inflate(R.layout.mls_layout_cohost_accept_reject, null);
                            bottomDialogAccept = new BottomSheetDialog(context, R.style.Bottom_HashTagDialog); // Style here
                            bottomDialogAccept.setContentView(bottomSheet);
                            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                            bottomDialogAccept.show();
                            RoundedImageView likedImage = bottomSheet.findViewById(R.id.likedImage);
                            TextView txt_name = bottomSheet.findViewById(R.id.txt_name);
                            TextView txt_accept = bottomSheet.findViewById(R.id.txt_accept);
                            TextView txt_cancel = bottomSheet.findViewById(R.id.txt_cancel);

                            Glide.with(context).load(map.get(Constants.TAG_USER_IMAGE))
                                    .apply(RequestOptions.circleCropTransform())
                                    .thumbnail(0.5f)
                                    .error(R.drawable.default_profile_image)
                                    .transition(new DrawableTransitionOptions().crossFade())
                                    .into(likedImage);

                            txt_name.setText(map.get(Constants.TAG_USER_NAME));

                            txt_cancel.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    bottomDialogAccept.dismiss();
                                    cohostViewHolder.txt_request_to_join.setText(getString(R.string.text_rejected));
                                    notifyDataSetChanged();
                                    sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "reject", map.get(Constants.USER_TYPE), position + "");
                                }
                            });

                            txt_accept.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    bottomDialogAccept.dismiss();
                                    cohostViewHolder.txt_request_to_join.setText(getString(R.string.text_accepted));
                                    notifyDataSetChanged();
                                    sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "accept", map.get(Constants.USER_TYPE), position + "");
                                }
                            });

                        }
                    }
                }
            });

        }
        else if (viewHolder instanceof CohostRequestRejectViewHolder) {
            final CohostRequestRejectViewHolder cohostViewHolder = (CohostRequestRejectViewHolder) viewHolder;
            final HashMap<String, String> map = commentList.get(position);
            cohostViewHolder.txt_request_to_join.setVisibility(GONE);
            if (com.app.chobi.helper.LocaleManager.isRTL()) {
                cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) +  " رفض طلبك ");
            }else {
                cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) +  " " + context.getString(R.string.text_rejected_your_request));
            }
            cohostViewHolder.itemLay.setVisibility(VISIBLE);

            cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openFreindsProfileDialog(map.get("user_id"));
                }
            });

        }
        else if (viewHolder instanceof CohostRequestAcceptSuccViewHolder) {
            final CohostRequestAcceptSuccViewHolder cohostViewHolder = (CohostRequestAcceptSuccViewHolder) viewHolder;
            final HashMap<String, String> map = commentList.get(position);
            cohostViewHolder.txt_request_to_join.setVisibility(GONE);
            if (com.app.chobi.helper.LocaleManager.isRTL()) {
                cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) + " قبل طلبك ");

            }else {
                cohostViewHolder.txt_content.setText(map.get(Constants.TAG_USER_NAME) + " " + context.getString(R.string.text_accepted_your_request));

            }
            cohostViewHolder.itemLay.setVisibility(VISIBLE);

            cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openFreindsProfileDialog(map.get("user_id"));
                }
            });

        }
    }

    public class JoiningViewHolder extends RecyclerView.ViewHolder {
        TextView txtJoined;
        LinearLayout itemLay;
        TextView txt_joined_text;

        public JoiningViewHolder(View view) {
            super(view);
            txtJoined = view.findViewById( R.id.txtJoined);
            itemLay = view.findViewById( R.id.itemLay);
            txt_joined_text = view.findViewById(R.id.txt_joined_text);

        }
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txtUserName)
        TextView txtUserName;
        @BindView(R.id.txtMessage)
        TextView txtMessage;
        @BindView(R.id.textviewhost)
        TextView textviewhost;
        @BindView(R.id.itemLay)
        RelativeLayout itemLay;
        @BindView(R.id.img_commenter)
        RoundedImageView img_commenter;

        public MyViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);
        }
    }

    public class GiftViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txtGiftName)
        TextView txtGiftName;
        @BindView(R.id.txtUserName)
        TextView txtUserName;
        @BindView(R.id.giftImage)
        ImageView giftImage;
        @BindView(R.id.giftLay)
        LinearLayout giftLay;
        @BindView(R.id.img_commenter)
        RoundedImageView img_commenter;

        public GiftViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);
        }
    }

    public class CohostRequestViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txt_content)
        TextView txt_content;
        @BindView(R.id.txt_request_to_join)
        TextView txt_request_to_join;
        @BindView(R.id.itemLay)
        LinearLayout itemLay;
        @BindView(R.id.likedImage)
        RoundedImageView likedImage;

        public CohostRequestViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);
        }
    }

    public class CohostRequestRejectViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txt_content)
        TextView txt_content;
        @BindView(R.id.txt_request_to_join)
        TextView txt_request_to_join;
        @BindView(R.id.itemLay)
        LinearLayout itemLay;

        public CohostRequestRejectViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);
        }
    }

    public class CohostRequestAcceptSuccViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txt_content)
        TextView txt_content;
        @BindView(R.id.txt_request_to_join)
        TextView txt_request_to_join;
        @BindView(R.id.itemLay)
        LinearLayout itemLay;

        public CohostRequestAcceptSuccViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);
        }
    }

}
*/
