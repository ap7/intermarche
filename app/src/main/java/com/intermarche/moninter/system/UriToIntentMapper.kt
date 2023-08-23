package com.intermarche.moninter.system

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import com.adjust.sdk.Adjust
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusSummary
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.CallbackActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.consomieux.AccountConsoMieuxActivity
import com.intermarche.moninter.ui.account.consomieux.BilanConsoSavingsActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.games.GameHubEntry
import com.intermarche.moninter.ui.account.games.GamesHubActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.OrdersRedirectionType
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsActivityLegacy
import com.intermarche.moninter.ui.account.management.discount.DiscountLegacyFragmentDisplay
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.ui.account.resetPassword.NewPasswordActivity
import com.intermarche.moninter.ui.account.resetPassword.PasswordResetRequestActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.communities.CommunitiesActivity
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
import com.intermarche.moninter.ui.prospectus.prosprectusList.ProspectusListActivity
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.details.StoreDetailsActivityResultContract
import com.intermarche.moninter.ui.store.details.StoreDetailsLauncherParams
import com.intermarche.moninter.ui.store.shop.view.PromoShopActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.runSuspendCatching
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext
import timber.log.Timber

@Suppress("LongParameterList")
class UriToIntentMapperFactory(
    private val userStoresManager: UserStoresManager,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    private val userSession: UserSession,
    private val getProductDetailsInteractor: GetProductDetailsInteractor,
    private val syncer: ShoppingCartSyncer,
    private val productCategoryRepository: ProductCategoryRepository,
    private val favouriteListsRepository: FavouriteListsRepository,
    private val userProfile: UserProfile,
    private val notificationsManager: MobileNotificationsManager,
    private val consentManager: ConsentManager,
    private val exceptionReporter: ExceptionReporter,
) {
    fun supply(activity: BaseActivity): UriToIntentMapper {
        return UriToIntentMapper(
            activity,
            userStoresManager,
            prospectusProviderUseCase,
            userSession,
            getProductDetailsInteractor,
            syncer,
            productCategoryRepository,
            favouriteListsRepository,
            userProfile,
            notificationsManager,
            consentManager = consentManager,
            exceptionReporter = exceptionReporter,
        )
    }
}

@Suppress("LongParameterList", "LargeClass")
class UriToIntentMapper(
    private val activity: BaseActivity,
    private val userStoresManager: UserStoresManager,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    private val userSession: UserSession,
    private val getProductDetailsInteractor: GetProductDetailsInteractor,
    private val syncer: ShoppingCartSyncer,
    private val productCategoryRepository: ProductCategoryRepository,
    private val favouriteListsRepository: FavouriteListsRepository,
    private val userProfile: UserProfile,
    private val notificationsManager: MobileNotificationsManager,
    private val consentManager: ConsentManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val exceptionReporter: ExceptionReporter,
) {

    companion object {
        private const val HTTP_SCHEME = "http"
        private const val HTTPS_SCHEME = "https"
    }

    suspend fun dispatchData(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            if (consentManager.checkVendor(Vendors.ADJUST)) {
                Adjust.appWillOpenUrl(uri, activity.applicationContext)
            }
            val scheme = uri.scheme
            val host = uri.host?.lowercase()

            if (scheme == BuildConfig.APP_SCHEME && uri.isHierarchical) {
                observeDestinationIntent(uri).onFailure {
                    exceptionReporter.reportException(it)
                }
            } else if ((HTTPS_SCHEME == scheme || HTTP_SCHEME == scheme) && (BuildConfig.DOMAIN_NAME == host)) {
                mapWebLinkIntent(uri).onFailure {
                    exceptionReporter.reportException(it)
                }
            } else {
                Result.failure(UnknownAppLinkPath(uri = uri))
            }
        }
    }

    @Suppress("LongMethod", "CyclomaticComplexMethod")
    private suspend fun observeDestinationIntent(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            uri.encodedPath?.let {
                when {
                    it.startsWith(
                        HOME_PATH, ignoreCase = true,
                    ) -> Result.success(HomeActivity.createIntent(activity))

                    it.startsWith(SCAN_PATH, ignoreCase = true) -> Result.success(
                        SearchBarCodeScannerActivity.createIntent(activity),
                    )

                    it.startsWith(STORE_LOCATOR_PATH, ignoreCase = true) -> Result.success(
                        StoreLocatorActivityResultContract().createIntent(
                            activity, StoreLocatorLauncherParams(StoreType.DRIVE),
                        ),
                    )

                    it.startsWith(FEEDBACK_PATH, ignoreCase = true) -> Result.success(
                        FeedbackActivity.createIntent(activity, uri.lastPathSegment),
                    )

                    it.startsWith(CART_PATH, ignoreCase = true) -> Result.success(
                        ShoppingCartActivity.createIntent(activity),
                    )

                    it.startsWith(LOYALTY_PATH, ignoreCase = true) ->
                        manageSignedInFeature(AccountAdvantagesActivity.createIntent(activity))

                    it.startsWith(CHALLENGES_PATH, ignoreCase = true) ->
                        manageSignedInFeature(
                            GamesHubActivity.createIntent(activity, GameHubEntry.CHALLENGES),
                        )

                    it.startsWith(EVOUCHERS_PATH, ignoreCase = true) ->
                        manageSignedInFeature(
                            AccountAdvantagesActivity.createIntent(activity, true),
                        )

                    it.startsWith(SAVINGS_PATH, ignoreCase = true) ->
                        manageSignedInFeature(BilanConsoSavingsActivity.createIntent(activity))

                    it.startsWith(GAMES_HUB_PATH, ignoreCase = true) ->
                        manageSignedInFeature(GamesHubActivity.createIntent(activity))

                    it.startsWith(COMMUNITIES_PATH, ignoreCase = true) ->
                        manageSignedInFeature(CommunitiesActivity.createIntent(activity, false))

                    it.startsWith(COMMUNITIES_BUDGET_PATH, ignoreCase = true) ->
                        manageSignedInFeature(CommunitiesActivity.createIntent(activity, true))

                    it.startsWith(FID_GAMES_PATH, true) ->
                        manageSignedInFeature(
                            GamesHubActivity.createIntent(activity, GameHubEntry.BIG_GAMES),
                        )

                    it.startsWith(INSTANT_GAME_PATH, true) ->
                        manageSignedInFeature(
                            GamesHubActivity.createIntent(activity, GameHubEntry.INSTANT),
                        )

                    it.startsWith(BILAN_CONSO_RECAP_PATH) -> manageBilanConso()
                    it.matches(ACCOUNT_STICKERS_PATH.toRegex()) -> Result.success(
                        StickersActivity.createIntent(activity),
                    )

                    it.matches(ACCOUNT_CUSTOM_OFFERS_PATH.toRegex()) ->
                        manageSignedInFeature(CustomOffersActivity.createIntent(activity))

                    it.matches(ACCOUNT_VOUCHER_PATH.toRegex()) -> Result.success(
                        AccountDiscountsActivityLegacy.createIntent(
                            activity, DiscountLegacyFragmentDisplay.Coupons,
                        ),
                    )

                    it.startsWith(ACCOUNT_PATH, ignoreCase = true) -> Result.success(
                        AccountActivity.createIntent(activity),
                    )

                    it.startsWith(
                        STORE_DETAIL_PATH, ignoreCase = true,
                    ) -> storeDetailIntent()

                    it.startsWith(ORDER_HISTORY_PATH, ignoreCase = true) ->
                        manageSignedInFeature(
                            OrdersHistoryActivity.createIntent(
                                activity, OrdersRedirectionType.ORDERS,
                            ),
                        )

                    it.startsWith(TICKETS_HISTORY_PATH, ignoreCase = true) ->
                        manageSignedInFeature(
                            OrdersHistoryActivity.createIntent(
                                activity,
                                OrdersRedirectionType.RECEIPTS,
                            ),
                        )

                    it.matches(FAVOURITE_PATH.toRegex()) -> manageFavouritePath()

                    it.matches(FAQ_PATH.toRegex()) -> Result.success(
                        AccountFAQActivity.createIntent(
                            activity, true, false,
                        ),
                    )

                    it.matches(FAVOURITE_SHOPPING_LIST_DETAILS_PATH.toRegex()) -> manageFavouriteShoppingListDetailsPath(
                        uri,
                    )

                    it.matches(SEARCH_PATH_PATTERN.toRegex()) -> runSuspendCatching {
                        searchIntent(uri)
                    }

                    it.matches(MOBILE_LANDING_PATH.toRegex()) -> mobileLandingIntent(uri)

                    it.matches(DETAILS_PRODUCT_PATH.toRegex()) -> productDetailsIntent(
                        uri = uri,
                        onErrorIntent = { originUri -> generateDetailsFallbackIntent(originUri) },
                    )

                    it.matches(FAVOURITE_SHOPPING_LISTS_PATH.toRegex()) -> manageFavouriteShoppingListPath()

                    it.matches(FAVOURITE_USUAL_PRODUCTS_PATH.toRegex()) -> manageUsualProductsPath()

                    it.matches(SHOPS_PATH_PATTERN.toRegex()) -> shopIntent(uri)

                    it.matches(PROSPECTUS_PATH_PATTERN.toRegex()) -> prospectusIntent(uri)
                    it.matches(ACCOUNT_VALIDATION_PATH.toRegex()) -> Result.success(
                        EmailActivationActivity.createIntentWithUri(
                            activity, uri,
                        ),
                    )

                    it.matches(MKP_RECAP_PATH.toRegex()) -> manageRemainingItmCart()
                    it.matches(RAYONS_PATH.toRegex()) -> manageNavigationToRayon(uri)
                    it.matches(OPTIN_USER_PATH.toRegex()) -> manageUserOptin(uri)
                    it.matches(NOTIFICATION_CENTER_PATH.toRegex()) -> manageNotificationCenter()
                    it.startsWith(HELP_CENTER_PATH) -> manageHelpCenter(uri)
                    it.startsWith(SMART_CONSO_RECAP_PATH) -> manageSmartConso()
                    it.startsWith(EMAIL_REST_PASSWORD) -> manageEmailRestPassword(uri)
                    it.startsWith(NEW_PASSWORD) -> manageNewPassword(uri)

                    else -> Result.failure(UnknownDeepLinkPath(uri))
                }
            } ?: Result.failure(NullDeepLinkPath())
        }
    }

    private suspend fun manageSmartConso(): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (userSession.isSignedIn()) {
                    SmartConsoPrefencesRecapActivity.createIntent(activity)
                } else {
                    throw UserNoAuthenticated(
                        SmartConsoPrefencesRecapActivity.createIntent(
                            activity,
                        ),
                    )
                }
            }
        }
    }

    private suspend fun manageNewPassword(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            Result.success(
                NewPasswordActivity.createIntent(
                    activity,
                    uri.getQueryParameter("token"),
                    uri.getQueryParameter("email"),
                ),
            )
        }
    }

    private suspend fun manageEmailRestPassword(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                PasswordResetRequestActivity.createIntent(
                    activity,
                    uri.getQueryParameter("email"),
                )
            }
        }
    }

    private suspend fun manageBilanConso(): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (userSession.isSignedIn()) {
                    AccountConsoMieuxActivity.createIntent(activity)
                } else {
                    throw UserNoAuthenticated(AccountConsoMieuxActivity.createIntent(activity))
                }
            }
        }
    }

    private suspend fun manageHelpCenter(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (!FeatureFlippingConfig.isGlobalHelpCenterEnabled()) {
                    throw IllegalStateException("Deeplink not handled")
                }
                val pathSegment = uri.pathSegments
                when (pathSegment.size) {
                    1 -> AccountHelpActivity.createIntent(
                        activity,
                        notLogOnUserUi = !userSession.isSignedIn(),
                    )

                    2 -> if (pathSegment[1] == FAQ) {
                        AccountFAQActivity.createIntent(
                            activity,
                        )
                    } else {
                        AccountHelpActivity.createIntent(
                            activity,
                            notLogOnUserUi = !userSession.isSignedIn(),
                        )
                    }

                    3 -> if (pathSegment[1] == FAQ) {
                        AccountFAQActivity.createIntent(
                            activity,
                            goToInnitFaq = pathSegment[2] == INNIT,
                        )
                    } else {
                        AccountHelpActivity.createIntent(
                            activity,
                            notLogOnUserUi = !userSession.isSignedIn(),
                        )
                    }

                    else -> AccountHelpActivity.createIntent(
                        activity,
                        notLogOnUserUi = !userSession.isSignedIn(),
                    )
                }
            }
        }
    }

    private suspend fun manageNotificationCenter(): Result<Intent> {
        return withContext(backgroundDispatcher) {
            Result.success(NotificationCenterActivity.createIntent(activity))
        }
    }

    private suspend fun manageUserOptin(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (userSession.isSignedIn()) {
                    uri.lastPathSegment?.let {
                        if (it == PUSH) {
                            NotificationsActivity.createIntent(
                                source = activity,
                                forceOptin = !notificationsManager.isSystemNotificationEnabled(),
                                showAppSettings = !notificationsManager.isSystemNotificationEnabled(),
                            )
                        } else {
                            NotificationsActivity.createIntent(source = activity)
                        }
                    } ?: NotificationsActivity.createIntent(source = activity)
                } else {
                    throw UserNoAuthenticated(NotificationsActivity.createIntent(source = activity))
                }
            }
        }
    }

    private suspend fun manageFavouriteShoppingListDetailsPath(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (userSession.isSignedIn()) {
                    uri.lastPathSegment?.let {
                        it.toIntOrNull()?.let { listId ->
                            favouriteListsRepository.getFavouriteShoppingLists(true)
                                .flatMapObservable { shoppingLists ->
                                    Observable.fromIterable(shoppingLists)
                                }.filter { item ->
                                    item.listId == listId
                                }.firstOrError().map {
                                    FavouriteShoppingListDetailsActivity.createIntent(
                                        source = activity,
                                        selectedListId = listId,
                                        selectedListName = it.libelle,
                                        listSize = it.nbProduct,
                                    )
                                }.onErrorReturn {
                                    FavouriteActivity.createIntent(activity)
                                }.await()
                        } ?: FavouriteActivity.createIntent(activity)
                    } ?: FavouriteActivity.createIntent(activity)
                } else {
                    FavouriteActivity.createIntent(activity)
                }
            }
        }
    }

    private suspend fun manageFavouriteShoppingListPath(): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (userSession.isSignedIn()) {
                    FavouriteShoppingListsActivity.createIntent(activity)
                } else {
                    throw UserNoAuthenticated(
                        FavouriteShoppingListsActivity.createIntent(
                            activity,
                        ),
                    )
                }
            }
        }
    }

    private suspend fun manageUsualProductsPath(): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (userSession.isSignedIn()) {
                    FavouriteProductsActivity.createIntent(activity)
                } else {
                    throw UserNoAuthenticated(FavouriteProductsActivity.createIntent(activity))
                }
            }
        }
    }

    private fun manageFavouritePath(): Result<Intent> {
        return Result.success(FavouriteActivity.createIntent(activity))
    }

    @Suppress("ThrowsCount", "CyclomaticComplexMethod")
    private suspend fun manageNavigationToRayon(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                uri.pathSegments?.let { pathSegments ->
                    Timber.e(pathSegments.toString())
                    val universeId = pathSegments[1].toIntOrNull()
                    when (pathSegments.size) {
                        2 -> {
                            if (pathSegments[1] == PROMO) {
                                galleriesIntent()
                            } else {
                                fetchUniverse(universeId)
                            }
                        }

                        3 -> {
                            val rayonId = pathSegments[2].toIntOrNull()
                            if (universeId != null && rayonId != null) {
                                observeProductCategory(universeId, rayonId).await().let {
                                    ProductFamiliesActivity.createIntent(
                                        activity, universe = it.first, category = it.second,
                                    )
                                }
                            } else {
                                if (universeId != null) {
                                    getUniverseById(universeId).await().let {
                                        ProductShelvesActivity.createIntent(
                                            activity, it,
                                        )
                                    }
                                } else {
                                    throw UniverseNotFound()
                                }
                            }
                        }

                        4 -> {
                            val rayonId = pathSegments[2].toIntOrNull()
                            val familyId = pathSegments[3].toIntOrNull()
                            if (universeId != null && rayonId != null) {
                                observeProductCategory(universeId, rayonId).await().let {
                                    ProductFamiliesActivity.createIntent(
                                        activity,
                                        universe = it.first,
                                        category = it.second,
                                        familyId = familyId,
                                    )
                                }
                            } else {
                                fetchUniverse(universeId)
                            }
                        }

                        else -> {
                            throw UniverseNotFound()
                        }
                    }
                } ?: throw UniverseNotFound()
            }
        }
    }

    @SuppressLint("CheckResult")
    private suspend fun fetchUniverse(universeId: Int?): Intent {
        return withContext(backgroundDispatcher) {
            if (universeId != null) {
                getUniverseById(universeId).await().let {
                    ProductShelvesActivity.createIntent(activity, it)
                }
            } else {
                throw UniverseNotFound()
            }
        }
    }

    private suspend fun galleriesIntent(): Intent {
        return GalleriesActivity.createIntent(activity)
    }

    private fun getUniverseById(universeId: Int): Single<ProductCategory> {
        return productCategoryRepository.observeUniverses().flatMap {
            return@flatMap Observable.fromIterable(it)
        }.filter {
            it.id == universeId
        }.firstOrError().subscribeOn(Schedulers.io())
    }

    private fun observeProductCategory(
        universeId: Int,
        rayonId: Int,
    ): Single<Pair<ProductCategory, ProductCategory>> {
        return getUniverseById(universeId).flatMap { productCategory ->
            val univers = productCategory
            productCategoryRepository.observeCategories(productCategory).flatMap {
                Observable.fromIterable(it)
            }.filter {
                it.id == rayonId
            }.firstOrError().map {
                Pair(univers, it)
            }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
        }
    }

    private suspend fun manageRemainingItmCart(): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                syncer.clearData().await()
                ShoppingCartActivity.createIntent(activity)
            }
        }
    }

    private suspend fun shopIntent(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                uri.lastPathSegment?.let {
                    ShopActivity.createIntent(activity, it)
                } ?: throw IllegalArgumentException("Path shop null")
            }
        }
    }

    private fun shopPromotionIntent(): Result<Intent> {
        return Result.success(
            PromoShopActivity.createIntent(
                activity,
            ),
        )
    }

    private suspend fun accountManagement(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (!userSession.isSignedIn()) {
                    AccountActivity.createIntent(activity)
                } else {
                    uri.lastPathSegment?.let {
                        when (it) {
                            "mes-avantages" -> {
                                if (userProfile.hasLoyaltyCard()) {
                                    AccountAdvantagesActivity.createIntent(activity)
                                } else {
                                    AccountActivity.createIntent(activity)
                                }
                            }

                            "mes-courses" -> {
                                OrdersHistoryActivity.createIntent(
                                    activity,
                                )
                            }

                            "conso-mieux" -> {
                                AccountConsoMieuxActivity.createIntent(
                                    activity,
                                )
                            }

                            "mes-infos" -> {
                                AccountInfoActivity.createIntent(
                                    activity,
                                )
                            }

                            else -> {
                                AccountActivity.createIntent(activity)
                            }
                        }
                    } ?: kotlin.run {
                        AccountActivity.createIntent(activity)
                    }
                }
            }
        }
    }

    private suspend fun manageSignedInFeature(intent: Intent): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (userSession.isSignedIn()) {
                    intent
                } else {
                    throw UserNoAuthenticated(intent)
                }
            }
        }
    }

    @Suppress("TooGenericExceptionThrown")
    private suspend fun productDetailsIntent(
        uri: Uri,
        onErrorIntent: (Uri) -> Intent,
    ): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                val idProduct = uri.lastPathSegment
                idProduct?.let {
                    if (idProduct.contains("/")) {
                        throw Throwable("wrong IdProduct")
                    } else {
                        getProductDetailsInteractor.getProductById(
                            idProduct, isMarketPlace = isMarketPlaceContainMkp(uri),
                        ).map {
                            val productDetails = it.safeGet()
                            if (productDetails != null) {
                                ProductDetailsActivity.createIntent(
                                    activity, productDetails = productDetails,
                                )
                            } else {
                                onErrorIntent.invoke(uri)
                            }
                        }.onErrorReturn {
                            onErrorIntent.invoke(uri)
                        }
                    }.await()
                } ?: onErrorIntent.invoke(uri)
            }
        }
    }

    fun isMarketPlaceContainMkp(uri: Uri): Boolean {
        return uri.pathSegments.takeLast(2).firstOrNull() == "mkp"
    }

    private suspend fun prospectusIntent(uri: Uri): Result<Intent> =
        withContext(backgroundDispatcher) {
            val isHubRedirection =
                uri.lastPathSegment.orEmpty().contains(PROSPECTUS_PATH_SEGMENT, true)
            runSuspendCatching {
                userStoresManager.getStoreOrError().await().let { store ->
                    if (isHubRedirection) {
                        createProspectusHubIntent()
                    } else {
                        handleProspectusLink(
                            uri,
                            prospectusProviderUseCase.getProspectusSummaryList(
                                FeatureFlippingConfig.isProspectusIpaperEnabled(),
                            ).getOrDefault(
                                emptyList(),
                            ),
                        )
                    }
                }
            }.onFailure {
                exceptionReporter.reportException(
                    it,
                    "${this::class.java.simpleName} Prospectus deeplink error for uri: $uri",
                )
            }
        }

    private fun handleProspectusLink(
        uri: Uri,
        list: List<ProspectusSummary>,
    ): Intent {
        val id = uri.lastPathSegment?.toLong()
            ?: throw IllegalArgumentException("Id in deeplink prospectus is null")
        return list.findProspectus(id).let { prospectus ->
            FlutterProspectusActivity.createIntent(
                activity,
                prospectus.name,
                id,
            )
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
            SearchActivity.createIntent(
                activity,
                SearchActivity.DeepLinkOptions(it, filters, false),
            )
        } ?: throw IllegalArgumentException("keyword null")
    }

    private fun generateDetailsFallbackIntent(uri: Uri): Intent {
        val pathSegmentsList = uri.pathSegments
        val keywords = pathSegmentsList.getOrNull(1)?.replace("-", " ")
            ?: error("URI does not contain a valid keyword, keyword is null")

        return SearchActivity.createIntent(
            activity,
            SearchActivity.DeepLinkOptions(keywords, emptyList(), isProductNotFound = true),
        )
    }

    private suspend fun mobileLandingIntent(uri: Uri): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                MobileLandingActivity.createIntent(activity, uri.lastPathSegment ?: "")
            }
        }
    }

    @SuppressLint("CheckResult")
    private suspend fun storeDetailIntent(): Result<Intent> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                userStoresManager.getStoreOrError().await().let {
                    StoreDetailsActivityResultContract().createIntent(
                        activity,
                        StoreDetailsLauncherParams(StoreType.DRIVE, it),
                    )
                }
            }
        }
    }

    private suspend fun mapWebLinkIntent(uri: Uri): Result<Intent> {
        val path = uri.path
        return when {
            path == FEEDBACK_CALLBACK_PATH -> Result.success(CallbackActivity.createIntent(activity))
            path?.matches(WEB_ACCOUNT_MANAGEMENT.toRegex()) == true -> accountManagement(uri)
            path == HOME_PATH -> Result.success(HomeActivity.createIntent(activity))
            path?.matches(WEB_CART.toRegex()) == true -> Result.success(
                ShoppingCartActivity.createIntent(
                    activity,
                ),
            )

            path?.matches(DETAIL_PRODUCT_WEB_PATH.toRegex()) == true -> productDetailsIntent(
                uri = uri,
                onErrorIntent = { originUri -> generateDetailsFallbackIntent(originUri) },
            )

            path == WEB_PROSPECTUS_HUB -> Result.success(
                createProspectusHubIntent(),
            )

            path == STORE_DETAIL_WEB_PATH -> storeDetailIntent()
            path == SHOPS_PROMOS_PATH -> shopPromotionIntent()
            path?.matches(SHOPS_PATH_PATTERN.toRegex()) == true -> shopIntent(uri)
            path?.matches(SEARCH_PATH_PATTERN.toRegex()) == true -> runSuspendCatching {
                searchIntent(uri)
            }

            else -> Result.failure(UnknownAppLinkPath(uri))
        }
    }

    private fun createProspectusHubIntent() = ProspectusListActivity.createIntent(
        activity,
    )

    private fun Collection<ProspectusSummary>.findProspectus(id: Long) =
        first { prospectus -> prospectus.catalogId == id }
}

class UniverseNotFound : Throwable("Universe not found")
class UserNoAuthenticated(val intent: Intent) : Throwable("User not connected")
class UnknownAppLinkPath(uri: Uri) : Throwable("App link unknown $uri")
class UnknownDeepLinkPath(uri: Uri) : Throwable("Deep link unknown $uri")
class NullDeepLinkPath : Throwable("Deep link path null")
