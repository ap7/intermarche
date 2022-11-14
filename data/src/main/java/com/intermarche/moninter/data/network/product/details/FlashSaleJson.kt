package com.intermarche.moninter.data.network.product.details

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE
import com.intermarche.moninter.utils.now
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

@Parcelize
@Keep
data class FlashSaleJson(
    @SerializedName("heureDebut", alternate = ["startTime"])
    val heureDebut: String?,
    @SerializedName("heureFin", alternate = ["endTime"])
    val heureFin: String?,
    @SerializedName("type")
    val type: TYPE_FLASH_SALE?
) : Parcelable

private fun timeToCalender(time: String): ZonedDateTime? {
    val now = ZonedDateTime.now()
    val spitedTime = time.split(":")
    if (spitedTime.isEmpty()) return null
    return try {
        val hour = spitedTime[0].toIntOrNull() ?: run { null }
        val mins = spitedTime[1].toIntOrNull() ?: 0
        val seconds = spitedTime[2].toIntOrNull() ?: 0
        ZonedDateTime.of(
            now.year,
            now.monthValue,
            now.dayOfMonth,
            hour!!,
            mins,
            seconds,
            0,
            ZoneId.systemDefault()
        )
    } catch (e: Throwable) {
        null
    }
}

fun FlashSaleJson.toDomain(): FlashSale {
    return if (heureDebut != null && heureFin != null) {
        FlashSale(
            startCalendar = ZonedDateTime.from(timeToCalender(heureDebut)),
            endCalendar = timeToCalender(heureFin),
            type = type
        )
    } else {
        FlashSale(startCalendar = now(), endCalendar = now().plusYears(200), type = type)
    }
}
