package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Data.address
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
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
class UpsertShippingAddressInteractorTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var addressesRepository: UserAddressesRepository

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences
    private lateinit var interactor: UpsertShippingAddressInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = UpsertShippingAddressInteractor(addressesRepository, onlinePreferences)
    }

    @Test
    fun should_transmit_request_to_repository_and_fill_data_with_user_info_when_prefs_has_account() =
        runTest(testDispatcher) {
            // Given
            val account = fullMock<Account>()
            given(account.firstName).willReturn(address.userInfo.firstName)
            given(account.lastName).willReturn(address.userInfo.lastName)
            given(account.phone).willReturn(address.userInfo.homePhoneNumber)
            given(account.cellPhone).willReturn(address.userInfo.mobilePhoneNumber)

            given(addressesRepository.upsertAddress(any())).willReturn(Result.success(Unit))
            given(onlinePreferences.getAccount()).willReturn(account)

            // When
            interactor.execute(
                id = address.id,
                addressInfo = address.addressInfo,
                isMainAddress = address.isMainAddress,
                label = address.label,
            )

            // Then
            verify(addressesRepository).upsertAddress(eq(address))
        }

    @Test
    fun should_fail_when_prefs_has_no_account() = runTest(testDispatcher) {
        // Given
        given(onlinePreferences.getAccount()).willReturn(null)

        // When
        val test = interactor.execute(
            id = address.id,
            addressInfo = address.addressInfo,
            isMainAddress = address.isMainAddress,
            label = address.label,
        )

        // Then
        Assert.assertTrue(test.isFailure)
        Assert.assertTrue(test.exceptionOrNull() is IllegalStateException)
    }
}
