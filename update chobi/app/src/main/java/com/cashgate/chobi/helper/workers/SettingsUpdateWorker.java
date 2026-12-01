package com.cashgate.chobi.helper.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.concurrent.futures.CallbackToFutureAdapter;
import androidx.work.Data;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;

import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class SettingsUpdateWorker extends ListenableWorker {
    private static final String TAG = SettingsUpdateWorker.class.getSimpleName();
    private Context context;

    public SettingsUpdateWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params) {
        super(context, params);
        this.context = context;
    }

    @Override
    public ListenableFuture<Result> startWork() {
        // Do the work here--in this case, download the file.
        ApiInterface apiInterface = ApiClient.INSTANCE.getClient(context).create(ApiInterface.class);
        String requestData = getInputData().getString(Constants.TAG_PROFILE_DATA);
        Timber.tag(TAG).d("startWork: %s", requestData);
        ProfileRequest request = new Gson().fromJson(requestData, ProfileRequest.class);
        request.setUserId(GetSet.getUserId());
        request.setProfileId(GetSet.getUserId());
//        Timber.d("updateSettings: %s", new Gson().toJson(request));

        return CallbackToFutureAdapter.getFuture(completer -> {
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {


                    try{
                        ProfileResponse profile = response.body();
                        if (profile.getStatus().equals(Constants.TAG_TRUE)) {
//                        Timber.d("updateSettings: %s", new Gson().toJson(profile));
                            completer.set(Result.success(createOutputData(new Gson().toJson(profile))));
                        }
                    }catch(NullPointerException e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    call.cancel();
                    t.getMessage();
                    setError(completer);
                }
            });
            // Indicate whether the work finished successfully with the Result
            return completer;
        });
    }

    private Data createOutputData(String filePath) {
        Data.Builder builder = new Data.Builder();
        builder.putString(Constants.TAG_PROFILE_DATA, filePath);
        return builder.build();
    }

    private void setError(CallbackToFutureAdapter.Completer<Result> completer) {
        completer.set(Result.failure(Data.EMPTY));
    }

}