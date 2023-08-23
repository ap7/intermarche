package com.intermarche.moninter.ui.recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.recommendation.RecommendationMainViewModel.SingleEvent.AddToShoppingList
import com.intermarche.moninter.ui.recommendation.RecommendationMainViewModel.SingleEvent.ShowDetailsProduct
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class RecommendationMainViewModelFactoryBuilder(
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val androidResources: AndroidResources,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
) {

    fun build(product: Product?, isReplaceScope: Boolean): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RecommendationMainViewModel(
                    product,
                    shoppingCart,
                    userSession,
                    tagContext,
                    androidResources,
                    isReplaceScope,
                    quantityUpdateUseCase,
                ) as T
            }
        }
    }
}

@Suppress("LongParameterList")
class RecommendationMainViewModel(
    product: Product?,
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    override val tagContext: TagContext,
    private val androidResources: AndroidResources,
    val isReplaceScope: Boolean,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext) {

    sealed class SingleEvent {
        data class FinishReplaceProduct(val product: Product) : SingleEvent()
        data class AddToShoppingList(val product: Product) : SingleEvent()
        data class ShowDetailsProduct(val product: Product) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    val productId = product?.itemId
    val isProductCellRedesignEnabled = CellProductRenderChooser.isProductCellRedesignEnabled
    val toReplaceItemViewModel = product?.let {
        ProductItemViewModel(
            it.toCellModel(
                item = shoppingCart.get(it.getIdProduct()),
                locale = countryLocale,
                resources = androidResources,
            ),
            resources = androidResources,
            listener = object : FavouriteProductsViewModel.ProductRegularListener {
                override fun onShoppingCartClick(model: CellProductModel, auctionId: String?) {
                }

                override fun onShoppingCartQuantityClick(
                    model: CellProductModel,
                    auctionId: String?,
                ) {
                }

                override fun onAddToFavouriteListClick(product: Product) {
                    viewModelScope.launch {
                        _singleEvent.emit(AddToShoppingList(product))
                    }
                }

                override fun onRecommendationClick(product: Product) {
                }

                override fun onShowDetails(
                    productItemViewModel: ProductItemViewModel,
                ) {
                    viewModelScope.launch {
                        _singleEvent.emit(
                            ShowDetailsProduct(productItemViewModel.cellModel.product),
                        )
                    }
                }
            },
            readOnly = false,
            isUserConnected = userSession.isSignedIn(),
            showSimilarProducts = false,
        )
    }

    fun replaceItmProduct(
        newProduct: Product,
        oldProduct: Product,
        newQuantity: Int,
    ) = viewModelScope.launch(backgroundDispatcher) {
        quantityUpdateUseCase.addToCartNoSync(newProduct, newQuantity)
        quantityUpdateUseCase.removeItemFromCart(oldProduct.itemId)

        _singleEvent.emit(SingleEvent.FinishReplaceProduct(newProduct))
    }
}
