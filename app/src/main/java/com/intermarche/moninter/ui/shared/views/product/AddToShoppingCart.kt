package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.POP_DISCOUNT
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.discount
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.toText
import com.intermarche.moninter.ui.showAddProductLimitationDialog
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale


fun Context.addToShoppingCart(product: Product,
                              action: (Int) -> Unit,
                              tagManager: TagManager,
                              isLimitationExceeded: Boolean = false): AlertDialog? {
    return if (isLimitationExceeded) {
        showAddProductLimitationDialog(this)
    } else {
        with(product.discount) {
            return if (this is BundleDiscount) {
                showBundleDiscountDialog(this, action, tagManager = tagManager, product = product)
            } else {
                action(1)
                tagManager.sendAddToCartECom(product, this@addToShoppingCart, 1, 0)
                null
            }
        }
    }
}

private fun Context.showBundleDiscountDialog(discount: BundleDiscount,
                                             addToShoppingCart: (Int) -> Unit,
                                             resources: AndroidResources = AndroidResources(this),
                                             tagManager: TagManager,
                                             product: Product) = showAlertDialog {
    setTitle(discount.toText(resources, Locale.getDefault(), currency))
    setMessage(getString(R.string.shopping_cart_add_bundle_dialog_message,
                         PriceFormatter.format(Locale.getDefault(), currency, discount.amount, round = true),
                         discount.bundleSize))
    setPositiveButton(R.string.shopping_cart_add_bundle_dialog_button_yes) { dialog, _ ->
        addToShoppingCart(discount.bundleSize)
        tagManager.sendAddToCartECom(product, this@showBundleDiscountDialog, discount.bundleSize, 0, form = POP_DISCOUNT)
        dialog.dismiss()
    }
    setNegativeButton(R.string.shopping_cart_add_bundle_dialog_button_no) { dialog, _ ->
        addToShoppingCart(1)
        tagManager.sendAddToCartECom(product, this@showBundleDiscountDialog, 1, 0, form = POP_DISCOUNT)
        dialog.dismiss()
    }
}
