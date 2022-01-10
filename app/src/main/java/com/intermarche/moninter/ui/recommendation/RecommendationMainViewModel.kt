package com.intermarche.moninter.ui.recommendation

import android.view.ViewGroup
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale

class RecommendationMainViewModelFactoryBuilder(
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val androidResources: AndroidResources
) {

    fun build(product: Product?, isReplaceScope: Boolean): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel?> create(modelClass: Class<T>): T {
                return RecommendationMainViewModel(
                    product,
                    shoppingCart,
                    userSession,
                    tagContext,
                    androidResources,
                    isReplaceScope
                ) as T
            }
        }
    }
}

open class RecommendationMainViewModel(
    product: Product?,
    override val shoppingCart: ShoppingCart,
    override val userSession: UserSession,
    override val tagContext: TagContext,
    private val androidResources: AndroidResources,
    val isReplaceScope: Boolean
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    private val _addToShoppingListLiveData: MutableLiveData<Unit> = MutableLiveData()
    val addToShoppingListLiveData: LiveData<Unit> = _addToShoppingListLiveData

    val productId = product?.itemId
    val toReplaceItemViewModel = product?.let {
        ProductItemViewModel(
            it.toCellModel(
                item = shoppingCart.get(it.getIdProduct()),
                locale = countryLocale,
                resources = androidResources
            ),
            expandedViews = mutableSetOf(),
            resources = androidResources,
            isUserConnected = userSession.isSignedIn(),
            showSimilarProducts = false,
            readOnly = isReplaceScope,
            listener = object : FavouriteProductsViewModel.ProductRegularListener {
                override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
                }

                override fun onShoppingCartQuantityClick(
                    model: CellProductModel,
                    stoFormat: StoFormat?
                ) {
                }

                override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
                    _addToShoppingListLiveData.postValue(Unit)
                }

                override fun onRecommendationClick(product: Product) {
                }

                override fun onShowDetails(
                    productItemViewModel: ProductItemViewModel,
                    productCellLayout: ViewGroup,
                    stoFormat: StoFormat?
                ) {
                }
            }
        )
    }
}
