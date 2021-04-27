package com.intermarche.moninter.ui.account.consomieux

import com.intermarche.moninter.R
import java.util.*

enum class BilanConsoDateSelected(val dateAssociated: Calendar, val readablePrefix: Int) {

    CURRENT_MONTH(Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }, R.string.conso_mieux_date_since),
    LAST_THREE_MONTHS(Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, -2)
    }, R.string.conso_mieux_date_since),
    CURRENT_YEAR(Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.MONTH, 1)
    }, R.string.conso_mieux_date_since),
    LAST_YEAR(Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.MONTH, 1)
        add(Calendar.YEAR, -1)
    }, R.string.conso_mieux_date_on_year)


}
