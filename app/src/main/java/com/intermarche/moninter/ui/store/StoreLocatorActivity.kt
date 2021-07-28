package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.location.Geocoder
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.View.OnFocusChangeListener
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.app.ActivityCompat.requestPermissions
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat.checkSelfPermission
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_COLLAPSED
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_HIDDEN
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.PrivateStoreException
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.StoresFromSearchOrFavoritesInteractor
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.createAlertDialog
import com.intermarche.moninter.ui.loadingDialog
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.SearchLayoutManager.OnQueryListener
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.store.StoreCellLayout.Model
import com.intermarche.moninter.ui.store.StoreCellLayout.OnStoreClickListener
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFavoriteClickListener
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFilterClickListener
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.details.StoreDetailActivity
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordDialogFragment
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.monInterApplication
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject
import kotlin.properties.Delegates


class StoreLocatorActivity : BaseActivity(R.layout.store_locator_activity), OnConnectionFailedListener, PrivateStorePasswordDialogFragment.Callbacks {

    companion object {
        const val EXTRA_STORE = "EXTRA_STORE"
        const val EXTRA_STORE_TYPE = "EXTRA_STORE_TYPE"
        private const val DETAIL_REQUEST_CODE = 1001
        private const val LOCAL_ZOOM = 13f
        private const val DEFAULT_ZOOM = 5.2f
        private val DEFAULT_CENTER = LatLon(46.5, 2.0)

        fun createIntent(source: Context, storeType: StoreType = StoreType.DRIVE): Intent {
            return source.intentFor<StoreLocatorActivity>().apply {
                putExtra(EXTRA_STORE_TYPE, storeType.value)
            }
        }
    }

    private val coordinatorView by bindView<View>(R.id.store_locator_coordinator)
    private val searchView by bindView<SearchView>(R.id.store_locator_toolbar_searchview)
    val drawerLayoutFilter by bindView<DrawerLayout>(R.id.store_locator_drawer_layout)
    private var rationaleDialog: AlertDialog? = null

    private lateinit var storeListLayoutManager: StoreListLayoutManager
    private lateinit var searchLayoutManager: SearchLayoutManager
    private lateinit var storeMapManager: StoreMapManager
    private var filterFragment = FilterStoreLocatorFragment.newInstance()

    @Inject lateinit var userProfile: UserProfile
    @Inject lateinit var accountService: AccountService
    @Inject lateinit var networkStoreRepository: StoreRepository
    @Inject lateinit var saveLoyaltyStore: SaveUserLoyaltyStoreInteractor
    @Inject lateinit var saveDriveStore: SaveUserDriveStoreInteractor
    @Inject lateinit var syncAccountInteractor: SyncAccountInteractor
    @Inject lateinit var storesManager: UserStoresManager
    @Inject lateinit var storesOrFavoriteInteractor: StoresFromSearchOrFavoritesInteractor
    @Inject lateinit var productSearchRepository: ProductSearchRepository
    @Inject lateinit var shoppingCart: ShoppingCart


    private val viewModel by unsafeLazy {
        StoreLocatorViewModel(
                locationSource = AndroidLocationSource(this,
                                                       AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(this))),
                placeSearch = GooglePlaceSearch(geocoder = Geocoder(this, Locale.getDefault()), client = monInterApplication.placesClient),
                storeRepository = networkStoreRepository,
                userProfile = userProfile,
                userStoreType = storeType,
                locale = Locale.getDefault(),
                syncAccountInteractor = syncAccountInteractor,
                storesFromOrFavoriteInteractor = storesOrFavoriteInteractor,
                saveUserDriveStoreInteractor = saveDriveStore,
                saveUserLoyaltyStoreInteractor = saveLoyaltyStore,
                storesManager = storesManager,
                usualProductsRepository = productSearchRepository,
                shoppingCart = shoppingCart)
    }

    private val compositeDisposable = CompositeDisposable()
    private var locationPermissionGranted = false
    private var shouldCollapseStoresBottomSheet: Boolean by Delegates.observable(false) { _, _, _ ->

        tagManager.sendStoreSelector()

    }
    private var shouldCenterMap: Boolean = true
    private var minStoreResults = 20

    private val snackbars = arrayListOf<Snackbar>()

    private lateinit var storeType: StoreType

    private val retrySearchOrFavorite = BehaviorSubject.createDefault<Boolean>(true)// True if search, false if favorite

    var storeListHeaderLayout: StoreListHeaderLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(false)
            setDisplayHomeAsUpEnabled(true)
        }
        storeType = StoreType.fromInt(intent.getIntExtra(EXTRA_STORE_TYPE, StoreType.DRIVE.value))!!

        storeListLayoutManager = StoreListLayoutManager(coordinatorView).apply {
            storeListHeaderLayout = this.storeHeaderTop
            onStoreClickListener = object : OnStoreClickListener {
                override fun onStoreChosen(store: Store) {
                    saveStore(store, false)
                }

                override fun onStoreClick(store: Model) {
                    shouldCenterMap = false
                    StoreDetailActivity.startForResult(this@StoreLocatorActivity, store.store, storeType, DETAIL_REQUEST_CODE)
                }
            }
            userIsLoggedIn = false
            favoritesAreDisplayed = false
            onFavoriteClickListener = object : OnFavoriteClickListener {
                override fun onFavoriteClick(loadingButton: LoadingButton, loadFavorite: Boolean) {
                    if (loadFavorite) {
                        retrySearchOrFavorite.onNext(false)
                    } else {
                        retrySearchOrFavorite.onNext(true)
                    }
                }
            }
            onFilterClickListener = object : OnFilterClickListener {
                override fun onFilterClick() {
                    drawerLayoutFilter.openDrawer(GravityCompat.END)
                    tagManager.sendFilterStoreSelector()
                    hideKeyboard(searchView)
                }
            }
        }

        searchLayoutManager = SearchLayoutManager(coordinatorView, searchView = searchView).apply {
            onFocusChangeListener = OnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    if (storeListLayoutManager.isStoreSelected) {
                        storeListLayoutManager.deselectStore()
                        storeMapManager.reset()
                    } else
                        storeListLayoutManager.state = STATE_HIDDEN
                }
            }

            onQueryListener = object : OnQueryListener {
                override fun onQuerySubmit(query: PlaceQuery): Boolean {
                    clearFocus()
                    tagManager.sendStoreSelector()
                    tagManager.tagEvent(context = this@StoreLocatorActivity, appellant = getString(R.string.interaction_store_locator_search), eventLabel = query.fullText)
                    return viewModel.newPlaceQuery(query)
                }

                override fun onTextChange(text: String) = viewModel.newAutoCompleteQuery(text)
            }

        }

        when (checkSelfPermission(this, permission.ACCESS_FINE_LOCATION)) {
            PERMISSION_GRANTED -> {
                searchLayoutManager.clearFocus()
                locationPermissionGranted = true
            }
            PERMISSION_DENIED -> {
                locationPermissionGranted = false
                requestPermissions()
            }
        }

        storeMapManager = StoreMapManager(supportFragmentManager.findFragmentById(R.id.store_locator_map) as TouchableMapFragment).apply {
            onMapReady = { map ->
                map.apply {
                    isMyLocationEnabled = locationPermissionGranted

                    uiSettings.apply {
                        isZoomControlsEnabled = false
                        isMyLocationButtonEnabled = false
                    }
                }
            }
            onTouchMapListener = { _, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    shouldCollapseStoresBottomSheet = false
                    minStoreResults = 0
                    storeListLayoutManager.state = STATE_HIDDEN
                }
            }
        }

        filterFragment.apply {
            onFilterChangedListener = {
                storeListLayoutManager.storeAdapter.nbrStoreFilterSelected = it.size
                viewModel.filterStores(it)
                tagManager.sendStoreSelector()
                storeListLayoutManager.storeHeaderTop.nbrSelectedFilter = it.size
                storeListLayoutManager.storeHeaderBottom.storeHeaderBottom.nbrSelectedFilter = it.size
            }
        }
        supportFragmentManager.beginTransaction().add(R.id.store_locator_filter_navigation_view, filterFragment).commit()

    }

    fun saveStore(store: Store, force: Boolean) {
        val loadingDialog = loadingDialog()
        loadingDialog.show()
        compositeDisposable += viewModel.saveStore(store, storeType, force)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               loadingDialog.dismiss()
                               onSuccess(store)
                           },
                           {
                               loadingDialog.dismiss()
                               manageSaveStoreError(store, it)
                           })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DETAIL_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            setResult(resultCode, data)
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.store_locator_menu, menu)
        menu.findItem(R.id.store_locator_menu_item_my_location).icon.tint(getColorCompat(R.color.accent))
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.store_locator_menu_item_my_location -> {
                searchLayoutManager.clearFocus()
                if (locationPermissionGranted) {
                    //Interaction tag
                    storeListLayoutManager.storeAdapter.data?.map { it.store }?.firstOrNull()?.let {
                        tagManager.tagEvent(context = this, appellant = getString(R.string.interaction_store_locator_geolocate), eventLabel = "${it.id}::${it.distance}")
                    }

                    compositeDisposable += viewModel.observeLastKnownLocation().subscribe({ location ->
                                                                                              if (storeListLayoutManager.isStoreSelected) {
                                                                                                  storeListLayoutManager.deselectStore()
                                                                                                  storeMapManager.reset()
                                                                                              }
                                                                                              shouldCollapseStoresBottomSheet = true
                                                                                              minStoreResults = 10
                                                                                              storeMapManager.centerMap(location, LOCAL_ZOOM)
                                                                                          }, {
                                                                                              Timber.e(it)
                                                                                              CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeLastKnownLocation()")
                                                                                          })
                } else {
                    requestPermissions()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()

        compositeDisposable += storeMapManager.map.toMaybe()
                .filter { shouldCenterMap }
                .flatMap {
                    viewModel.observeLastKnownLocation()
                            .map { it to LOCAL_ZOOM }
                            .defaultIfEmpty(DEFAULT_CENTER to DEFAULT_ZOOM)
                }
                .subscribe({ (latLon, zoom) ->
                               shouldCollapseStoresBottomSheet = !storeListLayoutManager.isStoreSelected
                               storeMapManager.centerMap(latLon, zoom)
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.storeMapManager.map()")
                           })


        compositeDisposable += Observables.combineLatest(storeMapManager.map.toObservable()
                                                                 .flatMap { storeMapManager.observeMapChange() }, retrySearchOrFavorite)
                .doOnNext { (_, isStoreSearch) ->
                    if (isStoreSearch) storeListLayoutManager.isLoading = true
                    else {
                        storeListLayoutManager.favoritesStoresIsLoading = true
                    }
                }
                .switchMap { (mapUpdate, isStoreSearch) ->

                    val (cameraPosition, latLonBounds) = mapUpdate
                    viewModel.requestStoresNearby(isStoreSearch, cameraPosition.target.toLatLon(), latLonBounds, minStoreResults)
                            .onErrorResumeNext(Observable.empty())
                            .defaultIfEmpty(StoreServiceFilter.Result(listOf(), 0) to isStoreSearch)
                            .subscribeOn(ItmSchedulers.io())
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ (result, isStoreSearch) ->
                               if (result.filteredStores.isNotEmpty()) snackbars.forEach { it.dismiss() }

                               storeListLayoutManager.bind(result.filteredStores)
                               storeMapManager.setMarkers(result.filteredStores)
                               filterFragment.setActivatedFilters(result.activatedFilters, result.filteredStores.size)
                               storeListLayoutManager.isLoading = false
                               if (shouldCollapseStoresBottomSheet) {
                                   shouldCollapseStoresBottomSheet = false
                                   storeListLayoutManager.state = STATE_COLLAPSED
                               }
                               storeListLayoutManager.favoritesStoresIsLoading = false
                               storeListLayoutManager.favoritesAreDisplayed = !isStoreSearch
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.Observables.combineLatest()")
                           })


        compositeDisposable += viewModel.observePlaceSearchResult()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               it.value?.let {
                                   shouldCollapseStoresBottomSheet = true
                                   searchLayoutManager.setQuery(it.getAddressLine(0))
                                   searchLayoutManager.clearFocus()
                                   storeMapManager.centerMap(latLon = LatLon(latitude = it.latitude, it.longitude), LOCAL_ZOOM)
                               } ?: kotlin.run {
                                   displaySnackbar(R.string.error_unexpected, R.string.search_snackbar_cta_ok, Snackbar.LENGTH_INDEFINITE) { snackbar -> snackbar.dismiss() }
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observePlaceSearchResult()")

                           })

        compositeDisposable += viewModel.observeAutoCompletePlaceResult()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               searchLayoutManager.setPredictions(it)
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeAutoCompletePlaceResult()")
                           })

        compositeDisposable += viewModel.errorsRelay.subscribe({ error ->
                                                                       Timber.e(error, "error happened during communication with server ")
                                                                       val message = error.toCommonErrorString(resources)
                                                                       displaySnackbar(message, R.string.search_snackbar_cta_ok, Snackbar.LENGTH_INDEFINITE) { snackbar -> snackbar.dismiss() }
                                                                   }, {
                                                                       Timber.e(it)
                                                                       CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeErrors()")
                                                                   })

        compositeDisposable += storeMapManager.observeStoreSelection().subscribe({
                                                                                     searchLayoutManager.clearFocus()
                                                                                     storeListLayoutManager.selectStore(it)
                                                                                 }, {
                                                                                     Timber.e(it)
                                                                                     CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreSelection()")
                                                                                 })

        compositeDisposable += storeMapManager.observeStoreClicked().subscribe({
                                                                                   shouldCenterMap = false
                                                                                   goTo(StoreDetailActivity.createIntent(this@StoreLocatorActivity, it.store, storeType))
                                                                               }, {
                                                                                   Timber.e(it)
                                                                                   CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreClicked()")
                                                                               })

        compositeDisposable += viewModel.requestAccountSync()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               storeListLayoutManager.userIsLoggedIn = true
                           },
                           {
                               storeListLayoutManager.userIsLoggedIn = false
                               Timber.e(it, "Failed to sync account")
                           })
    }

    override fun onPause() {
        super.onPause()
        compositeDisposable.clear()
        storeMapManager.clearMap()
    }

    override fun onDestroy() {
        super.onDestroy()
        rationaleDialog?.dismiss()
    }

    override fun onBackPressed() {
        if (storeListLayoutManager.isStoreSelected) {
            storeListLayoutManager.deselectStore()
            storeMapManager.reset()
        }

        when {
            drawerLayoutFilter.isDrawerOpen(GravityCompat.END) -> drawerLayoutFilter.closeDrawer(GravityCompat.END)
            storeListLayoutManager.state == STATE_COLLAPSED -> {
                super.onBackPressed()
            }
            else -> storeListLayoutManager.state = STATE_COLLAPSED
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PERMISSION_GRANTED) {
            storeMapManager.enableMyLocation(true)
            locationPermissionGranted = true
        } else {
            locationPermissionGranted = false
            searchLayoutManager.requestFocus()
        }
    }

    private fun requestPermissions() {
        if (shouldShowRequestPermissionRationale(this, permission.ACCESS_FINE_LOCATION)) {
            rationaleDialog = (rationaleDialog ?: createRationaleDialog()).apply { show() }
        } else {
            requestPermissions(this, arrayOf(permission.ACCESS_FINE_LOCATION), 1)
        }
    }

    private fun createRationaleDialog(): AlertDialog {
        return createAlertDialog {
            setMessage(R.string.store_locator_permission_rationale_msg)
            setPositiveButton(R.string.ok) { _, _ -> requestPermissions(this@StoreLocatorActivity, arrayOf(permission.ACCESS_FINE_LOCATION), 1) }
            setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                searchLayoutManager.requestFocus()
            }
            setCancelable(false)
        }
    }

    private fun manageSaveStoreError(store: Store, throwable: Throwable) {
        when (throwable) {
            is SaveStoreITMCartNotEmptyException -> {
                showAlertDialog {
                    setTitle(getString(string.change_store_dialog_title))
                    setMessage(getString(string.change_store_dialog_mesage))
                    setNegativeButton(getString(string.change_store_dialog_stay)) { _, i ->
                    }
                    setPositiveButton(getString(string.change_store_dialog_change)) { _, _ ->
                        saveStore(store, true)
                    }
                }
            }
            is PrivateStoreException -> PrivateStorePasswordDialogFragment.newInstance(store).show(supportFragmentManager, "TAG_REQUEST_PASSWORD")

            else -> {
                Timber.e("Store failed to update: $throwable")
                showAlertDialog {
                    setTitle(getString(R.string.error_ws))
                    setMessage(throwable.toCommonErrorString(resources = resources, isWriteOperation = true))
                    setPositiveButton(getString(R.string.ok)) { dialogInterface, _ -> dialogInterface.dismiss() }
                }
            }
        }
    }


    fun onSuccess(store: Store) {
        Timber.i("Store updated")
        reloadDataLayer()
        setResult(Activity.RESULT_OK, Intent().apply { putExtra(StoreLocatorActivity.EXTRA_STORE, store) })
        finish()
    }


    override fun onStoreSaved(store: Store) = onSuccess(store)

    override fun onConnectionFailed(connectionResult: ConnectionResult) {

    }
}
