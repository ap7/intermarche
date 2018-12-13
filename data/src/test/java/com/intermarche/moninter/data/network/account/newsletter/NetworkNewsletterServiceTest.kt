package com.intermarche.moninter.data.network.account.newsletter

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.NewsletterOptions
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkNewsletterServiceTest {

    @Mock private lateinit var onlinePreferences: OnlinePreferences
    @Mock private lateinit var localStorage: LocalNewsletterOptionsStorage
    @Mock private lateinit var newsletterApi: NewsletterApi
    @Mock private lateinit var newsletterPostApi: NewsletterPostApi

    private val service by lazy {
        NetworkNewsletterService(onlinePreferences, newsletterApi, newsletterPostApi, localStorage)
    }


    private val authProfile = AuthProfile("accessToken", "accountId")

    /* *********************************************
     * READ tests
     * *********************************************/

    @Test
    fun should_get_empty_optins_when_service_answers_empty_and_local_has_nothing() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(newsletterApi.getNewsletterOptions(eq("accountId"))).willReturn(Single.just(NewsletterOptionsJson(emptyList())))

        // When
        val test = service.getNewsletterOptions().test()

        // Then
        test.assertValueCount(1)
                .assertNoErrors()
                .check(0) {
                    assertThat(it).isNotNull()
                    assertThat(it.driveInfo).isNull()
                    assertThat(it.promo).isNull()
                    assertThat(it.voucher).isNull()
                }

    }

    @Test
    fun should_get_local_optins_when_force_is_false_and_value_exists() {
        // Given
        given(localStorage.localOptions).willReturn(NewsletterOptions(true, true, true))

        // When
        val test = service.getNewsletterOptions().test()

        // Then
        test.assertValueCount(1)
                .assertNoErrors()
                .check(0) {
                    assertThat(it).isNotNull()
                    assertThat(it.driveInfo).isTrue()
                    assertThat(it.promo).isTrue()
                    assertThat(it.voucher).isTrue()
                }
    }


    @Test
    fun should_get_from_WS_then_store_result_when_force_is_true() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(newsletterApi.getNewsletterOptions(eq("accountId"))).willReturn(Single.just(NewsletterOptionsJson(listOf(
                NewsletterSubscriptionJson(false, "1"), // Actualités et promotions Intermarché
                NewsletterSubscriptionJson(true, "3"), // Actualités et offres de votre Drive Intermarché
                NewsletterSubscriptionJson(true, "9"), // Actualités de votre magasin
                NewsletterSubscriptionJson(false, "10"),// Actualité Intermarché Shopping
                NewsletterSubscriptionJson(false, "2")  // Actualités de la carte de Fidelité Intermarché
        ))))

        // When
        val test = service.getNewsletterOptions(force = true).test()

        // Then
        val expected = NewsletterOptions(promo = false, driveInfo = true, voucher = false)

        test.assertValueCount(1)
                .assertNoErrors()
                .check(0) {
                    assertThat(it).isEqualTo(expected)
                }

        verify(localStorage, never()).localOptions
        verify(localStorage).localOptions = eq(expected)
    }

    /* *********************************************
     * WRITE tests
     * *********************************************/

    @Test
    fun should_post_values_to_server_when_local_storage_is_empty() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(newsletterPostApi.updateNewsletterOptions(eq("accountId"), any())).willReturn(Completable.complete())
        val options = NewsletterOptions(true, true, true)

        // When
        val test = service.updateNewsletterIfNecessary(options).test()

        // Then
        test.assertComplete()
        verify(newsletterPostApi).updateNewsletterOptions(eq("accountId"), argThat { opt ->
            opt.subscriptions.any { it.optionCode == "1" && it.isActive == true }
                    && opt.subscriptions.any { it.optionCode == "10" && it.isActive == true }
                    && opt.subscriptions.any { it.optionCode == "3" && it.isActive == true }
        })

        verify(localStorage).localOptions = eq(options)
    }

    @Test
    fun should_not_write_to_local_storage_when_WS_failed() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(newsletterPostApi.updateNewsletterOptions(eq("accountId"), any())).willReturn(Completable.error(RuntimeException("Test error")))
        val options = NewsletterOptions(true, true, true)

        // When
        val test = service.updateNewsletterIfNecessary(options).test()

        // Then
        test.assertError(RuntimeException::class.java)
        verify(localStorage, never()).localOptions = any()
    }

    @Test
    fun should_not_write_to_WS_when_data_did_not_change() {
        // Given
        val options = NewsletterOptions(true, true, true)
        given(localStorage.localOptions).willReturn(options)

        // When
        val test = service.updateNewsletterIfNecessary(options).test()

        // Then
        verifyZeroInteractions(newsletterPostApi)
        test.assertComplete()
                .assertNoErrors()
    }
}