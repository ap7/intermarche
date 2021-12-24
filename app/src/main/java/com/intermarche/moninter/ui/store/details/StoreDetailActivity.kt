package com.intermarche.moninter.ui.store.details

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.CritizrSDK.CritizrSDK
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.StoreDetailActivityBinding
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.PrivateStoreException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.SaveStoreITMCartNotEmptyException
import com.intermarche.moninter.ui.store.StoreDetailViewModel
import com.intermarche.moninter.ui.store.StoreDetailViewModel.Listener
import com.intermarche.moninter.ui.store.StoreDetailViewModelFactory
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.StoreMapManager
import com.intermarche.moninter.ui.store.TouchableMapFragment
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordDialogFragment
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Locale
import javax.inject.Inject
import timber.log.Timber

class StoreDetailActivity :
    BaseActivity(R.layout.store_detail_activity),
    PrivateStorePasswordDialogFragment.Callbacks,
    Listener {

    companion object {
        private const val EXTRA_STORE = "EXTRA_STORE"
        private const val EXTRA_STORE_TYPE = "EXTRA_STORE_TYPE"
        const val SCREEN_NAME_CHOOSE_STORE = "StoreDetailActivity_choose"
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

    private lateinit var storeType: StoreType
    private val compositeDisposable = CompositeDisposable()

    @Inject
    lateinit var storeDetailViewModelFactory: StoreDetailViewModelFactory
    private lateinit var storeDetailViewModel: StoreDetailViewModel

    private val bindings by bind<StoreDetailActivityBinding>(R.id.store_details)

    private lateinit var storeMapManager: StoreMapManager

    private lateinit var store: Store

    /* *********************************************
    * Lifecycle
    * *********************************************/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        injector.appComponent().inject(this)

        store = intent.getParcelableExtra(EXTRA_STORE) ?: return finish()
        storeType = StoreType.fromInt(
            intent.getIntExtra(
                StoreLocatorActivity.EXTRA_STORE_TYPE,
                StoreType.DRIVE.value
            )
        )!!

        storeDetailViewModel = getViewModel {
            storeDetailViewModelFactory.supply(store, storeType)
        }
        storeDetailViewModel.listener = this

        bindings.model = storeDetailViewModel
        manageMap()
        if (storeDetailViewModel.canChoose.get()) screenName = SCREEN_NAME_CHOOSE_STORE
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendStoreDetailViewTag(
            id = store.id,
            name = store.fullStoreName,
            zipCode = store.address.postCode,
            pickupModes = store.eCommerceServices.map { it.accessMode }.distinct()
        )
        compositeDisposable += storeMapManager.map.toMaybe()
            .subscribe({
                store.let { store ->
                    storeMapManager.showMap(store.address.latLon)
                    storeMapManager.addMarker(store.address.latLon, store.isEcommerceOnly)
                }
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.storeMapManager.map()"
                )
            })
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
        tagManager.sendItineraryToStore(store.id)

        val uri = if (lastKnownLocation != null) {
            String.format(
                Locale.ENGLISH,
                "http://maps.google.com/maps?saddr=%f,%f&daddr=%f,%f (%s)",
                lastKnownLocation.latitude,
                lastKnownLocation.longitude,
                address.latLon.latitude,
                address.latLon.longitude,
                address.address
            )
        } else {
            String.format(
                Locale.ENGLISH, "http://maps.google.com/maps?daddr=%f,%f (%s)",
                address.latLon.latitude, address.latLon.longitude, address.address
            )
        }
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
    }

    override fun onStoreChosen(store: Store) {
        reloadDataLayer()
        setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_STORE, store) })
        finish()
    }

    override fun onSaveUserStoreError(error: Throwable) {
        when (error) {
            is SaveStoreITMCartNotEmptyException -> {
                showAlertDialog {
                    setTitle(getString(string.change_store_dialog_title))
                    setMessage(getString(string.change_store_dialog_mesage))
                    setNegativeButton(getString(string.change_store_dialog_stay)) { _, i ->
                    }
                    setPositiveButton(getString(string.change_store_dialog_change)) { _, _ ->
                        compositeDisposable += storeDetailViewModel.saveStore(
                            store,
                            storeType,
                            true
                        )
                            .subscribeOn(ItmSchedulers.io())
                            .observeOn(ItmSchedulers.mainThread())
                            .doOnSubscribe { storeDetailViewModel.setLoading(true) }
                            .doFinally { storeDetailViewModel.setLoading(false) }
                            .subscribe({
                                onStoreChosen(store)
                            }, {
                                onSaveUserStoreError(error)
                            })
                    }
                }
            }
            is PrivateStoreException -> PrivateStorePasswordDialogFragment.newInstance(store)
                .show(supportFragmentManager, "TAG_PRIVATE_STORE")
            else -> displaySnackbar(R.string.error_operation_failed, Snackbar.LENGTH_LONG)
        }
    }

    override fun onTimeSlotsRequested(storeId: String, accessMode: Store.AccessMode) {
        goTo(TimeSlotsActivity.createIntent(this, TimeSlotsActivity.Params(storeId, accessMode)))
    }

    override fun onStoreSaved(store: Store) = onStoreChosen(store)

    override fun onFeedbackClick() {
        val critizrSDK = CritizrSDK.getInstance(BuildConfig.CRITIZR_KEY)
        critizrSDK.openFeedbackActivity(
            this,
            null,
            storeDetailViewModel.critizrPdvId,
            storeDetailViewModel.critizrJsonParams
        )
    }

    /* *********************************************
     * Map
     * *********************************************/

    private fun manageMap() {
        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.store_map) as TouchableMapFragment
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
