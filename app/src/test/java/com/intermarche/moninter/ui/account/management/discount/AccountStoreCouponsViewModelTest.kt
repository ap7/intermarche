package com.intermarche.moninter.ui.account.management.discount

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.coupon.CouponStatus.ACTIVE
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import java.util.Locale

@RunWith(MockitoJUnitRunner::class)
class AccountStoreCouponsViewModelTest {

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_get_correct_sum_when_1_available_coupon() {
        // Given
        val coupons = storeCoupons(
            currentStore = store,
            coupons = listOf(
                coupon(amount = 1.20, status = ACTIVE),
            ),
        )

        // When
        val viewModel =
            AccountStoreCouponsViewModel(coupons, initialStoreId = store.id, onStoreChosen = mock())

        // Then
        assertThat(viewModel.totalAmount).isEqualTo("1,20 €")
        assertThat(viewModel.coupons).hasSize(1)
        assertThat(viewModel.isMyStore.get()).isTrue()
    }

    @Test
    fun should_not_be_my_store_when_couponsStore_is_different() {
        // Given
        val coupons = storeCoupons(
            currentStore = store.copy(id = "anotherId"),
            coupons = listOf(
                coupon(amount = 1.20, status = ACTIVE),
                coupon(amount = 2.80, status = ACTIVE),
            ),
        )

        // When
        val viewModel =
            AccountStoreCouponsViewModel(coupons, initialStoreId = store.id, onStoreChosen = mock())

        // Then
        assertThat(viewModel.isMyStore.get()).isFalse()
        assertThat(viewModel.totalAmount).isEqualTo("4 €")
        assertThat(viewModel.coupons).hasSize(2)
    }
}
