package com.intermarche.moninter.ui.cart

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendEmptyCartViewTag
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MOCK_PRODUCT_AVAILABILITY
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.checkout.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.toast
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

class ShoppingCartActivity : BaseActivity(R.layout.shopping_cart_activity), OnDialogInteractionListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ShoppingCartActivity>()
    }

    @Inject lateinit var viewModel: ShoppingCartViewModel
    @Inject lateinit var locale: Locale
    @Inject lateinit var tagManager: TagManager

    private lateinit var androidResources: AndroidResources

    private val view by unsafeLazy {
        rootView.let {
            ShoppingCartView(FilledCartView(it.findViewById(R.id.filled_view),
                                            { showQuantityPicker(it) },
                                            ::onDeleteProduct),
                             EmptyCartView(it,
                                           { goTo(FavouriteActivity.createIntent(this)) }),
                             FooterCartView(it.findViewById(R.id.shopping_cart_footer),
                                            actionNameResource = R.string.shopping_cart_footer_validate_action)
                             { validateUserStatus() },
                             onStateChange = { invalidateOptionsMenu() })
        }
    }

    private var dialog: AlertDialog? = null

    private val disposables = CompositeDisposable()

    private val shouldMockUnavailableProducts = LocalFeatureFlipping.isFeatureActivated(MOCK_PRODUCT_AVAILABILITY)


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        toolbar?.setNavigationOnClickListener { finish() }
        androidResources = AndroidResources(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    data!!.let {
                        val hasStoreChanged = it.getBooleanExtra(CheckoutAuthenticationActivity.NEED_STORE_UPDATED_NOTIFICATION, false)
                        val hasCartContentChanged = it.getBooleanExtra(CheckoutAuthenticationActivity.NEED_CART_CONTENT_CHANGED_NOTIFICATION, false)
                        if (hasStoreChanged) {
                            showStoreChangedDialog()
                        } else {
                            if (hasCartContentChanged) showCartChangedDialog() else validateCart()
                        }

                    }

                }

            COMPLETE_FORM_REQUEST_CODE -> {
                if (resultCode == Activity.RESULT_OK) {
                    displaySnackbar(R.string.full_form_submit_error_message,
                                    Snackbar.LENGTH_LONG,
                                    rootView.findViewById(R.id.shopping_cart_snackbar_container))
                    validateCart()
                } else {
                    showAccountCompletionFailedSnackBar()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeShoppingCart()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (price, count, items) ->
                    view.setData(price,
                                 resources.getQuantityString(R.plurals.shopping_cart_item_count, count, count),
                                 items.let {
                                     if (shouldMockUnavailableProducts) it.toMockedUiItems(androidResources, locale, currency) else it.toUiItems(androidResources, locale, currency)
                                 })

                    if (items.isEmpty()) tagManager.sendEmptyCartViewTag()
                }
    }

    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        super.onPause()
    }

    /* ******************* */
    /*        Menu         */
    /* ******************* */

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.shopping_cart_screen, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.empty_cart)?.isEnabled = view.state == FILLED
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        R.id.empty_cart -> {
            showConfirmDialog()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    /* ********************** */
    /*  Dialogs & SnackBars  */
    /* ********************* */

    private fun showConfirmDialog() {
        dialog = showAlertDialog {
            setIcon(R.drawable.img_delete)
            setTitle(R.string.shopping_cart_dialog_empty_title)
            setMessage(R.string.shopping_cart_dialog_empty_message)
            setPositiveButton(R.string.shopping_cart_dialog_empty_action_delete) { dialog, _ ->
                viewModel.clearShoppingCart()
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showBusinessExceptionDialog(message: String) {
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_validation_warning_dialog_title)
            setIcon(R.drawable.img_warning)
            setMessage(message)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showStoreChangedDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_authentication_store_changed_title)
            setMessage(R.string.shopping_cart_authentication_store_changed_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showCartChangedDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_authentication_cart_changed_title)
            setMessage(R.string.shopping_cart_authentication_cart_changed_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showAccountCompletionDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_account_completion_title)
            setMessage(R.string.shopping_cart_account_completion_message)
            setPositiveButton(R.string.ok) { dialog, _ ->
                startAccountCompletionFlow()
                dialog.dismiss()
            }
        }
    }

    private fun showAccountCompletionFailedSnackBar() {
        displaySnackbar(view = rootView.findViewById(R.id.shopping_cart_snackbar_container),
                        messageResId = R.string.shopping_cart_account_completion_failed,
                        actionResId = R.string.retry,
                        duration = Snackbar.LENGTH_LONG) { startAccountCompletionFlow() }
    }

    /* ******************* */
    /*   Quantity Picker   */
    /* ******************* */

    private fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(this, item.product, item.quantityIncrementCount)

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        if (oldQuantity != 0 && newQuantity == 0) {
            cancellableRemoveFromShoppingCart(product, oldQuantity)
        } else {
            viewModel.addOrUpdateToShoppingCart(product, newQuantity)
        }
    }

    private fun cancellableRemoveFromShoppingCart(product: Product, oldQuantity: Int) {
        viewModel.deleteFromShoppingCart(product)
        displaySnackbar(view = rootView.findViewById(R.id.shopping_cart_snackbar_container),
                        messageResId = R.string.shopping_cart_cancel_deletion_message,
                        actionResId = R.string.shopping_cart_cancel_deletion_action,
                        duration = Snackbar.LENGTH_LONG) {
            viewModel.addOrUpdateToShoppingCart(product, oldQuantity)

        }
    }

    /* *********************************************
     * Callbacks on delete
     * *********************************************/

    private fun onDeleteProduct(shoppingCartItem: ShoppingCart.Item) {
        cancellableRemoveFromShoppingCart(shoppingCartItem.product, shoppingCartItem.quantityIncrementCount)
    }

    /* ******************* */
    /*       Validate      */
    /* ******************* */

    private fun validateUserStatus() {
        if (viewModel.isUserSignedIn()) {
            disposables += viewModel.observeAccount()
                    .subscribe { account ->
                        if (account.isMinimal) showAccountCompletionDialog() else validateCart()
                    }
        } else {
            attemptLogin()
        }
    }

    private fun validateCart() {
        disposables += viewModel.observeDeliverySlots()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { view.startLoading() }
                .doFinally { view.stopLoading() }
                .subscribe(
                        {
                            injector.checkoutComponent(it, viewModel.getCartSummary())
                            goTo(DeliveryMethodsActivity.createIntent(this))
                        },
                        { throwable -> handleError(throwable) }
                )
    }

    private fun startAccountCompletionFlow() {
        goTo(AccountCompletionActivity.createIntent(this), COMPLETE_FORM_REQUEST_CODE)
    }

    private fun handleError(throwable: Throwable) {
        if (throwable is UnauthorizedException) {
            Timber.d("Token refresh failed, user will be logged out")
            tokenRefreshFailedLogOutUser()
            return
        }
        when (throwable) {
            is BusinessException -> {
                val message: String = when (throwable) {
                    is MinimumOrderAmountNotReachedException -> getString(R.string.shopping_cart_validation_warning_dialog_msg, throwable.message)
                    is ShoppingCartViewModel.NoDeliveryOptionsException -> getString(R.string.shopping_cart_no_options_warning_dialog_msg)
                    else -> getString(R.string.error_unexpected)
                }
                showBusinessExceptionDialog(message)
            }
            else -> {
                val message: Int = when (throwable) {
                    is NetworkUnavailableException -> R.string.error_no_network
                    is ServiceUnavailableException -> R.string.error_service_unavailable
                    is ServiceNotFoundException -> R.string.error_service_unavailable
                    else -> R.string.error_unexpected
                }
                displaySnackbar(view = rootView.findViewById(R.id.shopping_cart_snackbar_container),
                                messageResId = message,
                                duration = Snackbar.LENGTH_SHORT)
            }
        }
    }

    private fun tokenRefreshFailedLogOutUser() {
        toast(R.string.error_not_authorized)
        viewModel.signOut().subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ finish() },
                           { error ->
                               Timber.w(error)
                               finish()
                           })

    }

    private fun attemptLogin() {
        CheckoutAuthenticationActivity.start(this, AUTH_REQUEST_CODE)
    }

}

private fun Collection<Item>.toUiItems(resources: AndroidResources, locale: Locale, currency: Currency) = map { UiCartItem(it, locale, currency, resources) }
private fun Collection<Item>.toMockedUiItems(resources: AndroidResources, locale: Locale, currency: Currency) = mapIndexed { index, item ->
    UiCartItem(item, locale, currency, resources, index !in (0..1))
}

private const val AUTH_REQUEST_CODE = 150
private const val COMPLETE_FORM_REQUEST_CODE = 15