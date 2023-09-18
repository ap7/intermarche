package com.intermarche.moninter.ui.store.shop.defaultList

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.rx2.asFlow

class ProductDefaultListViewModel(
    productList: StateFlow<List<Product>?>,
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val application: Application,
    backDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AndroidViewModel(application) {
    val productListData: SharedFlow<ProductListData> =
        productList.filterNotNull().combine(
            shoppingCart.observeItems(CartType.ALL).asFlow().shareIn(
                viewModelScope,
                SharingStarted.Lazily,
                0,
            ),
        ) { products: List<Product>, items: Collection<ShoppingCart.Item>? ->
            ProductListData(
                list = products.map { product ->
                    product.toCellModel(
                        shoppingCart[product.getIdProduct()],
                        locale = countryLocale,
                        AndroidResources(application),
                    )
                },
                isUserSignIn = userSession.isSignedIn(),
                isPresentAlcoholProduct = products.any { it.isPresentAlcoholProduct },
            )
        }.flowOn(
            backDispatcher,
        ).catch {
            ProductListData(emptyList(), userSession.isSignedIn())
        }.shareIn(viewModelScope, SharingStarted.Lazily, 0)
}

data class ProductListData(
    val list: List<CellProductModel>,
    val isUserSignIn: Boolean,
    val isPresentAlcoholProduct: Boolean = false,
)
