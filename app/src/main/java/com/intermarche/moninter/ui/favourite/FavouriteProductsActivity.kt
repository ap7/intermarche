package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.FavouriteProductsActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isFavouriteProductsListEnabled
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.SignOutViewModel
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_CONNECTED_WITHOUT_ECOMMERCE
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_NOT_CONNECTED
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FAVOURITE
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.SnackbarType.ERROR
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.retrieveSignInFragment
import javax.inject.Inject

class FavouriteProductsActivity : NavigableActivity(R.layout.favourite_products_activity, Type.FAVOURITES, !isFavouriteProductsListEnabled()),
        QuantityPickerDialog.OnDialogInteractionListener, SignInDialog.Callbacks {

    companion object {

        fun createIntent(source: Context) = source.intentFor<FavouriteProductsActivity>()
                .apply { addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT) }
    }

    @Inject
    lateinit var vmFactory: FavouriteProductsViewModelFactory

    @Inject
    override lateinit var tagManager: TagManager

    @Inject
    lateinit var signOutViewModelFactory: SignOutViewModelFactory

    lateinit var viewModel: FavouriteProductsViewModel
    lateinit var signOutViewModel: SignOutViewModel
    private val bindings by bind<FavouriteProductsActivityBinding>(R.id.usual_products)

    private var dialog: AlertDialog? = null

    private val coordinator by bindView<CoordinatorLayout>(R.id.usual_products)

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { vmFactory.supply() }
        signOutViewModel = getViewModel { signOutViewModelFactory.supply() }
        signOutViewModel.setShouldLoggoutBehaviorSubscriber() {
            showLogoutTab()
        }
        bindings.model = viewModel
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home && isFavouriteProductsListEnabled()) {
            finish()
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
        if (!isFavouriteProductsListEnabled()) {
            toolbar?.setNavigationIcon(R.drawable.ic_logo_intermarche)
            toolbar?.setPadding(resources.getDimensionPixelSize(R.dimen.value_16dp), toolbar?.paddingTop
                    ?: 0, toolbar?.paddingRight ?: 0, toolbar?.paddingBottom ?: 0)
            toolbar?.title = ""
        } else {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            toolbar?.setNavigationIcon(R.drawable.ic_arrow_back)
            toolbar?.setTitle(R.string.favourite_activity_product_title)
        }
    }

    private fun showQuantityPicker(product: Product) {
        QuantityPickerDialog.show(this, product, viewModel.getShoppingCartItem(product.idProduit)?.quantityIncrementCount, offerId = null)
    }

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity)
    }

    override fun onTabSelected(tab: Tab) {
        super.onTabSelected(tab)
        tagManager.sendFavouritesLeft(viewModel.stats)
    }

    //================================================
    // SignInFragment Callbacks
    //================================================

    override fun onSignInSuccess() {
        retrieveSignInFragment?.dismiss()
        viewModel.observeProducts()
        tagManager.sendSignInSuccess()
    }

    override fun onSignInFailure() {
        retrieveSignInFragment?.dismiss()
        displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
    }

    /* *********************************************
     * ViewModel Listeners
     * *********************************************/
    val listener = object : FavouriteProductsViewModel.UsualProductsListener {
        override fun onAddToFavouriteListClick(product: Product) {
            ChooseBetweenShoppingListsDialogFragment.newInstance(product) { item ->
                displaySnackbar(messageResId = R.string.favourite_shopping_update_list_snackbar_message,
                                actionResId = R.string.favourite_shopping_update_list_snackbar_action,
                                snackbarType = ERROR,
                                duration = Snackbar.LENGTH_LONG) { launchListDetailsActivity(item) }
            }.show(supportFragmentManager, ChooseBetweenShoppingListsDialogFragment::class.java.simpleName)
        }

        private fun launchListDetailsActivity(listItem: ListItemViewModel) {
            goTo(FavouriteShoppingListDetailsActivity.createIntent(this@FavouriteProductsActivity, listItem.listId, listItem.name))
        }

        override fun onDeleteProductsError() {
            displaySnackbar(R.string.ws_error_delete_usual_product,
                            R.string.retry, Snackbar.LENGTH_LONG, SnackbarType.ERROR) { viewModel.headerListViewModel.get()?.onRemoveClicked() }
        }

        override fun needReLogging() {
            signOutViewModel.signOut { ->
                showLogoutTab()
            }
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

        override fun onShoppingCartClick(model: ProductCellLayout.Model) {
            dialog = addToShoppingCart(model.product) { quantity ->
                viewModel.updateItemQuantity(model.product, quantity)

            }
            tagManager.sendAddToCartFromFavourites(model.product)
            tagManager.sendAdjustAddToCartEvent()
        }

        override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
            showQuantityPicker(model.product)
            tagManager.sendAddToCartFromFavourites(model.product)
        }

        override fun onSelectStoreClick() {
            goTo(StoreLocatorActivity.createIntent(this@FavouriteProductsActivity))
        }

        override fun onShowDetails(product: Product, productCellLayout: ProductCellLayout) {
            val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this@FavouriteProductsActivity, productCellLayout, toolbar!!)
            this@FavouriteProductsActivity.window.applyDefaultTransitions()
            startActivity(ProductDetailsActivity.createIntent(this@FavouriteProductsActivity, product, FROM_FAVOURITE), activityOptions.toBundle())
        }

        override fun onStoreStatus(storeStatus: StoreStatus) {
            handleStoreStatus(storeStatus, coordinator)
        }

        override fun onSearch() {
            goTo(SearchActivity.createIntent(this@FavouriteProductsActivity))
        }
    }


}
