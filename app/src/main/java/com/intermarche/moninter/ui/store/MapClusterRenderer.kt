package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.getColorCompat

class MapClusterRenderer(private val context: Context,
                         map: GoogleMap,
                         clusterManager: ClusterManager<StoreClusterItem>) : DefaultClusterRenderer<StoreClusterItem>(context, map, clusterManager) {

    private val clusterColor = context.getColorCompat(R.color.map_pin_store)

    override fun onBeforeClusterItemRendered(item: StoreClusterItem, markerOptions: MarkerOptions) {
        markerOptions.icon(item, context = context)
    }

    override fun getColor(clusterSize: Int) = clusterColor
}

