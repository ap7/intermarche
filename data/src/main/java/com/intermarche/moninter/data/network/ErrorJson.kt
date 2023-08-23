package com.intermarche.moninter.data.network

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import java.util.regex.Pattern

@Keep
data class ErrorJson(
    @SerializedName("code") val code: String?,
    @SerializedName("message") val message: String?,
    @SerializedName("errors") val errors: List<ErrorUnitJson>? = emptyList(),
)

@Keep
data class ErrorUnitJson(
    @SerializedName("code") val code: String?,
    @SerializedName("message") val message: String?,
)

/**
 * returns map of error values. Map<error key, error value>
 */
fun String.getErrorTextValues(): Map<String, String> {
    return try {
        val regex = "\\{{2}(.*?)\\}{2}"
        val pattern = Pattern.compile(regex)
        val matcher = pattern.matcher(this)
        val foundItems = mutableMapOf<String, String>()
        while (matcher.find()) {
            matcher.group(1)?.let {
                val value = it.split("=")
                foundItems[value[0]] = value[1]
            }
        }
        foundItems
    } catch (e: Exception) {
        emptyMap()
    }
}
