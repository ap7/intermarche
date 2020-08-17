package com.intermarche.moninter.tools.criteo

import android.annotation.SuppressLint
import android.content.Context
import com.criteo.storetailsdk.datatransfert.values.StoTrackEventValue
import com.criteo.storetailsdk.datatransfert.values.StoTrackEventValue.AbkBtn
import com.criteo.storetailsdk.extras.StoAppCommunicator
import com.criteo.storetailsdk.extras.interfaces.StoRetrieverInterface
import com.criteo.storetailsdk.extras.models.StoProduct
import com.criteo.storetailsdk.tracker.StoTracker
import com.criteo.storetailsdk.tracker.utils.StoTrackerUtils
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.managing.StoPageType
import com.criteo.storetailsdk.view.managing.StoPageType.None
import com.criteo.storetailsdk.view.managing.StoPageType.StoCategoryPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoCheckoutPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoHomePage
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductsListPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoSearchPage
import com.criteo.storetailsdk.view.models.StoButterfly
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.views.product.ButterFlyModel
import com.intermarche.moninter.ui.shared.views.product.getProductIdStoTracker
import io.reactivex.Observable
import timber.log.Timber

class CriteoSdkManager(val userStoresManager: UserStoresManager, val applicationContext: Context, val stoRetrieverInterface: StoRetrieverInterface, val tagContext: TagContext) {

    companion object {
        const val CITY_KEY = "city"
        const val LAT_KEY = "lat"
        const val LON_KEY = "lon"
        const val STORE_ID_KEY = "store_id"
        const val SHOP_TRACK_UNIVERS = "BOUTIQUE"
        const val DEBOUNCE_SEARCH_QUERY_DELAY = 1000
    }

    val stoTracker = StoTracker.getInstance(applicationContext).apply {
        if (BuildConfig.DEBUG) this.enableLogs() else this.disableLogs()
    }

    init {
        stoTracker.enableGDPR(true)
    }

    var isCriteoEnabled = false

    fun initCriteo() {
        enableSdk()
        setStore()
    }

    var lastQuerString = ""
    var lastSearchQueryTimeStamp: Long = -1


    @SuppressLint("CheckResult")
    fun enableSdk() {
        stoTracker.enableGDPR(false)
        StoAppCommunicator.registerRetriever(stoRetrieverInterface)
    }


    fun trackScreen(stoPageType: StoPageType, availableProducts: Int, univers: String?, shelf: String?, family: String?, product: Product?) {
        when (stoPageType) {
            StoHomePage -> stoTracker.lodHomePage(availableProducts)
            StoCategoryPage -> {
                if (univers != null) {
                    val formattedName = if (shelf != null) StoTrackerUtils.getFormattedRetailPage(univers.trim(), shelf.trim()) else StoTrackerUtils.getFormattedRetailPage(univers.trim())
                    stoTracker.lod(formattedName, StoCategoryPage, availableProducts, null)
                }

            }
            StoProductsListPage -> {
                if (univers != null && shelf != null && family != null) {
                    val formattedName = StoTrackerUtils.getFormattedRetailPage(univers.trim(), shelf.trim(), family.trim())
                    stoTracker.lod(formattedName, StoProductsListPage, availableProducts, null)
                }
            }
            StoSearchPage -> {
                if (lastSearchQueryTimeStamp == -1L || System.currentTimeMillis() - lastSearchQueryTimeStamp > DEBOUNCE_SEARCH_QUERY_DELAY) {
                    lastQuerString = ""
                    lastSearchQueryTimeStamp = System.currentTimeMillis()
                }
                (tagContext.getScreenVariable(TagContext.QUERY_SEARCH_KEY) as? String)?.let {
                    if (lastQuerString.isEmpty() || lastQuerString != it) {
                        val searchResultNumber = tagContext.getScreenVariable(TagContext.SEARCH_RESULTS_NUMBER_KEY)
                        if (searchResultNumber is Int) {
                            val formattedKeyWord = StoTrackerUtils.getFormattedRetailSearch(it.trim())
                            stoTracker.lodSearch(formattedKeyWord, searchResultNumber)
                        }
                        lastQuerString = it
                    }
                }
            }
            StoProductPage -> {
                if (product != null) {
                    val productName = product.label.trim()
                    val formattedName = if (univers != null && shelf != null && family != null) StoTrackerUtils.getFormattedRetailPage(univers.trim(), shelf.trim(), family.trim()) else StoTrackerUtils.getFormattedProductLabel(productName)
                    stoTracker.lodProductPage(formattedName, product.getProductIdStoTracker())
                }

            }
            StoCheckoutPage -> stoTracker.lodCheckout()
            None -> {
            }
        }
    }

    fun lodHome() {
        stoTracker.lodHomePage(0)
    }

    fun trackOrderConfirmation(orderId: String) {
        stoTracker.buy(orderId)
    }

    fun sendBasket(productId: String, stoFormat: StoFormat) {
        stoTracker.basket(stoFormat, productId, AbkBtn)
    }

    fun sendNativeBasket(productId: String, productName: String) {
        stoTracker.nativeBasket(productId, productName)
    }

    fun openProductPage(stoFormat: StoFormat, productId: String) {
        stoTracker.openProductPage(stoFormat, productId)
    }

    fun openNativeProductPage(productId: String, productName: String) {
        stoTracker.openNativeProductPage(productId, productName)
    }

    fun addToList(stoFormat: StoFormat, productId: String) {
        stoTracker.addToList(stoFormat, productId)
    }

    fun onBindStoFormatTags(stoFormat: StoFormat, availability: Int, nodisplay: Boolean = false) {
        if (availability > 0) {
            stoTracker.view(stoFormat)
            stoTracker.imp(stoFormat)
        }
        stoTracker.availability(stoFormat, availability, nodisplay)
    }

    fun openOptionTag(stoFormat: StoFormat, stoFormatOptionType: StoFormatOptionType) {
        stoTracker.openOption(stoFormat, stoFormatOptionType)

    }

    fun browseTag(stoFormat: StoFormat, productId: String) {
        stoTracker.browse(stoFormat, productId)

    }


    @SuppressLint("CheckResult")
    fun setStore() {
        userStoresManager.observeStoreStatus()
                .onErrorResumeNext { t: Throwable ->
                    Timber.e("setStore ${t.toString()}")
                    Observable.empty<StoreStatus>()
                }
                .subscribeOn(ItmSchedulers.io())
                .filter {
                    it is StorePresent
                }
                .cast(StorePresent::class.java)
                .map {
                    it.toStoreOrException()
                }
                .map {
                    val map: MutableMap<String, String> = mutableMapOf()
                    if (it.address.townLabel.isNullOrEmpty()) throw Throwable("Town Label null ")
                    map[CITY_KEY] = it.address.townLabel ?: ""
                    map[LAT_KEY] = it.address.latLon.latitude.toString()
                    map[LON_KEY] = it.address.latLon.longitude.toString()
                    map[STORE_ID_KEY] = it.id
                    return@map map
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        {
                            Timber.e("set store")
                            stoTracker.initialize(BuildConfig.RETAIL_NAME_CRITEO,
                                                  it[STORE_ID_KEY],
                                                  it[CITY_KEY],
                                                  it[LAT_KEY],
                                                  it[LON_KEY])
                            if (BuildConfig.DEBUG) {
                                stoTracker.enableLogs()
                            } else {
                                stoTracker.disableLogs()
                            }
                            stoTracker.setApplicationVersion(BuildConfig.HEADER_VERSION)
                            isCriteoEnabled = true
                            lodHome()

                        },
                        {
                            Timber.e(it.toString())
                            isCriteoEnabled = false
                        })

    }

    fun fetchProductById(productId: String): StoProduct? {
        return stoRetrieverInterface.stoGetStoProductById(productId)
    }

}

