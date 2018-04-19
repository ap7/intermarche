package com.intermarche.moninter.core

import android.content.Context
import android.graphics.Typeface
import android.support.annotation.DrawableRes
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.toEpochMilli
import org.threeten.bp.Instant
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


val Store.postCodeCity
    get() = postCodeCity(address.postCode, address.townLabel)

fun postCodeCity(postCode: String?, townLabel: String?) = postCode?.let { "$it $townLabel" } ?: townLabel

val Store.longAddress
    get() = address.additionalAddress?.let { "${address.address} $it" } ?: address.address

val Store.fullAddress
    get() = fullAddress(longAddress, postCodeCity)

fun fullAddress(longAddress: String?, postCodeCity: String?) = "$longAddress, $postCodeCity"

val Store.fullStoreName
    get() = fullStoreName(modelLabel, tradeNameLabel, address.townLabel)

fun fullStoreName(modelLabel: String, tradeNameLabel: String, town: String?) =
        "$modelLabel $tradeNameLabel ${town ?: ""}"


private val outTimePattern = DateTimeFormatter.ofPattern("HH:mm")

fun getTimeSlotsMsg(slots: List<TimeSlot>): String {
    return (0 until slots.size).fold(arrayListOf<String>()) { sb, index ->
        sb.apply {
            slots[index].let {
                val from = it.from.format(outTimePattern)
                val to = it.to.format(outTimePattern)
                add("$from - $to")
            }
        }
    }.joinToString(" / ")
}

fun Store.decorateStoreNameWithColor(colorRes: Int): SpannableString = SpannableString(fullStoreName)
        .apply { setSpan(ForegroundColorSpan(colorRes), 0, modelLabel.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE) }

val Store.decorateStoreNameWithBold: Spannable
    get() = SpannableStringBuilder(fullStoreName)
            .apply { setSpan(StyleSpan(Typeface.BOLD), 0, modelLabel.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE) }


fun Store.openTill(now: Long): Long? {
    val nowDate = ZonedDateTime.ofInstant(Instant.ofEpochMilli(now), ZONE_ID_PARIS)
    val dayOfWeek = nowDate.dayOfWeek

    val openingDay = openingDays.firstOrNull { it.day == dayOfWeek } ?: return null
    val latestSlot = openingDay.slots.maxBy { it.to.toSecondOfDay() } ?: return null
    return nowDate
            .withHour(latestSlot.to.hour)
            .withMinute(latestSlot.to.minute)
            .toEpochMilli()
}

fun Store.computeOpenTillMessage(context: Context, now: Long): CharSequence? {
    return openTill(now)?.let { openTill ->
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val formatter = SimpleDateFormat("HH:mm", Locale.FRENCH)
        if (cal.timeInMillis < openTill) {
            context.getString(R.string.store_locator_cell_open_till_msg, formatter.format(Date(openTill)))
        } else {
            context.getString(R.string.store_locator_cell_closed_msg)
        }
    }
}

fun Store.AccessMode.toLabel(androidResources: AndroidResources): String = when (this) {
    Store.AccessMode.DRIVE -> androidResources.getString(R.string.delivery_access_mode_drive)
    Store.AccessMode.DRIVE24 -> androidResources.getString(R.string.delivery_access_mode_drive24)
    Store.AccessMode.PICKUP -> androidResources.getString(R.string.delivery_access_mode_pickup)
    Store.AccessMode.SHIPPING -> androidResources.getString(R.string.delivery_access_mode_shipping)
}

@DrawableRes
fun Store.AccessMode.toImageRes(): Int = when (this) {
    Store.AccessMode.DRIVE -> R.drawable.ic_drive
    Store.AccessMode.DRIVE24 -> R.drawable.ic_drive_24
    Store.AccessMode.PICKUP -> R.drawable.ic_pickup
    Store.AccessMode.SHIPPING -> R.drawable.ic_shipping
}
