package com.intermarche.moninter.data.network.product.shops

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.product.search.ProductsSearchResponseJson
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.mock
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
        val shopImageUrl = data.json.benefits.imageUrls!!.shopMain
        val expected = data.domain.shop
        Truth.assertThat(shopResponse.toShop(shopImageUrl, scoreLevels = emptyList<ScoreLevel>()))
            .isEqualTo(expected)
    }

    @Test
    fun should_filter_out_unavailable_products_from_shop_if_they_have_promo() {
        // given
        val mockPreferences = mock<SharedPreferences>()
        FeatureFlippingLocal.init(mockPreferences)
        val product = data.json.product
        val unavailableProductWithPromo = data.json.product.copy(stock = 0)
        val expectedProducts = listOf(data.domain.product)

        val shopResponse = data.json.shopResponse.copy(
            defaultCategoryProducts = listOf(
                product,
                unavailableProductWithPromo,
            ),
        )
        val shopImageUrl = data.json.benefits.imageUrls!!.shopMain
        val expected = data.domain.shop.copy(defaultCategoryProducts = expectedProducts)
        // then
        Truth.assertThat(shopResponse.toShop(shopImageUrl, scoreLevels = emptyList<ScoreLevel>()))
            .isEqualTo(expected)
    }

    @Test
    fun should_not_filter_out_unavailable_products_from_shop_if_they_dont_have_promo() {
        // given
        val mockPreferences = mock<SharedPreferences>()
        FeatureFlippingLocal.init(mockPreferences)
        val productResponse = data.json.product
        val unavailableProductWithoutPromoResponse =
            data.json.product.copy(
                stock = 0,
                benefits = emptyList(),
                price = 3.0,
                strikethroughPrice = null,
            )

        val expectedProduct = data.domain.product.copy(strikethroughPrice = null)
        val expectedUnavailableProductWithoutPromo = expectedProduct.copy(
            ean13 = "1111000000008",
            stock = 0,
            benefits = emptyList(),
            initialPrice = 3.0,
            benefitsJson = "{\"avantages\":[]}",
        )
        val expectedProducts = listOf(expectedProduct, expectedUnavailableProductWithoutPromo)

        val shopResponse = data.json.shopResponse.copy(
            defaultCategoryProducts = listOf(
                productResponse,
                unavailableProductWithoutPromoResponse,
            ),
        )
        val shopImageUrl = data.json.benefits.imageUrls!!.shopMain
        val expected = data.domain.shop.copy(defaultCategoryProducts = expectedProducts)
        // then
        Truth.assertThat(shopResponse.toShop(shopImageUrl, scoreLevels = emptyList<ScoreLevel>()))
            .isEqualTo(expected)
    }

    @Test
    fun should_map_category() {
        val categoryResponse = data.json.categoryBeauty
        val expected = data.domain.categoryBeauty
        Truth.assertThat(categoryResponse.toCategory()).isEqualTo(expected)
    }

    @Test
    fun should_map_shop_products_by_category_and_return_metaData_when_metaData_exist() {
        val shopProductsByCategoryResponse = data.json.shopProductsByCategory.copy(
            metadata = ProductsSearchResponseJson.MetadataJson(
                totalProductCount = 21,
                resultsPerPage = 20,
                currentPage = 2,
                totalPages = 2,
            ),
        )
        val expected =
            data.domain.productList.copy(totalCount = 21, lastPageIndex = 2, totalPageCount = 2)
        Truth.assertThat(shopProductsByCategoryResponse.toProductList(1, 1)).isEqualTo(expected)
    }

    @Test
    fun should_return_newTotalProductCount_and_currentPage_when_meta_data_not_exist() {
        // Given
        val shopProductsByCategoryResponse = data.json.shopProductsByCategory
        val newTotalCountPage = 2
        val currentPage = 2
        val expected = data.domain.productList.copy(
            totalCount = newTotalCountPage,
            lastPageIndex = currentPage,
            totalPageCount = 1,
        )
        // When
        val test = shopProductsByCategoryResponse.toProductList(newTotalCountPage, currentPage)

        // Then
        Truth.assertThat(test).isEqualTo(expected)
    }

    @Test
    fun should_map_prospectus_id_in_shop_as_long() {
        Truth.assertThat(
            data.json.shopResponse.copy(prospectusIdAssociated = "test2")
                .toShop(null, emptyList()).prospectusIdAssociated,
        ).isNull()
        Truth.assertThat(
            data.json.shopResponse.copy(prospectusIdAssociated = "13232")
                .toShop(null, emptyList()).prospectusIdAssociated,
        ).isEqualTo(13232L)
        Truth.assertThat(
            data.json.shopResponse.copy(prospectusIdAssociated = null).prospectusIdAssociated,
        )
            .isNull()
    }
}
