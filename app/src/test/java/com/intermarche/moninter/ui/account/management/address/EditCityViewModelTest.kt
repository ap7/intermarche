package com.intermarche.moninter.ui.account.management.address

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.management.address.EditCityViewModel.Listener
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verifyNoInteractions

@RunWith(MockitoJUnitRunner::class)
class EditCityViewModelTest {

    @Mock
    private lateinit var repository: UserAddressesRepository

    lateinit var viewModel: EditCityViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        viewModel = EditCityViewModel(repository, false)
    }

    @Test
    fun should_fetch_addresses_into_cities_when_multiple_cities() {
        // Given
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(
            Single.just(
                listOf(
                    "City1",
                    "City2"
                )
            )
        )
        viewModel.zipCode.set("12345")

        // When
        val completedCities = viewModel.cities

        // Then
        assertThat(completedCities.get()?.size).isEqualTo(2)
        assertThat(viewModel.city.get()).isEqualTo("")
        assertThat(viewModel.cityValidator.validate(viewModel.city.get(), true).value).isFalse()
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_get_not_found_error_message_when_ServiceNotFoundException() {
        // Given
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(
            Single.error(
                ServiceNotFoundException(null, "Test error", RuntimeException())
            )
        )

        // When
        viewModel.zipCode.set("12345")

        // Then
        assertThat(viewModel.cities.get()?.size).isEqualTo(0)
        assertThat(viewModel.error.get()).isEqualTo(R.string.account_address_zipcode_not_found)
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_retry_on_next_character_when_error_occurred() {
        // Given
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(
            Single.error(
                RuntimeException("Test error")
            )
        )
        given(repository.getCityNamesForZipcode(eq("56789"))).willReturn(
            Single.just(
                listOf(
                    "City1",
                    "City2"
                )
            )
        )

        // When
        viewModel.zipCode.set("12345")
        viewModel.zipCode.set("56789")

        // Then
        assertThat(viewModel.cities.get()?.size).isEqualTo(2)
        assertThat(viewModel.error.get()).isEqualTo(0)
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_not_try_to_invoke_service_when_zipcode_is_not_french() {
        // Given
        val nonFrenchZipCodes = arrayOf(
            "1234",
            "567890",
            "azert",
            "12345PPZ"
        )
        // When
        nonFrenchZipCodes.forEach { viewModel.zipCode.set(it) }

        // Then
        assertThat(viewModel.error.get()).isEqualTo(0)
        assertThat(viewModel.isLoading.get()).isFalse()

        verifyNoInteractions(repository)
    }

    @Test
    fun should_force_city_value_when_one_city_possible() {
        // Given
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(Single.just(listOf("City1")))
        viewModel.zipCode.set("12345")

        // When
        val completedCities = viewModel.cities

        // Then
        assertThat(completedCities.get()?.size).isEqualTo(1)
        assertThat(viewModel.city.get()).isEqualTo("City1")
        assertThat(viewModel.cityValidator.validate(viewModel.city.get(), true).value).isTrue()
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_retry_when_first_call_failed() {
        // Given
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(
            Single.error(RuntimeException("Test error")),
            Single.just(listOf("City1"))
        )
        viewModel.zipCode.set("12345")

        // given assertions
        assertThat(viewModel.cities.get()).isEmpty()
        assertThat(viewModel.error.get()).isEqualTo(R.string.error_unexpected)

        // When
        viewModel.retry()

        // Then
        assertThat(viewModel.error.get()).isEqualTo(0)
        assertThat(viewModel.cities.get()?.size).isEqualTo(1)
    }

    @Test
    fun should_put_error_when_city_is_not_served_by_store_and_flag_is_active() {
        // Given
        given(
            repository.isAvailableForCurrentStore(
                eq("cityname"),
                eq("12345")
            )
        ).willReturn(Single.just(false))
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(Single.just(listOf("cityname")))
        val viewModel = EditCityViewModel(repository, true)
        val listener = mock<Listener>()
        viewModel.listener = listener
        viewModel.zipCode.set("12345")

        // When
        val error = viewModel.cityError.get()

        // Then
        assertThat(error).isEqualTo(R.string.delivery_shipping_address_zipcode_not_served)
        verify(listener, never()).onAddressValidated()
    }

    @Test
    fun should_get_success_when_city_is_served_by_store_and_flag_is_active() {
        // Given
        given(
            repository.isAvailableForCurrentStore(
                eq("cityname"),
                eq("12345")
            )
        ).willReturn(Single.just(true))
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(Single.just(listOf("cityname")))
        val viewModel = EditCityViewModel(repository, true)
        val listener = mock<Listener>()
        viewModel.listener = listener
        viewModel.zipCode.set("12345")

        // When
        val error = viewModel.cityError.get()

        // Then
        assertThat(error).isEqualTo(0)
        verify(listener).onAddressValidated()
    }

    @Test
    fun should_remember_latest_entered_city_when_zipcode_changed_with_success() {
        // Given
        given(repository.getCityNamesForZipcode(eq("12345"))).willReturn(
            Single.just(
                listOf(
                    "cityname1",
                    "cityname2"
                )
            )
        )
        viewModel.city.set("cityname1")

        // When
        viewModel.zipCode.set("12345")

        // Then
        assertThat(viewModel.city.get()).isEqualTo("cityname1")
    }
}
