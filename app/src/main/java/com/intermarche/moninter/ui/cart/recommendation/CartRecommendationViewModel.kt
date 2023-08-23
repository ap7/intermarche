package com.intermarche.moninter.ui.cart.recommendation

import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.ui.cart.ShoppingCartUiState
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.product.productcell.ProductCellViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartRecommendationViewModel(
    private val recommendationUseCase: RecommendationUseCase,
    shoppingCartsUseCase: ShoppingCartsUseCase,
    private val recommendedProducts: List<Product>,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _state = MutableStateFlow(
        CartRecommendationsUiState(
            products = emptyList(),
            footerUiState = CheckoutFooterUiState(actionLabelRes = R.string.cart_recommendation_cta),
        ),
    )
    val state: StateFlow<CartRecommendationsUiState> = _state

    sealed class SingleEvent {
        object Dismiss : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private var parentViewModel: ShoppingCartViewModel? = null

    var isDirty: Boolean = false

    private fun setDirty() {
        isDirty = true
    }

    init {
        recommendationUseCase.updateShouldShowCartRecommendation(true)

        shoppingCartsUseCase.doOnNextCartsChange(viewModelScope, ::setDirty)

        viewModelScope.launch(Dispatchers.IO) {
            recommendationUseCase.mapProductsToUpToDateItems(recommendedProducts).collect { items ->
                _state.update {
                    it.copy(
                        products = items.map { item ->
                            ProductCellViewModel(
                                product = item.product,
                                quantity = item.quantityIncrementCount,
                                isConnected = true,
                                cartRendering = CellProductCartRendering.SHELF,
                            )
                        },
                    )
                }
            }
        }
    }

    fun mapShoppingCartFooter(shoppingCartState: StateFlow<ShoppingCartUiState>) =
        viewModelScope.launch(Dispatchers.IO) {
            shoppingCartState.collect { shoppingCartUiState ->
                _state.update {
                    it.copy(
                        footerUiState = shoppingCartUiState.footerUiState
                            .copy(actionLabelRes = R.string.cart_recommendation_cta),
                    )
                }
            }
        }

    fun onClickValidate() = viewModelScope.launch(backgroundDispatcher) {
        parentViewModel?.validate(forceSync = isDirty)
    }

    fun onClickBack() = viewModelScope.launch {
        _singleEvent.emit(SingleEvent.Dismiss)
    }
}

class CartRecommendationViewModelFactory(
    private val recommendationUseCase: RecommendationUseCase,
    private val shoppingCartsUseCase: ShoppingCartsUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, creationExtras: CreationExtras): T {
        return CartRecommendationViewModel(
            recommendationUseCase = recommendationUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
            recommendedProducts = creationExtras[DEFAULT_ARGS_KEY]
                ?.getParcelableArrayList(CartRecommendationFragment.PRODUCTS_KEY) ?: emptyList(),
        ) as T
    }
}
