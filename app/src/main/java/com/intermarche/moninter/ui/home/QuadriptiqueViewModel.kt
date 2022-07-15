package com.intermarche.moninter.ui.home

import android.graphics.Rect
import android.view.View
import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatInteractionListener
import com.intermarche.moninter.ui.shared.retailmedia.SliderProductsRetailMedia
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModelAdapter
import com.intermarche.moninter.utils.dpToPx

@Suppress("LongParameterList")
class QuadriptiqueViewModel(
    val quadriptique: Quadriptique,
    shoppingCart: ShoppingCart,
    private val quadriptiqueListener: QuadriptiqueListener?,
    onlinePreferences: OnlinePreferences,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    override val layout: Int = R.layout.quadriptique_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel, SliderProductsRetailMedia(
    format = quadriptique,
    retailFormatInteractionListener = quadriptiqueListener,
    onlinePreferences = onlinePreferences,
    shoppingCart = shoppingCart,
    productListener = productListener,
    tagManager = tagManager,
    fromCalled = TagManager.RetailMediaFromCalled.HOME,
    androidResources = androidResources
) {

    val title = quadriptique.retailMediaAd.title
    val redirectionVisibility = quadriptique.shouldShowShopRedirection
    override fun onFormatShowed() {
        quadriptiqueListener?.onQuadriptiqueShowed(retailMediaAdFormat.retailMediaAd)
    }
}

interface QuadriptiqueListener : RetailFormatInteractionListener {
    fun onQuadriptiqueShowed(retailMediaAd: RetailMediaAd)
}

@BindingAdapter("bindProductsQuadriptique", requireAll = false)
@Suppress("MagicNumber")
fun bindProductsQuadriptique(
    viewPager: ViewPager2,
    productItemViewModels: List<ProductItemViewModel>,
) {
    if (viewPager.adapter == null) {

        viewPager.offscreenPageLimit = 1
        val offsetPx = viewPager.context.dpToPx(8F).toInt()
        val recyclerView = viewPager.getChildAt(0) as RecyclerView
        recyclerView.apply {
            this.setPadding(offsetPx, 0, offsetPx, 0)
            clipToPadding = false
            val itemDecoration = object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    outRect.right = viewPager.context.dpToPx(4.0F).toInt()
                    outRect.left = viewPager.context.dpToPx(4.0F).toInt()
                }
            }
            this.addItemDecoration(itemDecoration)
        }
        viewPager.adapter = AutobindedViewModelAdapter(viewPager.context)
    }
    val adapter = viewPager.adapter as? AutobindedViewModelAdapter
    adapter?.replaceData(productItemViewModels, false)
}
