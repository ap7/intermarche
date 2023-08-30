package com.intermarche.moninter.core.analytics.data.pdm

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
internal data class TagAnalyticsResponseJson(
    @SerializedName("screen") val screens: List<ScreenTAGJson>?,
    @SerializedName("interaction") val events: List<EventTagJson>?,
    @SerializedName("ecom") val eComTag: List<EventTagJson>?,
    @SerializedName("purchase") val purchases: List<EventTagJson>?,
) {

    @Keep
    data class ScreenTAGJson(
        @SerializedName("name") val name: String,
        @SerializedName("technicalName") val technicalName: String,
        @SerializedName("value") val value: ValueJson,
    )

    @Keep
    data class EventTagJson(
        @SerializedName("technicalName") val technicalName: String,
        @SerializedName("value") val value: ValueJson,
    )

    @Keep
    data class ValueJson(
        @SerializedName("type") val name: String,
        @SerializedName("params") val params: List<FieldJson>,
    )

    @Keep
    data class FieldJson(
        @SerializedName("key") val key: String,
        @SerializedName("value") val value: Any?,
        @SerializedName("values") val values: List<ParamJson>?,
    )

    @Keep
    data class ParamJson(
        @SerializedName("key") val key: String?,
        @SerializedName("value") val value: String,
    )
}
