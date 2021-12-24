package com.intermarche.moninter.ui.account.loyalty.voucher

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.BRAND
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.CATEGORY
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilteringRules
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.withPredicates
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class VoucherCountAvailableAndFiltersViewModelTest {

    @Mock
    private lateinit var voucherFilteringRules: VoucherFilteringRules

    @Mock
    private lateinit var onOpenFilterclick: () -> Unit

    @Mock
    private lateinit var onFilterButtonClick: () -> Unit

    @Mock
    private lateinit var onNewFilterSelected: () -> Unit

    @Mock
    private lateinit var onBackClick: () -> Unit

    private lateinit var viewModel: VoucherCountAvailableAndFiltersViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()

        viewModel = VoucherCountAvailableAndFiltersViewModel(
            voucherFilterRules = voucherFilteringRules,
            onOpenFilterClick = onOpenFilterclick,
            onFilterButtonClick = onFilterButtonClick,
            onNewFilterSelected = onNewFilterSelected,
            onBackClick = onBackClick

        )

        given(voucherFilteringRules.getRelevantFilters(any(), any(), any(), any())).willAnswer {
            (it.arguments[2] as List<VoucherFilter>).map { it to 1 }
        }
    }

    @Test
    fun should_open_filters_when_open_filters() {
        // When
        viewModel.openFilters()

        // Then
        verify(onFilterButtonClick).invoke()
    }

    @Test
    fun should_load_categories_and_title_when_open_categories() {
        // Given
        val category1 = VoucherFilter("id1", "Category1", CATEGORY)
        val category2 = VoucherFilter("id2", "Category2", CATEGORY)
        viewModel.brandsFiltersList = emptyList()
        viewModel.categoriesFiltersList = listOf(category1, category2)
        val voucher1 = voucher("id1", categories = listOf(category1.id, category2.id))
        viewModel.available = listOf(voucher1)

        // When
        viewModel.openCategories()

        // Then
        verify(onOpenFilterclick).invoke()
        Truth.assertThat(viewModel.loadedFilters).isNotEmpty()
        Truth.assertThat((viewModel.loadedFilters[0] as VouchersFilterItemViewModel).item)
            .isEqualTo(category1)
        Truth.assertThat((viewModel.loadedFilters[1] as VouchersFilterItemViewModel).item)
            .isEqualTo(category2)
        Truth.assertThat(viewModel.titleTextRes).isEqualTo(R.string.voucher_filters_categories)
    }

    @Test
    fun should_filter_category_be_selected_when_it_was_previously_selected() {
        // Given
        val category1 = VoucherFilter("id1", "category1", CATEGORY)
        val category2 = VoucherFilter("id2", "category2", CATEGORY)
        viewModel.categoriesFiltersList = listOf(category1, category2)

        val voucher1 = voucher("id1", categories = listOf(category1.id, category2.id))
        viewModel.available = listOf(voucher1)
        viewModel.addedFiltersList.add(category1)

        // When
        viewModel.openCategories()

        // Then
        Truth.assertThat(viewModel.loadedFilters).isNotEmpty()
        Truth.assertThat(viewModel.loadedFilters).hasSize(2)
        Truth.assertThat((viewModel.loadedFilters[0] as VouchersFilterItemViewModel).item)
            .isEqualTo(category1)
        Truth.assertThat((viewModel.loadedFilters[0] as VouchersFilterItemViewModel).isSelected)
            .isEqualTo(true)
        Truth.assertThat((viewModel.loadedFilters[1] as VouchersFilterItemViewModel).item)
            .isEqualTo(category2)
        Truth.assertThat((viewModel.loadedFilters[1] as VouchersFilterItemViewModel).isSelected)
            .isEqualTo(false)
    }

    @Test
    fun should_get_relevant_list_of_category_filters_when_having_brand_filter_and_category_open() {
        // Given
        val category1 = VoucherFilter("id1", "category1", CATEGORY)
        val category2 = VoucherFilter("id2", "category2", CATEGORY)
        viewModel.categoriesFiltersList = listOf(category1, category2)

        val brand1 = VoucherFilter("id3", "brand1", BRAND)
        viewModel.brandsFiltersList = listOf(brand1)

        val voucher1 = voucher("id1", brands = listOf(brand1.id))
        val voucher2 = voucher("id2", brands = listOf(brand1.id), categories = listOf(category1.id))
        viewModel.allVouchers = listOf(voucher1, voucher2)
        viewModel.available = listOf(voucher1, voucher2)
        viewModel.addedFiltersList.add(brand1)

        given(
            voucherFilteringRules.getRelevantFilters(
                eq(viewModel.allVouchers),
                eq(viewModel.addedFiltersList),
                eq(viewModel.categoriesFiltersList),
                eq(CATEGORY)
            )
        ).willReturn(listOf(category1 to 1))

        // When
        viewModel.openCategories()

        // Then
        assertThat(viewModel.loadedFilters).withPredicates().contains { filter ->
            filter is VouchersFilterItemViewModel &&
                filter.type == CATEGORY &&
                filter.item == category1
        }
        verify(voucherFilteringRules).getRelevantFilters(any(), any(), any(), eq(CATEGORY))
    }

    @Test
    fun should_sort_categories_filter_by_ABC_ASC_when_displayed() {
        // Given
        val categorie1 = VoucherFilter("id1", "ezcat1", CATEGORY)
        val categorie2 = VoucherFilter("id2", "brcat2", CATEGORY)
        val categorie3 = VoucherFilter("id3", "zrcat2", CATEGORY)
        val categorie4 = VoucherFilter("id4", "eacat2", CATEGORY)

        viewModel.brandsFiltersList = emptyList()
        viewModel.categoriesFiltersList = listOf(categorie1, categorie2, categorie3, categorie4)
        val voucher1 = voucher(
            "id1",
            categories = listOf(categorie1.id, categorie2.id, categorie3.id, categorie4.id)
        )
        viewModel.available = listOf(voucher1)
        viewModel.allVouchers = listOf(voucher1)
        given(
            voucherFilteringRules.getRelevantFilters(
                eq(viewModel.available),
                any(),
                eq(viewModel.categoriesFiltersList),
                eq(CATEGORY)
            )
        ).willReturn(listOf(categorie1 to 1, categorie2 to 3, categorie3 to 4, categorie4 to 2))

        // When
        viewModel.openCategories()

        // Then
        Truth.assertThat(viewModel.loadedFilters).isNotEmpty()
        Truth.assertThat(viewModel.loadedFilters.size).isEqualTo(4)
        Truth.assertThat((viewModel.loadedFilters[0] as VouchersFilterItemViewModel).item)
            .isEqualTo(categorie2)
        Truth.assertThat((viewModel.loadedFilters[1] as VouchersFilterItemViewModel).item)
            .isEqualTo(categorie4)
        Truth.assertThat((viewModel.loadedFilters[2] as VouchersFilterItemViewModel).item)
            .isEqualTo(categorie1)
        Truth.assertThat((viewModel.loadedFilters[3] as VouchersFilterItemViewModel).item)
            .isEqualTo(categorie3)
    }

    @Test
    fun should_load_brands_and_title_when_open_brands() {
        // Given
        val brand1 = VoucherFilter("id1", "brand1", BRAND)
        val brand2 = VoucherFilter("id2", "brand2", BRAND)
        viewModel.categoriesFiltersList = emptyList()
        viewModel.brandsFiltersList = listOf(brand1, brand2)
        val voucher1 = voucher("id1", brands = listOf(brand1.id, brand2.id))
        viewModel.available = listOf(voucher1)

        // When
        viewModel.openBrands()

        // Then
        verify(onOpenFilterclick).invoke()
        Truth.assertThat(viewModel.loadedFilters).isNotEmpty()
        Truth.assertThat((viewModel.loadedFilters[0] as VouchersFilterItemViewModel).item)
            .isEqualTo(brand1)
        Truth.assertThat((viewModel.loadedFilters[1] as VouchersFilterItemViewModel).item)
            .isEqualTo(brand2)
        Truth.assertThat(viewModel.titleTextRes).isEqualTo(R.string.voucher_filters_brands)

        verify(voucherFilteringRules).getRelevantFilters(
            any(),
            any(),
            eq(viewModel.brandsFiltersList),
            eq(BRAND)
        )
    }

    @Test
    fun should_sort_brands_filter_by_ABC_ASC_when_displayed() {
        // Given
        val brand1 = VoucherFilter("id1", "ezand1", BRAND)
        val brand2 = VoucherFilter("id2", "brand2", BRAND)
        val brand3 = VoucherFilter("id3", "zrand2", BRAND)
        val brand4 = VoucherFilter("id4", "eaand2", BRAND)

        viewModel.categoriesFiltersList = emptyList()
        viewModel.brandsFiltersList = listOf(brand1, brand2, brand3, brand4)
        val voucher1 = voucher("id1", brands = listOf(brand1.id, brand2.id, brand3.id, brand4.id))
        viewModel.available = listOf(voucher1)
        viewModel.allVouchers = listOf(voucher1)
        given(
            voucherFilteringRules.getRelevantFilters(
                eq(viewModel.allVouchers),
                any(),
                eq(viewModel.brandsFiltersList),
                eq(BRAND)
            )
        ).willReturn(listOf(brand1 to 1, brand2 to 3, brand3 to 4, brand4 to 2))

        // When
        viewModel.openBrands()

        // Then
        Truth.assertThat(viewModel.loadedFilters).isNotEmpty()
        Truth.assertThat(viewModel.loadedFilters.size).isEqualTo(4)
        Truth.assertThat((viewModel.loadedFilters[0] as VouchersFilterItemViewModel).item)
            .isEqualTo(brand2)
        Truth.assertThat((viewModel.loadedFilters[1] as VouchersFilterItemViewModel).item)
            .isEqualTo(brand4)
        Truth.assertThat((viewModel.loadedFilters[2] as VouchersFilterItemViewModel).item)
            .isEqualTo(brand1)
        Truth.assertThat((viewModel.loadedFilters[3] as VouchersFilterItemViewModel).item)
            .isEqualTo(brand3)
    }

    @Test
    fun should_closeDrawer_when_validate_button() {
        // Given
        // When
        viewModel.closeDrawer()

        // Then
        Truth.assertThat(viewModel.isDrawerOpen.get()).isEqualTo(false)
    }

    @Test
    fun should_invoke_back_click_when_click_on_arrow_icon() {
        // Given

        // When
        viewModel.backToMainFragment()

        // Then
        verify(onBackClick).invoke()
    }

    @Test
    fun should_delete_all_filters_and_updates_views_when_delete_all_is_called() {
        // Given
        val voucherFilter = VoucherFilter("id1", "brand2", BRAND)
        viewModel.addedFiltersList.add(voucherFilter)

        val category1 = VoucherFilter("id1", "category1", CATEGORY)
        viewModel.addedFiltersList.add(category1)

        // When
        viewModel.deleteAllFilters()

        // Then
        Truth.assertThat(viewModel.addedFiltersList).isEmpty()
        verify(onNewFilterSelected).invoke()
    }

    @Test
    fun should_delete_all_brand_and_update_current_brand_list_filters_when_delete_brands() {
        // Given
        val brand1 = VoucherFilter("id1", "brand1", BRAND)
        val brand2 = VoucherFilter("id2", "brand2", BRAND)
        viewModel.brandsFiltersList = listOf(brand1, brand2)
        val category1 = VoucherFilter("id1", "category1", CATEGORY)
        viewModel.categoriesFiltersList = listOf(category1)

        viewModel.addedFiltersList.add(brand1)
        viewModel.addedFiltersList.add(category1)

        val voucher1 = voucher("id1", brands = listOf(brand1.id, brand2.id))
        viewModel.available = listOf(voucher1)

        viewModel.openBrands()

        // When
        viewModel.deleteFilter(BRAND)

        // Then
        Truth.assertThat(viewModel.addedFiltersList).withPredicates().doesNotContain { filter ->
            filter is VoucherFilter &&
                filter.type == BRAND
        }
        Truth.assertThat(viewModel.loadedFilters).isNotEmpty()
        Truth.assertThat(viewModel.loadedFilters.size).isEqualTo(2)
        assertThat(viewModel.loadedFilters).withPredicates().doesNotContain { item ->
            item is VouchersFilterItemViewModel &&
                item.isSelected
        }
        verify(onNewFilterSelected).invoke()
    }

    @Test
    fun should_delete_all_categories_filters_and_update_loaded_when_delete_brands() {
        // Given
        val brand1 = VoucherFilter("id1", "brand2", BRAND)
        viewModel.brandsFiltersList = listOf(brand1)
        viewModel.addedFiltersList.add(brand1)
        val category1 = VoucherFilter("id1", "category1", CATEGORY)
        val category2 = VoucherFilter("id2", "category1", CATEGORY)
        viewModel.categoriesFiltersList = listOf(category1, category2)
        viewModel.addedFiltersList.add(category1)

        val voucher1 = voucher("id1", categories = listOf(category1.id, category2.id))
        viewModel.available = listOf(voucher1)

        viewModel.openCategories()

        // When
        viewModel.deleteFilter(CATEGORY)

        // Then
        Truth.assertThat(viewModel.addedFiltersList).withPredicates().doesNotContain { filter ->
            filter is VoucherFilter &&
                filter.type == CATEGORY
        }
        Truth.assertThat(viewModel.loadedFilters).isNotEmpty()
        Truth.assertThat(viewModel.loadedFilters.size).isEqualTo(2)
        assertThat(viewModel.loadedFilters).withPredicates().doesNotContain { item ->
            item is VouchersFilterItemViewModel &&
                item.isSelected
        }
        verify(onNewFilterSelected).invoke()
    }

    /* ****************************************
     * Helper methods
     * ****************************************/

    private fun voucher(
        id: String,
        label: String = "LABEL",
        amount: Double = 0.0,
        brands: List<String> = emptyList(),
        categories: List<String> = emptyList()
    ): DownloadableVoucher {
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
