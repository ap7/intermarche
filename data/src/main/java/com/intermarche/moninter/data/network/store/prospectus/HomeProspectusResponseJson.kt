package com.intermarche.moninter.data.network.store.prospectus

import com.google.gson.annotations.SerializedName

data class HomeProspectusResponseJson(@SerializedName("response") val code: Int,
                                      @SerializedName("message") val message: String,
                                      @SerializedName("catalogs") val homeProspectuses: List<HomeProspectusJson>) {

    data class HomeProspectusJson(@SerializedName("name") val name: String,
                                  @SerializedName("catalogid", alternate = arrayOf("prospectusCode")) val catalogId: Int,
                                  @SerializedName("cataloglink", alternate = arrayOf("prospectusLink")) val catalogUrl: String,
                                  @SerializedName("start_date", alternate = arrayOf("startDate")) val startDate: String,
                                  @SerializedName("end_date", alternate = arrayOf("endDate")) val endDate: String,
                                  @SerializedName("validity_start_date", alternate = arrayOf("validityStartDate")) val validityStartDate: String,
                                  @SerializedName("validity_end_date", alternate = arrayOf("validityEndDate")) val validityEndDate: String,
                                  @SerializedName("zero_couv", alternate = arrayOf("frontCover")) val thumbnailUrl: String,
                                  @SerializedName("total_pages", alternate = arrayOf("totalPages")) val pageCount: Int,
                                  @SerializedName("last_modified", alternate = arrayOf("lastModificationDate")) val lastModified: String)
}

