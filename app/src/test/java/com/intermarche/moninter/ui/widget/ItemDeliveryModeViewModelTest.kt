package com.intermarche.moninter.ui.widget

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import org.junit.Test

class ItemDeliveryModeViewModelTest {

    private val viewModel = ItemDeliveryModeViewModel()

    @Test
    fun testLayout() {
        assertThat(viewModel.layout).isEqualTo(R.layout.header_item_delivery_mode)
    }

    @Test
    fun testVariable() {
        assertThat(viewModel.variable).isEqualTo(BR.viewModel)
    }
}
