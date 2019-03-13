package com.intermarche.moninter.ui.product.details

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View.VISIBLE
import androidx.appcompat.widget.Toolbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.ProductDetailsActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Listener
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.into
import javax.inject.Inject

class ProductDetailsActivity : BaseActivity(R.layout.product_details_activity), Listener, QuantityPickerDialog.OnDialogInteractionListener {

    companion object {

        private const val EXTRA_PRODUCT = "EXTRA_PRODUCT"

        fun createIntent(context: Context, product: Product): Intent =
                context.intentFor<ProductDetailsActivity>()
                        .putExtra(EXTRA_PRODUCT, product)

        fun makeTransitionAnimations(activity: Activity, view: ProductCellLayout, toolbar: Toolbar): ActivityOptions {
            return activity.run {

                val transitions = listOf(
                        view.descriptionTextView into getString(R.string.shared_elt_description),
                        view.benefitView into getString(string.shared_elt_benefit),
                        view.imageView into getString(string.shared_elt_product_image),
                        view.priceTextView into getString(string.shared_elt_price),
                        view.originPriceTextView into getString(string.shared_elt_origin_price),
                        view.volumePriceTextView into getString(string.shared_elt_volume_price),
                        view.quantityTextView into getString(string.shared_elt_picker_button),
                        view.shoppingCartView into getString(string.shared_elt_cart_button),
                        view.volumeTextView into getString(string.shared_elt_volume),
                        view.importantPictoContainer into getString(string.shared_elt_important_picto),
                        toolbar into getString(string.shared_elt_toolbar)
                ).filter { it.first.visibility == VISIBLE }
                        .toTypedArray()

                ActivityOptions.makeSceneTransitionAnimation(this, *transitions)
            }
        }
    }

    @Inject
    lateinit var productDetailsViewModelFactory: ProductDetailsViewModelFactory
    private val bindings by bind<ProductDetailsActivityBinding>(R.id.product_details_activity)
    private lateinit var viewModel: ProductDetailsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        this.window.applyDefaultTransitions()
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val product: Product = intent.getParcelableExtra(EXTRA_PRODUCT)

        viewModel = getViewModel { productDetailsViewModelFactory.supply(product) }

        bindings.model = viewModel
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
    }

    override fun onSupportNavigateUp(): Boolean {
        finishAfterTransition()
        return true
    }

    /* ****************************************
     * ViewModel listeners
     * ****************************************/
    override fun onGotoShoppingCart() {
        goTo(ShoppingCartActivity.createIntent(this))
    }

    override fun onSearchProduct() {
        goTo(SearchActivity.createIntent(this))
    }

    override fun onOpenQuantityPicker(product: Product, quantityIncrementCount: Int) {
        QuantityPickerDialog.show(this, product, quantityIncrementCount)
    }

    /* ****************************************
     * Quantity picker callbacks
     * ****************************************/
    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }
}