package com.intermarche.moninter.ui.store

import android.location.Location
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds

fun LatLon.distance(other: LatLon): Int {
    return FloatArray(3).apply {
        Location.distanceBetween(latitude, longitude, other.latitude, other.longitude, this)
    }[0].toInt()
}

fun LatLon.toLatLng() = LatLng(latitude, longitude)
fun LatLng.toLatLon() = LatLon(latitude, longitude)
fun LatLonBounds.toLatLngBounds() = LatLngBounds(southWest.toLatLng(), northEast.toLatLng())
fun LatLngBounds.toLatLonBounds() = LatLonBounds(southwest.toLatLon(), northeast.toLatLon())
