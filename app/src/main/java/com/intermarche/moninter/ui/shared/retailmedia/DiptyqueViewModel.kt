package com.intermarche.moninter.ui.shared.retailmedia

import android.view.ViewGroup
import androidx.databinding.ObservableField
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.DiptyqueV1
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ItemListModels
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.Color
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

interface DiptyqueViewModel : ItemListModels

@Suppress("LongParameterList")
class DiptyqueV1ViewModel(
    private val diptyque: DiptyqueV1,
    shoppingCart: ShoppingCart,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    retailFormatInteractionListener: RetailFormatInteractionListener?,
    onlinePreferences: OnlinePreferences,
    override val layout: Int = R.layout.diptyque_layout,
    override val variable: Int = BR.model,
    fromCalled: TagManager.RetailMediaFromCalled
) : AutobindedViewModel,
    DiptyqueViewModel,
    RetailFormatViewModel(
        retailMediaAdFormat = diptyque,
        tagManager = tagManager,
        retailFormatInteractionListener = retailFormatInteractionListener,
        onlinePreferences = onlinePreferences,
        shoppingCart = shoppingCart,
        productListener = productListener,
        fromCalled = fromCalled
    ) {

    val borderColor: ObservableField<Color?> =
        ObservableField(diptyque.retailMediaAd.borderColor?.toColor())

    val productItemViewModel: ObservableField<ProductItemViewModel> = ObservableField()
    val redirectionVisiblty =
        diptyque.shouldShowShopRedirection &&
            diptyque.retailMediaAd.callToAction != null

    init {
        compositeDisposable += mapWithSoppingCartAndAccount()
            .map {
                ProductItemViewModel(
                    diptyque.product.toCellModel(
                        item = shoppingCart[diptyque.product.getIdProduct()],
                        locale = countryLocale,
                        resources = androidResources
                    ),
                    resources = androidResources,
                    isUserConnected = it.second,
                    listener = object : FavouriteProductsViewModel.ProductRegularListener {
                        override fun onShoppingCartClick(
                            model: CellProductModel,
                            auctionId: String?
                        ) {
                            productListener?.onShoppingCartClick(
                                model,
                                diptyque.retailMediaAd.auctionId
                            )
                        }

                        override fun onShoppingCartQuantityClick(
                            model: CellProductModel,
                            auctionId: String?
                        ) {
                            productListener?.onShoppingCartQuantityClick(
                                model,
                                diptyque.retailMediaAd.auctionId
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
                            // NOTHING TO DO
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
                    }
                )
            }.subscribe({
                productItemViewModel.set(it)
            }, {
                Timber.e(it.toString())
            })
    }
}
