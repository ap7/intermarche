package com.intermarche.moninter.ui.account.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.BRAND
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.CATEGORY
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.domain.loyalty.voucher.SubmitUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilteringRules
import com.intermarche.moninter.domain.loyalty.voucher.maxLoadedVouchers
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.loyalty.voucher.UserVouchersViewModel.UserVouchersListener
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import com.intermarche.moninter.utils.withPredicates
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class UserVouchersViewModelTest {

    @Mock
    private lateinit var getUserVouchersInteractor: GetUserVouchersInteractor

    @Mock
    private lateinit var submitUserVouchersInteractor: SubmitUserVouchersInteractor

    @Mock
    private lateinit var voucherFilteringRules: VoucherFilteringRules
    private lateinit var viewModel: UserVouchersViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        viewModel = UserVouchersViewModel(
            getUserVouchersInteractor,
            voucherFilteringRules,
            submitUserVouchersInteractor
        )
        given(
            voucherFilteringRules.filter(
                any(),
                eq(emptyList())
            )
        ).willAnswer { invocation -> invocation.arguments[0] }
    }

    @Test
    fun should_display_error_when_error_occurred() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(Single.error(RuntimeException("Test error")))

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.availableContents).isEmpty()
        assertThat(viewModel.errorState.get()).isNotNull()
        assertThat(viewModel.hasAvailableContents.get()).isFalse()
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_show_empty_state_when_call_succeeded_with_no_voucher() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        emptyList(),
                        emptyList(),
                        emptyList(),
                        emptyList()
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.errorState.get()).isNull()
        assertThat(viewModel.hasAvailableContents.get()).isTrue()
        assertThat(viewModel.loadedCountViewModel.loadedCount).isEqualTo(0)
        assertThat(viewModel.availableAndFiltersViewModel.availableCount).isEqualTo(0)
        assertThat(viewModel.availableContents).hasSize(1)
        assertThat(viewModel.availableContents[0]).isInstanceOf(EmptyStateViewModel::class.java)
        assertThat((viewModel.availableContents[0] as EmptyStateViewModel).titleRes).isEqualTo(R.string.voucher_none_available_title)
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_show_vouchers_when_call_succeeded_with_many_vouchers() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        listOf(voucher("v1"), voucher("v2")),
                        listOf(voucher("v3"), voucher("v4")),
                        emptyList(),
                        emptyList()
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.errorState.get()).isNull()
        assertThat(viewModel.loadedCountViewModel.loadedCount).isEqualTo(2)
        assertThat(viewModel.availableAndFiltersViewModel.availableCount).isEqualTo(2)
        assertThat(viewModel.availableContents).hasSize(2)
        assertThat(viewModel.availableContents[0]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.availableContents[0] as VoucherAvailableItemViewModel).item.id).isEqualTo(
            "v1"
        )
        assertThat((viewModel.availableContents[0] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(
            true
        )
        assertThat(viewModel.availableContents[1]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.availableContents[1] as VoucherAvailableItemViewModel).item.id).isEqualTo(
            "v2"
        )
        assertThat((viewModel.availableContents[1] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(
            true
        )
    }

    @Test
    fun should_show_an_empty_state_when_loaded_is_empty() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        listOf(voucher("v1"), voucher("v2")),
                        emptyList(),
                        emptyList(),
                        emptyList()
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.errorState.get()).isNull()
        assertThat(viewModel.loadedContents).hasSize(1)
        assertThat(viewModel.loadedContents[0]).isInstanceOf(EmptyStateViewModel::class.java)
        assertThat((viewModel.loadedContents[0] as EmptyStateViewModel).titleRes).isEqualTo(R.string.voucher_loaded_none)
        assertThat((viewModel.loadedContents[0] as EmptyStateViewModel).infoRes).isEqualTo(R.string.voucher_loaded_none_desc)
    }

    @Test
    fun should_show_loaded_items_when_present_in_response() {
        // Given
        val loaded1 = voucher("v3", amount = 1.0)
        val loaded2 = voucher("v4", amount = 3.1)
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        listOf(voucher("v1"), voucher("v2")),
                        listOf(loaded1, loaded2),
                        emptyList(),
                        emptyList()
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.errorState.get()).isNull()
        assertThat(viewModel.loadedContents).hasSize(3)
        assertThat(viewModel.loadedContents[0]).isInstanceOf(VoucherLoadedHeaderViewModel::class.java)
        assertThat((viewModel.loadedContents[0] as VoucherLoadedHeaderViewModel).countOffers).isEqualTo(
            2
        )
        assertThat((viewModel.loadedContents[0] as VoucherLoadedHeaderViewModel).totalAmount).isEqualTo(
            4.1
        )
        assertThat(viewModel.loadedContents[1]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.loadedContents[1] as VoucherAvailableItemViewModel).item).isEqualTo(
            loaded1
        )
        assertThat((viewModel.loadedContents[1] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(
            false
        )
        assertThat(viewModel.loadedContents[2]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.loadedContents[2] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(
            false
        )
    }

    @Test
    fun should_obtain_a_full_empty_state_when_loadedCount_is_reached() {
        // Given
        val fullLoaded = (1..maxLoadedVouchers).map { voucher(id = it.toString()) }

        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        (1..80).map { voucher(id = it.toString()) },
                        fullLoaded,
                        emptyList(),
                        emptyList()
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.hasAvailableContents.get()).isTrue()
        assertThat(viewModel.loadedContents.filter { it is VoucherAvailableItemViewModel }).hasSize(
            30
        )
        assertThat(viewModel.availableContents).hasSize(1)
        assertThat(viewModel.availableContents[0]).isInstanceOf(EmptyStateViewModel::class.java)
        assertThat((viewModel.availableContents[0] as EmptyStateViewModel).titleRes).isEqualTo(R.string.voucher_max_loaded_reached_title)
        assertThat((viewModel.availableContents[0] as EmptyStateViewModel).infoRes).isEqualTo(R.string.voucher_max_loaded_reached_desc)
        assertThat((viewModel.availableContents[0] as EmptyStateViewModel).imageRes).isEqualTo(R.drawable.img_thumb_up)
        assertThat(viewModel.availableAndFiltersViewModel.visible).isFalse()
        assertThat(viewModel.loadedCountViewModel.full).isTrue()
    }

    @Test
    fun should_display_new_items_when_submit_preloaded_succeeded() {
        // Given
        given(submitUserVouchersInteractor.loadVouchers(any())).willReturn(Completable.complete())
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = (6..15).map { voucher(id = it.toString()) },
                        loaded = (1..5).map { voucher(id = it.toString()) },
                        brands = emptyList(),
                        categories = emptyList()
                    )
                )
            )
        val listener = mock<UserVouchersListener>()
        viewModel.listener = listener
        viewModel.fetchUserVouchers()

        // When
        val firstItem =
            viewModel.availableContents.first { it is VoucherAvailableItemViewModel } as VoucherAvailableItemViewModel
        firstItem.selected = true
        viewModel.submitPreloadedVouchers()

        // Then
        inOrder(getUserVouchersInteractor, submitUserVouchersInteractor) {
            verify(getUserVouchersInteractor).getUserVouchers()
            verify(submitUserVouchersInteractor).loadVouchers(any())
            verify(getUserVouchersInteractor).getUserVouchers()
        }
        verify(listener, once()).onLoadSuccess()
        assertThat(viewModel.loadedCountViewModel.preLoadedCount).isEqualTo(0)
        assertThat(viewModel.loadedCountViewModel.ongoingLoadedCount).isEqualTo(5)
    }

    @Test
    fun should_refresh_items_when_a_submit_failed_partially() {
        // Given
        given(submitUserVouchersInteractor.loadVouchers(any())).willReturn(
            Completable.error(
                PartialLoadException(listOf("6"), "test")
            )
        )
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = (6..15).map { voucher(id = it.toString()) },
                        loaded = (1..5).map { voucher(id = it.toString()) },
                        brands = emptyList(),
                        categories = emptyList()
                    )
                )
            )
        viewModel.fetchUserVouchers()

        // When
        val firstItem =
            viewModel.availableContents.first { it is VoucherAvailableItemViewModel } as VoucherAvailableItemViewModel
        firstItem.selected = true
        viewModel.submitPreloadedVouchers()

        // Then
        inOrder(getUserVouchersInteractor, submitUserVouchersInteractor) {
            verify(getUserVouchersInteractor).getUserVouchers()
            verify(submitUserVouchersInteractor).loadVouchers(any())
            verify(getUserVouchersInteractor).getUserVouchers()
        }
        assertThat(viewModel.loadedCountViewModel.preLoadedCount).isEqualTo(0)
        assertThat(viewModel.loadedCountViewModel.ongoingLoadedCount).isEqualTo(5)
    }

    @Test
    fun should_refuse_adding_a_voucher_when_max_is_reached() {
        // Given
        val loaded = (1..maxLoadedVouchers - 2).map { voucher(id = it.toString()) }
        val available =
            (maxLoadedVouchers - 2..maxLoadedVouchers + 30).map { voucher(id = it.toString()) }

        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = available,
                        loaded = loaded,
                        brands = emptyList(),
                        categories = emptyList()
                    )
                )
            )
        val listener = mock<UserVouchersListener>()
        viewModel.listener = listener
        viewModel.fetchUserVouchers()

        // When 1
        val availableItems =
            viewModel.availableContents.filter { it is VoucherAvailableItemViewModel }
                .map { it as VoucherAvailableItemViewModel }
        assertThat(availableItems.size).isGreaterThan(2)

        availableItems[0].selected = true
        availableItems[1].selected = true

        // Then 1
        verify(listener, never()).onTooManyOffersSelected()

        // When 2
        availableItems[2].selected = true // Should fail

        // Then 2
        verify(listener, once()).onTooManyOffersSelected()
        assertThat(availableItems[0].selected).isTrue()
        assertThat(availableItems[1].selected).isTrue()
        assertThat(availableItems[2].selected).isFalse()
    }

    @Test
    fun should_not_refuse_adding_a_voucher_when_max_is_reached_but_item_is_already_loaded() {
        // Given
        val loaded = (1..maxLoadedVouchers - 2).map { voucher(id = it.toString()) }
        val available =
            (maxLoadedVouchers - 2..maxLoadedVouchers + 30).map { voucher(id = it.toString()) }

        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = available,
                        loaded = loaded,
                        brands = emptyList(),
                        categories = emptyList()
                    )
                )
            )
        val listener = mock<UserVouchersListener>()
        viewModel.listener = listener
        viewModel.fetchUserVouchers()

        // When 1
        val availableItems =
            viewModel.availableContents.filter { it is VoucherAvailableItemViewModel }
                .map { it as VoucherAvailableItemViewModel }
        assertThat(availableItems.size).isGreaterThan(2)

        availableItems[0].selected = true
        availableItems[1].selected = true

        // Then 1
        verify(listener, never()).onTooManyOffersSelected()

        // When 2
        availableItems[1].selected = true // Should succeed

        // Then 2
        verify(listener, never()).onTooManyOffersSelected()
        assertThat(availableItems[0].selected).isTrue()
        assertThat(availableItems[1].selected).isTrue()
        assertThat(availableItems[2].selected).isFalse()
    }

    @Test
    fun should_be_preloading_vouchers_when_user_selected_one() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = listOf(voucher("1"), voucher("2")),
                        loaded = emptyList(),
                        brands = emptyList(),
                        categories = emptyList()
                    )
                )
            )
        viewModel.fetchUserVouchers()

        // When
        val availableItems =
            viewModel.availableContents.mapNotNull { it as? VoucherAvailableItemViewModel }
        availableItems[0].selected = true

        // Then
        assertThat(viewModel.hasPreloadedVouchers()).isTrue()
    }

    @Test
    fun should_not_be_preloading_vouchers_when_user_deselected_all() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = listOf(voucher("1"), voucher("2")),
                        loaded = emptyList(),
                        brands = emptyList(),
                        categories = emptyList()
                    )
                )
            )
        viewModel.fetchUserVouchers()

        // When
        val availableItems =
            viewModel.availableContents.mapNotNull { it as? VoucherAvailableItemViewModel }
        availableItems[0].selected = true
        availableItems[1].selected = true
        availableItems[0].selected = false
        availableItems[1].selected = false

        // Then
        assertThat(viewModel.hasPreloadedVouchers()).isFalse()
    }

    @Test
    fun should_set_categories_and_empty_brands_in_view_model_when_has() {
        // Given
        val category1 = VoucherFilter("id1", "Category1", CATEGORY)
        val category2 = VoucherFilter("id2", "Category2", CATEGORY)
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = listOf(voucher("1"), voucher("2")),
                        loaded = emptyList(),
                        brands = emptyList(),
                        categories = listOf(category1, category2)
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.availableAndFiltersViewModel.hasfilter).isTrue()
        assertThat(viewModel.availableAndFiltersViewModel.hasCategories).isTrue()
        assertThat(viewModel.availableAndFiltersViewModel.categoriesFiltersList.size).isEqualTo(2)
        assertThat(viewModel.availableAndFiltersViewModel.categoriesFiltersList[0]).isEqualTo(
            category1
        )
        assertThat(viewModel.availableAndFiltersViewModel.categoriesFiltersList[1]).isEqualTo(
            category2
        )
        assertThat(viewModel.availableAndFiltersViewModel.hasBrands).isFalse()
        assertThat(viewModel.availableAndFiltersViewModel.brandsFiltersList).isEmpty()
    }

    @Test
    fun should_set_brands_and_empty_categories_in_view_model_when_has_brands_and_empty_categories() {
        // Given

        val brand1 = VoucherFilter("id1", "brand1", BRAND)
        val brand2 = VoucherFilter("id2", "brand2", BRAND)
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = listOf(voucher("1"), voucher("2")),
                        loaded = emptyList(),
                        brands = listOf(brand1, brand2),
                        categories = emptyList()
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.availableAndFiltersViewModel.hasfilter).isTrue()
        assertThat(viewModel.availableAndFiltersViewModel.hasBrands).isTrue()
        assertThat(viewModel.availableAndFiltersViewModel.brandsFiltersList.size).isEqualTo(2)
        assertThat(viewModel.availableAndFiltersViewModel.brandsFiltersList[0]).isEqualTo(brand1)
        assertThat(viewModel.availableAndFiltersViewModel.brandsFiltersList[1]).isEqualTo(brand2)
        assertThat(viewModel.availableAndFiltersViewModel.hasCategories).isFalse()
        assertThat(viewModel.availableAndFiltersViewModel.categoriesFiltersList).isEmpty()
    }

    @Test
    fun should_has_no_filter_when_no_filters() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = listOf(voucher("1"), voucher("2")),
                        loaded = emptyList(),
                        brands = emptyList(),
                        categories = emptyList()
                    )
                )
            )

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.availableAndFiltersViewModel.hasfilter).isFalse()
        assertThat(viewModel.availableAndFiltersViewModel.hasBrands).isFalse()
        assertThat(viewModel.availableAndFiltersViewModel.hasCategories).isFalse()
    }

    @Test
    fun should_should_let_voucher_filtering_rules_apply_when_has_filters() {
        // Given
        val brand1 = VoucherFilter("id1", "brand1", BRAND)
        val brand2 = VoucherFilter("id2", "brand2", BRAND)
        val voucher1 = voucher(id = "1", brands = listOf(brand1.id))
        val voucher2 = voucher("2")
        val availableVouchers = listOf(voucher1, voucher2)
        given(getUserVouchersInteractor.getUserVouchers())
            .willReturn(
                Single.just(
                    DownloadableVouchers(
                        available = availableVouchers,
                        loaded = emptyList(),
                        brands = listOf(brand1, brand2),
                        categories = emptyList()
                    )
                )
            )

        given(voucherFilteringRules.filter(eq(availableVouchers), eq(listOf(brand1)))).willReturn(
            listOf(voucher1)
        )

        viewModel.fetchUserVouchers()

        // When
        viewModel.availableAndFiltersViewModel.addOrRemoveFilter(brand1, true)

        // Then
        assertThat(viewModel.availableContents).withPredicates()
            .contains { it is VoucherAvailableItemViewModel && it.item == voucher1 }
        verify(voucherFilteringRules, twice()).filter(
            eq(listOf(voucher1, voucher2)),
            eq(listOf(brand1))
        )
    }
    /* ****************************************
     * Helper methods
     * ****************************************/

    private fun voucher(
        id: String,
        label: String = "LABEL",
        amount: Double = 0.0,
        brands: List<String> = listOf("1", "2"),
        categories: List<String> = listOf("3", "4")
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
