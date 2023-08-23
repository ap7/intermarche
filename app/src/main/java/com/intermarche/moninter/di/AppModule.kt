package com.intermarche.moninter.di

import android.app.Application
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.gson.Gson
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.trackers.adjust.AdjustTagManager
import com.intermarche.moninter.analytics.trackers.contentsquare.ContentSquareTagManager
import com.intermarche.moninter.analytics.trackers.google.FireBaseTagManager
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager
import com.intermarche.moninter.app.AndroidNetworkInfoSource
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.app.data.ProductCategoryRefreshStrategy
import com.intermarche.moninter.app.data.SmartConsoRefreshStrategy
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.local.AndroidEncryptedSharedPreferences
import com.intermarche.moninter.data.local.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.management.CouponApi
import com.intermarche.moninter.data.network.account.management.NetworkAccountService
import com.intermarche.moninter.data.network.account.management.NetworkUserAddressesRepository
import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.coupon.NetworkCouponRepository
import com.intermarche.moninter.data.network.mkp.seller.offer.MkpSellerOfferRepository
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.delivery.DeliveryApi
import com.intermarche.moninter.data.network.store.delivery.NetworkDeliveryRepository
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.domain.DynamicPositionsRepository
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfoSource
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.SecuredSharedPref
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.domain.account.GetOptInsUseCase
import com.intermarche.moninter.domain.account.ManageAuthSuccessUseCase
import com.intermarche.moninter.domain.account.ManageIncompleteAccountUseCase
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.account.ResetPasswordUseCase
import com.intermarche.moninter.domain.account.SignOutUseCase
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.domain.account.address.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.domain.account.wallet.AccountWalletUseCase
import com.intermarche.moninter.domain.advantages.CustomOffersUseCase
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.advertisement.TensionCartUseCase
import com.intermarche.moninter.domain.bilanconso.AlternativesProductUseCase
import com.intermarche.moninter.domain.bilanconso.ProductsByScoreUseCase
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.cart.CartsStateUseCase
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.cart.SubstitutionUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.discount.GetUserDiscountCodesInteractor
import com.intermarche.moninter.domain.dmp.DmpTagUseCase
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.endcap.EndCapUseCase
import com.intermarche.moninter.domain.faq.FAQRepository
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.memo.UserMemoCrudUseCase
import com.intermarche.moninter.domain.games.GamesUseCase
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.home.TGTGRepository
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProductUseCase
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.landing.MobileLandingUseCase
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerEvaluationsUseCase
import com.intermarche.moninter.domain.notification.NotificationRepository
import com.intermarche.moninter.domain.onboarding.ActionOnAddToCartUseCase
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.marketplace.contact.MkpSellerContactUseCases
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.scan.QuickViewUseCase
import com.intermarche.moninter.domain.product.scan.ScanHistoryUseCase
import com.intermarche.moninter.domain.product.search.AutoCompleteUseCase
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.quickShopping.QuickShoppingUseCase
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.domain.remoteActions.RemoteActionUseCase
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.sav.SavService
import com.intermarche.moninter.domain.search.SuggestionsConfigRepository
import com.intermarche.moninter.domain.search.UserLastSearchQueriesRepository
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesUseCase
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryRepository
import com.intermarche.moninter.domain.store.prospectus.ProspectusProductsUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.domain.versionstatus.VersionStatusRepo
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.statup.RemoteConfigSyncer
import com.intermarche.moninter.statup.RemoteConfigSyncerStartWorker
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.AppVersionManager
import com.intermarche.moninter.system.AppVersionStatusManager
import com.intermarche.moninter.system.ApplicationInfo
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.system.UriToIntentMapperFactory
import com.intermarche.moninter.tools.ABTest
import com.intermarche.moninter.tools.analytics.TagTasks
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.AuthStateManager.Companion.AUTHSTATE_SHAREDPREF_KEY
import com.intermarche.moninter.tools.auth.ManageAuthUseCase
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.DidomiConsentManager
import com.intermarche.moninter.tools.environmentswitch.KeyEnvConfig
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.BarCodeViewModeSearchFactory
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModelFactory
import com.intermarche.moninter.ui.account.activation.EmailActivationViewModelFactory
import com.intermarche.moninter.ui.account.consomieux.AccountConsoMieuxViewModelFactory
import com.intermarche.moninter.ui.account.consomieux.BilanConsoReportsFragmentViewModelFactory
import com.intermarche.moninter.ui.account.consomieux.BilanConsoReportsViewModelFactory
import com.intermarche.moninter.ui.account.consomieux.BilanConsoSavingsViewModelFactory
import com.intermarche.moninter.ui.account.consomieux.BilanConsoSpendableViewModelFactory
import com.intermarche.moninter.ui.account.consomieux.bilanconso.AlternativesProductViewModelFactory
import com.intermarche.moninter.ui.account.consomieux.bilanconso.BilanConsoProductByScoreViewModelFactory
import com.intermarche.moninter.ui.account.faq.detail.AccountFAQDetailViewModelFactory
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQViewModelFactory
import com.intermarche.moninter.ui.account.games.GamesHubViewModelFactory
import com.intermarche.moninter.ui.account.games.instant.InstantGameViewModelFactory
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardViewModelFactory
import com.intermarche.moninter.ui.account.management.AccountConnectedViewModelFactory
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModelFactory
import com.intermarche.moninter.ui.account.management.AccountViewModelFactory
import com.intermarche.moninter.ui.account.management.ItmConnectViewModelFactory
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoViewModelFactory
import com.intermarche.moninter.ui.account.management.address.EditBillingAddressViewModelAssets
import com.intermarche.moninter.ui.account.management.address.EditShippingAddressAssets
import com.intermarche.moninter.ui.account.management.address.EditShippingAddressViewModelAsset
import com.intermarche.moninter.ui.account.management.deletion.AccountDeletionViewModelFactory
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesViewModelFactory
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsViewModelFactory
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenViewModelFactory
import com.intermarche.moninter.ui.account.management.preferences.NotificationsViewModelFactory
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterViewModelFactory
import com.intermarche.moninter.ui.account.management.smartconso.form.ConsoMieuxPrefsViewModelFactory
import com.intermarche.moninter.ui.account.management.smartconso.form.recap.ConsoMieuxRecapViewModelFactory
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingViewModelFactory
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireViewModelFactory
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoOptinViewModelFactory
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneViewModelFactory
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionViewModelFactory
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrdersHistoryViewModelFactory
import com.intermarche.moninter.ui.account.ordersList.v2.mkp.MkpHistoryViewModelFactory
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.TicketsHistoryViewModelFactory
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.details.TicketsDetailViewModelFactory
import com.intermarche.moninter.ui.account.resetPassword.PasswordResetRequestViewModelFactoryBuilder
import com.intermarche.moninter.ui.account.sav.AccountContactFormDetailsViewModelFactory
import com.intermarche.moninter.ui.account.sav.AccountSavContactFormThemesViewModelFactory
import com.intermarche.moninter.ui.account.sav.AccountSavThemesViewModelFactory
import com.intermarche.moninter.ui.account.sav.SendMessageViewModelFactory
import com.intermarche.moninter.ui.cart.ShoppingCartViewModelFactory
import com.intermarche.moninter.ui.cart.cartitemcomment.CartItemCommentViewModelFactory
import com.intermarche.moninter.ui.cart.recommendation.CartRecommendationViewModelFactory
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationUseCase
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationViewModelFactory
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictViewModelFactory
import com.intermarche.moninter.ui.communities.CommunitiesViewModelFactory
import com.intermarche.moninter.ui.communities.babies.CommunityBabyViewModelFactory
import com.intermarche.moninter.ui.communities.budget.CommunityBudgetViewModelFactory
import com.intermarche.moninter.ui.communities.families.CommunityFamilyViewModelFactory
import com.intermarche.moninter.ui.communities.families.attachment.CommunityFamilyAttachmentViewModelFactory
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogViewModelFactory
import com.intermarche.moninter.ui.favourite.FavouriteListCreationDialogViewModelFactory
import com.intermarche.moninter.ui.favourite.FavouriteListRenamingDialogViewModelFactory
import com.intermarche.moninter.ui.favourite.FavouriteListsViewModelFactory
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModelFactory
import com.intermarche.moninter.ui.favourite.FavouriteViewModelFactory
import com.intermarche.moninter.ui.favourite.memo.GroceryMemoViewModelViewModelFactory
import com.intermarche.moninter.ui.favourite.memo.MemoInputViewModelFactory
import com.intermarche.moninter.ui.favourite.memo.search.MemoSearchListViewModelFactory
import com.intermarche.moninter.ui.favourite.memo.search.MemoSearchViewModelFactory
import com.intermarche.moninter.ui.galleries.GalleriesViewModel.GalleriesViewModelFactory
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerEvaluationListViewModelFactoryBuilder
import com.intermarche.moninter.ui.mkp.selleroffer.products.MkpSellerListProductViewModelFactory
import com.intermarche.moninter.ui.mobileLanding.MobileLandingViewModelFactory
import com.intermarche.moninter.ui.notification.NotificationCenterViewModelFactory
import com.intermarche.moninter.ui.offers.CustomOfferProductsViewModelFactory
import com.intermarche.moninter.ui.offers.CustomOffersViewModelFactory
import com.intermarche.moninter.ui.onboarding.OnboardingViewModelFactory
import com.intermarche.moninter.ui.order.itm.OrderDetailViewModel
import com.intermarche.moninter.ui.order.local.LocalStorageDelegate
import com.intermarche.moninter.ui.order.local.LocalStorageDelegateImpl
import com.intermarche.moninter.ui.order.mkp.MKPOrderDetailViewModelFactoryBuilder
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactFormViewModelFactory
import com.intermarche.moninter.ui.pdmGenerator.PDMGeneratorViewModelFactory
import com.intermarche.moninter.ui.product.GaugeExplanationViewModelFactory
import com.intermarche.moninter.ui.product.InnitExplanationViewModelFactory
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationViewModelFactory
import com.intermarche.moninter.ui.product.details.PreferencesNutritionInnitListingViewModelFactory
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModelFactory
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.families.ProductListViewModelFamilyFactory
import com.intermarche.moninter.ui.product.shelves.ProductShelvesViewModelFactory
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModelFactory
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.ui.prospectus.prosprectusList.ProspectusListViewModelFactory
import com.intermarche.moninter.ui.quickShopping.QuickShoppingViewModelFactory
import com.intermarche.moninter.ui.recommendation.RecommendationListViewModelFactoryBuilder
import com.intermarche.moninter.ui.recommendation.RecommendationMainViewModelFactoryBuilder
import com.intermarche.moninter.ui.scan.ScanHistoryViewModelFactory
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModelFactory
import com.intermarche.moninter.ui.search.SearchViewModelFactory
import com.intermarche.moninter.ui.search.scanResult.ProductQuickViewViewModelFactory
import com.intermarche.moninter.ui.search.scanResult.ScanNoResultViewModelFactory
import com.intermarche.moninter.ui.splash.SplashViewModelFactory
import com.intermarche.moninter.ui.stickers.ShareStickersViewModelFactoryBuilder
import com.intermarche.moninter.ui.stickers.StickersViewModelFactoryBuilder
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.ChangeStoreManager
import com.intermarche.moninter.ui.store.ChangeStoreManagerImp
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.LocationProvider
import com.intermarche.moninter.ui.store.delivery.TimeSlotsViewModel
import com.intermarche.moninter.ui.store.details.StoreDetailUiMapper
import com.intermarche.moninter.ui.store.details.StoreDetailUiMapperImpl
import com.intermarche.moninter.ui.store.details.StoreDetailViewModelFactory
import com.intermarche.moninter.ui.store.details.legacy.StoreDetailViewModelFactoryLegacy
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordViewModelFactory
import com.intermarche.moninter.ui.store.shop.ProductListViewModelShopFactory
import com.intermarche.moninter.ui.store.shop.ShopViewModelFactory
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogViewModelFactory
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreUiMapper
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreUiMapperImp
import com.intermarche.moninter.ui.substitution.SubstitutionViewModelFactory
import com.intermarche.moninter.ui.tagdebug.TagDebugDetailViewModelFactory
import com.intermarche.moninter.ui.tagdebug.TagDebugViewModelFactory
import com.intermarche.moninter.ui.tos.TosViewModelFactory
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.intermarche.moninter.ui.wine.WineProviderMatcha
import com.intermarche.moninter.ui.wine.matcha.configuration.MatchaRemoteConfigRepository
import com.intermarche.moninter.utils.HighlightUtils
import com.intermarche.moninter.utils.connectivityManager
import com.intermarche.moninter.utils.countryLocale
import dagger.Module
import dagger.Provides
import io.didomi.sdk.Didomi
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.AuthorizationService
import java.util.Locale
import javax.inject.Singleton

@Module(includes = [CoroutineDispatcherModule::class])
class AppModule(private val application: Application) {

    @Provides
    @Singleton
    fun provideContext(): Context = application

    @Provides
    @Singleton
    fun provideApplication(): Application = application

    @Provides
    fun provideLocale(): Locale = countryLocale

    @Provides
    fun provideKeyEnvConfig(): KeyEnvConfig =
        LocalEnvironmentSwitch.selectedEnvironment().keyEnvConfig

    @Provides
    @Singleton
    fun provideProdErrorReporter(): ExceptionReporter {
        return CrashlyticsExceptionReporter()
    }

    @Provides
    @Singleton
    fun provideStringResource(context: Context): AndroidResources = AndroidResources(context)

    @Provides
    fun provideFormCountries(context: Context): List<Country> {
        return context.resources.getStringArray(R.array.country_code)
            .zip(context.resources.getStringArray(R.array.countries)) { code, label ->
                Country(
                    code,
                    label,
                )
            }
    }

    @Provides
    fun provideFormGenders(context: Context): List<Gender> {
        return context.resources.getIntArray(R.array.genders_code)
            .zip(context.resources.getStringArray(R.array.genders_label)) { code, label ->
                Gender(
                    code,
                    label,
                )
            }
    }

    @Provides
    fun provideNetworkInfoSource(context: Context): NetworkInfoSource {
        return AndroidNetworkInfoSource(context.connectivityManager)
    }

    @Provides
    @Singleton
    fun provideNetworkInfo(source: NetworkInfoSource): NetworkInfoStream = NetworkInfoStream(source)

    @Provides
    @Singleton
    fun provideApplicationInfos(context: Context): ApplicationInfo = ApplicationInfo(context)

    @Provides
    @Singleton
    fun provideFusedLocation(context: Context): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @Provides
    @Singleton
    fun provideLocationProvider(
        fusedLocationProviderClient: FusedLocationProviderClient,
        context: Context,
    ): LocationProvider =
        AndroidLocationProvider(client = fusedLocationProviderClient, context = context)

    @Provides
    @Singleton
    fun provideHighlightUtils(
        isHighlightShownUseCase: IsHighlightShownUseCase,
        actionOnAddToCartUseCase: ActionOnAddToCartUseCase,
        context: Context,
    ): HighlightUtils = HighlightUtils(isHighlightShownUseCase, actionOnAddToCartUseCase, context)

    @Provides
    @Singleton
    fun provideLocationSource(
        context: Context,
        locationProvider: LocationProvider,
    ): LocationSource = AndroidLocationSource(context, locationProvider)

    @Provides
    @Singleton
    fun providePlacesClient(context: Context): PlacesClient {
        Places.initialize(context.applicationContext, BuildConfig.GOOGLE_PLACES_KEY)
        return Places.createClient(context)
    }

    @Provides
    @Singleton
    fun provideGooglePlaces(
        context: Context,
    ): PlaceSearch = GooglePlaceSearch(
        geocoder = Geocoder(context, countryLocale),
        client = (application as MonInterApplication).placesClient,
    )

    @Provides
    @Singleton
    fun providePreferencesStorage(context: Context): PreferencesStorage {
        return AndroidSharedPreferencesStorage(context)
    }

    @Provides
    @Singleton
    fun provideSecuredSharedPref(
        context: Context,
        exceptionReporter: ExceptionReporter,
    ): SecuredSharedPref {
        return AndroidEncryptedSharedPreferences(
            context,
            exceptionReporter,
            AUTHSTATE_SHAREDPREF_KEY,
        )
    }

    @Provides
    @Singleton
    fun provideLocalPreferences(preferencesStorage: PreferencesStorage): LocalPreferences {
        return IntermarcheLocalPreferences(preferencesStorage)
    }

    @Provides
    @Singleton
    fun provideOnlinePreferences(
        preferencesStorage: PreferencesStorage,
        gson: Gson,
        exceptionReporter: ExceptionReporter,
    ): OnlinePreferences {
        return IntermarcheOnlinePreferences(preferencesStorage, gson, exceptionReporter)
    }

    @Provides
    @Singleton
    fun provideUserProfile(
        localPreferences: LocalPreferences,
        onlinePreferences: OnlinePreferences,
    ): UserProfile {
        return IntermarcheUserProfile(localPreferences, onlinePreferences)
    }

    @Provides
    fun provideAccountService(
        accountApi: AccountApi,
        onlinePreferences: OnlinePreferences,
        userLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor,
        genders: List<Gender>,
        countries: List<Country>,
        gson: Gson,
    ): AccountService {
        return NetworkAccountService(
            accountApi,
            onlinePreferences,
            userLoyaltyStoreInteractor,
            genders,
            countries,
            gson,
        )
    }

    @Provides
    @Singleton
    fun provideCouponRepository(couponApi: CouponApi): CouponRepository {
        return NetworkCouponRepository(couponApi)
    }

    @Provides
    @Singleton
    fun provideFullScreenLoyaltyViewModelFactory(
        useCase: AccountAdvantagesUseCase,
        userProfile: UserProfile,
    ): FullScreenLoyaltyCardViewModelFactory {
        return FullScreenLoyaltyCardViewModelFactory(useCase, userProfile)
    }

    @Provides
    @Singleton
    fun provideUserAddressesRepository(
        accountApi: AccountApi,
        storeApi: StoreApi,
        geolocationApi: GeolocationApi,
        countries: List<Country>,
        onlinePreferences: OnlinePreferences,
    ): UserAddressesRepository {
        return NetworkUserAddressesRepository(
            accountApi,
            storeApi,
            geolocationApi,
            countries,
            onlinePreferences,
        )
    }

    @Provides
    @Singleton
    fun provideDeliveryRepository(
        api: DeliveryApi,
    ): DeliveryRepository {
        return NetworkDeliveryRepository(api)
    }

    @Suppress("LongParameterList")
    @Provides
    fun provideSearchViewModelFactory(
        networkInfoStream: NetworkInfoStream,
        productSearchRepository: ProductSearchRepository,
        shoppingCart: ShoppingCart,
        storesManager: UserStoresManager,
        locale: Locale,
        resources: AndroidResources,
        exceptionReporter: ExceptionReporter,
        userSession: UserSession,
        tagContext: TagContext,
        homeGalleriesInteractor: GetHomeGalleriesInteractor,
        luckyCartUseCase: LuckyCartUseCase,
        retailMediaUseCase: RetailMediaUseCase,
        localPreferences: LocalPreferences,
        onlinePreferences: OnlinePreferences,
        tagManager: TagManager,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        cartsStateUseCase: CartsStateUseCase,
        getShopUseCase: GetShopUseCase,
        consentManager: ConsentManager,
    ): SearchViewModelFactory {
        return SearchViewModelFactory(
            networkInfoStream,
            productSearchRepository,
            shoppingCart,
            storesManager,
            locale,
            resources,
            exceptionReporter,
            userSession,
            tagContext = tagContext,
            getHomeGalleriesInteractor = homeGalleriesInteractor,
            luckyCartUseCase = luckyCartUseCase,
            retailMediaUseCase = retailMediaUseCase,
            localPreferences = localPreferences,
            onlinePreferences = onlinePreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            cartsStateUseCase = cartsStateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    fun provideShoppingCartViewModelFactory(
        userProfile: UserProfile,
        userSession: UserSession,
        getDeliveriesUseCase: GetDeliveriesUseCase,
        storesManager: UserStoresManager,
        recommendationUseCase: RecommendationUseCase,
        freeShippingConditionUseCase: FreeShippingConditionUseCase,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        advertisingUseCase: TensionCartUseCase,
        shoppingCartsUseCase: ShoppingCartsUseCase,
        checkoutAuthenticationUseCase: CheckoutAuthenticationUseCase,
        tagManager: TagManager,
        tagContext: TagContext,
        consentManager: ConsentManager,
    ): ShoppingCartViewModelFactory {
        return ShoppingCartViewModelFactory(
            userProfile = userProfile,
            userSession = userSession,
            userStoresManager = storesManager,
            deliveriesUseCase = getDeliveriesUseCase,
            recommendationUseCase = recommendationUseCase,
            freeShippingConditionUseCase = freeShippingConditionUseCase,
            quantityUpdateUseCase = quantityUpdateUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
            advertisingUseCase = advertisingUseCase,
            checkoutAuthenticationUseCase = checkoutAuthenticationUseCase,
            tagManager = tagManager,
            tagContext = tagContext,
            consentManager = consentManager,
        )
    }

    @Provides
    fun provideOrderDetailViewModel(
        itmOrdersUseCase: ItmOrdersUseCase,
        userStoresManager: UserStoresManager,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        localStorageDelegate: LocalStorageDelegate,
    ): OrderDetailViewModel {
        return OrderDetailViewModel(
            itmOrdersUseCase = itmOrdersUseCase,
            userStoresManager = userStoresManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            localStorageDelegate = localStorageDelegate,
        )
    }

    @Provides
    @Suppress("LongParameterList")
    fun provideAccountViewModelFactory(
        userSession: UserSession,
        userProfile: UserProfile,
        storesManager: UserStoresManager,
        syncAccountInteractor: SyncAccountInteractor,
        appAuthConfiguration: AppAuthConfiguration,
        luckyCartUseCase: LuckyCartUseCase,
        signOutUseCase: SignOutUseCase,
        tagManager: TagManager,
    ): AccountViewModelFactory {
        return AccountViewModelFactory(
            userSession = userSession,
            userProfile = userProfile,
            storesManager = storesManager,
            syncAccountInteractor = syncAccountInteractor,
            appAuthConfiguration = appAuthConfiguration,
            luckyCartUseCase = luckyCartUseCase,
            signOutUseCase = signOutUseCase,
            tagManager = tagManager,
        )
    }

    @Provides
    @Singleton
    fun provideAccountSavThemesViewModelFactory(savRepository: SavRepository): AccountSavThemesViewModelFactory =
        AccountSavThemesViewModelFactory(savRepository)

    @Provides
    @Singleton
    fun provideUniversesViewModelFactory(
        usecase: GetUniversesUseCase,
        getDynamicUiUseCase: GetDynamicUiUseCase,
    ): ProductUniversesViewModelFactory {
        return ProductUniversesViewModelFactory(
            usecase,
            getDynamicUiUseCase,
        )
    }

    @Provides
    fun provideProductCategoryRefreshStrategy(
        repository: ProductCategoryRepository,
        storesManager: UserStoresManager,
    ): ProductCategoryRefreshStrategy {
        return ProductCategoryRefreshStrategy(repository, storesManager)
    }

    @Provides
    @Singleton
    fun provideSmartConsoRefreshStrategy(
        smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
        smartConsoPreferencesQuestionnaireRepository: SmartConsoPreferencesQuestionnaireRepository,
        userProfile: UserProfile,
    ) = SmartConsoRefreshStrategy(
        smartConsoPreferencesRepository,
        smartConsoPreferencesQuestionnaireRepository,
        userProfile,
    )

    @Provides
    fun provideProductShelvesViewModelFactory(
        productCategoryRepository: ProductCategoryRepository,
    ): ProductShelvesViewModelFactory {
        return ProductShelvesViewModelFactory(productCategoryRepository)
    }

    @Provides
    fun provideShoppingCartToolbarViewModelFactory(
        storesManager: UserStoresManager,
        cartsStateUseCase: CartsStateUseCase,
    ): ShoppingCartToolbarViewModelFactory {
        return ShoppingCartToolbarViewModelFactory(storesManager, cartsStateUseCase)
    }

    @Provides
    fun provideProductFamiliesViewModel(
        productCategoryRepository: ProductCategoryRepository,
        shoppingCart: ShoppingCart,
        storesManager: UserStoresManager,
        tagContext: TagContext,
        retailMediaUseCase: RetailMediaUseCase,
        onlinePreferences: OnlinePreferences,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): ProductFamiliesViewModel {
        return ProductFamiliesViewModel(
            productCategoryRepository,
            shoppingCart,
            storesManager,
            tagContext = tagContext,
            retailMediaUseCase = retailMediaUseCase,
            onlinePreferences = onlinePreferences,
            quantityUpdateUseCase = quantityUpdateUseCase,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    fun provideProductListViewModelFamilyFactory(
        productSearchRepository: ProductSearchRepository,
        shoppingCart: ShoppingCart,
        locale: Locale,
        storesManager: UserStoresManager,
        resources: AndroidResources,
        exceptionReporter: ExceptionReporter,
        userSession: UserSession,
        tagContext: TagContext,
        luckyCartUseCase: LuckyCartUseCase,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        localPreferences: LocalPreferences,
        tagManager: TagManager,
        getShopUseCase: GetShopUseCase,
        consentManager: ConsentManager,
        endCapUseCase: EndCapUseCase,
        winePartnerProvider: WinePartnerProvider,
    ): ProductListViewModelFamilyFactory {
        return ProductListViewModelFamilyFactory(
            productSearchRepository = productSearchRepository,
            shoppingCart = shoppingCart,
            locale = locale,
            storesManager = storesManager,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            luckyCartUseCase = luckyCartUseCase,
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
            endCapUseCase = endCapUseCase,
            winePartnerProvider = winePartnerProvider,
        )
    }

    @Singleton
    @Provides
    fun provideAuthAppConfiguration(): AppAuthConfiguration {
        return AppAuthConfiguration.DEFAULT
    }

    @Singleton
    @Provides
    fun provideAuthorizationService(
        context: Context,
        authConfiguration: AppAuthConfiguration,
    ): AuthorizationService {
        return AuthorizationService(context, authConfiguration)
    }

    @Provides
    fun provideItmConnectViewModelFactory(
        manageAuthUseCase: ManageAuthUseCase,
        authStateManager: AuthStateManager,
        authorizationService: AuthorizationService,
        exceptionReporter: ExceptionReporter,
        mergeCartsOnAuthUseCase: MergeCartsOnAuthUseCase,
        manageAuthSuccessUseCase: ManageAuthSuccessUseCase,
        onlinePreferences: OnlinePreferences,
        tagManager: TagManager,
    ): ItmConnectViewModelFactory {
        return ItmConnectViewModelFactory(
            manageAuthUseCase = manageAuthUseCase,
            authStateManager = authStateManager,
            authorizationService = authorizationService,
            crashlyticsExceptionReporter = exceptionReporter,
            mergeCartsOnAuthUseCase = mergeCartsOnAuthUseCase,
            manageAuthSuccessUseCase = manageAuthSuccessUseCase,
            onlinePreferences = onlinePreferences,
            tagManager = tagManager,
        )
    }

    @Provides
    @Singleton
    fun provideRemoteConfigSyncer(
        featureFlippingRepository: FeatureFlippingRepository,
        getRemoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
    ): RemoteConfigSyncer {
        return RemoteConfigSyncer(
            featureFlippingRepository = featureFlippingRepository,
            getRemoteOrderStatusConfigUseCase = getRemoteOrderStatusConfigUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideRemoteConfigSyncerStartWorker(
        remoteConfigContract: RemoteConfigContract,
        remoteConfigSyncer: RemoteConfigSyncer,
        exceptionReporter: ExceptionReporter,
    ): RemoteConfigSyncerStartWorker {
        return RemoteConfigSyncerStartWorker(
            remoteConfigContract = remoteConfigContract,
            remoteConfigSyncer = remoteConfigSyncer,
            exceptionReporter = exceptionReporter,
        )
    }

    @Provides
    @Singleton
    fun provideSplashViewModelFactory(
        appVersionManager: AppVersionManager,
        appVersionStatusManager: AppVersionStatusManager,
        userProfile: UserProfile,
        remoteOnboardingTemplatesUseCase: GetRemoteOnboardingTemplatesUseCase,
        remoteConfigContract: RemoteConfigContract,
        isFreshVisitorUseCase: IsFreshVisitorUseCase,
        remoteConfigSyncer: RemoteConfigSyncer,
    ): SplashViewModelFactory {
        return SplashViewModelFactory(
            appVersionManager = appVersionManager,
            userProfile = userProfile,
            remoteOnboardingTemplatesUseCase = remoteOnboardingTemplatesUseCase,
            appVersionStatusManager = appVersionStatusManager,
            remoteConfigContract = remoteConfigContract,
            isFreshVisitorUseCase = isFreshVisitorUseCase,
            remoteConfigSyncer = remoteConfigSyncer,
        )
    }

    @Provides
    fun provideAppVersionManager(
        repository: AppVersioningRepository,
        applicationInfo: ApplicationInfo,
    ): AppVersionManager {
        return AppVersionManager(
            repository = repository,
            applicationInfo = applicationInfo,
        )
    }

    @Provides
    fun provideTimeSlotsViewModel(
        storeRepository: StoreRepository,
        storesManager: UserStoresManager,
    ): TimeSlotsViewModel {
        return TimeSlotsViewModel(storeRepository, storesManager)
    }

    @Provides
    fun provideCheckoutAuthenticationViewModelFactory(
        checkoutAuthenticationUseCase: CheckoutAuthenticationUseCase,
    ): CheckoutAuthenticationViewModelFactory {
        return CheckoutAuthenticationViewModelFactory(checkoutAuthenticationUseCase)
    }

    @Provides
    @Singleton
    fun provideEditShippingAddressViewModelFactory(
        countries: List<Country>,
        upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
        editShippingAddressUseCase: EditShippingAddressUseCase,
        userAddressesRepository: UserAddressesRepository,
    ): EditShippingAddressAssets {
        return EditShippingAddressAssets(
            countries,
            upsertShippingAddressInteractor,
            editShippingAddressUseCase,
            userAddressesRepository,
        )
    }

    @Provides
    @Singleton
    fun provideNewEditShippingAddressViewModelFactory(
        editShippingAddressUseCase: EditShippingAddressUseCase,
        tagManager: TagManager,
    ) = EditShippingAddressViewModelAsset(editShippingAddressUseCase, tagManager)

    @Provides
    @Singleton
    fun provideEditBillingAddressViewModelFactory(
        countries: List<Country>,
        updateInteractor: UpdateUserBillingAddressInteractor,
    ): EditBillingAddressViewModelAssets {
        return EditBillingAddressViewModelAssets(countries, updateInteractor)
    }

    @Provides
    @Singleton
    @Suppress("LongParameterList")
    fun provideStoreDetailViewModelSupplier(
        locationSource: LocationSource,
        storesManager: UserStoresManager,
        userProfile: UserProfile,
        syncAccountInteractor: SyncAccountInteractor,
        saveDriveStore: SaveUserDriveStoreInteractor,
        saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
        gasStationUseCase: GasStationUseCase,
        storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
        tagContext: TagContext,
        shoppingCart: ShoppingCart,
        usualProductsRepository: ProductSearchRepository,
        tagManager: TagManager,
    ): StoreDetailViewModelFactoryLegacy {
        return StoreDetailViewModelFactoryLegacy(
            locationSource,
            storesManager,
            userProfile,
            syncAccountInteractor,
            saveDriveStore,
            saveLoyaltyStore,
            gasStationUseCase,
            storeNextTimeSlotInteractor,
            tagContext,
            shoppingCart,
            usualProductsRepository,
            tagManager = tagManager,
        )
    }

    @Provides
    fun provideAccountOrdersViewModelFactory(
        resources: AndroidResources,
        context: Context,
        itmOrdersUseCase: ItmOrdersUseCase,
        remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
    ) = AccountOrdersViewModelFactory(
        resources,
        context,
        itmOrdersUseCase,
        remoteOrderStatusConfigUseCase,
    )

    @Provides
    @Singleton
    fun provideNotificationManagerWrapper(application: Application): MobileNotificationsManager {
        return MobileNotificationsManager(application)
    }

    @Provides
    @Singleton
    fun provideNotificationsViewModelFactory(
        getOptInsUseCase: GetOptInsUseCase,
        updateOptInsUseCase: UpdateOptInsUseCase,
        notificationManager: MobileNotificationsManager,
        tagManager: TagManager,
    ): NotificationsViewModelFactory {
        return NotificationsViewModelFactory(
            getOptInsUseCase,
            updateOptInsUseCase,
            notificationManager,
            tagManager,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    fun provideFavouriteProductsViewModelFactory(
        resources: AndroidResources,
        context: Context,
        userProfile: UserProfile,
        userSession: UserSession,
        shoppingCart: ShoppingCart,
        storesManager: UserStoresManager,
        productCategoryRepository: ProductCategoryRepository,
        usualProductsRepository: ProductSearchRepository,
        productLocalPreferences: ProductLocalPreferences,
        favouriteListsRepository: FavouriteListsRepository,
        tagContext: TagContext,
        tagManager: TagManager,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): FavouriteProductsViewModelFactory {
        return FavouriteProductsViewModelFactory(
            resources = resources,
            context = context,
            userProfile = userProfile,
            userSession = userSession,
            storesManager = storesManager,
            shoppingCart = shoppingCart,
            quantityUpdateUseCase = quantityUpdateUseCase,
            productCategoryRepository = productCategoryRepository,
            usualProductsRepository = usualProductsRepository,
            productLocalPreferences = productLocalPreferences,
            favouriteListsRepository = favouriteListsRepository,
            tagContext = tagContext,
            tagManager = tagManager,
        )
    }

    @Provides
    fun provideFavouriteViewModelFactory(
        storesManager: UserStoresManager,
        userSession: UserSession,
    ): FavouriteViewModelFactory {
        return FavouriteViewModelFactory(storesManager = storesManager, userSession = userSession)
    }

    @Provides
    fun provideFavouriteListsViewModelFactory(favouriteListsRepository: FavouriteListsRepository): FavouriteListsViewModelFactory {
        return FavouriteListsViewModelFactory(favouriteListsRepository)
    }

    @Provides
    fun provideChooseBetweenShoppingListsDialogViewModelFactory(
        favouriteListsRepository: FavouriteListsRepository,
    ): ChooseBetweenShoppingListsDialogViewModelFactory {
        return ChooseBetweenShoppingListsDialogViewModelFactory(favouriteListsRepository)
    }

    @Provides
    fun provideScoreFormViewModelFactory(
        smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
        questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
        userProfile: UserProfile,
        smartConsoPreferencesUseCase: SmartConsoPreferencesUseCase,
    ): SmartConsoPreferencesQuestionnaireViewModelFactory {
        return SmartConsoPreferencesQuestionnaireViewModelFactory(
            smartConsoPreferencesRepository,
            userProfile,
            questionnairePreferencesRepository,
            smartConsoPreferencesUseCase,
        )
    }

    @Provides
    fun provideConsoMieuxFormPrefsViewModelFactory(
        smartConsoPreferencesUseCase: SmartConsoPreferencesUseCase,
        tagManager: TagManager,
        now: Now,
    ): ConsoMieuxPrefsViewModelFactory {
        return ConsoMieuxPrefsViewModelFactory(
            smartConsoPreferencesUseCase,
            tagManager,
            now,
        )
    }

    @Provides
    fun provideConsoMieuxRecapPrefsViewModelFactory(
        smartConsoPreferencesUseCase: SmartConsoPreferencesUseCase,
        updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    ): ConsoMieuxRecapViewModelFactory {
        return ConsoMieuxRecapViewModelFactory(
            smartConsoPreferencesUseCase,
            updateAccountInformationsUseCase,
        )
    }

    @Provides
    fun provideSmartConsoOnBoardingViewModelFactory(
        onlinePreferences: OnlinePreferences,
        smartConsoPreferencesQuestionnaireRepository: SmartConsoPreferencesQuestionnaireRepository,
    ): SmartConsoOnBoardingViewModelFactory {
        return SmartConsoOnBoardingViewModelFactory(
            onlinePreferences,
            smartConsoPreferencesQuestionnaireRepository,
        )
    }

    @Provides
    fun provideSmartConsoFilterViewModelFactory(): SmartConsoQuestionsFilterViewModelFactory {
        return SmartConsoQuestionsFilterViewModelFactory()
    }

    @Provides
    fun provideFavouriteListCreationDialogViewModelFactory(
        favouriteListsRepository: FavouriteListsRepository,
    ): FavouriteListCreationDialogViewModelFactory {
        return FavouriteListCreationDialogViewModelFactory(favouriteListsRepository)
    }

    @Provides
    fun provideFavouriteListRenamingDialogViewModelFactory(
        favouriteListsRepository: FavouriteListsRepository,
    ): FavouriteListRenamingDialogViewModelFactory {
        return FavouriteListRenamingDialogViewModelFactory(favouriteListsRepository)
    }

    @Provides
    fun provideSubstitutionViewModelFactory(
        resources: AndroidResources,
        shoppingCart: ShoppingCart,
        productCategoryRepository: ProductCategoryRepository,
        substitutionUseCase: SubstitutionUseCase,
    ): SubstitutionViewModelFactory {
        return SubstitutionViewModelFactory(
            resources = resources,
            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            substitutionUseCase = substitutionUseCase,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    fun provideShopViewModelFactory(
        prospectusUseCase: ProspectusProviderUseCase,
        getShopUseCase: GetShopUseCase,
        storesManager: UserStoresManager,
        luckyCartUseCase: LuckyCartUseCase,
        tagContext: TagContext,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        retailMediaUseCase: RetailMediaUseCase,
        consentManager: ConsentManager,
    ): ShopViewModelFactory {
        return ShopViewModelFactory(
            prospectusUseCase = prospectusUseCase,
            getShopUseCase = getShopUseCase,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            tagContext = tagContext,
            quantityUpdateUseCase = quantityUpdateUseCase,
            retailMediaUseCase = retailMediaUseCase,
            consentManager = consentManager,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    @Singleton
    fun provideProductListViewModelShopFactory(
        shopRepository: ShopRepository,
        shoppingCart: ShoppingCart,
        locale: Locale,
        resources: AndroidResources,
        exceptionReporter: ExceptionReporter,
        userSession: UserSession,
        tagContext: TagContext,
        storesManager: UserStoresManager,
        luckyCartUseCase: LuckyCartUseCase,
        localPreferences: LocalPreferences,
        tagManager: TagManager,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        getShopUseCase: GetShopUseCase,
        consentManager: ConsentManager,
        winePartnerProvider: WinePartnerProvider,
    ): ProductListViewModelShopFactory {
        return ProductListViewModelShopFactory(
            shopRepository = shopRepository,
            shoppingCart = shoppingCart,
            locale = locale,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            luckyCartUseCase = luckyCartUseCase,
            storesManager = storesManager,
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
            winePartnerProvider = winePartnerProvider,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    @Singleton
    fun provideMemoSearchListViewModelFactory(
        productSearchRepository: ProductSearchRepository,
        shoppingCart: ShoppingCart,
        locale: Locale,
        resources: AndroidResources,
        exceptionReporter: ExceptionReporter,
        userSession: UserSession,
        tagContext: TagContext,
        storesManager: UserStoresManager,
        luckyCartUseCase: LuckyCartUseCase,
        localPreferences: LocalPreferences,
        tagManager: TagManager,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        getShopUseCase: GetShopUseCase,
        consentManager: ConsentManager,
    ): MemoSearchListViewModelFactory {
        return MemoSearchListViewModelFactory(
            productSearchRepository,
            shoppingCart,
            locale,
            resources,
            exceptionReporter,
            userSession,
            tagContext,
            storesManager,
            luckyCartUseCase = luckyCartUseCase,
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
        )
    }

    @Provides
    @Singleton
    fun provideMemoSearchViewModelFactory(
        quantityUpdateUseCase: QuantityUpdateUseCase,
        tagContext: TagContext,
    ): MemoSearchViewModelFactory {
        return MemoSearchViewModelFactory(quantityUpdateUseCase, tagContext)
    }

    @Provides
    fun provideScanHistoryViewModelFactory(
        useCase: ScanHistoryUseCase,
        shoppingCart: ShoppingCart,
        resources: AndroidResources,
        userSession: UserSession,
        tagContext: TagContext,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): ScanHistoryViewModelFactory {
        return ScanHistoryViewModelFactory(
            useCase,
            shoppingCart,
            resources,
            userSession,
            tagContext,
            quantityUpdateUseCase,
        )
    }

    @Provides
    fun provideQuickShoppingViewModelFactory(
        useCase: QuickShoppingUseCase,
        shoppingCart: ShoppingCart,
        resources: AndroidResources,
        userSession: UserSession,
        tagContext: TagContext,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): QuickShoppingViewModelFactory {
        return QuickShoppingViewModelFactory(
            useCase,
            shoppingCart,
            resources,
            userSession,
            tagContext,
            quantityUpdateUseCase,
        )
    }

    @Provides
    fun provideProductAlternativesViewModelFactory(
        useCase: AlternativesProductUseCase,
        shoppingCart: ShoppingCart,
        resources: AndroidResources,
        userSession: UserSession,
        tagContext: TagContext,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): AlternativesProductViewModelFactory {
        return AlternativesProductViewModelFactory(
            useCase,
            shoppingCart,
            resources,
            userSession,
            quantityUpdateUseCase,
            tagContext,
        )
    }

    @Provides
    fun provideProductsByScoreViewModelFactory(
        useCase: ProductsByScoreUseCase,
        resources: AndroidResources,
        userSession: UserSession,
        tagContext: TagContext,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): BilanConsoProductByScoreViewModelFactory {
        return BilanConsoProductByScoreViewModelFactory(
            useCase,
            resources,
            userSession,
            tagContext,
            quantityUpdateUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideRequestCellPhoneViewModelFactory(
        updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    ): RequestCellPhoneViewModelFactory {
        return RequestCellPhoneViewModelFactory(updateAccountInformationsUseCase)
    }

    @Provides
    @Singleton
    fun provideOnboardingViewModelFactory(
        isFreshVisitorUseCase: IsFreshVisitorUseCase,
        userProfile: UserProfile,
    ) = OnboardingViewModelFactory(isFreshVisitorUseCase, userProfile)

    @Provides
    @Singleton
    fun provideStorePasswordViewModelFactory(
        saveDriveStore: SaveUserDriveStoreInteractor,
        localPreferences: LocalPreferences,
        storeRepository: StoreRepository,
    ): PrivateStorePasswordViewModelFactory {
        return PrivateStorePasswordViewModelFactory(
            saveDriveStore,
            localPreferences,
            storeRepository,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    @Singleton
    fun provideProductDetailsViewModelFactory(
        storesManager: UserStoresManager,
        shoppingCart: ShoppingCart,
        productDetailsInteractor: GetProductDetailsInteractor,
        androidResources: AndroidResources,
        userSession: UserSession,
        scoreLevelsRepository: ScoreLevelsRepository,
        dynamicPositionsRepository: DynamicPositionsRepository,
        mobileLandingUsecase: MobileLandingUseCase,
        now: Now,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): ProductDetailsViewModelFactory {
        return ProductDetailsViewModelFactory(
            storesManager,
            shoppingCart,
            resources = androidResources,
            productDetailsInteractor = productDetailsInteractor,
            userSession = userSession,
            scoreLevelsRepository = scoreLevelsRepository,
            dynamicPositionsRepository = dynamicPositionsRepository,
            mobileLandingUseCase = mobileLandingUsecase,
            now = now,
            quantityUpdateUseCase = quantityUpdateUseCase,
        )
    }

    @Provides
    fun provideScanResultViewModelFactory(
        storesManager: UserStoresManager,
        shoppingCart: ShoppingCart,
        userSession: UserSession,
        tagContext: TagContext,
        resources: AndroidResources,
        quickViewUseCase: QuickViewUseCase,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): ProductQuickViewViewModelFactory {
        return ProductQuickViewViewModelFactory(
            storesManager,
            shoppingCart,
            userSession,
            tagContext,
            resources,
            quickViewUseCase,
            quantityUpdateUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideScanNoResultViewModelFactory(): ScanNoResultViewModelFactory {
        return ScanNoResultViewModelFactory()
    }

    @Provides
    @Singleton
    fun provideAccountFAQViewModelFactory(faqRepo: FAQRepository): AccountFAQViewModelFactory {
        return AccountFAQViewModelFactory(faqRepo)
    }

    @Provides
    @Singleton
    fun provideMobileLandingViewModelFactory(mobileLandingUsecase: MobileLandingUseCase): MobileLandingViewModelFactory {
        return MobileLandingViewModelFactory(mobileLandingUsecase)
    }

    @Provides
    @Singleton
    fun provideAccountFAQDetailViewModelFactory(): AccountFAQDetailViewModelFactory {
        return AccountFAQDetailViewModelFactory()
    }

    @Provides
    @Singleton
    fun provideAdditivesExplanationViewModelFactory(
        scoreLevelsRepository: ScoreLevelsRepository,
        getProductDetailsInteractor: GetProductDetailsInteractor,
    ): ProductAdditivesExplanationViewModelFactory {
        return ProductAdditivesExplanationViewModelFactory(
            scoreLevelsRepository,
            getProductDetailsInteractor,
        )
    }

    @Provides
    @Singleton
    fun provideChooseBetweenStoresDialogViewModelFactory(
        saveDriveStoreInteractor: SaveUserDriveStoreInteractor,
        userProfile: UserProfile,
        usualProductsRepository: ProductSearchRepository,
    ): ChooseBetweenStoresDialogViewModelFactory {
        return ChooseBetweenStoresDialogViewModelFactory(
            saveDriveStoreInteractor,
            userProfile,
            usualProductsRepository,
        )
    }

    @Provides
    @Singleton
    @Suppress("LongParameterList")
    fun provideProductSearchAutocompleteViewModelFactory(
        productSearchRepository: ProductSearchRepository,
        storesManager: UserStoresManager,
        lastSearchQueriesRepository: UserLastSearchQueriesRepository,
        onlinePreferences: OnlinePreferences,
        localProductCategoryRepository: LocalProductCategoryRepository,
        suggestionsConfigRepository: SuggestionsConfigRepository,
        androidResources: AndroidResources,
        shoppingCart: ShoppingCart,
        userSession: UserSession,
        tagManager: TagManager,
    ): ProductSearchAutocompleteViewModelFactory {
        return ProductSearchAutocompleteViewModelFactory(
            productSearchRepository,
            storesManager,
            lastSearchQueriesRepository,
            onlinePreferences,
            localProductCategoryRepository,
            suggestionsConfigRepository,
            androidResources,
            shoppingCart,
            userSession,
            tagManager,
        )
    }

    @Provides
    @Singleton
    fun provideTagTasks(storesManager: UserStoresManager, tagManager: TagManager): TagTasks {
        return TagTasks(storesManager, tagManager)
    }

    @Provides
    fun provideProspectusViewModelFactory(
        getProductDetailsInteractor: GetProductDetailsInteractor,
        shoppingCart: ShoppingCart,
        userSession: UserSession,
        tagContext: TagContext,
        prospectusProductsUseCase: ProspectusProductsUseCase,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): ProspectusViewModelFactory {
        return ProspectusViewModelFactory(
            getProductDetailsInteractor,
            shoppingCart,
            userSession,
            tagContext,
            prospectusProductsUseCase,
            quantityUpdateUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideAccountDiscountsViewModelFactory(
        getCouponsInteractor: GetUserCouponsInteractor,
        userStoresManager: UserStoresManager,
        saveUserStoreInteractor: SaveUserDriveStoreInteractor,
        discountCodesInteractor: GetUserDiscountCodesInteractor,
    ): AccountDiscountsViewModelFactory {
        return AccountDiscountsViewModelFactory(
            getCouponsInteractor = getCouponsInteractor,
            userStoresManager = userStoresManager,
            storeInteractor = saveUserStoreInteractor,
            discountCodesInteractor = discountCodesInteractor,
        )
    }

    @Provides
    @Singleton
    fun provideAccountAdvantagesViewModelFactory(
        useCase: AccountAdvantagesUseCase,
        remoteParamsUseCase: RemoteParamsUseCase,
    ): AccountAdvantagesViewModelFactory {
        return AccountAdvantagesViewModelFactory(
            useCase,
            remoteParamsUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideCustomOffersViewModelFactory(
        useCase: CustomOffersUseCase,
        advantagesUseCase: AccountAdvantagesUseCase,
        resources: AndroidResources,
        now: Now,
    ): CustomOffersViewModelFactory {
        return CustomOffersViewModelFactory(
            useCase,
            advantagesUseCase,
            resources,
            now,
        )
    }

    @Provides
    fun provideCommunityViewModelFactory(
        useCase: CommunityFamilyUseCase,
        now: Now,
    ): CommunitiesViewModelFactory {
        return CommunitiesViewModelFactory(useCase, now)
    }

    @Provides
    fun provideOrdersHistoryViewModelFactory(
        itmOrdersUseCase: ItmOrdersUseCase,
    ): OrdersHistoryViewModelFactory {
        return OrdersHistoryViewModelFactory(itmOrdersUseCase)
    }

    @Provides
    fun provideMkpHistoryViewModelFactory(
        useCase: OrderPlacedPageUseCase,
    ): MkpHistoryViewModelFactory {
        return MkpHistoryViewModelFactory(useCase)
    }

    @Provides
    fun provideTicketsHistoryViewModelFactory(
        useCase: TicketsUseCase,
        advantagesUseCase: AccountAdvantagesUseCase,
        locale: Locale = countryLocale,
    ): TicketsHistoryViewModelFactory {
        return TicketsHistoryViewModelFactory(useCase, advantagesUseCase, locale)
    }

    @Provides
    fun provideTicketDetailViewModelFactory(
        useCase: TicketsUseCase,
        localStorageDelegate: LocalStorageDelegate,
        tagManager: TagManager,
    ): TicketsDetailViewModelFactory {
        return TicketsDetailViewModelFactory(useCase, localStorageDelegate, tagManager)
    }

    @Provides
    fun provideGamesHubViewModelFactory(
        useCase: AccountAdvantagesUseCase,
        gamesUseCase: GamesUseCase,
        tagManager: TagManager,
    ): GamesHubViewModelFactory {
        return GamesHubViewModelFactory(useCase, gamesUseCase, tagManager)
    }

    @Provides
    fun provideInstantGameViewModelFactory(
        useCase: GamesUseCase,
        advantagesUseCase: AccountAdvantagesUseCase,
        loyaltyUseCase: CreateLoyaltyCardUseCase,
        tagManager: TagManager,
    ): InstantGameViewModelFactory {
        return InstantGameViewModelFactory(useCase, advantagesUseCase, loyaltyUseCase, tagManager)
    }

    @Provides
    fun provideCommunityFamilyViewModelFactory(
        now: Now,
        useCase: CommunityFamilyUseCase,
    ): CommunityFamilyViewModelFactory {
        return CommunityFamilyViewModelFactory(now, useCase)
    }

    @Provides
    fun provideCommunityAttachmentViewModelFactory(useCase: CommunityFamilyUseCase): CommunityFamilyAttachmentViewModelFactory {
        return CommunityFamilyAttachmentViewModelFactory(useCase)
    }

    @Provides
    fun provideCommunityBabyViewModelFactory(
        now: Now,
        useCase: CommunityFamilyUseCase,
    ): CommunityBabyViewModelFactory {
        return CommunityBabyViewModelFactory(now, useCase)
    }

    @Provides
    fun provideCommunityBudgetViewModelFactory(
        useCase: CommunityFamilyUseCase,
        now: Now,
    ): CommunityBudgetViewModelFactory {
        return CommunityBudgetViewModelFactory(useCase, now)
    }

    @Provides
    @Singleton
    fun provideCustomOfferProductsViewModelFactory(
        useCase: CustomOffersUseCase,
        resources: AndroidResources,
    ): CustomOfferProductsViewModelFactory {
        return CustomOfferProductsViewModelFactory(
            useCase,
            resources,
        )
    }

    @Provides
    @Singleton
    fun provideGalleriesViewModelFactory(
        galleriesInteractor: GetGalleryInteractor,
        shoppingCart: ShoppingCart,
        storesManager: UserStoresManager,
        locale: Locale = countryLocale,
    ): GalleriesViewModelFactory {
        return GalleriesViewModelFactory(
            interactor = galleriesInteractor,
        )
    }

    @Provides
    fun provideSendMessageViewModelFactory(savService: SavService): SendMessageViewModelFactory {
        return SendMessageViewModelFactory(savService)
    }

    @Provides
    @Singleton
    fun provideCheckoutConflictViewModelFactory(
        shoppingCart: ShoppingCart,
        resources: AndroidResources,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        shoppingCartsUseCase: ShoppingCartsUseCase,
        locale: Locale,
    ): CheckoutConflictViewModelFactory {
        return CheckoutConflictViewModelFactory(
            shoppingCart = shoppingCart,
            resources = resources,
            quantityUpdateUseCase = quantityUpdateUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
            locale = locale,
        )
    }

    @Provides
    fun provideBarCodeViewModeSearchFactory(
        getProductDetailsInteractor: GetProductDetailsInteractor,
        tagContext: TagContext,
        scanHistoryUseCase: ScanHistoryUseCase,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): BarCodeViewModeSearchFactory {
        return BarCodeViewModeSearchFactory(
            getProductDetailsInteractor,
            tagContext,
            scanHistoryUseCase = scanHistoryUseCase,
            quantityUpdateUseCase = quantityUpdateUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideABTest(remoteConfigContract: RemoteConfigContract): ABTest {
        return ABTest(remoteConfigContract)
    }

    @Suppress("LongParameterList")
    @Provides
    fun provideHomeViewModel(
        shoppingCart: ShoppingCart,
        userProfile: UserProfile,
        storesManager: UserStoresManager,
        shopAnimations: ShopAnimationsRepository,
        ordersPlacedRepository: OrdersPlacedRepository,
        loyaltyRepository: LoyaltyRepository,
        storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
        getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
        userSession: UserSession,
        syncAccountInteractor: SyncAccountInteractor,
        androidResources: AndroidResources,
        userLocalStoreRepo: UserLocalStoreRepository,
        TGTGRepository: TGTGRepository,
        luckyCartUseCase: LuckyCartUseCase,
        tagContext: TagContext,
        remoteHomeRowRepo: RemoteHomeRowRepo,
        remoteAssetsRepo: RemoteAssetsRepo,
        onlinePreferences: OnlinePreferences,
        remoteActionUseCase: RemoteActionUseCase,
        remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
        gasStationUseCase: GasStationUseCase,
        getDynamicUiUseCase: GetDynamicUiUseCase,
        remoteParamsUseCase: RemoteParamsUseCase,
        incidentsUseCase: IncidentsUseCase,
        productSearchRepository: ProductSearchRepository,
        tagManager: TagManager,
        retailMediaUseCase: RetailMediaUseCase,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        consumerPromotionProductUseCase: ConsumerPromotionProductUseCase,
        abTest: ABTest,
        consentManager: ConsentManager,
    ): HomeViewModel {
        return HomeViewModel(
            shoppingCart = shoppingCart,
            userProfile = userProfile,
            storesManager = storesManager,
            shopAnimationsRepository = shopAnimations,
            orderPlacedRepository = ordersPlacedRepository,
            loyaltyRepository = loyaltyRepository,
            storeNextTimeSlotInteractor = storeNextTimeSlotInteractor,
            getHomeGalleriesInteractor = getHomeGalleriesInteractor,
            userSession = userSession,
            syncAccountInteractor = syncAccountInteractor,
            androidResources = androidResources,
            userLocalStoreRepository = userLocalStoreRepo,
            tgtgRepository = TGTGRepository,
            luckyCartUseCase = luckyCartUseCase,
            tagContext = tagContext,
            remoteHomeRowRepo = remoteHomeRowRepo,
            remoteAssetsRepo = remoteAssetsRepo,
            onlinePreferences = onlinePreferences,
            remoteActionUseCase = remoteActionUseCase,
            remoteOrderStatusConfigUseCase = remoteOrderStatusConfigUseCase,
            gasStationUseCase = gasStationUseCase,
            getDynamicUiUseCase = getDynamicUiUseCase,
            remoteParamsUseCase = remoteParamsUseCase,
            incidentsUseCase = incidentsUseCase,
            productSearchRepository = productSearchRepository,
            tagManager = tagManager,
            retailMediaUseCase = retailMediaUseCase,
            quantityUpdateUseCase = quantityUpdateUseCase,
            consumerPromotionProductUseCase = consumerPromotionProductUseCase,
            abTest = abTest,
            consentManager = consentManager,
        )
    }

    @Provides
    fun provideSignOutViewModelFactory(
        signOutUseCase: SignOutUseCase,
        appAuthConfiguration: AppAuthConfiguration,
        luckyCartUseCase: LuckyCartUseCase,
        tagManager: TagManager,
    ): SignOutViewModelFactory {
        return SignOutViewModelFactory(
            signOutUseCase = signOutUseCase,
            authConfig = appAuthConfiguration,
            luckyCartUseCase = luckyCartUseCase,
            tagManager = tagManager,
        )
    }

    @Provides
    @Singleton
    fun provideNotificationCenterViewModelFactory(
        notificationRepository: NotificationRepository,
        context: Application,
        notificationManager: MobileNotificationsManager,
    ): NotificationCenterViewModelFactory {
        return NotificationCenterViewModelFactory(
            notificationRepository,
            context.resources,
            notificationManager,
        )
    }

    @Provides
    @Singleton
    @Suppress("LongParameterList")
    fun provideUriToIntentMapperFactory(
        userStoresManager: UserStoresManager,
        prospectusProviderUseCase: ProspectusProviderUseCase,
        userSession: UserSession,
        getProductDetailsInteractor: GetProductDetailsInteractor,
        syncer: ShoppingCartSyncer,
        productCategoryRepository: ProductCategoryRepository,
        favouriteListsRepository: FavouriteListsRepository,
        userProfile: UserProfile,
        notificationsManager: MobileNotificationsManager,
        consentManager: ConsentManager,
        exceptionReporter: ExceptionReporter,
    ): UriToIntentMapperFactory {
        return UriToIntentMapperFactory(
            userStoresManager,
            prospectusProviderUseCase,
            userSession,
            getProductDetailsInteractor,
            syncer,
            productCategoryRepository,
            favouriteListsRepository,
            userProfile,
            notificationsManager,
            consentManager,
            exceptionReporter,
        )
    }

    @Provides
    fun provideAccountSavContactFormThemesViewModelFactory(savRepository: SavRepository): AccountSavContactFormThemesViewModelFactory =
        AccountSavContactFormThemesViewModelFactory(savRepository)

    @Provides
    fun provideAccountSavContactDetailsViewModelFactory(
        savRepository: SavRepository,
        localStoreRepository: UserLocalStoreRepository,
        userProfile: UserProfile,
        googlePlaceSearch: PlaceSearch,
        locationSource: LocationSource,
        application: Application,
    ): AccountContactFormDetailsViewModelFactory = AccountContactFormDetailsViewModelFactory(
        savRepository,
        localStoreRepository,
        userProfile,
        googlePlaceSearch,
        locationSource,
        application,
    )

    @Provides
    fun provideScoreInitExplanationViewModelFactory(scoreLevelsRepository: ScoreLevelsRepository): InnitExplanationViewModelFactory =
        InnitExplanationViewModelFactory(scoreLevelsRepository)

    @Provides
    fun provideGaugeExplanationViewModelFactory(): GaugeExplanationViewModelFactory =
        GaugeExplanationViewModelFactory()

    @Provides
    fun provideAppVersionStatusManager(versionStatusRepo: VersionStatusRepo): AppVersionStatusManager {
        return AppVersionStatusManager(versionStatusRepo)
    }

    @Provides
    @Singleton
    fun provideTagViewModelFactory(tagManager: TagManager): TagDebugViewModelFactory {
        return TagDebugViewModelFactory(tagManager)
    }

    @Provides
    @Singleton
    fun provideTagDetailViewModelFactory(): TagDebugDetailViewModelFactory {
        return TagDebugDetailViewModelFactory()
    }

    @Suppress("LongParameterList")
    @Provides
    fun provideSmartConsoRecapViewModelFactory(
        accountService: AccountService,
        userProfile: UserProfile,
        onlinePreferences: OnlinePreferences,
        smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
        questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
        androidResources: AndroidResources,
        syncAccountInteractor: SyncAccountInteractor,
        tagContext: TagContext,
        tagManager: TagManager,
        updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    ): SmartConsoOptinViewModelFactory = SmartConsoOptinViewModelFactory(
        accountService,
        userProfile,
        onlinePreferences,
        smartConsoPreferencesRepository,
        questionnairePreferencesRepository,
        androidResources,
        syncAccountInteractor,
        tagContext,
        tagManager,
        updateAccountInformationsUseCase,
    )

    @Provides
    fun providePreferencesNutritionInnitListingViewModelFactory(
        scoreLevelsRepository: ScoreLevelsRepository,
    ): PreferencesNutritionInnitListingViewModelFactory {
        return PreferencesNutritionInnitListingViewModelFactory(scoreLevelsRepository)
    }

    @Provides
    @Singleton
    fun provideTosViewModelFactory(
        termsOfServiceApi: TermsOfServiceApi,
        urlEnvConfig: UrlEnvConfig,
    ): TosViewModelFactory {
        return TosViewModelFactory(termsOfServiceApi, urlEnvConfig)
    }

    @Provides
    @Singleton
    fun provideBilanConsoSavingsFactory(
        savingsUseCase: SavingsUseCase,
        userProfile: UserProfile,
        storesManager: UserStoresManager,
    ): BilanConsoSavingsViewModelFactory {
        return BilanConsoSavingsViewModelFactory(savingsUseCase, userProfile, storesManager)
    }

    @Provides
    @Singleton
    fun provideBilanConsoSpendableFactory(
        savingsUseCase: SavingsUseCase,
        storesManager: UserStoresManager,
        userProfile: UserProfile,
    ): BilanConsoSpendableViewModelFactory {
        return BilanConsoSpendableViewModelFactory(savingsUseCase, storesManager, userProfile)
    }

    @Provides
    @Singleton
    fun provideBilanConsoProductsFactory(
        reportsUseCase: ReportsUseCase,
        storesManager: UserStoresManager,
    ): BilanConsoReportsViewModelFactory {
        return BilanConsoReportsViewModelFactory(reportsUseCase, storesManager)
    }

    @Provides
    fun provideBilanConsoReportFragmentFactory(
        reportsUseCase: ReportsUseCase,
        storesManager: UserStoresManager,
    ): BilanConsoReportsFragmentViewModelFactory {
        return BilanConsoReportsFragmentViewModelFactory(reportsUseCase, storesManager)
    }

    @Provides
    fun provideAccountConsoMieuxViewModelFactory(
        reportsUseCase: ReportsUseCase,
        consoMieuxUseCase: SmartConsoPreferencesUseCase,
    ): AccountConsoMieuxViewModelFactory {
        return AccountConsoMieuxViewModelFactory(reportsUseCase, consoMieuxUseCase)
    }

    @Provides
    @Singleton
    fun provideStickersViewModelFactory(
        isHighlightShownUseCase: IsHighlightShownUseCase,
        stickersUseCase: StickersUseCase,
        tagManager: TagManager,
    ) = StickersViewModelFactoryBuilder(isHighlightShownUseCase, stickersUseCase, tagManager)

    @Provides
    @Singleton
    fun provideShareStickersViewModelFactory(
        stickersUseCase: StickersUseCase,
        tagManager: TagManager,
    ) = ShareStickersViewModelFactoryBuilder(stickersUseCase, tagManager)

    @Provides
    @Singleton
    fun provideGroceryMemoViewModelViewModelFactory(
        userProfile: UserProfile,
        userMemoCrudUseCase: UserMemoCrudUseCase,
    ) = GroceryMemoViewModelViewModelFactory(userProfile, userMemoCrudUseCase)

    @Provides
    @Singleton
    fun provideMemoInputViewModelFactory(
        autoCompleteUseCase: AutoCompleteUseCase,
        storesManager: UserStoresManager,
    ): MemoInputViewModelFactory {
        return MemoInputViewModelFactory(autoCompleteUseCase, storesManager)
    }

    @Provides
    @Singleton
    fun providePDMGeneratorViewModelFactory(tagManager: TagManager) =
        PDMGeneratorViewModelFactory(tagManager)

    @Provides
    @Singleton
    fun provideRecommendationListViewModelFactory(
        recommendationUseCase: RecommendationUseCase,
        shoppingCart: ShoppingCart,
        androidResources: AndroidResources,
        userSession: UserSession,
        tagContext: TagContext,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        consentManager: ConsentManager,
    ) = RecommendationListViewModelFactoryBuilder(
        recommendationUseCase,
        shoppingCart,
        androidResources,
        userSession,
        tagContext,
        quantityUpdateUseCase,
        consentManager,
    )

    @Provides
    @Singleton
    fun provideRecommendationMainViewModelFactoryBuilder(
        shoppingCart: ShoppingCart,
        userSession: UserSession,
        tagContext: TagContext,
        androidResources: AndroidResources,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ) = RecommendationMainViewModelFactoryBuilder(
        shoppingCart,
        userSession,
        tagContext,
        androidResources,
        quantityUpdateUseCase,
    )

    @Provides
    @Singleton
    fun providePasswordRestRequestViewModelFactoryBuilder(
        restPasswordUseCase: ResetPasswordUseCase,
        emailActivationService: EmailActivationService,
    ): PasswordResetRequestViewModelFactoryBuilder =
        PasswordResetRequestViewModelFactoryBuilder(restPasswordUseCase, emailActivationService)

    @Provides
    @Singleton
    fun provideMKPOrderDetailViewModelFactoryBuilder(
        orderPlacedPageUseCase: OrderPlacedPageUseCase,
        localStorageDelegate: LocalStorageDelegate,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        tagManager: TagManager,
    ): MKPOrderDetailViewModelFactoryBuilder = MKPOrderDetailViewModelFactoryBuilder(
        orderPlacedPagUseCase = orderPlacedPageUseCase,
        localStorageDelegate = localStorageDelegate,
        quantityUpdateUseCase = quantityUpdateUseCase,
        tagManager = tagManager,
    )

    @Provides
    fun provideLocalStorageDelegate(context: Context): LocalStorageDelegate =
        LocalStorageDelegateImpl(context = context.applicationContext)

    @Provides
    fun provideAccountInfoViewModelFactory(accountWalletUseCase: AccountWalletUseCase) =
        AccountInfoViewModelFactory(accountWalletUseCase)

    @Provides
    fun provideAccountConnectedViewModelFactory(
        itmOrdersUseCase: ItmOrdersUseCase,
        advantagesUseCase: AccountAdvantagesUseCase,
        savingsUseCase: SavingsUseCase,
        appAuthConfiguration: AppAuthConfiguration,
        luckyCartUseCase: LuckyCartUseCase,
        signOutUseCase: SignOutUseCase,
        tagManager: TagManager,
    ) = AccountConnectedViewModelFactory(
        itmOrdersUseCase = itmOrdersUseCase,
        advantagesUseCase = advantagesUseCase,
        savingsUseCase = savingsUseCase,
        signOutUseCase = signOutUseCase,
        appAuthConfiguration = appAuthConfiguration,
        luckyCartUseCase = luckyCartUseCase,
        tagManager = tagManager,
    )

    @Provides
    @Singleton
    fun providePixieTagManager(
        context: Context,
        onlinePreferences: OnlinePreferences,
        gson: Gson,
        uniqueIdGenerator: UniqueIdGenerator,
    ): PixieTagManager {
        return PixieTagManager(
            context = context,
            onlinePreferences = onlinePreferences,
            gson = gson,
            uniqueIdGenerator = uniqueIdGenerator,
        )
    }

    @Provides
    fun provideMkpSellerContactFormViewModelFactory(
        mkpSellerContactUseCases: MkpSellerContactUseCases,
    ) = MkpSellerContactFormViewModelFactory(
        mkpSellerContactUseCases = mkpSellerContactUseCases,
    )

    @Provides
    fun provideMkpSellerEvaluationListViewModelFactoryBuilder(
        mkpSellerEvaluationsUseCase: GetMkpSellerEvaluationsUseCase,
    ) = MkpSellerEvaluationListViewModelFactoryBuilder(
        getMkpSellerEvaluationsUseCase = mkpSellerEvaluationsUseCase,
    )

    @Provides
    fun provideProspectusViewModelFactoryBuilder(
        prospectusUseCase: ProspectusProviderUseCase,
    ) = ProspectusListViewModelFactory(
        prospectusUseCase,
    )

    @Provides
    fun provideStoreUiMapper(
        context: Context,
        now: Now,
    ): StoreUiMapper = StoreUiMapperImp(context, now)

    @Provides
    fun provideChangeStoreManager(
        userProfile: UserProfile,
        storesManager: UserStoresManager,
        shoppingCart: ShoppingCart,
        saveUserLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor,
        saveUserDriveStoreInteractor: SaveUserDriveStoreInteractor,
        usualProductsRepository: ProductSearchRepository,
    ): ChangeStoreManager = ChangeStoreManagerImp(
        userProfile = userProfile,
        storesManager = storesManager,
        shoppingCart = shoppingCart,
        saveUserLoyaltyStoreInteractor = saveUserLoyaltyStoreInteractor,
        saveUserDriveStoreInteractor = saveUserDriveStoreInteractor,
        usualProductsRepository = usualProductsRepository,
    )

    @Suppress("LongParameterList")
    @Provides
    fun provideMkpSellerListProductViewModelFactory(
        mkpSellerOfferRepository: MkpSellerOfferRepository,
        shoppingCart: ShoppingCart,
        locale: Locale,
        resources: AndroidResources,
        exceptionReporter: ExceptionReporter,
        userSession: UserSession,
        tagContext: TagContext,
        storesManager: UserStoresManager,
        luckyCartUseCase: LuckyCartUseCase,
        localPreferences: LocalPreferences,
        tagManager: TagManager,
        quantityUpdateUseCase: QuantityUpdateUseCase,
        getShopUseCase: GetShopUseCase,
        consentManager: ConsentManager,
    ): MkpSellerListProductViewModelFactory {
        return MkpSellerListProductViewModelFactory(
            sellerOfferRepository = mkpSellerOfferRepository,
            shoppingCart = shoppingCart,
            locale = locale,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
        )
    }

    @Provides
    fun provideAccountDeletionViewModelFactory(
        accountRepository: AccountService,
        userProfile: UserProfile,
        userSession: UserSession,
    ) = AccountDeletionViewModelFactory(
        accountRepository,
        userProfile,
        userSession,
    )

    @Provides
    fun provideCartRecommendationViewModelFactory(
        recommendationUseCase: RecommendationUseCase,
        shoppingCartsUseCase: ShoppingCartsUseCase,
    ): CartRecommendationViewModelFactory {
        return CartRecommendationViewModelFactory(
            recommendationUseCase = recommendationUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
        )
    }

    @Provides
    fun provideCartItemCommentViewModelFactory(
        shoppingCartsUseCase: ShoppingCartsUseCase,
        tagManager: TagManager,
    ): CartItemCommentViewModelFactory = CartItemCommentViewModelFactory(
        shoppingCartsUseCase = shoppingCartsUseCase,
        tagManager = tagManager,
    )

    @Provides
    @Singleton
    fun provideWinePartnerProvider(
        remoteConfigContract: RemoteConfigContract,
        context: Context,
        userStoresManager: UserStoresManager,
        productSearchRepository: ProductSearchRepository,
        quantityUpdateUseCase: QuantityUpdateUseCase,
    ): WinePartnerProvider {
        val repository = MatchaRemoteConfigRepository(remoteConfigContract = remoteConfigContract)
        return WineProviderMatcha(
            context = context,
            userStoresManager = userStoresManager,
            configRepository = repository,
            productSearchRepository = productSearchRepository,
            quantityUpdateUseCase = quantityUpdateUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideConsentManager(
        application: Application,
        exceptionReporter: ExceptionReporter,
    ): ConsentManager {
        return DidomiConsentManager(application, didomi = Didomi.getInstance(), exceptionReporter)
    }

    @Provides
    @Singleton
    fun provideAdjustTagManager(
        onlinePreferences: OnlinePreferences,
        context: Context,
        consentManager: ConsentManager,
    ): AdjustTagManager {
        return AdjustTagManager(
            onlinePreferences,
            BuildConfig.DEBUG,
            context = context,
            consentManager = consentManager,
        )
    }

    @Provides
    @Singleton
    fun provideFireBaseTagManager(
        firebaseAnalytics: FirebaseAnalytics,
        dmpTagUseCase: DmpTagUseCase,
        context: Context,
        consentManager: ConsentManager,
    ): FireBaseTagManager {
        return FireBaseTagManager(
            firebaseAnalytics,
            dmpTagUseCase,
            consentManager,
            context = context,
        )
    }

    @Provides
    @Singleton
    fun provideContentSquareTagManager(consentManger: ConsentManager) =
        ContentSquareTagManager(consentManger)

    @Provides
    fun provideSocialAccountCompletionViewModelFactory(
        manageIncompleteAccountUseCase: ManageIncompleteAccountUseCase,
    ): SocialAccountCompletionViewModelFactory = SocialAccountCompletionViewModelFactory(
        manageIncompleteAccountUseCase,
    )

    @Provides
    fun provideOfflineScreenViewModelFactory(
        isFreshVisitorUseCase: IsFreshVisitorUseCase,
    ): OfflineScreenViewModelFactory = OfflineScreenViewModelFactory(isFreshVisitorUseCase)

    @Provides
    fun provideEmailActivationViewModelFactory(
        emailActivationService: EmailActivationService,
    ): EmailActivationViewModelFactory = EmailActivationViewModelFactory(emailActivationService)

    @Provides
    fun provideStoreDetailUiMapper(
        context: Context,
    ): StoreDetailUiMapper = StoreDetailUiMapperImpl(context = context)

    @Suppress("LongParameterList")
    @Provides
    fun provideStoreDetailViewModelFactory(
        mapper: StoreDetailUiMapper,
        userStoresManager: UserStoresManager,
        localStoreRepository: UserLocalStoreRepository,
        locationSource: LocationSource,
        storesManager: UserStoresManager,
        userProfile: UserProfile,
        saveDriveStore: SaveUserDriveStoreInteractor,
        saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
        shoppingCart: ShoppingCart,
        usualProductsRepository: ProductSearchRepository,
        localPreferences: LocalPreferences,
        gasStationUseCase: GasStationUseCase,
        now: Now,
        prospectusProviderUseCase: ProspectusProviderUseCase,
        tagManager: TagManager,
    ): StoreDetailViewModelFactory = StoreDetailViewModelFactory(
        mapper, userStoresManager, localStoreRepository, locationSource,
        storesManager,
        userProfile,
        saveDriveStore,
        saveLoyaltyStore,
        shoppingCart,
        usualProductsRepository,
        localPreferences,
        gasStationUseCase,
        now,
        prospectusProviderUseCase,
        tagManager,
    )
}
