package com.cashgate.chobi.chobi

import android.annotation.SuppressLint
import android.content.Context

object AuthUser {
        @JvmStatic
        fun connectInstagram(scopes: List<String> = listOf(), listener: AuthData.AuthCallback) {
            AuthDataHolder.getInstance().instagramAuthData = AuthData(scopes, listener)
            InstagramAuthActivity.start(Initializer.context)
        }

        @JvmStatic
        fun disconnectInstagram() {
            AuthDataHolder.getInstance().instagramAuthData = null
            CookiesUtils.clearCookies(Initializer.context)
        }

}


@SuppressLint("StaticFieldLeak")
object Initializer {
    lateinit var context: Context
}