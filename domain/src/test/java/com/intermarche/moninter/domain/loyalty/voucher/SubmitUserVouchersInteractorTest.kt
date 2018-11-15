package com.intermarche.moninter.domain.loyalty.voucher

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.Data
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.now
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SubmitUserVouchersInteractorTest {

    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var voucherRepository: VoucherRepository
    lateinit var interactor: SubmitUserVouchersInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = SubmitUserVouchersInteractor(
                voucherRepository = voucherRepository,
                userProfile = userProfile
        )
    }


    @Test
    fun should_submit_vouchers_when_userProfile_is_full() {
        // Given
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(loyaltyCard = LoyaltyCard("12345", "storeId"), email = "email"))
        given(voucherRepository.submitVouchers(eq("storeId"), eq("12345"), eq("email"), eq(listOf("itm_a", "itm_b", "itm_c"))))
                .willReturn(Completable.complete())

        // When
        val test = interactor.loadVouchers(listOf(voucher("a"), voucher("b"), voucher("c"))).test()

        // Then
        test.assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_fail_with_an_error_when_email_does_not_exist() {
        // Given
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(loyaltyCard = LoyaltyCard("12345", "storeId"), email = null))

        // When
        val test = interactor.loadVouchers(listOf(voucher("a"), voucher("b"), voucher("c"))).test()

        // Then
        test.assertError(IllegalStateException::class.java)
    }

    @Test
    fun should_fail_with_an_error_when_loyalty_has_no_store() {
        // Given
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(loyaltyCard = LoyaltyCard("12345", null), email = "email"))

        // When
        val test = interactor.loadVouchers(listOf(voucher("a"), voucher("b"), voucher("c"))).test()

        // Then
        test.assertError(IllegalStateException::class.java)
    }

    private fun voucher(id: String) = DownloadableVoucher(id = id,
                                                          itmId = "itm_$id",
                                                          label = "label",
                                                          headline = null,
                                                          description = null,
                                                          startAvailability = now(),
                                                          endAvailability = now(),
                                                          amount = 12.0,
                                                          uri = null,
                                                          imageUrl = null,
                                                          thumbnailUrl = null,
                                                          brands = emptyList(),
                                                          categories = emptyList()
    )
}