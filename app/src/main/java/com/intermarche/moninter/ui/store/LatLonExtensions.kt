package com.intermarche.moninter.ui.store

import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds

fun LatLon.toLatLng() = LatLng(latitude, longitude)
fun LatLng.toLatLon() = LatLon(latitude, longitude)
fun LatLonBounds.toLatLngBounds() = LatLngBounds(southWest.toLatLng(), northEast.toLatLng())
fun LatLngBounds.toLatLonBounds() = LatLonBounds(southwest.toLatLon(), northeast.toLatLon())
