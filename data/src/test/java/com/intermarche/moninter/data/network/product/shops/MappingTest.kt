package com.intermarche.moninter.data.network.product.shops

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.product.search.ProductsSearchResponseJson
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
    fun should_filter_out_unavailable_products_from_shop() {
        //given
        val product = data.json.product
        val unavailableProduct = data.json.product.copy(stock = 0)
        val shopResponse = data.json.shopResponse.copy(defaultCategoryProducts = listOf(product, unavailableProduct))
        val shopImageUrl = data.json.benefits.imageUrls!![0]
        val expected = data.domain.shop
        //then
        Truth.assertThat(shopResponse.toShop(shopImageUrl)).isEqualTo(expected)
    }

    @Test
    fun should_map_category() {
        val categoryResponse = data.json.categoryBeauty
        val expected = data.domain.categoryBeauty
        Truth.assertThat(categoryResponse.toCategory()).isEqualTo(expected)
    }

    @Test
    fun should_map_shop_products_by_category_and_return_metaData_when_metaData_exist() {
        val shopProductsByCategoryResponse = data.json.shopProductsByCategory.copy(metadata = ProductsSearchResponseJson.MetadataJson(totalProductCount = 21, resultsPerPage = 20, currentPage = 2, totalPages = 2))
        val expected = data.domain.productList.copy(totalCount = 21, lastPageIndex = 2, totalPageCount = 2)
        Truth.assertThat(shopProductsByCategoryResponse.toProductList(1, 1)).isEqualTo(expected)
    }


    @Test
    fun should_return_newTotalProductCount_and_currentPage_when_meta_data_not_exist() {
        //Given
        val shopProductsByCategoryResponse = data.json.shopProductsByCategory
        val newTotalCountPage = 2
        val currentPage = 2
        val expected = data.domain.productList.copy(totalCount = newTotalCountPage, lastPageIndex = currentPage, totalPageCount = 1)
        //When
        val test = shopProductsByCategoryResponse.toProductList(newTotalCountPage, currentPage)

        //Then
        Truth.assertThat(test).isEqualTo(expected)
    }
}
