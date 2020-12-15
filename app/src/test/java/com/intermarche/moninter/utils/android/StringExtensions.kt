package com.intermarche.moninter.utils.android

import com.apptentive.android.sdk.debug.Assert.assertFalse
import com.apptentive.android.sdk.debug.Assert.assertTrue
import org.junit.Assert
import org.junit.Test

class StringExtensions {

    val html_string = "<p>Pellentesque habitant ><font color=\"#EF1033\">morbi tristique senectus</font> et netus et malesuada fames ac turpis egestas.</p>"

    val non_html_string = "Pellentesque habitant morbi tristique senectus et netus et malesuada fames ac turpis egestas. Vestibulum tortor quam, feugiat vitae, ultricies eget, tempor sit amet, ante. Donec eu libero sit amet quam egestas semper. Aenean ultricies mi vitae est."

    @Test
    fun contains_html() {
        assertTrue(html_string.containsHtml())
        assertFalse(non_html_string.containsHtml())
    }

    @Test
    fun shouldGetAllErrorValues() {
        // Given
        val errorText = "The maximum volume {{maxVolume=60L}}L is exceeded {{orderVolume=62,000L}}L"

        // When
        val values = errorText.getErrorTextValues()

        // Then
        Assert.assertEquals("60L", values["maxVolume"])
        Assert.assertEquals("62,000L", values["orderVolume"])
    }

    @Test
    fun shouldGetEmptyListValues() {
        // Given
        val errorText = "The maximum volume."

        // When
        val values = errorText.getErrorTextValues()

        // Then
        Assert.assertEquals(0, values.size)

    }
}