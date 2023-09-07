package com.intermarche.moninter.ui.quickShopping

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.databinding.QuickShoppingActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.favourite.FavouriteShoppingListDetailsActivity
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import java.util.Currency
import javax.inject.Inject

class QuickShoppingActivity :
    BaseActivity(R.layout.quick_shopping_activity),
    QuantityPickerDialog.OnDialogInteractionListener,
    ShoppingListEditTextDialogFragment.GeneralFormDialogFragmentListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<QuickShoppingActivity>()
    }

    @Inject
    lateinit var factory: QuickShoppingViewModelFactory
    private val viewModel by viewModels<QuickShoppingViewModel> { factory }

    val bindings by bind<QuickShoppingActivityBinding>(R.id.quick_shopping_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        onStartRequest()
        viewModel.updateCellList()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshShoppingList()
    }

    private fun onStartRequest() {
        bindings.composeQuickShopping.setContent {
            QuickShoppingScreen(
                viewModel,
                listenerQuickShopping,
                listenerCellActions,
                listenerTracking,
            )
        }
        viewModel.getLastOrderProducts()
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        from: AddToCartFrom?,
    ) {
        viewModel.updateItemQuantity(
            product,
            newQuantity,
            oldQuantity,
            offerId = offerId,
        )
    }

    private val listenerQuickShopping: (actions: QuickShoppingActions) -> Unit = { action ->
        when (action) {
            QuickShoppingActions.AddAllProducts -> {
                computeDialogWordings()
            }
            QuickShoppingActions.CreateShoppingList -> {
                ShoppingListEditTextDialogFragment.newInstance(
                    fragmentManager = supportFragmentManager,
                    popupContext = ShoppingListEditTextDialogFragment.PopupContext.CREATE_LIST,
                )
            }
            is QuickShoppingActions.SeeShoppingListDetail -> {
                action.item.let { shoppingListItem ->
                    goTo(
                        FavouriteShoppingListDetailsActivity.createIntent(
                            this,
                            shoppingListItem.listId,
                            shoppingListItem.libelle,
                            shoppingListItem.nbProduct,
                        ),
                    )
                }
            }
            QuickShoppingActions.GoShopping -> {
                goTo(ProductUniversesActivity.createIntent(this))
            }
            QuickShoppingActions.RetryLastOrder -> viewModel.getLastOrderProducts()
            QuickShoppingActions.DisplayedShoppingList -> {
                viewModel.refreshShoppingList()
            }
        }
    }

    private val listenerCellActions: (
        actions: CellProductActions,
        cellProductModel: CellProductModel,
    ) -> Unit =
        { action, cellProductModel ->
            when (action) {
                CellProductActions.PRODUCT -> {
                    startActivity(
                        ProductDetailsActivity.createIntent(
                            this,
                            cellProductModel.product,
                            null,
                            null,
                            null,
                            null,
                        ),
                    )
                }
                CellProductActions.SHOPPING_LIST -> {
                    addToShoppingCartList(cellProductModel.product)
                }
                CellProductActions.ADD_CART -> {
                    addToShoppingCart(
                        cellProductModel.product,
                        tagManager = tagManager,
                        action = { quantity ->
                            viewModel.updateItemQuantity(cellProductModel.product, quantity)
                        },
                    )
                }
                CellProductActions.ADD_CART_QUANTITY -> {
                    QuantityPickerDialog.show(
                        activity = this@QuickShoppingActivity,
                        product = cellProductModel.product,
                        quantityIncrementCount = cellProductModel.quantity,
                        offerId = null,
                    )
                }
                CellProductActions.ALTERNATIVES -> {
                    goTo(
                        RecommendationActivity.createIntent(
                            this@QuickShoppingActivity,
                            cellProductModel.product,
                            false,
                            null,
                        ),
                    )
                }
                else -> {
                    // Nothing
                }
            }
        }

    private val listenerTracking: (
        tracking: String,
    ) -> Unit = {
        tagManager.tagEvent(
            getString(R.string.interaction_shopping_minute_sections),
            it,
        )
    }

    private fun showAddDialog(
        title: Int,
        message: String,
        positiveText: Int,
        negativeAction: Boolean = true,
        positiveAction: () -> Unit = { viewModel.addAllProductsToCart() },
    ) {
        dialog = showAlertDialog {
            setTitle(title)
            setMessage(message)
            if (negativeAction) {
                setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
            }
            setPositiveButton(positiveText) { dialog, _ ->
                dialog.dismiss()
                positiveAction.invoke()
            }
        }
    }

    private fun computeDialogWordings() {
        val case = viewModel.addAllCases ?: QuickShoppingAddAllCases.Empty()
        val positiveWording =
            if (case.productsRemoved) R.string.ok else R.string.add_all_items_popup_button_add
        when (case) {
            is QuickShoppingAddAllCases.Empty -> {
                showAddDialog(
                    R.string.information,
                    getString(R.string.add_all_items_popup_no_products),
                    R.string.ok,
                    false,
                ) { }
            }
            is QuickShoppingAddAllCases.NoneAvailable -> {
                showAddDialog(
                    R.string.add_all_items_popup_title,
                    getString(R.string.add_all_items_popup_value_only_unavailable_products),
                    positiveWording,
                )
            }
            is QuickShoppingAddAllCases.SomeAvailable, is QuickShoppingAddAllCases.AllAvailable -> {
                val wordingID = when {
                    case == QuickShoppingAddAllCases.SomeAvailable() -> R.string.add_all_items_popup_value
                    case.productsRemoved -> R.string.add_all_items_popup_value_only_available_products_clean
                    else -> R.string.add_all_items_popup_value_only_available_products
                }
                val wording = getString(
                    wordingID,
                    PriceFormatter.format(
                        locale = countryLocale,
                        currency = Currency.getInstance("EUR"),
                        price = viewModel.lastOrderDataHolder.filteredAvailableProductsPrice,
                    ),
                )
                showAddDialog(R.string.add_all_items_popup_title, wording, positiveWording)
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onSuccessfulListOperation(
        popupContext: ShoppingListEditTextDialogFragment.PopupContext,
    ) {
        viewModel.getShoppingLists()
    }

    override fun notifyListAdapter() {
        viewModel.getShoppingLists()
    }
}
