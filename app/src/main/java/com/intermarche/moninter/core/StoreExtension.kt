package com.intermarche.moninter.core

import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.utils.getColorCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


val Store.postCodeCity
    get() = address.postCode?.let { "${address.postCode} ${address.townLabel}" } ?: address.townLabel

val Store.longAddress
    get() = address.additionalAddress?.let { "${address.address} $it" } ?: address.address

val Store.fullAddress
    get() = "$longAddress, $postCodeCity"

val Store.fullStoreName
    get() = "$modelLabel $tradeNameLabel ${address.townLabel}"


fun Store.getOpeningHoursMsg(context: Context, now: Long): String {
    return openTill(now)?.let {
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
        }
        val formatter = SimpleDateFormat("HH:mm", Locale.FRENCH)
        if (cal.timeInMillis < it) {
            context.getString(R.string.store_locator_cell_open_till_msg, formatter.format(Date(it)))
        } else {
            context.getString(R.string.store_locator_cell_closed_msg)
        }
    } ?: context.getString(R.string.store_locator_cell_closed_msg)

}

fun Store.getTimeSlotsMsg(slots: List<Store.TimeSlot>): String {
    return (0 until slots.size).fold(arrayListOf<String>()) { sb, index ->
        sb.apply {
            slots[index].let {
                if (it.from.isNotEmpty()
                        && it.to.isNotEmpty()) add("${it.from} - ${it.to}")
            }
        }
    }.joinToString(" / ")
}

fun Store.decorateStoreName(context: Context): SpannableString = SpannableString(fullStoreName)
        .apply {
            setSpan(ForegroundColorSpan(context.getColorCompat(color.accent)), 0,
                    modelLabel.length,
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        }


fun Store.openTill(now: Long): Long? {
    val nowDate = Date(now)
    val locale = Locale.ENGLISH
    val dateFormat = SimpleDateFormat("EEEE", locale)
    val dayOfWeek = dateFormat.format(nowDate)
    val time = openingDays?.get(dayOfWeek.toLowerCase())?.let {
        if (it.isNotEmpty()) it[it.lastIndex].to else null
    } ?: return null


    val timeformatter = SimpleDateFormat("HH:mm", locale)
    val closingTime = Calendar.getInstance().apply { setTime(timeformatter.parse(time)) }
    return Calendar.getInstance().apply {
        setTime(nowDate)
        set(Calendar.HOUR_OF_DAY, closingTime.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, closingTime.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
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

fun Store.AccessMode.toLabel(stringResource: StringResource): String = when (this) {
    Store.AccessMode.DRIVE -> stringResource.getValue(R.string.delivery_access_mode_drive)
    Store.AccessMode.DRIVE24 -> stringResource.getValue(R.string.delivery_access_mode_drive24)
    Store.AccessMode.PICKUP -> stringResource.getValue(R.string.delivery_access_mode_pickup)
    Store.AccessMode.SHIPPING -> stringResource.getValue(R.string.delivery_access_mode_shipping)
}