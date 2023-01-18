package com.intermarche.moninter.ui.cart.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.cart.BenefitItemView
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartViewModelFactory
import com.intermarche.moninter.ui.cart.ShouldLogoutListener
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.cartitemcomment.CartItemCommentActivity
import com.intermarche.moninter.ui.cart.recommendation.CartRecommendationFragment
import com.intermarche.moninter.ui.checkout.alcoholwarning.CheckoutAlcoholWarningActivity
import com.intermarche.moninter.ui.checkout.auth.AuthenticationActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.details.OpenedFrom
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.showAddProductLimitationDialog
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.substitution.SubstitutionActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.utils.toCharSequence
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toast
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

@Suppress("LargeClass", "TooManyFunctions", "MaxLineLength")
class ShoppingCartActivity :
    BaseActivity(R.layout.shopping_cart_compose_activity),
    QuantityPickerDialog.OnDialogInteractionListener,
    ShoppingCartViewModel.Listener,
    ShouldLogoutListener,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback {

    companion object {
        internal const val CLEAR_CART_DIALOG_SCREEN_TAG = "alert_cart_delete"
        internal const val MINIMUM_CART_DIALOG_SCREEN_TAG = "alert_cart_minimum_not_reached"
        internal const val AUTH_REQUEST_CODE = 150
        internal const val CHECKOUT_REQUEST_CODE = 160
        internal const val REPLACE_REQUEST_CODE = 170
        internal const val COMPLETE_FORM_REQUEST_CODE = 15
        internal const val COMPLETE_CONFLICT_DELETION_CODE = 140
        internal const val RECOMMENDATION_FRAGMENT_TAG = "recommendation_fragment_tag"
        const val EXTRA_PAYMENT_ERROR = "extra-payment-error"

        const val ERROR_RES_UNAVAILABLE = -1

        fun createIntent(source: Context, paymentErrorMsgRes: Int? = null) =
            source.intentFor<ShoppingCartActivity>().apply {
                putExtra(EXTRA_PAYMENT_ERROR, paymentErrorMsgRes)
            }
    }

    @Inject
    lateinit var viewModelFactory: ShoppingCartViewModelFactory
    private val viewModel: ShoppingCartViewModel by viewModels { viewModelFactory }

    @Inject
    lateinit var locale: Locale

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    internal lateinit var androidResources: AndroidResources
    internal val disposables = CompositeDisposable()
    internal var retryStepOne = false
    private var recommendationContainer: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        initToolbar()
        displayUpAsBack(true)
        toolbar?.setNavigationOnClickListener { onBackPressed() }
        androidResources = AndroidResources(this)
        checkPaymentError(intent)
        recommendationContainer = findViewById(R.id.recommendation_fragment_container)

        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect(::handleSingleEvents)
        }
        initComposeView()
    }

    @Suppress("ComplexMethod", "LongMethod")
    private fun handleSingleEvents(singleEvent: ShoppingCartViewModel.SingleEvent) {
        when (singleEvent) {
            ShoppingCartViewModel.SingleEvent.ToastOnlinePaymentOnly ->
                displaySnackbar(
                    messageRes = R.string.shopping_cart_payment_online_message,
                    actionLabelRes = R.string.ok,
                    duration = Snackbar.LENGTH_INDEFINITE,
                    snackbarType = SnackbarType.NORMAL,
                    view = getSnackBarContainer()
                ) {}
            ShoppingCartViewModel.SingleEvent.ToastSubstitutionEnabled -> {
                displaySnackbar(
                    messageRes = R.string.shopping_cart_substion_enable_message,
                    actionLabelRes = R.string.modify,
                    duration = 3000,
                    snackbarType = SnackbarType.ERROR,
                    view = getSnackBarContainer(),
                ) { onSubstitutionClicked() }
                viewModel.updateAlertUserSubstitutionTimesCount()
            }
            is ShoppingCartViewModel.SingleEvent.ToastAlmostFreeShipping ->
                displaySnackbar(
                    messageString = getString(
                        R.string.shopping_cart_freeshipping_message,
                        PriceFormatter.itmPriceFormat(price = singleEvent.remainingAmount)
                    ),
                    duration = Snackbar.LENGTH_LONG,
                    view = getSnackBarContainer()
                )
            is ShoppingCartViewModel.SingleEvent.ToastCommonError ->
                displayCommonError(singleEvent.throwable)
            is ShoppingCartViewModel.SingleEvent.ToastMessage ->
                displaySnackbar(
                    view = getSnackBarContainer(),
                    messageRes = singleEvent.resId,
                    duration = Snackbar.LENGTH_LONG
                )
            is ShoppingCartViewModel.SingleEvent.ToastCancelDeletion ->
                displaySnackbar(
                    view = getSnackBarContainer(),
                    messageRes = if (singleEvent.deletedItems.size > 1)
                        R.string.shopping_cart_cancel_deletion_message_list
                    else R.string.shopping_cart_cancel_deletion_message,
                    actionLabelRes = R.string.shopping_cart_cancel_deletion_action,
                    duration = Snackbar.LENGTH_LONG
                ) { _ ->
                    viewModel.addListOfProductToCart(singleEvent.deletedItems)
                }
            is ShoppingCartViewModel.SingleEvent.ShowProductsCountExceededDialog ->
                showAddProductLimitationDialog(
                    context = this@ShoppingCartActivity,
                    numberOfProductsToDelete = singleEvent.exceeded
                )
            is ShoppingCartViewModel.SingleEvent.ShowBusinessErrorDialog ->
                showBusinessExceptionDialog(
                    getString(singleEvent.titleRes),
                    singleEvent.message.toCharSequence(this@ShoppingCartActivity).toString(),
                    iconId = R.drawable.img_warning
                )
            is ShoppingCartViewModel.SingleEvent.ShowUnsynchronizedCartDialog ->
                displayUnsynchronizedCartDialog(singleEvent.onDismiss)
            ShoppingCartViewModel.SingleEvent.GoToStoreLocator -> goTo(
                StoreLocatorActivityResultContract()
                    .createIntent(this@ShoppingCartActivity, StoreType.DRIVE)
            )
            ShoppingCartViewModel.SingleEvent.GoToProductUniverses ->
                goTo(ProductUniversesActivity.createIntent(this@ShoppingCartActivity))
            ShoppingCartViewModel.SingleEvent.GoToFavourite ->
                goTo(FavouriteActivity.createIntent(this@ShoppingCartActivity))
            ShoppingCartViewModel.SingleEvent.GoToAuthentication ->
                goTo(AuthenticationActivity.createIntent(this@ShoppingCartActivity), AUTH_REQUEST_CODE)
            ShoppingCartViewModel.SingleEvent.GoToCompleteAccount ->
                showAccountCompletionDialog()
            is ShoppingCartViewModel.SingleEvent.GoToCheckoutConflict -> {
                tagManager.tagCartUnavailableProducts()
                goTo(
                    CheckoutConflictActivity.createIntent(
                        this@ShoppingCartActivity,
                        deliveries = singleEvent.deliveries,
                        conflicts = singleEvent.conflicts
                    ),
                    COMPLETE_CONFLICT_DELETION_CODE
                )
            }
            is ShoppingCartViewModel.SingleEvent.GoToRecommendations ->
                showRecommendations(singleEvent.recommendedProducts)
            is ShoppingCartViewModel.SingleEvent.GoToCheckout ->
                goToCheckout(
                    singleEvent.deliveries,
                    singleEvent.commercialGameIds,
                    singleEvent.noItm,
                    singleEvent.showAlcoholWarning
                )
        }
    }

    override fun onShouldLogout() {
        tokenRefreshFailedLogOutUser()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        checkPaymentError(intent)
    }

    private fun checkPaymentError(intent: Intent?) {
        intent?.getIntExtra(EXTRA_PAYMENT_ERROR, ShoppingCartActivity.ERROR_RES_UNAVAILABLE)?.let {
            if (it != ShoppingCartActivity.ERROR_RES_UNAVAILABLE) {
                displaySnackbar(
                    messageRes = it,
                    duration = Snackbar.LENGTH_LONG,
                    view = getSnackBarContainer()
                )
            }
        }
    }

    @Suppress("LongMethod", "ComplexMethod", "NestedBlockDepth",)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {

            COMPLETE_CONFLICT_DELETION_CODE ->
                when (resultCode) {
                    Activity.RESULT_OK -> viewModel.validate(forceSync = true)
                    CheckoutConflictActivity.CODE_GO_TO_DELIVERY_METHODS ->
                        viewModel.validate(forceSync = false)
                    else -> {}
                }

            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    tagManager.sendSignInSuccess()
                    data?.let {
                        val hasCartChanged = it.getBooleanExtra(
                            AuthenticationActivity.NEED_CART_CHANGED_NOTIFICATION,
                            false
                        )
                        val hasToChangeStore =
                            it.getBooleanExtra(AuthenticationActivity.NEED_STORE_CHANGED, false)

                        when {
                            // SOUNDS LIKE THERE IS A BUG WHEN CART HAS CHANGED,
                            // THIS IS NEVER CALLED
                            !hasToChangeStore && hasCartChanged -> showCartChangedDialog()
                            !hasToChangeStore && !hasCartChanged -> {
                                viewModel.validate(forceSync = true)
                            }
                            else -> {}
                        }
                    }
                }

            REPLACE_REQUEST_CODE -> {
                if (resultCode != Activity.RESULT_OK) return
//                data?.getParcelableExtra<Product>(ProductReplacementLegacyFragment.ARG_NEW_PRODUCT)
//                    ?.let { newProduct -> shoppingCartView.scrollToProduct(newProduct.idProduit) }

                displaySnackbar(
                    messageRes = R.string.product_replace_success,
                    duration = Snackbar.LENGTH_LONG,
                    view = getSnackBarContainer()
                )
            }

            COMPLETE_FORM_REQUEST_CODE -> {
                if (resultCode == Activity.RESULT_OK) {
                    viewModel.validate()
                } else {
                    showAccountCompletionFailedSnackBar()
                }
            }
            CHECKOUT_REQUEST_CODE -> {
                recommendationContainer?.go()
                viewModel.onCheckoutResult(
                    resultCode = resultCode,
                    deliveries = data?.getParcelableExtra<GetDeliveriesUseCase.Deliveries>(
                        DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_PARAM
                    )
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.resetUnavailableItemsExpanded()
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeStore()
            .observeOn(ItmSchedulers.mainThread())
            .subscribeOn(ItmSchedulers.io())
            .subscribe({ handleStoreStatus(it) }, {
                Timber.e(it)
                if (it is StoreStatusException) handleStoreStatus(it.storeStatus)
            })

        viewModel.refreshCarts()

        viewModel.listener = this
    }

    /* ********************** */
    /*  Dialogs & SnackBars  */
    /* ********************* */
    internal fun showCartChangedDialog() {
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_authentication_cart_changed_title)
            setMessage(R.string.shopping_cart_authentication_cart_changed_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    internal fun showFidelityIncentiveDialog() {
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_loyalty_dialog_title)
            setMessage(R.string.shopping_cart_loyalty_dialog_message)
            setPositiveButton(R.string.shopping_cart_loyalty_dialog_go) { dialog, _ ->
                dialog.dismiss()
                goTo(AccountActivity.createIntent(this@ShoppingCartActivity))
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showAccountCompletionFailedSnackBar() {
        displaySnackbar(
            view = getSnackBarContainer(),
            messageRes = R.string.shopping_cart_account_completion_failed,
            actionLabelRes = R.string.retry,
            duration = Snackbar.LENGTH_LONG
        ) { startAccountCompletionFlow() }
    }

    internal fun showProductCategory(productCategory: ProductCategory) {
        goTo(ProductShelvesActivity.createIntent(this, productCategory))
    }

/* ******************* */
/*   Quantity Picker   */
/* ******************* */

    internal fun showQuantityPicker(item: ShoppingCart.Item) = QuantityPickerDialog.show(
        this,
        item.product,
        item.quantityIncrementCount,
        offerId = item.offerId
    )

    @Suppress("EmptyFunctionBlock")
    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        tagManager.tagAddToCart(product, newQuantity, oldQuantity)
        if (newQuantity == 0) {
            cancellableRemoveFromShoppingCart(product, oldQuantity)
        } else {
            viewModel.addToCart(product, newQuantity - oldQuantity)
        }
    }

    internal fun cancellableRemoveFromShoppingCart(
        product: Product,
        oldQuantity: Int
    ) {
        viewModel.addToCart(product, -oldQuantity)
        displaySnackbar(
            view = getSnackBarContainer(),
            messageRes = R.string.shopping_cart_cancel_deletion_message,
            actionLabelRes = R.string.shopping_cart_cancel_deletion_action,
            duration = Snackbar.LENGTH_LONG
        ) {
            viewModel.addToCart(product, oldQuantity)
            tagManager.sendRemoveFromCartECom(product, oldQuantity)
        }
    }

/* *********************************************
 * Callbacks on delete
 * *********************************************/

    internal fun onDeleteProduct(shoppingCartItem: ShoppingCart.Item) {
        cancellableRemoveFromShoppingCart(
            shoppingCartItem.product,
            shoppingCartItem.quantityIncrementCount
        )
    }

    internal fun replaceProduct(shoppingCartItem: ShoppingCart.Item) {
        goTo(
            RecommendationActivity.createIntent(
                this,
                shoppingCartItem.product,
                true,
                RecommendationScreenTag.CART
            ),
            REPLACE_REQUEST_CODE
        )
    }

/* ******************* */
/*       Validate      */
/* ******************* */

    private fun showAccountCompletionDialog() {
        tagManager.tagScreenAccountCompletionFlowLauncherPopup()
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_account_completion_title)
            setMessage(R.string.shopping_cart_account_completion_message)
            setPositiveButton(R.string.shopping_cart_account_completion_positive_CTA) { dialog, _ ->
                tagManager.tagInteractionAccountCompletionFlowLauncherPopup(false)
                startAccountCompletionFlow()
                dialog.dismiss()
            }
        }
    }

    private fun showRecommendations(recommendedProducts: List<Product>) {
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.recommendation_fragment_container,
                CartRecommendationFragment.newInstance(
                    recommendedProducts,
                ),
                RECOMMENDATION_FRAGMENT_TAG
            )
            .commit()
        recommendationContainer?.show(true)
    }

    private fun goToCheckout(
        deliveries: GetDeliveriesUseCase.Deliveries,
        commercialGameIds: List<Int>,
        noItm: Boolean,
        showAlcoholWarning: Boolean
    ) {
        injector.initializeCheckoutComponent(deliveries, commercialGameIds)
        var nextStepIntent = if (FeatureFlippingConfig.isNewTimeslotsEnabled()) {
            this.intentFor<DeliveryActivity>()
        } else if (noItm) {
            PackagesSellerActivity.createIntent(this)
        } else {
            DeliveryMethodsActivity.createIntent(this)
        }

        if (showAlcoholWarning) {
            nextStepIntent = CheckoutAlcoholWarningActivity.createIntent(
                source = this,
                nextStep = nextStepIntent,
                requestCode = CHECKOUT_REQUEST_CODE
            )
        }

        goTo(nextStepIntent, CHECKOUT_REQUEST_CODE)
    }

    internal fun onSubstitutionClicked() {
        goTo(SubstitutionActivity.createIntent(this))
    }

    internal fun onCommentClicked(shoppingCartItem: ShoppingCart.Item) {
        startActivity(CartItemCommentActivity.createIntent(this, shoppingCartItem))
    }

    private fun startAccountCompletionFlow() {
        goTo(AccountCompletionActivity.createIntent(this), COMPLETE_FORM_REQUEST_CODE)
    }

    private fun displayCommonError(throwable: Throwable) {
        val message = throwable.toCommonErrorString(resources)
        displaySnackbar(
            view = getSnackBarContainer(),
            messageString = message,
            duration = Snackbar.LENGTH_SHORT
        )
    }

    internal fun tokenRefreshFailedLogOutUser() {
        toast(R.string.error_not_authorized)
        viewModel.signOut()
    }

    /* *********************************************
     * Interactions with viewModel
     * *********************************************/
    override fun onGotoShop(shopId: String) {
        startActivity(ShopActivity.createIntent(this, shopId))
    }

    override fun onGotoUrl(url: String) {
        openCustomTab(url)
    }

    override fun onJackpotChecked(checked: Boolean, animation: ShopAnimation) {
        Timber.e("onJackpotChecked Activity")
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_check_jackpot),
            eventLabel = animation.title
        )
    }

    override fun onBackPressed() {
        supportFragmentManager.findFragmentByTag(RECOMMENDATION_FRAGMENT_TAG)?.let {
            supportFragmentManager.beginTransaction()
                .remove(it)
                .commit()
            recommendationContainer?.go(true)
        } ?: kotlin.run {
            if (isTaskRoot) {
                goTo(AccountActivity.createIntent(this))
                finish()
            } else {
                super.onBackPressed()
            }
        }
    }

    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        viewModel.listener = null
        super.onPause()
    }

    override fun sendScreenTag() {
        lifecycleScope.launch(Dispatchers.IO) {
            viewModel.state.first { it.tagScreenName != null }.let { uiState ->
                uiState.tagScreenName?.let {
                    screenName = it
                    super.sendScreenTag()
                }

                tagContext.updateCheckoutStep(CHECKOUT_STEP.CART)
                tagManager.sendCheckoutStepECom(
                    uiState.carts.firstOrNull { it.sellerId == ITM_SELLER_ID }
                        ?.itemsByUniverse?.flatMap { it.second }
                        ?: emptyList()
                )
            }
        }
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem, getSnackBarContainer())
    }

    private fun initComposeView() {
        findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                val state = viewModel.state.collectAsState()
                ShoppingCartScreen(
                    viewModel = viewModel,
                    state = state.value,
                    footerAction = viewModel::onClickValidate,
                    onExceededItemsViewed = viewModel::onExceededItemsViewed,
                    onContinueWithoutServicePromo = viewModel::onContinueWithoutServicePromo,
                    onUnavailableServicePromoItemsViewed =
                    viewModel::onUnavailableServicePromoItemsViewed,
                    onStockChangedViewed = viewModel::onStockChangedViewed,
                    //
                    onClickGoToProductCategory = ::showProductCategory,
                    onClickChangeSubstitution = ::onSubstitutionClicked,
                    onClickFidelityIncentive = ::showFidelityIncentiveDialog,
                    onClickDeleteAllUnavailableItems = viewModel::onDeleteUnavailableItems,

                    onClickSearch = { goTo(SearchActivity.createIntent(this@ShoppingCartActivity)) },
                    onClickBack = ::onBackPressed,
                    onRefresh = viewModel::refreshCarts,
                    listener = listenerCellActions
                )
            }
        }
    }

    val listenerCellActions: (
        actions: CellProductActions,
        item: ShoppingCart.Item
    ) -> Unit =
        { action, item ->
            when (action) {
                CellProductActions.PRODUCT -> {
                    goTo(
                        ProductDetailsActivity.createIntent(
                            this,
                            product = item.product,
                            from = OpenedFrom.FROM_CART
                        )
                    )
                }
                CellProductActions.ADD_CART ->
                    onQuantityItemPicked(item.product, 1, 0)
                CellProductActions.ADD_CART_QUANTITY -> showQuantityPicker(item)
                CellProductActions.DELETE -> onDeleteProduct(item)
                CellProductActions.COMMENT -> onCommentClicked(item)
                CellProductActions.ALTERNATIVES -> replaceProduct(item)
                CellProductActions.SHOPPING_LIST -> addToShoppingCartList(product = item.product)
            }
        }

    fun getSnackBarContainer(): View {
        return findViewById(R.id.compose_view)
    }
}

fun generateGlobalBenefitsList(
    uiCartBenefits: UiCartBenefits,
    context: Context,
    onlyWallet: Boolean = false
): List<BenefitItemView> {
    val benefitsList: MutableList<BenefitItemView> = mutableListOf()

    if (!onlyWallet && uiCartBenefits.totalLoyaltyCardBenefit != null) {
        benefitsList.add(
            BenefitItemView(
                BenefitItemView.BenefitType.CARD_BENEFIT, uiCartBenefits.totalLoyaltyCardBenefit,
                context.getString(R.string.shopping_cart_benefit_loyalty_text),
                R.drawable.ic_cart_loyalty,
                isCardEnabled = uiCartBenefits.userHasLoyaltyCard,
                isInfoAvailable = !uiCartBenefits.userHasLoyaltyCard
            )
        )
    }
    benefitsList.add(
        BenefitItemView(
            BenefitItemView.BenefitType.DISCOUNT, uiCartBenefits.totalDiscount,
            context.getString(R.string.shopping_cart_benefit_discount_text),
            R.drawable.ic_cart_wallet
        )
    )
    uiCartBenefits.collectors.map {
        benefitsList.add(
            BenefitItemView(
                BenefitItemView.BenefitType.COLLECTOR,
                it.collectorNumber.toString(),
                it.collectorLibelle,
                collectorPictoUrl = it.collectorPictoUrl
            )
        )
    }
    return benefitsList
}
