package com.intermarche.moninter.ui.store

import com.google.maps.android.clustering.ClusterItem
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.unsafeLazy

data class StoreClusterItem(val store: StoreCellLayout.Model) : ClusterItem {

    private val _position by unsafeLazy { store.position.toLatLng() }

    private val isUserStore = store.isUserStore

    fun getIcon(isSelected: Boolean = false) = when {
        isUserStore -> ICON_STORE_USER
        isSelected -> ICON_STORE_SELECTED
        else -> ICON_STORE
    }

    override fun getSnippet() = store.storeDetail.toString()

    override fun getTitle() = store.storeLabel.toString()

    override fun getPosition() = _position
}

val ICON_STORE = Icon(drawable = R.drawable.marker_store_not_selected,
                      anchor = Icon.Anchor.BOTTOM_CENTER,
                      isVectorDrawable = true)
val ICON_STORE_SELECTED = Icon(drawable = R.drawable.marker_store_selected,
                               anchor = Icon.Anchor.BOTTOM_CENTER,
                               isVectorDrawable = true)
val ICON_STORE_USER = Icon(drawable = R.drawable.marker_store_user,
                           anchor = Icon.Anchor.BOTTOM_CENTER,
                           isVectorDrawable = true)

