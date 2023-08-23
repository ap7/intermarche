package com.intermarche.moninter.domain.store

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize
import java.lang.Math.cos
import java.lang.Math.toDegrees
import java.lang.Math.toRadians

@Parcelize
@Keep
data class LatLon(val latitude: Double, val longitude: Double) : Parcelable {
    override fun toString() = "$latitude,$longitude"
}

@Parcelize
@Keep
data class LatLonBounds(val southWest: LatLon, val northEast: LatLon) : Parcelable {
    companion object {
        const val EARTH_RADIUS = 6371000.0
        const val DEFAULT_RADIUS = 100
        fun create(lonLat: LatLon, radiusInMeter: Int): LatLonBounds {
            val x1 =
                lonLat.longitude + toDegrees(
                    radiusInMeter / EARTH_RADIUS / cos(toRadians(lonLat.latitude)),
                )
            val y1 = lonLat.latitude + toDegrees(radiusInMeter / EARTH_RADIUS)
            val northEast = LatLon(y1, x1)

            val x2 =
                lonLat.longitude - toDegrees(
                    radiusInMeter / EARTH_RADIUS / cos(toRadians(lonLat.latitude)),
                )
            val y2 = lonLat.latitude - toDegrees(radiusInMeter / EARTH_RADIUS)
            val southWest = LatLon(y2, x2)

            return LatLonBounds(southWest, northEast)
        }
    }

    fun contains(latLon: LatLon): Boolean {
        return southWest.latitude <= latLon.latitude && latLon.latitude <= northEast.latitude &&
            if (southWest.longitude <= northEast.longitude) {
                southWest.longitude <= latLon.longitude && latLon.longitude <= northEast.longitude
            } else {
                southWest.longitude <= latLon.longitude || latLon.longitude <= northEast.longitude
            }
    }
}
