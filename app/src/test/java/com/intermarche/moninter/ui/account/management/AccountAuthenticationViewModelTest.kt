package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.given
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
class AccountAuthenticationViewModelTest {

    @Mock private lateinit var storesManager: UserStoresManager

    lateinit var viewModel: AccountAuthenticationViewModel

    @Test
    fun should_not_be_updated() {

        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(getStore("50001")))
        viewModel = AccountAuthenticationViewModel(storesManager)

        // Then
        assertFalse(viewModel.storeUpdated)
    }

    @Test
    fun should_be_updated() {

        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(getStore("50001"), getStore("50002")))
        viewModel = AccountAuthenticationViewModel(storesManager)

        // Then
        assertTrue(viewModel.storeUpdated)
    }

    private fun getStore(id: String) = StorePresent(Store(id = id,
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
                                                                            web = null),
                                                          distance = 22834,
                                                          openingDays = listOf(OpeningDay(MONDAY, mutableListOf(ts("09:00", "20:00"))),
                                                                               OpeningDay(TUESDAY, mutableListOf(ts("09:00", "20:00"))),
                                                                               OpeningDay(WEDNESDAY, mutableListOf(ts("09:00", "20:00"))),
                                                                               OpeningDay(THURSDAY, mutableListOf())),
                                                          services = emptyList(),
                                                          eCommerceServices = emptyList()))
}

private fun ts(start: String, end: String) = Store.TimeSlot(LocalTime.parse(start), LocalTime.parse(end))
