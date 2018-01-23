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

    @Test
    fun should_convert_json_with_null_product_count_to_category() {
        Truth.assertThat(data.json.category3.toCategory().equals(data.domain.category3))
    }

    @Test
    fun should_convert_json_with_empty_sub_categories_to_category() {
        Truth.assertThat(data.json.category4.toCategory().equals(data.domain.category4))
    }

    @Test
    fun should_convert_json_with_no_sub_categories_to_category() {
        Truth.assertThat(data.json.category2.toCategory().equals(data.domain.category2))
    }

    @Test(expected = NullPointerException::class)
    fun should_throw_exception_when_converting__json_with_null_category_id() {
        data.json.category2.copy(categoryId = null).toCategory()
    }

    @Test(expected = NullPointerException::class)
    fun should_throw_exception_when_converting__json_with_null_name() {
        data.json.category2.copy(name = null).toCategory()
    }
}