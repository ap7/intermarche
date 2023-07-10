package com.intermarche.moninter.ui.store.shop

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_DISCOUNT
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_SHOP
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.RefineFABState
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.ifPresent
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

@Suppress("LongParameterList")
class ShopViewModelFactory(
    private val prospectusUseCase: ProspectusProviderUseCase,
    private val getShopUseCase: GetShopUseCase,
    private val storesManager: UserStoresManager,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val tagContext: TagContext,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val retailMediaUseCase: RetailMediaUseCase,
    private val consentManager: ConsentManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ShopViewModel(
            prospectusUseCase = prospectusUseCase,
            getShopUseCase = getShopUseCase,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            tagContext = tagContext,
            quantityUpdateUseCase = quantityUpdateUseCase,
            retailMediaUseCase = retailMediaUseCase,
            consentManager = consentManager
        ) as T
    }
}

@Suppress("LongParameterList")
class ShopViewModel(
    private val prospectusUseCase: ProspectusProviderUseCase,
    private val getShopUseCase: GetShopUseCase,
    private val storesManager: UserStoresManager,
    private val luckyCartUseCase: LuckyCartUseCase,
    tagContext: TagContext,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    private val retailMediaUseCase: RetailMediaUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val consentManager: ConsentManager
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext, backgroundDispatcher) {

    private val retry = PublishRelay.create<Unit>()
    private val compositeDisposable = CompositeDisposable()
    val bannerImageUrl = ObservableString("")
    val bannerImageSrc = ObservableInt()
    val bannerImageVisibility = ObservableBoolean(false)
    private var bannerImageRedirectionUrl: String? = null
    val bannerImageRedirectionUrlObserver = MutableLiveData<String>()

    val filtersFabState = MediatorLiveData<RefineFABState>()
    val currentCategoryProductsCount = MediatorLiveData<Pair<String, Int>>()

    private val _defaultList: MutableStateFlow<List<Product>?> = MutableStateFlow(null)
    val defaultList: StateFlow<List<Product>?> = _defaultList

    private val _expandToolbar: MutableSharedFlow<Boolean> =
        MutableSharedFlow(0, 1, BufferOverflow.DROP_OLDEST)
    val expandToolbar: SharedFlow<Boolean> = _expandToolbar

    private val _redirectToProspectus: MutableSharedFlow<RedirectProspectusData> =
        MutableSharedFlow()
    val redirectToProspectus: SharedFlow<RedirectProspectusData> = _redirectToProspectus

    private var specificProspectus: HomeProspectus? = null

    private var fetchedShop: Shop? = null

    fun updateExpandToolbar(expand: Boolean) {
        _expandToolbar.tryEmit(expand)
    }

    fun observeShop(
        shopId: String,
        imageUrl: String?,
        scheduler: Scheduler = ItmSchedulers.io()
    ): Observable<State<Shop>> {
        return getShopUseCase.execute(shopId, imageUrl)
            .map { shop ->
                _defaultList.update {
                    shop.defaultCategoryProducts
                }
                fetchedShop = shop
                checkProspectusRedirection()
                shop
            }
            .toObservable()
            .subscribeOn(scheduler)
            .mapStateWithRetry(retry)
    }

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
                compositeDisposable +=
                    Single.fromCallable {
                        consentManager.checkVendor(Vendors.Lucky_cart)
                    }.onErrorReturn {
                        false
                    }.flatMap {
                        luckyCartUseCase.getLuckyCartAd(
                            if (shopId == PROMOTION_SHOP_ID) PAGE_DISCOUNT else PAGE_SHOP,
                            categoryId = shopId,
                            it
                        )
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

    private fun checkProspectusRedirection() {
        viewModelScope.launch(backgroundDispatcher) {
            val currentShopCampaignDesignation = fetchedShop?.campaignDesignation
            if (!currentShopCampaignDesignation.isNullOrEmpty()) {
                val storeOpt = storesManager.getStoreSafe().onErrorReturnItem(empty()).await()
                storeOpt.ifPresent { store ->
                    specificProspectus = prospectusUseCase.getHomeProspectuses(store.id, true)
                        .mapCatching { listProspectus ->
                            listProspectus.find { it.campaignDesignation == currentShopCampaignDesignation }
                        }.getOrNull()
                }
            }
        }
    }

    fun onBannerImageClick() {
        viewModelScope.launch {
            fetchedShop?.let { shop ->
                specificProspectus?.let { specificPros ->
                    _redirectToProspectus.emit(
                        RedirectProspectusData(
                            prospectusTitle = specificPros.name,
                            prospectusId = specificPros.catalogId
                        )
                    )
                } ?: run {
                    shop.prospectusIdAssociated?.let {
                        _redirectToProspectus.emit(
                            RedirectProspectusData(
                                prospectusTitle = shop.title,
                                prospectusId = it
                            )
                        )
                    } ?: run {
                        bannerImageRedirectionUrl?.let {
                            bannerImageRedirectionUrlObserver.postValue(it)
                        }
                    }
                }
            }
        }
    }

    private fun manageBannerImageFallback(imageUrl: String?) {
        imageUrl?.let {
            bannerImageUrl.set(it)
            bannerImageVisibility.set(true)
        } ?: bannerImageVisibility.set(false)
    }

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

    fun fetchRetailMedia(retailMediaRequest: List<RetailMediaRequest>): Observable<RetailMediaAdFormat> {
        return retailMediaUseCase.fetchAds(retailMediaRequest)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }
}

data class RedirectProspectusData(val prospectusTitle: String, val prospectusId: Long)
