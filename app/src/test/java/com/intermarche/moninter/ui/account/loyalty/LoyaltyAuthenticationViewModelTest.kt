package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.THURSDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime

@RunWith(MockitoJUnitRunner::class)
class LoyaltyAuthenticationViewModelTest {

    @Mock lateinit var localPreferences: LocalPreferences

    lateinit var viewModel: LoyaltyAuthenticationViewModel

    @Test
    fun should_not_be_updated() {

        // Given
        given(localPreferences.getDriveStore()).willReturn(getStore("50001"))
        given(localPreferences.observeStore()).willReturn(Observable.just(some(getStore("50001"))))
        viewModel = LoyaltyAuthenticationViewModel(localPreferences)

        // Then
        assertFalse(viewModel.storeUpdated)
    }

    @Test
    fun should_be_updated() {

        // Given
        given(localPreferences.observeStore()).willReturn(Observable.just(some(getStore("50001")), some(getStore("50002"))))
        viewModel = LoyaltyAuthenticationViewModel(localPreferences)

        // Then
        assertTrue(viewModel.storeUpdated)
    }

    private fun getStore(id: String) = Store(id = id,
                                             tradeNameLabel = "INTERMARCHE",
                                             modelLabel = "CONTACT",
                                             address = Store.Address(address = "AVENUE DE LORRAINE",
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
                                             openingDays = listOf(OpeningDay(MONDAY, mutableListOf(ts("09:00", "20:00"))),
                                                                  OpeningDay(TUESDAY, mutableListOf(ts("09:00", "20:00"))),
                                                                  OpeningDay(WEDNESDAY, mutableListOf(ts("09:00", "20:00"))),
                                                                  OpeningDay(THURSDAY, mutableListOf())),
                                             services = emptyList(),
                                             eCommerceServices = emptyList())
}

private fun ts(start: String, end: String) = Store.TimeSlot(LocalTime.parse(start), LocalTime.parse(end))
