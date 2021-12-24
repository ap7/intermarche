package com.intermarche.moninter.ui.product.families.view

import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel

abstract class BaseProductFamiliesActivity(val layoutId: Int, type: Type) :
    NavigableShoppingCartToolbarActivity(layoutId = layoutId, type = type),
    QuantityPickerDialog.OnDialogInteractionListener,
    BaseListProductFragment.Delegate,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback {
    abstract val viewModel: QuantityUpdateViewModel

    abstract fun getCurrentFragment(): BaseListProductFragment<*>?

    override fun onBackPressed() {
        finish()
    }

    abstract fun handelBack()
    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.sendAddToCartECom(product, this, newQuantity, oldQuantity)
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
    }

    override fun showQuantityPicker(product: Product, offerId: String?, stoFormat: StoFormat?) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.shoppingCart.getShoppingCartItemQuantity(
                productId = product.getIdProduct(offerId), offerId = offerId
            ),
            offerId = offerId,
            stoFormat = stoFormat
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
