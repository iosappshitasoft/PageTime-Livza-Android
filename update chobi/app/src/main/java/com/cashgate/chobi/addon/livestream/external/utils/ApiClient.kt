package com.cashgate.chobi.addon.livestream.external.utils

import android.util.Log
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.api.TokenAuthendicatior
import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2025 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 10/03/25.
 * cashgate-chobi-android project.
 */

object ApiClient {


    private
    const val HTTP_TIMEOUT_MS: Int = 10000

    fun getUploadClient(): Retrofit {
            val httpClient = OkHttpClient.Builder()
                .callTimeout(60, TimeUnit.MINUTES)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(3, TimeUnit.MINUTES)
                .writeTimeout(3, TimeUnit.MINUTES).build()

            val uploadRetrofit = Retrofit.Builder()
                .client(httpClient)
                .baseUrl(Constants.API_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

        return uploadRetrofit
    }

    @JvmStatic
    fun getClient(): Retrofit {

        val certifyPinner = CertificatePinner.Builder()
            .add(Constants.DOMAIN, Constants.DOMAIN_CERTIFICATE)
            .build()
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        val client =
            OkHttpClient.Builder() //                    .certificatePinner(certifyPinner)
                .connectTimeout(HTTP_TIMEOUT_MS.toLong(), TimeUnit.MILLISECONDS)
                .readTimeout(HTTP_TIMEOUT_MS.toLong(), TimeUnit.MILLISECONDS)
                .addInterceptor(logging)
                .addInterceptor(UserAgentInterceptor())
                .authenticator(TokenAuthendicatior()) // Add JWT Authenticator
                .addNetworkInterceptor(Interceptor { chain ->
                    val original = chain.request()
                    val requestBuilder = original.newBuilder()
                        .addHeader(
                            com.cashgate.chobi.utils.Constants.TAG_AUTHORIZATION,
                            if (GetSet.getAuthToken() != null) GetSet.getAuthToken() else ""
                        )
                        .addHeader("Connection", "close")
                        .addHeader(
                            com.cashgate.chobi.utils.Constants.TAG_USER_ID,
                            if (GetSet.getUserId() != null) GetSet.getUserId() else ""
                        )

                    Timber.tag("TAG").i("getClient: %s", "-" + GetSet.getAuthToken())
                    Log.d("TAG", "intercept_userId: " + GetSet.getUserId())

                    val request = requestBuilder.build()
                    chain.proceed(request)
                })
                .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.API_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit
    }
}