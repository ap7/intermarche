package com.intermarche.moninter.network.store

import com.google.gson.annotations.SerializedName

data class StoresSearchResponse(@SerializedName("longitude") val longitude: Double,
                                @SerializedName("latitute") val latitude: Double,
                                @SerializedName("zone") val zone: StoresSearchResponse.Zone,
                                @SerializedName("nombreResult") val nbResult: Int,
                                @SerializedName("resultats") val results: List<StoreLightJson>) {

    data class Zone(@SerializedName("nw") val northWest: LatLon,
                    @SerializedName("se") val southEast: LatLon)

    data class LatLon(@SerializedName("latitude") val latitude: Double,
                      @SerializedName("longitude") val longitude: Double)

}
