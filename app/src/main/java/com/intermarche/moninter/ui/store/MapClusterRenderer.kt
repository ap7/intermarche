package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.Cluster
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import com.google.maps.android.ui.IconGenerator
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.getColorCompat

class MapClusterRenderer(private val context: Context,
                         map: GoogleMap,
                         clusterManager: ClusterManager<StoreClusterItem>) : DefaultClusterRenderer<StoreClusterItem>(context, map, clusterManager) {

    private val clusterColor = context.getColorCompat(R.color.map_pin_store)

    override fun onBeforeClusterItemRendered(item: StoreClusterItem, markerOptions: MarkerOptions) {
        markerOptions.icon(item, context = context)
    }

    override fun onBeforeClusterRendered(cluster: Cluster<StoreClusterItem>, markerOptions: MarkerOptions?) {

        IconGenerator(context).apply {
            when(cluster.size) {
                in 1..9 -> setContentPadding(context.convertDpToPixel(20),
                                             context.convertDpToPixel(13),
                                             0,
                                             0)
                in 10..99 -> setContentPadding(context.convertDpToPixel(16),
                                               context.convertDpToPixel(13),
                                               0,
                                               0)
                else -> setContentPadding(context.convertDpToPixel(13),
                                          context.convertDpToPixel(13),
                                          0,
                                          0)
            }
            setTextAppearance(R.style.AppTheme_TextAppearance_White)
            setBackground(context.getDrawable(R.drawable.ic_pin_cluster))
        }.makeIcon("${cluster.size}").also {
            markerOptions?.icon(BitmapDescriptorFactory.fromBitmap(it))
            markerOptions?.anchor(.5f, .5f)
        }
    }

    override fun getColor(clusterSize: Int) = clusterColor
}

