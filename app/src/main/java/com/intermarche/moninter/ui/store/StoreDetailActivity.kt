package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.os.Bundle
import android.support.v4.content.ContextCompat
import android.support.v7.widget.Toolbar
import android.widget.Toast
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.store.StoreLayoutManager.OnCtaClickListener
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import org.parceler.Parcels
import java.util.Locale
import kotlin.LazyThreadSafetyMode.NONE


class StoreDetailActivity : BaseActivity(R.layout.store_detail_activity) {

    companion object {
        private const val EXTRA_STORE = "EXTRA_STORE"

        private fun createIntent(source: Context, store: Store): Intent {
            return source.intentFor<StoreDetailActivity>().apply {
                Parcels.wrap(store)
                putExtra(StoreDetailActivity.EXTRA_STORE, Parcels.wrap(store))
            }
        }

        fun startForResult(source: Activity, store: Store, requestCode: Int) {
            source.startActivityForResult(createIntent(source, store), requestCode)
        }

        fun start(source: Context, store: Store) {
            source.startActivity(createIntent(source, store))
        }
    }

    private val compositeDisposable = CompositeDisposable()

    private lateinit var storeMapManager: StoreMapManager
    private lateinit var storeLayoutManager: StoreLayoutManager

    private lateinit var store: Store

    private val viewModel by lazy(NONE) {
        StoreDetailViewModel(
                locationSource = AndroidLocationSource(this,
                                                       AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(this))),
                userPreferences = UserPreferences(AndroidSharedPreferencesStorage(this), Gson())
        )
    }

    private var locationPermissionGranted: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        if (intent.hasExtra(EXTRA_STORE)) store = Parcels.unwrap(intent.getParcelableExtra(EXTRA_STORE))

        val mapFragment = supportFragmentManager.findFragmentById(R.id.store_map) as TouchableMapFragment
        storeMapManager = StoreMapManager(mapFragment).apply {
            onMapReady = { map ->
                map.apply {
                    uiSettings.apply {
                        isZoomControlsEnabled = false
                        isMyLocationButtonEnabled = false
                        setAllGesturesEnabled(false)
                    }
                }
            }
        }
        storeLayoutManager = StoreLayoutManager(findViewById(android.R.id.content))
        storeLayoutManager.apply {
            onCtaClickListener = object : OnCtaClickListener {
                override fun onCallClick(tel: String) {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", tel, null))
                    startActivity(intent)
                }

                override fun onStoreChosen(store: Store) {
                    viewModel.saveStore(store)
                    Toast.makeText(this@StoreDetailActivity, R.string.store_locator_store_update_toast, Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_STORE, Parcels.wrap(store)) })
                    finish()
                }

                override fun onItineraryClick(address: Address) {

                    if (locationPermissionGranted && viewModel.isLocationEnabled()) {
                        compositeDisposable += viewModel.observeLastKnownLocation()
                                .subscribe { (latitude, longitude) ->
                                    val uri = String.format(Locale.ENGLISH, "http://maps.google.com/maps?saddr=%f,%f&daddr=%f,%f (%s)",
                                                            latitude, longitude, address.latLon.latitude, address.latLon.longitude, address.address)
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                                    startActivity(intent)
                                }
                    } else {
                        val uri = String.format(Locale.ENGLISH, "http://maps.google.com/maps?daddr=%f,%f (%s)",
                                                address.latLon.latitude, address.latLon.longitude, address.address)
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                        startActivity(intent)
                    }
                }

            }
        }
        val myStoreId = viewModel.getStore()?.id
        storeLayoutManager.bind(store, myStoreId.equals(store.id))
    }

    override fun onResume() {
        super.onResume()
        compositeDisposable += storeMapManager.map.toMaybe()
                .subscribe {
                    store.let {
                        storeMapManager.showMap(it.address.latLon)
                        storeMapManager.addMarker(it.address.latLon)
                    }
                }

        when (ContextCompat.checkSelfPermission(this, permission.ACCESS_FINE_LOCATION)) {
            PERMISSION_GRANTED -> {
                locationPermissionGranted = true
            }
            PERMISSION_DENIED -> {
                locationPermissionGranted = false
            }
        }
    }

    override fun onPause() {
        super.onPause()
        compositeDisposable.clear()
        storeMapManager.clearMap()
    }
}