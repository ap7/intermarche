package com.intermarche.moninter.ui.account.management.preferences

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.account.signup.OptinValue
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.deepMock
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test


class NotificationsViewModelTest {

    private lateinit var useCase: UpdateOptInsUseCase
    private lateinit var userPreferences: OnlinePreferences
    private lateinit var viewModel: NotificationsViewModel
    private val optInValue = OptinValue(true, "Oui")

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        useCase = mock()
        userPreferences = mock()
        val optInValues = listOf(optInValue)
        viewModel = NotificationsViewModel(useCase, userPreferences, optInValues)
    }

    @Test
    fun should_observe() {
        // Given
        given(userPreferences.getAccount()).willReturn(fullMock())
        given(useCase.execute(any(), any(), any(), any())).willReturn(Completable.complete())
        // When
        val observer = viewModel.optIns.test()
        // Then
        observer.assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.success }
                .assertValueCount(2)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_update_fail() {
        // Given
        given(userPreferences.getAccount()).willReturn(fullMock())
        given(useCase.execute(any(), any(), any(), any())).willReturn(Completable.error(Exception()))
        val observer = viewModel.optIns.test()
        observer.assertValueCount(2)
        // When
        viewModel.updateOptIns(UiOptIns(optInValue, optInValue, optInValue, optInValue))
        // Then
        observer.assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.error }
                .assertValueAt(4) { it.success }
                .assertValueCount(5)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_update_success() {
        // Given
        given(userPreferences.getAccount()).willReturn(fullMock())
        given(useCase.execute(any(), any(), any(), any())).willReturn(Completable.complete())
        val observer = viewModel.optIns.test()
        observer.assertValueCount(2)
        // When
        viewModel.updateOptIns(UiOptIns(optInValue, optInValue, optInValue, optInValue))
        // Then
        observer.assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.success }
        observer.assertValueCount(4)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_have_a_mobile_phone_when_online_prefs_has_one() {
        // Given
        given(userPreferences.getAccount()).willReturn(Data.onlineAccount.copy(cellPhone = "0678945612"))

        // When
        val result = viewModel.hasValidMobilePhone()

        // Then
        assertThat(result).isTrue()
    }

    @Test
    fun should_not_have_a_mobile_phone_when_online_prefs_has_none() {
        // Given
        given(userPreferences.getAccount()).willReturn(Data.onlineAccount.copy(cellPhone = null))

        // When
        val result = viewModel.hasValidMobilePhone()

        // Then
        assertThat(result).isFalse()
    }

    @Test
    fun should_refresh_when_refresh_is_invoked() {
        // Given
        val o1 = mock<Optins>()
        val o2 = mock<Optins>()
        given(userPreferences.getAccount()).willReturn(deepMock())
        given(userPreferences.getAccount()!!.optins).willReturn(o1, o2)

        val test = viewModel.optIns.test()
        test.assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.success }

        // When
        viewModel.refresh()

        // Then
        test.assertValueCount(3)
                .assertValueAt(2) { it.success }

    }
}