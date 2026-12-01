package com.cashgate.chobi.chobi;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cashgate.chobi.external.TimeAgo;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.textview.MaterialTextView;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.NotificationResponse;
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
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;


public class NotificationFragment extends Activity {

    private static final String TAG = NotificationFragment.class.getSimpleName();

    private ImageView btnBack;
    private TextView txtTitle;
    private TextView txtSubTitle;
    private ShimmerFrameLayout shimmerLayout;
    private ImageView btnSettings;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RelativeLayout nullLay;
    private ImageView nullImage;
    private TextView nullText;
    String deleted_status;
    private Context mContext;
    ApiInterface apiInterface;
    LinearLayoutManager mLayoutManager;
    NotificationAdapter notificationAdapter;
    boolean isLoading = true;
    int visibleItemCount, totalItemCount, firstVisibleItem, previousTotal, visibleThreshold = 20, currentPage = 0;
    ArrayList<NotificationResponse.Result> listNotification = new ArrayList<>();

    public NotificationFragment() {
    }
/*

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }
*/

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_notification);
        mContext=NotificationFragment.this;
        apiInterface = ApiClient.INSTANCE.getClient(mContext).create(ApiInterface.class);
        findViews();
        initView();
    }


  /*  @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_notification, container, false);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findViews(view);
        initView();
    }
*/
  private void findViews() {
      btnBack = findViewById(R.id.btnBack);
      shimmerLayout = findViewById(R.id.shimmerLayout);
      txtTitle = findViewById(R.id.txtTitle);
      txtSubTitle = findViewById(R.id.txtSubTitle);
      btnSettings = findViewById(R.id.btnSettings);
      recyclerView = findViewById(R.id.recyclerView);
      swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
      nullLay = findViewById(R.id.nullLay);
      nullImage = findViewById(R.id.nullImage);
      nullText = findViewById(R.id.nullText);
  }

    private void initView() {
        btnSettings.setVisibility(View.GONE);
        nullLay.setVisibility(View.GONE);
        shimmerLayout.setVisibility(View.GONE);
        Log.d(TAG, "initView: "+mContext.getString(R.string.message));
        Log.d(TAG, "initView: "+LocaleManager.getLanguageCode(NotificationFragment.this));
        if(LocaleManager.getLanguageCode(NotificationFragment.this).equalsIgnoreCase("ar")){
            txtTitle.setText("إشعار");
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
        btnBack.setVisibility(View.VISIBLE);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        recyclerView.setHasFixedSize(true);
        swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(mContext, R.color.colorPrimary));
        visibleThreshold = Constants.MAX_LIMIT;

        mLayoutManager = new LinearLayoutManager(mContext);
        recyclerView.setLayoutManager(mLayoutManager);
        notificationAdapter = new NotificationAdapter(mContext, listNotification);
        recyclerView.setAdapter(notificationAdapter);

        float horizontalMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, mContext.getResources().getDisplayMetrics());
        float verticalMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, mContext.getResources().getDisplayMetrics());

        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                int position = parent.getChildViewHolder(view).getAbsoluteAdapterPosition();
                int itemCount = state.getItemCount();
                outRect.top = (int) verticalMargin;
                if (position == (itemCount - 1)) {
                    outRect.bottom = (int) verticalMargin;
                } else {
                    outRect.bottom = 0;
                }
                outRect.left = (int) horizontalMargin;
                outRect.right = (int) horizontalMargin;
            }
        });

        swipeRefresh(true);
        swipeRefreshLayout.setOnRefreshListener(() -> swipeRefresh(true));
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(mContext, ChatFragment.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });
    }
    private void swipeRefresh(final boolean refresh) {
        swipeRefreshLayout.setRefreshing(refresh);
        if (refresh) {
            previousTotal = 0;
            currentPage = 0;
            totalItemCount = 0;
            visibleItemCount = 0;
            firstVisibleItem = 0;
            getNotificationData(currentPage);
        }
    }

    private void getNotificationData(int currentPage) {

        if (NetworkReceiver.isConnected()) {

            HashMap<String, String> map = new HashMap<>();

            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_TOKEN, GetSet.getAuthToken());
            map.put(Constants.TAG_LIMIT, "10");
            map.put(Constants.TAG_OFFSET, String.valueOf(currentPage));
//            Log.d(TAG, "getNotificationData: "+LocaleManager.isRTL());
            if (LocaleManager.isRTL()) {
                map.put(Constants.TAG_LANGUAGE_CODE, "ar");
            }else{
                map.put(Constants.TAG_LANGUAGE_CODE, "en");
            }
            Timber.d("getNotifications(: params=> %s", App.getGsonPrettyInstance().toJson(map));

            retrofit2.Call<NotificationResponse> call = apiInterface.getNotifications(map);
            call.enqueue(new Callback<NotificationResponse>() {
                @Override
                public void onResponse(@NotNull retrofit2.Call<NotificationResponse> call, @NotNull Response<NotificationResponse> response) {
                    swipeRefreshLayout.setRefreshing(false);
                    if (response.isSuccessful()) {
                        NotificationResponse getResponse = response.body();
//                        Timber.d("getNotifications response: %s", App.getGsonPrettyInstance().toJson(getResponse));
                        if (Objects.requireNonNull(getResponse).getStatus().equals(Constants.TAG_TRUE)) {

                            if (swipeRefreshLayout.isRefreshing() || currentPage == 0) {
                                listNotification.clear();
                            }

                            listNotification.addAll(getResponse.getResult());


                            if (swipeRefreshLayout.isRefreshing()) {
                                swipeRefresh(false);
                                notificationAdapter.notifyDataSetChanged();
                                isLoading = true;
                            } else {
                                notificationAdapter.notifyDataSetChanged();
                            }
                        } else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mContext).clearDB();
                            Intent logout = new Intent(mContext, MainActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                        setNullLay();
                    }
                }

                @Override
                public void onFailure
                        (@NotNull Call<NotificationResponse> call, @NotNull Throwable t) {
                    swipeRefreshLayout.setRefreshing(false);
                    call.cancel();
                    t.printStackTrace();
                }
            });
        } else {
            setNullLay();
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void setNullLay() {
        if (listNotification.size() == 0) {
            nullImage.setVisibility(View.VISIBLE);
            nullImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.no_notification));
            nullLay.setVisibility(View.VISIBLE);
            nullText.setText(R.string.notification_empty);
            recyclerView.setVisibility(View.GONE);
        } else {
            nullImage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            nullLay.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

        Context mContext;
        ArrayList<NotificationResponse.Result> listNotification;
        TimeAgo timeAgo;

        public NotificationAdapter(Context mContext, ArrayList<NotificationResponse.Result> listNotification) {
            this.mContext = mContext;
            this.listNotification = listNotification;
            timeAgo = new TimeAgo(mContext);
        }

        @NonNull
        @Override
        public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            return new NotificationViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_notification, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull NotificationViewHolder holder, int pos) {
            int position = holder.getAbsoluteAdapterPosition();
            Glide.with(NotificationFragment.this)
                    .load(listNotification.get(position).getUserImage())
                    .placeholder(R.drawable.default_profile_image)
                    .into(holder.profileImage);

            playGiftAnimation(listNotification.get(position).getIs_crown_url(),holder.itemView.getContext(),holder.svgaImageView2);

            holder.thumbNail.setVisibility(View.GONE);
            holder.thumbNail.setPadding(App.dpToPx(mContext, 5), App.dpToPx(mContext, 5), App.dpToPx(mContext, 5), App.dpToPx(mContext, 5));
            if (!listNotification.get(position).getType().equals("follow")) {
                holder.thumbNail.setVisibility(View.VISIBLE);
                holder.thumbNail.setPadding(App.dpToPx(mContext, 0), App.dpToPx(mContext, 0), App.dpToPx(mContext, 0), App.dpToPx(mContext, 0));
                Glide.with(NotificationFragment.this)
                        .load(listNotification.get(position).getVideoThumbnail())
                        .placeholder(R.drawable.video_placeholder)
                        .into(holder.thumbNail);
            }

            String[] name = listNotification.get(position).getUserName().split("_");
            deleted_status = listNotification.get(position).getDeleted_status();
            Log.d(TAG, "onBindViewHolderdelete: "+deleted_status);

            holder.userName.setText(name[0]);
            if (listNotification.get(position).getType().equals("like") ||
                    listNotification.get(position).getType().equals("gift") ||
                    listNotification.get(position).getType().equals("comment")) {
//                String sourceString = <"<b>"> + listNotification.get(position).getVideo_description() + "</b> ";


//                holder.comment.setText(listNotification.get(position).getMessage() +  " " + listNotification.get(position).getVideo_description());
                holder.comment.setText(getStyledText(listNotification.get(position).getMessage(), listNotification.get(position).getVideo_description(), " "));
            } else holder.comment.setText(listNotification.get(position).getMessage());

            holder.time.setText(AppUtils.getTimeAgo(mContext, listNotification.get(position).getTime()));

        }

        @NonNull
        public SpannableStringBuilder getStyledText(@NonNull String normalText,
                                                    @NonNull String boldText,
                                                    @NonNull String delimiter) {
            SpannableStringBuilder sb = new SpannableStringBuilder();
            if (TextUtils.isEmpty(normalText)) return sb;

            if (!TextUtils.isEmpty(boldText)) {
                sb.append(normalText).append(delimiter).append(boldText);
                final int start = normalText.length() + delimiter.length();
                final int end = start + boldText.length();
                final StyleSpan span = new StyleSpan(Typeface.BOLD);
                sb.setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                sb.append(normalText);
            }
            return sb;
        }

        @Override
        public int getItemCount() {
            return listNotification.size();
        }

        public class NotificationViewHolder extends RecyclerView.ViewHolder {

            RoundedImageView profileImage;
            SVGAImageView svgaImageView2;
            RoundedImageView thumbNail;
            LinearLayout notificationDetailLayout;
            MaterialTextView userName, comment, time;


            public NotificationViewHolder(@NonNull View itemView) {
                super(itemView);
                profileImage = itemView.findViewById(R.id.profileImage);
                thumbNail = itemView.findViewById(R.id.thumbNail);
                notificationDetailLayout = itemView.findViewById(R.id.notificationDetailLayout);
                userName = itemView.findViewById(R.id.userName);
                comment = itemView.findViewById(R.id.comment);
                time = itemView.findViewById(R.id.time);
                svgaImageView2 = itemView.findViewById(R.id.svgaImage);

                //For Arabic addon
                if (LocaleManager.getLanguageCode(mContext).equalsIgnoreCase("ar")) {
                    LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    llp.setMargins(50, 0, 0, 0); // llp.setMargins(left, top, right, bottom);
                    userName.setLayoutParams(llp);
                }

                thumbNail.setOnClickListener(v -> {
                    App.preventMultipleClick(thumbNail);

                    if (listNotification.get(getAbsoluteAdapterPosition()).getType().equals("comment") ||
                            listNotification.get(getAbsoluteAdapterPosition()).getType().equals("mention")) {
                        Intent intent = new Intent(mContext, SingleVideoActivity.class);
                        intent.putExtra(Constants.TAG_VIDEO_ID, listNotification.get(getAbsoluteAdapterPosition()).getVideoId());
                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAbsoluteAdapterPosition()).getVideoThumbnail());
                        intent.putExtra(Constants.TAG_COMMENT_OPEN, Constants.TAG_COMMENT_OPEN);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                        startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);
                    } else if (listNotification.get(getAbsoluteAdapterPosition()).getType().equals("follow")) {
                        Intent profile = new Intent(mContext, OthersProfileActivity.class);
                        profile.putExtra(Constants.TAG_USER_ID, listNotification.get(getAbsoluteAdapterPosition()).getUserId());
                        profile.putExtra(Constants.TAG_USER_IMAGE, listNotification.get(getAbsoluteAdapterPosition()).getUserImage());
                        startActivity(profile);
                    } else {
                        Intent intent = new Intent(mContext, SingleVideoActivity.class);
                        intent.putExtra(Constants.TAG_VIDEO_ID, listNotification.get(getAbsoluteAdapterPosition()).getVideoId());
                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAbsoluteAdapterPosition()).getVideoThumbnail());
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                        startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);
                    }

                });

                profileImage.setOnClickListener(v -> {
                    if (listNotification.get(getAbsoluteAdapterPosition()).getDeleted_status().equals("0")){
                        App.preventMultipleClick(profileImage);
                        otherProfileActivity();
                    }else{
                        opendeleteDialog();
                    }
                });

                userName.setOnClickListener(v -> {
                    if (listNotification.get(getAbsoluteAdapterPosition()).getDeleted_status().equals("0")){
                        App.preventMultipleClick(userName);
                        otherProfileActivity();
                    }else{
                        opendeleteDialog();
                    }

                });

                comment.setOnClickListener(v -> {
                    if (listNotification.get(getAbsoluteAdapterPosition()).getDeleted_status().equals("0")){
                        App.preventMultipleClick(comment);
                        otherProfileActivity();
                    }else{
                        if (listNotification.get(getAbsoluteAdapterPosition()).getType().equals("comment") ||
                                listNotification.get(getAbsoluteAdapterPosition()).getType().equals("mention")) {
                            Intent intent = new Intent(mContext, SingleVideoActivity.class);
                            intent.putExtra(Constants.TAG_VIDEO_ID, listNotification.get(getAbsoluteAdapterPosition()).getVideoId());
                            intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAbsoluteAdapterPosition()).getVideoThumbnail());
                            intent.putExtra(Constants.TAG_COMMENT_OPEN, Constants.TAG_COMMENT_OPEN);
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                            startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);
                        } else if (listNotification.get(getAbsoluteAdapterPosition()).getType().equals("follow")) {
                            Intent profile = new Intent(mContext, OthersProfileActivity.class);
                            profile.putExtra(Constants.TAG_USER_ID, listNotification.get(getAbsoluteAdapterPosition()).getUserId());
                            profile.putExtra(Constants.TAG_USER_IMAGE, listNotification.get(getAbsoluteAdapterPosition()).getUserImage());
                            startActivity(profile);
                        } else {
                            Intent intent = new Intent(mContext, SingleVideoActivity.class);
                            intent.putExtra(Constants.TAG_VIDEO_ID, listNotification.get(getAbsoluteAdapterPosition()).getVideoId());
                            intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAbsoluteAdapterPosition()).getVideoThumbnail());
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                            startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);
                        }
                    }
                    /*Intent intent = new Intent(context, SingleVideoActivity.class);
                    intent.putExtra(Constants.TAG_VIDEO_ID, listNotification.get(getAdapterPosition()).getVideoId());
                    intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, listNotification.get(getAdapterPosition()).getVideoThumbnail());
                    if (listNotification.get(getAdapterPosition()).getType().equals("comment") ||
                            listNotification.get(getAdapterPosition()).getType().equals("mention")) {
                        intent.putExtra(Constants.TAG_COMMENT_OPEN, Constants.TAG_COMMENT_OPEN);
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                    } else {
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                    }
                    startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY);*/

                });


            }

            private void opendeleteDialog() {
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                builder.setMessage(getString(R.string.notification_del_acc));
                builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
       /* builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });*/
                AlertDialog dialog = builder.create();
                dialog.show();
                dialog.setCancelable(false);
                Typeface typeface = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    typeface = getResources().getFont(R.font.font_regular);
                } else {
                    typeface = ResourcesCompat.getFont(mContext, R.font.font_regular);
                }
                TextView textView = dialog.findViewById(android.R.id.message);
                textView.setTypeface(typeface);

                Button btn1 = dialog.findViewById(android.R.id.button1);
                btn1.setTypeface(typeface);

                Button btn2 = dialog.findViewById(android.R.id.button2);
                btn2.setTypeface(typeface);

            }

            public void otherProfileActivity() {
                Intent profile = new Intent(mContext, OthersProfileActivity.class);
                profile.putExtra(Constants.TAG_USER_ID, listNotification.get(getAbsoluteAdapterPosition()).getUserId());
                profile.putExtra(Constants.TAG_USER_IMAGE, listNotification.get(getAbsoluteAdapterPosition()).getUserImage());
                startActivity(profile);
            }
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