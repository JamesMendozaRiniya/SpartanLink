
package com.example.spartanlink.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class ConnectivityObserver(context: Context) {

    private val manager = context.applicationContext
        .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private fun hasInternet(caps: NetworkCapabilities?): Boolean {
        return caps?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true &&
                caps.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                )
    }

    private fun isOnlineNow(): Boolean {
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network)
        return hasInternet(capabilities)
    }

    fun observe(): Flow<Boolean> = callbackFlow {

        val callback = object : ConnectivityManager.NetworkCallback() {

            override fun onAvailable(network: Network) {
                val capabilities = manager.getNetworkCapabilities(network)
                if (capabilities != null) {
                    trySend(hasInternet(capabilities))
                }
            }

            override fun onLost(network: Network) {
                trySend(isOnlineNow())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                capabilities: NetworkCapabilities
            ) {
                trySend(hasInternet(capabilities))
            }
        }

        manager.registerDefaultNetworkCallback(callback)

        trySend(isOnlineNow())

        awaitClose {
            manager.unregisterNetworkCallback(callback)
        }

    }.distinctUntilChanged()
}
