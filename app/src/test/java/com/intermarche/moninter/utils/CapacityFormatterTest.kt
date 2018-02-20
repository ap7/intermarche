package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test
import java.util.Locale

class CapacityFormatterTest {

    private val locale = Locale.FRANCE

    @Test
    fun should_compute_capacity_for_pvi() {
        val capacity = CapacityFormatter.formatCapacity(locale,
                                                        500,
                                                        1000,
                                                        "g",
                                                        "kg")

        Truth.assertThat(capacity).isEqualTo("500g")
    }

    @Test
    fun should_compute_capacity_for_pup() {
        val capacity = CapacityFormatter.formatCapacity(locale,
                                                        1300,
                                                        1000,
                                                        "g",
                                                        "kg")

        Truth.assertThat(capacity).isEqualTo("1,3kg")
    }

    @Test
    fun should_compute_capacity_for_puv() {
        val capacity = CapacityFormatter.formatCapacity(locale,
                                                        1500,
                                                        1000,
                                                        "ml",
                                                        "l")

        Truth.assertThat(capacity).isEqualTo("1,5l")
    }
}