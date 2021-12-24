package com.intermarche.moninter.domain.discount

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.discount.BenefitCode.DiscountBenefit
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.ALL
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.now
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class GetUserDiscountCodesInteractorTest {

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var repository: DiscountCodeRepository

    private val interactor: GetUserDiscountCodesInteractor by lazy {
        GetUserDiscountCodesInteractor(userProfile, repository)
    }

    @Test
    fun should_get_exception_when_user_is_not_logged_in() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(null)

        // When
        val test = interactor.execute().test()

        // Then
        test.assertError(IllegalStateException::class.java)

        verifyZeroInteractions(repository)
    }

    @Test
    fun should_fetch_codes_from_WS_when_it_exist() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("access", "accountId"))
        given(repository.getCodes(eq("accountId"))).willReturn(
            Single.just(
                listOf(
                    DiscountBenefit(
                        "code",
                        now(),
                        ZonedDateTime.now(),
                        "label",
                        1.0,
                        TermsOfUse(1.0, null, ALL),
                        true,
                        null,
                        1.0,
                        Type.PERCENTAGE
                    )
                )
            )
        )

        // When
        val test = interactor.execute().test()

        // Then
        test.assertNoErrors()
            .check(0) {
                assertThat(it).hasSize(1)
                assertThat(it[0]).isInstanceOf(DiscountBenefit::class.java)
                assertThat((it[0] as DiscountBenefit).code).isEqualTo("code")
            }
    }
}
