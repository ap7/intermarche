package com.intermarche.moninter.ui.store

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.databinding.StoreDetailActivityBinding
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.utils.getViewModel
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

    @Inject lateinit var locationSource: LocationSource
    @Inject lateinit var userProfile: UserProfile

    private lateinit var store: Store

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        injector.appComponent().inject(this)

        store = Parcels.unwrap(intent.getParcelableExtra(EXTRA_STORE))
        val storeType = StoreType.fromInt(intent.getIntExtra(StoreLocatorActivity.EXTRA_STORE_TYPE, StoreType.DRIVE.value))!!

        val viewModel: StoreDetailViewModel = getViewModel { StoreDetailViewModel(locationSource, userProfile, store, storeType) }
        viewModel.listener = ctaListeners

        DataBindingUtil.bind<StoreDetailActivityBinding>(findViewById(R.id.store_details)).apply {
            model = viewModel
        }

        manageMap()
    }

    /**
     * Listeners for ViewModel's calls to action.
     */
    private val ctaListeners = object : StoreDetailViewModel.Listener {
        override fun onPhoneCall(phoneNumber: String) {
            startActivity(createDialerIntent(phoneNumber))
        }

        override fun onGoToStore(address: Address, lastKnownLocation: LatLon?) {
            if (lastKnownLocation != null) {
                val uri = String.format(Locale.ENGLISH, "http://maps.google.com/maps?saddr=%f,%f&daddr=%f,%f (%s)",
                                        lastKnownLocation.latitude, lastKnownLocation.longitude, address.latLon.latitude, address.latLon.longitude, address.address)
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                startActivity(intent)
            } else {
                val uri = String.format(Locale.ENGLISH, "http://maps.google.com/maps?daddr=%f,%f (%s)",
                                        address.latLon.latitude, address.latLon.longitude, address.address)
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                startActivity(intent)
            }
        }

        override fun onStoreChosen(store: Store) {
            Toast.makeText(this@StoreDetailActivity, R.string.store_locator_store_update_toast, Toast.LENGTH_SHORT).show()
            setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_STORE, Parcels.wrap(store)) })
            finish()
        }
    }

    private fun manageMap() {
        val mapFragment = supportFragmentManager.findFragmentById(id.store_map) as TouchableMapFragment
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
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    override fun onResume() {
        super.onResume()
        compositeDisposable += storeMapManager.map.toMaybe()
                .subscribe {
                    store.let {
                        storeMapManager.showMap(it.address.latLon)
                        storeMapManager.addMarker(it.address.latLon)
                    }
                }
    }

    override fun onPause() {
        super.onPause()
        compositeDisposable.clear()
        storeMapManager.clearMap()
    }

    /* *********************************************
     * Menu
     * *********************************************/
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed().also { return true }
        }
        return super.onOptionsItemSelected(item)
    }
}
