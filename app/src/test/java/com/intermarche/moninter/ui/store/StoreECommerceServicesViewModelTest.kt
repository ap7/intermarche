package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test


class StoreECommerceServicesViewModelTest {

    @Test
    fun should_ui_be_hidden_when_no_service() {
        // Given
        // No service

        // When
        val viewModel = StoreECommerceServicesViewModel(null)

        // Then
        assertThat(viewModel.isShown).isFalse()
        assertThat(viewModel.accessModes).isNull()
    }

    @Test
    fun should_ui_be_shown_with_shipping_drawable_when_SHIPPING_service_is_present() {
        // Given
        val shipping = ECommerceService(SHIPPING, "nextSlot")
        val context = mock<Context>()
        given(context.getString(eq(R.string.delivery_access_mode_shipping))).willReturn("shippingLabel")

        // When
        val viewModel = StoreECommerceServicesViewModel(listOf(shipping))

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.accessModes).hasSize(1)
        assertThat(viewModel.accessModes!![0].accessModeDrawable).isEqualTo(R.drawable.ic_shipping)
        assertThat(viewModel.accessModes!![0].getAccessModeLabel(context)).isEqualTo("shippingLabel")
        assertThat(viewModel.accessModes!![0].accessModeSlot).isEqualTo("nextSlot")
    }
}