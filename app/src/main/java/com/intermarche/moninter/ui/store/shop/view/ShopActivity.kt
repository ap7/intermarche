package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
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

class ShopActivity :
    BaseShoppingCartToolbarActivity(
        R.layout.product_shop_activity,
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
        internal const val ARG_SHOP_ID = "x-shop_id"
        internal const val ARG_SHOP_IMAGE_URL = "x-image_url"
        internal const val ARG_AUCTION_ID = "x-auction-id"

        fun createIntent(
            source: Context,
            shopId: String,
            imageUrl: String? = null,
            auctionId: String? = null
        ) = source.intentFor<ShopActivity>().apply {
            putExtra(ARG_SHOP_ID, shopId)
            putExtra(ARG_AUCTION_ID, auctionId)
            imageUrl?.let { putExtra(ARG_SHOP_IMAGE_URL, it) }
        }
    }

    var auctionId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val shopId = intent.extras?.getString(ARG_SHOP_ID) ?: ""
        val shopImageUrl = intent.extras?.getString(ARG_SHOP_IMAGE_URL)
        auctionId = intent.extras?.getString(ARG_AUCTION_ID) ?: ""
        shopActivityDelegate.onCreate(
            shopId,
            shopImageUrl,
            auctionId,
            viewModel,
            bindings,
            supportFragmentManager,
            true,
            expandToolbar = false
        )
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return true
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        handleBack()
    }

    override fun onDestroy() {
        shopActivityDelegate.onDestroy(tagContext)
        super.onDestroy()
    }

    override fun onSupportNavigateUp() = finish().let { true }
    override fun showQuantityPicker(product: Product, offerId: String?, auctionId: String?) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.getShoppingCartItemQuantity(product = product, offerId = offerId),
            offerId = offerId,
            auctionId = this@ShopActivity.auctionId
        )
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.tagAddToCart(
            product = product,
            newQuantity = 1,
            oldQuantity = 0,
            auctionId = this.auctionId,
            from = TagManager.ADD_TO_CART_FROM.CLASSIC
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
