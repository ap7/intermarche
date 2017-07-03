package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Bundle
import android.support.design.widget.BottomSheetBehavior.STATE_COLLAPSED
import android.support.design.widget.BottomSheetBehavior.STATE_HIDDEN
import android.support.v4.app.ActivityCompat.requestPermissions
import android.support.v4.app.ActivityCompat.shouldShowRequestPermissionRationale
import android.support.v4.content.ContextCompat.checkSelfPermission
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.support.v7.widget.Toolbar
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.View.OnFocusChangeListener
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.places.Places
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.MockStoreRepository
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.startActivity
import com.intermarche.moninter.utils.tint
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import kotlin.LazyThreadSafetyMode.NONE


class StoreLocatorActivity : BaseActivity(R.layout.store_locator_activity), OnConnectionFailedListener {

    companion object {
        fun start(source: Context) {
            source.startActivity<StoreLocatorActivity>()
        }
    }

    private val rootView by bindView<View>(R.id.store_locator_rootview)

    private var rationaleDialog: AlertDialog? = null

    private lateinit var storeListLayoutManager: StoreListLayoutManager
    private lateinit var searchLayoutManager: SearchLayoutManager

    private val storeLocatorMapManager = MapManager()
    private val mapFragment by lazy(NONE) { supportFragmentManager.findFragmentById(R.id.store_locator_map) as TouchableMapFragment }
    private val mapObservable by lazy(NONE) {
        mapFragment.mapAsObservable
                .doOnSuccess { map ->
                    storeLocatorMapManager.run {
                        setGoogleMap(map)
                        enableMyLocation(locationPermissionGranted)
                    }
                }
                .cache()
    }

    private val viewModel by lazy(NONE) {
        StoreLocatorViewModel(
                locationSource = AndroidLocationSource(this,
                                                       AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(this))),
                placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                                GoogleApiClient.Builder(this)
                                                        .addApi(Places.GEO_DATA_API)
                                                        .enableAutoManage(this, this)
                                                        .build()),
                storeRepository = MockStoreRepository(HttpApiFactory(BuildConfig.PRODUCT_API_BASE_URL)
                                                              .createHttpAPi())
        )
    }


    private val compositeDisposable = CompositeDisposable()
    private var locationPermissionGranted = false
    private var shouldCollapseStoresBottomSheet = false
    private var minStoreResults = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.store_locator_toolbar) as Toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        storeListLayoutManager = StoreListLayoutManager(rootView)
        searchLayoutManager = SearchLayoutManager(rootView).apply {
            onFocusChangeListener = OnFocusChangeListener { _, hasFocus -> if (hasFocus) storeListLayoutManager.state = STATE_HIDDEN }

            onQueryTextListener = object : OnQueryTextListener {
                override fun onQueryTextSubmit(text: String) = onQueryTextChange(text)

                override fun onQueryTextChange(text: String): Boolean {
                    viewModel.newAutoCompleteQuery(text)
                    return true
                }
            }
        }

        mapFragment.setOnTouchListener { _, motionEvent ->
            if (motionEvent.action == MotionEvent.ACTION_DOWN) {
                shouldCollapseStoresBottomSheet = false
                minStoreResults = 0
                storeListLayoutManager.state = STATE_HIDDEN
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
                    compositeDisposable += viewModel.observeLastKnownLocation().subscribe { location ->
                        shouldCollapseStoresBottomSheet = true
                        minStoreResults = 10
                        storeLocatorMapManager.centerMap(location)
                    }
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

        compositeDisposable += mapObservable.toMaybe()
                .flatMap { viewModel.observeLastKnownLocation() }
                .subscribe { storeLocatorMapManager.centerMap(it) }

        compositeDisposable += mapObservable.toObservable()
                .flatMap { storeLocatorMapManager.observeMapChange() }
                .doOnNext { storeListLayoutManager.isLoading = true }
                .switchMap { (cameraPosition, latLonBounds) ->
                    viewModel.requestStoresNearby(cameraPosition.target.toLatLon(), latLonBounds, minStoreResults)
                            .toObservable()
                            .onErrorResumeNext(Observable.empty())
                            .subscribeOn(ItmSchedulers.io())
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { stores ->
                    if (shouldCollapseStoresBottomSheet) {
                        shouldCollapseStoresBottomSheet = false
                        storeListLayoutManager.state = STATE_COLLAPSED
                    }
                    storeListLayoutManager.bind(stores)
                    storeLocatorMapManager.setMarkers(stores)
                }

        compositeDisposable += viewModel.observeAutoCompletePlaceResult()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(searchLayoutManager::setPredictions)

        compositeDisposable += viewModel.observeErrors().subscribe { error ->
            Log.e(StoreLocatorActivity::class.java.canonicalName, "error happened during communication with server ", error)
        }
    }

    override fun onPause() {
        super.onPause()
        compositeDisposable.clear()
    }

    override fun onDestroy() {
        super.onDestroy()
        rationaleDialog?.dismiss()
    }

    override fun onBackPressed() {
        when (storeListLayoutManager.state) {
            STATE_COLLAPSED -> super.onBackPressed()
            else -> storeListLayoutManager.state = STATE_COLLAPSED
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PERMISSION_GRANTED) {
            storeLocatorMapManager.enableMyLocation(true)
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
        return AlertDialog.Builder(this)
                .setMessage(R.string.store_locator_permission_rationale_msg)
                .setPositiveButton(android.R.string.ok) { _, _ -> requestPermissions(this, arrayOf(permission.ACCESS_FINE_LOCATION), 1) }
                .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .setCancelable(false)
                .create()
    }

    override fun onConnectionFailed(connectionResult: ConnectionResult) {
        /** TODO
         * An unresolvable error has occurred and a connection to Google APIs could not be established.
         * Display an error message, or handle the failure silently
         **/
    }
}


val SupportMapFragment.mapAsObservable: Single<GoogleMap>
    get() = Single.create<GoogleMap> { emitter ->
        try {
            getMapAsync { emitter.onSuccess(it) }
        } catch (e: Exception) {
            emitter.onError(e)
        }
    }
