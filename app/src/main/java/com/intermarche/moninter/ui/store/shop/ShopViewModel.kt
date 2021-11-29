package com.intermarche.moninter.ui.store.shop

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_DISCOUNT
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_SHOP
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.views.product.filter.RefineFABState
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class ShopViewModel(
        private val getShopUseCase: GetShopUseCase,
        override val shoppingCart: ShoppingCart,
        userSession: UserSession,
        private val storesManager: UserStoresManager,
        private val luckyCartUseCase: LuckyCartUseCase,
        tagContext: TagContext,
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    private val retry = PublishRelay.create<Unit>()
    var listener: ShopViewModelListener? = null
    private val compositeDisposable = CompositeDisposable()
    val bannerImageUrl = ObservableString("")
    val bannerImageSrc = ObservableInt()
    val bannerImageVisibility = ObservableBoolean(false)
    private var bannerImageRedirectionUrl: String? = null
    val bannerImageRedirectionUrlObserver = MutableLiveData<String>()

    val filtersFabState = MediatorLiveData<RefineFABState>()
    val currentCategoryProductsCount = MediatorLiveData<Pair<String, Int>>()

    fun observeShop(
            shopId: String,
            imageUrl: String?,
            scheduler: Scheduler = ItmSchedulers.io(),
    ): Observable<State<Shop>> {
        return getShopUseCase.execute(shopId, imageUrl)
                .toObservable()
                .subscribeOn(scheduler)
                .mapStateWithRetry(retry)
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
        if (isPromotionsById(shopId) && imageUrl.isNullOrBlank()) {
            bannerImageSrc.set(R.drawable.bg_shop_promotion)
            bannerImageVisibility.set(true)
        } else {
            if (FeatureFlippingConfig.isLuckycartBannerEnabled()) {
                compositeDisposable += storesManager.getStoreOrError()
                        .flatMap {
                            luckyCartUseCase.getLuckyCartAd(if(shopId== PROMOTION_SHOP_ID) PAGE_DISCOUNT else PAGE_SHOP, categoryId = shopId)
                        }
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({
                                       it.imageUrl?.let { url ->
                                           bannerImageUrl.set(url)
                                           bannerImageVisibility.set(true)
                                           it.redirectUrl?.let { redirectionUrl ->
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

    /**
     * True if Store proposes Ecommerce services else False for "carrelage"
     */
    fun isEcommerceAvailable(): Single<Boolean> {
        return storesManager.getStoreOrError()
                .map {
                    it.eCommerceIsAvailable()
                }
                .onErrorReturn { false }
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
    }

}

interface ShopViewModelListener {
    fun onSearch()
}
