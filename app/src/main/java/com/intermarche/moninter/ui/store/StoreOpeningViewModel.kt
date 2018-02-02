package com.intermarche.moninter.ui.store

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.TimeSlot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

typealias StoreOpening = LinkedHashMap<String, MutableList<TimeSlot>>

/**
 * ViewModel for a store opening
 */
class StoreOpeningViewModel(private val openings: StoreOpening?) {

    fun getCurrentOpenings(context: Context) = openings?.getOpeningHoursMsg(context, System.currentTimeMillis())

    val isShown = openings?.isNotEmpty()

    val slots = openings?.entries?.map { (day, timeslots) ->
        StoreOpeningDayViewModel(day, timeslots)
    }
}

/* *********************************************
 * Extensions
 * *********************************************/

fun StoreOpening.getOpeningHoursMsg(context: Context, now: Long): String {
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


fun StoreOpening.openTill(now: Long): Long? {
    val nowDate = Date(now)
    val locale = Locale.ENGLISH
    val dateFormat = SimpleDateFormat("EEEE", locale)
    val dayOfWeek = dateFormat.format(nowDate)
    val time = this[dayOfWeek.toLowerCase()]?.let {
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

/* *********************************************
 * Opening Day
 * *********************************************/

/**
 * Representation of an opening day
 */
class StoreOpeningDayViewModel(day: String, timeslots: MutableList<TimeSlot>) {
    val openingDay = day.capitalize()
    val slots = timeslots.joinToString(
            separator = ", ",
            transform = { "${it.from} - ${it.to}" }
    )
}
