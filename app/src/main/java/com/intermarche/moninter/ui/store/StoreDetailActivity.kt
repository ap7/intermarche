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
import android.view.MenuItem
import android.widget.Toast
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.StoreDetailLayoutManager.OnCtaClickListener
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import org.parceler.Parcels
import java.util.Locale
import javax.inject.Inject


class StoreDetailActivity : BaseActivity(R.layout.store_detail_activity) {

    companion object {
        private const val EXTRA_STORE = "EXTRA_STORE"
        private const val EXTRA_STORE_TYPE = "EXTRA_STORE_TYPE"

        fun createIntent(source: Context, store: Store, storeType: StoreType): Intent {
            return source.intentFor<StoreDetailActivity>().apply {
                putExtra(EXTRA_STORE_TYPE, storeType.value)
                putExtra(EXTRA_STORE, Parcels.wrap(store))
            }
        }

        fun startForResult(source: Activity, store: Store, storeType: StoreType, requestCode: Int) {
            source.startActivityForResult(createIntent(source, store, storeType), requestCode)
        }
    }

    private val compositeDisposable = CompositeDisposable()

    private lateinit var storeMapManager: StoreMapManager
    private lateinit var storeDetailLayoutManager: StoreDetailLayoutManager

    private var storeType = StoreType.DRIVE

    private lateinit var store: Store

    @Inject lateinit var viewModel: StoreDetailViewModel

    private var locationPermissionGranted: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        injector.appComponent().inject(this)
        store = Parcels.unwrap(intent.getParcelableExtra(EXTRA_STORE))
        storeType = StoreType.fromInt(intent.getIntExtra(StoreLocatorActivity.EXTRA_STORE_TYPE, StoreType.DRIVE.value))!!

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
        storeDetailLayoutManager = StoreDetailLayoutManager(findViewById(android.R.id.content))
        storeDetailLayoutManager.apply {
            onCtaClickListener = object : OnCtaClickListener {
                override fun onCallClick(tel: String) {
                    startActivity(createDialerIntent(tel))
                }

                override fun onStoreChosen(store: Store) {
                    viewModel.saveStore(store, storeType)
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
        val myStoreId = viewModel.getStore(storeType)?.id
        storeDetailLayoutManager.bind(store, myStoreId.equals(store.id))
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

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed().also { return true }
        }
        return super.onOptionsItemSelected(item)
    }
}