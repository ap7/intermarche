package com.intermarche.moninter.ui.account.loyalty

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LoyaltyDownloadableVouchersViewModelTest {

    @Mock
    private lateinit var getUserVouchersInteractor: GetUserVouchersInteractor
    private lateinit var viewModel: LoyaltyDownloadableVouchersViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        viewModel = LoyaltyDownloadableVouchersViewModel(getUserVouchersInteractor)
    }

    @Test
    fun should_show_an_error_when_load_failed() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers(any())).willReturn(
            Single.error(
                RuntimeException("Test error")
            )
        )

        // When
        viewModel.load(true)

        // Then
        assertThat(viewModel.error.get()).isNotEqualTo(0)
        assertThat(viewModel.hasData.get()).isFalse()
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_show_empty_data_when_load_succeeded_with_empty_contents() {
        // Given
        given(getUserVouchersInteractor.getUserVouchers(any())).willReturn(
            Single.just(
                DownloadableVouchers(emptyList(), emptyList(), emptyList(), emptyList())
            )
        )

        // When
        viewModel.load(true)

        // Then
        assertThat(viewModel.error.get()).isEqualTo(0)
        assertThat(viewModel.hasData.get()).isTrue()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.isFirstUseMode.get()).isTrue()
    }
}
