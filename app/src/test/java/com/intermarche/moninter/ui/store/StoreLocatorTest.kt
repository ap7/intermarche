package com.intermarche.moninter.ui.store

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreServiceUi
import com.intermarche.moninter.ui.store.storeLocator.storesList.toStoreServiceUi
import org.junit.Test

class StoreLocatorTest {

    @Test
    fun access_mode_should_be_null_when_not_delivering_coord() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toStoreServiceUi(false)).isEqualTo(null)
    }

    @Test
    fun access_mode_should_be_shipping_when_delivering_coord() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toStoreServiceUi(true))
            .isEqualTo(StoreServiceUi.SHIPPING)
    }
}
