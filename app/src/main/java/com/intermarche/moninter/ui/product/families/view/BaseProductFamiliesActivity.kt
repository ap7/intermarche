package com.intermarche.moninter.ui.product.families.view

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
        offerId: String?,
        auctionId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.tagAddToCart(product, newQuantity, oldQuantity, auctionId = auctionId)
    }

    override fun showQuantityPicker(product: Product, offerId: String?, auctionId: String?) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.shoppingCart.getShoppingCartItemQuantity(
                productId = product.getIdProduct(offerId), offerId = offerId
            ),
            offerId = offerId,
            auctionId = auctionId
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
