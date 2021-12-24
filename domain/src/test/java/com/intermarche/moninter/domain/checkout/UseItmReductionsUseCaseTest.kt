package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.utils.capture
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class UseItmReductionsUseCaseTest {
    @Mock
    lateinit var checkoutInfosRepository: CheckoutInfosRepository

    @Mock
    lateinit var couponRepository: CouponRepository

    @Mock
    lateinit var discountCodeRepository: DiscountCodeRepository

    @Mock
    lateinit var loyaltyRepository: LoyaltyRepository

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var shoppingCart: ShoppingCart

    val checkoutDataBehavior = BehaviorSubject.create<CheckoutData>()

    lateinit var useCase: UseItmReductionsUseCase

    val itmCartPrice = 20.0

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        checkoutDataBehavior.onNext(Data.checkoutData.copy())
        given(checkoutInfosRepository.checkoutDataObservable).willReturn(checkoutDataBehavior)
        given(checkoutInfosRepository.checkoutData).willReturn(checkoutDataBehavior.value)

        given(shoppingCart.totalPriceItm).willReturn(itmCartPrice)

        useCase = UseItmReductionsUseCase(
            checkoutInfosRepository,
            couponRepository,
            discountCodeRepository,
            loyaltyRepository,
            userProfile,
            shoppingCart
        )
    }

    @Test
    fun should_usable_reduction_amount_updates() {
        // Given
        val observable = useCase.usableReductionAmount.test()

        // When
//        useCase.setLoyaltyCashback(2.0)
//        checkoutDataBehavior.onNext(Data.checkoutData.copy())
//
//        useCase.setLoyaltyCashback(0.0)
//        checkoutDataBehavior.onNext(Data.checkoutData.copy())

        // Then

        observable.assertValueCount(1) // 3
        observable.assertValueAt(0) { it == 19.0 }
//        observable.assertValueAt(1) { it == 17.0 }
//        observable.assertValueAt(2) { it == 19.0 }
    }

    @Test
    fun should_set_discount_update_data() {
        // Given
        val discount = mock(BenefitCode.DiscountBenefit::class.java)

        given(discount.code).willReturn("test")
        given(discount.isImmediate).willReturn(true)
        given(discount.type).willReturn(Type.AMOUNT)

        given(discount.discountAmount).willReturn(10.0)

        // When
        useCase.setDiscount(discount)

        // Then
        val arg: ArgumentCaptor<CheckoutData> = ArgumentCaptor.forClass(CheckoutData::class.java)

        verify(checkoutInfosRepository).updateData(capture(arg))
        assertEquals("test", arg.value.usedDiscount?.code)
    }

    @Test
    fun should_set_discount_emit_value_if_immediate_discount() {
        // Given
        val discount = mock(BenefitCode.DiscountBenefit::class.java)

        given(discount.code).willReturn("test")
        given(discount.isImmediate).willReturn(true)
        given(discount.type).willReturn(Type.AMOUNT)

        given(discount.discountAmount).willReturn(10.0)

        // When
        val usableReductionAmount = useCase.usableReductionAmount.test()
        useCase.setDiscount(discount)
        checkoutDataBehavior.onNext(Data.checkoutData.copy())

        // Then
        val arg: ArgumentCaptor<CheckoutData> = ArgumentCaptor.forClass(CheckoutData::class.java)

        verify(checkoutInfosRepository).updateData(capture(arg))
        assertEquals("test", arg.value.usedDiscount?.code)

        usableReductionAmount.assertValueAt(1) { it == 9.0 }
    }

    @Test
    fun should_set_discount_emit_value_if_immediate_percent_discount() {
        // Given
        val discount = mock(BenefitCode.DiscountBenefit::class.java)

        given(discount.code).willReturn("test")
        given(discount.isImmediate).willReturn(true)
        given(discount.type).willReturn(Type.PERCENTAGE)

        given(discount.discountAmount).willReturn(10.0)

        // When
        val usableReductionAmount = useCase.usableReductionAmount.test()
        useCase.setDiscount(discount)
        checkoutDataBehavior.onNext(Data.checkoutData.copy())

        // Then
        val arg: ArgumentCaptor<CheckoutData> = ArgumentCaptor.forClass(CheckoutData::class.java)

        verify(checkoutInfosRepository).updateData(capture(arg))
        assertEquals("test", arg.value.usedDiscount?.code)

        usableReductionAmount.assertValueAt(1) { it == 17.0 }
    }

    @Test
    fun should_set_discount_not_emit_value_if_discount_not_immediate() {
        // Given
        val discount = mock(BenefitCode.DiscountBenefit::class.java)

        given(discount.isImmediate).willReturn(false)

        // When
        val usableReductionAmount = useCase.usableReductionAmount.test()
        useCase.setDiscount(discount)

        // Then
        usableReductionAmount.assertValue(19.0)
    }

    @Test(expected = UseItmReductionsUseCase.PaymentTotalMustBePositiveException::class)
    fun should_set_discount_throw_total_must_be_positiv() {
        // Given
        val discount = mock(BenefitCode.DiscountBenefit::class.java)

        given(discount.isImmediate).willReturn(true)
        given(discount.type).willReturn(Type.AMOUNT)

        given(discount.discountAmount).willReturn(21.0)

        // When
        useCase.setDiscount(discount)

        // Then cf expected exception
    }

    @Test
    fun should_set_vouchers_update_data() {
        // Given
        val vouchersValue = 8.0

        // When
        useCase.setUseVouchers(vouchersValue, true)

        // Then
        val arg: ArgumentCaptor<CheckoutData> = ArgumentCaptor.forClass(CheckoutData::class.java)

        verify(checkoutInfosRepository).updateData(capture(arg))
        assertEquals(8.0, arg.value.usableVouchersAmount, 0.001)
        assertEquals(true, arg.value.useVouchers)
    }

    @Test(expected = UseItmReductionsUseCase.PaymentTotalMustBePositiveException::class)
    fun should_set_vouchers_throw_total_must_be_positiv() {
        // Given
        val vouchersValue = 21.0

        // When
        useCase.setUseVouchers(vouchersValue, true)
    }

    private fun givenForVoucher(
        accountId: String,
        accessMode: Store.AccessMode,
        storeId: String,
        couponsResponse: List<StoreCoupons>
    ) {

        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = accessMode
            )
        )
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accessToken", accountId))
        given(userProfile.getAccount()).willReturn(
            com.intermarche.moninter.domain.account.Data.partAccount.copy(storeId = storeId)
        )
        given(couponRepository.getCoupons(accountId)).willReturn(Single.just(couponsResponse))
    }

    @Test
    fun should_get_0_when_coupons_is_empty() {
        // Given
        givenForVoucher(
            accountId = "accountId",
            accessMode = Store.AccessMode.DRIVE,
            storeId = "MyStoreId",
            couponsResponse = emptyList()
        )

        // When
        val availableAmount = useCase.getVouchersAvailableAmount().test()

        // Then
        availableAmount.assertValue(0.0)
    }

    @Test
    fun should_get_amount_when_my_current_store_has_available_coupon() {
        // Given
        givenForVoucher(
            accountId = "accountId",
            accessMode = Store.AccessMode.DRIVE,
            storeId = "MyStoreId",
            couponsResponse = listOf(
                Data.storeCoupon.copy(
                    storeId = "MyStoreId",
                    coupons = listOf(Data.coupon.copy(amount = 12.0))
                )
            )
        )

        // When
        val availableAmount = useCase.getVouchersAvailableAmount().test()

        // Then
        availableAmount.assertValue(12.0)
    }

    @Test
    fun should_get_null_amount_when_delivery_mode_do_not_match() {
        // Given
        givenForVoucher(
            accountId = "accountId",
            accessMode = Store.AccessMode.DRIVE,
            storeId = "MyStoreId",
            couponsResponse = listOf(
                Data.storeCoupon.copy(
                    storeId = "MyStoreId",
                    coupons = listOf(
                        Data.coupon.copy(
                            amount = 12.0,
                            deliveryModes = listOf(
                                Store.AccessMode.DRIVE24,
                                Store.AccessMode.SHIPPING
                            )
                        )
                    )
                )
            )
        )

        // When
        val availableAmount = useCase.getVouchersAvailableAmount().test()

        // Then
        availableAmount.assertValue(0.0)
    }

    @Test
    fun should_get_null_amount_when_store_do_not_match() {
        // Given
        givenForVoucher(
            accountId = "accountId",
            accessMode = Store.AccessMode.DRIVE,
            storeId = "MyStoreId",
            couponsResponse = listOf(
                Data.storeCoupon.copy(
                    storeId = "SomeOtherStoreId",
                    coupons = listOf(Data.coupon.copy(amount = 12.0))
                )
            )
        )

        // When
        val availableAmount = useCase.getVouchersAvailableAmount().test()

        // Then
        availableAmount.assertValue(0.0)
    }

    @Test
    fun should_set_loyalty_update_data() {
        // Given
        val cashbackValue = 8.0

        // When
        useCase.setLoyaltyCashback(cashbackValue)

        // Then
        val arg: ArgumentCaptor<CheckoutData> = ArgumentCaptor.forClass(CheckoutData::class.java)

        verify(checkoutInfosRepository).updateData(capture(arg))
        assertEquals(8.0, arg.value.usedLoyalty, 0.001)
    }

    @Test(expected = UseItmReductionsUseCase.PaymentTotalMustBePositiveException::class)
    fun should_set_loyalty_throw_total_must_be_positiv() {
        // Given
        val cashbackValue = 21.0

        // When
        useCase.setLoyaltyCashback(cashbackValue)
    }

    @Test
    fun should_get_available_balance() {
        // Given
        given(userProfile.getAccount()).willReturn(
            com.intermarche.moninter.domain.account.Data.partAccount.copy(
                loyaltyCard = com.intermarche.moninter.domain.account.Data.loyaltyCard.copy()
            )
        )
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(), any()))
            .willReturn(
                Single.just(
                    Data.loyaltyState.copy(infos = Data.loyaltyState.infos!!.copy(balance = 900))
                )
            )

        // When
        val balance = useCase.getAvailableBalance().test()

        // Then
        balance.assertValue(9.00)
    }
}
