package com.intermarche.moninter.ui.favourite

import android.app.Activity
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.design.widget.CoordinatorLayout
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FavouriteActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAddToCartFromFavourites
import com.intermarche.moninter.tools.analytics.sendFavouritesBottomBarNavigationTag
import com.intermarche.moninter.tools.analytics.sendQuickViewOpenedFromFavourites
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInActivity
import javax.inject.Inject

class FavouriteActivity : NavigableActivity(R.layout.favourite_activity, Type.FAVOURITES, true),
        QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        private const val AUTH_REQUEST_CODE = 150
        private const val LEGACY_SIGN_IN_REQUEST_CODE = 250

        fun createIntent(source: Activity) = source.intentFor<FavouriteActivity>()
                .apply { addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT) }
    }

    @Inject lateinit var vmFactory: UsualProductsViewModelFactory
    @Inject override lateinit var tagManager: TagManager

    lateinit var viewModel: UsualProductsViewModel
    private var dialog: AlertDialog? = null

    private val coordinator by bindView<CoordinatorLayout>(R.id.usual_products)

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { vmFactory.supply() }

        val bindings = DataBindingUtil.bind<FavouriteActivityBinding>(coordinator)
        bindings.model = viewModel

        initSearchBar()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }

            else -> super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = listener
        tagManager.sendFavouritesBottomBarNavigationTag()
    }

    override fun onPause() {
        dialog?.dismiss()
        dialog = null
        viewModel.listener = null
        super.onPause()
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
        override fun onStartShoppingClick() {
            goTo(ProductUniversesActivity.createIntent(this@FavouriteActivity))
        }

        override fun onSignInClick() {
            launchSignInActivity(AUTH_REQUEST_CODE, LEGACY_SIGN_IN_REQUEST_CODE)
        }

        override fun onSignUpClick() {
            goTo(SignUpCredentialsActivity.createIntent(this@FavouriteActivity))
        }

        override fun onQuickViewOpen(product: Product) {
            viewModel.expandView(product.ean13)
            tagManager.sendQuickViewOpenedFromFavourites(product)
        }

        override fun onQuickViewClose(productId: String) {
            viewModel.collapseView(productId)
        }

        override fun onShoppingCartClick(model: ProductCellLayout.Model) {
            dialog = addToShoppingCart(model.product) { quantity ->
                viewModel.updateShoppingCart(model.product, quantity)
            }
            tagManager.sendAddToCartFromFavourites(model.product)
        }

        override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
            showQuantityPicker(model.product)
            tagManager.sendAddToCartFromFavourites(model.product)
        }

        override fun onSelectStoreClick() {
            goTo(StoreLocatorActivity.createIntent(this@FavouriteActivity))
        }

        override fun onShowDetails(product: Product, productCellLayout: ProductCellLayout) {
            val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this@FavouriteActivity, productCellLayout, toolbar!!)
            this@FavouriteActivity.window.applyDefaultTransitions()
            startActivity(ProductDetailsActivity.createIntent(this@FavouriteActivity, product), activityOptions.toBundle())
        }

        override fun onStoreStatus(storeStatus: StoreStatus) {
            handleStoreStatus(storeStatus, coordinator)
        }
    }
}