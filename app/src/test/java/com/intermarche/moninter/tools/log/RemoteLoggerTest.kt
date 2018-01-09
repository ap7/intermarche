package com.intermarche.moninter.tools.log

import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import com.google.common.truth.Truth
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Test

class RemoteLoggerTest {

    @Test
    fun should_send_event() {
        // Given
        val answers = mock<Answers>()
        // When
        RemoteLogger(answers).log(RemoteLogger.Event("name"))
        // Then
        then(answers).should(once()).logCustom(any())
    }

    @Test
    fun should_convert_event_to_custom_event() {
        // Given
        val event = RemoteLogger.Event("name")
        val expected = CustomEvent("name")
        // Then
        Truth.assertThat(event.toCustomEvent().toString()).isEqualTo(expected.toString())
    }

    @Test
    fun should_convert_event_with_attributes_to_custom_event() {
        // Given
        val event = RemoteLogger.Event("name", listOf(RemoteLogger.Event.Attribute.StringAttribute("param1", "value1"),
                                                      RemoteLogger.Event.Attribute.NumberAttribute("param2", 2)))
        val expected = CustomEvent("name").putCustomAttribute("param1", "value1").putCustomAttribute("param2", 2)
        // Then
        Truth.assertThat(event.toCustomEvent().toString()).isEqualTo(expected.toString())
    }
}