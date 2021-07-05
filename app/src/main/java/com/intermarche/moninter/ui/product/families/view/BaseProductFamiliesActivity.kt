package com.intermarche.moninter.ui.product.families.view

import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable

abstract class BaseProductFamiliesActivity(val layoutId: Int, type: Type) : NavigableShoppingCartToolbarActivity(layoutId = layoutId, type = type),
        QuantityPickerDialog.OnDialogInteractionListener,
        BaseListProductFragment.Delegate,
        ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback {
    abstract val viewModel: QuantityUpdateViewModel

    abstract fun getCurrentFragment(): BaseListProductFragment<*>?

    protected val filterDrawerManager by unsafeLazy {
        FilterDrawerManager(drawerLayout,
                navigationDrawerContentView,
                onFiltersSelectionUpdate = {
                    tagContext.updatePageFilter(it)
                    tagManager.tagScreenView(this, screenName)
                    getCurrentFragment()?.applyFilters(it)
                },
                onFilterClosed = ::onFilterClosed)
    }

    protected val sortDrawerManager by unsafeLazy {
        SortOrderDrawerManager(drawerLayout, navigationDrawerContentView).apply {
            onSortChangedListener = { sort ->
                tagContext.updatePageSort(sort)
                tagManager.tagScreenView(this@BaseProductFamiliesActivity, screenName)
                getCurrentFragment()?.applySort(sort)
            }
        }
    }

    override fun onBackPressed() {
        if (filterDrawerManager.isOpen()) filterDrawerManager.close()
        else {
            finish()
        }
    }

    abstract fun handelBack()
    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.sendAddToCartECom(product, this, newQuantity, oldQuantity)
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
    }

    override fun showQuantityPicker(product: Product, offerId: String?, stoFormat: StoFormat?) {
        QuantityPickerDialog.show(this, product, viewModel.shoppingCart.getShoppingCartItemQuantity(productId = product.getIdProduct(offerId), offerId = offerId), offerId = offerId, stoFormat = stoFormat)
    }

    /* ***************** */
    /*       Filters     */
    /* ***************** */

    override fun showFilters(data: Observable<State<Pair<List<UiFilterGroup>, Int>>>) {
        filterDrawerManager.bind(data.map { state -> state.map { SearchFilterViewManager.Model(it.first, it.second) } })
    }

    private fun onFilterClosed() = tagManager.sendFilterButtonPressed()

    override fun showSort() {
        sortDrawerManager.openDrawer()
    }


    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

}
