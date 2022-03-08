package com.intermarche.moninter.ui.home

import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableArrayList
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.criteo.storetailsdk.view.models.StoFormat
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.RetailFormatInteractionListener
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModelAdapter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.dpToPx
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

@Suppress("LongParameterList")
class QuadriptiqueViewModel(
    val quadriptique: Quadriptique,
    shoppingCart: ShoppingCart,
    retailFormatInteractionListener: QuadriptiqueListener?,
    onlinePreferences: OnlinePreferences,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    override val layout: Int = R.layout.quadriptique_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel, RetailFormatViewModel(
    retailMediaAdFormat = quadriptique,
    retailFormatInteractionListener = retailFormatInteractionListener,
    onlinePreferences = onlinePreferences,
    shoppingCart = shoppingCart,
    productListener = productListener,
    tagManager = tagManager,
    fromCalled = TagManager.RetailMediaFromCalled.HOME
) {

    var productViewModels: ObservableArrayList<ProductItemViewModel> = ObservableArrayList()

    val title = quadriptique.retailMediaAd.title
    val redirectionVisibility = quadriptique.shouldShowShopRedirection

    init {
        compositeDisposable += mapWithSoppingCartAndAccount()
            .observeOn(ItmSchedulers.mainThread())
            .map { pair ->
                quadriptique.products.map {
                    ProductItemViewModel(
                        isInQuadriptique = true,
                        cellModel = it.toCellModel(
                            item = shoppingCart[it.getIdProduct()],
                            locale = countryLocale,
                            resources = androidResources,
                        ),
                        resources = androidResources,
                        listener = object : FavouriteProductsViewModel.ProductRegularListener {
                            override fun onShoppingCartClick(
                                model: CellProductModel,
                                stoFormat: StoFormat?
                            ) {
                                productListener?.onShoppingCartClick(model, stoFormat = null)
                            }

                            override fun onShoppingCartQuantityClick(
                                model: CellProductModel,
                                stoFormat: StoFormat?
                            ) {
                                productListener?.onShoppingCartQuantityClick(
                                    model,
                                    stoFormat = null
                                )
                            }

                            override fun onAddToFavouriteListClick(
                                product: Product,
                                stoFormat: StoFormat?
                            ) {
                                productListener?.onAddToFavouriteListClick(
                                    product = product,
                                    stoFormat = null
                                )
                            }

                            override fun onRecommendationClick(product: Product) {
                                // nothing to do
                            }

                            override fun onShowDetails(
                                productItemViewModel: ProductItemViewModel,
                                productCellLayout: ViewGroup,
                                stoFormat: StoFormat?
                            ) {
                                productListener?.onShowDetails(
                                    productItemViewModel,
                                    productCellLayout,
                                    stoFormat = null
                                )
                            }
                        },
                        isUserConnected = pair.second,
                        layout = R.layout.quadriptique_list_item,
                        invisibleFrancoScore = quadriptique.products.any { product ->
                            product.francoScore != null
                        }
                    )
                }
            }
            .subscribe({
                productViewModels.clear()
                productViewModels.addAll(it)
                retailFormatInteractionListener?.onQuadriptiqueShowed(retailMediaAdFormat.retailMediaAd)
            }, {
                Timber.e(it)
            })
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

@BindingAdapter("indicator")
fun bindIndicator(viewPager: ViewPager2, tabLayout: TabLayout) {
    TabLayoutMediator(tabLayout, viewPager) { _, _ ->
    }.attach()
}
