package com.intermarche.moninter.domain.account

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetOptInsUseCasesTest {

    @Mock
    lateinit var newsletterService: NewsletterService

    @Mock
    lateinit var accountService: AccountService

    @Mock
    lateinit var userPreferences: OnlinePreferences

    private val useCase by lazy {
        GetOptInsUseCase(accountService, newsletterService, userPreferences)
    }

    @Test
    fun should_combine_optins_from_account_and_newsletter_when_exists() {
        // Given
        val account = Data.partAccount.copy(
            optins = Optins(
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
        )
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val newsletterOptions =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        given(newsletterService.getNewsletterOptions(eq(false))).willReturn(
            Single.just(
                newsletterOptions
            )
        )
        given(userPreferences.getAccount()).willReturn(account)

        // When
        val test = useCase.get().test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
            .check(0) {
                assertThat(it).isNotNull()
                assertThat(it.accountOptins).isEqualTo(account.optins)
                assertThat(it.newsletterOptions).isEqualTo(newsletterOptions)
            }
    }

    @Test
    fun should_create_empty_optins_when_account_has_none() {
        // Given
        val account = Data.partAccount.copy(optins = null)
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val newsletterOptions =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        given(newsletterService.getNewsletterOptions(eq(false))).willReturn(
            Single.just(
                newsletterOptions
            )
        )
        given(userPreferences.getAccount()).willReturn(account)

        // When
        val test = useCase.get().test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
            .check(0) {
                assertThat(it).isNotNull()
                assertThat(it.accountOptins.email).isNull()
                assertThat(it.accountOptins.shareDetails).isNull()
                assertThat(it.accountOptins.sms).isNull()
                assertThat(it.accountOptins.mail).isNull()
                assertThat(it.newsletterOptions).isEqualTo(newsletterOptions)
            }
    }

    @Test
    fun should_get_data_from_accountService_and_force_newsletter_when_force_is_set() {
        // Given
        val account = Data.partAccount.copy(
            optins = Optins(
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
        )
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val newsletterOptions =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        given(userPreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(newsletterService.getNewsletterOptions(eq(true))).willReturn(
            Single.just(
                newsletterOptions
            )
        )
        given(accountService.fetchAccount(eq("accountId"))).willReturn(Single.just(account))

        // When
        val test = useCase.get(force = true).test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
            .check(0) {
                assertThat(it).isNotNull()
                assertThat(it.accountOptins).isEqualTo(account.optins)
                assertThat(it.newsletterOptions).isEqualTo(newsletterOptions)
            }
    }

    @Test
    fun should_not_fail_on_newsletter_options_when_email_is_inactive() {
        val account = Data.partAccount.copy(
            optins = Optins(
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
        )
        given(userPreferences.getAccount()).willReturn(account)
        given(newsletterService.getNewsletterOptions(any())).willReturn(
            Single.error(
                RuntimeException("Test error")
            )
        )

        // When
        val test = useCase.get().test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
            .check(0) {
                assertThat(it).isNotNull()
                assertThat(it.accountOptins).isEqualTo(account.optins)
                assertThat(it.newsletterOptions).isEqualTo(
                    NewsletterOptions(
                        null,
                        null,
                        null,
                        null
                    )
                )
            }
    }

    @Test
    fun should_fail_on_newsletter_options_when_newsletter_call_failed_and_email_is_active() {
        val account = Data.partAccount.copy(
            optins = Optins(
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
        )
        given(userPreferences.getAccount()).willReturn(account)
        given(newsletterService.getNewsletterOptions(any())).willReturn(
            Single.error(
                RuntimeException("Test error")
            )
        )

        // When
        val test = useCase.get(force = false).test()

        // Then
        test.assertError(RuntimeException::class.java)
    }
}
