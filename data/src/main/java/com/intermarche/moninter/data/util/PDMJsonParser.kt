package com.intermarche.moninter.data.util

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.data.analytics.TagManager.PDMData.updatePDMScreens
import timber.log.Timber

fun parsePDM(jsonFile: String): Map<String, TagAnalyticsResponseJson.ValueJson> {
    val gson = GsonBuilder().create()
    val responseObject: TagAnalyticsResponseJson = gson.fromJson(jsonFile, TagAnalyticsResponseJson::class.java)
    val screens = responseObject.screens
    var screensMap: Map<String, TagAnalyticsResponseJson.ValueJson> = screens.map { it.name to it.value }.toMap()
    return screensMap
}

fun updatePDM(pdmStr: String) {
    var pdmMap = parsePDM(pdmStr)
    updatePDMScreens(pdmMap)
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
