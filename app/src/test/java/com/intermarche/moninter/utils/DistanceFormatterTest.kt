package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test
import java.util.Locale

class DistanceFormatterTest {

    @Test
    fun should_display_distance_in_meters_when_distance_under_1000() {
        val formattedDistance = DistanceFormatter.formatDistance(Locale.FRANCE, 687)
        Truth.assertThat(formattedDistance).isEqualTo("687 m")
    }

    @Test
    fun should_display_distance_in_meters_when_distance_above_1000() {
        val formattedDistance = DistanceFormatter.formatDistance(Locale.FRANCE, 1600)
        Truth.assertThat(formattedDistance).isEqualTo("1,6 km")
    }

    @Test
    fun should_round_up_distance_when_centile_equal_or_greater_than_50() {
        val formattedDistance = DistanceFormatter.formatDistance(Locale.FRANCE, 1750)
        Truth.assertThat(formattedDistance).isEqualTo("1,8 km")
    }

    @Test
    fun should_round_down_distance_when_centile_equal_or_less_than_50() {
        val formattedDistance = DistanceFormatter.formatDistance(Locale.FRANCE, 1749)
        Truth.assertThat(formattedDistance).isEqualTo("1,7 km")
    }

}