package com.intermarche.moninter.ui.store

import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.StoresFromSearchOrFavoritesInteractor
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.LOYALTY
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE24
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.FUEL
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mockito
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class StoreLocatorViewModelTest {


    private var locationSource: LocationSource = mock()
    private var placeSearch: PlaceSearch = mock()
    private var storeRepository: StoreRepository = mock()
    private var userProfilePref: UserProfile = mock()
    private var saveUserDrive: SaveUserDriveStoreInteractor = mock()
    private var saveUserLoyalty: SaveUserLoyaltyStoreInteractor = mock()
    private var syncAccountInteractor: SyncAccountInteractor = mock()
    private val storesFromOrFavoriteInteractor: StoresFromSearchOrFavoritesInteractor = mock()
    private val storesManager: UserStoresManager = mock()
    private val locale = Locale.FRANCE
    private val shoppingCart: ShoppingCart = mock()
    private val usualProductsRepository: ProductSearchRepository = mock()

    private fun viewModel(storeType: StoreType) = StoreLocatorViewModel(
            locationSource = locationSource,
            placeSearch = placeSearch,
            storeRepository = storeRepository,
            locale = locale,
            userProfile = userProfilePref,
            saveUserDriveStoreInteractor = saveUserDrive,
            saveUserLoyaltyStoreInteractor = saveUserLoyalty,
            storesFromOrFavoriteInteractor = storesFromOrFavoriteInteractor,
            syncAccountInteractor = syncAccountInteractor,
            storesManager = storesManager,
            userStoreType = storeType,
            usualProductsRepository = usualProductsRepository,
            shoppingCart = shoppingCart
    )

    @Before
    fun before() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_observe_last_known_location_when_there_is_one() {
        val viewModel = viewModel(StoreType.DRIVE)
        BDDMockito.given(locationSource.observeCurrentLocation())
                .willReturn(Maybe.just(LatLon(2.23, 45.54)))

        val testObserver = TestObserver<LatLon>()
        viewModel.observeLastKnownLocation().subscribe(testObserver)

        testObserver.assertValue { it == LatLon(2.23, 45.54) }
        testObserver.assertComplete()
    }

    @Test
    fun should_observe_no_location_when_there_is_none() {
        val viewModel = viewModel(StoreType.DRIVE)
        BDDMockito.given(locationSource.observeCurrentLocation())
                .willReturn(Maybe.create { it.onComplete() })

        val testObserver = TestObserver<LatLon>()
        viewModel.observeLastKnownLocation().subscribe(testObserver)

        testObserver.assertNoValues()
        testObserver.assertComplete()
    }


    @Test
    fun should_trigger_place_search_when_location_and_query() {
        val viewModel = viewModel(StoreType.DRIVE)
        val expected = listOf(AutocompletePrediction("placeId1", "fullText1", "primaryText1", "secondaryText1"),
                              AutocompletePrediction("placeId2", "fullText2", "primaryText2", "secondaryText2"))

        given(locationSource.observeCurrentLocation())
                .willReturn((Maybe.just(LatLon(2.23, 45.54))))

        given(placeSearch.autocompleteSingle(Mockito.anyString(), any(LatLonBounds.create(LatLon(2.23, 45.54), 1000)), any(), any()))
                .willReturn(Observable.just(expected))

        val testObserver = TestObserver<List<AutocompletePrediction>>()
        viewModel.observeAutoCompletePlaceResult().subscribe(testObserver)

        viewModel.newAutoCompleteQuery("query")

        testObserver.assertValue { it == expected }
        testObserver.assertNotComplete()
    }

    @Test
    fun should_not_trigger_place_search_when_no_query() {
        val viewModel = viewModel(StoreType.DRIVE)
        val expected = listOf(AutocompletePrediction("placeId1", "fullText1", "primaryText1", "secondaryText1"),
                              AutocompletePrediction("placeId2", "fullText2", "primaryText2", "secondaryText2"))

        given(locationSource.observeCurrentLocation())
                .willReturn((Maybe.just(LatLon(2.23, 45.54))))

        given(placeSearch.autocompleteSingle(Mockito.anyString(), any(LatLonBounds.create(LatLon(2.23, 45.54), 1000)), any(), any()))
                .willReturn(Observable.just(expected))

        val testObserver = TestObserver<List<AutocompletePrediction>>()
        viewModel.observeAutoCompletePlaceResult().subscribe(testObserver)

        testObserver.assertNoValues()
        testObserver.assertNotComplete()
    }

    @Test
    fun should_trigger_place_search_when_no_location_and_query() {
        val viewModel = viewModel(StoreType.DRIVE)
        val expected = listOf(AutocompletePrediction("placeId1", "fullText1", "primaryText1", "secondaryText1"),
                              AutocompletePrediction("placeId2", "fullText2", "primaryText2", "secondaryText2"))

        given(locationSource.observeCurrentLocation())
                .willReturn(Maybe.create { it.onComplete() })

        given(placeSearch.autocompleteSingle(Mockito.anyString(), any(LatLonBounds.create(LatLon(2.23, 45.54), 1000)), any(), any()))
                .willReturn(Observable.just(expected))

        val testObserver = TestObserver<List<AutocompletePrediction>>()
        viewModel.observeAutoCompletePlaceResult().subscribe(testObserver)

        viewModel.newAutoCompleteQuery("query")

        testObserver.assertValue { it == expected }
        testObserver.assertNotComplete()
    }


    @Test
    fun should_save_drive_store() {
        // Given
        val viewModel = viewModel(StoreType.DRIVE)
        given(userProfilePref.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(saveUserDrive.execute(eq(store), any())).willReturn(Completable.complete())
        given(shoppingCart.getItems(ITM)).willAnswer { emptyList<ShoppingCart.Item>() }

        // When
        viewModel.saveStore(store, DRIVE)
                .test()
                .assertComplete()

        // Then
        verify(saveUserDrive, once()).execute(eq(store), any())
    }

    @Test
    fun should_search_place_by_geocode_id_when_new_place_query_with_id() {
        // Given
        val viewModel = viewModel(StoreType.DRIVE)
        val observable = viewModel.observePlaceSearchResult().test()
        val placeQuery = PlaceQuery("id", "fullText")
        val address = PlaceSearch.Address("Address", LatLon(1.0, 2.0))

        given(placeSearch.getPlaceByIdSingle(eq("id"))).willReturn(Single.just(address))

        // When
        viewModel.newPlaceQuery(placeQuery)

        // Then
        observable.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it == address }

    }

    @Test
    fun should_geocode_search_fail_silently_and_publish_error_when_error_occurs() {
        // Given
        val viewModel = viewModel(StoreType.DRIVE)
        val observable = viewModel.observePlaceSearchResult().test()
        val errors = viewModel.observeErrors().test()
        val placeQuery = PlaceQuery("id", "fullText")

        given(placeSearch.getPlaceByIdSingle(eq("id"))).willReturn(Single.error(RuntimeException("For tests")))

        // When
        viewModel.newPlaceQuery(placeQuery)

        // Then
        observable.assertValueCount(0)
        errors.assertValueCount(1)
                .assertValueAt(0) { it is RuntimeException }
    }

    @Test
    fun should_search_place_by_geocode_text_when_new_place_query_without_id() {
        // Given
        val viewModel = viewModel(StoreType.DRIVE)
        val placeQuery = PlaceQuery(null, "searchText")
        val address = PlaceSearch.Address("Address", LatLon(1.0, 2.0))
        given(placeSearch.geocodeSingle(eq("searchText"), any())).willReturn(Maybe.fromSingle(Single.just(address)))

        val observable = viewModel.observePlaceSearchResult().test()

        // When
        viewModel.newPlaceQuery(placeQuery)

        // Then
        observable.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it == address }

    }

    @Test
    fun should_filter_stores_when_accepting_a_filter() {
        // Given
        val viewModel = viewModel(StoreType.DRIVE)
        val center = LatLon(0.0, 0.0)
        val bounds = LatLonBounds(center, center)
        val minResults = 10

        given(storesFromOrFavoriteInteractor.execute(any(), any())).willReturn(Single.just(listOf(
                storeDrive24Fuel, storeDrive24, storeFuel
        )))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        given(placeSearch.getZipCodeAndCityFromLatlon(any())).willReturn(Single.just("" to ""))
        given(storeRepository.getStoresIdDelivered(any(), any())).willReturn(Single.just(emptyList()))

        val observable = viewModel.requestStoresNearby(true, center, bounds, minResults).test()

        // When
        viewModel.filterStores(listOf(DRIVE24, FUEL))

        // Then
        observable
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(1) { (result, _) -> result.filteredStores.size == 1 && result.filteredStores[0].store == storeDrive24Fuel }

    }

    @Test
    fun should_get_delivered_pdv_from_latlgn_when_requestStoresNearby() {
        //Given
        val viewModel = viewModel(StoreType.DRIVE)
        val center = LatLon(0.0, 0.0)
        val bounds = LatLonBounds(center, center)
        val minResults = 10
        val storeDelivery1 = storeDelivery.copy(id = "storeDelivery1",
                                                tradeNameLabel = "storeDelivery1",
                                                modelLabel = "storeDelivery1")
        val storeDelivery2 = storeDelivery.copy(id = "storeDelivery2",
                                                tradeNameLabel = "storeDelivery2",
                                                modelLabel = "storeDelivery2")

        given(storesFromOrFavoriteInteractor.execute(any(), any())).willReturn(Single.just(listOf(
                storeDelivery1, storeDrive24, storeDelivery2
        )))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        given(placeSearch.getZipCodeAndCityFromLatlon(any())).willReturn(Single.just("" to ""))
        given(storeRepository.getStoresIdDelivered(any(), any())).willReturn(Single.just(listOf(storeDelivery1.id)))

        //When
        val test = viewModel.requestStoresNearby(true, center, bounds, minResults).test()

        //Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { (result, _) ->
                    result.filteredStores[0].store.id == storeDelivery1.id && result.filteredStores[0].canBeDelivered
                }
                .assertValueAt(0) { (result, _) ->
                    result.filteredStores[2].store.id == storeDelivery2.id && !result.filteredStores[2].canBeDelivered
                }

    }

    @Test
    fun should_save_store_to_drive_store_when_store_is_DRIVE() {
        // Given
        val viewModel = viewModel(StoreType.DRIVE)
        val store = storeDrive24
        val type = StoreType.DRIVE
        given(saveUserDrive.execute(eq(store), any())).willReturn(Completable.complete())
        given(shoppingCart.getItems(ITM)).willAnswer { emptyList<ShoppingCart.Item>() }

        // When
        viewModel.saveStore(store, type).test()

        // Then
        verify(saveUserDrive).execute(eq(store), any())

    }

    @Test
    fun should_save_store_to_loyalty_store_when_store_is_LOYALTY() {
        // Given
        val viewModel = viewModel(StoreType.LOYALTY)
        val store = storeDrive24
        val type = StoreType.LOYALTY
        given(saveUserLoyalty.execute(eq(store))).willReturn(Completable.complete())

        // When
        viewModel.saveStore(store, type).test()

        // Then
        verify(saveUserLoyalty).execute(eq(store))

    }

    @Test
    fun should_save_loyalty_store() {
        // Given
        val viewModel = viewModel(StoreType.LOYALTY)
        given(userProfilePref.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(saveUserLoyalty.execute(eq(store))).willReturn(Completable.complete())

        // When
        viewModel.saveStore(store, LOYALTY)
                .test()
                .assertComplete()

        // Then
        verify(saveUserLoyalty, once()).execute(eq(store))
    }

    @Test
    fun should_trigger_sync_when_requestSync() {
        // Given
        val viewModel = viewModel(StoreType.DRIVE)
        given(syncAccountInteractor.doSync()).willReturn(Completable.complete())

        // When
        viewModel.requestAccountSync().test()

        // Then
        verify(syncAccountInteractor).doSync()

    }

    @Test
    fun should_notify_user_when_he_change_store_and_itm_cart_not_empty() {
        val viewModel = viewModel(DRIVE)
        given(shoppingCart.getItems(ITM)).willAnswer { listOf(mock<ShoppingCart.Item>()) }
        viewModel.saveStore(store, storeType = DRIVE)
                .test()
                .assertError(SaveStoreITMCartNotEmptyException::class.java)
    }
}

private val mockAddress = Store.Address("address", "additional", LatLon(0.0, 0.0), "postCode", "townLabel")

private val storeDrive24Fuel = Store(
        id = "storeDrive24Fuel",
        tradeNameLabel = "storeDrive24Fuel",
        modelLabel = "storeDrive24Fuel",
        contact = null,
        address = mockAddress,
        services = listOf(
                Store.Service("ess24", "fuel")
        ),
        eCommerceServices = listOf(
                ECommerceService(accessMode = Store.AccessMode.DRIVE24)
        ),
        openingDays = emptyList(),
        distance = 1,
        exceptionalDates = null
)

private val storeDrive24 = Store(
        id = "storeDrive24",
        tradeNameLabel = "storeDrive24",
        modelLabel = "storeDrive24",
        contact = null,
        address = mockAddress,
        services = emptyList(),
        eCommerceServices = listOf(
                ECommerceService(accessMode = Store.AccessMode.DRIVE24)
        ),
        openingDays = emptyList(),
        distance = 1,
        exceptionalDates = null
)

private val storeDelivery = Store(
        id = "storeDelivery",
        tradeNameLabel = "storeDelivery",
        modelLabel = "storeDelivery",
        contact = null,
        address = mockAddress,
        services = emptyList(),
        eCommerceServices = listOf(
                ECommerceService(accessMode = Store.AccessMode.SHIPPING)
        ),
        openingDays = emptyList(),
        distance = 1,
        exceptionalDates = null
)

private val storeFuel = Store(
        id = "storeFuel",
        tradeNameLabel = "storeFuel",
        modelLabel = "storeFuel",
        contact = null,
        address = mockAddress,
        services = listOf(
                Store.Service("ess24", "fuel")
        ),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        distance = 1,
        exceptionalDates = null
)


private val storeAddress = Store.Address("", "", LatLon(1.0, 1.0), "", "", "")
private val store = Store("storeId", "", "", null, storeAddress, emptyList(), emptyList(), emptyList(), null, distance = 1)
