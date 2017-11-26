package com.intermarche.moninter.data.network.product.category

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
    fun should_convert_to_category() {
        Truth.assertThat(data.json.category1.toCategory().equals(data.domain.category1))
    }
}