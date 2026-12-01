package com.cashgate.chobi.chobi.home;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.BaseFragmentActivity;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.chobi.PrimeActivity;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiCallback;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.api.CommonApi;
import com.cashgate.chobi.utils.api.ReportApiCallback;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.chobi.Video.PostVideoActivity;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.PermissionsUtils;
import com.cashgate.chobi.helper.workers.FFmpegVideoDownloadWorker;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.HomeResponse;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class HomeBottomDialog extends BaseFragmentActivity implements ReportApiCallback {

    private static final String TAG = HomeBottomDialog.class.getSimpleName();
    private FragmentActivity mActivity;
    private BottomSheetDialog menuDialog, reportDialog;
    private LinearLayout shareLay, favLay, reportLay, blockLay, downloadLay, editLay, deleteLay;
    private TextView txtFav, txtReport, txtBlock, txtEdit, txtDownload;
    private HomeVideoAdapter.VideoAdapterListener adapterListener;
    private ApiInterface apiInterface = ApiClient.INSTANCE.getClient(mActivity).create(ApiInterface.class);
    ProgressDialog pdLoading;
    /*Report*/
    private ReportAdapter reportAdapter;
    private RecyclerView reportsView;
    private ImageView btnBack;
    private TextView txtTitle;

    public HomeBottomDialog(FragmentActivity mActivity) {
        this.mActivity = mActivity;
    }

    public void openMenu(ArrayList<HomeResponse.Result> mHomeApiResponse, int adapterPosition, HomeVideoAdapter.VideoAdapterListener listener) {
        this.adapterListener = listener;
        View sheetView = mActivity.getLayoutInflater().inflate(R.layout.bottmsheet_home_longpress, null);
        menuDialog = new BottomSheetDialog(mActivity, R.style.SimpleBottomDialog); // Style here
        menuDialog.setContentView(sheetView);

        shareLay = sheetView.findViewById(R.id.shareLay);
        blockLay = sheetView.findViewById(R.id.blockLay);
        favLay = sheetView.findViewById(R.id.favLay);
        txtFav = sheetView.findViewById(R.id.txtFav);
        reportLay = sheetView.findViewById(R.id.reportLay);
        txtReport = sheetView.findViewById(R.id.txtReport);
        txtBlock = sheetView.findViewById(R.id.txtBlock);
        downloadLay = sheetView.findViewById(R.id.downloadLay);
        txtDownload = sheetView.findViewById(R.id.txtDownload);
        deleteLay = sheetView.findViewById(R.id.deleteLay);
        editLay = sheetView.findViewById(R.id.editLay);
        txtEdit = sheetView.findViewById(R.id.txtEdit);

        pdLoading = new ProgressDialog(mActivity, R.style.CustomProgressDialog);
        pdLoading.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        pdLoading.setMessage(mActivity.getString(R.string.msg_please_wait));
        pdLoading.setCancelable(false);

        if (mHomeApiResponse.get(adapterPosition).getPublisherId().equals(GetSet.getUserId())) {
            favLay.setVisibility(View.GONE);
            reportLay.setVisibility(View.GONE);
            editLay.setVisibility(View.VISIBLE);
            deleteLay.setVisibility(View.VISIBLE);
        } else {
            editLay.setVisibility(View.GONE);
            deleteLay.setVisibility(View.GONE);
            favLay.setVisibility(View.GONE);
            reportLay.setVisibility(View.VISIBLE);
        }

        if (mHomeApiResponse.get(adapterPosition).getVideoIsFavorite())
            txtFav.setText(R.string.unFav);
        else txtFav.setText(R.string.addafav);

        if (mHomeApiResponse.get(adapterPosition).getIsVideoReported())
            txtReport.setText(R.string.unreported);
        else txtReport.setText(R.string.report_user);

        favLay.setOnClickListener(v -> favApi(mHomeApiResponse, adapterPosition, "video", adapterListener));

        reportLay.setOnClickListener(v -> {
            if (txtReport.getText().toString().trim().equalsIgnoreCase(mActivity.getResources().getString(R.string.report_user))) {
                adapterListener.setPlayback(false, adapterPosition, Constants.TAG_PLAYBACK);
                openReportDialog(mHomeApiResponse, adapterPosition, adapterListener);
            } else {
                sendReport(mHomeApiResponse, "getSelectedReport", false, adapterPosition);
            }
        });
       /* downloadLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (AdminData.downloadVideo) {
                    downloadUrl(mHomeApiResponse.get(adapterPosition).getPlaybackUrl());
                } else if (SharedPref.getString(SharedPref.IS_PREMIUM_MEMBER, "false").equals("true") || mHomeApiResponse.get(adapterPosition).getPublisherId().equals(GetSet.getUserId())) {
                    downloadUrl(mHomeApiResponse.get(adapterPosition).getPlaybackUrl());
                } else {
                    App.makeToast(mActivity.getApplicationContext().getString(R.string.prime_alert));
                    Intent intent = new Intent(mActivity, PrimeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    adapterListener.moveToIntent(intent);
                }
            }
        });*/

        downloadLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mHomeApiResponse.get(adapterPosition).getPublisherId().equals(GetSet.getUserId())){
                    //downloadUrl(mHomeApiResponse.get(adapterPosition).getPlaybackUrl());
                    downloadUrl(mHomeApiResponse.get(adapterPosition).getWatermarkfile());


                }
                else if (SharedPref.getString(SharedPref.IS_PREMIUM_MEMBER, "false").equals("true") || AdminData.downloadVideo) {
                    App.makeToast(mActivity.getApplicationContext().getString(R.string.prime_alert));
                    Intent intent = new Intent(mActivity, PrimeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    adapterListener.moveToIntent(intent);
                }
                else {
                    //downloadUrl(mHomeApiResponse.get(adapterPosition).getPlaybackUrl());
                    downloadUrl(mHomeApiResponse.get(adapterPosition).getWatermarkfile());


                }
            }
        });

        editLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mHomeApiResponse.get(adapterPosition).getPublisherId().equals(GetSet.getUserId())) {
                    Intent intent = new Intent(mActivity, PostVideoActivity.class);
                    intent.putExtra(Constants.TAG_VIDEO_ID, mHomeApiResponse.get(adapterPosition).getVideoId());
                    intent.putExtra(Constants.TAG_DESCRIPTION, mHomeApiResponse.get(adapterPosition).getVideoDescription());
                    intent.putExtra(Constants.TAG_PUBLISH_MODE, mHomeApiResponse.get(adapterPosition).getMode());
//                    intent.putExtra(Constants.TAG_COMMENT_MODE, mHomeApiResponse.get(adapterPosition).getComment_mode());
                    intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, mHomeApiResponse.get(adapterPosition).getStreamThumbnail());
                    intent.putExtra(Constants.TAG_VIDEO_PATH, mHomeApiResponse.get(adapterPosition).getPlaybackUrl());
                    intent.putExtra(Constants.TAG_AUDIOCATEGORY, mHomeApiResponse.get(adapterPosition).getAudioCategory());
                    intent.putExtra(Constants.TAG_USE_AUDIO, mHomeApiResponse.get(adapterPosition).getSoundtracks().isUseAudio());
                    intent.putExtra(Constants.TAG_EDIT, true);
                    adapterListener.moveToIntent(intent);
                    dismissMenuDialog();
                }
            }
        });

        deleteLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mHomeApiResponse.get(adapterPosition).getPublisherId().equals(GetSet.getUserId())) {
                    adapterListener.setPlayback(false, adapterPosition, Constants.TAG_PLAYBACK);
                    openDeleteDialog(mHomeApiResponse.get(adapterPosition).getVideoname(), adapterPosition);
                    Log.d(TAG, "onClick_getVideoname: "+mHomeApiResponse.get(adapterPosition).getVideoname());

                }
            }
        });

        shareLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(shareLay);
                shareVideoDialog(mHomeApiResponse.get(adapterPosition).getShareLink());
            }
        });

        menuDialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
            @SuppressLint("CutPasteId") View bottomSheet1 = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            BottomSheetBehavior.from(bottomSheet1).setState(BottomSheetBehavior.STATE_EXPANDED);
            BottomSheetBehavior.from(bottomSheet1).setSkipCollapsed(true);
            BottomSheetBehavior.from(bottomSheet1).setHideable(true);
        });

        menuDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet12 = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet12).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet12).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet12).setHideable(true);
            }
        });

        menuDialog.show();
    }

    private void downloadUrl(String url) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            downloadFile(url);
        }else{
            if (PermissionsUtils.checkStoragePermission(mActivity)) {
                downloadFile(url);
            } else {
                adapterListener.checkStoragePermissions();
            }
        }

    }

    private void openDeleteDialog(String videoId, int adapterPos) {
        final Dialog dialog = new Dialog(mActivity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.default_popup);
        dialog.getWindow().setLayout(mActivity.getResources().getDisplayMetrics().widthPixels * 90 / 100, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        TextView title = dialog.findViewById(R.id.title);
        // TextView txtDescription = dialog.findViewById(R.id.txtDescription);
        TextView yes = dialog.findViewById(R.id.yes);
        TextView no = dialog.findViewById(R.id.no);
        yes.setText(mActivity.getString(R.string.yes));
        no.setText(mActivity.getString(R.string.no));
        title.setText(mActivity.getString(R.string.delete_this_video));
        //   txtDescription.setVisibility(View.VISIBLE);
        title.setVisibility(View.VISIBLE);
        //   txtDescription.setText(mActivity.getString(R.string.delete_video_description));

        yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissMenuDialog();
                deleteVideo(videoId);
                dialog.dismiss();
            }
        });

        no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adapterListener.setPlayback(true, adapterPos, Constants.TAG_PLAYBACK);
                dialog.dismiss();
            }
        });

        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialogInterface) {
                adapterListener.setPlayback(true, adapterPos, Constants.TAG_PLAYBACK);
            }
        });
        dialog.show();

    }

    private void deleteVideo(String videoId) {
        if (NetworkReceiver.isConnected()) {
            showProgressDialog();
            Call<Map<String, String>> call = apiInterface.deleteVideoId(GetSet.getUserId(), videoId);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        Map<String, String> reportResponse = response.body();
                        if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            adapterListener.setVideoDeleted(true, videoId);
                            App.makeToast(mActivity.getString(R.string.video_deleted_successfully));
                            dismissProgressDialog();
                        } else
                            App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                    } else {
                        App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                    }

                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    call.cancel();
                    App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                }
            });
        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void showProgressDialog() {
        if (pdLoading != null && !pdLoading.isShowing()) pdLoading.show();
    }

    private void dismissProgressDialog() {
        if (pdLoading != null && pdLoading.isShowing()) pdLoading.dismiss();
    }

    private void dismissMenuDialog() {
        if (menuDialog != null && menuDialog.isShowing()) menuDialog.dismiss();
    }

    private void favApi(ArrayList<HomeResponse.Result> mHomeApiResponse, int adapterPosition, String type, HomeVideoAdapter.VideoAdapterListener adapterListener) {
        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_TOKEN, GetSet.getAuthToken());
            map.put(Constants.TAG_ADDIDTOFAV, mHomeApiResponse.get(adapterPosition).getVideoId());
            map.put(Constants.TAG_FAV_TYPE, type);
            Timber.d("sendReport: %s", new Gson().toJson(map));

            Call<Map<String, String>> call = apiInterface.setFav(map);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        Map<String, String> reportResponse = response.body();
                        if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            if (reportResponse.get(Constants.TAG_MESSAGE).equals(Constants.TAG_UNN_FAV)) {
                                adapterListener.setFavourite(false, mHomeApiResponse, adapterPosition);
                                App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.add_fav_video_removed), mActivity.getApplicationContext().getResources().getColor(R.color.colorBlack));
                            } else {
                                adapterListener.setFavourite(true, mHomeApiResponse, adapterPosition);
                                App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.add_fav_video_success), mActivity.getApplicationContext().getResources().getColor(R.color.color_green));
                            }
                            if (menuDialog.isShowing()) {
                                menuDialog.dismiss();
                            }
                        } else if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast("Account is block");
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(mActivity).clearDB();
                            Intent logout = new Intent(mActivity, LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mActivity.startActivity(logout);
                        }
                        else
                            App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                    } else {
                        App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                    }

                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    call.cancel();
                    App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                }
            });
        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void downloadFile(String playbackUrl) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            menuDialog.dismiss();
            Toasty.success(mActivity.getApplicationContext(), mActivity.getString(R.string.video_will_save_in_gallery)).show();
            Data.Builder builder = new Data.Builder();
            builder.putString(Constants.TAG_URL, playbackUrl);
            OneTimeWorkRequest mergeWorkRequest = new OneTimeWorkRequest.Builder(FFmpegVideoDownloadWorker.class)
                    .setConstraints(new Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build())
                    .setInputData(builder.build())
                    .build();
            WorkManager workManager = WorkManager.getInstance(mActivity);
            workManager.enqueue(mergeWorkRequest);
            workManager.getWorkInfoByIdLiveData(mergeWorkRequest.getId()).observe(mActivity, workInfo -> {
                if (workInfo.getState().isFinished()) {
                    if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {

                        String filePath = workInfo.getOutputData().getString(Constants.TAG_FILE_PATH);
//                                    String duration = workInfo.getOutputData().getString(Constants.TAG_AUDIO_DURATION);
                        Timber.tag(TAG).d("downloadFile: %s", filePath);
//                        Toasty.success(mActivity.getApplicationContext(), mActivity.getString(R.string.video_saved_to_gallery)).show();
                    }
                }
            });
        }else{
            if (PermissionsUtils.checkStoragePermission(mActivity)) {
                menuDialog.dismiss();
                Toasty.success(mActivity.getApplicationContext(), mActivity.getString(R.string.video_will_save_in_gallery)).show();
                Data.Builder builder = new Data.Builder();
                builder.putString(Constants.TAG_URL, playbackUrl);
                OneTimeWorkRequest mergeWorkRequest = new OneTimeWorkRequest.Builder(FFmpegVideoDownloadWorker.class)
                        .setConstraints(new Constraints.Builder()
                                .setRequiredNetworkType(NetworkType.CONNECTED)
                                .build())
                        .setInputData(builder.build())
                        .build();
                WorkManager workManager = WorkManager.getInstance(mActivity);
                workManager.enqueue(mergeWorkRequest);
                workManager.getWorkInfoByIdLiveData(mergeWorkRequest.getId()).observe(mActivity, workInfo -> {
                    if (workInfo.getState().isFinished()) {
                        if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {

                            String filePath = workInfo.getOutputData().getString(Constants.TAG_FILE_PATH);
//                                    String duration = workInfo.getOutputData().getString(Constants.TAG_AUDIO_DURATION);
                            Timber.tag(TAG).d("downloadFile: %s", filePath);
//                        Toasty.success(mActivity.getApplicationContext(), mActivity.getString(R.string.video_saved_to_gallery)).show();
                        }
                    }
                });
            }
        }

    }


    private void openReportDialog(ArrayList<HomeResponse.Result> mHomeApiResponse, int adapterPosition, HomeVideoAdapter.VideoAdapterListener adapterListener) {
        View bottomSheet = mActivity.getLayoutInflater().inflate(R.layout.bottom_sheet_report, null);
        reportDialog = new BottomSheetDialog(mActivity, R.style.Bottom_ReportDialog); // Style here
        reportDialog.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
        WindowManager.LayoutParams params = reportDialog.getWindow().getAttributes();
        params.x = 0;
        reportDialog.getWindow().setAttributes(params);
        bottomSheet.requestLayout();
        reportsView = bottomSheet.findViewById(R.id.reportView);
        btnBack = bottomSheet.findViewById(R.id.btnBack);
        txtTitle = bottomSheet.findViewById(R.id.txtTitle);

        btnBack.setVisibility(View.GONE);
        txtTitle.setVisibility(View.GONE);
        txtTitle.setText(R.string.report_user);

        btnBack.setOnClickListener(v -> {
            adapterListener.setPlayback(true, adapterPosition, Constants.TAG_PLAYBACK);
            reportDialog.dismiss();
        });

        reportDialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
            @SuppressLint("CutPasteId") View bottomSheet1 = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            BottomSheetBehavior.from(bottomSheet1).setState(BottomSheetBehavior.STATE_EXPANDED);
            BottomSheetBehavior.from(bottomSheet1).setSkipCollapsed(true);
            BottomSheetBehavior.from(bottomSheet1).setHideable(true);
        });

        reportDialog.setOnDismissListener(dialogInterface -> {
            BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
            View bottomSheet12 = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            BottomSheetBehavior.from(bottomSheet12).setState(BottomSheetBehavior.STATE_COLLAPSED);
            BottomSheetBehavior.from(bottomSheet12).setSkipCollapsed(true);
            BottomSheetBehavior.from(bottomSheet12).setHideable(true);
            adapterListener.setPlayback(true, adapterPosition, Constants.TAG_PLAYBACK);
        });

        loadReports(mHomeApiResponse, adapterPosition);
    }

    private void loadReports(ArrayList<HomeResponse.Result> mHomeApiResponse, int adapterPosition) {
        reportAdapter = new ReportAdapter(mActivity, AdminData.reportList, mHomeApiResponse.get(adapterPosition).getVideoname(), adapterPosition, this);
        reportsView.setLayoutManager(new LinearLayoutManager(mActivity.getApplicationContext()));
        reportsView.setAdapter(reportAdapter);
        reportAdapter.notifyDataSetChanged();
        reportDialog.show();
    }

    @Override
    public void onResponse(Object apiResponse, int adapterPosition) {
        updateReportResponse(apiResponse, adapterPosition);
    }

    private void updateReportResponse(Object apiResponse, int adapterPosition) {
        Response<Map<String, String>> response = (Response<Map<String, String>>) apiResponse;
        if (response.isSuccessful()) {
            Map<String, String> reportResponse = response.body();
            if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                if (reportResponse.get(Constants.TAG_MESSAGE).equals("Reported successfully")) {
                    if (LocaleManager.isRTL()){
                        App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.reportt_success_alert), mActivity.getApplicationContext().getResources().getColor(R.color.color_green));
                    }else{
                        App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.report_success_alert), mActivity.getApplicationContext().getResources().getColor(R.color.color_green));

                    }
                    adapterListener.setVideoReport(true, adapterPosition);
//                    adapterListener.setPlayback(true, adapterPosition, Constants.TAG_PLAYBACK);
                } else if (reportResponse.get(Constants.TAG_MESSAGE).equals("Report Undo successfully")) {
                    if(LocaleManager.isRTL()){
                        App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.undo_reportt_successfully), mActivity.getApplicationContext().getResources().getColor(R.color.colorBlack));

                    }else{
                        App.dialog(mActivity, "", mActivity.getApplicationContext().getResources().getString(R.string.undo_report_successfully), mActivity.getApplicationContext().getResources().getColor(R.color.colorBlack));

                    }
                    adapterListener.setVideoReport(false, adapterPosition);
                }

                if (reportDialog != null && reportDialog.isShowing())
                    reportDialog.dismiss();

                if (menuDialog.isShowing())
                    menuDialog.dismiss();
            } else if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                App.makeToast("Account is block");
                GetSet.reset();
                SharedPref.clearAll();
                DBHelper.getInstance(mActivity).clearDB();
                Intent logout = new Intent(mActivity, LoginActivity.class);
                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                mActivity.startActivity(logout);
            }
            else
                App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
        } else {
            App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
        }
    }

    @Override
    public void onFailure(Throwable t, int adapterPosition) {
        App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
    }

    private void sendReport(ArrayList<HomeResponse.Result> mHomeApiResponse, String title, boolean report, int adapterPosition) {
        if (NetworkReceiver.isConnected()) {
            CommonApi.reportVideo(mActivity,mHomeApiResponse.get(adapterPosition).getVideoname(), title, report, new ApiCallback() {
                @Override
                public void onResponse(Object response) {
                    updateReportResponse(response, adapterPosition);
                }

                @Override
                public void onFailure(Throwable t) {
                    Timber.e("sendReport: %s", t.getMessage());
                    App.makeToast(mActivity.getApplicationContext().getString(R.string.something_went_wrong));
                }
            });
        } else {
            Toasty.error(mActivity.getApplicationContext(), mActivity.getApplicationContext().getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void shareVideoDialog(String link) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, link);
        mActivity.startActivity(Intent.createChooser(intent, mActivity.getString(R.string.share_link)));
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }
}
