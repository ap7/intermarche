package com.intermarche.moninter.tools.criteo

import android.annotation.SuppressLint
import android.content.Context
import com.criteo.storetailsdk.extras.StoAppCommunicator
import com.criteo.storetailsdk.extras.interfaces.StoRetrieverInterface
import com.criteo.storetailsdk.extras.models.StoProduct
import com.criteo.storetailsdk.tracker.StoTracker
import com.criteo.storetailsdk.tracker.utils.StoTrackerUtils
import com.criteo.storetailsdk.view.managing.StoPageType
import com.criteo.storetailsdk.view.managing.StoPageType.None
import com.criteo.storetailsdk.view.managing.StoPageType.StoCategoryPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoCheckoutPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoHomePage
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductsListPage
import com.criteo.storetailsdk.view.managing.StoPageType.StoSearchPage
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber
import java.util.Optional

class CriteoSdkManager(val userStoresManager: UserStoresManager, val applicationContext: Context, val stoRetrieverInterface: StoRetrieverInterface, val tagContext: TagContext) {

    companion object {
        const val CITY_KEY = "city"
        const val LAT_KEY = "lat"
        const val LON_KEY = "lon"
        const val RETAIL_NAME_VALUE = "intermarche_app_dev"
        const val STORE_ID_KEY = "store_id"
    }

    val stoTracker = StoTracker.getInstance(applicationContext)

    init {
        stoTracker.enableGDPR(true)
    }

    var isCriteoEnabled = false

    fun initCriteo() {
        if (LocalFeatureFlipping.isFeatureCriteoEnabled()) {
            enableSdk()
            setStore()
        }
    }


    @SuppressLint("CheckResult")
    fun enableSdk() {
        stoTracker.enableGDPR(false)
        StoAppCommunicator.registerRetriever(stoRetrieverInterface)
    }

    fun getTracker(): StoTracker {
        return stoTracker
    }

    fun trackScreen(stoPageType: StoPageType, availableProducts: Int, univers: String?, shelf: String?, family: String?, product: Product?) {
        when (stoPageType) {
            StoHomePage -> getTracker().lodHomePage(availableProducts)
            StoCategoryPage -> {
                if (univers != null) {
                    val formattedName = if (shelf != null) StoTrackerUtils.getFormattedRetailPage(univers, shelf) else StoTrackerUtils.getFormattedRetailPage(univers)
                    getTracker().lod(formattedName, StoProductsListPage, availableProducts, null)
                }

            }
            StoProductsListPage -> {
                if (univers != null && shelf != null && family != null) {
                    val formattedName = StoTrackerUtils.getFormattedRetailPage(univers, shelf)
                    getTracker().lod(formattedName, StoProductsListPage, availableProducts, null)
                }
            }
            StoSearchPage -> {
                tagContext.getScreenVariable(TagContext.QUERY_SEARCH_KEY)?.let {
                    val searchResultNumber = tagContext.getScreenVariable(TagContext.SEARCH_RESULTS_NUMBER_KEY)
                    if (it is String && searchResultNumber is Int) {
                        val formattedKeyWord = StoTrackerUtils.getFormattedRetailSearch(it)
                        getTracker().lodSearch(formattedKeyWord, searchResultNumber)
                    }
                }
            }
            StoProductPage -> {
                if (product != null) {
                    val formattedName = StoTrackerUtils.getFormattedProductLabel(product.label)
                    getTracker().lodProductPage(formattedName, product.idProduit)
                }

            }
            StoCheckoutPage -> getTracker().lodCheckout()
            None -> {
            }
        }
    }

    @SuppressLint("CheckResult")
    fun setStore() {
        Timber.e("setStore called")
        userStoresManager.observeStoreStatus()
                .onErrorResumeNext { t: Throwable ->
                    Timber.e("setStore ${t.toString()}")
                    return@onErrorResumeNext Observable.empty<StoreStatus>()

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
                            stoTracker.initialize(RETAIL_NAME_VALUE,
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

class StoRetrieverInterfaceImp(private val shoppingCart: ShoppingCart, private val getProductDetailsInteractor: GetProductDetailsInteractor) : StoRetrieverInterface {
    override fun stoGetBasketProducts(): MutableList<StoProduct> {
        return shoppingCart.getItems(ITM)
                .map {
                    it.product.toStoProduct(quantity = it.quantityIncrementCount)
                }.toMutableList()
    }

    @SuppressLint("CheckResult")
    override fun stoGetStoProductsByIds(productIds: MutableList<String>): MutableList<StoProduct> {
        var indexBlocking = productIds.size - 1
        val stoProducts = mutableListOf<StoProduct>()
        Observable.fromIterable(productIds)
                .flatMapSingle {
                    getProductDetailsInteractor.getProductById(it)
                }
                .subscribeOn(ItmSchedulers.io())
                .map { optional ->
                    optional.get()
                }
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ productDetails ->
                               indexBlocking--
                               stoProducts.add(productDetails.product.toStoProduct())
                           }, {
                               indexBlocking--
                               stoProducts.add(StoProduct())

                           })

        while (indexBlocking > 0) {
            Timber.e("is Fetching Products Details")
        }
        return stoProducts
    }

    @SuppressLint("CheckResult")
    override fun stoGetStoProductById(productId: String): StoProduct? {
        var stoProduct: StoProduct? = null
        var blocking = true
        getProductDetailsInteractor.getProductById(productId)
                .subscribeOn(ItmSchedulers.io())
                .map {
                    it.get()
                }

                .subscribe({
                               stoProduct = it.product.toStoProduct()
                               blocking = false

                           }, {
                               blocking = false
                           })

        while (blocking) {
            Timber.e("is Fetching Product Details")
        }
        return stoProduct
    }

    private fun Product.toStoProduct(quantity: Int? = null): StoProduct {
        val stoProduct = StoProduct()
        stoProduct.id = this.idProduit
        stoProduct.price = this.price
        stoProduct.name = this.label
        stoProduct.isAvailable = this.isAvailable && this.isAvailableInStore ?: false
        quantity?.let {
            stoProduct.quantity = it
        }
        return stoProduct
    }
}

