package com.intermarche.moninter.data.network.product

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class AdditiveDetailResponseJson(
        @SerializedName("results") val additives: List<AdditiveDetailJson>?) : Parcelable

@Parcelize
data class AdditiveDetailJson(
        @SerializedName("name") val name: AdditiveDetailNameJson?,
        @SerializedName("type") val type: AdditiveDetailTypeJson?,
        @SerializedName("level") val level: AdditiveDetailLevelJson?,
        @SerializedName("sources") val sources: List<AdditiveDetailSourceJson>?) : Parcelable

@Parcelize
data class AdditiveDetailNameJson(@SerializedName("key") val key: String, @SerializedName("display") val display: String,
                                  @SerializedName("code") val code: String, @SerializedName("description") val description: String?) : Parcelable

@Parcelize
data class AdditiveDetailTypeJson(@SerializedName("key") val key: String, @SerializedName("displayGroup") val displayGroup: String?,
                                  @SerializedName("display") val display: String, @SerializedName("description") val description: String,
                                  @SerializedName("image") val image: String?) : Parcelable

@Parcelize
data class AdditiveDetailLevelJson(@SerializedName("key") val key: String, @SerializedName("display") val display: String) : Parcelable

@Parcelize
data class AdditiveDetailSourceJson(@SerializedName("title") val title: String, @SerializedName("authors") val author: String?,
                                    @SerializedName("publisher") val publisher: String, @SerializedName("year") val year: String) : Parcelable
