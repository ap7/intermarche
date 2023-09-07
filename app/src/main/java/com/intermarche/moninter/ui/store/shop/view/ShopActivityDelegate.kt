package com.intermarche.moninter.ui.store.shop.view

import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.databinding.ProductShopActivityBinding
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.ui.store.shop.ShopViewModel

class ShopActivityDelegate {
    fun onCreate(
        shopId: String,
        shopImageUrl: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        viewModel: ShopViewModel,
        bindings: ProductShopActivityBinding,
        supportFragmentManager: FragmentManager,
        showBackAsUp: Boolean,
        expandToolbar: Boolean,
    ) {
        bindings.model = viewModel
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.shop_frame_layout,
                ShopFragment.newInstance(
                    shopId = shopId,
                    shopImage = shopImageUrl,
                    adTrackingMetaData = adTrackingMetaData,
                    showBackAsUp = showBackAsUp,
                    expandToolbar = expandToolbar,
                ),
            )
            .commit()
    }

    fun onDestroy(tagContext: TagContext) {
        tagContext.clearShopContext()
    }
}
