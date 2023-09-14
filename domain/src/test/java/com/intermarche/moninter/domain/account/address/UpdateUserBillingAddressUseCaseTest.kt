package com.intermarche.moninter.domain.account.address

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.Data.authProfile
import com.intermarche.moninter.domain.account.accountFixture
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class UpdateUserBillingAddressUseCaseTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    lateinit var accountService: AccountService

    @Mock
    lateinit var userAddressesRepository: UserAddressesRepository

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    lateinit var updateUserBillingAddressUseCase: UpdateUserBillingAddressUseCase

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        updateUserBillingAddressUseCase = UpdateUserBillingAddressUseCase(
            onlinePreferences,
            userAddressesRepository,
            accountService,
            testDispatcher,
        )
    }

    @Test
    fun should_update_server_address_when_execute_interactor() = runTest(testDispatcher) {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(
            accountService.fetchAccount(
                eq("accountId"),
            ),
        ).willReturn(Single.just(accountFixture))
        given(userAddressesRepository.updateBillingAddress(any())).willReturn(Result.success(Unit))

        // When
        val res = updateUserBillingAddressUseCase.execute(
            id = 7,
            mainAddress = "mainAddress",
            building = "building",
            cityName = "cityName",
            country = Country("FRA", "France"),
            postCode = "postCode",
            postBox = "postBox",
        )

        // Then
        Assert.assertTrue(res.isSuccess)
        verify(userAddressesRepository, once()).updateBillingAddress(
            argThat {
                it.address == "mainAddress" &&
                    it.building == "building" &&
                    it.city == "cityName" &&
                    it.country == Country("FRA", "France") &&
                    it.zipCode == "postCode" &&
                    it.sublocality == "postBox"
            },
        )
    }

    @Test
    fun should_fail_when_API_call_failed() = runTest(testDispatcher) {
        // Given
        given(userAddressesRepository.updateBillingAddress(any())).willReturn(
            Result.failure(
                RuntimeException("Test error"),
            ),
        )

        // When
        val res = updateUserBillingAddressUseCase.execute(
            id = 7,
            mainAddress = "mainAddress",
            building = "building",
            cityName = "cityName",
            country = Country("FRA", "France"),
            postCode = "postCode",
            postBox = "postBox",
        )

        // Then
        Assert.assertTrue(res.isFailure)
        Truth.assertThat(res.exceptionOrNull()).isInstanceOf(RuntimeException::class.java)
    }
}
