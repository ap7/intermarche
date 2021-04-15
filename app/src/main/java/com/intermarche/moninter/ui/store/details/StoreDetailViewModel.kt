package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.isPhysical
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.LOYALTY
import com.intermarche.moninter.ui.store.UIStoreType.BOTH
import com.intermarche.moninter.ui.store.UIStoreType.ECOMMERCE
import com.intermarche.moninter.ui.store.UIStoreType.PHYSICAL
import com.intermarche.moninter.ui.store.details.GasStationViewModel
import com.intermarche.moninter.ui.store.details.StoreFeedbackViewModel
import com.intermarche.moninter.ui.store.details.StoreMessageViewModel
import com.intermarche.moninter.ui.store.details.StoreOpeningViewModel
import com.intermarche.moninter.ui.widget.LoadingButton
import io.reactivex.Maybe
import io.reactivex.disposables.CompositeDisposable
import org.json.JSONObject
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * Factory to provide dagger-context aware view models, where injected class only provides context-dependent params
 */
class StoreDetailViewModelFactory(private val locationSource: LocationSource,
                                  private val storesManager: UserStoresManager,
                                  private val userProfile: UserProfile,
                                  private val syncAccountInteractor: SyncAccountInteractor,
                                  private val saveDriveStore: SaveUserDriveStoreInteractor,
                                  private val saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
                                  private val gasStationUseCase: GasStationUseCase,
                                  private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
                                  private val tagContext: TagContext,
                                  private val shoppingCart: ShoppingCart,
                                  private val usualProductsRepository: ProductSearchRepository) {
    fun supply(store: Store, storeType: StoreType) = StoreDetailViewModel(locationSource, storesManager,
                                                                          userProfile, saveDriveStore, saveLoyaltyStore, syncAccountInteractor,
                                                                          storeNextTimeSlotInteractor, gasStationUseCase, store, storeType,
                                                                          tagContext, shoppingCart = shoppingCart, usualProductsRepository = usualProductsRepository)
}

/**
 * ViewModel that describes a [Store] in details
 */
class StoreDetailViewModel(private val locationSource: LocationSource,
                           private val storesManager: UserStoresManager,
                           private val userProfile: UserProfile,
                           private val saveDriveStore: SaveUserDriveStoreInteractor,
                           private val saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
                           private val syncAccountInteractor: SyncAccountInteractor,
                           private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
                           private val gasStationUseCase: GasStationUseCase,
                           private val store: Store,
                           private val storeType: StoreType,
                           private val tagContext: TagContext,
                           private val shoppingCart: ShoppingCart,
                           private val usualProductsRepository: ProductSearchRepository) : ViewModel(), LifecycleObserver, ChangeStoreManager by ChangeStoreManagerImp(userProfile, storesManager, shoppingCart, saveLoyaltyStore, saveDriveStore, usualProductsRepository) {

    /* *********************************************
     * Listeners
     * *********************************************/
    var listener: Listener? = null
    var eventLabelChooseStore: String = "${store.id}::${store.fullStoreName}"


    interface Listener {
        fun onPhoneCall(phoneNumber: String)
        fun onGoToStore(address: Address, lastKnownLocation: LatLon?)
        fun onStoreChosen(store: Store)
        fun onSaveUserStoreError(error: Throwable)
        fun onTimeSlotsRequested(storeId: String, accessMode: Store.AccessMode)
        fun onFeedbackClick()
    }

    /* *********************************************
     * Private
     * *********************************************/

    private val compositeDisposables = CompositeDisposable()

    private fun driveStoreChanged(userStoreId: String?) {
        val storeIsUserStore = userStoreId == store.id
        canChoose.set(!storeIsUserStore)
        screenTitle.set(if (storeIsUserStore) R.string.store_detail_store_title else R.string.store_detail_choose_title)
    }

    /* *********************************************
     * Exposed interfaces
     * *********************************************/

    val screenTitle = ObservableInt(R.string.store_detail_store_title)
    val canChoose = ObservableBoolean(true)

    val title: CharSequence = store.fullStoreName
    val address = store.address.toString()
    val phoneNumber = store.contact?.tel
    val hasPhoneNumber = !store.contact?.tel.isNullOrBlank()

    val openingsViewModel = StoreOpeningViewModel(store)
    val servicesViewModel = StoreServicesViewModel(store.services)
    val storeMessageViewModel = StoreMessageViewModel(message = store.getStoreNews())

    val eCommerceViewModel = ObservableField<StoreECommerceServicesViewModel>()
    val gasStationViewModel = GasStationViewModel(store, gasStationUseCase)
    val feedbackViewModel = StoreFeedbackViewModel { listener?.onFeedbackClick() }

    val isMyFidelityStore = userProfile.getAccount()?.loyaltyCard?.storeId == store.id


    private val critizrUserInfo = userProfile.getAccount()?.let {
        Base64.encodeToString("${it.firstName}|${it.lastName}|${it.email}|${it.cellPhone}|".toByteArray(), Base64.NO_WRAP)
    }
    val critizrJsonParams = JSONObject().apply {
        put("mode", "send_feedback")
        critizrUserInfo?.let { put("user", it) }
    }
    val critizrPdvId = "pdv${store.id}"

    val saveInProgress = ObservableBoolean(false)

    val storeCategory = when {
        store.isEcommerceOnly -> ECOMMERCE
        store.isPhysical() && store.eCommerceIsAvailable() -> BOTH
        else -> PHYSICAL
    }

    val isPrivate: Boolean = store.isPrivate

    fun setLoading(state:Boolean){
        saveInProgress.set(state)
    }

    /* *********************************************
     * Hooks
     * *********************************************/

    fun onPhone(view: View) {
        store.contact?.tel?.let {
            listener?.onPhoneCall(it)
        }
    }

    fun onChoose(view: View) {
        if (view is LoadingButton) {
            Timber.e(view.eventLabel)
        }
        compositeDisposables += saveStore(store, storeType, force = false)
                .doOnSubscribe { saveInProgress.set(true) }
                .doFinally { saveInProgress.set(false) }
                .subscribe(
                        {
                            listener?.onStoreChosen(store)
                        },
                        { error ->
                            listener?.onSaveUserStoreError(error)
                        }
                )
    }

    fun onGoto(view: View) {
        compositeDisposables += getLastKnownLocation(view.context)
                .subscribe(
                        { lastLocation ->
                            listener?.onGoToStore(store.address, lastLocation)
                        },
                        { error ->
                            Timber.w(error, "Error on location")
                            listener?.onGoToStore(store.address, null)
                        }
                )
    }

    private fun onTimeSlotsRequested(accessMode: Store.AccessMode) {
        listener?.onTimeSlotsRequested(store.id, accessMode)
    }

    private fun getLastKnownLocation(context: Context): Maybe<LatLon> {
        val locationGranted = when (ContextCompat.checkSelfPermission(context, permission.ACCESS_FINE_LOCATION)) {
            PackageManager.PERMISSION_GRANTED -> true
            PackageManager.PERMISSION_DENIED -> false
            else -> false
        }

        return if (locationGranted && locationSource.isLocationEnabled()) {
            locationSource.observeCurrentLocation()
                    .timeout(1, TimeUnit.SECONDS)
        } else {
            Maybe.error<LatLon>(IllegalStateException("No location available"))
        }
    }


    /* *********************************************
     * Lifecycle
     * *********************************************/

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun refreshAccountIfNeeded() {
        compositeDisposables += syncAccountInteractor.doSync()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({}, Timber::e)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun initNextTimeSlot() {
        compositeDisposables += storeNextTimeSlotInteractor.execute()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { nextTimeSlots ->
                            tagContext.updateNextSlot(nextTimeSlots.firstOrNull())
                            eCommerceViewModel.set(StoreECommerceServicesViewModel(store.eCommerceServices, nextTimeSlots, ::onTimeSlotsRequested))
                        },
                        {
                            Timber.e(it)
                            tagContext.updateNextSlot(null)
                            eCommerceViewModel.set(StoreECommerceServicesViewModel(store.eCommerceServices, onTimesSlotsRequested = ::onTimeSlotsRequested))
                        })
    }

    init {
        when (storeType) {
            DRIVE -> {
                compositeDisposables += storesManager.observeStoreStatus()

                        .subscribeOn(ItmSchedulers.computation())
                        .subscribe({ storeStatus ->
                                       driveStoreChanged((storeStatus as? StorePresent)?.store?.id)
                                   }, {
                                       Timber.e(it)
                                       CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreStatus()")
                                   })
            }
            LOYALTY -> {
                canChoose.set(!isMyFidelityStore)
                screenTitle.set(if (isMyFidelityStore) R.string.store_detail_store_title else R.string.store_detail_choose_title)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposables.clear()
        gasStationViewModel.onCleared()
    }

}

enum class UIStoreType(@StringRes val labelRes: Int, @DrawableRes val drawableRes: Int) {
    PHYSICAL(R.string.store_detail_physical_only, R.drawable.ic_store_physical),
    ECOMMERCE(R.string.store_detail_ecommerce_only, R.drawable.ic_online_store),
    BOTH(R.string.store_detail_ecommerce_and_physical, R.drawable.ic_store_cadis);
}
