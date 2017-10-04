package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class DateFormatterTest {

    @Test
    fun should_display_date_in_dd_MM_yyyy_format() {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, 2017)
        cal.set(Calendar.MONTH, 0)
        cal.set(Calendar.DAY_OF_MONTH, 12)

        Truth.assertThat(DateFormatter.format(Locale.FRANCE, cal)).isEqualTo("12/01/2017")
    }
}