package com.intermarche.moninter.network.store

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.store.LatLonBounds

data class StoresSearchResponse(@SerializedName("longitude") val longitude: Double,
                                @SerializedName("latitude") val latitude: Double,
                                @SerializedName("zone") val zone: StoresSearchResponse.Zone,
                                @SerializedName("nombreResult") val nbResult: Int,
                                @SerializedName("resultat") val results: List<StoreLightJson>) {

    data class Zone(@SerializedName("x1") val x1: Double,
                    @SerializedName("x2") val x2: Double,
                    @SerializedName("y1") val y1: Double,
                    @SerializedName("y2") val y2: Double)

}
