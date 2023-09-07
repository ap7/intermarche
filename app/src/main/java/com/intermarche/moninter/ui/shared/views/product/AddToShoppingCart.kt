package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.AddToCartFrom.CLASSIC
import com.intermarche.moninter.core.analytics.AddToCartFrom.POP_DISCOUNT
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.core.analytics.TagManager.SearchProductData
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.discount
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.toText
import com.intermarche.moninter.ui.showAddProductLimitationDialog
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

fun Fragment.addToShoppingCart(
    product: Product,
    action: (Int) -> Unit,
    tagManager: TagManager,
    isLimitationExceeded: Boolean = false,
    isInDetails: Boolean = false,
    productNutrition: ProductNutrition? = null,
    from: AddToCartFrom = CLASSIC,
    adTrackingMetaData: AdTrackingMetaData? = null,
): AlertDialog? {
    return activity?.addToShoppingCart(
        product = product,
        action = action,
        tagManager = tagManager,
        isLimitationExceeded = isLimitationExceeded,
        isInDetails = isInDetails,
        productNutrition = productNutrition,
        from = from,
        adTrackingMetaData = adTrackingMetaData,
    )
}

fun Context.addToShoppingCart(
    product: Product,
    action: (Int) -> Unit,
    tagManager: TagManager,
    isLimitationExceeded: Boolean = false,
    isInDetails: Boolean = false,
    productNutrition: ProductNutrition? = null,
    from: AddToCartFrom = CLASSIC,
    searchProductData: SearchProductData? = null,
    adTrackingMetaData: AdTrackingMetaData? = null,
): AlertDialog? {
    return if (isLimitationExceeded) {
        showAddProductLimitationDialog(this)
    } else {
        with(product.discount) {
            return if (this is BundleDiscount) {
                showBundleDiscountDialog(
                    discount = this,
                    addToShoppingCart = action,
                    tagManager = tagManager,
                    product = product,
                    isInDetails = isInDetails,
                    productNutrition = productNutrition,
                )
            } else {
                action(1)
                tagManager.tagAddToCart(
                    product = product,
                    newQuantity = 1,
                    oldQuantity = 0,
                    from = from,
                    isInDetails = isInDetails,
                    productNutrition = productNutrition,
                    searchProductData = searchProductData,
                    adTrackingMetaData = adTrackingMetaData,
                )
                null
            }
        }
    }
}

private fun Context.showBundleDiscountDialog(
    discount: BundleDiscount,
    addToShoppingCart: (Int) -> Unit,
    resources: AndroidResources = AndroidResources(this),
    tagManager: TagManager,
    product: Product,
    isInDetails: Boolean = false,
    productNutrition: ProductNutrition? = null,
) = showAlertDialog {
    setTitle(discount.toText(resources, countryLocale, currency))
    setMessage(
        getString(
            R.string.shopping_cart_add_bundle_dialog_message,
            PriceFormatter.format(countryLocale, currency, discount.amount, round = true),
            discount.bundleSize,
        ),
    )
    setPositiveButton(R.string.shopping_cart_add_bundle_dialog_button_yes) { dialog, _ ->
        addToShoppingCart(discount.bundleSize)
        tagManager.tagAddToCart(
            product = product,
            newQuantity = discount.bundleSize,
            oldQuantity = 0,
            from = POP_DISCOUNT,
            isInDetails = isInDetails,
            productNutrition = productNutrition,
        )
        dialog.dismiss()
    }
    setNegativeButton(R.string.shopping_cart_add_bundle_dialog_button_no) { dialog, _ ->
        addToShoppingCart(1)
        tagManager.tagAddToCart(
            product = product,
            newQuantity = 1,
            oldQuantity = 0,
            from = POP_DISCOUNT,
            isInDetails = isInDetails,
            productNutrition = productNutrition,
        )
        dialog.dismiss()
    }
}
