package com.intermarche.moninter.ui.cart.view

import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagError.ERROR_CHECKOUT_MIN_CART
import com.intermarche.moninter.analytics.TagError.ERROR_TIME_SLOTS_REQUEST
import com.intermarche.moninter.analytics.TagError.ERROR_UNKOWN
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.CART
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.ShoppingCartConflictFoundException
import com.intermarche.moninter.data.network.ValidationShoppingCartConflictFoundException
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.cart.ClearCartListener
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.Listener
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.StorePaimentOnlineOnlyMaxReachedException
import com.intermarche.moninter.ui.cart.ShouldLogoutListener
import com.intermarche.moninter.ui.cart.v2.TwoShoppingCartActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.checkout.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.DeliveryMethodsActivity.Companion.DELETE_CLOSED_RAYON_RESULT_CODE
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity.Companion.DELIVERY_METHODS
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_CART
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.showAddProductLimitationDialog
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.substitution.SubstitutionActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.toast
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.CompletableObserver
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.shopping_cart_activity.*
import kotlinx.android.synthetic.main.shopping_cart_footer.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class ShoppingCartActivity : BaseActivity(R.layout.shopping_cart_activity), OnDialogInteractionListener, Listener, ShouldLogoutListener, ClearCartListener {


    override fun onShouldLogout() {
        tokenRefreshFailedLogOutUser()
    }

    companion object {
        private const val CLEAR_CART_DIALOG_SCREEN_TAG = "alert_cart_delete"
        private const val MINIMUM_CART_DIALOG_SCREEN_TAG = "alert_cart_minimum_not_reached"
        private const val AUTH_REQUEST_CODE = 150
        private const val CHECKOUT_REQUEST_CODE = 160
        private const val REPLACE_REQUEST_CODE = 170
        private const val COMPLETE_FORM_REQUEST_CODE = 15
        private const val COMPLETE_CONFLICT_DELETION_CODE = 140
        private const val CART_TYPE_EXTRA_KEY = "cart_type"
        private const val CART_ITM_SCREEN_NAME = "commandes_mon_panier"
        private const val CART_MKP_SCREEN_NAME = "commandes_mon_panier_mkp"
        private const val CAME_FROM_DOUBLE_CART = "come_from_double_cart"
        const val EXTRA_PAYMENT_ERROR = "extra-payment-error"
        fun createIntent(source: Context, paymentError: Boolean = false) = (if (LocalFeatureFlipping.isMarketPlaceEnabled()) source.intentFor<TwoShoppingCartActivity>() else source.intentFor<ShoppingCartActivity>()).apply {
            putExtra(EXTRA_PAYMENT_ERROR, paymentError)
        }

        fun createIntent(source: Context, doubleCart: Boolean, cartType: CartType, paymentError: Boolean = false) =
                source.intentFor<ShoppingCartActivity>().apply {
                    putExtra(CAME_FROM_DOUBLE_CART, doubleCart)
                    putExtra(CART_TYPE_EXTRA_KEY, cartType)
                    putExtra(EXTRA_PAYMENT_ERROR, paymentError)
                }

    }

    @Inject lateinit var viewModel: ShoppingCartViewModel
    @Inject lateinit var locale: Locale
    @Inject lateinit var urlEnvConfig: UrlEnvConfig


    private lateinit var androidResources: AndroidResources
    private lateinit var menu: Menu
    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_cart)
    private var cameFromDoubleCart = false
    private var isEcommerceAvailable: Boolean = false

    private val view by unsafeLazy {
        rootView.let { rootView ->
            ShoppingCartView(FilledCartView(rootView.findViewById(R.id.filled_view),
                                            { showQuantityPicker(it) },
                                            ::onDeleteProduct,
                                            { showProductCategory(it) },
                                            ::replaceProduct,
                                            ::onSubstitutionClicked,
                                            ::onCommentClicked,
                                            deleteUnavailableItems = ::onDeleteUnavailableItems,
                                            onProductClicked = {
                                                goTo(ProductDetailsActivity.createIntent(this, product = it, from = FROM_CART))
                                            },
                                            typeCart = cartType),
                             EmptyCartView(viewModel.isUserSignedIn, rootView) { manageEmtyCartButtonClick() },
                             NoEcommerceCartView(rootView) { goTo(StoreLocatorActivity.createIntent(this)) },
                             FooterCartView(rootView.findViewById(R.id.shopping_cart_footer),
                                            actionNameResource = R.string.shopping_cart_footer_validate_action,
                                            actionCart = { validateUserStatus() })
                             ,
                             onStateChange = { invalidateOptionsMenu() })
        }
    }

    private fun manageEmtyCartButtonClick() {
        if (!viewModel.isUserSignedIn) {
            goTo(ProductUniversesActivity.createIntent(this))
        } else {
            goTo(FavouriteActivity.createIntent(this))
        }
    }

    private var dialog: DialogInterface? = null

    private val disposables = CompositeDisposable()
    private var retryStepOne = false
    private var cartType = ITM

/* ***************** */
/*     Life cycle    */
/* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel.onClearListener = this
        signOutViewModel = getViewModel {
            signOutViewModelFactory.supply {
                showLogoutTab()
            }
        }
        initToolbar()
        displayUpAsBack(true)
        intent?.getBooleanExtra(CAME_FROM_DOUBLE_CART, false)?.let {
            cameFromDoubleCart = it
        }
        intent?.getSerializableExtra(CART_TYPE_EXTRA_KEY)?.let {
            if (it is CartType) {
                cartType = it
            }
        }
        if (!cameFromDoubleCart) {
            toolbar?.setNavigationIcon(R.drawable.ic_close)
        }
        when (cartType) {
            ITM -> {
                setTitle(R.string.shopping_cart_intermarche_title)
                contentSquareScreenName = CART_ITM_SCREEN_NAME
            }
            MKP -> {
                setTitle(R.string.shopping_cart_partenair_title)
                contentSquareScreenName = CART_MKP_SCREEN_NAME
            }
            else -> return
        }
        toolbar?.setNavigationOnClickListener { handleBack() }
        androidResources = AndroidResources(this)
        swipeRefresh.setOnRefreshListener(::refreshData)
        checkPaymentError(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        checkPaymentError(intent)
    }

    private fun checkPaymentError(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_PAYMENT_ERROR, false) == true) {
            displaySnackbar(string.payment_validation_error_drop)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {

            COMPLETE_CONFLICT_DELETION_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    retryStepOne = true
                    if (!viewModel.shoppingCart.getItems().isEmpty()) {
                        validateCart(true)
                    }
                } else if (resultCode == CheckoutConflictActivity.CODE_GO_TO_DELIVERY_METHODS) {
                    retryStepOne = false
                    data?.getParcelableExtra<DeliveryMethods>(DELIVERY_METHODS)?.let {
                        if (it.deliveryMethods.isNotEmpty()) {
                            goTo(DeliveryMethodsActivity.createIntent(this, deliveryMethods = it, cartSummary = viewModel.getCartSummary(ITM)), CHECKOUT_REQUEST_CODE)
                        }
                    }

                }


            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    tagManager.sendSignInSuccess()
                    data?.let {
                        val hasCartChanged = it.getBooleanExtra(CheckoutAuthenticationActivity.NEED_CART_CHANGED_NOTIFICATION, false)
                        val hasToChangeStore = it.getBooleanExtra(CheckoutAuthenticationActivity.NEED_STORE_CHANGED, false)

                        when {
                            !hasToChangeStore && hasCartChanged -> showCartChangedDialog() // SOUNDS LIKE THERE IS A BUG WHEN CART HAS CHANGED, THIS IS NEVER CALLED
                            !hasToChangeStore && !hasCartChanged -> {
                            }// validateCart() DO NOTHING TO LET USER CHECK HIS CART AGAIN
                        }

                    }

                }

            REPLACE_REQUEST_CODE -> {
                if (resultCode != Activity.RESULT_OK) return
                data?.let {
                    val newProduct = it.getParcelableExtra<Product>(ProductReplacementActivity.ARG_NEW_PRODUCT)
                    view.scrollToProduct(newProduct.idProduit)
                }
                displaySnackbar(messageResId = R.string.product_replace_success,
                                duration = Snackbar.LENGTH_LONG,
                                view = shopping_cart_snackbar_container)


            }

            COMPLETE_FORM_REQUEST_CODE -> {
                if (resultCode == Activity.RESULT_OK) {
                    validateCart()
                } else {
                    showAccountCompletionFailedSnackBar()
                }
            }
            CHECKOUT_REQUEST_CODE -> {
                if (resultCode == DeliveryMethodsActivity.CUMBERSOME_DELETION_RESULT_CODE) {
                    showCumbersomeSnackbar()
                } else {
                    if (resultCode == DELETE_CLOSED_RAYON_RESULT_CODE) {
                        data?.getSerializableExtra(DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_PARAM)?.let {
                            if (it is Throwable) {
                                handleError(it)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(CART)
        tagManager.sendShoppingCartDisplay(cartType)
        super.onResume()
        disposables += viewModel.observeStore()
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ handleStoreStatus(it) }, {
                    Timber.e(it)
                })
        var sendBeginChekout = true
        disposables += viewModel.observeShoppingCart(cartType)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ (shoppingCart, universes, eCommerceAvailable, benefits, animations) ->
                               view.setData(shoppingCart,
                                            universes,
                                            eCommerceAvailable,
                                            benefits,
                                            animations,
                                            shoppingCart.price)

                               if (shoppingCart.items.isEmpty())
                                   tagManager.sendEmptyCartViewTag()
                               else
                                   tagManager.sendCartViewTag()
                               if (sendBeginChekout) {
                                   tagManager.sendDisplayCartECom(this, shoppingCart.items.map { it.cartItem })
                                   sendBeginChekout = false
                               }
                               isEcommerceAvailable = eCommerceAvailable

                           },
                           {
                               Timber.e(it.toString())
                               sendBeginChekout = true
                           }, {
                               sendBeginChekout = true
                           })
        viewModel.updateValorizationNeeds(true)
        if (!retryStepOne) {
            refreshData()
        }

        viewModel.listener = this
    }

    private fun refreshData() {
        disposables += viewModel.syncCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { swipeRefresh.isRefreshing = true }
                .doFinally { swipeRefresh.isRefreshing = false }
                .subscribe({
                               val stockChanged = viewModel.getStockChanged()
                               showStockChangedDialog(stockChanged)

                           }, {

                               Timber.e(it)
                               displaySnackbar(it.toCommonErrorString(resources))
                           })
    }


    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        viewModel.listener = null
        viewModel.updateValorizationNeeds(false)
        super.onPause()
    }

/* ******************* */
/*        Menu         */
/* ******************* */

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.shopping_cart_menu, menu)
        menu?.let {
            this.menu = it
        }

        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.empty_shop_cart)?.isEnabled = view.state == FILLED

        isEcommerceAvailable.let {
            menu.findItem(R.id.empty_shop_cart)?.setVisible(it)
            menu.findItem(R.id.shop_cart_search)?.setVisible(it)
        }

        return super.onPrepareOptionsMenu(menu)
    }


    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        when (item?.itemId) {
            R.id.empty_shop_cart -> {
                showClearCartConfirmDialog(cartType)
                return true
            }
            R.id.shop_cart_search -> {
                goTo(SearchActivity.createIntent(this@ShoppingCartActivity))
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(AccountActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }

    }

    override fun finish() {
        super.finish()
        if (cameFromDoubleCart) {
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    /* ********************** */
/*  Dialogs & SnackBars  */
/* ********************* */
    private fun showStockChangedDialog(products: List<ShoppingCart.Item>) {
        if (products.isEmpty()) return
        dialog?.dismiss()
        val shoppingCartStockChangedDialogFragment = ShoppingCartStockChangedDialogFragment.newInstance(products)
        shoppingCartStockChangedDialogFragment.show(supportFragmentManager, ShoppingCartActivity::class.java.simpleName)
    }

    private fun showClearCartConfirmDialog(cartType: CartType) {
        tagManager.tagScreenView(this, CLEAR_CART_DIALOG_SCREEN_TAG)
        dialog = showAlertDialog {
            setIcon(R.drawable.img_delete)
            setTitle(R.string.shopping_cart_dialog_empty_title)
            setMessage(R.string.shopping_cart_dialog_empty_message)
            setPositiveButton(R.string.shopping_cart_dialog_empty_action_delete) { dialog, _ ->
                viewModel.clearJackpot()
                viewModel.clearShoppingCart(cartType)
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showCartChangedDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_authentication_cart_changed_title)
            setMessage(R.string.shopping_cart_authentication_cart_changed_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }


    private fun showAccountCompletionFailedSnackBar() {
        displaySnackbar(view = shopping_cart_snackbar_container,
                        messageResId = R.string.shopping_cart_account_completion_failed,
                        actionResId = R.string.retry,
                        duration = Snackbar.LENGTH_LONG) { startAccountCompletionFlow() }
    }

    private fun showCumbersomeSnackbar() {
        displaySnackbar(view = shopping_cart_snackbar_container,
                        messageResId = R.string.shopping_cart_cumbersome_products_deleted,
                        duration = Snackbar.LENGTH_LONG)

    }

    private fun showProductCategory(productCategory: ProductCategory) {
        goTo(ProductShelvesActivity.createIntent(this, productCategory))

    }
/* ******************* */
/*   Quantity Picker   */
/* ******************* */

    private fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(this, item.product, item.quantityIncrementCount, offerId = item.offerId)

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
        tagManager.sendAddToCartECom(product, this, newQuantity, oldQuantity)
        if (newQuantity == 0) {
            cancellableRemoveFromShoppingCart(product, oldQuantity, offerId)
        } else {
            footer_button?.setLoading(true)
            viewModel.updateItemQuantity(product = product, newQuantity = newQuantity, oldQuantity = oldQuantity, offerId = offerId, observer = object : CompletableObserver {
                override fun onComplete() {
                    footer_button?.setLoading(false)
                    showStockChangedDialog(viewModel.getStockChanged())
                }

                override fun onSubscribe(d: Disposable) {
                }

                override fun onError(e: Throwable) {
                    footer_button?.setLoading(false)
                    Timber.e(e.toString())
                }

            })
        }
    }


    private fun cancellableRemoveFromShoppingCart(product: Product, oldQuantity: Int, offerId: String? = null) {
        viewModel.updateItemQuantity(product, 0, oldQuantity, offerId = offerId)
        displaySnackbar(view = shopping_cart_snackbar_container,
                        messageResId = R.string.shopping_cart_cancel_deletion_message,
                        actionResId = R.string.shopping_cart_cancel_deletion_action,
                        duration = Snackbar.LENGTH_LONG) {
            viewModel.updateItemQuantity(product, oldQuantity, offerId = offerId)
            tagManager.sendRemoveFromCartECom(product, this, oldQuantity)
        }
    }


/* *********************************************
 * Callbacks on delete
 * *********************************************/

    private fun onDeleteProduct(shoppingCartItem: Item) {
        cancellableRemoveFromShoppingCart(shoppingCartItem.product, shoppingCartItem.quantityIncrementCount, shoppingCartItem.offerId)
    }

    private fun replaceProduct(shoppingCartItem: Item) {
        goTo(ProductReplacementActivity.createIntent(this, shoppingCartItem.product), REPLACE_REQUEST_CODE)
    }

    override fun onClearCart(items: List<Item>) {
        tagManager.sendClearCartECOM(this, items)
    }

/* ******************* */
/*       Validate      */
/* ******************* */

    private fun validateUserStatus() {
        if (viewModel.isUserSignedIn) {
            disposables += viewModel.observeAccount()
                    .subscribe({ account ->
                                   if (account.isMinimal) {
                                       startAccountCompletionFlow()
                                   } else {
                                       validateCart()
                                   }
                               }, {
                                   Timber.e(it)
                                   CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeAccount()")
                               })
        } else {
            attemptLogin()
        }
    }

    private fun validateCart(isRetry: Boolean = false) {
        tagManager.sendClickOnValidateCart()
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_cart_validate), eventLabel = "validation::${tagContext.cartId}")
        if (cartType == MKP) {
            tagManager.sendMarkerPlaceTunnelDisplayTag()
            tagManager.tagEvent(this, appellant = getString(R.string.interaction_cart_validate_mkp), eventLabel = null)
            openCustomTab(uri = Uri.parse(urlEnvConfig.mkpStep1Cart))
        } else {
            if (viewModel.isProductAdditionLimitExceededForProducts()) {
                val numberOfProductsToDelete = viewModel.shoppingCart.getItems(ITM).size - QuantityUpdateViewModel.MAXIMUM_ITM_PRODUCTS_COUNT
                showAddProductLimitationDialog(context = this, numberOfProductsToDelete = numberOfProductsToDelete)
                return
            }
            val observable = if (isRetry) {
                viewModel.shoppingCart.retryStepOne()
            } else {
                viewModel.observeDeliverySlots()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
            }
            disposables += observable
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .flatMap {
                        if (viewModel.shouldShowCheckoutConflictScreen()) {

                            return@flatMap Single.error<DeliveryMethods>(viewModel.buildCheckoutConflicts())
                        } else {
                            return@flatMap Single.just(it)
                        }
                    }
                    .doOnSubscribe { view.startLoading() }
                    .doFinally { view.stopLoading() }
                    .subscribe(
                            {
                                goTo(DeliveryMethodsActivity.createIntent(source = this,
                                                                          deliveryMethods = it,
                                                                          cartSummary = viewModel.getCartSummary(ITM)), CHECKOUT_REQUEST_CODE)
                            },
                            { throwable ->
                                Timber.e(throwable.toString())
                                retryStepOne = false
                                handleError(throwable)
                            }
                    )
        }
    }

    private fun onSubstitutionClicked() {
        goTo(SubstitutionActivity.createIntent(this))
    }

    private fun onCommentClicked(shoppingCartItem: Item) {
        startActivity(CartItemCommentActivity.createIntent(this, shoppingCartItem))
    }

    private fun onDeleteUnavailableItems() {
        val undoRemove = viewModel.deleteUnavailableItems()
        displaySnackbar(view = shopping_cart_snackbar_container,
                        messageResId = if (undoRemove.size > 1) R.string.shopping_cart_cancel_deletion_message_list else R.string.shopping_cart_cancel_deletion_message,
                        actionResId = R.string.shopping_cart_cancel_deletion_action,
                        duration = Snackbar.LENGTH_LONG) {
            viewModel.addListOfProductToCart(undoRemove)
        }
    }

    private fun startAccountCompletionFlow() {
        goTo(AccountCompletionActivity.createIntent(this, isFromCart = true), COMPLETE_FORM_REQUEST_CODE)
    }

    private fun handleError(throwable: Throwable) {
        when (throwable) {
            is BusinessException -> {
                val message: String = when (throwable) {
                    is StorePaimentOnlineOnlyMaxReachedException -> {
                        getString(R.string.shopping_cart_validation_warning_max_dialog_msg, throwable.message)
                    }
                    is MinimumOrderAmountNotReachedException -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_CHECKOUT_MIN_CART, throwable)
                        tagManager.tagScreenView(this, MINIMUM_CART_DIALOG_SCREEN_TAG)
                        getString(R.string.shopping_cart_validation_warning_dialog_msg, throwable.message)
                    }
                    is ShoppingCartViewModel.NoDeliveryOptionsException -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_TIME_SLOTS_REQUEST, throwable)
                        getString(R.string.shopping_cart_no_options_warning_dialog_msg)
                    }
                    else -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_UNKOWN, throwable)
                        getString(R.string.error_operation_failed)
                    }
                }
                showBusinessExceptionDialog(message)
            }
            is ValidationShoppingCartConflictFoundException -> {
                val deliveryMethods = throwable.deliveryMethods
                deliveryMethods?.conflict?.let {
                    if (it.invalidAdvantagesProducts.isEmpty() && it.unavailableProducts.isEmpty() && it.noStockProducts.isEmpty() && it.stockChanged.isEmpty()) {
                        goTo(DeliveryMethodsActivity.createIntent(this, deliveryMethods = deliveryMethods, cartSummary = viewModel.getCartSummary(ITM)), CHECKOUT_REQUEST_CODE)
                    } else {
                        goTo(CheckoutConflictActivity.createIntent(this@ShoppingCartActivity, deliveryMethods), COMPLETE_CONFLICT_DELETION_CODE)
                    }
                } ?: kotlin.run {
                    val message = throwable.toCommonErrorString(resources)
                    displaySnackbar(view = shopping_cart_snackbar_container,
                                    message = message,
                                    duration = Snackbar.LENGTH_SHORT)
                }
            }

            is ShoppingCartConflictFoundException ->{
                goTo(CheckoutConflictActivity.createIntent(this@ShoppingCartActivity,throwable.synchronizedItems.conflict))
            }
            else -> {
                val message = throwable.toCommonErrorString(resources)
                displaySnackbar(view = shopping_cart_snackbar_container,
                                message = message,
                                duration = Snackbar.LENGTH_SHORT)
            }
        }
    }

    private fun tokenRefreshFailedLogOutUser() {
        toast(R.string.error_not_authorized)
        viewModel.signOut()
    }

    private fun attemptLogin() {
        goTo(CheckoutAuthenticationActivity.createIntent(this), AUTH_REQUEST_CODE)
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
        tagManager.tagEvent(this, eventLabel = animation.title, appellant = getString(R.string.interaction_check_jackpot))
    }

}
