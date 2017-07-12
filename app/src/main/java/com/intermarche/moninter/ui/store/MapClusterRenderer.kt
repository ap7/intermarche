package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import com.intermarche.moninter.R

class MapClusterRenderer(context: Context,
                         map: GoogleMap,
                         clusterManager: ClusterManager<StoreClusterItem>) : DefaultClusterRenderer<StoreClusterItem>(context, map, clusterManager) {

    override fun onBeforeClusterItemRendered(item: StoreClusterItem, markerOptions: MarkerOptions) {
        markerOptions
                .icon(BitmapDescriptorFactory.fromResource(R.drawable.marker_store))
                .anchor(0.5f, 0.5f)

    }

}

