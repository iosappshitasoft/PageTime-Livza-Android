package com.cashgate.chobi.Zego.liveaudioroom

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log

class NetworkChangeListener(
    context: Context,
    private val callback: NetworkChangeCallback
) {

    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            super.onAvailable(network)
            Log.d("NetworkChangeListener", "Network Available")
            callback.onNetworkAvailable()
        }

        override fun onLost(network: Network) {
            super.onLost(network)
            Log.d("NetworkChangeListener", "Network Lost")
            callback.onNetworkLost()
        }
    }

    fun startListening() {
        val request = NetworkRequest.Builder().build()
        connectivityManager.registerNetworkCallback(request, networkCallback)
    }

    fun stopListening() {
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}

interface NetworkChangeCallback {
    fun onNetworkAvailable()
    fun onNetworkLost()
}
