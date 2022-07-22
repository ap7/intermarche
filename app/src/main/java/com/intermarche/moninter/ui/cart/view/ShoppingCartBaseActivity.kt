package com.intermarche.moninter.ui.cart.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import androidx.lifecycle.Observer
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagError.ERROR_CHECKOUT_MIN_CART
import com.intermarche.moninter.analytics.TagError.ERROR_TIME_SLOTS_REQUEST
import com.intermarche.moninter.analytics.TagError.ERROR_UNKOWN
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.cart.getMkpPackages
import com.intermarche.moninter.domain.cart.getTimeSlots
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.recommendation.RecommendationScope.CART
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.Listener
import com.intermarche.moninter.ui.cart.ShouldLogoutListener
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity.Companion.ERROR_RES_UNAVAILABLE
import com.intermarche.moninter.ui.checkout.alcoholwarning.CheckoutAlcoholWarningActivity
import com.intermarche.moninter.ui.checkout.auth.AuthenticationActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationProductListFragment
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.showAddProductLimitationDialog
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.substitution.SubstitutionActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toList
import com.intermarche.moninter.utils.toast
import io.reactivex.CompletableObserver
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Locale
import javax.inject.Inject
import timber.log.Timber

@Suppress("LargeClass")
abstract class ShoppingCartBaseActivity(resourceId: Int) :
    BaseActivity(resourceId),
    OnDialogInteractionListener,
    Listener,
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
    }

    @Inject
    lateinit var viewModel: ShoppingCartViewModel

    @Inject
    lateinit var locale: Locale

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    internal lateinit var androidResources: AndroidResources
    internal var isEcommerceAvailable: Boolean = false
    internal val disposables = CompositeDisposable()
    internal var retryStepOne = false
    internal lateinit var swipeRefresh: SwipeRefreshLayout
    internal lateinit var shoppingCartView: BaseShoppingCartView
    private var recommendationContainer: FrameLayout? = null
    var recommendationsSet = false
    internal var reCallStep1AfterRecommendation = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shoppingCartView = onCreateShoppingCartView()
        viewModel.clearLiveData.observe(
            this,
            Observer {
                tagManager.sendClearCartECOM(it)
            }
        )
        initToolbar()
        displayUpAsBack(true)
        toolbar?.setNavigationOnClickListener { onBackPressed() }
        androidResources = AndroidResources(this)
        checkPaymentError(intent)
        recommendationContainer = findViewById(R.id.recommendation_container)
    }

    abstract fun onCreateShoppingCartView(): BaseShoppingCartView

    override fun onShouldLogout() {
        tokenRefreshFailedLogOutUser()
    }

    internal fun manageEmptyCartButtonClick() {
        if (!viewModel.isUserSignedIn) {
            goTo(ProductUniversesActivity.createIntent(this))
        } else {
            goTo(FavouriteActivity.createIntent(this))
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        checkPaymentError(intent)
    }

    private fun checkPaymentError(intent: Intent?) {
        intent?.getIntExtra(EXTRA_PAYMENT_ERROR, ERROR_RES_UNAVAILABLE)?.let {
            if (it != ERROR_RES_UNAVAILABLE) {
                displaySnackbar(
                    message = it,
                    duration = Snackbar.LENGTH_LONG,
                    view = getSnackBarContainer()
                )
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {

            COMPLETE_CONFLICT_DELETION_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    retryStepOne = true
                    if (!viewModel.shoppingCart.getItems().isEmpty()) {
                        validate(true)
                    }
                } else if (resultCode == CheckoutConflictActivity.CODE_GO_TO_DELIVERY_METHODS) {
                    retryStepOne = false

                    data?.getParcelableExtra<Deliveries>(CheckoutConflictActivity.DELIVERIES_PARAM)
                        ?.let { deliveries ->
                            resolveNextStep(deliveries, emptyList())
                        }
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
                            !hasToChangeStore && hasCartChanged -> showCartChangedDialog() // SOUNDS LIKE THERE IS A BUG WHEN CART HAS CHANGED, THIS IS NEVER CALLED
                            !hasToChangeStore && !hasCartChanged -> {
                                validate(isRetry = true)
                            }
                        }
                    }
                }

            REPLACE_REQUEST_CODE -> {
                if (resultCode != Activity.RESULT_OK) return
                data?.getParcelableExtra<Product>(ProductReplacementLegacyFragment.ARG_NEW_PRODUCT)
                    ?.let { newProduct -> shoppingCartView.scrollToProduct(newProduct.idProduit) }

                displaySnackbar(
                    message = R.string.product_replace_success,
                    duration = Snackbar.LENGTH_LONG,
                    view = getSnackBarContainer()
                )
            }

            COMPLETE_FORM_REQUEST_CODE -> {
                if (resultCode == Activity.RESULT_OK) {
                    validate()
                } else {
                    showAccountCompletionFailedSnackBar()
                }
            }
            CHECKOUT_REQUEST_CODE -> {
                if (resultCode == DeliveryMethodsActivity.CUMBERSOME_DELETION_RESULT_CODE) {
                    showCumbersomeSnackbar()
                } else {
                    if (resultCode == DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_CODE) {
                        data?.getParcelableExtra<FilledSynchronizedItems>(DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_PARAM)
                            ?.let {
                                handleError(
                                    ShoppingCartConflictFoundException(
                                        synchronizedItems = it,
                                        null,
                                        Throwable("cart conflict")
                                    )
                                )
                            }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateValorizationNeeds(true)
        disposables += viewModel.observeStore()
            .observeOn(ItmSchedulers.mainThread())
            .subscribeOn(ItmSchedulers.io())
            .subscribe({ handleStoreStatus(it) }, {
                Timber.e(it)
                if (it is StoreStatusException) handleStoreStatus(it.storeStatus)
            })

        if (!retryStepOne) {
            refreshData()
        }

        if (recommendationsSet) {
            disposables += viewModel.shoppingCart.observeChanges(ALL)
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    reCallStep1AfterRecommendation = true
                }, {
                })
        }
        viewModel.listener = this
    }

    internal fun refreshData() {
        disposables += viewModel.syncCart()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe { swipeRefresh.isRefreshing = true }
            .doFinally { swipeRefresh.isRefreshing = false }
            .subscribe({}, {
                when (it) {
                    is NotECommerceStoreException -> swipeRefresh.isEnabled = false
                    else -> {
                        Timber.e(it)
                        displaySnackbar(it.toCommonErrorString(resources))
                    }
                }
            })
    }

    /* ********************** */
    /*  Dialogs & SnackBars  */
    /* ********************* */
    internal fun showClearCartConfirmDialog(sellerId: String, sellerName: String) {
        tagManager.tagScreenView(CLEAR_CART_DIALOG_SCREEN_TAG)
        dialog?.dismiss()
        dialog = showAlertDialog {
            setIcon(R.drawable.img_delete)
            setTitle(getString(R.string.clear_cart_dialog_title, sellerName))
            setMessage(R.string.op_shopping_cart_dialog_empty_message)
            setPositiveButton(R.string.shopping_cart_dialog_empty_action_delete) { dialog, _ ->
                disposables += viewModel.clearShoppingCart(sellerId)
                    .subscribe({}, {
                        Timber.e(it)
                        displayCommonError(it)
                    })
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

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
                goTo(LoyaltyActivity.createIntent(this@ShoppingCartBaseActivity))
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showAccountCompletionFailedSnackBar() {
        displaySnackbar(
            view = getSnackBarContainer(),
            message = R.string.shopping_cart_account_completion_failed,
            actionLabel = R.string.retry,
            duration = Snackbar.LENGTH_LONG
        ) { startAccountCompletionFlow() }
    }

    private fun showCumbersomeSnackbar() {
        displaySnackbar(
            view = getSnackBarContainer(),
            message = R.string.shopping_cart_cumbersome_products_deleted,
            duration = Snackbar.LENGTH_LONG
        )
    }

    internal fun showProductCategory(productCategory: ProductCategory) {
        goTo(ProductShelvesActivity.createIntent(this, productCategory))
    }

/* ******************* */
/*   Quantity Picker   */
/* ******************* */

    internal fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(
        this,
        item.product,
        item.quantityIncrementCount,
        offerId = item.offerId
    )

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        tagManager.tagAddToCart(product, newQuantity, oldQuantity)
        if (newQuantity == 0) {
            cancellableRemoveFromShoppingCart(product, oldQuantity, offerId)
        } else {
            viewModel.startLoading()
            viewModel.updateItemQuantity(
                product = product,
                newQuantity = newQuantity,
                oldQuantity = oldQuantity,
                offerId = offerId,
                observer = object : CompletableObserver {
                    override fun onComplete() {
                        viewModel.stopLoading()
                    }

                    override fun onSubscribe(d: Disposable) {
                    }

                    override fun onError(e: Throwable) {
                        viewModel.stopLoading()
                        Timber.e(e.toString())
                    }
                }
            )
        }
    }

    internal fun cancellableRemoveFromShoppingCart(
        product: Product,
        oldQuantity: Int,
        offerId: String? = null
    ) {
        viewModel.updateItemQuantity(product, 0, oldQuantity, offerId = offerId)
        displaySnackbar(
            view = getSnackBarContainer(),
            message = R.string.shopping_cart_cancel_deletion_message,
            actionLabel = R.string.shopping_cart_cancel_deletion_action,
            duration = Snackbar.LENGTH_LONG
        ) {
            viewModel.updateItemQuantity(product, oldQuantity, offerId = offerId)
            tagManager.sendRemoveFromCartECom(product, oldQuantity)
        }
    }

    abstract fun getSnackBarContainer(): View

/* *********************************************
 * Callbacks on delete
 * *********************************************/

    internal fun onDeleteProduct(shoppingCartItem: Item) {
        cancellableRemoveFromShoppingCart(
            shoppingCartItem.product,
            shoppingCartItem.quantityIncrementCount,
            shoppingCartItem.offerId
        )
    }

    internal fun replaceProduct(shoppingCartItem: Item) {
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

    internal fun validateUserStatus() {
        if (viewModel.isUserSignedIn) {
            disposables += viewModel.observeAccount()
                .subscribe({ account ->
                    if (account.isMinimal) {
                        showAccountCompletionDialog()
                    } else {
                        validate()
                    }
                }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.observeAccount()"
                    )
                })
        } else {
            attemptLogin()
        }
    }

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

    fun validate(isRetry: Boolean = false) {
        if (checkProductLimit()) return
        val cartItemsRecommendable = viewModel.getCartItemsRecommendable()
        val needRecommendation =
            FeatureFlippingConfig.isPocEmerchEnabled() && !recommendationsSet && cartItemsRecommendable.isNotEmpty()
        disposables += viewModel.getDeliveriesObservable(isRetry)
            .flatMapSingle { deliveries ->
                if (needRecommendation) {
                    viewModel.getCartRecommendation()
                        .map {
                            Pair(deliveries, it)
                        }
                } else {
                    Single.just(Pair(deliveries, emptyList()))
                }
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    resolveNextStep(it.first, it.second)
                },
                { throwable ->
                    Timber.e(throwable)
                    retryStepOne = false
                    handleError(throwable)
                }
            )
    }

    fun nextStepAfterRecommendation() {
        if (reCallStep1AfterRecommendation) {
            validate(false)
            reCallStep1AfterRecommendation = false
        } else {
            viewModel.deliveries?.let {
                resolveNextStep(it, emptyList())
            } ?: kotlin.run {
                validate(false)
            }
        }
    }

    protected fun resolveNextStep(deliveries: Deliveries, recommendations: List<Product>) {
        if (recommendations.isNotEmpty() && viewModel.getCartSummary(ITM).itemCount > 0) {
            viewModel.stopLoading()
            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.recommendation_container,
                    RecommendationProductListFragment.newInstance(
                        recommendations,
                        CART,
                        RecommendationScreenTag.STEP1.screenName
                    ),
                    RECOMMENDATION_FRAGMENT_TAG
                )
                .commit()
            recommendationContainer?.show(true)
            toolbar?.setTitle(R.string.cart_recommendation_title)
            recommendationsSet = true
            invalidateOptionsMenu()
            viewModel.setRecommendationFooterAction(true)
        } else {
            val cartSummary = viewModel.getCartSummary(ALL)
            injector.initializeCheckoutComponent(
                deliveries, cartSummary,
                viewModel.getCommercialGameIds()
            )
            viewModel.saveStartCheckoutTime()
            val itmDeliveries = deliveries.itmDeliveryMethods
            val mkpDeliveries = deliveries.mkpDeliveryMethods

            if (itmDeliveries != null && viewModel.shoppingCart.countUniqueItm > 0) {
                DeliveryMethodsActivity.createIntent(this)
            } else {
                if (mkpDeliveries != null && viewModel.shoppingCart.countUniqueMkp > 0 &&
                    !mkpDeliveries.values.all { it.isEmpty() }
                ) {
                    PackagesSellerActivity.createIntent(this)
                } else {
                    null
                }
            }?.let {
                var nextStepIntent = it
                if (viewModel.isPresentAlcoholProduct()) {
                    nextStepIntent = CheckoutAlcoholWarningActivity.createIntent(
                        source = this,
                        nextStep = it,
                        cartSummary = cartSummary,
                        requestCode = CHECKOUT_REQUEST_CODE
                    )
                }

                tagManager.sendEnterCheckout(
                    viewModel.shoppingCart.getSnapShotCartTotalPrice(),
                    viewModel.shoppingCart.count(),
                    viewModel.shoppingCart.cartId,
                    viewModel.shoppingCart.getItems().flatMap { it.toList() }
                )

                goTo(nextStepIntent, CHECKOUT_REQUEST_CODE)
            }
        }
    }

    private fun checkProductLimit(): Boolean {
        if (viewModel.isProductAdditionLimitExceededForProducts()) {
            val numberOfProductsToDelete =
                viewModel.shoppingCart.getItems(ITM).size - QuantityUpdateViewModel.MAXIMUM_ITM_PRODUCTS_COUNT
            showAddProductLimitationDialog(
                context = this,
                numberOfProductsToDelete = numberOfProductsToDelete
            )
            return true
        }
        return false
    }

    internal fun onSubstitutionClicked() {
        goTo(SubstitutionActivity.createIntent(this))
    }

    internal fun onCommentClicked(shoppingCartItem: Item) {
        startActivity(CartItemCommentActivity.createIntent(this, shoppingCartItem))
    }

    internal fun onDeleteUnavailableItems() {
        viewModel.deleteUnavailableItems(onDeleted = { undoRemove ->
            displaySnackbar(
                view = getSnackBarContainer(),
                message = if (undoRemove.size > 1)
                    R.string.shopping_cart_cancel_deletion_message_list
                else R.string.shopping_cart_cancel_deletion_message,
                actionLabel = R.string.shopping_cart_cancel_deletion_action,
                duration = Snackbar.LENGTH_LONG
            ) {
                viewModel.addListOfProductToCart(undoRemove)
            }
        }, onDeletedFail = {})
    }

    private fun startAccountCompletionFlow() {
        goTo(AccountCompletionActivity.createIntent(this), COMPLETE_FORM_REQUEST_CODE)
    }

    private fun handleError(throwable: Throwable) {
        when (throwable) {
            is BusinessException -> {
                val message: String = when (throwable) {
                    is MinimumOrderAmountNotReachedException -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_CHECKOUT_MIN_CART, throwable)
                        tagManager.tagScreenView(MINIMUM_CART_DIALOG_SCREEN_TAG)
                        getString(
                            R.string.shopping_cart_validation_warning_dialog_msg,
                            PriceFormatter.format(price = throwable.minDeliveryAmount)
                        )
                    }
                    is GetDeliveriesUseCase.NoDeliveryOptionsException -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_TIME_SLOTS_REQUEST, throwable)
                        getString(R.string.shopping_cart_no_options_warning_dialog_msg)
                    }
                    else -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_UNKOWN, throwable)
                        getString(R.string.error_operation_failed)
                    }
                }
                showBusinessExceptionDialog(
                    getString(R.string.shopping_cart_validation_warning_dialog_title),
                    message,
                    iconId = R.drawable.img_warning
                )
            }
            is ShoppingCartConflictFoundException -> manageConflicts(throwable)

            is EmptyShoppingCartException -> {} // Empty cart view is explicit enough.
            else -> {
                displayCommonError(throwable)
            }
        }
    }

    @Suppress("ComplexMethod")
    private fun manageConflicts(throwable: ShoppingCartConflictFoundException) {
        val conflicts = throwable.synchronizedItems.conflict
        conflicts?.let {
            val itmDeliveries = throwable.synchronizedItems.getTimeSlots()
            val mkpDeliveries = throwable.synchronizedItems.getMkpPackages()
            val deliveries = Deliveries(
                itmDeliveryMethods = itmDeliveries,
                mkpDeliveryMethods = mkpDeliveries,
                defaultPaymentTypes = throwable.synchronizedItems.defaultPayments
            )
            viewModel.deliveries = deliveries

            when {
                (
                    it.invalidAdvantagesProducts.isEmpty() && it.unavailableProducts.isEmpty() &&
                        it.noStockProducts.isEmpty() && it.stockChanged.isEmpty() &&
                        it.unsynchronizedItems.isEmpty() && it.servicePromoUnavailable.isNullOrEmpty()
                    ) -> {
                    if (itmDeliveries != null || mkpDeliveries.keys.isEmpty()) {
                        resolveNextStep(deliveries, emptyList())
                    } else {
                        displayCommonError(throwable)
                    }
                }
                it.unsynchronizedItems.isNotEmpty() ->
                    displayUnsynchronizedCartDialog { refreshData() }

                it.unavailableProducts.isNotEmpty() ->
                    goToCheckoutConflictActivity(deliveries, it)

                !it.servicePromoUnavailable.isNullOrEmpty() ->
                    viewModel.onServicePromoUnavailable(it.servicePromoUnavailable)
                else -> goToCheckoutConflictActivity(deliveries, it)
            }
        } ?: kotlin.run {
            displayCommonError(throwable)
        }
    }

    private fun goToCheckoutConflictActivity(deliveries: Deliveries, conflicts: CheckoutConflicts) {
        tagManager.tagCartUnavailableProducts()
        goTo(
            CheckoutConflictActivity.createIntent(
                this,
                deliveries = deliveries,
                conflicts = conflicts
            ),
            COMPLETE_CONFLICT_DELETION_CODE
        )
    }

    private fun displayCommonError(throwable: Throwable) {
        val message = throwable.toCommonErrorString(resources)
        displaySnackbar(
            view = getSnackBarContainer(),
            message = message,
            duration = Snackbar.LENGTH_SHORT
        )
    }

    internal fun tokenRefreshFailedLogOutUser() {
        toast(R.string.error_not_authorized)
        viewModel.signOut()
    }

    internal fun attemptLogin() {
        goTo(AuthenticationActivity.createIntent(this), AUTH_REQUEST_CODE)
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
            toolbar?.setTitle(packageManager.getActivityInfo(this.componentName, 0).labelRes)
            viewModel.setRecommendationFooterAction(false)
            recommendationsSet = false
            recommendationContainer?.go(true)
            invalidateOptionsMenu()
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
        viewModel.updateValorizationNeeds(false)
        super.onPause()
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem, getSnackBarContainer())
    }
}
