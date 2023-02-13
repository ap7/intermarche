package com.intermarche.moninter.system

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import com.adjust.sdk.Adjust
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.StoreNotSelectedException
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.CallbackActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.consomieux.AccountConsoMieuxActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsActivityLegacy
import com.intermarche.moninter.ui.account.management.discount.DiscountLegacyFragmentDisplay
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.account.ordersList.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.ui.account.resetPassword.NewPasswordActivity
import com.intermarche.moninter.ui.account.resetPassword.PasswordResetRequestActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.favourite.FavouriteProductsActivity
import com.intermarche.moninter.ui.favourite.FavouriteShoppingListDetailsActivity
import com.intermarche.moninter.ui.favourite.FavouriteShoppingListsActivity
import com.intermarche.moninter.ui.feedback.FeedbackActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.mobileLanding.MobileLandingActivity
import com.intermarche.moninter.ui.notification.NotificationCenterActivity
import com.intermarche.moninter.ui.offers.CustomOffersActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.details.StoreDetailsActivityResultContract
import com.intermarche.moninter.ui.store.details.StoreDetailsLauncherParams
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.intentFor
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.SingleEmitter
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

@Suppress("LongParameterList")
class UriToIntentMapperFactory(
    private val userStoresManager: UserStoresManager,
    private val shopRepository: ShopRepository,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    private val userSession: UserSession,
    private val getProductDetailsInteractor: GetProductDetailsInteractor,
    private val syncer: ShoppingCartSyncer,
    private val productCategoryRepository: ProductCategoryRepository,
    private val favouriteListsRepository: FavouriteListsRepository,
    private val userProfile: UserProfile,
    private val notificationsManager: MobileNotificationsManager,
    private val tagManager: TagManager,
    private val consentManager: ConsentManager
) {
    fun supply(activity: BaseActivity, ignoreError: Boolean = false): UriToIntentMapper {
        return UriToIntentMapper(
            activity,
            userStoresManager,
            shopRepository,
            prospectusProviderUseCase,
            userSession,
            getProductDetailsInteractor,
            syncer,
            productCategoryRepository,
            favouriteListsRepository,
            userProfile,
            notificationsManager,
            tagManager,
            ignoreError,
            consentManager = consentManager
        )
    }
}

@Suppress("LongParameterList", "LargeClass")
class UriToIntentMapper(
    private val activity: BaseActivity,
    private val userStoresManager: UserStoresManager,
    private val shopRepository: ShopRepository,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    private val userSession: UserSession,
    private val getProductDetailsInteractor: GetProductDetailsInteractor,
    private val syncer: ShoppingCartSyncer,
    private val productCategoryRepository: ProductCategoryRepository,
    private val favouriteListsRepository: FavouriteListsRepository,
    private val userProfile: UserProfile,
    private val notificationsManager: MobileNotificationsManager,
    private val tagManager: TagManager,
    private val isInternalLink: Boolean = false,
    private val consentManager: ConsentManager
) {

    companion object {
        private const val HTTP_SCHEME = "http"
        private const val HTTPS_SCHEME = "https"
    }

    private val splashScreenIntent = activity.intentFor<SplashScreenActivity>()

    fun dispatchIntent(intent: Intent) {
        val uri = intent.data ?: throw IllegalArgumentException("Uri cannot be null")
        dispatchData(uri)
    }

    @SuppressLint("CheckResult")
    fun dispatchData(uri: Uri) {
        if (consentManager.checkVendor(Vendors.Adjust)) {
            Adjust.appWillOpenUrl(uri, activity.applicationContext)
        }
        val scheme = uri.scheme
        val host = uri.host?.lowercase()

        if (scheme == BuildConfig.APP_SCHEME && uri.isHierarchical) {
            observeDestinationIntent(uri)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::reachActivity, ::handleError)
        } else if ((HTTPS_SCHEME == scheme || HTTP_SCHEME == scheme) &&
            (BuildConfig.APP_HOST == host)
        ) {
            reachActivity(mapWebLinkIntent(uri))
        }
    }

    private fun handleError(throwable: Throwable) {
        Timber.e(throwable)
        if (throwable is UserNoAuthenticated) {
            activity.requestAuthentication(throwable.intent)
        } else {
            if (!isInternalLink) {
                reachActivity(splashScreenIntent)
            }
        }
    }

    private fun reachActivity(intent: Intent) {
        activity.startActivity(
            intent.apply {
                // If account validation then don't apply flags.
                activity.overridePendingTransition(0, 0)
                if (this.data?.encodedPath?.matches(ACCOUNT_VALIDATION_PATH.toRegex()) == true) {
                    return@apply
                }
                if (!isInternalLink) {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
        )
    }

    private fun observeDestinationIntent(uri: Uri): Single<Intent> {
        return Single.create { emitter ->
            uri.encodedPath?.let {
                when {
                    it.startsWith(
                        HOME_PATH,
                        ignoreCase = true
                    ) -> emitter.onSuccess(HomeActivity.createIntent(activity))
                    it.startsWith(SCAN_PATH, ignoreCase = true) -> emitter.onSuccess(
                        SearchBarCodeScannerActivity.createIntent(activity)
                    )
                    it.startsWith(STORE_LOCATOR_PATH, ignoreCase = true) -> emitter.onSuccess(
                        StoreLocatorActivityResultContract().createIntent(
                            activity,
                            StoreLocatorLauncherParams(StoreType.DRIVE)
                        )
                    )
                    it.startsWith(FEEDBACK_PATH, ignoreCase = true) -> emitter.onSuccess(
                        FeedbackActivity.createIntent(activity, uri.lastPathSegment)
                    )
                    it.startsWith(CART_PATH, ignoreCase = true) -> emitter.onSuccess(
                        ShoppingCartActivity.createIntent(activity)
                    )
                    it.startsWith(LOYALTY_PATH, ignoreCase = true) -> manageLoyalty(uri, emitter)
                    it.startsWith(CHALLENGES_PATH, ignoreCase = true) -> emitter.onSuccess(
                        AccountAdvantagesActivity.createIntent(activity, true)
                    )
                    it.startsWith(BILAN_CONSO_RECAP_PATH) -> manageBilanConso(emitter)
                    it.matches(ACCOUNT_STICKERS_PATH.toRegex()) -> emitter.onSuccess(
                        StickersActivity.createIntent(activity)
                    )
                    it.matches(ACCOUNT_CUSTOM_OFFERS_PATH.toRegex()) -> emitter.onSuccess(
                        CustomOffersActivity.createIntent(activity)
                    )
                    it.matches(ACCOUNT_VOUCHER_PATH.toRegex()) -> emitter.onSuccess(
                        AccountDiscountsActivityLegacy.createIntent(
                            activity,
                            DiscountLegacyFragmentDisplay.Coupons
                        )
                    )
                    it.startsWith(ACCOUNT_PATH, ignoreCase = true) -> emitter.onSuccess(
                        AccountActivity.createIntent(activity)
                    )
                    it.startsWith(
                        STORE_DETAIL_PATH,
                        ignoreCase = true
                    ) -> storeDetailIntent(emitter)
                    it.startsWith(ORDER_HISTORY_PATH, ignoreCase = true) -> ordersIntent(emitter)
                    it.startsWith(TICKETS_HISTORY_PATH, ignoreCase = true) ->
                        receiptsIntent(emitter)
                    it.matches(FAVOURITE_PATH.toRegex()) -> manageFavouritePath(emitter)
                    it.matches(FAQ_PATH.toRegex()) -> emitter.onSuccess(
                        AccountFAQActivity.createIntent(
                            activity,
                            true,
                            false
                        )
                    )
                    it.matches(FAVOURITE_USUAL_PRODUCTS_PATH.toRegex()) ->
                        manageUsualProductsPath(emitter)
                    it.matches(FAVOURITE_SHOPPING_LISTS_PATH.toRegex()) ->
                        manageFavouriteShoppingListPath(emitter)
                    it.matches(FAVOURITE_SHOPPING_LIST_DETAILS_PATH.toRegex()) ->
                        manageFavouriteShoppingListDetailsPath(uri, emitter)
                    it.matches(DETAILS_PRODUCT_PATH.toRegex()) ->
                        productDetailsIntent(uri, emitter)
                    it.matches(SEARCH_PATH_PATTERN.toRegex()) ->
                        emitter.onSuccess(searchIntent(uri))
                    it.matches(MOBILE_LANDING_PATH.toRegex()) -> emitter.onSuccess(
                        mobileLandingIntent(uri)
                    )
                    it.matches(SHOPS_PATH_PATTERN.toRegex()) -> shopIntent(uri, emitter)
                    it.matches(PROSPECTUS_PATH_PATTERN.toRegex()) -> prospectusIntent(uri, emitter)
                    it.matches(ACCOUNT_VALIDATION_PATH.toRegex()) -> emitter.onSuccess(
                        EmailActivationActivity.createIntentWithUri(activity, uri)
                    )
                    it.matches(MKP_RECAP_PATH.toRegex()) -> manageRemainingItmCart(emitter)
                    it.matches(RAYONS_PATH.toRegex()) -> manageNavigationToRayon(uri, emitter)
                    it.matches(OPTIN_USER_PATH.toRegex()) -> manageUserOptin(uri, emitter)
                    it.matches(NOTIFICATION_CENTER_PATH.toRegex()) -> manageNotificationCenter(
                        emitter
                    )
                    it.startsWith(HELP_CENTER_PATH) -> manageHelpCenter(uri, emitter)
                    it.startsWith(SMART_CONSO_RECAP_PATH) -> manageSmartConso(emitter)
                    it.startsWith(EMAIL_REST_PASSWORD) -> manageEmailRestPassword(uri, emitter)
                    it.startsWith(NEW_PASSWORD) -> manageNewPassword(uri, emitter)
                    else -> emitter.onSuccess(splashScreenIntent)
                }
            } ?: emitter.onSuccess(splashScreenIntent)
        }
    }

    private fun manageSmartConso(emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            emitter.onSuccess(SmartConsoPrefencesRecapActivity.createIntent(activity))
        } else {
            emitter.onError(
                UserNoAuthenticated(
                    SmartConsoPrefencesRecapActivity.createIntent(
                        activity
                    )
                )
            )
        }
    }

    private fun manageNewPassword(uri: Uri, emitter: SingleEmitter<Intent>) {
        emitter.onSuccess(
            NewPasswordActivity.createIntent(
                activity,
                uri.getQueryParameter("token"),
                uri.getQueryParameter("email")
            )
        )
    }

    private fun manageEmailRestPassword(uri: Uri, emitter: SingleEmitter<Intent>) {
        emitter.onSuccess(
            PasswordResetRequestActivity.createIntent(
                activity,
                uri.getQueryParameter("email")
            )
        )
    }

    private fun manageBilanConso(emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            emitter.onSuccess(AccountConsoMieuxActivity.createIntent(activity))
        } else {
            emitter.onError(UserNoAuthenticated(AccountConsoMieuxActivity.createIntent(activity)))
        }
    }

    private fun manageHelpCenter(uri: Uri, emitter: SingleEmitter<Intent>) {
        val pathSegment = uri.pathSegments
        when (pathSegment.size) {
            1 -> emitter.onSuccess(
                AccountHelpActivity.createIntent(
                    activity,
                    notLogOnUserUi = !userSession.isSignedIn()
                )
            )
            2 -> emitter.onSuccess(
                if (pathSegment[1] == FAQ) AccountFAQActivity.createIntent(
                    activity
                ) else AccountHelpActivity.createIntent(
                    activity,
                    notLogOnUserUi = !userSession.isSignedIn()
                )
            )
            3 -> emitter.onSuccess(
                if (pathSegment[1] == FAQ) AccountFAQActivity.createIntent(
                    activity,
                    goToInnitFaq = pathSegment[2] == INNIT
                ) else AccountHelpActivity.createIntent(
                    activity,
                    notLogOnUserUi = !userSession.isSignedIn()
                )
            )
            else -> emitter.onSuccess(
                AccountHelpActivity.createIntent(
                    activity,
                    notLogOnUserUi = !userSession.isSignedIn()
                )
            )
        }
    }

    private fun manageNotificationCenter(emitter: SingleEmitter<Intent>) {
        emitter.onSuccess(NotificationCenterActivity.createIntent(activity))
    }

    private fun manageUserOptin(uri: Uri, emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            uri.lastPathSegment?.let {
                if (it == PUSH) {
                    emitter.onSuccess(
                        NotificationsActivity.createIntent(
                            source = activity,
                            forceOptin = !notificationsManager.isSystemNotificationEnabled(),
                            showAppSettings = !notificationsManager.isSystemNotificationEnabled()
                        )
                    )
                } else {
                    emitter.onSuccess(NotificationsActivity.createIntent(source = activity))
                }
            } ?: emitter.onSuccess(NotificationsActivity.createIntent(source = activity))
        } else {
            emitter.onError(
                UserNoAuthenticated(NotificationsActivity.createIntent(source = activity))
            )
        }
    }

    private fun manageLoyalty(uri: Uri, emitter: SingleEmitter<Intent>) {
        if (uri.lastPathSegment == MAT_PATH) {
            if (userSession.isSignedIn() && userProfile.hasLoyaltyCard()) {
                emitter.onSuccess(DownloadableVouchersActivity.createIntent(activity, false))
            } else {
                emitter.onSuccess(LoyaltyActivity.createIntent(activity))
            }
        } else {
            emitter.onSuccess(LoyaltyActivity.createIntent(activity))
        }
    }

    private fun manageFavouriteShoppingListDetailsPath(uri: Uri, emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            uri.lastPathSegment?.let {
                it.toIntOrNull()?.let { listId ->
                    favouriteListsRepository.getFavouriteShoppingLists(true)
                        .flatMapObservable { shoppingLists ->
                            Observable.fromIterable(shoppingLists)
                        }
                        .filter { item ->
                            item.listId == listId
                        }.firstOrError()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({ listItem ->
                            emitter.onSuccess(
                                FavouriteShoppingListDetailsActivity.createIntent(
                                    source = activity,
                                    selectedListId = listId,
                                    selectedListName = listItem.libelle,
                                    listSize = listItem.nbProduct
                                )
                            )
                        }, { throwable ->
                            Timber.e(throwable)
                            emitter.onSuccess(FavouriteActivity.createIntent(activity))
                        })
                }
            } ?: emitter.onSuccess(FavouriteActivity.createIntent(activity))
        } else emitter.onError(UserNoAuthenticated(FavouriteActivity.createIntent(activity)))
    }

    private fun manageFavouriteShoppingListPath(emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            emitter.onSuccess(FavouriteShoppingListsActivity.createIntent(activity))
        } else emitter.onError(
            UserNoAuthenticated(
                FavouriteShoppingListsActivity.createIntent(
                    activity
                )
            )
        )
    }

    private fun manageUsualProductsPath(emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            emitter.onSuccess(FavouriteProductsActivity.createIntent(activity))
        } else emitter.onError(
            UserNoAuthenticated(FavouriteProductsActivity.createIntent(activity))
        )
    }

    private fun manageFavouritePath(emitter: SingleEmitter<Intent>) {
        emitter.onSuccess(FavouriteActivity.createIntent(activity))
    }

    private fun manageNavigationToRayon(uri: Uri, emitter: SingleEmitter<Intent>) {
        uri.pathSegments?.let { pathSegments ->
            Timber.e(pathSegments.toString())
            val universeId = pathSegments[1].toIntOrNull()
            when (pathSegments.size) {
                2 -> {
                    if (pathSegments[1] == PROMO) {
                        galleriesIntent(emitter)
                    } else {
                        fetchUniverse(universeId, emitter)
                    }
                }
                3 -> {
                    val rayonId = pathSegments[2].toIntOrNull()
                    if (universeId != null && rayonId != null) {
                        observeProductCategory(universeId, rayonId)
                            .subscribe({
                                val universe = it.first
                                emitter.onSuccess(
                                    ProductFamiliesActivity.createIntent(
                                        activity,
                                        universe = universe,
                                        category = it.second
                                    )
                                )
                            }, {
                                Timber.e(it.toString())
                                emitter.onError(it)
                            })
                    } else {
                        if (universeId != null) {
                            getUniverseById(universeId)
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe({
                                    emitter.onSuccess(
                                        ProductShelvesActivity.createIntent(
                                            activity,
                                            it
                                        )
                                    )
                                }, {
                                    emitter.onError(it)
                                })
                        } else {
                            emitter.onError(UniverseNotFound())
                        }
                    }
                }

                4 -> {
                    val rayonId = pathSegments[2].toIntOrNull()
                    val familyId = pathSegments[3].toIntOrNull()
                    if (universeId != null && rayonId != null) {
                        observeProductCategory(universeId, rayonId)
                            .subscribe(
                                { pair ->
                                    val universe = pair.first
                                    emitter.onSuccess(
                                        ProductFamiliesActivity.createIntent(
                                            activity,
                                            universe = universe,
                                            category = pair.second,
                                            familyId = familyId
                                        )
                                    )
                                },
                                {
                                    Timber.e(it.toString())
                                    emitter.onError(it)
                                }
                            )
                    } else {
                        fetchUniverse(universeId, emitter)
                    }
                }
                else -> {
                    emitter.onError(UniverseNotFound())
                }
            }
        }
    }

    @SuppressLint("CheckResult")
    private fun fetchUniverse(universeId: Int?, emitter: SingleEmitter<Intent>) {
        if (universeId != null) {
            getUniverseById(universeId)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    emitter.onSuccess(ProductShelvesActivity.createIntent(activity, it))
                }, {
                    emitter.onError(it)
                })
        } else {
            emitter.onError(UniverseNotFound())
        }
    }

    private fun galleriesIntent(emitter: SingleEmitter<Intent>) {
        emitter.onSuccess(GalleriesActivity.createIntent(activity))
    }

    private fun getUniverseById(universeId: Int): Single<ProductCategory> {
        return productCategoryRepository.observeUniverses()
            .flatMap {
                return@flatMap Observable.fromIterable(it)
            }
            .filter {
                it.id == universeId
            }.firstOrError()
            .subscribeOn(Schedulers.io())
    }

    private fun observeProductCategory(
        universeId: Int,
        rayonId: Int
    ): Single<Pair<ProductCategory, ProductCategory>> {
        return getUniverseById(universeId)
            .flatMap { productCategory ->
                val univers = productCategory
                productCategoryRepository.observeCategories(productCategory)
                    .flatMap {
                        Observable.fromIterable(it)
                    }
                    .filter {
                        it.id == rayonId
                    }.firstOrError()
                    .map {
                        Pair(univers, it)
                    }
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
            }
    }

    @SuppressLint("CheckResult")
    private fun manageRemainingItmCart(emitter: SingleEmitter<Intent>) {
        syncer.clearData()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doFinally {
                tagManager.sendSuccessMarketPlaceRecapDisplayTag()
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
            emitter.onSuccess(AccountOrdersListWithMarketPlaceActivity.createIntent(activity))
        } else {
            emitter.onSuccess(AccountActivity.createIntent(activity, true))
        }
    }

    @SuppressLint("CheckResult")
    private fun receiptsIntent(emitter: SingleEmitter<Intent>) {
        if (userSession.isSignedIn()) {
            emitter.onSuccess(OrdersHistoryActivity.createIntent(activity, 1))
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
                getProductDetailsInteractor.getProductById(
                    idProduct,
                    isMarketPlace = isMarketPlaceContainMkp(uri)
                )
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe(
                        {
                            val productDetails = it.value
                            if (productDetails != null) {
                                emitter.onSuccess(
                                    ProductDetailsActivity.createIntent(
                                        activity,
                                        productDetails = productDetails
                                    )
                                )
                            }
                        },
                        {
                            Timber.e(it, "get details products by ID failed")
                            emitter.onSuccess(searchIntent(uri))
                        }
                    )
            }
        }
    }

    fun isMarketPlaceContainMkp(uri: Uri): Boolean {
        return uri.pathSegments.takeLast(2).firstOrNull() == "mkp"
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
                    is StorePresent ->
                        prospectusProviderUseCase.getHomeProspectuses(storeStatus.store.id)
                    else -> throw StoreNotSelectedException()
                }
            }.subscribe(
                { handleProspectusLis(uri, it, emitter) },
                { it.handleStoreNotFoundException(emitter) }
            )
    }

    private fun handleProspectusLis(
        uri: Uri,
        list: List<HomeProspectus>,
        emitter: SingleEmitter<Intent>
    ) {
        try {
            uri.lastPathSegment?.toLongOrNull()?.let {
                list.findProspectus(it)?.let { prospectus ->
                    emitter.onSuccess(
                        FlutterProspectusActivity.createIntent(
                            activity,
                            prospectus.name,
                            it
                        )
                    )
                } ?: emitter.onSuccess(splashScreenIntent)
            } ?: emitter.onSuccess(splashScreenIntent)
        } catch (e: Exception) {
            Timber.e(e)
            CrashlyticsExceptionReporter.reportNotFatalException(
                e,
                "${this::class.java.simpleName} handleProspectusLis()"
            )
            emitter.onSuccess(splashScreenIntent)
        }
    }

    private fun searchIntent(uri: Uri): Intent {
        var keyword = uri.lastPathSegment
        val filters = mutableListOf<Int>()

        if (uri.pathSegments.size > 2) {
            keyword = uri.pathSegments[1]
            uri.pathSegments[2].split("-").map { filters.add(it.toInt()) }
        }

        return keyword?.let {
            SearchActivity.createIntent(activity, SearchActivity.DeepLinkOptions(it, filters))
        } ?: splashScreenIntent
    }

    private fun mobileLandingIntent(uri: Uri): Intent {
        var keyword = uri.lastPathSegment
        return MobileLandingActivity.createIntent(activity, keyword ?: "")
    }

    @SuppressLint("CheckResult")
    private fun storeDetailIntent(emitter: SingleEmitter<Intent>) {
        userStoresManager.observeStoreStatus()
            .subscribeOn(ItmSchedulers.io())
            .subscribe({ storeStatus ->
                when (storeStatus) {
                    is StorePresent -> emitter.onSuccess(
                        StoreDetailsActivityResultContract().createIntent(
                            activity,
                            StoreDetailsLauncherParams(StoreType.DRIVE, storeStatus.store)
                        )
                    )
                    else -> emitter.onSuccess(splashScreenIntent)
                }
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeStoreStatus()"
                )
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

    private fun Collection<HomeProspectus>.findProspectus(id: Long) =
        firstOrNull { prospectus -> prospectus.catalogId == id }

    private fun Throwable.handleStoreNotFoundException(emitter: SingleEmitter<Intent>) {
        if (this is StoreNotSelectedException) emitter.onSuccess(splashScreenIntent)
    }
}

class UniverseNotFound : Throwable("Universe not found")
class UserNoAuthenticated(val intent: Intent) : Throwable("User not connected")
