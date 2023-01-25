package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.reactivex.Completable
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class UpdateOptInsUseCaseTest {

    @Mock
    private lateinit var accountService: AccountService

    @Mock
    private lateinit var newsletterService: NewsletterService

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences

    private val useCase: UpdateOptInsUseCase by lazy {
        UpdateOptInsUseCase(accountService, newsletterService, onlinePreferences)
    }

    @Test
    fun should_not_update_account_when_data_has_not_changed() {
        // Given
        val optins = Optins(
            email = false,
            sms = true,
            mail = true,
            groupement = true,
            shareDetails = true,
            emailItm = false,
            emailPartner = false,
            smsItm = false,
            smsPartner = false
        )
        val optOuts = OptOuts()
        val account = Data.partAccount.copy(optins = optins)

        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val newsletterOptions =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)

        given(onlinePreferences.getAccount()).willReturn(account)
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))

        // When
        val test = useCase.updateUserOptins(OptinStatus(optins, optOuts, newsletterOptions)).test()

        // Then
        test.assertComplete()
            .assertNoErrors()

        verifyNoInteractions(accountService)
        verifyNoInteractions(newsletterService)
    }

    @Test
    fun should_update_account_only_when_optins_have_changed_and_email_is_false() = runTest {
        // Given
        val optins = Optins(
            email = false,
            sms = true,
            mail = true,
            groupement = true,
            shareDetails = true,
            emailItm = false,
            emailPartner = false,
            smsItm = false,
            smsPartner = false
        )
        val account = Data.partAccount.copy(optins = optins)
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val newsletterOptions =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        val optOuts = OptOuts()
        given(onlinePreferences.getAccount()).willReturn(account)
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
        val toUpdate = optins.copy(mail = false)
        given(accountService.updateAccountNew(any(), any())).willReturn(Result.success(Unit))

        // When
        val test =
            useCase.updateUserOptins(OptinStatus(toUpdate, optOuts, newsletterOptions)).test()
        test.awaitTerminalEvent()

        // Then
        test.assertComplete()
            .assertNoErrors()

        verify(accountService).updateAccountNew(
            eq("accountId"),
            argThat {
                it.optins?.emailItm == false
            }
        )
        verifyNoInteractions(newsletterService)
    }

    @Test
    fun should_update_newsletter_when_email_is_optin() = runTest {
        // Given
        val optins = Optins(
            email = true,
            sms = true,
            mail = true,
            groupement = true,
            shareDetails = true,
            emailItm = false,
            emailPartner = false,
            smsItm = false,
            smsPartner = false
        )
        val account = Data.partAccount.copy(optins = optins)
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val newsletterOptions =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        val optOuts = OptOuts()
        given(newsletterService.updateNewsletterIfNecessary(any()))
            .willReturn(Completable.complete())

        // When
        val test = useCase.updateUserNewsLetters(OptinStatus(optins, optOuts, newsletterOptions))
            .test()

        // Then
        test.assertComplete()
            .assertNoErrors()

        verify(accountService, never()).updateAccountNew(any(), any())
        verify(newsletterService).updateNewsletterIfNecessary(eq(newsletterOptions))
    }

    @Test
    fun should_except_with_noMobilePhone_when_sms_optin_is_set_and_phone_number_is_not_mobile() {
        val optins = Optins(
            email = true,
            sms = true,
            mail = false,
            groupement = true,
            shareDetails = true,
            emailItm = false,
            emailPartner = false,
            smsItm = false,
            smsPartner = false
        )
        val optOuts = OptOuts()
        val account = Data.partAccount.copy(optins = optins.copy(sms = false))
        given(onlinePreferences.getAccount()).willReturn(account)
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
        val newsletterOptions = NewsletterOptions(null, null, null, null)

        // When
        val test = useCase.updateUserOptins(OptinStatus(optins, optOuts, newsletterOptions)).test()

        // Then
        test.assertError(NoMobilePhoneNumberException::class.java)
    }
}
