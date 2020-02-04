package com.intermarche.moninter.data.util

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import java.io.InputStream
import java.io.InputStreamReader
import java.io.Serializable

fun parsePDM(jsonFile: String): Observable<TagAnalyticsResponseJson> {
    return Observable.fromCallable {
        val gson = GsonBuilder().create()
        return@fromCallable gson.fromJson(jsonFile, TagAnalyticsResponseJson::class.java)
    }.subscribeOn(ItmSchedulers.io())


}

data class TagAnalyticsResponseJson(@SerializedName("screens")
                                    val screens: List<ScreenTAG>?,
                                    @SerializedName("interactions")
                                    val events: List<EventTag>?,
                                    @SerializedName("ecoms")
                                    val eComTag: List<EventTag>?,
                                    @SerializedName("purchases")val purchases:List<EventTag>?) {

    data class ScreenTAG(
            @SerializedName("name")
            val name: String?,
            @SerializedName("technicalName")
            val technicalName: String,
            @SerializedName("value")
            val value: ValueJson
    ) : Serializable

    data class EventTag(
            @SerializedName("technicalName")
            val technicalName: String,
            @SerializedName("value")
            val value: ValueJson
    )

    data class ValueJson(
            @SerializedName("name")
            val name: String,
            @SerializedName("params")
            val params: List<FieldJson>
    ) : Serializable

    data class FieldJson(
            @SerializedName("key")
            val key: String,
            @SerializedName("value")
            var value: Any?,
            @SerializedName("values")
            val values: List<ParamJson>?
    ) : Serializable

    data class ParamJson(
            @SerializedName("key")
            val key: String?,
            @SerializedName("value")
            val value: String
    ) : Serializable
}
