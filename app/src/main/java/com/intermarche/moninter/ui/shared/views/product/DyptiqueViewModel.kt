package com.intermarche.moninter.ui.shared.views.product

import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.View
import android.view.ViewGroup
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableField
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.Dyptique
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.utils.Color
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

@BindingAdapter("borderColor")
fun setBorderColorDyptique(view: View, borderColor: Color?) {
    borderColor?.let {
        val foreground = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setStroke(
                view.context?.convertDpToPixel(2)
                    ?: 2,
                borderColor
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            view.foreground = foreground
        }
    }
}

interface DyptiqueListener : FavouriteProductsViewModel.ProductRegularListener {
    fun onRedirectionClicked(shopId: String)
}

class DyptiqueViewModel(
    private val dyptique: Dyptique,
    shoppingCart: ShoppingCart,
    androidResources: AndroidResources,
    isUserConnected: Boolean,
    val tagManager: TagManager,
    var dyptiqueListener: DyptiqueListener?,
    override val layout: Int = R.layout.dyptique_layout,
    override val variable: Int = BR.model
) : ItemListModels(ProductListAdapter.ViewType.DYPTIQUE), AutobindedViewModel {

    private val compositeDisposable = CompositeDisposable()

    val borderColor: ObservableField<Color?> =
        ObservableField(dyptique.retailMediaAd.retailMediaPlacement.borderColor?.toColor())
    val bannerBackground = dyptique.retailMediaAd.bannerImageUrl
    val brandImageUrl = dyptique.retailMediaAd.brandImageUrl
    val productItemViewModel: ObservableField<ProductItemViewModel> = ObservableField()
    val redirectionVisiblty =
        dyptique.shouldShowShopRedirection && dyptique.retailMediaAd.retailMediaPlacement.callToAction != null

    val redirectionText = dyptique.retailMediaAd.retailMediaPlacement.callToAction?.text
    val redirectionTextColor =
        dyptique.retailMediaAd.retailMediaPlacement.callToAction?.textColor.toColor(android.graphics.Color.BLACK)
    val redirectionBackground =
        dyptique.retailMediaAd.retailMediaPlacement.callToAction?.backgroundColor.toColor(android.graphics.Color.WHITE)

    fun onRedirectionClicked() {
        dyptique.retailMediaAd.retailMediaPlacement.callToAction?.shopId?.let {
            tagManager.sendRetailMediaUrlTags(dyptique.retailMediaAd.clickTrackers)
            dyptiqueListener?.onRedirectionClicked(it)
        }
    }

    init {
        compositeDisposable += shoppingCart.observeItems(CartType.ALL)
            .observeOn(ItmSchedulers.mainThread())
            .map {
                ProductItemViewModel(
                    dyptique.product.toCellModel(
                        item = shoppingCart[dyptique.product.getIdProduct()],
                        locale = countryLocale,
                        resources = androidResources
                    ),
                    resources = androidResources,
                    isUserConnected = isUserConnected,
                    listener = object : FavouriteProductsViewModel.ProductRegularListener {
                        override fun onShoppingCartClick(
                            model: CellProductModel,
                            stoFormat: StoFormat?
                        ) {
                            dyptiqueListener?.onShoppingCartClick(model, stoFormat = null)
                        }

                        override fun onShoppingCartQuantityClick(
                            model: CellProductModel,
                            stoFormat: StoFormat?
                        ) {
                            dyptiqueListener?.onShoppingCartQuantityClick(model, stoFormat = null)
                        }

                        override fun onAddToFavouriteListClick(
                            product: Product,
                            stoFormat: StoFormat?
                        ) {
                            dyptiqueListener?.onAddToFavouriteListClick(
                                product = product,
                                stoFormat = null
                            )
                        }

                        override fun onRecommendationClick(product: Product) {
                        }

                        override fun onShowDetails(
                            productItemViewModel: ProductItemViewModel,
                            productCellLayout: ViewGroup,
                            stoFormat: StoFormat?
                        ) {
                            dyptiqueListener?.onShowDetails(
                                productItemViewModel,
                                productCellLayout,
                                stoFormat = null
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

    fun dispose() {
        dyptiqueListener = null
        compositeDisposable.clear()
    }
}
