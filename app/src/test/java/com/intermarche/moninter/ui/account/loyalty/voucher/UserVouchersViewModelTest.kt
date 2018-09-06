package com.intermarche.moninter.ui.account.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.domain.loyalty.voucher.SubmitUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.maxLoadedVouchers
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.loyalty.voucher.UserVouchersViewModel.UserVouchersListener
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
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

    @Mock private lateinit var getUserVouchersInteractor: GetUserVouchersInteractor
    @Mock private lateinit var submitUserVouchersInteractor: SubmitUserVouchersInteractor
    private lateinit var viewModel: UserVouchersViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        viewModel = UserVouchersViewModel(getUserVouchersInteractor, submitUserVouchersInteractor)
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
                .willReturn(Single.just(DownloadableVouchers(emptyList(), emptyList())))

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
                .willReturn(Single.just(DownloadableVouchers(
                        listOf(voucher("v1"), voucher("v2")),
                        listOf(voucher("v3"), voucher("v4"))
                )))

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.errorState.get()).isNull()
        assertThat(viewModel.loadedCountViewModel.loadedCount).isEqualTo(2)
        assertThat(viewModel.availableAndFiltersViewModel.availableCount).isEqualTo(2)
        assertThat(viewModel.availableContents).hasSize(2)
        assertThat(viewModel.availableContents[0]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.availableContents[0] as VoucherAvailableItemViewModel).item.id).isEqualTo("v1")
        assertThat((viewModel.availableContents[0] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(true)
        assertThat(viewModel.availableContents[1]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.availableContents[1] as VoucherAvailableItemViewModel).item.id).isEqualTo("v2")
        assertThat((viewModel.availableContents[1] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(true)
    }

    @Test
    fun should_show_an_empty_state_when_loaded_is_empty() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
                .willReturn(Single.just(DownloadableVouchers(
                        listOf(voucher("v1"), voucher("v2")),
                        emptyList()
                )))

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
                .willReturn(Single.just(DownloadableVouchers(
                        listOf(voucher("v1"), voucher("v2")),
                        listOf(loaded1, loaded2)
                )))

        // When
        viewModel.fetchUserVouchers()


        // Then
        assertThat(viewModel.errorState.get()).isNull()
        assertThat(viewModel.loadedContents).hasSize(3)
        assertThat(viewModel.loadedContents[0]).isInstanceOf(VoucherLoadedHeaderViewModel::class.java)
        assertThat((viewModel.loadedContents[0] as VoucherLoadedHeaderViewModel).countOffers).isEqualTo(2)
        assertThat((viewModel.loadedContents[0] as VoucherLoadedHeaderViewModel).totalAmount).isEqualTo(4.1)
        assertThat(viewModel.loadedContents[1]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.loadedContents[1] as VoucherAvailableItemViewModel).item).isEqualTo(loaded1)
        assertThat((viewModel.loadedContents[1] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(false)
        assertThat(viewModel.loadedContents[2]).isInstanceOf(VoucherAvailableItemViewModel::class.java)
        assertThat((viewModel.loadedContents[2] as VoucherAvailableItemViewModel).canBeAdded).isEqualTo(false)

    }

    @Test
    fun should_obtain_a_full_empty_state_when_loadedCount_is_reached() {
        // Given
        val fullLoaded = (1..maxLoadedVouchers).map { voucher(id = it.toString()) }

        given(getUserVouchersInteractor.getUserVouchers())
                .willReturn(Single.just(DownloadableVouchers(
                        (1..80).map { voucher(id = it.toString()) },
                        fullLoaded
                )))

        // When
        viewModel.fetchUserVouchers()

        // Then
        assertThat(viewModel.hasAvailableContents.get()).isTrue()
        assertThat(viewModel.loadedContents.filter { it is VoucherAvailableItemViewModel }).hasSize(30)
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
                .willReturn(Single.just(DownloadableVouchers(
                        available = (6..15).map { voucher(id = it.toString()) },
                        loaded = (1..5).map { voucher(id = it.toString()) }
                )))
        val listener = mock<UserVouchersListener>()
        viewModel.listener = listener
        viewModel.fetchUserVouchers()

        // When
        val firstItem = viewModel.availableContents.first { it is VoucherAvailableItemViewModel } as VoucherAvailableItemViewModel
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
        given(submitUserVouchersInteractor.loadVouchers(any())).willReturn(Completable.error(PartialLoadException(listOf("6"), "test")))
        given(getUserVouchersInteractor.getUserVouchers())
                .willReturn(Single.just(DownloadableVouchers(
                        available = (6..15).map { voucher(id = it.toString()) },
                        loaded = (1..5).map { voucher(id = it.toString()) }
                )))
        viewModel.fetchUserVouchers()

        // When
        val firstItem = viewModel.availableContents.first { it is VoucherAvailableItemViewModel } as VoucherAvailableItemViewModel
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
        val available = (maxLoadedVouchers - 2..maxLoadedVouchers + 30).map { voucher(id = it.toString()) }

        given(getUserVouchersInteractor.getUserVouchers())
                .willReturn(Single.just(DownloadableVouchers(
                        available = available,
                        loaded = loaded
                )))
        val listener = mock<UserVouchersListener>()
        viewModel.listener = listener
        viewModel.fetchUserVouchers()

        // When 1
        val availableItems = viewModel.availableContents.filter { it is VoucherAvailableItemViewModel }.map { it as VoucherAvailableItemViewModel }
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
        val available = (maxLoadedVouchers - 2..maxLoadedVouchers + 30).map { voucher(id = it.toString()) }

        given(getUserVouchersInteractor.getUserVouchers())
                .willReturn(Single.just(DownloadableVouchers(
                        available = available,
                        loaded = loaded
                )))
        val listener = mock<UserVouchersListener>()
        viewModel.listener = listener
        viewModel.fetchUserVouchers()

        // When 1
        val availableItems = viewModel.availableContents.filter { it is VoucherAvailableItemViewModel }.map { it as VoucherAvailableItemViewModel }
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
                .willReturn(Single.just(DownloadableVouchers(
                        available = listOf(voucher("1"), voucher("2")),
                        loaded = emptyList()
                )))
        viewModel.fetchUserVouchers()

        // When
        val availableItems = viewModel.availableContents.mapNotNull { it as? VoucherAvailableItemViewModel }
        availableItems[0].selected = true

        // Then
        assertThat(viewModel.hasPreloadedVouchers()).isTrue()
    }

    @Test
    fun should_not_be_preloading_vouchers_when_user_deselected_all() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers())
                .willReturn(Single.just(DownloadableVouchers(
                        available = listOf(voucher("1"), voucher("2")),
                        loaded = emptyList()
                )))
        viewModel.fetchUserVouchers()

        // When
        val availableItems = viewModel.availableContents.mapNotNull { it as? VoucherAvailableItemViewModel }
        availableItems[0].selected = true
        availableItems[1].selected = true
        availableItems[0].selected = false
        availableItems[1].selected = false

        // Then
        assertThat(viewModel.hasPreloadedVouchers()).isFalse()
    }

    /* ****************************************
     * Helper methods
     * ****************************************/

    private fun voucher(id: String, label: String = "LABEL", amount: Double = 0.0): DownloadableVoucher {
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
                uri = "uri"
        )
    }
}