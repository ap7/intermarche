package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.checkout.ErrorMapper.Companion.getErrorTextValues
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorMapperTest {

    val errorMapper = object : ErrorMapper {
        override fun getErrorFromException(throwable: Throwable): Throwable = throwable
    }

    @Test
    fun should_parse_key_value_from_error_message() {
        // Given
        val message = "Cannot make online payment {{cause=REFUSED_PAYMENT_CARD}}, try another payment method"

        // When
        val res = getErrorTextValues(message)

        // Then
        assertEquals(mapOf("cause" to "REFUSED_PAYMENT_CARD"), res)
    }

    @Test
    fun should_parse_many_keys_values_from_error_message() {
        // Given
        val message = "The maximum volume {{maxVolume=60}}L is exceeded {{orderVolume=62,000}}L"

        // When
        val res = getErrorTextValues(message)

        // Then
        assertEquals(
            mapOf(
                "maxVolume" to "60",
                "orderVolume" to "62,000",
            ),
            res,
        )
    }

    @Test
    fun should_not_error_on_empty() {
        // Given
        val message = "Cannot make online payment"

        // When
        val res = getErrorTextValues(message)

        // Then
        assertEquals(emptyMap<String, String>(), res)
    }
}
