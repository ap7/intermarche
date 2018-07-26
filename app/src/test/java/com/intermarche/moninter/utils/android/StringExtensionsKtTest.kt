package com.intermarche.moninter.utils.android

import com.google.common.truth.Truth
import org.junit.Test

import org.junit.Assert.*

class StringExtensionsKtTest {

    @Test
    fun should_transform_string_to_slugifyString_when_toSlugifyCall() {
        //Given
        val stringValue = "Preparez la rentrée dans l'ordre œ@a"
        val expected = "preparez_la_rentree_dans_lordre_oeata"

        //When
       val result = stringValue.toSlugify()

        //Then
        Truth.assertThat(result).isEqualTo(expected)
    }
}