package com.intermarche.moninter.ui.widget

import android.annotation.SuppressLint
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.ui.BuildTypeActivity
import com.intermarche.moninter.utils.networkInfo


/**
 * A base activity that acts as a network layer for connectivity detection
 * When the device is connected to a network "onNetworkResumed" will be called
 */
@SuppressLint("Registered")
abstract class NetworkBaseActivity : BuildTypeActivity() {

    companion object {
        //This flag is shared between all the activities, so we don't get the callback
        //over all open activities.
        private var activatedOnBackground = false
    }

    private val connectivityManager: ConnectivityManager by lazy {
        getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    //The first time the "networkCallback" is registered one of the availability methods gets called
    //This flag checks the state at creation time and lets us handle the unnecessary calls.
    private var wasConnected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wasConnected = networkInfo.isConnected

        val builder = NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        connectivityManager.registerNetworkCallback(builder.build(), networkCallback)

    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            super.onAvailable(network)
            //the first time the callback is set it calls onAvailable if the network is available
            //We don't need it if we already know it
            if (wasConnected) {
                return
            }

            val app = application as MonInterApplication

            //checks that the activity (child activity name) is visible
            if (app.isActivityVisible(this@NetworkBaseActivity::class.java.name)) {
                activatedOnBackground = false
                onNetworkResumed()
            } else if (!app.isAppOnForeground()) {
                activatedOnBackground = true
            }

        }


        override fun onLost(network: Network) {
            super.onLost(network)
            activatedOnBackground = false
            wasConnected = false
        }
    }

    override fun onResume() {
        super.onResume()

        //The first activity that becomes visible is the only one that gets the callback
        if (activatedOnBackground) {
            activatedOnBackground = false
            onNetworkResumed()
        }
    }

    override fun onDestroy() {
        connectivityManager.unregisterNetworkCallback(networkCallback)
        super.onDestroy()
    }

    /**
     * This function is called when the device is connected to a network after it has lost a connection
     * It doesn't get called when the activity is in the background, instead the call will be pending
     * until the activity gets back to the foreground
     */
    abstract fun onNetworkResumed()

}