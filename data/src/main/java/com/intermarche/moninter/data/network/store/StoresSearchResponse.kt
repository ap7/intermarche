package com.intermarche.moninter.data.network.store

import com.google.gson.annotations.SerializedName

data class StoresSearchResponse(@SerializedName("longitude") val longitude: Double,
                                @SerializedName("latitude") val latitude: Double,
                                @SerializedName("zone") val zone: Zone,
                                @SerializedName("nombreResult") val nbResult: Int,
                                @SerializedName("resultats") val results: List<StoreJson>) {

    data class Zone(@SerializedName("nw") val northWest: LatLon,
                    @SerializedName("se") val southEast: LatLon)

    data class LatLon(@SerializedName("latitude") val latitude: Double,
                      @SerializedName("longitude") val longitude: Double)

}
