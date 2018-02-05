package com.intermarche.moninter.ui.store

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.ECommerceService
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

        // When
        val viewModel = StoreECommerceServicesViewModel(listOf(shipping))

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.accessModes).hasSize(1)
        assertThat(viewModel.accessModes!![0].accessModeDrawable).isEqualTo(R.drawable.ic_shipping)
        assertThat(viewModel.accessModes!![0].accessModeLabel).isEqualTo("Livraison")
        assertThat(viewModel.accessModes!![0].accessModeSlot).isEqualTo("nextSlot")
    }
}