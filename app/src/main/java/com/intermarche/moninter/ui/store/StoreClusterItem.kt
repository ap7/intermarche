package com.intermarche.moninter.ui.store

import com.google.maps.android.clustering.ClusterItem

class StoreClusterItem(private val store: StoreCellLayout.Model) : ClusterItem {

    override fun getSnippet() = store.storeDetail.toString()

    override fun getTitle() = store.storeLabel.toString()

    override fun getPosition() = store.position.toLatLng()
}