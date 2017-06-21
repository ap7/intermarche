package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.location.Location
import android.os.Bundle
import android.support.v4.app.ActivityCompat.requestPermissions
import android.support.v4.app.ActivityCompat.shouldShowRequestPermissionRationale
import android.support.v4.content.ContextCompat.checkSelfPermission
import android.support.v7.widget.SearchView
import android.support.v7.widget.Toolbar
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import android.widget.Toast
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.startActivity
import com.intermarche.moninter.utils.tint
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import kotlin.LazyThreadSafetyMode.NONE

class StoreLocatorActivity : BaseActivity(R.layout.store_locator_activity) {
    companion object {
        fun start(source: Context) {
            source.startActivity<StoreLocatorActivity>()
        }
    }

    private val mapFragment by lazy(NONE) { supportFragmentManager.findFragmentById(R.id.store_locator_map) as SupportMapFragment }
    private val searchView by bindView<SearchView>(R.id.store_locator_toolbar_searchview)
    private var rationaleDialog: AlertDialog? = null

    private val storeLocatorMapManager = StoreLocatorMapManager()

    private val locationSource by lazy(NONE) {
        AndroidLocationSource(LocationServices.getFusedLocationProviderClient(this),
                LocationRequest.create()).observeCurrentLocation().firstOrError()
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
                    compositeDisposable += locationSource.subscribe { location -> storeLocatorMapManager.centerMap(location) }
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
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            searchView.apply {
                requestFocus()
            }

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
            storeLocatorMapManager.setGoogleMap(map)

            compositeDisposable += locationSource.subscribe { location -> storeLocatorMapManager.centerMap(location) }

            compositeDisposable += Observable
                    .combineLatest(storeLocatorMapManager.observeMapChange(),
                            locationSource.toObservable(),
                            BiFunction<CameraPosition, Location, Pair<CameraPosition, Location>> { cameraPosition, location ->
                                cameraPosition to location
                            })
                    .subscribe { (cameraPosition, location) ->
                        Toast.makeText(this, "Camera Update $cameraPosition", Toast.LENGTH_SHORT).show()
                    }
        }
    }
}
