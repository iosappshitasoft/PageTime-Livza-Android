package com.app.pagetime.utils;

import android.content.Context;
import android.text.TextUtils;

import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.TermsResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TermsHelper {

    public static final String TERMS_TITLE = "terms_title";
    public static final String TERMS_DESCRIPTION = "terms_description";

    private TermsHelper() {
    }

    public static void prefetchTerms(Context context) {
        if (!NetworkReceiver.isConnected()) {
            return;
        }
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        apiInterface.getTerms().enqueue(new Callback<TermsResponse>() {
            @Override
            public void onResponse(Call<TermsResponse> call, Response<TermsResponse> response) {
                cacheTermsResponse(context, response.body());
            }

            @Override
            public void onFailure(Call<TermsResponse> call, Throwable t) {
            }
        });
    }

    public static void cacheTermsResponse(Context context, TermsResponse termsResponse) {
        if (termsResponse == null || !Constants.TAG_TRUE.equals(termsResponse.getStatus())) {
            return;
        }
        TermsResponse.Terms terms = termsResponse.getTerms();
        if (terms == null) {
            return;
        }
        String title = terms.getLocalizedTitle(context);
        String description = terms.getLocalizedDescription(context);
        if (!TextUtils.isEmpty(title)) {
            SharedPref.putString(TERMS_TITLE, title);
        }
        if (!TextUtils.isEmpty(description)) {
            SharedPref.putString(TERMS_DESCRIPTION, description);
        }
    }

    public static boolean hasCachedTerms() {
        return !TextUtils.isEmpty(SharedPref.getString(TERMS_DESCRIPTION, ""));
    }

    public static String getCachedTitle() {
        return SharedPref.getString(TERMS_TITLE, "");
    }

    public static String getCachedDescription() {
        return SharedPref.getString(TERMS_DESCRIPTION, "");
    }
}
