package com.intermarche.moninter.ui.favourite

import android.app.Activity
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FavouriteActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendFavouritesBottomBarNavigationTag
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class FavouriteActivity : NavigableActivity(R.layout.favourite_activity, Type.FAVOURITES, true),
        QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<FavouriteActivity>()
                .apply { addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT) }
    }

    @Inject lateinit var vmFactory: UsualProductsViewModelFactory
    @Inject override lateinit var tagManager: TagManager

    lateinit var viewModel: UsualProductsViewModel
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { vmFactory.supply() }

        val bindings = DataBindingUtil.bind<FavouriteActivityBinding>(findViewById(R.id.usual_products))
        bindings.model = viewModel

        initSearchBar()
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = listener
        tagManager.sendFavouritesBottomBarNavigationTag()
    }

    override fun onPause() {
        super.onPause()
        dialog?.dismiss()
        dialog = null
        viewModel.listener = null
    }

    private fun initSearchBar() {
        findViewById<View>(R.id.toolbar_search).apply {
            setOnClickListener { goTo(SearchActivity.createIntent(this@FavouriteActivity)) }
        }
    }

    private fun showQuantityPicker(product: Product) {
        QuantityPickerDialog.show(this, product, viewModel.getShoppingCartItem(product.ean13)?.quantityIncrementCount)
    }

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        viewModel.updateShoppingCart(product, newQuantity)
    }

    /* *********************************************
     * ViewModel Listeners
     * *********************************************/
    val listener = object : UsualProductsViewModel.UsualProductsListener {
        override fun onQuickViewOpen(productId: String) {
            viewModel.expandView(productId)
        }

        override fun onQuickViewClose(productId: String) {
            viewModel.collapseView(productId)
        }

        override fun onShoppingCartClick(model: ProductCellLayout.Model) {
            dialog = addToShoppingCart(model.product) { quantity ->
                viewModel.updateShoppingCart(model.product, quantity)
            }
        }

        override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
            showQuantityPicker(model.product)
        }
    }
}