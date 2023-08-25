package com.intermarche.moninter.di

import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.data.UniqueIdGeneratorImp
import com.intermarche.moninter.data.network.DynamicPositionsRepositoryImp
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.activation.NetworkEmailActivationService
import com.intermarche.moninter.data.network.account.newsletter.LocalNewsletterOptionsStorage
import com.intermarche.moninter.data.network.account.newsletter.NetworkNewsletterService
import com.intermarche.moninter.data.network.faq.FAQRepositoryImp
import com.intermarche.moninter.data.network.mobileLanding.MobileLandingImp
import com.intermarche.moninter.data.network.product.details.ScoreLevelsRepositoryImp
import com.intermarche.moninter.domain.DynamicPositionsRepository
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ResetAppDataManager
import com.intermarche.moninter.domain.ResetAppDataUseCase
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.AccountIdentityRepository
import com.intermarche.moninter.domain.account.AccountIdentityUseCases
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.EmailActivationRepository
import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.GetOptInsUseCase
import com.intermarche.moninter.domain.account.ManageAuthSuccessUseCase
import com.intermarche.moninter.domain.account.ManageIncompleteAccountUseCase
import com.intermarche.moninter.domain.account.NewsletterService
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.account.ResetPasswordRepository
import com.intermarche.moninter.domain.account.ResetPasswordUseCase
import com.intermarche.moninter.domain.account.SignOutUseCase
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.domain.account.UpdateProfileInteractor
import com.intermarche.moninter.domain.account.UpdateSocialAccountUseCase
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.domain.account.address.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.tickets.TicketsRepository
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.domain.account.wallet.AccountWalletUseCase
import com.intermarche.moninter.domain.advantages.AdvantagesRepository
import com.intermarche.moninter.domain.advantages.CustomOffersUseCase
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.advertisement.TensionCartUseCase
import com.intermarche.moninter.domain.auth.AuthStateRepository
import com.intermarche.moninter.domain.bilanconso.AlternativesProductUseCase
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportsRepository
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavingsRepository
import com.intermarche.moninter.domain.bilanconso.ProductsByScoreUseCase
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.cart.CartsStateUseCase
import com.intermarche.moninter.domain.cart.CartsSyncerJobsRepository
import com.intermarche.moninter.domain.cart.CartsSyncerUseCase
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ServerCartsRepository
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.cart.SubstitutionUseCase
import com.intermarche.moninter.domain.checkout.DeliveriesRepository
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.InvalidateCacheAfterOrderUseCase
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityRepository
import com.intermarche.moninter.domain.coupon.ComputeAvailableCouponsAmountInteractor
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.datalayer.DataLayerRepository
import com.intermarche.moninter.domain.datalayer.FetchDataLayerUseCase
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.discount.GetUserDiscountCodesInteractor
import com.intermarche.moninter.domain.dmp.DmpRepository
import com.intermarche.moninter.domain.dmp.DmpTagUseCase
import com.intermarche.moninter.domain.dynamicui.DynamicUiRepository
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.endcap.EndCapRepository
import com.intermarche.moninter.domain.endcap.EndCapUseCase
import com.intermarche.moninter.domain.faq.FAQRepository
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.memo.UserMemoCrudUseCase
import com.intermarche.moninter.domain.favourite.memo.UserMemoRepository
import com.intermarche.moninter.domain.games.GamesRepository
import com.intermarche.moninter.domain.games.GamesUseCase
import com.intermarche.moninter.domain.gasstation.GasStationRepository
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProductRepository
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProductUseCase
import com.intermarche.moninter.domain.incidents.IncidentsRepository
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.landing.MobileLandingUseCase
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerEvaluationsUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerInfoUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerInfoRepository
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import com.intermarche.moninter.domain.onboarding.ActionOnAddToCartUseCase
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.onboarding.OnboardingRepository
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import com.intermarche.moninter.domain.order.marketplace.contact.MkpSellerContactRepository
import com.intermarche.moninter.domain.order.marketplace.contact.MkpSellerContactUseCases
import com.intermarche.moninter.domain.order.marketplace.rating.MkpSellerRatingRepository
import com.intermarche.moninter.domain.order.marketplace.rating.MkpSellerRatingUseCase
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.product.scan.QuickViewUseCase
import com.intermarche.moninter.domain.product.scan.ScanHistoryRepository
import com.intermarche.moninter.domain.product.scan.ScanHistoryUseCase
import com.intermarche.moninter.domain.product.scan.ScanInnitFeedbackRepository
import com.intermarche.moninter.domain.product.search.AutoCompleteUseCase
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.quickShopping.QuickShoppingUseCase
import com.intermarche.moninter.domain.recommendation.RecommendationParamsRepository
import com.intermarche.moninter.domain.recommendation.RecommendationRepository
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.domain.remoteActions.RemoteActionUseCase
import com.intermarche.moninter.domain.remoteActions.RemoteActionsRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteBannersRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.RemoteOnboardingTemplatesRepo
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusRepository
import com.intermarche.moninter.domain.remoteconfig.remotePilotPdv.GetRemotePilotPdvUseCase
import com.intermarche.moninter.domain.retailmedia.EmbeddedRetailMediaUsesCase
import com.intermarche.moninter.domain.retailmedia.OldRetailMediaRepository
import com.intermarche.moninter.domain.retailmedia.OldRetailMediaUseCase
import com.intermarche.moninter.domain.retailmedia.RetailMediaGatewayUseCases
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.retailmedia.s2s.RetailMediaAdsRepository
import com.intermarche.moninter.domain.shopAnimations.GetOrderRecapAnimationsInteractor
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesUseCase
import com.intermarche.moninter.domain.stickers.StickersOperationsRepository
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.SearchStoresUseCase
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.prospectus.ProspectusProductsUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.storeLocator.GeoLocationUsesCase
import com.intermarche.moninter.domain.store.storeLocator.SearchAddressSuggestionRepository
import com.intermarche.moninter.domain.store.storeLocator.SearchAddressSuggestionUsesCase
import com.intermarche.moninter.domain.store.storeLocator.StoreSearchAddressRepository
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.DefaultNow
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.ManageAuthUseCase
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationUseCase
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import javax.inject.Singleton

@Suppress("LargeClass", "TooManyFunctions")
@Module
class DomainModule {

    @Provides
    fun provideNow(): Now = DefaultNow()

    /* ********************** */
    /*         Loyalty        */
    /* ********************** */

    @Provides
    fun provideVerifyLoyaltyCardUseCase(
        repository: LoyaltyRepository,
        now: Now,
    ): VerifyLoyaltyCardUseCase {
        return VerifyLoyaltyCardUseCase(repository, now)
    }

    /* *********************************************
     * Store
     * *********************************************/

    @Provides
    @Singleton
    fun provideSaveUserDriveStoreInteractor(
        userProfile: UserProfile,
        storesManager: UserStoresManager,
        storeRepository: StoreRepository,
        cartsSyncerJobsRepository: CartsSyncerJobsRepository,
    ): SaveUserDriveStoreInteractor {
        return SaveUserDriveStoreInteractor(
            userProfile,
            storesManager,
            storeRepository,
            cartsSyncerJobsRepository,
        )
    }

    @Provides
    @Singleton
    fun provideSaveLoyaltyDriveStoreInteractor(
        userProfile: UserProfile,
        storeRepository: StoreRepository,
    ): SaveUserLoyaltyStoreInteractor {
        return SaveUserLoyaltyStoreInteractor(userProfile, storeRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateProfileInteractor(
        accountService: AccountService,
        loyaltyRepository: LoyaltyRepository,
        userProfile: UserProfile,
    ): UpdateProfileInteractor {
        return UpdateProfileInteractor(
            accountService,
            loyaltyRepository,
            userProfile,
        )
    }

    @Provides
    fun provideAccountIdentityUseCases(
        userProfile: UserProfile,
        identityRepository: AccountIdentityRepository,
    ): AccountIdentityUseCases {
        return AccountIdentityUseCases(
            userProfile = userProfile,
            identityRepository = identityRepository,
        )
    }

    @Provides
    @Singleton
    fun provideStoreNextTimeSlotInteractor(
        storeRepository: StoreRepository,
    ): StoreNextTimeSlotInteractor {
        return StoreNextTimeSlotInteractor(storeRepository)
    }

    /* *********************************************
     * Cart
     * *********************************************/
    @Provides
    @Singleton
    fun provideShoppingCart(
        localShoppingCartRepository: ShoppingCartRepository,
        shoppingCartSyncer: ShoppingCartSyncer,
        userSession: UserSession,
        cartsSyncerJobsRepository: CartsSyncerJobsRepository,
        cartsSyncerUseCase: CartsSyncerUseCase,
    ): ShoppingCart {
        return ShoppingCart(
            localShoppingCartRepository,
            shoppingCartSyncer,
            userSession,
            cartsSyncerJobsRepository,
            cartsSyncerUseCase,
        )
    }

    /* *********************************************
     * Account
     * *********************************************/

    @Provides
    @Singleton
    fun provideSyncAccountInteractor(syncAccountService: SyncAccountService): SyncAccountInteractor {
        return SyncAccountInteractor(syncAccountService)
    }

    @Provides
    @Singleton
    fun provideUpdateUserBillingAddressInteractor(
        onlinePreferences: OnlinePreferences,
        userAddressesRepository: UserAddressesRepository,
        accountService: AccountService,
    ): UpdateUserBillingAddressInteractor {
        return UpdateUserBillingAddressInteractor(
            onlinePreferences,
            userAddressesRepository,
            accountService,
        )
    }

    @Provides
    @Singleton
    fun provideUpsertShippingAddressInteractor(
        userAddressesRepository: UserAddressesRepository,
        onlinePreferences: OnlinePreferences,
    ): UpsertShippingAddressInteractor {
        return UpsertShippingAddressInteractor(userAddressesRepository, onlinePreferences)
    }

    @Provides
    @Singleton
    fun provideNewsletterService(
        onlinePreferences: OnlinePreferences,
        accountApi: AccountApi,
        localStorage: LocalNewsletterOptionsStorage,
    ): NewsletterService = NetworkNewsletterService(onlinePreferences, accountApi, localStorage)

    @Provides
    @Singleton
    fun provideGetOptInsUseCase(
        accountService: AccountService,
        newsletterService: NewsletterService,
        onlinePreferences: OnlinePreferences,
    ): GetOptInsUseCase {
        return GetOptInsUseCase(accountService, newsletterService, onlinePreferences)
    }

    @Provides
    @Singleton
    fun provideUpdateOptInsUseCase(
        accountService: AccountService,
        newsletterService: NewsletterService,
        onlinePreferences: OnlinePreferences,
    ): UpdateOptInsUseCase {
        return UpdateOptInsUseCase(accountService, newsletterService, onlinePreferences)
    }

    @Provides
    fun provideGetShopUseCase(
        shopRepository: ShopRepository,
        storesManager: UserStoresManager,
        localPreferences: LocalPreferences,
    ): GetShopUseCase {
        return GetShopUseCase(shopRepository, storesManager, localPreferences)
    }

    @Provides
    fun provideGetUniversesWithPromoShopUseCase(
        categoryRepository: ProductCategoryRepository,
        shopRepository: ShopRepository,
        storesManager: UserStoresManager,
    ): GetUniversesUseCase {
        return GetUniversesUseCase(categoryRepository, shopRepository, storesManager)
    }

    @Provides
    @Singleton
    fun provideComputeAvailableCouponsAmountInteractor(userProfile: UserProfile): ComputeAvailableCouponsAmountInteractor {
        return ComputeAvailableCouponsAmountInteractor(userProfile)
    }

    @Provides
    @Singleton
    fun provideGetProductDetailsInteractor(
        productDetailsRepository: ProductDetailsRepository,
        storesManager: UserStoresManager,
        scoreLevelsRepository: ScoreLevelsRepository,
    ): GetProductDetailsInteractor {
        return GetProductDetailsInteractor(
            productDetailsRepository,
            storesManager,
            scoreLevelsRepository,
        )
    }

    @Provides
    @Singleton
    fun provideStoresManager(
        userLocalStoreRepository: UserLocalStoreRepository,
        storeRepository: StoreRepository,
        onlinePreferences: OnlinePreferences,
        updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    ): UserStoresManager {
        return UserStoresManager(
            userLocalStoreRepository,
            storeRepository,
            onlinePreferences,
            updateAccountInformationsUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideOrderRecapAnimationsInteractor(shopAnimationsRepository: ShopAnimationsRepository): GetOrderRecapAnimationsInteractor {
        return GetOrderRecapAnimationsInteractor(shopAnimationsRepository)
    }

    @Provides
    @Singleton
    fun provideGetUserCouponsInteractor(
        couponRepository: CouponRepository,
        userProfile: UserProfile,
    ): GetUserCouponsInteractor {
        return GetUserCouponsInteractor(couponRepository, userProfile)
    }

    @Provides
    @Singleton
    fun provideGetUserDiscountCodesInteractor(
        userProfile: UserProfile,
        discountCodeRepository: DiscountCodeRepository,
    ): GetUserDiscountCodesInteractor {
        return GetUserDiscountCodesInteractor(userProfile, discountCodeRepository)
    }

    @Provides
    @Singleton
    fun provideGetGalleriesUseCase(
        shopRepository: ShopRepository,
        storesManager: UserStoresManager,
    ): GetGalleryInteractor {
        return GetGalleryInteractor(shopRepository, storesManager)
    }

    @Provides
    @Singleton
    fun provideGetHomeGalleriesInteractor(
        shopRepository: ShopRepository,
        storesManager: UserStoresManager,
    ): GetHomeGalleriesInteractor {
        return GetHomeGalleriesInteractor(shopRepository, storesManager)
    }

    @Provides
    fun provideEmailActivationService(emailActivationRepository: EmailActivationRepository): EmailActivationService {
        return NetworkEmailActivationService(emailActivationRepository)
    }

    @Provides
    @Singleton
    fun provideScoreLevelsRepository(remoteConfigContract: RemoteConfigContract): ScoreLevelsRepository {
        return ScoreLevelsRepositoryImp(remoteConfigContract = remoteConfigContract)
    }

    @Provides
    @Singleton
    fun provideFAQRepository(remoteConfigContract: RemoteConfigContract): FAQRepository {
        return FAQRepositoryImp(remoteConfigContract = remoteConfigContract)
    }

    @Provides
    @Singleton
    fun provideMobileLandingRepository(remoteConfigContract: RemoteConfigContract): MobileLandingRepository {
        return MobileLandingImp(remoteConfigContract = remoteConfigContract)
    }

    @Provides
    @Singleton
    fun provideMobileLandingUseCase(mobileLandingRepo: MobileLandingRepository): MobileLandingUseCase {
        return MobileLandingUseCase(mobileLandingRepo)
    }

    @Provides
    @Singleton
    fun provideDynamicPositionRepository(
        remoteConfigContract: RemoteConfigContract,
        gson: Gson,
    ): DynamicPositionsRepository {
        return DynamicPositionsRepositoryImp(remoteConfigContract, gson)
    }

    @Provides
    @Singleton
    fun provideGetDeliveriesUseCase(
        deliveriesRepository: DeliveriesRepository,
        userStoreManager: UserStoresManager,
        onlinePreferences: OnlinePreferences,
        shoppingCartRepository: ShoppingCartRepository,
        userAddressesRepository: UserAddressesRepository,
        localStoreRepository: UserLocalStoreRepository,
        geolocationRepository: GeolocationRepository,
    ): GetDeliveriesUseCase =
        GetDeliveriesUseCase(
            deliveriesRepository,
            userStoreManager,
            onlinePreferences,
            shoppingCartRepository,
            userAddressesRepository,
            localStoreRepository,
            geolocationRepository,
        )

    @Provides
    @Singleton
    fun provideProspectusUseCase(
        prospectusRepository: ProspectusRepository,
        userLocalStoreRepository: UserLocalStoreRepository,
    ): ProspectusProviderUseCase = ProspectusProviderUseCase(
        prospectusRepository,
        userLocalStoreRepository,
    )

    @Provides
    @Singleton
    fun provideInvalidateCacheAfterOrderUseCase(
        onlinePreferences: OnlinePreferences,
        userStoresManager: UserStoresManager,
        productSearchRepository: ProductSearchRepository,
    ): InvalidateCacheAfterOrderUseCase = InvalidateCacheAfterOrderUseCase(
        onlinePreferences,
        userStoresManager,
        productSearchRepository,
    )

    @Provides
    @Singleton
    fun provideIsHighlightShownUseCase(
        onboardingRepository: OnboardingRepository,
        userSession: UserSession,
    ) = IsHighlightShownUseCase(onboardingRepository, userSession)

    @Provides
    @Singleton
    fun provideStickersUseCase(
        pdvPiloteRepo: RemotePilotPdvRepo,
        onlinePreferences: OnlinePreferences,
        mobileLandingRepository: MobileLandingRepository,
        stickersOperationsRepository: StickersOperationsRepository,
        loyaltyRepository: LoyaltyRepository,
        remoteBannersRepository: RemoteBannersRepository,
        userLocalStoreRepository: UserLocalStoreRepository,
    ) = StickersUseCase(
        pdvPiloteRepo,
        onlinePreferences,
        mobileLandingRepository,
        stickersOperationsRepository,
        loyaltyRepository,
        remoteBannersRepository,
        userLocalStoreRepository,
    )

    @Provides
    @Singleton
    fun provideSmartConsoPreferencesUseCase(
        userProfile: UserProfile,
        accountService: AccountService,
        repository: SmartConsoPreferencesRepository,
        questionnaireRepository: SmartConsoPreferencesQuestionnaireRepository,
    ) = SmartConsoPreferencesUseCase(
        userProfile,
        accountService,
        repository,
        questionnaireRepository,
    )

    @Provides
    @Singleton
    fun provideOrderPlacedPageUseCase(
        userProfile: UserProfile,
        pagedOrderPlacedRepository: PagedOrderPlacedRepository,
    ): OrderPlacedPageUseCase {
        return OrderPlacedPageUseCase(pagedOrderPlacedRepository, userProfile)
    }

    @Provides
    @Singleton
    fun provideGetDynamicUiUseCase(dynamicUiRepository: DynamicUiRepository) =
        GetDynamicUiUseCase(dynamicUiRepository)

    @Provides
    fun provideSavingsUseCase(
        repository: BilanConsoSavingsRepository,
        userProfile: UserProfile,
        pdvPiloteRepo: RemotePilotPdvRepo,
        onlinePreferences: OnlinePreferences,
        now: Now,
    ) =
        SavingsUseCase(repository, userProfile, pdvPiloteRepo, onlinePreferences, now)

    @Provides
    @Singleton
    fun provideReportsUseCase(
        repository: BilanConsoReportsRepository,
        userProfile: UserProfile,
        smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
        scoreLevelsRepository: ScoreLevelsRepository,
        questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
    ) = ReportsUseCase(
        repository,
        userProfile,
        scoreLevelsRepository,
        smartConsoPreferencesRepository,
        questionnairePreferencesRepository,
    )

    @Provides
    @Singleton
    fun provideProductsByScoreUseCase(
        repository: BilanConsoReportsRepository,
        userProfile: UserProfile,
        scoreLevelsRepository: ScoreLevelsRepository,
        storesManager: UserStoresManager,
    ) = ProductsByScoreUseCase(
        repository,
        userProfile,
        scoreLevelsRepository,
        storesManager,
    )

    @Provides
    @Singleton
    fun provideScanHistoryUseCase(
        scanRepository: ScanHistoryRepository,
        productRepository: ProductDetailsRepository,
        scoreLevelsRepository: ScoreLevelsRepository,
        storesManager: UserStoresManager,
        userProfile: UserProfile,
    ) = ScanHistoryUseCase(
        scanRepository,
        productRepository,
        scoreLevelsRepository,
        storesManager,
        userProfile,
    )

    @Provides
    fun provideQuickShoppingUseCase(
        ordersPlacedRepository: OrdersPlacedRepository,
        productSearchRepository: ProductSearchRepository,
        shoppingListRepository: FavouriteListsRepository,
        userLocalStoreRepository: UserLocalStoreRepository,
        storesManager: UserStoresManager,
        userProfile: UserProfile,
    ) = QuickShoppingUseCase(
        ordersPlacedRepository,
        productSearchRepository,
        shoppingListRepository,
        userLocalStoreRepository,
        storesManager,
        userProfile,
    )

    @Provides
    fun provideQuickViewUseCase(repo: ScanInnitFeedbackRepository) = QuickViewUseCase(repo)

    @Provides
    @Singleton
    fun provideAlternativesProductsUseCase(
        productRepository: ProductDetailsRepository,
        scoreLevelsRepository: ScoreLevelsRepository,
        storesManager: UserStoresManager,
        userProfile: UserProfile,
    ) = AlternativesProductUseCase(
        productRepository,
        scoreLevelsRepository,
        storesManager,
        userProfile,
    )

    @Provides
    @Singleton
    fun provideAutoCompleteUseCase(productSearchRepository: ProductSearchRepository) =
        AutoCompleteUseCase(productSearchRepository)

    @Provides
    @Singleton
    fun provideUserMemoCrudUseCase(userMemoRepository: UserMemoRepository): UserMemoCrudUseCase {
        return UserMemoCrudUseCase(userMemoRepository)
    }

    @Provides
    @Singleton
    fun provideResetAppDataUseCase(restAppDataManager: ResetAppDataManager): ResetAppDataUseCase {
        return ResetAppDataUseCase(restAppDataManager)
    }

    @Provides
    @Singleton
    fun provideRemoteActionUseCase(remoteActionsRepository: RemoteActionsRepository): RemoteActionUseCase {
        return RemoteActionUseCase(remoteActionsRepository)
    }

    @Provides
    @Singleton
    fun provideRemoteOrderStatusConfigUseCase(
        remoteOrderStatusRepository: RemoteOrderStatusRepository,
    ): GetRemoteOrderStatusConfigUseCase {
        return GetRemoteOrderStatusConfigUseCase(remoteOrderStatusRepository)
    }

    @Provides
    @Singleton
    fun provideGasStationUseCase(
        gasStationRepository: GasStationRepository,
        storeLocalRepository: UserLocalStoreRepository,
        localPreferences: LocalPreferences,
    ): GasStationUseCase {
        return GasStationUseCase(gasStationRepository, storeLocalRepository, localPreferences)
    }

    @Provides
    @Singleton
    fun provideUniqueIdGenerator(context: Context): UniqueIdGenerator {
        return UniqueIdGeneratorImp(context)
    }

    @Provides
    @Singleton
    fun provideDmpUseCase(
        uniqueIdGenerator: UniqueIdGenerator,
        dmpRepository: DmpRepository,
    ): DmpTagUseCase = DmpTagUseCase(dmpRepository, uniqueIdGenerator)

    @Provides
    @Singleton
    fun provideManageAuthUseCase(
        authStateManager: AuthStateManager,
        syncAccountService: SyncAccountService,
        urlEnvConfig: UrlEnvConfig,
    ): ManageAuthUseCase {
        return ManageAuthUseCase(
            authStateManager,
            syncAccountService,
            urlEnvConfig,
        )
    }

    @Provides
    @Singleton
    fun provideRemoteOnboardingUseCase(
        remoteOnboardingTemplatesRepo: RemoteOnboardingTemplatesRepo,
        userProfile: UserProfile,
        remotePilotPdvRepo: RemotePilotPdvRepo,
        userLocalStoreRepository: UserLocalStoreRepository,
    ): GetRemoteOnboardingTemplatesUseCase {
        return GetRemoteOnboardingTemplatesUseCase(
            remoteOnboardingTemplatesRepo,
            userProfile,
            remotePilotPdvRepo,
            userLocalStoreRepository,
        )
    }

    @Provides
    @Singleton
    fun provideRemotePilotPdvUseCase(): GetRemotePilotPdvUseCase {
        return GetRemotePilotPdvUseCase()
    }

    @Provides
    @Singleton
    fun provideLuckyCartUseCase(
        luckyCartRepository: LuckyCartRepository,
        storesManager: UserStoresManager,
    ) =
        LuckyCartUseCase(
            luckyCartRepository = luckyCartRepository,
            storesManager = storesManager,
        )

    @Provides
    @Singleton
    fun provideCheckCartBeforeAuthUseCase(
        shoppingCartRepository: ShoppingCartRepository,
        serverCartsRepository: ServerCartsRepository,
        userStoreManager: UserStoresManager,
        onlinePreferences: OnlinePreferences,
        cartsSyncerJobsRepository: CartsSyncerJobsRepository,
    ) =
        MergeCartsOnAuthUseCase(
            shoppingCartRepository = shoppingCartRepository,
            serverCartsRepository = serverCartsRepository,
            userStoreManager = userStoreManager,
            onlinePreferences = onlinePreferences,
            cartsSyncerJobsRepository = cartsSyncerJobsRepository,
        )

    @Provides
    @Singleton
    fun provideSignOutUseCase(
        authStateManager: AuthStateRepository,
        onlinePreferences: OnlinePreferences,
        userSession: UserSession,
        syncAccountInteractor: SyncAccountInteractor,
        loyaltyRepository: LoyaltyRepository,
    ) = SignOutUseCase(
        authStateManager,
        onlinePreferences,
        userSession,
        syncAccountInteractor,
        loyaltyRepository,
    )

    @Provides
    @Singleton
    fun provideRemoteParamsUseCase(remoteParamsRepository: RemoteParamsRepository): RemoteParamsUseCase {
        return RemoteParamsUseCase(remoteParamsRepository)
    }

    @Provides
    @Singleton
    fun provideRecommendationUseCase(
        recommendationRepository: RecommendationRepository,
        userStoresManager: UserStoresManager,
        recommendationParamsRepository: RecommendationParamsRepository,
        shoppingCartRepository: ShoppingCartRepository,
    ): RecommendationUseCase {
        return RecommendationUseCase(
            userStoresManager,
            recommendationRepository,
            recommendationParamsRepository = recommendationParamsRepository,
            shoppingCartRepository = shoppingCartRepository,
        )
    }

    @Provides
    @Singleton
    fun provideIncidentsUseCase(
        incidentsRepository: IncidentsRepository,
        userStoresManager: UserStoresManager,
    ): IncidentsUseCase {
        return IncidentsUseCase(incidentsRepository, userStoresManager)
    }

    @Provides
    @Singleton
    fun provideRestPasswordUseCase(resetPasswordRepository: ResetPasswordRepository): ResetPasswordUseCase = ResetPasswordUseCase(resetPasswordRepository)

    @Provides // No singleton, as this usecase store a local state of the current prospectus.
    fun provideProspectusProductsUseCase(
        userLocalStoreRepository: UserLocalStoreRepository,
        prospectusRepository: ProspectusRepository,
    ): ProspectusProductsUseCase {
        return ProspectusProductsUseCase(userLocalStoreRepository, prospectusRepository)
    }

    @Provides
    fun provideRetailMediaUseCase(
        oldUseCase: OldRetailMediaUseCase,
        newUsesCase: EmbeddedRetailMediaUsesCase,
    ): RetailMediaUseCase {
        return RetailMediaGatewayUseCases(
            oldUseCase = oldUseCase,
            newUsesCase = newUsesCase,
        )
    }

    @Provides
    @Singleton
    fun provideOldRetailMediaUseCase(
        oldRetailMediaRepository: OldRetailMediaRepository,
        productSearchRepository: ProductSearchRepository,
        shopRepository: ShopRepository,
        storesManager: UserStoresManager,
        uniqueIdGenerator: UniqueIdGenerator,
    ): OldRetailMediaUseCase {
        return OldRetailMediaUseCase(
            oldRetailMediaRepository,
            productSearchRepository,
            storesManager,
            shopRepository,
            uniqueIdGenerator,
        )
    }

    @Provides
    @Singleton
    fun provideNewRetailMediaUseCase(
        retailMediaAdsRepository: RetailMediaAdsRepository,
        storesManager: UserStoresManager,
    ): EmbeddedRetailMediaUsesCase {
        return EmbeddedRetailMediaUsesCase(
            repository = retailMediaAdsRepository,
            storesManager = storesManager,
        )
    }

    @Provides
    fun provideAccountWalletUseCase(
        onlinePreferences: OnlinePreferences,
        accountService: AccountService,
        userLocalStoreRepository: UserLocalStoreRepository,
    ) = AccountWalletUseCase(onlinePreferences, accountService, userLocalStoreRepository)

    @Provides
    fun provideAccountAdvantagesUseCase(
        loyaltyRepository: LoyaltyRepository,
        advantagesRepository: AdvantagesRepository,
        couponsInteractor: GetUserCouponsInteractor,
        userProfile: UserProfile,
        accountService: AccountService,
        remoteParamsRepository: RemoteParamsRepository,
        now: Now,
    ) = AccountAdvantagesUseCase(
        loyaltyRepository,
        advantagesRepository,
        couponsInteractor,
        userProfile,
        accountService,
        remoteParamsRepository,
        now,
    )

    @Provides
    fun provideCustomOffersUseCase(
        repo: AdvantagesRepository,
        userProfile: UserProfile,
        storesManager: UserStoresManager,
        scoreLevelsRepository: ScoreLevelsRepository,
    ) = CustomOffersUseCase(repo, userProfile, storesManager, scoreLevelsRepository)

    @Provides
    fun provideTicketsUseCase(
        repository: TicketsRepository,
        userProfile: UserProfile,
    ) = TicketsUseCase(
        repository,
        userProfile,
    )

    @Provides
    fun provideGamesUseCase(
        repository: GamesRepository,
        userProfile: UserProfile,
    ) = GamesUseCase(
        repository,
        userProfile,
    )

    @Provides
    fun provideCommunityUseCase(
        repo: CommunityRepository,
        userProfile: UserProfile,
        remoteParamsRepository: RemoteParamsRepository,
    ) = CommunityFamilyUseCase(repo, userProfile, remoteParamsRepository)

    @Provides
    @Singleton
    fun provideQuantityUpdateUseCase(
        shoppingCartRepository: ShoppingCartRepository,
        userSession: UserSession,
        cartsSyncerJobsRepository: CartsSyncerJobsRepository,
    ) = QuantityUpdateUseCase(shoppingCartRepository, userSession, cartsSyncerJobsRepository)

    @Provides
    fun provideItmOrdersUseCase(
        userProfile: UserProfile,
        ordersPlacedRepository: OrdersPlacedRepository,
        userLocalStoreRepository: UserLocalStoreRepository,
    ) = ItmOrdersUseCase(userProfile, ordersPlacedRepository, userLocalStoreRepository)

    @Provides
    @Singleton
    fun provideSubstitutionUseCase(
        shoppingCartRepository: ShoppingCartRepository,
        cartsSyncerJobsRepository: CartsSyncerJobsRepository,
    ) = SubstitutionUseCase(shoppingCartRepository, cartsSyncerJobsRepository)

    @Provides
    @Singleton
    fun provideFreeShippingConditionUseCase(
        shoppingCart: ShoppingCart,
        storeRepository: StoreRepository,
        storesManager: UserStoresManager,
        remoteParamsRepository: RemoteParamsRepository,
    ) = FreeShippingConditionUseCase(
        shoppingCart,
        storeRepository,
        storesManager,
        remoteParamsRepository,
    )

    @Provides
    fun provideMkpSellerContactUserCases(
        repository: MkpSellerContactRepository,
        userProfile: UserProfile,
    ): MkpSellerContactUseCases = MkpSellerContactUseCases(
        repository = repository,
        userProfile = userProfile,
    )

    @Provides
    fun provideGetMkpSellerInfoUseCase(
        repository: MkpSellerInfoRepository,
    ): GetMkpSellerInfoUseCase {
        return GetMkpSellerInfoUseCase(repository)
    }

    @Provides
    fun provideEditShippingAddressUseCase(
        geolocationRepository: GeolocationRepository,
        userAddressesRepository: UserAddressesRepository,
        onlinePreferences: OnlinePreferences,
    ) = EditShippingAddressUseCase(
        geolocationRepository,
        userAddressesRepository,
        onlinePreferences,
    )

    @Provides
    fun provideGetMkpSellerEvaluationsUseCase(
        repository: MkpSellerInfoRepository,
    ): GetMkpSellerEvaluationsUseCase {
        return GetMkpSellerEvaluationsUseCase(repository)
    }

    @Provides
    fun provideSearchAddressSuggestionUsesCase(repository: SearchAddressSuggestionRepository) =
        SearchAddressSuggestionUsesCase(repository)

    @Provides
    fun provideReverseAddressUsesCase(
        locationSource: LocationSource,
        repository: StoreSearchAddressRepository,
    ) = GeoLocationUsesCase(
        locationSource = locationSource,
        repository = repository,
    )

    @Provides
    fun provideSearchStoresUseCase(storeRepository: StoreRepository) =
        SearchStoresUseCase(storeRepository)

    @Provides
    fun provideActionOnAddToCartUseCase(
        shoppingCartRepository: ShoppingCartRepository,
        onboardingRepository: OnboardingRepository,
        userSession: UserSession,
        remoteParamsRepository: RemoteParamsRepository,
    ) = ActionOnAddToCartUseCase(
        shoppingCartRepository,
        onboardingRepository,
        userSession,
        remoteParamsRepository,
    )

    @Singleton
    @Provides
    fun provideCartsStateUseCase(
        shoppingCartRepository: ShoppingCartRepository,
        userStoresManager: UserStoresManager,
    ) = CartsStateUseCase(
        shoppingCartRepository = shoppingCartRepository,
        storesManager = userStoresManager,
        appScope = GlobalScope,
    )

    @OptIn(DelicateCoroutinesApi::class)
    @Singleton
    @Provides
    fun provideCartsSyncerUseCase(
        userStoreManager: UserStoresManager,
        onlinePreferences: OnlinePreferences,
        cartRepository: ShoppingCartRepository,
        serverCartsRepository: ServerCartsRepository,
        cartsSyncerJobsRepository: CartsSyncerJobsRepository,
        syncer: ShoppingCartSyncer,
        exceptionReporter: ExceptionReporter,
    ) = CartsSyncerUseCase(
        userStoreManager = userStoreManager,
        onlinePreferences = onlinePreferences,
        cartRepository = cartRepository,
        serverCartsRepository = serverCartsRepository,
        cartsSyncerJobsRepository = cartsSyncerJobsRepository,
        appScope = GlobalScope,
        syncer = syncer,
        exceptionReporter = exceptionReporter,
    )

    @Provides
    fun provideTensionCartUseCase(
        onlinePreferences: OnlinePreferences,
        userStoresManager: UserStoresManager,
        repository: LuckyCartRepository,
        productSearchRepository: ProductSearchRepository,
        shoppingCartRepository: ShoppingCartRepository,
    ) = TensionCartUseCase(
        onlinePreferences = onlinePreferences,
        userStoreManager = userStoresManager,
        repository = repository,
        productSearchRepository = productSearchRepository,
        localShoppingCartRepository = shoppingCartRepository,
    )

    @Provides
    fun provideShoppingCartsUseCase(
        shoppingCartRepository: ShoppingCartRepository,
        cartsSyncerJobsRepository: CartsSyncerJobsRepository,
        serverCartsRepository: ServerCartsRepository,
        onlinePreferences: OnlinePreferences,
        productCategoryRepository: ProductCategoryRepository,
    ) = ShoppingCartsUseCase(
        shoppingCartRepository = shoppingCartRepository,
        cartsSyncerJobsRepository = cartsSyncerJobsRepository,
        onlinePreferences = onlinePreferences,
        serverCartsRepository = serverCartsRepository,
        productCategoryRepository = productCategoryRepository,
    )

    @Provides
    fun provideMkpSellerRatingUseCase(
        mkpSellerRatingRepository: MkpSellerRatingRepository,
        onlinePreferences: OnlinePreferences,
    ) =
        MkpSellerRatingUseCase(mkpSellerRatingRepository, onlinePreferences)

    @Provides
    fun provideIsFreshVisitorUseCase(
        userSession: UserSession,
        userLocalStoreRepository: UserLocalStoreRepository,
    ): IsFreshVisitorUseCase {
        return IsFreshVisitorUseCase(userSession, userLocalStoreRepository)
    }

    @Provides
    fun provideManageAuthSuccessUseCase(
        userLocalStoreRepository: UserLocalStoreRepository,
    ) = ManageAuthSuccessUseCase(userLocalStoreRepository)

    @Provides
    fun provideUpdateSocialAccountUseCase(
        accountService: AccountService,
        onlinePreferences: OnlinePreferences,
        userLocalStoreRepository: UserLocalStoreRepository,
    ) = UpdateSocialAccountUseCase(
        accountService,
        onlinePreferences,
        userLocalStoreRepository,
    )

    @Provides
    fun provideUpdateAccountInformationsUseCase(
        accountService: AccountService,
        onlinePreferences: OnlinePreferences,
    ) = UpdateAccountInformationsUseCase(
        accountService,
        onlinePreferences,
    )

    @Provides
    fun provideFetchDataLayerUseCase(
        dataLayerRepository: DataLayerRepository,
        authStateRepository: AuthStateRepository,
        exceptionReporter: ExceptionReporter,
    ): FetchDataLayerUseCase {
        return FetchDataLayerUseCase(dataLayerRepository, exceptionReporter, authStateRepository)
    }

    @Provides
    fun provideManageIncompleteAccountUseCase(
        onlinePreferences: OnlinePreferences,
        userLocalStoreRepository: UserLocalStoreRepository,
    ): ManageIncompleteAccountUseCase {
        return ManageIncompleteAccountUseCase(onlinePreferences, userLocalStoreRepository)
    }

    @Provides
    fun provideCheckoutAuthenticationUseCase(
        shoppingCart: ShoppingCart,
        storesManager: UserStoresManager,
    ) = CheckoutAuthenticationUseCase(shoppingCart, storesManager)

    @Provides
    fun provideCreateLoyaltyCardUseCase(
        loyaltyRepository: LoyaltyRepository,
        onlinePreferences: OnlinePreferences,
    ) = CreateLoyaltyCardUseCase(loyaltyRepository, onlinePreferences)

    @Provides
    fun provideEncapProductUseCase(
        repo: EndCapRepository,
    ): EndCapUseCase {
        return EndCapUseCase(repo)
    }

    @Provides
    fun provideConsumerPromotionProductUseCase(
        repo: ConsumerPromotionProductRepository,
        userProfile: UserProfile,
        userSession: UserSession,
    ): ConsumerPromotionProductUseCase {
        return ConsumerPromotionProductUseCase(repo, userProfile, userSession)
    }
}
