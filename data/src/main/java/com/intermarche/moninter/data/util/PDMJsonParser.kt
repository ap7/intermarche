package com.intermarche.moninter.data.util

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ScreenTAG
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable

fun parsePDM(jsonFile: String): Observable<List<ScreenTAG>> {
    return Observable.fromCallable {
        val gson = GsonBuilder().create()
        val responseObject: TagAnalyticsResponseJson = gson.fromJson(jsonFile, TagAnalyticsResponseJson::class.java)
        return@fromCallable responseObject.screens
    }.subscribeOn(ItmSchedulers.io())


}

data class TagAnalyticsResponseJson(@SerializedName("screens")
                                    val screens: List<ScreenTAG>) {

    data class ScreenTAG(
            @SerializedName("name")
            val name: String,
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
    )

    data class FieldJson(
            @SerializedName("key")
            val key: String,
            @SerializedName("value")
            var value: Any?,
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
