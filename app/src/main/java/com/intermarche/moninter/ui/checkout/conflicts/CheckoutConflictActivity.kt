package com.intermarche.moninter.ui.checkout.conflicts

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.CheckoutConflictActivityBinding
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.view.ProductReplacementActivity
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.UiCartFooter
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.shopping_cart_activity.*
import javax.inject.Inject

class CheckoutConflictActivity : BaseActivity(R.layout.checkout_conflict_activity), OnDialogInteractionListener {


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

    companion object {
        private const val CHECKOUT_CONFLICT = "CHECKOUT_CONFLICT"
        private const val REPLACE_REQUEST_CODE = 170
        fun createIntent(source: Activity, checkoutConflict: FilledSynchronizedItems): Intent {
            val intent = source.intentFor<CheckoutConflictActivity>()
            intent.putExtra(CHECKOUT_CONFLICT, checkoutConflict)
            return intent
        }
    }

    @Inject lateinit var vmFactory: CheckoutConflictViewModelFactory

    lateinit var viewModel: CheckoutConflictViewModel
    private val bindings by bind<CheckoutConflictActivityBinding>(R.id.checkout_conflict_activity)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filledSynchronizedItems = intent.extras[CHECKOUT_CONFLICT]
        if(filledSynchronizedItems is  FilledSynchronizedItems)
        {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.checkout_conflict_activity)
            injector.appComponent().inject(this)
            viewModel = getViewModel {
                vmFactory.supply(filledSynchronizedItems = filledSynchronizedItems,
                                 footerCartView = FooterCartView(findViewById(id.shopping_cart_footer),
                                                                 actionNameResource = string.checkout_conflict_delete_action,
                                                                 actionCart = ::onNextButtonClick),
                                 finishActivity = ::finishActivity,
                                 showQuantitypicker = { item -> showQuantityPicker(item) },
                                 replaceItem = { product -> replaceProduct(product) })
            }
            bindings.model = viewModel
            viewModel.setData()
        }
        else
            finish()

    }

    private fun onNextButtonClick() {
        viewModel.deleteNoStock()
    }

    override fun onResume() {
        super.onResume()
        viewModel.setData()
    }

    private fun finishActivity() {
        setResult(Activity.RESULT_OK, Intent())
        finish()
    }

    private fun replaceProduct(product: Product) {
        goTo(ProductReplacementActivity.createIntent(this, product), REPLACE_REQUEST_CODE)
    }

}
