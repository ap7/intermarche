package com.intermarche.moninter.data.network.product.search

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.given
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
        Truth.assertThat(1.toFilterType()).isEqualTo(Query.Filter.Type.BRAND)
    }

    @Test
    fun should_map_int_to_filter_criteria() {
        Truth.assertThat(2.toFilterType()).isEqualTo(Query.Filter.Type.CRITERIA)
    }

    @Test
    fun should_map_int_to_filter_promo() {
        Truth.assertThat(3.toFilterType()).isEqualTo(Query.Filter.Type.PROMO)
    }

    @Test
    fun should_map_int_to_filter_category() {
        Truth.assertThat(4.toFilterType()).isEqualTo(Query.Filter.Type.CATEGORY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_map_fancy_int_to_filter_category() {
        6.toFilterType()
    }

    @Test
    fun should_map_filter_brand_to_json() {
        Truth.assertThat(Query.Filter.Type.BRAND.toJson()).isEqualTo(1)
    }

    @Test
    fun should_map_filter_criteria_to_json() {
        Truth.assertThat(Query.Filter.Type.CRITERIA.toJson()).isEqualTo(2)
    }

    @Test
    fun should_map_filter_promo_to_json() {
        Truth.assertThat(Query.Filter.Type.PROMO.toJson()).isEqualTo(3)
    }

    @Test
    fun should_map_filter_category_to_json() {
        Truth.assertThat(Query.Filter.Type.CATEGORY.toJson()).isEqualTo(4)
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
    fun should_map_response_to_product_list() {
        // Given
        val data = Data()
        // Then
        Truth.assertThat(data.json.response.toProductList()).isEqualTo(data.domain.productList)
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
                        MetadataSearchCategory(null, 111)
                    )
                )
            ).toProductList()
        ).isEqualTo(data.domain.productList.copy(luckyCartSearchCategoryId = "3"))
    }

    @Test
    fun should_map_query_to_with_mkp_off_json() {
        // Given
        val data = Data()
        given(mockPrefs.getBoolean("marketplace", false)).willAnswer { false }
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { false }

        // Then
        Truth.assertThat(data.domain.query.toJson()).isEqualTo(data.json.queryMkpOFF)
    }

    @Test
    fun should_map_query_to_with_mkp_on_mkp_v2_off_json() {
        // Given
        val data = Data()
        given(mockPrefs.getBoolean("marketplace", false)).willAnswer { true }
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { false }

        // Then
        Truth.assertThat(data.domain.query.toJson()).isEqualTo(data.json.queryMkpON)
    }

    @Test
    fun should_map_query_to_with_mkp_off_mkp_v2_on_json() {
        // Given
        val data = Data()
        given(mockPrefs.getBoolean("marketplace", false)).willAnswer { false }
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { true }

        // Then
        Truth.assertThat(data.domain.query.toJson()).isEqualTo(data.json.queryMkpON)
    }

    @Test
    fun should_map_query_to_with_mkp_on_mkp_v2_on_json() {
        // Given
        val data = Data()
        given(mockPrefs.getBoolean("marketplace", false)).willAnswer { true }
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { true }

        // Then
        Truth.assertThat(data.domain.query.toJson()).isEqualTo(data.json.queryMkpON)
    }
}
