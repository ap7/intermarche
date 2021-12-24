package com.intermarche.moninter.data.network

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.ConflictNameSoppingListException
import org.junit.Assert
import org.junit.Test

class ErrorJsonTest {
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

    @Test
    fun should_get_name_shopping_form_error() {
        // Given
        val errorText = "Shopping list {{name=test}} already exists"
        // when
        val name =
            errorText.getErrorTextValues()[ConflictNameSoppingListException.NAME_SHOPPING_LIST_KEY]
        Truth.assertThat(name).isEqualTo("test")
    }
}
