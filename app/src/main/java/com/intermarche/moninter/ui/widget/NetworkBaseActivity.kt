package com.intermarche.moninter.ui.widget

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import com.intermarche.moninter.ui.BuildTypeActivity
import com.intermarche.moninter.utils.networkInfo


/**
 * A base activity that acts as a network layer for connectivity detection
 * When the device is connected to a network "onNetworkResumed" will be called
 */
@SuppressLint("Registered")
abstract class NetworkBaseActivity : BuildTypeActivity() {

    private var wasConnected = false
    private var networkChangeReceiver: NetworkChangeReceiver? = null

    /**
     * The network broadcast receiver is a sticky receiver, so even if the connection is lost while the
     * activity is in the background, it will receive the latest status when it is registered again,
     * and it will continue to be notified.
     */
    override fun onStart() {
        super.onStart()
        wasConnected = networkInfo.isConnected
        registerReceiver(networkChangeReceiver
                                 ?: NetworkChangeReceiver {
                                     val isConnected = networkInfo.isConnected
                                     if (!wasConnected && isConnected) {
                                         onNetworkResumed()
                                     }
                                     wasConnected = isConnected
                                 }.also { networkChangeReceiver = it },
                         IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    override fun onStop() {
        networkChangeReceiver?.let {
            unregisterReceiver(it)
        }
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        networkChangeReceiver = null
    }

    /**
     * This function is called when the device is connected to a network after it has lost a connection
     * It doesn't get called when the activity is in the background, instead the call will be pending
     * until the activity gets back to the foreground
     */
    abstract fun onNetworkResumed()

}

class NetworkChangeReceiver(private val connectedAction: () -> Unit) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        connectedAction.invoke()
    }
}