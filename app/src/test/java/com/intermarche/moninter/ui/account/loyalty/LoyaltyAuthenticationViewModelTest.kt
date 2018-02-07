package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LoyaltyAuthenticationViewModelTest {

    @Mock lateinit var localPreferences: LocalPreferences

    lateinit var viewModel: LoyaltyAuthenticationViewModel

    @Test
    fun should_not_be_updated() {

        // Given
        given(localPreferences.getDriveStore()).willReturn(getStore("50001"))
        given(localPreferences.observeStore()).willReturn(Observable.just(getStore("50001")))
        viewModel = LoyaltyAuthenticationViewModel(localPreferences)

        // Then
        assertFalse(viewModel.storeUpdated)
    }

    @Test
    fun should_be_updated() {

        // Given
        given(localPreferences.observeStore()).willReturn(Observable.just(getStore("50001"), getStore("50002")))
        viewModel = LoyaltyAuthenticationViewModel(localPreferences)

        // Then
        assertTrue(viewModel.storeUpdated)
    }

    private fun getStore(id: String) = Store(id = id,
                                             tradeNameLabel = "INTERMARCHE",
                                             modelLabel = "CONTACT",
                                             address = Address(address = "AVENUE DE LORRAINE",
                                                               additionalAddress = "LE REPEROUX",
                                                               postCode = "87290",
                                                               latLon = LatLon(46.13396, 1.27541),
                                                               townLabel = "CHATEAUPONSAC",
                                                               region = null),
                                             contact = Contact(tel = "0555765758",
                                                               mail = "PDV50302@MOUSQUETAIRES.COM",
                                                               fax = "0555765900",
                                                               mobile = null),
                                             distance = 22834,
                                             openingDays = linkedMapOf("monday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                                       "tuesday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                                       "wednesday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                                       "thursday" to mutableListOf()),
                                             services = emptyList(),
                                             eCommerceServices = emptyList())
}