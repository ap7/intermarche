package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class BenefitRulesTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_compute_paid_units_for_unit_bundle_discount() {
        // Given
        val discount = data.unitBundleDiscount.copy(value = 2.0,
                                                    bundleSize = 5)
        val expected = 3
        // When
        val paidUnits = discount.paidUnits
        // Then
        Truth.assertThat(paidUnits).isEqualTo(expected)
    }

    @Test
    fun should_compute_free_units_for_unit_bundle_discount() {
        // Given
        val discount = data.unitBundleDiscount.copy(value = 2.0,
                                                    bundleSize = 5)
        val expected = 2
        // When
        val freeUnits = discount.freeUnits
        // Then
        Truth.assertThat(freeUnits).isEqualTo(expected)
    }
}
