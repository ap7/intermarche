package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FavouriteListDetailsActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.SignOutViewModel
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.FavouriteProductsItemViewModel.ScreenStatus
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.FavouriteProductsListener
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ListDetailsListener
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FAVOURITE
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAddProductLimitationDialog
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

class FavouriteShoppingListDetailsActivity : NavigableActivity(R.layout.favourite_list_details_activity, Type.FAVOURITES),
        QuantityPickerDialog.OnDialogInteractionListener, FavouriteProductsListener, ListDetailsListener, ChooseBetweenShoppingListsDialogFragmentCallback {

    @Inject
    lateinit var vmFactory: FavouriteProductsViewModelFactory

    @Inject
    lateinit var signOutViewModelFactory: SignOutViewModelFactory

    lateinit var signOutViewModel: SignOutViewModel

    lateinit var viewModel: FavouriteProductsViewModel

    private var dialog: AlertDialog? = null
    private val bindings by bind<FavouriteListDetailsActivityBinding>(R.id.favourite_list_products)

    companion object {
        const val SELECTED_LIST_ID_KEY = "SELECTED_LIST_ID_KEY"
        const val SELECTED_LIST_NAME_KEY = "SELECTED_LIST_NAME_KEY"
        fun createIntent(source: Context, selectedListId: Int, selectedListName: String) = source.intentFor<FavouriteShoppingListDetailsActivity>().apply {
            this.putExtra(SELECTED_LIST_ID_KEY, selectedListId)
            this.putExtra(SELECTED_LIST_NAME_KEY, selectedListName)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { vmFactory.supply() }
        signOutViewModel = getViewModel { signOutViewModelFactory.supply() }
        signOutViewModel.setShouldLoggoutBehaviorSubscriber {
            showLogoutTab()
        }
        viewModel.listId = intent.extras?.getInt(SELECTED_LIST_ID_KEY) ?: 0
        viewModel.isFavouriteListDetails = true
        val listName = intent.extras?.getString(SELECTED_LIST_NAME_KEY)
        bindings.model = viewModel
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        listName?.let {
            viewModel.listName = it
            supportActionBar?.title = it
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
        viewModel.listDetailsListener = this
    }

    override fun onPause() {
        viewModel.listener = null
        viewModel.listDetailsListener = null
        dialog?.dismiss()
        dialog = null
        super.onPause()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            handleBack(FavouriteShoppingListsActivity.createIntent(this))
        }
        return true
    }

    private fun showQuantityPicker(product: Product) {
        QuantityPickerDialog.show(this, product, viewModel.getShoppingCartItem(product.idProduit)?.quantityIncrementCount, offerId = null)
    }

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    override fun onShoppingCartClick(model: CellProductModel) {
        dialog = addToShoppingCart(model.product, tagManager = tagManager, action = { quantity ->
            viewModel.updateItemQuantity(model.product, quantity)

        }, isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(model.product)))
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel) {
        showQuantityPicker(model.product)
    }


    override fun onShowDetails(product: Product, productCellLayout: ProductCellLayout) {
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, productCellLayout, toolbar!!)
        this.window.applyDefaultTransitions()
        startActivity(ProductDetailsActivity.createIntent(this, product, FROM_FAVOURITE), activityOptions.toBundle())
    }

    override fun onSearch() {
        goTo(SearchActivity.createIntent(this))
    }

    override fun onAddAllItems() {
        val availableProducts = viewModel.availableShoppingListProducts
        if (viewModel.isProductAdditionLimitExceededForProducts(availableProducts)) {
            showAddProductLimitationDialog(this)
            return
        }
        val totalAmount = availableProducts.map { it.price }.sum()
        dialog = showAlertDialog {
            setTitle(R.string.add_all_items_popup_title)
            setMessage(if (availableProducts.isEmpty()) getString(R.string.add_all_items_popup_value_only_unavailable_products)
                       else getString(if (availableProducts.size == viewModel.allShoppingListProducts.size) R.string.add_all_items_popup_value_only_available_products else R.string.add_all_items_popup_value, PriceFormatter.format(locale = Locale.getDefault(), currency = Currency.getInstance("EUR"), price = totalAmount)))
            setPositiveButton(R.string.add_all_items_popup_button_add) { dialog, _ ->
                dialog.dismiss()
                viewModel.allShoppingListProducts.map {
                    viewModel.updateItemQuantity(it, 1)
                }
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    override fun needReLogging() {
        signOutViewModel.signOut { ->
            showLogoutTab()
        }
    }

    override fun onGoToUniverseClick(universe: ProductCategory) {
        goTo(ProductShelvesActivity.createIntent(this, universe))
    }

    override fun onGoToShelvesClick() {
        goTo(ProductUniversesActivity.createIntent(this))
    }

    override fun onSignInClick() {
        //Nothing to do
    }

    override fun onSignUpClick() {
        //Nothing to do
    }

    override fun onStartShoppingClick() {
        //Nothing to do
    }

    override fun onSelectStoreClick() {
        //Nothing to do
    }

    override fun onStoreStatus(storeStatus: StoreStatus) {
        //Nothing to do
    }

    override fun sendScreenStatus(status: ScreenStatus) {
        //Nothing to do
    }

    override fun onDeleteProductsError() {
        displaySnackbar(R.string.ws_error_delete_usual_product,
                        R.string.retry, Snackbar.LENGTH_LONG, SnackbarType.ERROR) { viewModel.headerListViewModel.get()?.onRemoveClicked() }
    }

    override fun onQuickViewOpen(product: Product) {
        //Nothing to do
    }

    override fun onQuickViewClose(productId: String) {
        //Nothing to do
    }

    override fun onAddToFavouriteListClick(product: Product) {
        ChooseBetweenShoppingListsDialogFragment.newInstance(product = product, fragmentManager = supportFragmentManager)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this@FavouriteShoppingListDetailsActivity, shoppingListItem)
    }
}
