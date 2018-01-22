package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.LOYALTY
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import java.util.Locale

@RunWith(MockitoJUnitRunner.Silent::class)
class StoreLocatorViewModelTest {

    private lateinit var viewModel: StoreLocatorViewModel

    @Mock private lateinit var locationSource: LocationSource
    @Mock private lateinit var placeSearch: PlaceSearch
    @Mock private lateinit var accountService: AccountService
    @Mock private lateinit var storeRepository: StoreRepository
    @Mock private lateinit var userProfilePref: UserProfile
    private val locale = Locale.FRANCE
    @Before
    fun before() {
        viewModel = StoreLocatorViewModel(locationSource, placeSearch, accountService, storeRepository, userProfilePref, locale)
    }

    @Test
    fun should_observe_last_known_location_when_there_is_one() {
        BDDMockito.given(locationSource.observeCurrentLocation())
                .willReturn(Maybe.just(LatLon(2.23, 45.54)))

        val testObserver = TestObserver<LatLon>()
        viewModel.observeLastKnownLocation().subscribe(testObserver)

        testObserver.assertValue { it == LatLon(2.23, 45.54) }
        testObserver.assertComplete()
    }

    @Test
    fun should_observe_no_location_when_there_is_none() {
        BDDMockito.given(locationSource.observeCurrentLocation())
                .willReturn(Maybe.create { it.onComplete() })

        val testObserver = TestObserver<LatLon>()
        viewModel.observeLastKnownLocation().subscribe(testObserver)

        testObserver.assertNoValues()
        testObserver.assertComplete()
    }


    @Test
    fun should_trigger_place_search_when_location_and_query() {
        val expected = listOf(AutocompletePrediction("placeId1", "fullText1", "primaryText1", "secondaryText1"),
                              AutocompletePrediction("placeId2", "fullText2", "primaryText2", "secondaryText2"))

        given(locationSource.observeCurrentLocation())
                .willReturn((Maybe.just(LatLon(2.23, 45.54))))

        given(placeSearch.autocompleteSingle(Mockito.anyString(), any(LatLonBounds.create(LatLon(2.23, 45.54), 1000))))
                .willReturn(Single.just(expected))

        val testObserver = TestObserver<List<AutocompletePrediction>>()
        viewModel.observeAutoCompletePlaceResult(Schedulers.trampoline()).subscribe(testObserver)

        viewModel.newAutoCompleteQuery("query")

        testObserver.assertValue { it == expected }
        testObserver.assertNotComplete()
    }

    @Test
    fun should_not_trigger_place_search_when_no_query() {
        val expected = listOf(AutocompletePrediction("placeId1", "fullText1", "primaryText1", "secondaryText1"),
                              AutocompletePrediction("placeId2", "fullText2", "primaryText2", "secondaryText2"))

        given(locationSource.observeCurrentLocation())
                .willReturn((Maybe.just(LatLon(2.23, 45.54))))

        given(placeSearch.autocompleteSingle(Mockito.anyString(), any(LatLonBounds.create(LatLon(2.23, 45.54), 1000))))
                .willReturn(Single.just(expected))

        val testObserver = TestObserver<List<AutocompletePrediction>>()
        viewModel.observeAutoCompletePlaceResult(Schedulers.trampoline()).subscribe(testObserver)

        testObserver.assertNoValues()
        testObserver.assertNotComplete()
    }

    @Test
    fun should_trigger_place_search_when_no_location_and_query() {
        val expected = listOf(AutocompletePrediction("placeId1", "fullText1", "primaryText1", "secondaryText1"),
                              AutocompletePrediction("placeId2", "fullText2", "primaryText2", "secondaryText2"))

        given(locationSource.observeCurrentLocation())
                .willReturn(Maybe.create { it.onComplete() })

        given(placeSearch.autocompleteSingle(Mockito.anyString(), any(LatLonBounds.create(LatLon(2.23, 45.54), 1000))))
                .willReturn(Single.just(expected))

        val testObserver = TestObserver<List<AutocompletePrediction>>()
        viewModel.observeAutoCompletePlaceResult(Schedulers.trampoline()).subscribe(testObserver)

        viewModel.newAutoCompleteQuery("query")

        testObserver.assertValue { it == expected }
        testObserver.assertNotComplete()
    }


    @Test
    fun should_save_drive_store() {
        // Given
        given(userProfilePref.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(accountService.updateAccount(any(), any())).willReturn(Completable.complete())

        // When
        viewModel.saveStore(store, DRIVE)
                .test()
                .assertComplete()

        // Then
        verify(userProfilePref, once()).saveDriveStore(any())
    }

    @Test
    fun should_save_loyalty_store() {
        // Given
        given(userProfilePref.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(accountService.updateAccount(any(), any())).willReturn(Completable.complete())

        // When
        viewModel.saveStore(store, LOYALTY)
                .test()
                .assertComplete()

        // Then
        verify(userProfilePref, once()).saveLoyaltyStore(any())
    }

    @Test
    fun should_save_drive_store_locally() {
        // Given
        given(userProfilePref.getAuthProfile()).willReturn(null)

        // When
        viewModel.saveStore(store, DRIVE)
                .test()
                .assertComplete()

        // Then
        verify(userProfilePref, once()).saveDriveStore(any())
        verify(accountService, never()).updateAccount(any(), any())
    }
}

private val storeAddress = Store.Address(null, null, LatLon(1.0, 1.0), null, "", null)
private val store = Store("storeId", "", "", null, storeAddress, null, null, null, null)
