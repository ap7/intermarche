package com.intermarche.moninter.data.network.store.prospectus

import com.google.gson.annotations.SerializedName

data class ProspectusResponseJson(@SerializedName("message") val message: String,
                                  @SerializedName("catalog") val catalog: ProspectusJson) {

    data class ProspectusJson(@SerializedName("pages") val pages: List<ProspectusDoublePageJson>) {

        data class ProspectusDoublePageJson(@SerializedName("pageNumber") val pageNumber: String,
                                            @SerializedName("doublepage") val doublepage: List<ProspectusPageJson>) {

            data class ProspectusPageJson(@SerializedName("background") val prospectusPageUrl: String)

        }
    }
}