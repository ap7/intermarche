package com.intermarche.moninter.ui.shared.retailmedia

import android.view.ViewGroup
import androidx.databinding.ObservableArrayList
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.SliderRetailMediaAdFormat
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

@Suppress("LongParameterList")
abstract class SliderProductsRetailMedia(
    open val format: SliderRetailMediaAdFormat,
    shoppingCart: ShoppingCart,
    retailFormatInteractionListener: RetailFormatInteractionListener?,
    fromCalled: TagManager.RetailMediaFromCalled,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    onlinePreferences: OnlinePreferences,
    tagManager: TagManager,
    androidResources: AndroidResources
) : RetailFormatViewModel(
    format,
    shoppingCart,
    fromCalled = fromCalled,
    productListener = productListener,
    onlinePreferences = onlinePreferences,
    retailFormatInteractionListener = retailFormatInteractionListener,
    tagManager = tagManager
) {
    var productViewModels: ObservableArrayList<ProductItemViewModel> = ObservableArrayList()

    init {
        compositeDisposable += mapWithSoppingCartAndAccount()
            .observeOn(ItmSchedulers.mainThread())
            .map { pair ->
                format.products.map {
                    ProductItemViewModel(
                        isInQuadriptique = true,
                        cellModel = it.toCellModel(
                            item = shoppingCart[it.getIdProduct()],
                            locale = countryLocale,
                            resources = androidResources
                        ),
                        resources = androidResources,
                        listener = object : FavouriteProductsViewModel.ProductRegularListener {
                            override fun onShoppingCartClick(
                                model: CellProductModel,
                                auctionId: String?
                            ) {
                                productListener?.onShoppingCartClick(
                                    model,
                                    format.retailMediaAd.auctionId
                                )
                            }

                            override fun onShoppingCartQuantityClick(
                                model: CellProductModel,
                                auctionId: String?
                            ) {
                                productListener?.onShoppingCartQuantityClick(
                                    model,
                                    format.retailMediaAd.auctionId
                                )
                            }

                            override fun onAddToFavouriteListClick(
                                product: Product
                            ) {
                                productListener?.onAddToFavouriteListClick(
                                    product = product
                                )
                            }

                            override fun onRecommendationClick(product: Product) {
                                // nothing to do
                            }

                            override fun onShowDetails(
                                productItemViewModel: ProductItemViewModel,
                                productCellLayout: ViewGroup
                            ) {
                                productListener?.onShowDetails(
                                    productItemViewModel,
                                    productCellLayout
                                )
                            }
                        },
                        isUserConnected = pair.second,
                        layout = R.layout.quadriptique_list_item,
                        invisibleFrancoScore = format.products.any { product ->
                            product.francoScore != null
                        }
                    )
                }
            }
            .subscribe({
                productViewModels.clear()
                productViewModels.addAll(it)
                onFormatShowed()
            }, {
                Timber.e(it)
            })
    }

    private fun onFormatShowed() {
        tagManager.sendRetailMediaImpression(
            retailMediaAd = retailMediaAdFormat.retailMediaAd,
            from = fromCalled
        )
    }
}
