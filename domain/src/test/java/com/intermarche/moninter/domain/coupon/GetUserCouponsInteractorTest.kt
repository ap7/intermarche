package com.intermarche.moninter.domain.coupon

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.coupon.CouponStatus.ACTIVE
import com.intermarche.moninter.domain.coupon.CouponType.COMMERCIAL_GESTURE
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.now
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetUserCouponsInteractorTest {

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var couponRepository: CouponRepository

    private val interactor: GetUserCouponsInteractor by lazy {
        GetUserCouponsInteractor(couponRepository, userProfile)
    }

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_get_exception_when_userProfile_not_filled() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(null)

        // When
        val test = interactor.getAllCoupons().test()

        // Then
        test.assertError(IllegalStateException::class.java)
        verifyNoInteractions(couponRepository)
    }

    @Test
    fun should_get_coupons_when_userProfile_is_filled_correctly() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accountId"))

        val coupons = StoreCoupons(
            "storeId",
            "storeName",
            "cityName",
            "vocation",
            listOf(
                Coupon(
                    123,
                    0,
                    1.0,
                    "comment",
                    now(),
                    now(),
                    now(),
                    "emitter",
                    "motive",
                    ACTIVE,
                    COMMERCIAL_GESTURE,
                    emptyList(),
                ),
            ),
            now().plusDays(1),
        )
        given(couponRepository.getCoupons(eq("accountId"))).willReturn(Single.just(listOf(coupons)))

        // When
        val test = interactor.getAllCoupons().test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
            .check(0) {
                assertThat(it).hasSize(1)
                assertThat(it[0]).isEqualTo(coupons)
            }
    }
}
