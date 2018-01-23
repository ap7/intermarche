package com.intermarche.moninter.data.network.store

import com.google.gson.annotations.SerializedName

data class StoresSearchResponseJson(@SerializedName("longitude") val longitude: Double,
                                    @SerializedName("latitude") val latitude: Double,
                                    @SerializedName("zone") val zone: ZoneJson,
                                    @SerializedName("nombreResult") val nbResult: Int,
                                    @SerializedName("resultats") val results: List<StoreJson>) {

    data class ZoneJson(@SerializedName("nw") val northWest: LatLonJson,
                        @SerializedName("se") val southEast: LatLonJson)

    data class LatLonJson(@SerializedName("latitude") val latitude: Double,
                          @SerializedName("longitude") val longitude: Double)

}
