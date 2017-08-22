package com.intermarche.moninter.ui.store

import com.google.gson.Gson
import com.intermarche.moninter.data.PreferencesStorage
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import com.intermarche.moninter.data.store.StoreRepository
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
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
import org.mockito.junit.MockitoJUnitRunner
import java.util.Locale

@RunWith(MockitoJUnitRunner.Silent::class)
class StoreLocatorViewModelTest {

    private lateinit var viewModel: StoreLocatorViewModel

    @Mock lateinit var locationSource: LocationSource
    @Mock lateinit var placeSearch: PlaceSearch
    @Mock lateinit var storeRepository: StoreRepository
    @Mock lateinit var prefsStorage: PreferencesStorage
    private val locale = Locale.FRANCE
    @Before
    fun before() {
        viewModel = StoreLocatorViewModel(locationSource, placeSearch, storeRepository, UserPreferences(prefsStorage, Gson()), locale)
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
}
