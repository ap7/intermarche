package com.intermarche.moninter.ui.checkout.conflicts

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.CheckoutConflictActivityBinding
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.UiConflictCartItem
import com.intermarche.moninter.ui.cart.view.ProductReplacementActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.utils.SwipeDismissCallbacks
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.shopping_cart_activity.*
import javax.inject.Inject

class CheckoutConflictActivity : BaseActivity(R.layout.checkout_conflict_activity), OnDialogInteractionListener {

    @Inject lateinit var vmFactory: CheckoutConflictViewModelFactory
    lateinit var viewModel: CheckoutConflictViewModel
    private val bindings by bind<CheckoutConflictActivityBinding>(R.id.checkout_conflict_activity)
    private var conflictAcapter: CheckoutConflictAdapter? = null

    companion object {
        private const val CHECKOUT_CONFLICT = "CHECKOUT_CONFLICT"
        private const val REPLACE_REQUEST_CODE = 170
        fun createIntent(source: Activity, checkoutConflict: FilledSynchronizedItems): Intent {
            val intent = source.intentFor<CheckoutConflictActivity>()
            intent.putExtra(CHECKOUT_CONFLICT, checkoutConflict)
            return intent
        }
    }

    /* ******************* */
    /*   Quantity Picker   */
    /* ******************* */

    private fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(this, item.product, item.quantityIncrementCount)

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        if (newQuantity == 0) {
            cancellableRemoveFromShoppingCart(product, oldQuantity)
        } else viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    private fun cancellableRemoveFromShoppingCart(product: Product, oldQuantity: Int) {
        viewModel.updateItemQuantity(product, 0, oldQuantity)
        displaySnackbar(view = shopping_cart_snackbar_container,
                        messageResId = R.string.shopping_cart_cancel_deletion_message,
                        actionResId = R.string.shopping_cart_cancel_deletion_action,
                        duration = Snackbar.LENGTH_LONG) {
            viewModel.updateItemQuantity(product, oldQuantity)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filledSynchronizedItems = intent.extras[CHECKOUT_CONFLICT]
        if (filledSynchronizedItems is FilledSynchronizedItems) {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.checkout_conflict_activity)
            injector.appComponent().inject(this)
            viewModel = getViewModel {
                vmFactory.supply(filledSynchronizedItems = filledSynchronizedItems,
                                 footerCartView = FooterCartView(findViewById(id.shopping_cart_footer),
                                                                 actionNameResource = string.checkout_conflict_delete_action,
                                                                 actionCart = ::onNextButtonClick))
            }
            bindings.model = viewModel

            viewModel.updateData()

            val itemViewCallbacks = object : CheckOutConflictCallbacks {
                override fun onQuantityClick(item: ShoppingCart.Item) = showQuantityPicker(item)
                override fun onReplaceClick(item: ShoppingCart.Item) = replaceProduct(item)
                override fun onDeleteAll() = onDeleteUnavailableItems()
            }

            viewModel.unavailableProductsList.observe(this, Observer {
                if (bindings.rcvLstProducts.adapter == null) {
                    conflictAcapter = CheckoutConflictAdapter(it, itemViewCallbacks)
                    bindings.rcvLstProducts.apply {
                        layoutManager = LinearLayoutManager(this@CheckoutConflictActivity)
                        addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
                        ItemTouchHelper(SwipeDismissCallbacks(
                                context = context,
                                isDismissable = { position -> !(conflictAcapter?.getItem(position)?.isHeaderView)!! },
                                deleteItem = { position ->
                                    if (!(conflictAcapter?.getItem(position)?.isHeaderView)!!) {
                                        conflictAcapter?.let { onDeleteProduct((it.getItem(position) as UiConflictCartItem).cartItem) }
                                        conflictAcapter?.let { it.removeItemAt(position) }
                                    }
                                }
                        )).attachToRecyclerView(this)
                        adapter = conflictAcapter
                    }
                } else
                    conflictAcapter?.updateData(it)
            })

        } else
            finish()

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

    private fun replaceProduct(shoppingCartItem: ShoppingCart.Item) {
        goTo(ProductReplacementActivity.createIntent(this, shoppingCartItem.product), REPLACE_REQUEST_CODE)
    }

    private fun onDeleteProduct(shoppingCartItem: ShoppingCart.Item) {
        cancellableRemoveFromShoppingCart(shoppingCartItem.product, shoppingCartItem.quantityIncrementCount)
    }

    private fun onNextButtonClick() {
        onDeleteUnavailableItems()
      //  finishActivity()
    }

    private fun finishActivity() {
        setResult(Activity.RESULT_OK, Intent())
        finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {

            REPLACE_REQUEST_CODE -> {
                if (resultCode != Activity.RESULT_OK) return
                data!!.let {
                    val newProduct = it.getParcelableExtra<Product>(ProductReplacementActivity.ARG_NEW_PRODUCT)
                }
                displaySnackbar(messageResId = R.string.product_replace_success,
                                duration = Snackbar.LENGTH_LONG,
                                view = shopping_cart_snackbar_container)
            }
        }
    }


}
