package com.intermarche.moninter.domain.loyalty.voucher

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.accountFixture
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetUserVouchersInteractorTest {

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var voucherRepository: VoucherRepository
    lateinit var interactor: GetUserVouchersInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = GetUserVouchersInteractor(
            voucherRepository = voucherRepository,
            userProfile = userProfile
        )
    }

    @Test
    fun should_throw_error_when_loyaltyCard_has_no_storeId() {
        // Given
        given(userProfile.getAccount()).willReturn(
            accountFixture.copy(
                loyaltyCard = LoyaltyCard(
                    "12345",
                    null
                )
            )
        )

        // When
        val test = interactor.getUserVouchers().test()

        // Then
        test.assertError(IllegalStateException::class.java)
    }

    @Test
    fun should_throw_error_when_loyalty_is_absent() {
        // Given
        given(userProfile.getAccount()).willReturn(accountFixture.copy(loyaltyCard = null))

        // When
        val test = interactor.getUserVouchers().test()

        // Then
        test.assertError(IllegalStateException::class.java)
    }

    @Test
    fun should_invoke_repository_when_parameters_are_present_in_profile() {
        // Given
        val vouchers = DownloadableVouchers(emptyList(), emptyList(), emptyList(), emptyList())

        given(userProfile.getAccount())
            .willReturn(accountFixture.copy(loyaltyCard = LoyaltyCard("12345", "storeId")))

        given(voucherRepository.getAvailableVouchers(eq("storeId"), eq("12345"), any()))
            .willReturn(Single.just(vouchers))

        // When
        val test = interactor.getUserVouchers().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == vouchers }
    }
}
