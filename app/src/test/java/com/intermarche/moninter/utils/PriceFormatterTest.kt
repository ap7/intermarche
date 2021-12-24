package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import java.util.Currency
import java.util.Locale
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import org.junit.Ignore
import org.junit.Test

class PriceFormatterTest {

    @Test
    fun should_round_up_price() {
        val formattedPrice =
            PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.986)
        Truth.assertThat(formattedPrice).isEqualTo("7,99 €")
    }

    @Test
    fun should_round_up_price_when_third_decimal_digit_is_5() {
        val formattedPrice =
            PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.985)
        Truth.assertThat(formattedPrice).isEqualTo("7,99 €")
    }

    @Test
    fun should_round_down_price() {
        val formattedPrice =
            PriceFormatter.itmPriceFormat(Locale.FRANCE, Currency.getInstance("EUR"), 7.984)
        Truth.assertThat(formattedPrice).isEqualTo("7,98 €")
    }

    @Test
    fun should_force_to_2_decimal_digit() {
        val formattedPrice =
            PriceFormatter.itmPriceFormat(Locale.FRANCE, Currency.getInstance("EUR"), 7.9)
        Truth.assertThat(formattedPrice).isEqualTo("7,90 €")
    }

    @Test
    fun should_force_to_3_decimal_digits() {
        val formattedPrice =
            PriceFormatter.itmPriceFormat(Locale.FRANCE, Currency.getInstance("EUR"), 7.1, 3)
        Truth.assertThat(formattedPrice).isEqualTo("7,100 €")
    }

    @Test
    fun should_force_to_no_decimal_digits() {
        val formattedPrice =
            PriceFormatter.itmPriceFormat(Locale.FRANCE, Currency.getInstance("EUR"), 7.1, 0)
        Truth.assertThat(formattedPrice).isEqualTo("7 €")
    }

    @Test
    fun should_round_to_integer() {
        val formattedPrice =
            PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 7.00, true)
        Truth.assertThat(formattedPrice).isEqualTo("7 €")
    }

    @Test
    fun should_round_up_price_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, currency = null, price = 7.986)
        Truth.assertThat(formattedPrice).isEqualTo("7,99")
    }

    @Test
    fun should_round_up_price_when_third_decimal_digit_is_5_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, currency = null, price = 7.985)
        Truth.assertThat(formattedPrice).isEqualTo("7,99")
    }

    @Test
    fun should_round_down_price_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, currency = null, price = 7.984)
        Truth.assertThat(formattedPrice).isEqualTo("7,98")
    }

    @Test
    fun should_force_to_2_decimal_digit_without_currency() {
        val formattedPrice = PriceFormatter.format(Locale.FRANCE, currency = null, price = 7.9)
        Truth.assertThat(formattedPrice).isEqualTo("7,90")
    }

    @Ignore("work in local not on remote")
    @Test
    fun should_have_correct_outputs_when_intensively_attacked_by_mutliple_threads() {
        /* GIVEN */
        val callables = mutableListOf<Callable<List<Pair<String, String>>>>()
        callables += Callable<List<Pair<String, String>>> {
            (1..999).map {
                val formatted =
                    PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), it.toDouble())
                formatted to "$it,00 €"
            }
        }
        callables += Callable<List<Pair<String, String>>> {
            (1..999).map {
                val formatted =
                    PriceFormatter.format(Locale.FRANCE, Currency.getInstance("USD"), it.toDouble())
                formatted to "$it,00 \$US"
            }
        }
        callables += Callable<List<Pair<String, String>>> {
            (1..999).map {
                val formatted = PriceFormatter.format(Locale.FRANCE, null, price = it.toDouble())
                formatted to "$it,00"
            }
        }
        callables += Callable<List<Pair<String, String>>> {
            (1..999).map {
                val formatted =
                    PriceFormatter.format(Locale.US, Currency.getInstance("EUR"), it.toDouble())
                formatted to "€$it.00"
            }
        }
        callables += Callable<List<Pair<String, String>>> {
            (1..999).map {
                val formatted =
                    PriceFormatter.format(Locale.US, Currency.getInstance("USD"), it.toDouble())
                formatted to "$$it.00"
            }
        }
        callables += Callable<List<Pair<String, String>>> {
            (1..999).map {
                val formatted =
                    PriceFormatter.format(Locale.US, currency = null, price = it.toDouble())
                formatted to "$it.00"
            }
        }

        /* WHEN */
        val fixedThreadPool = Executors.newFixedThreadPool(7)
        val allConcurrentResults = fixedThreadPool.invokeAll(callables)

        /* THEN */
        allConcurrentResults
            .flatMap { it.get() }
            .forEach { (result, expected) ->
                Truth.assertThat(result).isEqualTo(expected)
            }
    }
}
