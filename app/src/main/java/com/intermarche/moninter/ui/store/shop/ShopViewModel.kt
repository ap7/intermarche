package com.intermarche.moninter.ui.store.shop

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class ShopViewModel(
        private val getShopUseCase: GetShopUseCase,
        override val shoppingCart: ShoppingCart,
        userSession: UserSession,
        private val storesManager: UserStoresManager,
        private val luckyCartUseCase: LuckyCartUseCase,
        tagContext: TagContext
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    private val retry = PublishRelay.create<Unit>()
    val isSearchAvailable = ObservableBoolean(false)
    var listener: ShopViewModelListener? = null
    private val compositeDisposable = CompositeDisposable()
    val bannerImageUrl = ObservableString("")
    val bannerImageSrc = ObservableInt()
    val bannerImageVisibility = ObservableBoolean(false)
    private var bannerImageRedirectionUrl: String? = null
    val bannerImageRedirectionUrlObserver = MutableLiveData<String>()


    fun observeShop(
            shopId: String,
            imageUrl: String?,
            scheduler: Scheduler = ItmSchedulers.io()
    ): Observable<State<Shop>> {
        return getShopUseCase.execute(shopId, imageUrl)
                .toObservable()
                .subscribeOn(scheduler)
                .mapStateWithRetry(retry)
    }

    fun observeSearchAvability() {
        compositeDisposable += observeSearchAvailability()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ isSearchAvailable.set(it) },
                           {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${ShopViewModel::class.java.simpleName}observeSearchAvability")
                           })
    }

    fun onSearch() = listener?.onSearch()

    fun retry() {
        retry.accept(Unit)
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun getBannerImage(shopId: String, imageUrl: String?) {
        if (isPromotionsById(shopId)) {
            bannerImageSrc.set(R.drawable.bg_shop_promotion)
            bannerImageVisibility.set(true)
        } else {
            if (FeatureFlippingConfig.isLuckycartBannerEnabled()) {
                compositeDisposable += storesManager.getStoreOrError()
                        .flatMap {
                            luckyCartUseCase.getShopBanner(pdvId = it.id, shopId = shopId)
                        }
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({
                                       it.image_url?.let { url ->
                                           bannerImageUrl.set(url)
                                           bannerImageVisibility.set(true)
                                           it.redirect_url?.let { redirectionUrl ->
                                               bannerImageRedirectionUrl = redirectionUrl
                                           }
                                       } ?: manageBannerImageFallback(imageUrl)
                                   }, {
                                       manageBannerImageFallback(imageUrl)
                                   })
            } else manageBannerImageFallback(imageUrl)
        }
    }

    fun onBannerImageClick() {
        bannerImageRedirectionUrl?.let {
            bannerImageRedirectionUrlObserver.postValue(it)
        }
    }

    private fun manageBannerImageFallback(imageUrl: String?) {
        imageUrl?.let {
            bannerImageUrl.set(it)
            bannerImageVisibility.set(true)
        } ?: bannerImageVisibility.set(false)
    }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchTextAvailability(storesManager)

    /**
     * True if Store proposes Ecommerce services else False for "carrelage"
     */
    fun isEcommerceAvailable(): Observable<Boolean> {
        return storesManager.observeStoreStatus()
                .map {
                    if (it is StorePresent) {
                        it.store.eCommerceIsAvailable()
                    } else false
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
    }

}

interface ShopViewModelListener {
    fun onSearch()
}
