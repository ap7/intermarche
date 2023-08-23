package com.intermarche.moninter.ui.store.storeLocator.map.utils

import android.content.Context
import android.util.SparseArray
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.intermarche.moninter.ui.store.loadVectorDrawable

class StoreMarkerBitmapDescriptorFactoryLoader(val context: Context) {

    private val cache = SparseArray<BitmapDescriptor>()
    fun get(
        vectorDrawable: Int,
    ): BitmapDescriptor {
        return cache[vectorDrawable]
            ?: BitmapDescriptorFactory.fromBitmap(context.loadVectorDrawable(vectorDrawable))
                .also { cache.put(vectorDrawable, it) }
    }
}
