package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDate
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class DateFormatterTest {

    @Test
    fun should_format_date() {
        val date = LocalDate.of(2017, 1, 12)
        Truth.assertThat(DateFormatter.format(date, Locale.FRANCE)).isEqualTo("12/01/2017")
    }

    @Test
    fun should_parse_date() {
        val date = DateFormatter.parse("24/06/2017", Locale.FRANCE)
        Truth.assertThat(date.year).isEqualTo(2017)
        Truth.assertThat(date.monthValue).isEqualTo(6)
        Truth.assertThat(date.dayOfMonth).isEqualTo(24)
    }
}