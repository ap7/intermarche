package com.intermarche.moninter.ui.store

import android.content.Context
import android.content.res.Resources
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import org.junit.Test
import org.mockito.Mockito.verify

class StoreECommerceServicesViewModelTest {

    @Test
    fun should_ui_be_hidden_when_no_service() {
        // Given
        // No service

        // When
        val viewModel = StoreECommerceServicesViewModel(emptyList())

        // Then
        assertThat(viewModel.isShown).isFalse()
    }

    @Test
    fun should_ui_be_shown_with_shipping_drawable_when_SHIPPING_service_is_present() {
        // Given
        val shipping = ECommerceService(SHIPPING, "nextSlot")
        val context = mock<Context>()
        val resources = mock<Resources>()
        given(context.resources).willReturn(resources)
        given(resources.getResourceEntryName(any())).willReturn("")
        given(resources.getString(eq(R.string.delivery_access_mode_shipping))).willReturn("shippingLabel")

        // When
        val viewModel = StoreECommerceServicesViewModel(listOf(shipping))

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.accessModes).hasSize(1)
        assertThat(viewModel.accessModes[0].accessModeDrawable).isEqualTo(R.drawable.ic_mode_de_livraison)
        assertThat(viewModel.accessModes[0].getAccessModeLabel(context)).isEqualTo("shippingLabel")
        assertThat(viewModel.accessModes[0].accessModeSlot).isEqualTo("nextSlot")
    }

    @Test
    fun should_on_access_mode_clicked_invoke_listener() {
        val shipping = ECommerceService(SHIPPING, "nextSlot")
        val onTimesSlotsRequested = mock<(Store.AccessMode) -> Unit>()
        val viewModel = StoreECommerceServicesViewModel(
            listOf(shipping),
            onTimesSlotsRequested = onTimesSlotsRequested,
        )
        // when
        viewModel.accessModes[0].onAccessModeClick()

        // then
        verify(onTimesSlotsRequested, once()).invoke(SHIPPING)
    }
}
