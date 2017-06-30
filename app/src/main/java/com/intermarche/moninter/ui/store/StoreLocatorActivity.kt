package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.database.Cursor
import android.database.MatrixCursor
import android.os.Bundle
import android.provider.BaseColumns
import android.support.v4.app.ActivityCompat.requestPermissions
import android.support.v4.app.ActivityCompat.shouldShowRequestPermissionRationale
import android.support.v4.content.ContextCompat.checkSelfPermission
import android.support.v4.widget.CursorAdapter
import android.support.v4.widget.SimpleCursorAdapter
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.support.v7.widget.Toolbar
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.places.Places
import com.google.android.gms.maps.SupportMapFragment
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.LatLon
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
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import kotlin.LazyThreadSafetyMode.NONE


class StoreLocatorActivity : BaseActivity(R.layout.store_locator_activity), OnConnectionFailedListener {

    companion object {
        fun start(source: Context) {
            source.startActivity<StoreLocatorActivity>()
        }
    }

    private val mapFragment by lazy(NONE) { supportFragmentManager.findFragmentById(R.id.store_locator_map) as SupportMapFragment }
    private val searchView by bindView<SearchView>(R.id.store_locator_toolbar_searchview)
    private var rationaleDialog: AlertDialog? = null

    private val storeLocatorMapManager = StoreLocatorMapManager()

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.store_locator_toolbar) as Toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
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
        searchView.suggestionsAdapter = suggestionsAdapter
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        super.onPrepareOptionsMenu(menu)
        menu.findItem(R.id.store_locator_menu_item_my_location).icon.tint(getColorCompat(R.color.accent))
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.store_locator_menu_item_my_location -> {
                currentFocus?.windowToken?.let { inputMethodManager.hideSoftInputFromWindow(it, 0) }
                searchView.clearFocus()
                if (locationPermissionGranted) {
                    compositeDisposable += viewModel.observeLastKnownLocation().subscribe { location -> storeLocatorMapManager.centerMap(location) }
                } else {
                    requestPermissions()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PERMISSION_GRANTED) {
            requestStoresNearby()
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

    override fun onResume() {
        super.onResume()
        if (locationPermissionGranted) requestStoresNearby()
        else mapFragment.getMapAsync { map ->
            map.isMyLocationEnabled = false
            storeLocatorMapManager.setGoogleMap(map)
        }

        compositeDisposable += viewModel.observeAutoCompletePlaceResult()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { predictions ->
                    val cursor = MatrixCursor(arrayOf(BaseColumns._ID, "text")).apply {
                        predictions.forEachIndexed { index, prediction -> addRow(arrayOf(index, prediction.fullText)) }
                    }
                    suggestionsAdapter.changeCursor(cursor)
                }

        compositeDisposable += viewModel.observeStoreNearbyResult()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    storeLocatorMapManager.purgeMarkers(it.map { it.pos })
                    it.filter { storeLocatorMapManager.isNewMarker(it.pos) }.forEach {
                        storeLocatorMapManager.addMarker(LatLon(it.address.latitude, it.address.longitude), it.pos, it.tradeNameLabel)
                    }
                }

        compositeDisposable += viewModel.observeErrors().subscribe { error ->
            Log.e(StoreLocatorActivity::class.java.canonicalName, "error happened during communication with server ", error)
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

        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String) = onQueryTextChange(text)

            override fun onQueryTextChange(text: String): Boolean {
                viewModel.newAutoCompleteQuery(text)
                return true
            }
        })

    }

    override fun onPause() {
        super.onPause()
        compositeDisposable.clear()
    }

    override fun onDestroy() {
        super.onDestroy()
        rationaleDialog?.dismiss()
    }

    private fun requestStoresNearby() {
        mapFragment.getMapAsync { map ->
            map.isMyLocationEnabled = true
            storeLocatorMapManager.setGoogleMap(map)

            compositeDisposable += viewModel.observeLastKnownLocation().subscribe { location -> storeLocatorMapManager.centerMap(location) }

            compositeDisposable += Observable
                    .combineLatest(storeLocatorMapManager.observeMapChange(),
                                   viewModel.observeLastKnownLocation().toObservable(),
                                   BiFunction<StoreLocatorMapManager.MapUpdate, LatLon, Pair<StoreLocatorMapManager.MapUpdate, LatLon>> { mapUpdate, location ->
                                       mapUpdate to location
                                   })
                    .subscribe { (mapUpdate, latLon) ->
                        viewModel.newStoresQuery(latLon, mapUpdate.latLonBounds)
                    }
        }
    }

    override fun onConnectionFailed(connectionResult: ConnectionResult) {
        /** TODO
         * An unresolvable error has occurred and a connection to Google APIs could not be established.
         * Display an error message, or handle the failure silently
         **/
    }
}
