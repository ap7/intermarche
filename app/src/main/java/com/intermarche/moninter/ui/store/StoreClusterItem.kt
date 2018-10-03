package com.intermarche.moninter.ui.store

import com.google.maps.android.clustering.ClusterItem
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.unsafeLazy

data class StoreClusterItem(val store: StoreCellLayout.Model) : ClusterItem {

    private val _position by unsafeLazy { store.position.toLatLng() }

    fun getIcon(isSelected: Boolean = false) = when {
        isSelected && store.store.isEcommerceOnly -> ICON_ECOMMERCE_ONLY_SELECTED
        store.store.isEcommerceOnly -> ICON_ECOMMERCE_ONLY
        isSelected -> ICON_STORE_SELECTED
        else -> ICON_STORE
    }

    override fun getSnippet() = store.storeDetail.toString()

    override fun getTitle() = store.storeLabel.toString()

    override fun getPosition() = _position
}

val ICON_STORE = Icon(drawable = R.drawable.ic_marker_store,
                      anchor = Icon.Anchor.BOTTOM_CENTER,
                      isVectorDrawable = true)

val ICON_STORE_SELECTED = Icon(drawable = R.drawable.ic_marker_store_selected,
                               anchor = Icon.Anchor.BOTTOM_CENTER,
                               isVectorDrawable = true)

val ICON_ECOMMERCE_ONLY = Icon(drawable = R.drawable.ic_marker_store_ecommerce_only,
                               anchor = Icon.Anchor.BOTTOM_CENTER,
                               isVectorDrawable = true)

val ICON_ECOMMERCE_ONLY_SELECTED = Icon(drawable = R.drawable.ic_marker_store_ecommerce_only_selected,
                                        anchor = Icon.Anchor.BOTTOM_CENTER,
                                        isVectorDrawable = true)
