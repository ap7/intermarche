package com.intermarche.moninter.data.network.product.search

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class MappingTest {
    @Mock
    lateinit var mockPrefs: SharedPreferences

    @Before
    fun setup() {
        FeatureFlippingLocal.isTesting = true
        FeatureFlippingLocal.init(mockPrefs)
    }

    @Test
    fun should_map_order_to_croissant() {
        Truth.assertThat(Query.SortOrder.ASCENDING.toJson()).isEqualTo("CROISSANT")
    }

    @Test
    fun should_map_order_to_decroissant() {
        Truth.assertThat(Query.SortOrder.DESCENDING.toJson()).isEqualTo("DECROISSANT")
    }

    @Test
    fun should_map_criteria_to_favoris() {
        Truth.assertThat(Query.SortCriteria.FAVOURITES.toJson()).isEqualTo("FAVORIS")
    }

    @Test
    fun should_map_criteria_to_pertinencee() {
        Truth.assertThat(Query.SortCriteria.RELEVANCE.toJson()).isEqualTo("PERTINENCE")
    }

    @Test
    fun should_map_criteria_to_prix() {
        Truth.assertThat(Query.SortCriteria.PRICE.toJson()).isEqualTo("PRIX")
    }

    @Test
    fun should_map_criteria_to_prixkg() {
        Truth.assertThat(Query.SortCriteria.PRICE_PER_KILO.toJson()).isEqualTo("PRIXKG")
    }

    @Test
    fun should_map_criteria_to_marque() {
        Truth.assertThat(Query.SortCriteria.BRAND.toJson()).isEqualTo("MARQUE")
    }

    @Test
    fun should_map_int_to_filter_brand() {
        Truth.assertThat(1.toFilterType()).isEqualTo(FilterType.BRAND)
    }

    @Test
    fun should_map_int_to_filter_criteria() {
        Truth.assertThat(2.toFilterType()).isEqualTo(FilterType.CRITERIA)
    }

    @Test
    fun should_map_int_to_filter_promo() {
        Truth.assertThat(3.toFilterType()).isEqualTo(FilterType.PROMO)
    }

    @Test
    fun should_map_int_to_filter_category() {
        Truth.assertThat(4.toFilterType()).isEqualTo(FilterType.CATEGORY)
    }

    @Test
    fun should_map_fancy_int_to_filter_category() {
        Truth.assertThat(6.toFilterType()).isNull()
    }

    @Test
    fun should_map_filter_brand_to_json() {
        Truth.assertThat(FilterType.BRAND.toJson()).isEqualTo(1)
    }

    @Test
    fun should_map_filter_criteria_to_json() {
        Truth.assertThat(FilterType.CRITERIA.toJson()).isEqualTo(2)
    }

    @Test
    fun should_map_filter_promo_to_json() {
        Truth.assertThat(FilterType.PROMO.toJson()).isEqualTo(3)
    }

    @Test
    fun should_map_filter_category_to_json() {
        Truth.assertThat(FilterType.CATEGORY.toJson()).isEqualTo(4)
    }

    @Test
    fun should_map_filter_to_json() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(data.domain.filter.toJson()).isEqualTo(data.json.filter)
    }

    @Test
    fun should_map_json_to_filter() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(data.json.filter.toFilter()).isEqualTo(data.domain.filter)
    }

    @Test
    fun should_map_to_null_when_type_of_filter_is_not_valid() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(data.json.filter.copy(type = 6).toFilter()).isNull()
    }

    @Test
    fun should_map_json_to_filter_with_category() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(
            data.json.filter.copy(
                category = ProductSearchFilterJson.FilterCategoryJson(
                    categoryId = 324,
                    categoryName = "test",
                ),
            ).toFilter(),
        ).isEqualTo(
            data.domain.filter.copy(
                type = FilterType.CustomType(
                    name = "test",
                    id = 324,
                    parentType = 1,
                ),
            ),
        )
    }

    @Test
    fun should_map_response_to_product_list() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(data.json.response.toProductList()).isEqualTo(data.domain.productList)
    }

    @Test
    fun should_map_response_to_product_list_and() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(
            data.json.response.copy(
                filters = listOf(data.json.filter, data.json.filter.copy(id = 12342, type = 76)),
            ).toProductList(),
        ).isEqualTo(data.domain.productList)
    }

    @Test
    fun should_map_response_to_product_list_with_category_lucky_cart() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(
            data.json.response.copy(
                data.json.response.metadata.copy(
                    categories = listOf(
                        MetadataSearchCategory(categoryId = "1", productCount = 12),
                        MetadataSearchCategory(categoryId = "2", productCount = 23),
                        MetadataSearchCategory(categoryId = "3", 100),
                        MetadataSearchCategory("5", null),
                        MetadataSearchCategory(null, null),
                        MetadataSearchCategory(null, 111),
                    ),
                ),
            ).toProductList(),
        ).isEqualTo(data.domain.productList.copy(luckyCartSearchCategoryId = "3"))
    }

    @Test
    fun should_map_query_to_with_mkp_on_mkp_v2_on_json() {
        // Given
        val data = Data()

        // Then
        Truth.assertThat(
            data.domain.query.copy(
                catalogType = listOf(
                    CatalogType.PDV,
                    CatalogType.MKP,
                ),
            ).toJson(),
        ).isEqualTo(data.json.queryMkpON)
    }
}
