package com.intermarche.moninter.ui.store.storeLocator.map.utils

import android.content.Context
import android.util.SparseArray
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.intermarche.moninter.ui.store.loadVectorDrawable

class StoreMarkerBitmapDescriptorFactoryLoader {

    private val cache = SparseArray<BitmapDescriptor>()
    fun get(
        vectorDrawable: Int,
        context: Context
    ): BitmapDescriptor {
        return cache[vectorDrawable]
            ?: BitmapDescriptorFactory.fromBitmap(context.loadVectorDrawable(vectorDrawable))
                .also { cache.put(vectorDrawable, it) }
    }
}
