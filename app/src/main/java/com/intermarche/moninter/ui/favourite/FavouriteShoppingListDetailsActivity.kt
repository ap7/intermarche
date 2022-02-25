package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.ViewGroup
import com.criteo.storetailsdk.view.models.StoFormat
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FavouriteListDetailsActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.FavouriteProductsListener
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ListDetailsListener
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FAVOURITE
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import java.util.Currency
import javax.inject.Inject

class FavouriteShoppingListDetailsActivity :
    NavigableShoppingCartToolbarActivity(R.layout.favourite_list_details_activity, Type.FAVOURITES),
    QuantityPickerDialog.OnDialogInteractionListener,
    FavouriteProductsListener,
    ListDetailsListener,
    ChooseBetweenShoppingListsDialogFragmentCallback {

    @Inject
    lateinit var vmFactory: FavouriteProductsViewModelFactory

    lateinit var viewModel: FavouriteProductsViewModel

    override val bindings by bind<FavouriteListDetailsActivityBinding>(R.id.favourite_list_products)

    companion object {
        const val SELECTED_LIST_ID_KEY = "SELECTED_LIST_ID_KEY"
        const val SELECTED_LIST_NAME_KEY = "SELECTED_LIST_NAME_KEY"
        const val SELECTED_LIST_SIZE_KEY = "SELECTED_LIST_SIZE_KEY"
        fun createIntent(
            source: Context,
            selectedListId: Int,
            selectedListName: String,
            listSize: Int
        ) = source.intentFor<FavouriteShoppingListDetailsActivity>().apply {
            this.putExtra(SELECTED_LIST_ID_KEY, selectedListId)
            this.putExtra(SELECTED_LIST_NAME_KEY, selectedListName)
            this.putExtra(SELECTED_LIST_SIZE_KEY, listSize)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { vmFactory.supply() }
        viewModel.listId = intent.extras?.getInt(SELECTED_LIST_ID_KEY) ?: 0
        viewModel.listMaximumSize = intent.extras?.getInt(SELECTED_LIST_SIZE_KEY) ?: 0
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

    private fun showQuantityPicker(product: Product, stoFormat: StoFormat?) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.shoppingCart.getShoppingCartItemQuantity(productId = product.getIdProduct()),
            offerId = null,
            stoFormat = stoFormat
        )
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        dialog = addToShoppingCart(
            model.product,
            tagManager = tagManager,
            action = { quantity ->
                tagManager.sendProductAddBasketCriteo(model.product, null, quantity)
                viewModel.updateItemQuantity(model.product, quantity)
                tagManager.sendAddToCartFromShoppingList(model.product)
            },
            isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(model.product))
        )
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?) {
        showQuantityPicker(model.product, stoFormat)
    }

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        productCellLayout: ViewGroup,
        stoFormat: StoFormat?
    ) {
        tagManager.sendOpenProductCriteo(productItemViewModel.cellModel.product, null)
        val activityOptions =
            ProductDetailsActivity.makeTransitionAnimations(this, productCellLayout)
        this.window.applyDefaultTransitions()
        startActivity(
            ProductDetailsActivity.createIntent(
                this,
                productItemViewModel.cellModel.product,
                FROM_FAVOURITE,
                quantityTextInitial = if (productItemViewModel.isProductInCart.get()) productItemViewModel.quantityLabel.get() else ""
            ),
            activityOptions.toBundle()
        )
    }

    override fun onSearch() {
        goTo(SearchActivity.createIntent(this))
    }

    override fun onAddAllItems() {
        val filteredProductsPair = viewModel.filterAddAllProducts()
        val filteredProducts = filteredProductsPair.first
        if (filteredProducts.isEmpty()) {
            dialog = showAlertDialog {
                setTitle(R.string.information)
                setMessage(getString(R.string.add_all_items_popup_no_products))
                setPositiveButton(R.string.ok) { dialog, _ ->
                    dialog.dismiss()
                }
            }
        } else {
            val totalAmount = filteredProducts.map { it.price }.sum()
            dialog = showAlertDialog {
                setTitle(R.string.add_all_items_popup_title)
                setMessage(
                    if (filteredProducts.all { !it.isAvailable })
                        getString(R.string.add_all_items_popup_value_only_unavailable_products)
                    else getString(
                        if (filteredProducts.none { !it.isAvailable }) {
                            if (filteredProductsPair.second) R.string.add_all_items_popup_value_only_available_products_clean else R.string.add_all_items_popup_value_only_available_products
                        } else
                            R.string.add_all_items_popup_value,
                        PriceFormatter.format(
                            locale = countryLocale,
                            currency = Currency.getInstance("EUR"),
                            price = totalAmount
                        )
                    )
                )
                setPositiveButton(if (filteredProductsPair.second) R.string.add_all_items_popup_button_add else R.string.ok) { dialog, _ ->
                    dialog.dismiss()
                    filteredProducts.forEach {
                        viewModel.updateItemQuantity(it, 1)
                    }
                }
                setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
            }
        }
    }

    override fun onGoToUniverseClick(universe: ProductCategory) {
        goTo(ProductShelvesActivity.createIntent(this, universe))
    }

    override fun onGoToShelvesClick() {
        goTo(ProductUniversesActivity.createIntent(this))
    }

    override fun onSignInClick() {
        // Nothing to do
    }

    override fun onSignUpClick() {
        // Nothing to do
    }

    override fun onStartShoppingClick() {
        // Nothing to do
    }

    override fun onSelectStoreClick() {
        // Nothing to do
    }

    override fun onStoreStatus(storeStatus: StoreStatus) {
        // Nothing to do
    }

    override fun sendScreenStatus(status: ScreenStatus) {
        // Nothing to do
    }

    override fun onDeleteProductsError() {
        displaySnackbar(
            R.string.ws_error_delete_usual_product,
            R.string.retry, Snackbar.LENGTH_LONG, SnackbarType.ERROR
        ) { viewModel.headerListViewModel.get()?.onRemoveClicked() }
    }

    override fun onQuickViewOpen(product: Product) {
        // Nothing to do
    }

    override fun onQuickViewClose(productId: String) {
        // Nothing to do
    }

    override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
        addToShoppingCartList(product)
    }

    override fun onRecommendationClick(product: Product) {
        goTo(
            RecommendationActivity.createIntent(
                this,
                product,
                screenName = RecommendationScreenTag.SHOPPING_LIST
            )
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this@FavouriteShoppingListDetailsActivity, shoppingListItem)
    }
}
