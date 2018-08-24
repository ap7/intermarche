package com.intermarche.moninter.data.network.product.shops

import com.google.common.truth.Truth
import org.junit.Test

class MappingTest {

    private val data = Data()

    @Test
    fun should_map_home_shops() {
        val homeShopsResponse = data.json.shopsLightResponse
        val expected = data.domain.homeShops
        Truth.assertThat(homeShopsResponse.toHomeShops()).isEqualTo(expected)
    }

    @Test
    fun should_map_home_shop() {
        val homeShopResponse = data.json.benefits
        val expected = data.domain.benefits
        Truth.assertThat(homeShopResponse.toHomeShop()).isEqualTo(expected)
    }

    @Test
    fun should_map_shop() {
        val shopResponse = data.json.shopResponse
        val shopImageUrl = data.json.benefits.imageUrls!![0]
        val expected = data.domain.shop
        Truth.assertThat(shopResponse.toShop(shopImageUrl)).isEqualTo(expected)
    }

    @Test
    fun should_map_category() {
        val categoryResponse = data.json.categoryBeauty
        val expected = data.domain.categoryBeauty
        Truth.assertThat(categoryResponse.toCategory()).isEqualTo(expected)
    }

    @Test
    fun should_map_shop_products_by_category() {
        val shopProductsByCategoryResponse = data.json.shopProductsByCategory
        val expected = data.domain.productList
        Truth.assertThat(shopProductsByCategoryResponse.toProductList(1, 1)).isEqualTo(expected)
    }

}
