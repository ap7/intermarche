package com.intermarche.moninter.domain.loyalty.voucher

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.BRAND
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.CATEGORY
import com.intermarche.moninter.utils.withPredicates
import org.junit.Test
import org.threeten.bp.ZonedDateTime

class VoucherFilteringRulesTest {

    private val rules = VoucherFilteringRules()


    @Test
    fun should_return_current_list_when_no_filters() {
        //Given
        val voucher1 = voucher(id = "id1")
        val voucher2 = voucher(id = "id2")
        val availableVouchers = listOf(voucher1, voucher2)

        //When
        val obtains = rules.filter(availableVouchers = availableVouchers, filters = emptyList())

        //Then
        Truth.assertThat(obtains).isEqualTo(availableVouchers)
    }


    @Test
    fun should_return_product_that_has_filter_type_BRAND_when_has_brand_filter() {
        //Given
        val brand1 = VoucherFilter("idBrand1", "brand1", BRAND)
        val filters = listOf(brand1)
        val voucher1 = voucher(id = "id1", brands = listOf(brand1.id))
        val voucher2 = voucher(id = "id2")
        val availableVouchers = listOf(voucher1, voucher2)

        //When
        val obtains = rules.filter(
                availableVouchers = availableVouchers,
                filters = filters
        )

        //Then
        Truth.assertThat(obtains).isEqualTo(listOf(voucher1))
    }

    @Test
    fun should_return_product_that_has_filter_type_CATEGORY_when_has_category_filter() {
        //Given
        val category1 = VoucherFilter("idCat1", "category1", CATEGORY)
        val filters = listOf(category1)
        val voucher1 = voucher(id = "id1", categories = listOf(category1.id))
        val voucher2 = voucher(id = "id2")
        val availableVouchers = listOf(voucher1, voucher2)

        //When
        val obtains = rules.filter(
                availableVouchers = availableVouchers,
                filters = filters
        )

        //Then
        Truth.assertThat(obtains).isEqualTo(listOf(voucher1))
    }

    @Test
    fun should_contains_voucher_once_when_has_2filters_applied() {
        //Given
        val brand1 = VoucherFilter("idBrand1", "brand1", BRAND)
        val brand2 = VoucherFilter("idBrand2", "brand2", BRAND)
        val filters = listOf(brand1, brand2)
        val voucher1 = voucher(id = "id1", brands = listOf(brand1.id, brand2.id))
        val voucher2 = voucher(id = "id2")
        val availableVouchers = listOf(voucher1, voucher2)

        //When
        val obtains = rules.filter(
                availableVouchers = availableVouchers,
                filters = filters
        )

        //Then
        assertThat(obtains).isEqualTo(listOf(voucher1))
    }

    @Test
    fun should_not_contains_a_voucher_when_matches_category_but_not_brand() {
        //Given
        val brand1 = VoucherFilter("idBrand1", "brand1", BRAND)
        val category1 = VoucherFilter("idCat1", "category1", CATEGORY)

        val filters = listOf(brand1, category1)
        val voucher1 = voucher(id = "id1", brands = listOf(brand1.id))
        val voucher2 = voucher(id = "id2", categories = listOf(category1.id))
        val voucher3 = voucher(id = "id3", brands = listOf(brand1.id), categories = listOf(category1.id))

        val availableVouchers = listOf(voucher1, voucher2, voucher3)


        //When
        val obtains = rules.filter(
                availableVouchers = availableVouchers,
                filters = filters
        )


        //Then
        assertThat(obtains).isEqualTo(listOf(voucher3))
    }


    /* *****************************************************
     *  GET RELEVANT FILTERS TESTS
     * *****************************************************/

    @Test
    fun should_return_all_filters_from_vouchers_when_none_was_checked() {
        //Given
        val brand1 = VoucherFilter("idBrand1", "brand1", BRAND)

        val category1 = VoucherFilter("idCat1", "category1", CATEGORY)
        val category2 = VoucherFilter("idCat2", "category2", CATEGORY)

        val filters = listOf(category1, category2)
        val voucher2 = voucher(id = "id2", categories = listOf(category1.id))

        val availableVouchers = listOf(voucher2)

        //When
        val obtains = rules.getRelevantFilters(available = availableVouchers,
                                               addedFilters = emptyList(),
                                               allFilters = filters,
                                               type = CATEGORY)

        //Then
        assertThat(obtains).hasSize(1)
        assertThat(obtains).withPredicates().contains { pair ->
            val (filter, count) = pair as Pair<VoucherFilter, Int>
            filter.id == category1.id
                    && filter.name == category1.name
                    && count == 1
        }
    }

    @Test
    fun should_return_matching_filters_when_after_selecting_Brands_and_displaying_categorys() {
        //Given
        val brand1 = VoucherFilter("idBrand1", "brand1", BRAND)

        val category1 = VoucherFilter("idCat1", "category1", CATEGORY)
        val category2 = VoucherFilter("idCat2", "category2", CATEGORY)
        val category3 = VoucherFilter("idCat3", "category3", CATEGORY)

        val filters = listOf(category1, category2, category3)
        val voucher1 = voucher(id = "id1", brands = listOf(brand1.id), categories = listOf(category1.id))
        val voucher2 = voucher(id = "id2", brands = listOf(brand1.id), categories = listOf(category1.id))
        val voucher3 = voucher(id = "id3", categories = listOf(category3.id))

        val availableVouchers = listOf(voucher1, voucher2, voucher3)
        val addedFilters = listOf(brand1)


        //When
        val obtains = rules.getRelevantFilters(available = availableVouchers,
                                               addedFilters = addedFilters,
                                               allFilters = filters,
                                               type = CATEGORY)

        //Then
        assertThat(obtains).hasSize(1)
        assertThat(obtains).withPredicates().contains { pair ->
            val (filter, count) = pair as Pair<VoucherFilter, Int>
            filter.id == category1.id
                    && filter.name == category1.name
                    && count == 2
        }

    }

    @Test
    fun should_return_all_categorys_when_after_selecting_categorys_then_brand_then_categorys_opened() {
        //Given
        val brand1 = VoucherFilter("idBrand1", "brand1", BRAND)

        val category1 = VoucherFilter("idCat1", "category1", CATEGORY)
        val category2 = VoucherFilter("idCat2", "category2", CATEGORY)
        val category3 = VoucherFilter("idCat3", "category3", CATEGORY)

        val filters = listOf(category1, category2, category3)
        val voucher1 = voucher(id = "id1", brands = listOf(brand1.id), categories = listOf(category1.id))
        val voucher2 = voucher(id = "id2", brands = listOf(brand1.id), categories = listOf(category1.id))
        val voucher3 = voucher(id = "id3", categories = listOf(category3.id))
        val voucher4 = voucher(id = "id4", brands = listOf(brand1.id), categories = listOf(category2.id))

        val availableVouchers = listOf(voucher1, voucher2, voucher3, voucher4)
        val addedFilters = listOf(category1, brand1)


        //When
        val obtains = rules.getRelevantFilters(available = availableVouchers,
                                               addedFilters = addedFilters,
                                               allFilters = filters,
                                               type = CATEGORY)

        //Then
        assertThat(obtains).hasSize(2)
        assertThat(obtains).withPredicates().contains { pair ->
            val (filter, count) = pair as Pair<VoucherFilter, Int>
            filter.id == category1.id
                    && filter.name == category1.name
                    && count == 2
        }
        assertThat(obtains).withPredicates().contains { pair ->
            val (filter, count) = pair as Pair<VoucherFilter, Int>
            filter.id == category2.id
                    && filter.name == category2.name
                    && count == 1
        }
    }

    @Test
    fun should_keep_added_filters_when_count_is_0_but_selected() {
        //Given
        val brand1 = VoucherFilter("idBrand1", "brand1", BRAND)
        val brand2 = VoucherFilter("idBrand2", "brand2", BRAND)
        val brand3 = VoucherFilter("idBrand3", "brand3", BRAND)

        val category1 = VoucherFilter("idCat1", "category1", CATEGORY)
        val category2 = VoucherFilter("idCat2", "category2", CATEGORY)
        val category3 = VoucherFilter("idCat3", "category3", CATEGORY)

        val filters = listOf(brand1, brand2, brand3)
        val voucher1 = voucher(id = "id1", brands = listOf(brand1.id), categories = listOf(category1.id))
        val voucher2 = voucher(id = "id2", brands = listOf(brand1.id), categories = listOf(category1.id))
        val voucher3 = voucher(id = "id3", brands = listOf(brand2.id), categories = listOf(category3.id))
        val voucher4 = voucher(id = "id4", brands = listOf(brand1.id), categories = listOf(category2.id))

        val availableVouchers = listOf(voucher1, voucher2, voucher3, voucher4)
        val addedFilters = listOf(brand1, brand2, category3)


        //When
        val obtains = rules.getRelevantFilters(available = availableVouchers,
                                               addedFilters = addedFilters,
                                               allFilters = filters,
                                               type = BRAND)

        //Then
        assertThat(obtains).hasSize(2)
        assertThat(obtains).withPredicates().contains { pair ->
            val (filter, count) = pair as Pair<VoucherFilter, Int>
            filter.id == brand1.id
                    && filter.name == brand1.name
                    && count == 0
        }
        assertThat(obtains).withPredicates().contains { pair ->
            val (filter, count) = pair as Pair<VoucherFilter, Int>
            filter.id == brand2.id
                    && filter.name == brand2.name
                    && count == 1
        }
    }


    /* ****************************************
   * Helper methods
   * ****************************************/

    private fun voucher(id: String,
                        label: String = "LABEL",
                        amount: Double = 0.0,
                        brands: List<String> = emptyList(),
                        categories: List<String> = emptyList()): DownloadableVoucher {
        return DownloadableVoucher(
                id = id,
                itmId = "itm_$id",
                label = label,
                amount = amount,
                description = "description",
                endAvailability = ZonedDateTime.now(),
                startAvailability = ZonedDateTime.now(),
                headline = "headline",
                imageUrl = "imageUrl",
                thumbnailUrl = "thumbnailUrl",
                uri = "uri",
                brands = brands,
                categories = categories
        )
    }
}