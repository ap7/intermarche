package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.core.os.BundleCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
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
        internal const val ARG_AD_TRACKING_META_DATA_KEY = "x-tracking-meta-data-key"

        fun createIntent(
            source: Context,
            shopId: String,
            imageUrl: String? = null,
            auctionId: String? = null,
        ) = source.intentFor<ShopActivity>().apply {
            putExtra(ARG_SHOP_ID, shopId)
            putExtra(ARG_AD_TRACKING_META_DATA_KEY, auctionId)
            imageUrl?.let { putExtra(ARG_SHOP_IMAGE_URL, it) }
        }
    }

    private var adTrackingMetaData: AdTrackingMetaData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val shopId = intent.extras?.getString(ARG_SHOP_ID) ?: ""
        val shopImageUrl = intent.extras?.getString(ARG_SHOP_IMAGE_URL)
        adTrackingMetaData = intent.extras?.let {
            BundleCompat.getParcelable(
                it,
                ARG_AD_TRACKING_META_DATA_KEY,
                AdTrackingMetaData::class.java,
            )
        }
        shopActivityDelegate.onCreate(
            shopId,
            shopImageUrl,
            adTrackingMetaData,
            viewModel,
            bindings,
            supportFragmentManager,
            true,
            expandToolbar = false,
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
    override fun showQuantityPicker(
        product: Product,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.getShoppingCartItemQuantity(product = product, offerId = offerId),
            offerId = offerId,
            adTrackingMetaData = this@ShopActivity.adTrackingMetaData,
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
            adTrackingMetaData = adTrackingMetaData ?: this.adTrackingMetaData,
            from = AddToCartFrom.CLASSIC,
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
