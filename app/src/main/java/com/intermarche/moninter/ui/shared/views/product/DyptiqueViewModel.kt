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
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.Dyptique
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.utils.Color
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.countryLocale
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

interface RetailFormatInteractionListener {
    fun onRedirectionClicked(shopId: String)
}

@Suppress("LongParameterList")
class DyptiqueViewModel(
    private val dyptique: Dyptique,
    shoppingCart: ShoppingCart,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    retailFormatInteractionListener: RetailFormatInteractionListener?,
    onlinePreferences: OnlinePreferences,
    override val layout: Int = R.layout.dyptique_layout,
    override val variable: Int = BR.model,
    fromCalled: TagManager.RetailMediaFromCalled
) : AutobindedViewModel,
    ItemListModels,
    RetailFormatViewModel(
        retailMediaAdFormat = dyptique,
        tagManager = tagManager,
        retailFormatInteractionListener = retailFormatInteractionListener,
        onlinePreferences = onlinePreferences,
        shoppingCart = shoppingCart,
        productListener = productListener,
        fromCalled = fromCalled
    ) {

    val borderColor: ObservableField<Color?> =
        ObservableField(dyptique.retailMediaAd.retailMediaPlacement.borderColor?.toColor())

    val productItemViewModel: ObservableField<ProductItemViewModel> = ObservableField()
    val redirectionVisiblty =
        dyptique.shouldShowShopRedirection &&
            dyptique.retailMediaAd.retailMediaPlacement.callToAction != null

    init {
        compositeDisposable += mapWithSoppingCartAndAccount()
            .map {
                ProductItemViewModel(
                    dyptique.product.toCellModel(
                        item = shoppingCart[dyptique.product.getIdProduct()],
                        locale = countryLocale,
                        resources = androidResources
                    ),
                    resources = androidResources,
                    isUserConnected = it.second,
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
                            productListener?.onShoppingCartQuantityClick(model, stoFormat = null)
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
                    }
                )
            }.subscribe({
                productItemViewModel.set(it)
            }, {
                Timber.e(it.toString())
            })
    }
}
