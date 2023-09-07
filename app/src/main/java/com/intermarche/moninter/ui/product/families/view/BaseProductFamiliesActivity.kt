package com.intermarche.moninter.ui.product.families.view

import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel

abstract class BaseProductFamiliesActivity(val layoutId: Int) :
    BaseShoppingCartToolbarActivity(layoutId = layoutId),
    QuantityPickerDialog.OnDialogInteractionListener,
    BaseListProductFragment.Delegate,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback {
    abstract val viewModel: QuantityUpdateViewModel

    abstract fun getCurrentFragment(): BaseListProductFragment<*>?

    abstract fun handelBack()
    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        from: AddToCartFrom?,
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.tagAddToCart(
            product = product,
            newQuantity = newQuantity,
            oldQuantity = oldQuantity,
            from = from ?: AddToCartFrom.CLASSIC,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun showQuantityPicker(
        product: Product,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        QuantityPickerDialog.show(
            activity = this,
            product = product,
            quantityIncrementCount = viewModel.getShoppingCartItemQuantity(
                product = product,
                offerId = offerId,
            ),
            offerId = offerId,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
