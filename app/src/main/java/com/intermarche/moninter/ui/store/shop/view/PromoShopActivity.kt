package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.PROMO_SHOP_ID
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelFactory
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class PromoShopActivity :
    NavigableShoppingCartToolbarActivity(
        R.layout.product_shop_activity,
        type = Type.PROMO,
        isRootActivity = false,
    ),
    BaseListProductFragment.Delegate,
    QuantityPickerDialog.OnDialogInteractionListener,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback {
    private val shopActivityDelegate: ShopActivityDelegate = ShopActivityDelegate()
    val bindings by bind<ProductShopActivityBinding>(R.id.shop_frame_layout)

    @Inject
    lateinit var viewModelFactory: ShopViewModelFactory
    val viewModel by viewModels<ShopViewModel> { viewModelFactory }

    companion object {
        fun createIntent(source: Context) = source.intentFor<PromoShopActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        shopActivityDelegate.onCreate(
            PROMO_SHOP_ID,
            null,
            null,
            viewModel,
            bindings,
            supportFragmentManager,
            false,
            expandToolbar = true,
        )
    }

    override fun onDestroy() {
        shopActivityDelegate.onDestroy(tagContext)
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        handleBack()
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
            newQuantity = 1,
            oldQuantity = 0,
            adTrackingMetaData = adTrackingMetaData,
            from = AddToCartFrom.CLASSIC,
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
