package com.intermarche.moninter.ui.product.details

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.given
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProductInfoViewModelTest {
    @Mock
    lateinit var context: Context

    @Test
    fun should_remove_dash_form_origin_value() {
        given(context.getString(R.string.not_disclosed)).willReturn(
            "Non communiqué",
        )
        val originItems: Map<String, String> = mutableMapOf("paysNaissance" to "-")
        Truth.assertThat(originItems.entries.first().value.formatOriginValue(context))
            .contains("Non communiqué")
    }

    @Test
    fun should_format_origin_highlighted_and_capitalized_value() {
        val originItems: Map<String, String> = mutableMapOf("paysNaissance" to "mer du nord")

        Truth.assertThat(
            originItems.entries.first().value.formatOriginValue(context, true),
        )
            .isEqualTo("<big>Mer Du Nord</big>")
    }

    @Test
    fun should_format_origin_not_highligted_and_capitalized_value() {
        val originItems: Map<String, String> = mutableMapOf("paysNaissance" to "mer du nord")

        Truth.assertThat(originItems.entries.first().value.formatOriginValue(context))
            .isEqualTo("Mer Du Nord")
    }
}
