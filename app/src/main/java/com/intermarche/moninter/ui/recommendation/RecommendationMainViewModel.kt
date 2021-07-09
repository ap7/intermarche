package com.intermarche.moninter.ui.recommendation

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import java.util.*

class RecommendationMainViewModelFactoryBuilder(
        private val shoppingCart: ShoppingCart,
        private val userSession: UserSession,
        private val tagContext: TagContext,
        private val androidResources: AndroidResources) {

    fun build(product: Product?): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel?> create(modelClass: Class<T>): T {
                return RecommendationMainViewModel(product, shoppingCart, userSession, tagContext, androidResources) as T
            }
        }
    }
}



class RecommendationMainViewModel(
        private val product: Product?,
        override val shoppingCart: ShoppingCart,
        override val userSession: UserSession,
        override val tagContext: TagContext,
        private val androidResources: AndroidResources) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {
    val productId = product?.idProduit
    val toReplaceItemViewModel = product?.let {
        ProductItemViewModel(
                it.toCellModel(item = null, locale = Locale.getDefault(), resources = androidResources),
                expandedViews = mutableSetOf(),
                resources = androidResources,
                listener = null,
                isUserConnected = userSession.isSignedIn(),
                readOnly = true)
    }
}
