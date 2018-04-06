package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class PaymentViewModelTest {

    @Mock lateinit var userProfile: UserProfile
    lateinit var viewModel: PaymentViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(userProfile.observeAccount()).willReturn(Observable.empty())
        viewModel = PaymentViewModel(userProfile)
    }

    @Test
    fun should_update_billing_address_when_it_changes() {
        // Given
        val accountSubject = BehaviorSubject.create<Account>()
        given(userProfile.observeAccount()).willReturn(accountSubject)

        // When
        viewModel.subscribeToBillingAddressChanges()
        accountSubject.onNext(onlineAccount)

        // Then
        assertThat(viewModel.billingAddress.get().rawAddress).isEqualTo(onlineAccount.address)
    }

}