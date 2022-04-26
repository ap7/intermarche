package com.intermarche.moninter.ui.product.details

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ORIGIN_INFO_KEY
import com.intermarche.moninter.domain.product.details.OriginInfo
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
    fun should_remove_dash_form_origin_value_mandatory() {
        given(context.getString(R.string.not_disclosed)).willReturn(
            "Non communiqué"
        )
        Truth.assertThat(OriginInfo(ORIGIN_INFO_KEY.FISHING_ZONE, "-").formatValue(context))
            .contains("Non communiqué")
    }

    @Test
    fun should_keep_dash_form_origin_value_no_ma() {
        Truth.assertThat(OriginInfo(ORIGIN_INFO_KEY.TREATMENT, "-").formatValue(context))
            .isEqualTo("-")
    }

    @Test
    fun should_format_origin_highlighted_and_capitalized_value() {
        Truth.assertThat(
            OriginInfo(
                ORIGIN_INFO_KEY.FISHING_ZONE,
                "mer du nord"
            ).formatValue(context)
        )
            .isEqualTo("<big>Mer Du Nord</big>")
    }

    @Test
    fun should_format_origin_not_highligted_and_capitalized_value() {
        Truth.assertThat(OriginInfo(ORIGIN_INFO_KEY.BORN_AT, "mer du nord").formatValue(context))
            .isEqualTo("Mer Du Nord")
    }
}
