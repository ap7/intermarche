package com.intermarche.moninter.data.network.product.details


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE
import com.intermarche.moninter.utils.toZonedDateTime
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.format.DateTimeFormatter
import java.time.Year
import java.util.Calendar

@Parcelize
data class FlashSaleJson(
        @SerializedName("heureDebut")
        val heureDebut: String?,
        @SerializedName("heureFin")
        val heureFin: String?,
        @SerializedName("type")
        val type: TYPE_FLASH_SALE?
) : Parcelable

private fun timeToCalender(time: String): Calendar? {
    val calendar = Calendar.getInstance()
    val spitedTime = time.split(":")
    if (spitedTime.isEmpty()) return null
    spitedTime.forEachIndexed { index, value ->
        when (index) {
            0 -> {
                value.toIntOrNull()?.let { calendar.set(Calendar.HOUR_OF_DAY, it) }
                        ?: run { return null }
            }
            1 -> {
                val minutes = value.toIntOrNull() ?: 0
                calendar.set(Calendar.MINUTE, minutes)

            }
            2 -> {
                val seconds = value.toIntOrNull() ?: 0
                calendar.set(Calendar.SECOND, seconds)
            }
        }
    }
    return calendar
}


fun FlashSaleJson.toDomain(): FlashSale? {
    return if (heureDebut != null && heureFin != null) {
        FlashSale(startCalendar = timeToCalender(heureDebut), endCalendar = timeToCalender(heureFin), type = type)
    } else {
        FlashSale(startCalendar = Calendar.getInstance(), endCalendar = Calendar.getInstance().apply { set(Calendar.YEAR, 2200) },type = type)
    }
}