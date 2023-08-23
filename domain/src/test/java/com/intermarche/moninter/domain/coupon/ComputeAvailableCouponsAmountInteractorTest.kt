package com.intermarche.moninter.domain.coupon

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.accountFixture
import com.intermarche.moninter.domain.coupon.CouponStatus.ACTIVE
import com.intermarche.moninter.domain.coupon.CouponStatus.EXPIRED
import com.intermarche.moninter.domain.coupon.CouponStatus.IN_CREATION
import com.intermarche.moninter.domain.coupon.CouponStatus.TECHNICAL_ERROR
import com.intermarche.moninter.domain.coupon.CouponStatus.USED
import com.intermarche.moninter.domain.coupon.CouponType.DISCOUNT_CODE
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.now
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class ComputeAvailableCouponsAmountInteractorTest {

    @Mock
    private lateinit var userProfile: UserProfile
    private lateinit var interactor: ComputeAvailableCouponsAmountInteractor

    @Before
    fun setUp() {
        interactor = ComputeAvailableCouponsAmountInteractor(userProfile)
    }

    @Test
    fun should_get_0_when_coupons_is_empty() {
        // Given
        val allCoupons = emptyList<StoreCoupons>()

        // When
        val availableAmount = interactor.getAvailableAmount(AccessMode.DRIVE, allCoupons)

        // Then
        assertThat(availableAmount).isEqualTo(0.0)
        Mockito.verifyNoInteractions(userProfile)
    }

    @Test
    fun should_get_amount_when_my_current_store_has_available_coupon() {
        // Given
        given(userProfile.getAccount()).willReturn(accountFixture.copy(storeId = "MyStoreId"))
        val allCoupons = listOf(
            StoreCoupons(
                storeId = "MyStoreId",
                storeName = "My Store",
                cityName = "CityName",
                vocation = "vocation",
                coupons = listOf(
                    coupon(amount = 12.00, endDate = now().plusDays(1), accessMode = listOf(DRIVE)),
                ),
                expiration = now().plusDays(1),
            ),
        )

        // When
        val availableAmount = interactor.getAvailableAmount(DRIVE, allCoupons)

        // Then
        assertThat(availableAmount).isEqualTo(12.0)
    }

    @Test
    fun should_get_null_amount_when_delivery_mode_do_not_match() {
        // Given
        given(userProfile.getAccount()).willReturn(accountFixture.copy(storeId = "MyStoreId"))
        val allCoupons = listOf(
            StoreCoupons(
                storeId = "MyStoreId",
                storeName = "My Store",
                cityName = "CityName",
                vocation = "vocation",
                coupons = listOf(
                    coupon(
                        amount = 12.00,
                        endDate = now().plusDays(1),
                        accessMode = listOf(DRIVE24, SHIPPING),
                    ),
                ),
                expiration = now().plusDays(1),
            ),
        )

        // When
        val availableAmount = interactor.getAvailableAmount(DRIVE, allCoupons)

        // Then
        assertThat(availableAmount).isEqualTo(0.0)
    }

    @Test
    fun should_get_null_amount_when_store_do_not_match() {
        // Given
        given(userProfile.getAccount()).willReturn(accountFixture.copy(storeId = "MyStoreId"))
        val allCoupons = listOf(
            StoreCoupons(
                storeId = "SomeOtherStoreId",
                storeName = "My Other Store",
                cityName = "CityName",
                vocation = "vocation",
                coupons = listOf(
                    coupon(amount = 12.00, endDate = now().plusDays(1), accessMode = listOf(DRIVE)),
                ),
                expiration = now().plusDays(1),
            ),
        )

        // When
        val availableAmount = interactor.getAvailableAmount(DRIVE, allCoupons)

        // Then
        assertThat(availableAmount).isEqualTo(0.0)
    }

    @Test
    fun should_get_null_amount_when_coupon_is_expired() {
        // Given
        given(userProfile.getAccount()).willReturn(accountFixture.copy(storeId = "MyStoreId"))
        val allCoupons = listOf(
            StoreCoupons(
                storeId = "MyStoreId",
                storeName = "My Other Store",
                cityName = "CityName",
                vocation = "vocation",
                coupons = listOf(
                    coupon(amount = 12.00, endDate = now().minusDays(1), accessMode = listOf(DRIVE)),
                ),
                expiration = now().plusDays(1),
            ),
        )

        // When
        val availableAmount = interactor.getAvailableAmount(DRIVE, allCoupons)

        // Then
        assertThat(availableAmount).isEqualTo(0.0)
    }

    @Test
    fun should_get_null_amount_when_coupon_status_is_not_available() {
        // Given
        given(userProfile.getAccount()).willReturn(accountFixture.copy(storeId = "MyStoreId"))
        val allCoupons = listOf(
            StoreCoupons(
                storeId = "MyStoreId",
                storeName = "My Other Store",
                cityName = "CityName",
                vocation = "vocation",
                coupons = listOf(
                    coupon(
                        amount = 12.00,
                        endDate = now().plusDays(1),
                        accessMode = listOf(DRIVE),
                        status = USED,
                    ),
                    coupon(
                        amount = 12.00,
                        endDate = now().plusDays(1),
                        accessMode = listOf(DRIVE),
                        status = IN_CREATION,
                    ),
                    coupon(
                        amount = 12.00,
                        endDate = now().plusDays(1),
                        accessMode = listOf(DRIVE),
                        status = EXPIRED,
                    ),
                    coupon(
                        amount = 12.00,
                        endDate = now().plusDays(1),
                        accessMode = listOf(DRIVE),
                        status = TECHNICAL_ERROR,
                    ),
                ),
                expiration = now().plusDays(1),
            ),
        )

        // When
        val availableAmount = interactor.getAvailableAmount(DRIVE, allCoupons)

        // Then
        assertThat(availableAmount).isEqualTo(0.0)
    }

    /* *********************************************
     * Helpers
     * *********************************************/

    private fun coupon(
        amount: Double,
        endDate: ZonedDateTime,
        accessMode: List<AccessMode>,
        couponType: CouponType = DISCOUNT_CODE,
        status: CouponStatus = ACTIVE,
    ): Coupon {
        return Coupon(
            id = 1,
            orderId = null,
            type = couponType,
            internalComment = "",
            amount = amount,
            creationDate = now().minusDays(1),
            deliveryModes = accessMode,
            emitter = "emitter",
            usageDate = null,
            endDate = endDate,
            motive = "motive",
            status = status,
        )
    }
}
