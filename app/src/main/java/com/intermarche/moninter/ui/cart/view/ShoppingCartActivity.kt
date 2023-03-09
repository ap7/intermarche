package com.intermarche.moninter.ui.cart.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.onboarding.ActionOnAddToCart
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
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActivity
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
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.ui.substitution.SubstitutionActivity
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.utils.asString
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.utils.toCharSequence
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toast
import com.intermarche.moninter.utils.valueOf
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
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
        internal const val CHECKOUT_REQUEST_CODE = 160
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

    private val snackbarMessages = MutableSharedFlow<SnackBarComposeDataHolder>()

    @Suppress("ComplexMethod", "LongMethod")
    private suspend fun handleSingleEvents(singleEvent: ShoppingCartViewModel.SingleEvent) {
        when (singleEvent) {
            is ShoppingCartViewModel.SingleEvent.Toast -> {
                snackbarMessages.emit(
                    SnackBarComposeDataHolder(
                        message = singleEvent.message.asString(this),
                        actionLabel = singleEvent.actionLabel?.let { getString(it) },
                        duration = singleEvent.duration,
                        action = singleEvent.action
                    )
                )
            }
            is ShoppingCartViewModel.SingleEvent.ToastCommonError ->
                snackbarMessages.emit(
                    SnackBarComposeDataHolder(
                        message = singleEvent.throwable.toCommonErrorString(resources),
                        duration = SnackbarDuration.Short,
                    )
                )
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
                    .createIntent(
                        this@ShoppingCartActivity,
                        StoreLocatorLauncherParams(StoreType.DRIVE)
                    )
            )
            ShoppingCartViewModel.SingleEvent.GoToProductUniverses ->
                goTo(ProductUniversesActivity.createIntent(this@ShoppingCartActivity))
            ShoppingCartViewModel.SingleEvent.GoToFavourite ->
                goTo(FavouriteActivity.createIntent(this@ShoppingCartActivity))
            ShoppingCartViewModel.SingleEvent.GoToAuthentication ->
                if (FeatureFlippingConfig.isSocialLoginEnabled()) {
                    offlineScreenActivityResultLauncher.launch(
                        OfflineScreenActivity.createIntent(this)
                    )
                } else {
                    authenticationLauncher.launch(
                        AuthenticationActivity.createIntent(this@ShoppingCartActivity)
                    )
                }
            ShoppingCartViewModel.SingleEvent.GoToCompleteAccount ->
                showAccountCompletionDialog()
            is ShoppingCartViewModel.SingleEvent.GoToCheckoutConflict -> {
                tagManager.tagCartUnavailableProducts()
                checkoutConflictLauncher.launch(singleEvent.deliveries)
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
            is ShoppingCartViewModel.SingleEvent.GoToSubstitution ->
                goTo(SubstitutionActivity.createIntent(this))
            is ShoppingCartViewModel.SingleEvent.SignInSuccess ->
                onSignInSuccess(singleEvent.hasStoreChanged, singleEvent.hasCartChanged)
        }
    }

    override fun onShouldLogout() {
        tokenRefreshFailedLogOutUser()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        checkPaymentError(intent)
    }

    override suspend fun handleOnAddToCartAdditionalEvents(event: ActionOnAddToCart) {
        when (event) {
            is ActionOnAddToCart.PushUserToConnect ->
                snackbarMessages.emit(
                    SnackBarComposeDataHolder(
                        message = getString(R.string.alert_to_connect_add_to_cart)
                    )
                )
            else -> super.handleOnAddToCartAdditionalEvents(event)
        }
    }

    private fun checkPaymentError(intent: Intent?) {
        intent?.getIntExtra(EXTRA_PAYMENT_ERROR, ERROR_RES_UNAVAILABLE)?.let {
            if (it != ERROR_RES_UNAVAILABLE) {
                lifecycleScope.launch {
                    snackbarMessages.emit(SnackBarComposeDataHolder(message = getString(it)))
                }
            }
        }
    }

    private val checkoutConflictLauncher =
        registerForActivityResult(CheckoutConflictActivity.ResultContract()) { forceSync ->
            viewModel.onCheckoutConflictResult(forceSync)
        }

    private val offlineScreenActivityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                RESULT_OK -> {
                    viewModel.checkCartAndStoreAfterSignIn()
                }
                RESULT_CANCELED -> {
                    if (it.data?.hasExtra(OfflineScreenActivity.LOGIN_FAILURE_KEY) == true) {
                        displaySnackbar(
                            messageRes = R.string.signin_email_error_dialog_unknown_msg,
                            duration = Snackbar.LENGTH_LONG
                        )
                    }
                }
                else -> Unit
            }
        }

    private val authenticationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            it.data?.let {
                val hasCartChanged = it.getBooleanExtra(
                    AuthenticationActivity.NEED_CART_CHANGED_NOTIFICATION,
                    false
                )
                val hasToChangeStore =
                    it.getBooleanExtra(AuthenticationActivity.NEED_STORE_CHANGED, false)
                onSignInSuccess(hasToChangeStore, hasCartChanged)
            }
        }
    }

    private fun onSignInSuccess(hasStoreChanged: Boolean, hasCartChanged: Boolean) {
        tagManager.sendSignInSuccess()
        when {
            // SOUNDS LIKE THERE IS A BUG WHEN CART HAS CHANGED,
            // THIS IS NEVER CALLED
            !hasStoreChanged && hasCartChanged -> showCartChangedDialog()
            !hasStoreChanged && !hasCartChanged -> {
                viewModel.validate(forceSync = true)
            }
            else -> {}
        }
    }

    private val replaceProductLauncher = registerForActivityResult(
        RecommendationActivity.ResultContract(
            isReplaceScope = true,
            screenName = RecommendationScreenTag.CART
        )
    ) { newProduct ->
        newProduct?.let {
            lifecycleScope.launch {
                snackbarMessages.emit(
                    SnackBarComposeDataHolder(
                        message = getString(R.string.product_replace_success)
                    )
                )
            }
        }
    }

    private val accountCompletionActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        when (it.resultCode) {
            RESULT_OK ->
                viewModel.validate()
            else ->
                lifecycleScope.launch {
                    snackbarMessages.emit(
                        SnackBarComposeDataHolder(
                            message = getString(R.string.shopping_cart_account_completion_failed),
                            actionLabel = getString(R.string.retry),
                            action = ::startAccountCompletionFlow
                        )
                    )
                }
        }
    }

    private val checkoutLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        recommendationContainer?.go()
        viewModel.onCheckoutResult(
            resultCode = result.resultCode,
            deliveries = result.data?.getParcelableExtra<Deliveries>(
                DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_PARAM
            ),
            deliveryError = result.data?.getParcelableExtra<DeliveryActivity.DeliveryError>(
                DeliveryActivity.DELIVERY_ERROR_PARAM
            )
        )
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

    internal fun showProductCategory(productCategory: ProductCategory) {
        goTo(ProductShelvesActivity.createIntent(this, productCategory))
    }

/* ******************* */
/*   Quantity Picker   */
/* ******************* */

    internal fun showQuantityPicker(item: ShoppingCart.Item, from: TagManager.ADD_TO_CART_FROM) =
        QuantityPickerDialog.show(
            this,
            item.product,
            item.quantityIncrementCount,
            offerId = item.offerId,
            auctionId = from.name
        )

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        tagManager.tagAddToCart(
            product, newQuantity, oldQuantity,
            from = valueOf(auctionId, TagManager.ADD_TO_CART_FROM.CLASSIC)
        )
        if (newQuantity == 0) {
            viewModel.removeFromCart(product, oldQuantity)
        } else {
            viewModel.addToCart(product, newQuantity - oldQuantity)
        }
    }

/* *********************************************
 * Callbacks on delete
 * *********************************************/

    internal fun onDeleteProduct(shoppingCartItem: ShoppingCart.Item) {
        viewModel.removeFromCart(
            shoppingCartItem.product,
            shoppingCartItem.quantityIncrementCount
        )
    }

    internal fun replaceProduct(shoppingCartItem: ShoppingCart.Item) {
        replaceProductLauncher.launch(shoppingCartItem.product)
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
        deliveries: Deliveries,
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
        checkoutLauncher.launch(nextStepIntent)
    }

    internal fun onCommentClicked(shoppingCartItem: ShoppingCart.Item) {
        startActivity(CartItemCommentActivity.createIntent(this, shoppingCartItem))
    }

    private fun startAccountCompletionFlow() {
        accountCompletionActivityLauncher.launch(
            AccountCompletionActivity.createIntent(this)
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
                    snackbarData = snackbarMessages,
                    state = state.value,
                    footerAction = viewModel::onClickValidate,
                    onExceededItemsViewed = viewModel::onExceededItemsViewed,
                    onContinueWithoutServicePromo = viewModel::onContinueWithoutServicePromo,
                    onUnavailableServicePromoItemsViewed =
                    viewModel::onUnavailableServicePromoItemsViewed,
                    onStockChangedViewed = viewModel::onStockChangedViewed,
                    //
                    onClickGoToProductCategory = ::showProductCategory,
                    onClickChangeSubstitution = viewModel::onClickChangeSubstitution,
                    onClickFidelityIncentive = ::showFidelityIncentiveDialog,
                    onClickDeleteAllUnavailableItems = viewModel::onDeleteUnavailableItems,
                    onClickSearch = {
                        goTo(SearchActivity.createIntent(this@ShoppingCartActivity))
                    },
                    onClickBack = ::onBackPressed,
                    onRefresh = viewModel::refreshCarts,
                    listener = listenerCellActions,
                    listenerLuckyCart = listenerLuckyCartCellActions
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
                    onQuantityItemPicked(
                        item.product,
                        1,
                        0,
                        auctionId = TagManager.ADD_TO_CART_FROM.CLASSIC.name
                    )
                CellProductActions.ADD_CART_QUANTITY -> showQuantityPicker(
                    item,
                    from = TagManager.ADD_TO_CART_FROM.CLASSIC
                )
                CellProductActions.DELETE -> onDeleteProduct(item)
                CellProductActions.COMMENT -> onCommentClicked(item)
                CellProductActions.ALTERNATIVES -> replaceProduct(item)
                CellProductActions.SHOPPING_LIST -> addToShoppingCartList(product = item.product)
            }
        }

    val listenerLuckyCartCellActions: (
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
                    lifecycleScope.launch(Dispatchers.IO) {
                        tagManager.tagClickProductDetailsFromLuckyCart(item)
                    }
                }
                CellProductActions.ADD_CART ->
                    onQuantityItemPicked(
                        item.product, 1, 0,
                        auctionId = TagManager.ADD_TO_CART_FROM.LUCKY_CART.name
                    )
                CellProductActions.ADD_CART_QUANTITY -> showQuantityPicker(
                    item,
                    from = TagManager.ADD_TO_CART_FROM.LUCKY_CART
                )
                else -> listenerCellActions(action, item)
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
