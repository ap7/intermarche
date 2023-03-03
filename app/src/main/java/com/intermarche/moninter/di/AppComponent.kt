package com.intermarche.moninter.di

import com.intermarche.moninter.di.marketplace.MkpSellerContactModule
import com.intermarche.moninter.statup.ABTestInitializer
import com.intermarche.moninter.statup.ConsentManagerInitializer
import com.intermarche.moninter.statup.DynatraceInitializer
import com.intermarche.moninter.statup.PixieTagManagerInitializer
import com.intermarche.moninter.statup.ProductCategoryRefreshStrategyInitializer
import com.intermarche.moninter.statup.ShoppingCartSyncerStartUpWorkerInitializer
import com.intermarche.moninter.statup.SmartConsoRefreshStrategyInitializer
import com.intermarche.moninter.statup.TagManagerInitializer
import com.intermarche.moninter.statup.UniqueIdGeneratorInitializer
import com.intermarche.moninter.system.LinkDispatcherActivity
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.BuildTypeActivity
import com.intermarche.moninter.ui.CriticalIncidentActivity
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.SignOutActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.advantages.LoyaltyAdvantagesActivity
import com.intermarche.moninter.ui.account.consomieux.AccountConsoMieuxActivity
import com.intermarche.moninter.ui.account.consomieux.BilanConsoReportsActivity
import com.intermarche.moninter.ui.account.consomieux.BilanConsoReportsFragment
import com.intermarche.moninter.ui.account.consomieux.BilanConsoSavingsActivity
import com.intermarche.moninter.ui.account.consomieux.BilanConsoSpendableActivity
import com.intermarche.moninter.ui.account.consomieux.bilanconso.AlternativesProductActivity
import com.intermarche.moninter.ui.account.consomieux.bilanconso.BilanConsoProductByScoreActivity
import com.intermarche.moninter.ui.account.faq.detail.AccountFAQDetailActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDeleteActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.AvailableVouchersFragment
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.LoadedVouchersFragment
import com.intermarche.moninter.ui.account.loyalty.voucher.VoucherDetailsActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.VouchersFiltersFragment
import com.intermarche.moninter.ui.account.loyalty.voucher.VouchersFiltersListFragment
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.account.management.AccountConnectedFragment
import com.intermarche.moninter.ui.account.management.AccountConnectedFragmentNew
import com.intermarche.moninter.ui.account.management.AccountCredentialsSuccessActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.AccountNotConnectedFragment
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoActivity
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoActivityLegacy
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressActivity
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressMainFragment
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressRestrictZipcodeFragment
import com.intermarche.moninter.ui.account.management.address.EditShippingAddressActivity
import com.intermarche.moninter.ui.account.management.deletion.AccountDeletionActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.account.management.discount.AccountCouponsFragment
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountCodeDetailsFragment
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountCodesFragment
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsActivityLegacy
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsMainFragment
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity
import com.intermarche.moninter.ui.account.management.smartconso.form.ConsoMieuxPrefsActivity
import com.intermarche.moninter.ui.account.management.smartconso.form.recap.ConsoMieuxRecapActivity
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingActivity
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingFragment
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoOptinActivity
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoMilestoneActivity
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneDialogFragment
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.account.ordersList.AccountOrdersListActivity
import com.intermarche.moninter.ui.account.ordersList.InterMarcheOrderListFragment
import com.intermarche.moninter.ui.account.ordersList.MarketPlaceOrdersListFragment
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.details.TicketDetailActivity
import com.intermarche.moninter.ui.account.resetPassword.EmailConfirmationResetPasswordActivity
import com.intermarche.moninter.ui.account.resetPassword.NewPasswordActivity
import com.intermarche.moninter.ui.account.resetPassword.NewPasswordConfirmationActivity
import com.intermarche.moninter.ui.account.resetPassword.PasswordResetRequestActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormDetailsActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormThemesActivity
import com.intermarche.moninter.ui.account.sav.AccountSavThemesActivity
import com.intermarche.moninter.ui.account.sav.OrdersListSavActivity
import com.intermarche.moninter.ui.account.sav.SendMessageSavActivity
import com.intermarche.moninter.ui.account.signup.SignUpSuccessActivity
import com.intermarche.moninter.ui.cart.cartitemcomment.CartItemCommentActivity
import com.intermarche.moninter.ui.cart.recommendation.CartRecommendationFragment
import com.intermarche.moninter.ui.cart.view.ProductReplacementLegacyFragment
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.auth.AuthenticationActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpSuccessActivity
import com.intermarche.moninter.ui.communities.CommunitiesActivity
import com.intermarche.moninter.ui.communities.babies.CommunityBabyActivity
import com.intermarche.moninter.ui.communities.budget.CommunityBudgetActivity
import com.intermarche.moninter.ui.communities.families.CommunityFamilyActivity
import com.intermarche.moninter.ui.communities.families.attachment.CommunityFamilyAttachmentActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.favourite.FavouriteProductsActivity
import com.intermarche.moninter.ui.favourite.FavouriteShoppingListDetailsActivity
import com.intermarche.moninter.ui.favourite.FavouriteShoppingListsActivity
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment
import com.intermarche.moninter.ui.favourite.memo.GroceryMemoActivity
import com.intermarche.moninter.ui.favourite.memo.MemoInputActivity
import com.intermarche.moninter.ui.favourite.memo.search.MemoSearchActivity
import com.intermarche.moninter.ui.favourite.memo.search.MemoSearchFragment
import com.intermarche.moninter.ui.favourite.ocr.OCRActivity
import com.intermarche.moninter.ui.feedback.FeedbackActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.home.v2.HomeCustomisationActivity
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerEvaluationsListActivity
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoActivity
import com.intermarche.moninter.ui.mkp.selleroffer.MkpSellerOfferActivity
import com.intermarche.moninter.ui.mkp.selleroffer.products.MkpSellerListProductFragment
import com.intermarche.moninter.ui.mobileLanding.MobileLandingActivity
import com.intermarche.moninter.ui.notification.NotificationCenterActivity
import com.intermarche.moninter.ui.offers.CustomOfferProductsActivity
import com.intermarche.moninter.ui.offers.CustomOffersActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.onboarding.OnboardingFragment
import com.intermarche.moninter.ui.order.itm.OrderDetailActivity
import com.intermarche.moninter.ui.order.mkp.MKPOrderDetailActivity
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactActivity
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactDiscussionDetailFragment
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactDiscussionsListFragment
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactFormFragment
import com.intermarche.moninter.ui.order.mkp.rating.SellerRatingFormActivity
import com.intermarche.moninter.ui.pdmGenerator.PDMGeneratorActivity
import com.intermarche.moninter.ui.product.GaugeExplanationDialogFragment
import com.intermarche.moninter.ui.product.ScoreInnitExplanationDialogFragment
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationActivity
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationSourcesActivity
import com.intermarche.moninter.ui.product.details.PreferencesNutritionInnitListingActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsImageFragment
import com.intermarche.moninter.ui.product.details.ProductImageZoomActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamilyFragment
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.prospectus.prosprectusList.ProspectusListActivity
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.ui.quickShopping.QuickShoppingActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationProductListFragment
import com.intermarche.moninter.ui.scan.ScanHistoryActivity
import com.intermarche.moninter.ui.search.ScanStoreNoEcommerceEmptyStateActivity
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.scanResult.ProductQuickViewFragment
import com.intermarche.moninter.ui.search.scanResult.ScanEmptyFragment
import com.intermarche.moninter.ui.search.scanResult.ScanProductDetailsFragment
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.splash.BaseAppLauncherActivity
import com.intermarche.moninter.ui.splash.QueueActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.stickers.ShareStickersActivity
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.ui.store.FilterStoreLocatorFragment
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.delivery.TimeSlotsFragment
import com.intermarche.moninter.ui.store.details.StoreDetailActivity
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordDialogFragment
import com.intermarche.moninter.ui.store.shop.defaultList.ShopProductDefaultListFragment
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.shop.view.ShopCategoryFragment
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogFragment
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityV2
import com.intermarche.moninter.ui.store.storeLocator.address.search.StoreLocatorSearchAddressFragment
import com.intermarche.moninter.ui.store.storeLocator.map.StoresMapFragment
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresListFragment
import com.intermarche.moninter.ui.substitution.SubstitutionActivity
import com.intermarche.moninter.ui.tagdebug.TagDebugActivity
import com.intermarche.moninter.ui.tagdebug.TagDebugDetailActivity
import com.intermarche.moninter.ui.tos.TosActivity
import com.intermarche.moninter.ui.tos.TosFragment
import com.intermarche.moninter.ui.widget.GaClickListener
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        AppModule::class,
        DataModule::class,
        NetworkModule::class,
        DomainModule::class,
        MkpSellerContactModule::class,
        BarCodeScannerModule::class
    ]
)
@Suppress("TooManyFunctions")
interface AppComponent {

    fun signUpComponentBuilder(): SignUpComponent.Builder
    fun signInComponentBuilder(): SignInComponent.Builder
    fun checkoutComponentBuilder(): CheckoutComponent.Builder
    fun filterComponentBuilder(): FilterComponent.Builder

    fun inject(activity: BuildTypeActivity)
    fun inject(activity: BaseAppLauncherActivity)
    fun inject(activity: StoreDetailActivity)
    fun inject(activity: StoreLocatorActivity)
    fun inject(activity: StoreLocatorActivityV2)
    fun inject(fragment: StoreLocatorSearchAddressFragment)
    fun inject(fragment: StoresListFragment)
    fun inject(fragment: StoresMapFragment)
    fun inject(activity: SearchActivity)
    fun inject(activity: LoyaltyActivity)
    fun inject(activity: LoyaltyAuthenticationActivity)
    fun inject(activity: LoyaltyDeleteActivity)
    fun inject(activity: AccountActivity)
    fun inject(activity: AccountNotConnectedFragment)
    fun inject(activity: AccountDeletionActivity)
    fun inject(activity: AccountSavThemesActivity)
    fun inject(activity: AccountHelpActivity)
    fun inject(activity: AccountInfoActivity)
    fun inject(activity: AccountInfoActivityLegacy)
    fun inject(activity: ItmConnectActivity)
    fun inject(activity: ShoppingCartActivity)
    fun inject(activity: ScanHistoryActivity)
    fun inject(activity: AlternativesProductActivity)
    fun inject(activity: BilanConsoProductByScoreActivity)
    fun inject(activity: HomeActivity)
    fun inject(activity: ProductUniversesActivity)
    fun inject(activity: ProductShelvesActivity)
    fun inject(activity: ProductFamiliesActivity)
    fun inject(activity: FavouriteProductsActivity)
    fun inject(activity: FavouriteShoppingListsActivity)
    fun inject(activity: FavouriteShoppingListDetailsActivity)
    fun inject(activity: FavouriteActivity)
    fun inject(fragment: ChooseBetweenShoppingListsDialogFragment)
    fun inject(fragment: ShoppingListEditTextDialogFragment)
    fun inject(fragment: SmartConsoMilestoneActivity)
    fun inject(activity: AuthenticationActivity)
    fun inject(activity: OfflineScreenActivity)
    fun inject(activity: CheckoutSignUpSuccessActivity)
    fun inject(fragment: ProductFamilyFragment)
    fun inject(activity: TimeSlotsActivity)
    fun inject(activity: OrderDetailActivity)
    fun inject(activity: MKPOrderDetailActivity)
    fun inject(activity: MkpSellerContactActivity)
    fun inject(fragment: MkpSellerContactDiscussionsListFragment)
    fun inject(fragment: MkpSellerContactDiscussionDetailFragment)
    fun inject(activity: MkpSellerContactFormFragment)
    fun inject(activity: AccountEditShippingAddressActivity)
    fun inject(activity: EditShippingAddressActivity)
    fun inject(activity: AccountEditBillingAddressActivity)
    fun inject(activity: SmartConsoPrefencesRecapActivity)
    fun inject(activity: SmartConsoPreferencesQuestionnaireActivity)
    fun inject(activity: ConsoMieuxRecapActivity)
    fun inject(activity: ConsoMieuxPrefsActivity)
    fun inject(activity: SmartConsoQuestionsFilterActivity)
    fun inject(activity: NotificationsActivity)
    fun inject(activity: ShopActivity)
    fun inject(activity: ShopCategoryFragment)
    fun inject(fragment: RequestCellPhoneDialogFragment)
    fun inject(activity: SignUpSuccessActivity)
    fun inject(activity: FullScreenLoyaltyCardActivity)
    fun inject(activity: OnboardingActivity)
    fun inject(fragment: OnboardingFragment)
    fun inject(fragment: PrivateStorePasswordDialogFragment)
    fun inject(activity: FeedbackActivity)
    fun inject(fragment: AccountEditShippingAddressMainFragment)
    fun inject(fragment: AccountEditShippingAddressRestrictZipcodeFragment)
    fun inject(activity: ProductDetailsActivity)
    fun inject(fragment: ChooseBetweenStoresDialogFragment)
    fun inject(activity: SocialAccountCompletionActivity)
    fun inject(fragment: AvailableVouchersFragment)
    fun inject(fragment: LoadedVouchersFragment)
    fun inject(fragment: VouchersFiltersFragment)
    fun inject(fragment: VouchersFiltersListFragment)
    fun inject(activity: DownloadableVouchersActivity)
    fun inject(activity: VoucherDetailsActivity)
    fun inject(substitutionActivity: SubstitutionActivity)
    fun inject(linkDispatcherActivity: LinkDispatcherActivity)
    fun inject(activity: AccountCompletionActivity)
    fun inject(fragment: AccountConnectedFragment)
    fun inject(fragment: AccountConnectedFragmentNew)
    fun inject(activity: AccountDiscountsActivityLegacy)
    fun inject(fragment: AccountDiscountsMainFragment)
    fun inject(fragment: AccountCouponsFragment)
    fun inject(fragment: AccountDiscountCodesFragment)
    fun inject(fragment: AccountDiscountCodeDetailsFragment)
    fun inject(fragment: QuantityPickerDialog)
    fun inject(activity: CheckoutConflictActivity)
    fun inject(activity: CartItemCommentActivity)
    fun inject(activity: EmailActivationActivity)
    fun inject(fragment: TimeSlotsFragment)
    fun inject(activity: SendMessageSavActivity)
    fun inject(activity: OrdersListSavActivity)
    fun inject(activity: SearchBarCodeScannerActivity)
    fun inject(activity: SimpleBarCodeScannerActivity)

    fun inject(fragment: FilterStoreLocatorFragment)
    fun inject(fragment: MarketPlaceOrdersListFragment)
    fun inject(fragment: InterMarcheOrderListFragment)

    fun inject(activity: AccountOrdersListActivity)
    fun inject(activity: HomeCustomisationActivity)
    fun inject(activity: SignOutActivity)
    fun inject(gaClickListener: GaClickListener)
    fun inject(activity: AccountCredentialsSuccessActivity)
    fun inject(fragment: ProductDetailsImageFragment)
    fun inject(signInDialog: SignInDialog)
    fun inject(activity: ProductImageZoomActivity)
    fun inject(accountContactFormThemesActivity: AccountContactFormThemesActivity)
    fun inject(accountContactFormDetailsActivity: AccountContactFormDetailsActivity)
    fun inject(notificationCenterActivity: NotificationCenterActivity)
    fun inject(navigableActivity: NavigableActivity)
    fun inject(activity: OrdersHistoryActivity)
    fun inject(activity: TicketDetailActivity)
    fun inject(activity: AccountAdvantagesActivity)
    fun inject(activity: CommunitiesActivity)
    fun inject(activity: CommunityFamilyActivity)
    fun inject(activity: CommunityFamilyAttachmentActivity)
    fun inject(activity: CustomOffersActivity)
    fun inject(activity: CustomOfferProductsActivity)
    fun inject(activity: CommunityBabyActivity)
    fun inject(activity: CommunityBudgetActivity)
    fun inject(navigableActivity: BaseShoppingCartToolbarActivity)
    fun inject(activity: QuickShoppingActivity)
    fun inject(navigableActivity: NavigableShoppingCartToolbarActivity)
    fun inject(mobileLandingActivity: MobileLandingActivity)
    fun inject(faqActivity: AccountFAQActivity)
    fun inject(faqActivity: AccountFAQDetailActivity)
    fun inject(additivesActivity: ProductAdditivesExplanationActivity)
    fun inject(additivesSourcesActivity: ProductAdditivesExplanationSourcesActivity)
    fun inject(queueActivity: QueueActivity)
    fun inject(scoreInnitExplanationDialogFragment: ScoreInnitExplanationDialogFragment)
    fun inject(gaugeExplanationDialogFragment: GaugeExplanationDialogFragment)

    fun inject(tagDebugActivity: TagDebugActivity)
    fun inject(tagDebugDetailActivity: TagDebugDetailActivity)

    fun inject(smartConsoOptinActivity: SmartConsoOptinActivity)
    fun inject(smartConsoOnBoardingActivity: SmartConsoOnBoardingActivity)
    fun inject(smartConsoOnBoardingFragment: SmartConsoOnBoardingFragment)
    fun inject(booleanRadioGroup: BooleanRadioGroup)
    fun inject(preferencesNutritionInnitListingActivity: PreferencesNutritionInnitListingActivity)
    fun inject(tosFragment: TosFragment)
    fun inject(tosActivity: TosActivity)
    fun inject(activity: ScanStoreNoEcommerceEmptyStateActivity)
    fun inject(productQuickViewFragment: ProductQuickViewFragment)
    fun inject(productDetailsFragment: ProductDetailsFragment)
    fun inject(productDetailsFragment: ScanProductDetailsFragment)
    fun inject(scanEmptyFragment: ScanEmptyFragment)
    fun inject(activity: StickersActivity)
    fun inject(activity: ShareStickersActivity)
    fun inject(activity: AccountConsoMieuxActivity)
    fun inject(activity: LoyaltyAdvantagesActivity)
    fun inject(activity: BilanConsoSavingsActivity)
    fun inject(activity: BilanConsoSpendableActivity)
    fun inject(activity: BilanConsoReportsActivity)
    fun inject(activity: BilanConsoReportsFragment)
    fun inject(activity: GroceryMemoActivity)
    fun inject(activity: MemoInputActivity)
    fun inject(activity: MemoSearchActivity)
    fun inject(memoSearchFragment: MemoSearchFragment)
    fun inject(pdmGeneratorActivity: PDMGeneratorActivity)

    fun inject(activity: FlutterProspectusActivity)
    fun inject(recommendationActivity: RecommendationActivity)
    fun inject(recommendationProductListFragment: RecommendationProductListFragment)
    fun inject(productReplacementLegacyFragment: ProductReplacementLegacyFragment)
    fun inject(cartRecommendationFragment: CartRecommendationFragment)

    fun inject(activity: PasswordResetRequestActivity)
    fun inject(activity: EmailConfirmationResetPasswordActivity)
    fun inject(activity: NewPasswordActivity)
    fun inject(activity: NewPasswordConfirmationActivity)
    fun inject(activity: OCRActivity)
    fun inject(activity: GalleriesActivity)
    fun inject(activity: MkpSellerEvaluationsListActivity)
    fun inject(activity: MkpSellerInfoActivity)
    fun inject(activity: MkpSellerOfferActivity)
    fun inject(activity: ProspectusListActivity)
    fun inject(activity: SellerRatingFormActivity)

    fun inject(fragment: ShopProductDefaultListFragment)
    fun inject(uniqueIdGeneratorStartup: UniqueIdGeneratorInitializer)
    fun inject(productCategoryRefreshStrategyStartUp: ProductCategoryRefreshStrategyInitializer)
    fun inject(
        shoppingCartSyncerStartUpWorkerInitializer: ShoppingCartSyncerStartUpWorkerInitializer
    )

    fun inject(smartConsoRefreshStrategyInitializer: SmartConsoRefreshStrategyInitializer)
    fun inject(fragment: MkpSellerListProductFragment)
    fun inject(pixieTagManagerInitializer: PixieTagManagerInitializer)
    fun inject(tagManagerInitializer: TagManagerInitializer)
    fun inject(dynatraceInitializer: DynatraceInitializer)
    fun inject(abTestInitializer: ABTestInitializer)
    fun inject(criticalIncidentActivity: CriticalIncidentActivity)
    fun inject(consentManagerInitializer: ConsentManagerInitializer)
}
