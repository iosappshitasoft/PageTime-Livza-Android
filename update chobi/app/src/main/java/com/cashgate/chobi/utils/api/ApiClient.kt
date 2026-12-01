package com.cashgate.chobi.utils.api

import android.content.Context
import android.util.Log
import com.cashgate.chobi.addon.livestream.external.utils.Constants
import com.cashgate.chobi.addon.livestream.external.utils.UserAgentInterceptor
import com.cashgate.chobi.model.GetSet
import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import kotlin.jvm.JvmOverloads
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
    private val TAG: String = ApiClient::class.java.simpleName

    private const val HTTP_TIMEOUT_MS = 60000
    private const val HTTP_READ_TIMEOUT = 60000

        /*
               public static Retrofit getClient() {

                   if (retrofit == null) {

                       HttpLoggingInterceptor logging = new HttpLoggingInterceptor(*/
        fun getUploadClient():Retrofit {

                val certifyPinner = CertificatePinner.Builder()
                    .add(Constants.DOMAIN, Constants.DOMAIN_CERTIFICATE).build()
                val logging = HttpLoggingInterceptor()
                logging.level = HttpLoggingInterceptor.Level.BASIC

                val client =
                    OkHttpClient.Builder() //                    .certificatePinner(certifyPinner)
                        .connectTimeout(2, TimeUnit.MINUTES)
                        .readTimeout(2, TimeUnit.MINUTES)
                        .addInterceptor(logging).addInterceptor(UserAgentInterceptor())
                        .authenticator(TokenAuthendicatior()) // Add JWT Authenticator
                        .addNetworkInterceptor(Interceptor { chain ->
                            var request: Request? = null
                            val original = chain.request()
                            // Request customization: add request headers
                            val requestBuilder = original.newBuilder().addHeader(com.cashgate.chobi.utils.Constants.TAG_AUTHORIZATION,
                            if (GetSet.getAuthToken() != null) GetSet.getAuthToken() else "").addHeader(com.cashgate.chobi.utils.Constants.TAG_USER_ID,
                                if (com.cashgate.chobi.model.GetSet.getUserId() != null) com.cashgate.chobi.model.GetSet.getUserId()
                                else "")


                            //       Timber.tag(TAG).i("InterceptToken: %s", "-" + GetSet.getAuthToken());
                            Log.d(TAG, "intercept_Token: " + GetSet.getAuthToken())
                            Log.d(TAG, "intercept_userId: " + GetSet.getUserId())
                            request = requestBuilder.build()
                            chain.proceed(request)
                        })
                        .build()

               val uploadRetrofit = Retrofit.Builder()
                    .baseUrl(com.cashgate.chobi.utils.Constants.API_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

            return uploadRetrofit
        }

    @JvmOverloads
    fun getClient(context: Context? = null): Retrofit =
        buildRetrofit(context, HttpLoggingInterceptor.Level.BODY)

    /**
     * Same stack as [getClient] but without BODY logging — avoids copying huge JSON (e.g. getfilters)
     * through the logging interceptor and logcat.
     */
    @JvmOverloads
    fun getLightClient(context: Context? = null): Retrofit =
        buildRetrofit(context, HttpLoggingInterceptor.Level.NONE)

    private fun buildRetrofit(context: Context?, logLevel: HttpLoggingInterceptor.Level): Retrofit {
        val logging = HttpLoggingInterceptor()
        logging.level = logLevel

        val client =
            OkHttpClient.Builder()
                .connectTimeout(HTTP_TIMEOUT_MS.toLong(), TimeUnit.MILLISECONDS)
                .readTimeout(HTTP_READ_TIMEOUT.toLong(), TimeUnit.MILLISECONDS)
                .addInterceptor(logging)
                .addInterceptor(UserAgentInterceptor())
                .authenticator(TokenAuthendicatior(context))
                .addNetworkInterceptor(Interceptor { chain ->
                    val original = chain.request()
                    val requestBuilder = original.newBuilder()
                        .addHeader(
                            com.cashgate.chobi.utils.Constants.TAG_AUTHORIZATION,
                            if (GetSet.getAuthToken() != null) GetSet.getAuthToken() else ""
                        )
                        .addHeader(
                            com.cashgate.chobi.utils.Constants.TAG_USER_ID,
                            if (GetSet.getUserId() != null) GetSet.getUserId() else ""
                        )
                        .addHeader("Connection", "close")

                    if (logLevel != HttpLoggingInterceptor.Level.NONE) {
                        Timber.tag(TAG).i("getClient: %s", "-" + GetSet.getAuthToken())
                        Log.d(TAG, "intercept_userId: " + GetSet.getUserId())
                        Log.d(TAG, "intercept_userId: " + GetSet.getAuthToken())
                    }

                    val request = requestBuilder.build()
                    chain.proceed(request)
                })
                .build()

        return Retrofit.Builder()
            .baseUrl(com.cashgate.chobi.utils.Constants.API_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}