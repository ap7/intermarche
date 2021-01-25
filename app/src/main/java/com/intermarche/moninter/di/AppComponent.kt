package com.intermarche.moninter.di

import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.system.LinkDispatcherActivity
import com.intermarche.moninter.system.PaymentValidationActivity
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.BuildTypeActivity
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.SignOutActivity
import com.intermarche.moninter.ui.tagdebug.TagDebugActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.faq.detail.AccountFAQDetailActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationLegacyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDeleteActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.tos.TosFragment
import com.intermarche.moninter.ui.account.loyalty.voucher.AvailableVouchersFragment
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.LoadedVouchersFragment
import com.intermarche.moninter.ui.account.loyalty.voucher.VoucherDetailsActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.VouchersFiltersFragment
import com.intermarche.moninter.ui.account.loyalty.voucher.VouchersFiltersListFragment
import com.intermarche.moninter.ui.account.management.*
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressActivity
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressMainFragment
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressRestrictZipcodeFragment
import com.intermarche.moninter.ui.account.management.discount.AccountCouponsFragment
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountCodeDetailsFragment
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountCodesFragment
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsActivity
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsMainFragment
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingActivity
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingFragment
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoOptinActivity
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoMilestoneActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneDialogFragment
import com.intermarche.moninter.ui.account.ordersListMarketPlace.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.ui.account.ordersListMarketPlace.InterMarcheOrderListFragment
import com.intermarche.moninter.ui.account.ordersListMarketPlace.PlaceholderMarketPlaceOrdersListFragment
import com.intermarche.moninter.ui.account.sav.AccountContactFormDetailsActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormThemesActivity
import com.intermarche.moninter.ui.account.sav.AccountSavThemesActivity
import com.intermarche.moninter.ui.account.sav.OrdersListSavActivity
import com.intermarche.moninter.ui.account.sav.SendMessageSavActivity
import com.intermarche.moninter.ui.account.signup.SignUpSuccessActivity
import com.intermarche.moninter.ui.cart.v2.TwoShoppingCartActivity
import com.intermarche.moninter.ui.cart.view.CartItemCommentActivity
import com.intermarche.moninter.ui.cart.view.ProductReplacementActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivityV2
import com.intermarche.moninter.ui.checkout.alcoholwarning.CheckoutAlcoholWarningActivity
import com.intermarche.moninter.ui.checkout.auth.AuthenticationActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpSuccessActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.favourite.FavouriteProductsActivity
import com.intermarche.moninter.ui.favourite.FavouriteShoppingListDetailsActivity
import com.intermarche.moninter.ui.favourite.FavouriteShoppingListsActivity
import com.intermarche.moninter.ui.favourite.GeneralEditTextDialogFragment
import com.intermarche.moninter.ui.feedback.FeedbackActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.home.v2.HomeCustomisationActivity
import com.intermarche.moninter.ui.mobileLanding.MobileLandingActivity
import com.intermarche.moninter.ui.notification.NotificationCenterActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.onboarding.OnboardingFragment
import com.intermarche.moninter.ui.order.OrderDetailActivity
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationActivity
import com.intermarche.moninter.ui.product.ScoreInnitExplanationDialogFragment
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationSourcesActivity
import com.intermarche.moninter.ui.product.details.PreferencesNutritionInnitListingActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsImageFragment
import com.intermarche.moninter.ui.product.details.ProductImageZoomActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamilyFragment
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.intermarche.moninter.ui.prospectus.view.ProspectusFiltersFragment
import com.intermarche.moninter.ui.prospectus.view.ProspectusGridFragment
import com.intermarche.moninter.ui.prospectus.view.ProspectusPagesFragment
import com.intermarche.moninter.ui.prospectus.view.ProspectusSortedListFragment
import com.intermarche.moninter.ui.prospectus.view.ProspectusSubFiltersFragment
import com.intermarche.moninter.ui.search.ScanStoreNoEcommerceEmptyStateActivity
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.shared.views.GaCheckbox
import com.intermarche.moninter.ui.splash.QueueActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.splash.view.SplashFidHelperActivity
import com.intermarche.moninter.ui.store.FilterStoreLocatorFragment
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.delivery.TimeSlotsFragment
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordDialogFragment
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.shop.view.ShopCategoryFragment
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogFragment
import com.intermarche.moninter.ui.substitution.SubstitutionActivity
import com.intermarche.moninter.ui.tagdebug.TagDebugDetailActivity
import com.intermarche.moninter.ui.tos.TosActivity
import com.intermarche.moninter.ui.widget.GaClickListener
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class, DataModule::class, NetworkModule::class, BarcodeScannerModule::class, DomainModule::class])
interface AppComponent {

    fun signUpComponentBuilder(): SignUpComponent.Builder
    fun signInComponentBuilder(): SignInComponent.Builder
    fun checkoutComponentBuilder(): CheckoutComponent.Builder

    fun inject(activity: BuildTypeActivity)
    fun inject(activity: SplashFidHelperActivity)
    fun inject(activity: StoreDetailActivity)
    fun inject(activity: StoreLocatorActivity)
    fun inject(activity: SearchActivity)
    fun inject(activity: LoyaltyActivity)
    fun inject(activity: LoyaltyAuthenticationActivity)
    fun inject(activity: LoyaltyAuthenticationLegacyActivity)
    fun inject(activity: LoyaltyDeleteActivity)
    fun inject(activity: AccountActivity)
    fun inject(activity: AccountNotConnectedFragment)
    fun inject(activity: AccountDeletionActivity)
    fun inject(activity: AccountSavThemesActivity)
    fun inject(activity: AccountHelpActivity)
    fun inject(activity: AccountInfoActivity)
    fun inject(activity: AccountOrdersActivity)
    fun inject(activity: ItmConnectActivity)
    fun inject(activity: ShoppingCartActivity)
    fun inject(activity: HomeActivity)
    fun inject(activity: ProductUniversesActivity)
    fun inject(activity: ProductShelvesActivity)
    fun inject(activity: ProductFamiliesActivity)
    fun inject(activity: FavouriteProductsActivity)
    fun inject(activity: FavouriteShoppingListsActivity)
    fun inject(activity: FavouriteShoppingListDetailsActivity)
    fun inject(activity: FavouriteActivity)
    fun inject(fragment: ChooseBetweenShoppingListsDialogFragment)
    fun inject(fragment: GeneralEditTextDialogFragment)
    fun inject(fragment: SmartConsoMilestoneActivity)
    fun inject(activity: AuthenticationActivity)
    fun inject(activity: CheckoutSignUpSuccessActivity)
    fun inject(fragment: ProductFamilyFragment)
    fun inject(activity: TimeSlotsActivity)
    fun inject(activity: SelectShippingAddressActivity)
    fun inject(activity: OrderDetailActivity)
    fun inject(activity: AccountEditShippingAddressActivity)
    fun inject(activity: AccountEditBillingAddressActivity)
    fun inject(activity: SmartConsoPrefencesRecapActivity)
    fun inject(activity: SmartConsoPreferencesQuestionnaireActivity)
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
    fun inject(activity: ProductReplacementActivity)
    fun inject(fragment: AccountEditShippingAddressMainFragment)
    fun inject(fragment: AccountEditShippingAddressRestrictZipcodeFragment)
    fun inject(activity: ProductDetailsActivity)
    fun inject(fragment: ChooseBetweenStoresDialogFragment)
    fun inject(fragment: AvailableVouchersFragment)
    fun inject(fragment: LoadedVouchersFragment)
    fun inject(fragment: VouchersFiltersFragment)
    fun inject(fragment: VouchersFiltersListFragment)
    fun inject(activity: DownloadableVouchersActivity)
    fun inject(activity: VoucherDetailsActivity)
    fun inject(substitutionActivity: SubstitutionActivity)
    fun inject(linkDispatcherActivity: LinkDispatcherActivity)
    fun inject(prospectusActivity: ProspectusActivity)
    fun inject(prospectusGridFragment: ProspectusGridFragment)
    fun inject(prospectusPagesFragment: ProspectusPagesFragment)
    fun inject(fragment: ProspectusSortedListFragment)
    fun inject(activity: AccountCompletionActivity)
    fun inject(fragment: AccountConnectedFragment)
    fun inject(activity: AccountDiscountsActivity)
    fun inject(fragment: AccountDiscountsMainFragment)
    fun inject(fragment: AccountCouponsFragment)
    fun inject(fragment: AccountDiscountCodesFragment)
    fun inject(fragment: AccountDiscountCodeDetailsFragment)
    fun inject(fragment: ProspectusFiltersFragment)
    fun inject(fragment: ProspectusSubFiltersFragment)
    fun inject(activity: CheckoutConflictActivity)
    fun inject(activity: GalleriesActivity)
    fun inject(activity: CartItemCommentActivity)
    fun inject(activity: EmailActivationActivity)
    fun inject(fragment: TimeSlotsFragment)
    fun inject(activity: SendMessageSavActivity)
    fun inject(appInitializer: MonInterApplication.AppInitializer)
    fun inject(activity: OrdersListSavActivity)
    fun inject(activity: SearchBarCodeScannerActivity)
    fun inject(activity: SimpleBarCodeScannerActivity)

    fun inject(fragment: FilterStoreLocatorFragment)
    fun inject(fragment: PlaceholderMarketPlaceOrdersListFragment)
    fun inject(fragment: InterMarcheOrderListFragment)
    fun inject(activity: AccountOrdersListWithMarketPlaceActivity)
    fun inject(activity: TwoShoppingCartActivity)
    fun inject(activity: HomeCustomisationActivity)
    fun inject(activity: SignOutActivity)
    fun inject(gaClickListener: GaClickListener)
    fun inject(activity: AccountCredentialsSuccessActivity)
    fun inject(fragment: ProductDetailsImageFragment)
    fun inject(signInDialog: SignInDialog)
    fun inject(activity: ProductImageZoomActivity)
    fun inject(wordingService: WordingService)
    fun inject(accountContactFormThemesActivity: AccountContactFormThemesActivity)
    fun inject(accountContactFormDetailsActivity: AccountContactFormDetailsActivity)
    fun inject(notificationCenterActivity: NotificationCenterActivity)
    fun inject(navigableActivity: NavigableActivity)
    fun inject(bavigableActivity: BaseShoppingCartToolbarActivity)
    fun inject(bavigableActivity: NavigableShoppingCartToolbarActivity)
    fun inject(mobileLandingActivity: MobileLandingActivity)
    fun inject(faqActivity: AccountFAQActivity)
    fun inject(faqActivity: AccountFAQDetailActivity)
    fun inject(additivesActivity: ProductAdditivesExplanationActivity)
    fun inject(additivesSourcesActivity: ProductAdditivesExplanationSourcesActivity)
    fun inject(queueActivity: QueueActivity)
    fun inject(scoreInnitExplanationDialogFragment: ScoreInnitExplanationDialogFragment)
    fun inject(paymentValidationActivity: PaymentValidationActivity)

    fun inject(tagDebugActivity: TagDebugActivity)
    fun inject(tagDebugDetailActivity: TagDebugDetailActivity)

    fun inject(smartConsoOptinActivity: SmartConsoOptinActivity)
    fun inject(smartConsoOnBoardingActivity: SmartConsoOnBoardingActivity)
    fun inject(smartConsoOnBoardingFragment: SmartConsoOnBoardingFragment)
    fun inject(booleanRadioGroup: BooleanRadioGroup)
    fun inject(gaCheckbox: GaCheckbox)
    fun inject(preferencesNutritionInnitListingActivity: PreferencesNutritionInnitListingActivity)
    fun inject(tosFragment: TosFragment)
    fun inject (tosActivity: TosActivity)
    fun inject(shoppingCartActivityV2: ShoppingCartActivityV2)
    fun inject(activity: CheckoutAlcoholWarningActivity)
    fun inject(activity:ScanStoreNoEcommerceEmptyStateActivity)

}
