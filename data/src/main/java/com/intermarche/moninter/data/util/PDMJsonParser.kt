package com.intermarche.moninter.data.util

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ValueJson
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable

fun parsePDM(jsonFile: String): io.reactivex.Observable<Map<String, ValueJson>> {
    return Observable.fromCallable {
        val gson = GsonBuilder().create()
        val responseObject: TagAnalyticsResponseJson = gson.fromJson(jsonFile, TagAnalyticsResponseJson::class.java)
        val screens = responseObject.screens
        return@fromCallable screens.map { it.name to it.value }.toMap()
    }.subscribeOn(ItmSchedulers.io())


}

data class TagAnalyticsResponseJson(@SerializedName("screens")
                                    val screens: List<ScreenJson>) {

    data class ScreenJson(
            @SerializedName("name")
            val name: String,
            @SerializedName("value")
            val value: ValueJson
    )

    data class ValueJson(
            @SerializedName("name")
            val name: String,
            @SerializedName("params")
            val params: List<FieldJson>
    )

    data class FieldJson(
            @SerializedName("key")
            val name: String,
            @SerializedName("value")
            val value: String?,
            @SerializedName("values")
            val values: List<ParamJson>?
    )

    data class ParamJson(
            @SerializedName("key")
            val key: String?,
            @SerializedName("value")
            val value: String
    )
}
