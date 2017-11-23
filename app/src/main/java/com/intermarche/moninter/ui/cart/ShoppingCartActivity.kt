package com.intermarche.moninter.ui.cart

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MOCK_PRODUCT_AVAILABILITY
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.checkout.DeliveryMethodsActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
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

    private val button by bindView<LoadingButton>(R.id.footer_button)

    private val view by unsafeLazy {
        rootView.let {
            ShoppingCartView(FilledCartView(it.findViewById(R.id.filled_view),
                                            { showQuantityPicker(it) },
                                            { viewModel.deleteFromShoppingCart(it.product) }),
                             EmptyCartView(it,
                                           { goTo(FavouriteActivity.createIntent(this)) }),
                             FooterCartView(it.findViewById(R.id.shopping_cart_footer),
                                            R.string.shopping_cart_footer_validate_action,
                                            { validateCart() }),
                             onStateChange = { invalidateOptionsMenu() })
        }
    }

    private fun validateCart() {
        disposables += viewModel.observeDeliverySlots()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { button.startAnimation() }
                .doFinally { button.revertAnimation() }
                .subscribe(
                        {
                            injector.checkoutComponent(it)
                            goTo(DeliveryMethodsActivity.createIntent(this))
                        },
                        { e ->
                            when (e) {
                            //TODO Display alert
                                is MinimumOrderAmountNotReachedException -> Timber.i("Minimum commande non atteint")
                                else -> Timber.e(e)
                            }

                        }
                )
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
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeShoppingCart()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (price, count, items) ->
                    view.setData(price,
                                 resources.getQuantityString(R.plurals.shopping_cart_footer_item_count, count, count),
                                 items.let {
                                     if (shouldMockUnavailableProducts) it.toMockedUiItems(locale, currency) else it.toUiItems(locale, currency)
                                 })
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


    /* ******************* */
    /*        Dialog       */
    /* ******************* */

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


    /* ******************* */
    /*   Quantity Picker   */
    /* ******************* */

    private fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(this, item.product, item.units)

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        viewModel.addOrUpdateToShoppingCart(product, newQuantity)
        if (oldQuantity != 0 && newQuantity == 0) {
            displaySnackbar(R.string.shopping_cart_cancel_deletion_message, R.string.shopping_cart_cancel_deletion_action, Snackbar.LENGTH_LONG) {
                viewModel.addOrUpdateToShoppingCart(product, oldQuantity)
            }
        }
    }

}


private fun Collection<Item>.toUiItems(locale: Locale, currency: Currency) = map { UiCartItem(it, locale, currency) }
private fun Collection<Item>.toMockedUiItems(locale: Locale, currency: Currency) = mapIndexed { index, item ->
    UiCartItem(item, locale, currency, index !in (0..1))
}
