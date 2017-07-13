package com.intermarche.moninter.ui.store

import com.google.maps.android.clustering.ClusterItem
import kotlin.LazyThreadSafetyMode.NONE

data class StoreClusterItem(val store: StoreCellLayout.Model) : ClusterItem {

    private val _position by lazy(NONE) { store.position.toLatLng() }

    override fun getSnippet() = store.storeDetail.toString()

    override fun getTitle() = store.storeLabel.toString()

    override fun getPosition() = _position
}