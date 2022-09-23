package com.intermarche.moninter.data.util

import androidx.annotation.Keep
import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import java.io.Serializable

fun parsePDM(jsonFile: String): Observable<TagAnalyticsResponseJson> {
    return Observable.fromCallable {
        val gson = GsonBuilder().create()
        return@fromCallable gson.fromJson(jsonFile, TagAnalyticsResponseJson::class.java)
    }.subscribeOn(ItmSchedulers.io())
}

@Keep
data class TagAnalyticsResponseJson(
    @SerializedName("screen") val screens: List<ScreenTAG>?,
    @SerializedName("interaction") val events: List<EventTag>?,
    @SerializedName("ecom") val eComTag: List<EventTag>?,
    @SerializedName("purchase") val purchases: List<EventTag>?
) {

    @Keep
    data class ScreenTAG(
        @SerializedName("name") var name: String,
        @SerializedName("technicalName") val technicalName: String,
        @SerializedName("value") val value: ValueJson
    ) : Serializable

    @Keep
    data class EventTag(
        @SerializedName("technicalName") val technicalName: String,
        @SerializedName("value") val value: ValueJson
    )

    @Keep
    data class ValueJson(
        @SerializedName("type") val name: String,
        @SerializedName("params") val params: List<FieldJson>
    ) : Serializable

    @Keep
    data class FieldJson(
        @SerializedName("key") val key: String,
        @SerializedName("value") var value: Any?,
        @SerializedName("values") val values: List<ParamJson>?
    ) : Serializable

    @Keep
    data class ParamJson(
        @SerializedName("key") val key: String?,
        @SerializedName("value") val value: String
    ) : Serializable
}
