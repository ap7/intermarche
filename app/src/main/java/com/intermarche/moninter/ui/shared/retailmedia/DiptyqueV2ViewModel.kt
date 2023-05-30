package com.intermarche.moninter.ui.shared.retailmedia

import androidx.viewpager2.widget.ViewPager2
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager.Direction
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager.Direction.LEFT
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager.Direction.RIGHT
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.retailmedia.DiptyqueV2
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class DiptyqueV2ViewModel(
    val diptyqueV2: DiptyqueV2,
    shoppingCart: ShoppingCart,
    onlinePreferences: OnlinePreferences,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    override val layout: Int = R.layout.diptyque_v2_layout,
    override val variable: Int = BR.model
) : AutobindedViewModel, DiptyqueViewModel,
    SliderProductsRetailMedia(
        format = diptyqueV2,
        retailFormatInteractionListener = null,
        onlinePreferences = onlinePreferences,
        shoppingCart = shoppingCart,
        productListener = productListener,
        tagManager = tagManager,
        fromCalled = TagManager.RetailMediaFromCalled.HOME,
        androidResources = androidResources
    ) {

    val pageChangeListener = object : ViewPager2.OnPageChangeCallback() {
        private var currentPagePosition = 0
        override fun onPageScrolled(
            position: Int,
            positionOffset: Float,
            positionOffsetPixels: Int
        ) {
            // Nothing to DO
        }

        override fun onPageSelected(position: Int) {
            tagManager.sendRetailMediaClick(
                retailMediaAd = diptyqueV2.retailMediaAd,
                from = fromCalled,
                enableRetailMediaTags = false
            )

            diptyqueV2.retailMediaAd.auctionId.takeUnless { it.isNullOrBlank() }?.let { auctionId ->
                val scrollDirection: Direction? = when {
                    currentPagePosition == position -> null
                    currentPagePosition < position -> RIGHT
                    else -> LEFT
                }
                scrollDirection?.let {
                    tagManager.sendRetailMediaInteraction(
                        auctionId = auctionId,
                        direction = scrollDirection
                    )
                }
            }
            currentPagePosition = position
        }

        override fun onPageScrollStateChanged(state: Int) {
            // Nothing to DO
        }
    }

    override fun equals(other: Any?): Boolean {
        return this === other || (other is DiptyqueV2ViewModel && diptyqueV2 == other.diptyqueV2)
    }

    override fun hashCode(): Int {
        return diptyqueV2.hashCode()
    }
}
