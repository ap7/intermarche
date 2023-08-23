package com.intermarche.moninter.ui.store

import org.junit.Assert.assertEquals
import org.junit.Test

class StoreClusterItemTest {

    @Test
    fun should_get_right_icon() {
        // given
        val storeClusterItem1 = StoreClusterItem(
            StoreCellLayout.Model(
                Data().domain.store,
                "Label",
                "Details",
                3,
                false,
            ),
        )
        val storeClusterItem2 = StoreClusterItem(
            StoreCellLayout.Model(
                Data().domain.store.copy(isEcommerceOnly = true),
                "Label",
                "Details",
                3,
                false,
            ),
        )

        // when
        val icon1 = storeClusterItem1.getIcon(false)
        val icon2 = storeClusterItem1.getIcon(true)
        val icon3 = storeClusterItem2.getIcon(false)
        val icon4 = storeClusterItem2.getIcon(true)

        // then
        assertEquals(ICON_STORE, icon1)
        assertEquals(ICON_STORE_SELECTED, icon2)
        assertEquals(ICON_ECOMMERCE_ONLY, icon3)
        assertEquals(ICON_ECOMMERCE_ONLY_SELECTED, icon4)
    }
}
