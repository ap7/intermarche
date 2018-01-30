package com.intermarche.moninter.data.network.product

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_productjson_to_product() {
        Truth.assertThat(data.json.product.toProduct()).isEqualTo(data.domain.product)
    }
}
