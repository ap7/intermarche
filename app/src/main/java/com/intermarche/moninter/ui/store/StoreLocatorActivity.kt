package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.database.MatrixCursor
import android.os.Bundle
import android.provider.BaseColumns
import android.support.design.widget.BottomSheetBehavior
import android.support.design.widget.BottomSheetBehavior.BottomSheetCallback
import android.support.design.widget.BottomSheetBehavior.STATE_COLLAPSED
import android.support.design.widget.BottomSheetBehavior.STATE_EXPANDED
import android.support.design.widget.BottomSheetBehavior.STATE_HIDDEN
import android.support.v4.app.ActivityCompat.requestPermissions
import android.support.v4.app.ActivityCompat.shouldShowRequestPermissionRationale
import android.support.v4.content.ContextCompat.checkSelfPermission
import android.support.v4.widget.CursorAdapter
import android.support.v4.widget.SimpleCursorAdapter
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.support.v7.widget.Toolbar
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.view.WindowManager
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
import com.intermarche.moninter.utils.inputMethodManager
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
    private val toolbar by bindView <Toolbar>(R.id.store_locator_toolbar)
    private val mapFragment by lazy(NONE) { supportFragmentManager.findFragmentById(R.id.store_locator_map) as TouchableMapFragment }
    private val searchView by bindView<SearchView>(R.id.store_locator_toolbar_searchview)
    private val storeAdapter by lazy(NONE) { StoreListAdapter(this) }
    private val bottomSheetRecyclerView by bindView<RecyclerView>(R.id.store_locator_recyclerview)
    private val bottomSheetBehavior by lazy(NONE) { BottomSheetBehavior.from(bottomSheetRecyclerView) }
    private val storeHeaderBottom by bindView<StoreLocatorBottomStatusLayout>(R.id.store_locator_header_bottom)
    private val storeHeaderTop by bindView<StoreListHeaderLayout>(R.id.store_locator_header_top)

    private var rationaleDialog: AlertDialog? = null

    private val storeLocatorMapManager = StoreLocatorMapManager()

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

    private val suggestionsAdapter: SimpleCursorAdapter by lazy(NONE) {
        val from = arrayOf("text")
        val to = intArrayOf(android.R.id.text1)
        SimpleCursorAdapter(this, android.R.layout.simple_spinner_dropdown_item, null, from, to, CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER)
    }

    private val compositeDisposable = CompositeDisposable()
    private var locationPermissionGranted = false
    private var shouldCollapseStoresBottomSheet: Boolean = false
    private var minStoreResults = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        rootView.viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                rootView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                bottomSheetBehavior.apply {
                    peekHeight = rootView.height - rootView.width * 9 / 16
                    state = BottomSheetBehavior.STATE_HIDDEN
                    skipCollapsed = true
                    isHideable = true
                    setBottomSheetCallback(object : BottomSheetCallback() {
                        private var lastState: Int = Integer.MIN_VALUE
                        private var lastSlideOffset: Float = Float.MIN_VALUE

                        override fun onStateChanged(bottomSheet: View, newState: Int) {
                            when (newState) {
                                STATE_COLLAPSED -> {
                                }
                                STATE_HIDDEN -> {
                                }
                            }
                            lastState = newState
                        }

                        override fun onSlide(bottomSheet: View, slideOffset: Float) {
                            when {
                                slideOffset >= 1f -> if (bottomSheet.top == toolbar.top) storeHeaderTop.visibility = View.VISIBLE
                                slideOffset <= -1f -> storeHeaderBottom.show(200)
                                else -> {
                                    bottomSheetRecyclerView.apply {
                                        if (scrollState != RecyclerView.SCROLL_STATE_IDLE) {
                                            stopScroll()
                                            scrollToPosition(0)
                                        }
                                    }
                                    storeHeaderBottom.hide(50)
                                    storeHeaderTop.visibility = View.GONE
                                }
                            }
                            lastSlideOffset = slideOffset
                        }
                    })
                }
            }
        })
        bottomSheetRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@StoreLocatorActivity, LinearLayoutManager.VERTICAL, false)
            adapter = storeAdapter
        }

        storeHeaderBottom.setOnClickListener {
            if (!storeHeaderBottom.isLoading) bottomSheetBehavior.state = STATE_EXPANDED
        }

        mapFragment.setOnTouchListener { _, motionEvent ->
            if (motionEvent.action == MotionEvent.ACTION_DOWN) {
                shouldCollapseStoresBottomSheet = false
                minStoreResults = 0
                bottomSheetBehavior.state = STATE_HIDDEN
            }
        }

        searchView.setOnSuggestionListener(object : SearchView.OnSuggestionListener {

            override fun onSuggestionClick(position: Int): Boolean {
                val cursor = searchView.suggestionsAdapter.cursor.apply { moveToPosition(position) }
                searchView.setQuery(cursor.getString(cursor.getColumnIndex("text")), false)
                return true
            }

            override fun onSuggestionSelect(position: Int): Boolean {
                return true
            }
        })

        searchView.setOnQueryTextFocusChangeListener { v, hasFocus ->
            if (hasFocus) bottomSheetBehavior.state = STATE_HIDDEN
        }
        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String) = onQueryTextChange(text)

            override fun onQueryTextChange(text: String): Boolean {
                viewModel.newAutoCompleteQuery(text)
                return true
            }
        })

        when (checkSelfPermission(this, permission.ACCESS_FINE_LOCATION)) {
            PERMISSION_GRANTED -> {
                searchView.clearFocus()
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
        searchView.suggestionsAdapter = suggestionsAdapter
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.store_locator_menu_item_my_location -> {
                currentFocus?.windowToken?.let { inputMethodManager.hideSoftInputFromWindow(it, 0) }
                searchView.clearFocus()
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
                .doOnNext {
                    storeHeaderBottom.isLoading = true
                    bottomSheetBehavior.state = STATE_HIDDEN
                }
                .switchMap { (cameraPosition, latLonBounds) ->
                    viewModel.requestStoresNearby(cameraPosition.target.toLatLon(), latLonBounds, minStoreResults)
                            .toObservable()
                            .onErrorResumeNext(Observable.empty())
                            .subscribeOn(ItmSchedulers.io())
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { stores ->
                    storeHeaderBottom.apply {
                        bind(stores.size)
                        isLoading = false
                    }
                    if (shouldCollapseStoresBottomSheet) {
                        shouldCollapseStoresBottomSheet = false
                        bottomSheetBehavior.state = STATE_COLLAPSED
                    }
                    storeHeaderTop.bind(stores.size)
                    storeAdapter.data = stores
                    storeLocatorMapManager.setMarkers(stores)
                }

        compositeDisposable += viewModel.observeAutoCompletePlaceResult()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { predictions ->
                    val cursor = MatrixCursor(arrayOf(BaseColumns._ID, "text")).apply {
                        predictions.forEachIndexed { index, prediction -> addRow(arrayOf(index, prediction.fullText)) }
                    }
                    suggestionsAdapter.changeCursor(cursor)
                }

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
        when (bottomSheetBehavior.state) {
            STATE_COLLAPSED -> super.onBackPressed()
            else -> bottomSheetBehavior.state = STATE_COLLAPSED
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PERMISSION_GRANTED) {
            storeLocatorMapManager.enableMyLocation(true)
            locationPermissionGranted = true
        } else {
            locationPermissionGranted = false
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
            searchView.apply { requestFocus() }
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
