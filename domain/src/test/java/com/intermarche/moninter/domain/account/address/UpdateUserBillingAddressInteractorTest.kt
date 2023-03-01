package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.Data.authProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class UpdateUserBillingAddressInteractorTest {

    @Mock
    lateinit var accountService: AccountService

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    lateinit var interactor: UpdateUserBillingAddressInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = UpdateUserBillingAddressInteractor(onlinePreferences, accountService)
    }

    @Test
    fun should_update_server_address_when_execute_interactor() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(
            accountService.updateAccount(
                eq("accountId"),
                any()
            )
        ).willReturn(Completable.complete())

        // When
        val completable = interactor.forceUpdateAddress(
            mainAddress = "mainAddress",
            building = "building",
            cityName = "cityName",
            country = Country("FRA", "France"),
            floor = Floor.GROUND,
            postCode = "postCode",
            postBox = "postBox"
        ).test()

        // Then
        completable.assertComplete()
            .assertNoErrors()

        verify(accountService, once()).updateAccount(
            eq("accountId"),
            argThat {
                it.address == "mainAddress" &&
                    it.building == "building" &&
                    it.city == "cityName" &&
                    it.country == Country("FRA", "France") &&
                    it.postCode == "postCode" &&
                    it.sublocality == "postBox"
            }
        )
    }

    @Test
    fun should_fail_gracefully_when_authProfile_is_not_filled() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(null)

        // When
        val completable = interactor.forceUpdateAddress(
            mainAddress = "mainAddress",
            building = "building",
            cityName = "cityName",
            country = Country("FRA", "France"),
            floor = Floor.GROUND,
            postCode = "postCode",
            postBox = "postBox"
        ).test()

        // Then
        completable.assertError { it is IllegalStateException }

        verify(accountService, never()).updateAccount(any(), any())
    }

    @Test
    fun should_fail_when_API_call_failed() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(
            Completable.error(
                RuntimeException("Test error")
            )
        )

        // When
        val completable = interactor.forceUpdateAddress(
            mainAddress = "mainAddress",
            building = "building",
            cityName = "cityName",
            country = Country("FRA", "France"),
            floor = Floor.GROUND,
            postCode = "postCode",
            postBox = "postBox"
        ).test()

        // Then
        completable.assertError { it is RuntimeException }
    }
}
