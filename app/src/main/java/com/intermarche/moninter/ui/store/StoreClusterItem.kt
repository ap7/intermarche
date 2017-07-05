package com.intermarche.moninter.ui.store

import com.google.maps.android.clustering.ClusterItem
import com.intermarche.moninter.data.store.StoreLight

class StoreClusterItem(private val store: StoreLight) : ClusterItem {

    override fun getSnippet() = "${store.tradeNameLabel} snippet"

    override fun getTitle() = "${store.modelLabel} ${store.tradeNameLabel}"

    override fun getPosition() = store.address.latLon.toLatLng()
}