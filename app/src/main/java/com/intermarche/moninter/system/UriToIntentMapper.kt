package com.intermarche.moninter.system

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MARKET_PLACE
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.CallbackActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountOrdersActivity
import com.intermarche.moninter.ui.account.ordersListMarketPlace.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.ui.account.signup.StoreNotSelectedException
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.FavouriteProductsActivity
import com.intermarche.moninter.ui.feedback.FeedbackActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.intentFor
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.SingleEmitter
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber


class UriToIntentMapper(private val activity: Activity,
                        private val userStoresManager: UserStoresManager,
                        private val shopRepository: ShopRepository,
                        private val prospectusRepository: ProspectusRepository,
                        private val userSession: UserSession,
                        private val getProductDetailsInteractor: GetProductDetailsInteractor,
                        private val syncer: ShoppingCartSyncer,
                        private val productCategoryRepository: ProductCategoryRepository) {

    companion object {
        private const val HTTP_SCHEME = "http"
        private const val HTTPS_SCHEME = "https"
    }

    private val splashScreenIntent = activity.intentFor<SplashScreenActivity>()

    @SuppressLint("CheckResult")
    fun dispatchIntent(intent: Intent) {
        val uri = intent.data?.let { it } ?: throw IllegalArgumentException("Uri cannot be null")

        val scheme = uri.scheme
        val host = uri.host.toLowerCase()

        if (scheme == BuildConfig.APP_SCHEME && uri.isHierarchical) {
            observeDestinationIntent(uri)
                    .subscribeOn(ItmSchedulers.computation())
                    .subscribe(::reachActivity, ::handleError)
        } else if ((HTTPS_SCHEME == scheme || HTTP_SCHEME == scheme)
                && (BuildConfig.APP_HOST == host)) {
            reachActivity(mapWebLinkIntent(uri))
        }
    }

    private fun handleError(throwable: Throwable) {
        Timber.e(throwable)
        reachActivity(splashScreenIntent)
    }

    private fun reachActivity(intent: Intent) {
        activity.startActivity(intent.apply {
            //If account validation then don't apply flags.
            activity.overridePendingTransition(0, 0)
            if (this.data?.encodedPath?.matches(ACCOUNT_VALIDATION_PATH.toRegex()) == true) {
                return@apply
            }
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    private fun observeDestinationIntent(uri: Uri): Single<Intent> {
        return Single.create { emitter ->
            when {
                uri.encodedPath.startsWith(HOME_PATH, ignoreCase = true) -> emitter.onSuccess(HomeActivity.createIntent(activity))
                uri.encodedPath.startsWith(STORE_LOCATOR_PATH, ignoreCase = true) -> emitter.onSuccess(StoreLocatorActivity.createIntent(activity))
                uri.encodedPath.startsWith(FEEDBACK_PATH, ignoreCase = true) -> emitter.onSuccess(FeedbackActivity.createIntent(activity))
                uri.encodedPath.startsWith(FAVOURITE_PATH, ignoreCase = true) -> emitter.onSuccess(FavouriteProductsActivity.createIntent(activity))
                uri.encodedPath.startsWith(CART_PATH, ignoreCase = true) -> emitter.onSuccess(ShoppingCartActivity.createIntent(activity))
                uri.encodedPath.startsWith(LOYALTY_PATH, ignoreCase = true) -> emitter.onSuccess(LoyaltyActivity.createIntent(activity))
                uri.encodedPath.startsWith(ACCOUNT_PATH, ignoreCase = true) -> emitter.onSuccess(AccountActivity.createIntent(activity))
                uri.encodedPath.startsWith(STORE_DETAIL_PATH, ignoreCase = true) -> storeDetailIntent(emitter)
                uri.encodedPath.startsWith(ORDER_HISTORY_PATH, ignoreCase = true) -> ordersIntent(emitter)
                uri.encodedPath.matches(DETAILS_PRODUCT_PATH.toRegex()) -> productDetailsIntent(uri, emitter)
                uri.encodedPath.matches(SEARCH_PATH_PATTERN.toRegex()) -> emitter.onSuccess(searchIntent(uri))
                uri.encodedPath.matches(SHOPS_PATH_PATTERN.toRegex()) -> shopIntent(uri, emitter)
                uri.encodedPath.matches(PROSPECTUS_PATH_PATTERN.toRegex()) -> prospectusIntent(uri, emitter)
                uri.encodedPath.matches(ACCOUNT_VALIDATION_PATH.toRegex()) -> emitter.onSuccess(EmailActivationActivity.createIntentWithUri(activity, uri))
                uri.encodedPath.matches(MKP_RECAP_PATH.toRegex()) -> manageRemainingItmCart(emitter)
                uri.encodedPath.matches(RAYONS_PATH.toRegex()) -> manageNavigationToRayon(uri, emitter)
                else -> emitter.onSuccess(splashScreenIntent)
            }
        }
    }

    private fun manageNavigationToRayon(uri: Uri, emitter: SingleEmitter<Intent>) {

        uri.pathSegments?.let { pathSegments ->
            Timber.e(pathSegments.toString())
            val universeId = pathSegments[1].toIntOrNull()
            val rayonId = pathSegments[2].toIntOrNull()
            when (pathSegments.size) {
                2 -> {
                    if (universeId != null) {
                        productCategoryRepository.observeUniverses()
                                .flatMap {
                                    return@flatMap Observable.fromIterable(it)
                                }
                                .filter {
                                    it.id == universeId
                                }
                                .firstOrError()
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe({
                                               emitter.onSuccess(ProductShelvesActivity.createIntent(activity, it))
                                           }, {
                                               emitter.onSuccess(ProductUniversesActivity.createIntent(activity))
                                           })
                    } else {
                        emitter.onSuccess(ProductUniversesActivity.createIntent(activity))

                    }
                }
                3 -> {
                    if (universeId != null && rayonId != null) {
                        observeProductCategory(universeId, rayonId)
                                .subscribe({
                                               val universe = it.first
                                               if (universe != null) {
                                                   emitter.onSuccess(ProductFamiliesActivity.createIntent(activity, universe = universe, category = it.second))
                                               } else {
                                                   emitter.onSuccess(ProductUniversesActivity.createIntent(activity))
                                               }
                                           }, {
                                               Timber.e(it.toString())
                                               emitter.onError(it)
                                           })

                    } else {
                        emitter.onError(Throwable("No universe"))
                    }

                }

                4 -> {
                    val familyId = pathSegments[3]
                    if (universeId != null && rayonId != null && familyId != null) {
                        observeProductCategory(universeId, rayonId)
                                .subscribe({ pair ->
                                               val universe = pair.first
                                               if (universe != null) {
                                                   emitter.onSuccess(ProductFamiliesActivity.createIntent(activity, universe = universe, category = pair.second, familyId = familyId.toInt()))
                                               } else {
                                                   emitter.onSuccess(ProductUniversesActivity.createIntent(activity))
                                               }

                                           },
                                           {
                                               Timber.e(it.toString())
                                               emitter.onError(it)

                                           })

                    } else {
                        emitter.onSuccess(ProductUniversesActivity.createIntent(activity))
                    }

                }
                else -> {
                    emitter.onError(Throwable("No universe"))
                }
            }

        }

    }

    private fun observeProductCategory(universeId: Int, rayonId: Int): Single<Pair<ProductCategory?, ProductCategory>> {
        var univers: ProductCategory? = null
        return productCategoryRepository.observeUniverses()
                .flatMap {
                    return@flatMap Observable.fromIterable(it)
                }
                .filter {
                    it.id == universeId
                }
                .firstOrError()
                .flatMap { productCategory ->
                    univers = productCategory
                    productCategoryRepository.observeCategories(productCategory)
                            .flatMap {
                                Observable.fromIterable(it)
                            }
                            .filter {
                                it.id == rayonId
                            }.firstOrError()
                }.map {
                    Pair(univers, it)
                }
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
    }

    @SuppressLint("CheckResult")
    private fun manageRemainingItmCart(emitter: SingleEmitter<Intent>) {
        syncer.clearData(MKP)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doFinally {
                    emitter.onSuccess(ShoppingCartActivity.createIntent(activity))
                }
                .subscribe({}, {
                    Timber.e(it)
                })
    }

    private fun shopIntent(uri: Uri, emitter: SingleEmitter<Intent>) {
        uri.lastPathSegment?.let {
            emitter.onSuccess(ShopActivity.createIntent(activity, it))
        } ?: emitter.onSuccess(splashScreenIntent)
    }


    @SuppressLint("CheckResult")
    private fun ordersIntent(emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            if (LocalFeatureFlipping.isFeatureActivated(MARKET_PLACE)) {
                emitter.onSuccess(AccountOrdersListWithMarketPlaceActivity.createIntent(activity))
            } else {
                emitter.onSuccess(AccountOrdersActivity.createIntent(activity))
            }
        } else {
            emitter.onSuccess(AccountActivity.createIntent(activity, true))
        }
    }


    @SuppressLint("CheckResult")
    private fun productDetailsIntent(uri: Uri, emitter: SingleEmitter<Intent>) {

        val idProduct = uri.lastPathSegment
        /*
          case when the deeplink dont contains only the idProduct
         */
        idProduct?.let {
            if (idProduct.contains("/")) {
                Timber.e("wrong IdProduct")
            } else {
                getProductDetailsInteractor.getProductById(idProduct)
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({
                                       val productDetails = it.value
                                       if (productDetails != null) {
                                           emitter.onSuccess(ProductDetailsActivity.createIntent(activity, productDetails = productDetails))
                                       }
                                   },
                                   {
                                       Timber.e(it, "get details products by ID failed")
                                       emitter.onSuccess(searchIntent(uri, false))
                                   })
            }

        }

    }

    private fun getHomeShops(storeStatus: StoreStatus): Single<HomeShops> {
        return when (storeStatus) {
            is StorePresent -> shopRepository.getHomeShops(storeStatus.store.id)
            else -> Single.error(StoreNotSelectedException())
        }
    }

    @SuppressLint("CheckResult")
    private fun prospectusIntent(uri: Uri, emitter: SingleEmitter<Intent>) {
        userStoresManager.observeStoreStatus()
                .flatMapSingle { storeStatus ->
                    when (storeStatus) {
                        is StorePresent -> prospectusRepository.getHomeProspectuses(storeStatus.store.id)
                        else -> throw StoreNotSelectedException()
                    }
                }.subscribe(
                        { handleProspectusLis(uri, it, emitter) },
                        { it.handleStoreNotFoundException(emitter) }
                )

    }

    private fun handleProspectusLis(uri: Uri, list: List<HomeProspectus>, emitter: SingleEmitter<Intent>) {
        try {
            uri.lastPathSegment?.toInt()?.let {
                list.findProspectus(it)?.let { prospectus ->
                    emitter.onSuccess(ProspectusActivity.createIntent(activity, prospectus.name, it, prospectus))
                } ?: emitter.onSuccess(splashScreenIntent)
            } ?: emitter.onSuccess(splashScreenIntent)
        } catch (e: Exception) {
            Timber.e(e)
            CrashlyticsExceptionReporter.reportNotFatalException(e, "${this::class.java.simpleName} handleProspectusLis()")
            emitter.onSuccess(splashScreenIntent)
        }

    }

    private fun searchIntent(uri: Uri, showScan: Boolean = true): Intent {
        var keyword = uri.lastPathSegment
        val filters = mutableListOf<Int>()

        if (uri.pathSegments.size > 2) {
            keyword = uri.pathSegments[1]
            uri.pathSegments[2].split("-").map { filters.add(it.toInt()) }
        }

        return SearchActivity.createIntent(activity, SearchActivity.DeepLinkOptions(keyword, filters), showScan)
    }

    @SuppressLint("CheckResult")
    private fun storeDetailIntent(emitter: SingleEmitter<Intent>) {
        userStoresManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ storeStatus ->
                               when (storeStatus) {
                                   is StorePresent -> emitter.onSuccess(StoreDetailActivity.createIntent(activity, storeStatus.store,
                                                                                                         StoreLocatorViewModel.StoreType.DRIVE))
                                   else -> emitter.onSuccess(splashScreenIntent)
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreStatus()")
                           })
    }

    private fun mapWebLinkIntent(uri: Uri): Intent {
        return when (uri.path) {
            FEEDBACK_CALLBACK_PATH -> CallbackActivity.createIntent(activity)
            else -> splashScreenIntent
        }
    }

    private fun HomeShops.getShopImageUrl(storeId: String) =
            promotionShop?.takeIf { it.shopId == storeId }?.images
                    ?: regularShops.firstOrNull { it.shopId == storeId }?.images

    private fun Collection<HomeProspectus>.findProspectus(id: Int) =
            firstOrNull { prospectus -> prospectus.catalogId == id }

    private fun Throwable.handleStoreNotFoundException(emitter: SingleEmitter<Intent>) {
        if (this is StoreNotSelectedException) emitter.onSuccess(splashScreenIntent)
    }
}