package com.intermarche.moninter.domain.remoteconfig

import android.widget.GridLayout
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME

data class HomeRemoteRowModel(
        @SerializedName("id")
        val id: Int,
        @SerializedName("backgroundColor")
        val backgroundColor: String?,
        @SerializedName("backgroundImage")
        val backgroundImage: String?,
        @SerializedName("cta")
        val cta: String?,
        @SerializedName("image")
        val image: String?,
        @SerializedName("link")
        val link: String?,
        @SerializedName("message")
        val message: String?,
        @SerializedName("position")
        val position: Position,
        @SerializedName("template")
        val template: String?,
        @SerializedName("textColor")
        val textColor: String?,
        @SerializedName("section_title")
        val title: String?,
        @SerializedName("block_position")
        val buttonPosition: String?,
        @SerializedName("align_text_button")
        val alignText: Boolean = false,
        @SerializedName("button_color")
        val buttonColor: String?,
        @SerializedName("stroke_color")
        val strokeColor: String?,
        @SerializedName("text_alignment")
        val textAlignment: String?,
        @SerializedName("button_text_color")
        val buttonTextColor: String?,
        @SerializedName("remove_on_click")
        val removeOnClick: Boolean = false,
        @SerializedName("condition_show")
        val conditionToShow: String?,
        @SerializedName("enabled")
        val isEnabled: Boolean = true,
        @SerializedName("tracking_event")
        val eventName: String?,
        @SerializedName("text_is_bold")
        val isMessageBold: Boolean? = false,
        @SerializedName("text_guide_line")
        val textGuideLine: Float = 0.0F,
        @SerializedName("startDate")
        val startDate: String?,
        @SerializedName("endDate")
        val endDate: String?

)

fun HomeRemoteRowModel.resolveHomeRemoteCondition(userProperties: MutableMap<String, Any?> = mutableMapOf()): Boolean {
    if (endDate != null && startDate != null) {
        val startDateZonedDateTime = startDate.toZonedDateTime(ISO_OFFSET_DATE_TIME)
        val endDateZonedDateTime = endDate.toZonedDateTime(ISO_OFFSET_DATE_TIME)
        val isTimeOK = startDateZonedDateTime.isBefore(now()).and(endDateZonedDateTime.isAfter(now()))
        if (!isTimeOK) {
            return false
        }
    }
    return this.conditionToShow?.let {
        if (it.startsWith("!")) {
            ((userProperties[it.replace("!", "")] as? Int) ?: 0) == 0
        } else {
            ((userProperties[it] as? Int) ?: 0) == 1
        }
    } ?: true
}

data class Position(
        @SerializedName("from")
        val from: String,
        @SerializedName("index")
        val index: Int

)

enum class FROM_GRAVITY_REMOTE(val key: String) {
    FROM_BOTTOM(key = "bottom"), FROM_TOP(key = "top")

}

enum class TEMPLATE_HOME_ROW(val value: String) {
    CARD("default"), BANNER("banner")
}
