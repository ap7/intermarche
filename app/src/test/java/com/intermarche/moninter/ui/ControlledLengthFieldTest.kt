package com.intermarche.moninter.ui

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.ui.shared.views.form.Field.ControlledLengthField
import org.junit.Test

class ControlledLengthFieldTest {

    private val tooShortError = 1
    private val tooLongError = 2

    @Test
    fun should_fail_when_message_too_short() {
        // Given
        val field = ControlledLengthField(
                minLength = 5,
                minLengthMessage = tooShortError
        )
        val required = true
        val text = "1234"

        // When
        val (valid, message) = field.validate(text, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(tooShortError)
    }

    @Test
    fun should_fail_when_message_too_short_even_if_not_required() {
        // Given
        val field = ControlledLengthField(
                minLength = 5,
                minLengthMessage = tooShortError
        )
        val required = false
        val text = "1234"

        // When
        val (valid, message) = field.validate(text, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(tooShortError)
    }

    @Test
    fun should_succeed_when_message_long_enough() {
        // Given
        val field = ControlledLengthField(
                minLength = 5,
                minLengthMessage = tooShortError
        )
        val required = true
        val text = "12345"

        // When
        val (valid, _) = field.validate(text, required)

        // Then
        assertThat(valid).isTrue()
    }

    @Test
    fun should_fail_when_message_too_long() {
        // Given
        val field = ControlledLengthField(
                maxLength = 5,
                maxLengthMessage = tooLongError
        )
        val required = true
        val text = "123456"

        // When
        val (valid, message) = field.validate(text, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(tooLongError)
    }

    @Test
    fun should_fail_when_message_too_long_even_if_not_required() {
        // Given
        val field = ControlledLengthField(
                maxLength = 5,
                maxLengthMessage = tooLongError
        )
        val required = false
        val text = "123456"

        // When
        val (valid, message) = field.validate(text, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(tooLongError)
    }

    @Test
    fun should_succeed_when_message_short_enough() {
        // Given
        val field = ControlledLengthField(
                maxLength = 5,
                maxLengthMessage = tooLongError
        )
        val required = true
        val text = "12345"

        // When
        val (valid, _) = field.validate(text, required)

        // Then
        assertThat(valid).isTrue()
    }

    @Test
    fun should_fail_when_message_too_short_and_max_is_set_too() {
        // Given
        val field = ControlledLengthField(
                minLength = 5,
                minLengthMessage = tooShortError,
                maxLength = 10,
                maxLengthMessage = tooLongError
        )
        val required = true
        val text = "1234"

        // When
        val (valid, message) = field.validate(text, required)

        // Then
        assertThat(valid).isFalse()
        assertThat(message).isEqualTo(tooShortError)
    }

    @Test
    fun should_succeed_when_message_between_bounds() {
        // Given
        val field = ControlledLengthField(
                minLength = 5,
                minLengthMessage = tooShortError,
                maxLength = 10,
                maxLengthMessage = tooLongError
        )
        val required = true
        val text = "12345678"

        // When
        val (valid, _) = field.validate(text, required)

        // Then
        assertThat(valid).isTrue()
    }

}