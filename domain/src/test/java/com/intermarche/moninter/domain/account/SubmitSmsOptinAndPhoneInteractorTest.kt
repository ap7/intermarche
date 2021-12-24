package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SubmitSmsOptinAndPhoneInteractorTest {

    @Mock
    lateinit var accountService: AccountService

    @Mock
    lateinit var onlinePreferences: OnlinePreferences
    lateinit var interactor: SubmitSmsOptinAndPhoneInteractor

    @Before
    fun setUp() {
        FeatureFlippingLocal.init(mock())
        ItmSchedulers.initForTests()
        interactor = SubmitSmsOptinAndPhoneInteractor(onlinePreferences, accountService)
    }

    @Test
    fun should_submit_to_service_with_sms_activated_and_cell_phone_when_invoked() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(Data.authProfile)
        given(accountService.updateAccount(any(), any())).willReturn(Completable.complete())

        // When
        val test = interactor.activateSmsOptinWithPhone("phoneNumber").test()

        // Then
        test.assertComplete()
            .assertNoErrors()
        verify(accountService).updateAccount(
            eq(Data.authProfile.accountId),
            argThat { it.optins?.smsItm == true && it.cellPhone == "phoneNumber" }
        )
    }

    @Test
    fun should_abort_call_when_account_is_absent() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(null)

        // When
        val test = interactor.activateSmsOptinWithPhone("phoneNumber").test()

        // Then
        test.assertError(IllegalStateException::class.java)
        verify(accountService, never()).updateAccount(any(), any())
    }
}
