package com.intermarche.moninter.data.util

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.analytics.TagManager
import timber.log.Timber

fun parsePDM(jsonFile: String) {
    val gson = GsonBuilder().create()
    val responseObject: TagAnalyticsResponseJson = gson.fromJson(jsonFile, TagAnalyticsResponseJson::class.java)

    val screens = responseObject.screens
    var screensMap: Map<String, TagAnalyticsResponseJson.ValueJson> = HashMap()
    Timber.e("", screens.size)

    screensMap = screens.map { it.name to it.value }.toMap()

    TagManager.updatePDMScreens(screensMap)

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
