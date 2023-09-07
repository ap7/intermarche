package com.intermarche.moninter.ui.shared.viewmodel

import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.gondola.ProductEndCapComposeBloc
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ItemListModels
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber

class EndCapViewModel(
    val shoppingCart: ShoppingCart,
    val onlinePreferences: OnlinePreferences,
    val androidResources: AndroidResources,
    val tagManager: TagManager,
    val product: Product,
    val productListener: FavouriteProductsViewModel.ProductRegularListener?,
    val showAllEndCapProducts: () -> Unit = {},
    override val layout: Int = R.layout.endcap_bloc_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel, ItemListModels {

    val compositeDisposable = CompositeDisposable()
    private val _stateFlow: MutableStateFlow<ProductItemViewModel?> = MutableStateFlow(null)
    val stateFlow: StateFlow<ProductItemViewModel?> = _stateFlow

    private val productListenerWrapper =
        object : FavouriteProductsViewModel.ProductRegularListener {
            override fun onShoppingCartClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                productListener?.onShoppingCartClick(model, null)
                tagManager.tagAddToCart(
                    product = model.product,
                    newQuantity = 1,
                    oldQuantity = 0,
                    from = AddToCartFrom.END_CAP,
                )
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                productListener?.onShoppingCartQuantityClick(
                    model = model,
                    adTrackingMetaData = adTrackingMetaData,
                )
            }

            override fun onAddToShoppingListClick(
                product: Product,
            ) {
                productListener?.onAddToShoppingListClick(
                    product = product,
                )
            }

            override fun onRecommendationClick(product: Product) {
                // NOTHING TO DO
            }

            override fun onShowDetails(
                product: Product,
            ) {
                onOpenDetailClicked()
            }
        }

    init {
        compositeDisposable += Observable.combineLatest(
            shoppingCart.observeItems(CartType.ALL).distinctUntilChanged(),
            onlinePreferences.observeAccount().map { it.isPresent }.distinctUntilChanged(),
        ) { items, account ->
            Pair(items, account)
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .map {
                ProductItemViewModel(
                    product.toCellModel(
                        item = shoppingCart[product.getIdProduct()],
                        locale = countryLocale,
                        resources = androidResources,
                    ),
                    resources = androidResources,
                    listener = productListenerWrapper,
                    isUserConnected = it.second,
                )
            }.observeOn(ItmSchedulers.mainThread())
            .subscribe(
                { viewModel ->
                    _stateFlow.update { viewModel }
                },
                {
                    Timber.e(it.toString())
                },
            )
    }

    fun onOpenDetailClicked() {
        showAllEndCapProducts.invoke()
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    override fun equals(other: Any?): Boolean {
        return other is EndCapViewModel &&
            other.product == this.product
    }

    override fun hashCode(): Int {
        var result = shoppingCart.hashCode()
        result = 31 * result + onlinePreferences.hashCode()
        result = 31 * result + androidResources.hashCode()
        result = 31 * result + tagManager.hashCode()
        result = 31 * result + product.hashCode()
        result = 31 * result + (productListener?.hashCode() ?: 0)
        result = 31 * result + layout
        result = 31 * result + variable
        result = 31 * result + compositeDisposable.hashCode()
        result = 31 * result + _stateFlow.hashCode()
        result = 31 * result + stateFlow.hashCode()
        return result
    }
}

@BindingAdapter("bindEndCap", requireAll = false)
fun bindEndCap(
    view: View?,
    viewModel: EndCapViewModel?,
) {
    if (view is ComposeView && viewModel != null) {
        view.setContent {
            MonInterTheme {
                val productUiState = viewModel.stateFlow.collectAsStateWithLifecycle()
                productUiState.value?.let { productModel ->
                    ProductEndCapComposeBloc(
                        productModel = productModel,
                        onClick = viewModel::onOpenDetailClicked,
                    )
                }
            }
        }
    }
}
