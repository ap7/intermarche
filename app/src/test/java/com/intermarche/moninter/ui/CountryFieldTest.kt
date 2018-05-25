package com.intermarche.moninter.ui

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.ui.shared.views.form.Field.CountryField
import org.junit.Test

class CountryFieldTest {

    private val country1 = Country("MG", "Midgard")
    private val country2 = Country("CL", "Middle Earth")
    private val country3 = Country("ME", "Mos Espa")
    private val allCountries =  listOf(country1, country2, country3)

    private val field = CountryField(allCountries)

    @Test
    fun should_validate_when_countryName_is_present_in_list() {
        // Given
        val country = country1
        val required = true

        // When
        val (valid, _) = field.validate(country, required)

        // Then
        assertThat(valid).isTrue()
    }

    @Test
    fun should_not_validate_when_countryName_is_not_present_in_list_and_field_is_required() {
        // Given
        val country = Country("Valhalla", "VLH")
        val required = true

        // When
        val (valid, message) = field.validate(country, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(R.string.validation_error_country)
    }

    @Test
    fun should_not_validate_when_countryName_is_not_present_in_list_even_if_field_is_not_required() {
        // Given
        val country = Country("Valhalla", "VLH")
        val required = false

        // When
        val (valid, message) = field.validate(country, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(R.string.validation_error_country)
    }

    @Test
    fun should_validate_when_countryName_is_empty_and_field_is_not_required() {
        // Given
        val country = null
        val required = false

        // When
        val (valid, _) = field.validate(country, required)

        // Then
        assertThat(valid).isTrue()
    }

    @Test
    fun should_not_validate_when_countryName_is_empty_and_field_is_required() {
        // Given
        val country = null
        val required = true

        // When
        val (valid, message) = field.validate(country, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(R.string.signup_error_field_required)
    }
}