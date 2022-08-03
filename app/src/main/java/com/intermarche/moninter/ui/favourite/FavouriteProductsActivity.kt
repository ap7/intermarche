package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.ViewGroup
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.FavouriteProductsActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FAVOURITE
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_CONNECTED_WITHOUT_ECOMMERCE
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_NOT_CONNECTED
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.retrieveSignInFragment
import javax.inject.Inject

class FavouriteProductsActivity :
    NavigableShoppingCartToolbarActivity(R.layout.favourite_products_activity, Type.QUICK_SHOPPING),
    QuantityPickerDialog.OnDialogInteractionListener,
    SignInDialog.Callbacks,
    ChooseBetweenShoppingListsDialogFragmentCallback {

    companion object {

        fun createIntent(source: Context) = source.intentFor<FavouriteProductsActivity>()
            .apply { addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT) }
    }

    @Inject
    lateinit var vmFactory: FavouriteProductsViewModelFactory

    lateinit var viewModel: FavouriteProductsViewModel
    override val bindings by bind<FavouriteProductsActivityBinding>(R.id.usual_products)

    private val coordinator by bindView<CoordinatorLayout>(R.id.usual_products)

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { vmFactory.supply() }
        bindings.model = viewModel
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            handleBack(FavouriteActivity.createIntent(this))
        }
        return true
    }

    override fun onResume() {
        super.onResume()
        manageToolbar()
        viewModel.listener = listener
        tagManager.sendFavouritesBottomBarNavigationTag()
    }

    override fun onPause() {
        dialog?.dismiss()
        dialog = null
        viewModel.listener = null
        super.onPause()
    }

    private fun manageToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar?.setNavigationIcon(R.drawable.ic_arrow_back)
        toolbar?.setTitle(R.string.favourite_activity_product_title)
    }

    private fun showQuantityPicker(product: Product) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.shoppingCart.getShoppingCartItemQuantity(productId = product.getIdProduct()),
            offerId = null
        )
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
        tagManager.tagAddToCart(product, newQuantity, oldQuantity)
    }

    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess() {
        reloadDataLayer()
        retrieveSignInFragment?.dismiss()
        viewModel.observeProducts()
        tagManager.sendSignInSuccess()
    }

    override fun onSignInFailure() {
        retrieveSignInFragment?.dismiss()
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }

    /* *********************************************
     * ViewModel Listeners
     * *********************************************/
    @Suppress("TooManyFunctions")
    val listener = object : FavouriteProductsViewModel.FavouriteProductsListener {

        override fun onAddToFavouriteListClick(product: Product) {
            addToShoppingCartList(product = product)
        }

        override fun onRecommendationClick(product: Product) {
            goTo(
                RecommendationActivity.createIntent(
                    this@FavouriteProductsActivity, product,
                    screenName = RecommendationScreenTag.SHOPPING_LIST
                )
            )
        }

        override fun onDeleteProductsError() {
            displaySnackbar(
                messageRes = R.string.ws_error_delete_usual_product,
                actionLabelRes = R.string.retry,
                duration = Snackbar.LENGTH_LONG,
                snackbarType = SnackbarType.ERROR
            ) { viewModel.headerListViewModel.get()?.onRemoveClicked() }
        }

        override fun sendScreenStatus(status: ScreenStatus) {
            when (status) {

                USER_CONNECTED_WITHOUT_ECOMMERCE ->
                    tagManager.sendFavouriteProductsViewWhenUserConnectedAndPdvWithoutEcommerce()

                USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY ->
                    tagManager.sendFavouriteProductsViewWhenUserConnectedAndListNotEmpty()

                USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY ->
                    tagManager.sendFavouriteProductsViewWhenUserConnectedAndListEmpty()

                USER_NOT_CONNECTED ->
                    tagManager.sendFavouriteProductsViewWhenUserNotConnected()
            }
        }

        override fun onStartShoppingClick() {
            goTo(ProductUniversesActivity.createIntent(this@FavouriteProductsActivity))
        }

        override fun onSignInClick() {
            launchSignInFragment()
        }

        override fun onSignUpClick() {
            goTo(SignUpCredentialsActivity.createIntent(this@FavouriteProductsActivity))
        }

        override fun onQuickViewOpen(product: Product) {
            tagManager.sendQuickViewOpenedFromFavourites(product)
        }

        override fun onQuickViewClose(productId: String) {
        }

        override fun onShoppingCartClick(model: CellProductModel, auctionId: String?) {
            dialog = addToShoppingCart(
                model.product,
                tagManager = tagManager,
                action = { quantity ->
                    viewModel.updateItemQuantity(model.product, quantity)
                },
                isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                    listOf(model.product)
                ),
                from = TagManager.ADD_TO_CART_FROM.REGULAR_PRODUCTS
            )
            tagManager.sendAddToCartFromFavourites(model.product)
        }

        override fun onShoppingCartQuantityClick(model: CellProductModel, auctionId: String?) {
            showQuantityPicker(model.product)
            tagManager.sendAddToCartFromFavourites(model.product)
        }

        override fun onSelectStoreClick() {
            goTo(
                StoreLocatorActivityResultContract().createIntent(
                    this@FavouriteProductsActivity,
                    StoreType.DRIVE
                )
            )
        }

        override fun onShowDetails(
            productItemViewModel: ProductItemViewModel,
            productCellLayout: ViewGroup
        ) {
            val activityOptions = ProductDetailsActivity.makeTransitionAnimations(
                this@FavouriteProductsActivity,
                productCellLayout
            )
            this@FavouriteProductsActivity.window.applyDefaultTransitions()
            startActivity(
                ProductDetailsActivity.createIntent(
                    this@FavouriteProductsActivity,
                    productItemViewModel.cellModel.product, FROM_FAVOURITE,
                    quantityTextInitial = if (productItemViewModel.isProductInCart.get())
                        productItemViewModel.quantityLabel.get() else ""
                ),
                activityOptions.toBundle()
            )
        }

        override fun onStoreStatus(storeStatus: StoreStatus) {
            handleStoreStatus(storeStatus, coordinator)
        }

        override fun onSearch() {
            goTo(SearchActivity.createIntent(this@FavouriteProductsActivity))
        }
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this@FavouriteProductsActivity, shoppingListItem)
    }
}
