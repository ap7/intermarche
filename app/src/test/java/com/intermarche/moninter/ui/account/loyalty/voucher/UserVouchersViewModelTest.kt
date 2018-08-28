package com.intermarche.moninter.ui.account.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.maxLoadedVouchers
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class UserVouchersViewModelTest {

    @Mock private lateinit var getUserVouchersInteractor: GetUserVouchersInteractor
    private lateinit var viewModel: UserVouchersViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        viewModel = UserVouchersViewModel(getUserVouchersInteractor)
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

    private fun voucher(id: String, label: String = "LABEL", amount: Double = 0.0): DownloadableVoucher {
        return DownloadableVoucher(
                id = id,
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