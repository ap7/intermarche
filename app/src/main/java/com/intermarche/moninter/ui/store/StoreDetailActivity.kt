package com.intermarche.moninter.ui.store

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.net.Uri
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.CritizrSDK.CritizrSDK
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.core.fullStoreName
import com.intermarche.moninter.databinding.StoreDetailActivityBinding
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.PrivateStoreException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendStoreDetailViewTag
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordDialogFragment
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import org.json.JSONObject
import java.util.Locale
import javax.inject.Inject


class StoreDetailActivity : BaseActivity(R.layout.store_detail_activity), PrivateStorePasswordDialogFragment.Callbacks, StoreDetailViewModel.Listener {

    companion object {
        private const val EXTRA_STORE = "EXTRA_STORE"
        private const val EXTRA_STORE_TYPE = "EXTRA_STORE_TYPE"

        fun createIntent(source: Context, store: Store, storeType: StoreType): Intent {
            return source.intentFor<StoreDetailActivity>().apply {
                putExtra(EXTRA_STORE_TYPE, storeType.value)
                putExtra(EXTRA_STORE, store)
            }
        }

        fun startForResult(source: Activity, store: Store, storeType: StoreType, requestCode: Int) {
            source.startActivityForResult(createIntent(source, store, storeType), requestCode)
        }
    }

    private val compositeDisposable = CompositeDisposable()

    @Inject lateinit var storeDetailViewModelFactory: StoreDetailViewModelFactory
    lateinit var storeDetailViewModel: StoreDetailViewModel

    @Inject lateinit var tagManager: TagManager

    private lateinit var storeMapManager: StoreMapManager

    private lateinit var store: Store


    /* *********************************************
     * Lifecycle
     * *********************************************/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        injector.appComponent().inject(this)

        store = intent.getParcelableExtra(EXTRA_STORE)
        val storeType = StoreType.fromInt(intent.getIntExtra(StoreLocatorActivity.EXTRA_STORE_TYPE, StoreType.DRIVE.value))!!

        storeDetailViewModel = getViewModel {
            storeDetailViewModelFactory.supply(store, storeType)
        }
        storeDetailViewModel.listener = this

        DataBindingUtil.bind<StoreDetailActivityBinding>(findViewById(R.id.store_details)).apply {
            model = storeDetailViewModel
        }

        manageMap()
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendStoreDetailViewTag(id = store.id,
                                          name = store.fullStoreName,
                                          zipCode = store.address.postCode,
                                          pickupModes = store.eCommerceServices.map { it.accessMode }.distinct())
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

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    /* *********************************************
     * UI hooks
     * *********************************************/

    override fun onPhoneCall(phoneNumber: String) {
        startActivity(createDialerIntent(phoneNumber))
    }

    override fun onGoToStore(address: Address, lastKnownLocation: LatLon?) {
        val uri = if (lastKnownLocation != null) {
            String.format(Locale.ENGLISH, "http://maps.google.com/maps?saddr=%f,%f&daddr=%f,%f (%s)",
                          lastKnownLocation.latitude, lastKnownLocation.longitude, address.latLon.latitude, address.latLon.longitude, address.address)
        } else {
            String.format(Locale.ENGLISH, "http://maps.google.com/maps?daddr=%f,%f (%s)",
                          address.latLon.latitude, address.latLon.longitude, address.address)
        }
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
    }

    override fun onStoreChosen(store: Store) {
        setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_STORE, store) })
        finish()
    }

    override fun onSaveUserStoreError(error: Throwable) {
        when (error) {
            is PrivateStoreException -> PrivateStorePasswordDialogFragment.newInstance(store).show(supportFragmentManager, "TAG_PRIVATE_STORE")
            else -> displaySnackbar(R.string.error_operation_failed, Snackbar.LENGTH_LONG)
        }

    }

    override fun onTimeSlotsRequested(storeId: String, accessMode: Store.AccessMode) {
        goTo(TimeSlotsActivity.createIntent(this, TimeSlotsActivity.Params(storeId, accessMode)))
    }

    override fun onStoreSaved(store: Store) = onStoreChosen(store)

    override fun onFeedbackClick() {
        val critizrSDK = CritizrSDK.getInstance(BuildConfig.CRITIZR_KEY)
        critizrSDK.openFeedbackActivity(this, null, storeDetailViewModel.critizrPdvId, storeDetailViewModel.critizrJsonParams)
    }

    /* *********************************************
     * Map
     * *********************************************/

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

}
