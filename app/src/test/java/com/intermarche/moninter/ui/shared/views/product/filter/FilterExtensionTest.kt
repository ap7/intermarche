package com.intermarche.moninter.ui.shared.views.product.filter

import com.google.common.truth.Truth
import org.junit.Test

class FilterExtensionTest {

    @Test
    fun testMatchIsOriginFranceFilter() {
        Truth.assertThat(QueryFixtures.filter11.isOriginFranceFilter()).isFalse()
        Truth.assertThat(QueryFixtures.filterOriginFrance.isOriginFranceFilter()).isTrue()
    }
}
