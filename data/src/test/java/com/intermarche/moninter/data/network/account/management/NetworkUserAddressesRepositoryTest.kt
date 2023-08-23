package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.management.Data.address
import com.intermarche.moninter.data.network.account.management.Data.address1Json
import com.intermarche.moninter.data.network.account.management.Data.address1JsonNew
import com.intermarche.moninter.data.network.account.management.Data.address2JsonNew
import com.intermarche.moninter.data.network.account.util.CityJson
import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.store.SigmaStoreDetailJson
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import retrofit2.Response

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class NetworkUserAddressesRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var accountApi: AccountApi

    @Mock
    private lateinit var storeApi: StoreApi

    @Mock
    private lateinit var geolocationApi: GeolocationApi

    private val countries = listOf(Country("FRA", "France"), Country("UK", "England"))

    lateinit var userAddressesRepository: NetworkUserAddressesRepository

    @Before
    fun setUp() {
        userAddressesRepository = NetworkUserAddressesRepository(
            accountApi,
            storeApi,
            geolocationApi,
            countries,
            userProfile,
            testDispatcher,
        )
    }

    @Test
    fun should_get_user_addresses_when_user_profile_is_defined_and_server_answers_clean_response() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(accountApi.getUserAddresses(eq(authProfile.accountId), any())).willReturn(
            Single.just(
                listOf(address1JsonNew, address2JsonNew),
            ),
        )

        // When
        val userAddresses = userAddressesRepository.getUserAddresses().test()

        // Then
        userAddresses
            .assertNoErrors()
            .assertComplete()
            .assertValueCount(1)
            .assertValueAt(0) { it.billingAddresses.size == 1 && it.shippingAddresses.size == 1 }
    }

    @Test
    fun should_transmit_fromCheckout_flag() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(accountApi.getUserAddresses(eq(authProfile.accountId), eq(true))).willReturn(
            Single.just(
                listOf(address1JsonNew, address2JsonNew),
            ),
        )

        // When
        val userAddresses = userAddressesRepository.getUserAddresses(fromCheckout = true).test()

        // Then
        userAddresses
            .assertNoErrors()
            .assertComplete()
            .assertValueCount(1)
            .assertValueAt(0) { it.billingAddresses.size == 1 && it.shippingAddresses.size == 1 }
    }

    @Test
    fun should_yield_error_when_user_profile_is_not_defined() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(null)

        // When
        val userAddresses = userAddressesRepository.getUserAddresses().test()

        // Then
        userAddresses
            .assertNoValues()
            .assertError { it is IllegalStateException }
    }

    @Suppress("SimplifyBooleanWithConstants")
    @Test
    fun should_not_be_available_for_current_store_when_api_returned_empty_list() {
        // Given
        val account = mock<Account>()
        given(userProfile.getAccount()).willReturn(account)
        given(account.storeId).willReturn("storeId")
        given(storeApi.getStoresShippingInCity(eq(address1Json.cityName), eq(address1Json.zipCode)))
            .willReturn(Single.just(emptyList()))

        val address1 = address1Json.asUserAddress(countries.associateBy { it.code })

        // When
        val isAvailable = userAddressesRepository.isAvailableForCurrentStore(
            address1.addressInfo.cityName,
            address1.addressInfo.zipCode,
        ).test()

        // Then
        isAvailable.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == false }
    }

    @Suppress("SimplifyBooleanWithConstants")
    @Test
    fun should_be_available_for_current_store_when_api_returned_non_empty_list() {
        // Given
        val account = mock<Account>()
        given(userProfile.getAccount()).willReturn(account)
        given(account.storeId).willReturn("storeId")
        given(storeApi.getStoresShippingInCity(eq(address1Json.cityName), eq(address1Json.zipCode)))
            .willReturn(Single.just(listOf(SigmaStoreDetailJson(1, "storeId"))))

        val address1 = address1Json.asUserAddress(countries.associateBy { it.code })

        // When
        val isAvailable = userAddressesRepository.isAvailableForCurrentStore(
            address1.addressInfo.cityName,
            address1.addressInfo.zipCode,
        ).test()

        // Then
        isAvailable.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == true }
    }

    @Test
    fun should_create_a_userAddress_when_its_id_is_CREATE() = runTest(testDispatcher) {
        // Given
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(accountApi.createUserAddress(any(), any())).willReturn(address1JsonNew)
        val createdAddress = address.copy(id = UserAddress.ID_ADDRESS_IN_CREATION)

        // When
        userAddressesRepository.upsertAddress(createdAddress)

        // Then
        verify(accountApi).createUserAddress(eq(authProfile.accountId), any())
    }

    @Test
    fun should_update_a_userAddress_when_its_id_exists() = runTest(testDispatcher) {
        // Given
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(accountApi.updateUserAddress(any(), any(), any())).willReturn(address1JsonNew)
        val createdAddress = address.copy(id = 12345)

        // When
        userAddressesRepository.upsertAddress(createdAddress)

        // Then
        verify(accountApi).updateUserAddress(eq(authProfile.accountId), eq(12345), any())
    }

    @Test
    fun should_simply_get_city_names_when_geolocation_service_responds_a_list_of_cities() {
        // Given
        given(geolocationApi.getCities(any())).willReturn(
            Single.just(
                listOf(
                    CityJson("Mos Eisley"),
                    CityJson("Mos Espa"),
                ),
            ),
        )

        // When
        val test = userAddressesRepository.getCityNamesForZipcode("zipcode").test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it.size == 2 && it[0] == "Mos Eisley" && it[1] == "Mos Espa" }
    }

    @Test
    fun should_simply_transfer_error_when_unexpected_error_happened_on_geolocations() {
        // Given
        given(geolocationApi.getCities(any())).willReturn(
            Single.error(RuntimeException("Test error")),
        )

        // When
        val test = userAddressesRepository.getCityNamesForZipcode("zipcode").test()

        // Then
        test.assertError { it is RuntimeException }
    }

    @Test
    fun should_delete_call_api() = runTest {
        // Given
        val accountId = "accountId"
        val addressId = 1

        given(accountApi.deleteUserAddress(eq(accountId), eq(addressId)))
            .willReturn(Response.success(Unit))

        // When
        val test = userAddressesRepository.deleteShippingAddress(accountId, addressId)

        // Then
        assertTrue(test.isSuccess)
        assertFalse(test.isFailure)
    }
}

private val authProfile = AuthProfile("accountId")
