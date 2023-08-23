package com.intermarche.moninter.ui.account.consomieux

import com.intermarche.moninter.R
import java.util.Calendar

enum class BilanConsoDateSelected(val dateAssociated: Calendar, val wording: Int) {

    CURRENT_MONTH(
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        },
        R.string.conso_mieux_date_month,
    ),
    LAST_THREE_MONTHS(
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -2)
        },
        R.string.conso_mieux_date_trimester,
    ),
    CURRENT_YEAR(
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.MONTH, 1)
        },
        R.string.conso_mieux_date_year,
    ),
    LAST_YEAR(
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.MONTH, 1)
            add(Calendar.YEAR, -1)
        },
        R.string.conso_mieux_date_last_year,
    ),
}
