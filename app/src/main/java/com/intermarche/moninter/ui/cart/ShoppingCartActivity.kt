package com.intermarche.moninter.ui.cart

import android.app.Activity
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.core.cart.ShoppingCartViewModel
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.Product
import com.intermarche.moninter.domain.ShoppingCart.Item
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MOCK_PRODUCT_AVAILABILITY
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.onDismissed
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.showSnackbar
import io.reactivex.disposables.CompositeDisposable
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

class ShoppingCartActivity : BaseActivity(R.layout.shopping_cart_activity), OnDialogInteractionListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ShoppingCartActivity>()
    }

    @Inject lateinit var viewModel: ShoppingCartViewModel
    @Inject lateinit var locale: Locale

    private val view by lazy {
        rootView.let {
            ShoppingCartView(FilledCartView(it.findViewById(R.id.filled_view),
                                            { showQuantityPicker(it) },
                                            { viewModel.updateShoppingCart(it.product.ean13, 0) }),
                             EmptyCartView(it,
                                           { goTo(FavouriteActivity.createIntent(this)) }),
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
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeShoppingCart()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (_, _, items) ->
                    view.setData(items.let {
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
                viewModel.emptyShoppingCart()
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }


    /* ******************* */
    /*   Quantity Picker   */
    /* ******************* */

    private fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(this, item.product, item.quantity)

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        val updateCart = { viewModel.updateShoppingCart(product.ean13, newQuantity) }
        if (oldQuantity != 0 && newQuantity == 0) {
            // Le produit va être supprimé du panier
            val remove = view.removeItem(product)
            if (remove.run()) {
                showSnackbar(R.string.shopping_cart_cancel_deletion_message) {
                    // On remet le produit dans la liste
                    it.setAction(R.string.shopping_cart_cancel_deletion_action, { remove.undo() })
                    // On supprime le produit du panier
                    it.onDismissed { updateCart() }
                }
            }
        } else {
            updateCart()
        }
    }
}


private fun Collection<Item>.toUiItems(locale: Locale, currency: Currency) = map { UiCartItem(it, locale, currency) }
private fun Collection<Item>.toMockedUiItems(locale: Locale, currency: Currency) = mapIndexed { index, item ->
    UiCartItem(item, locale, currency, index !in (0..1))
}
