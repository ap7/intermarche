package com.intermarche.moninter.data.network.store.prospectus

import com.google.gson.annotations.SerializedName

data class ProspectusResponseJson(@SerializedName("response") val code: Int,
                                  @SerializedName("message") val message: String,
                                  @SerializedName("catalogs") val prospectuses: List<ProspectusJson>) {

    data class ProspectusJson(@SerializedName("name") val name: String,
                              @SerializedName("catalogid") val catalogId: Int,
                              @SerializedName("cataloglink") val catalogUrl: String,
                              @SerializedName("typeid") val type: Int,
                              @SerializedName("start_date") val startDate: String,
                              @SerializedName("end_date") val endDate: String,
                              @SerializedName("validity_start_date") val validityStartDate: String,
                              @SerializedName("validity_end_date") val validityEndDate: String,
                              @SerializedName("first_page") val thumbnailUrl: String,
                              @SerializedName("total_pages") val pageCount: Int,
                              @SerializedName("last_modified") val lastModified: String)
}