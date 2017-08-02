package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test
import java.util.Currency
import java.util.Locale

class PriceFormatterTest {

    @Test
    fun should_round_up_price() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.986)
        Truth.assertThat(formattedPrice).isEqualTo("7,99 €")
    }

    @Test
    fun should_round_up_price_when_third_decimal_digit_is_5() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.985)
        Truth.assertThat(formattedPrice).isEqualTo("7,99 €")
    }

    @Test
    fun should_round_down_price() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.984)
        Truth.assertThat(formattedPrice).isEqualTo("7,98 €")
    }

    @Test
    fun should_force_to_2_decimal_digit() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.9)
        Truth.assertThat(formattedPrice).isEqualTo("7,90 €")
    }

    @Test
    fun should_round_up_price_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.986)
        Truth.assertThat(formattedPrice).isEqualTo("7,99 €")
    }

    @Test
    fun should_round_up_price_when_third_decimal_digit_is_5_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.985)
        Truth.assertThat(formattedPrice).isEqualTo("7,99 €")
    }

    @Test
    fun should_round_down_price_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.984)
        Truth.assertThat(formattedPrice).isEqualTo("7,98 €")
    }

    @Test
    fun should_force_to_2_decimal_digit_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.9)
        Truth.assertThat(formattedPrice).isEqualTo("7,90 €")
    }
}