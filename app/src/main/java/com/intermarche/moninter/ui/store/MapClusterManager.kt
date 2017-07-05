package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.android.gms.maps.GoogleMap
import com.google.maps.android.clustering.ClusterManager

class MapClusterManager(context: Context,
                        map: GoogleMap) : ClusterManager<StoreClusterItem>(context, map) {

    var onCameraIdleListener: (() -> Unit)? = null

    override fun onCameraIdle() {
        super.onCameraIdle()
        onCameraIdleListener?.invoke()
    }
}