package com.intermarche.moninter.ui.recommendation

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.recommendation.RecommendationScope
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder
import com.intermarche.moninter.ui.search.scanResult.BaseProductInteractionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale

class RecommendationListViewModelFactory(private val recommendationUseCase: RecommendationUseCase, private val shoppingCart: ShoppingCart, private val androidResources: AndroidResources, private val userSession: UserSession, private val tagContext: TagContext) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return RecommendationListViewModel(recommendationUseCase, shoppingCart, androidResources, userSession, tagContext) as T
    }

}

class RecommendationListViewModel(private val recommendationUseCase: RecommendationUseCase, shoppingCart: ShoppingCart, private val androidResources: AndroidResources, userSession: UserSession, tagContext: TagContext) : BaseProductInteractionViewModel(shoppingCart, userSession, tagContext) {
    var productModels: ObservableArrayList<ProductItemViewHolder> = ObservableArrayList()
    lateinit var productsList: List<Product>
    val loading: ObservableBoolean = ObservableBoolean(false)
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val  disposable = CompositeDisposable()
    init {
        disposable += shoppingCart.observeChanges(ALL)
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ items ->
                               val newModels = mutableListOf<ProductItemViewHolder>()
                               productsList.forEach {
                                   newModels.add(ProductItemViewHolder(it.toCellModel(item = items.firstOrNull { item -> item.product.idProduit == it.idProduit }, locale = Locale.getDefault(), resources = androidResources),
                                                                       expandedViews = mutableSetOf(),
                                                                       resources = androidResources,
                                                                       listener = this,
                                                                       isUserConnected = userSession.isSignedIn()))
                               }
                               productModels.clear()
                               productModels.addAll(newModels)
                           }, {
                               Timber.e(it.toString())
                           })

    }

    fun setRecommendation(productId: String, recommendationScope: RecommendationScope) {
        disposable += recommendationUseCase.getRecommendationByProduct(productId, recommendationScope)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .map {
                    productsList = it
                    it.map {
                        ProductItemViewHolder(it.toCellModel(item = shoppingCart.getItems(ALL).firstOrNull { item -> item.product.idProduit == it.idProduit }, locale = Locale.getDefault(), resources = androidResources),
                                              expandedViews = mutableSetOf(),
                                              resources = androidResources,
                                              listener = this,
                                              isUserConnected = userSession.isSignedIn())
                    }
                }
                .doOnSubscribe { loading.set(true) }
                .subscribe({
                               productModels.addAll(it)
                               loading.set(false)
                           }, {
                               Timber.e(it.toString())
                               loading.set(false)
                           })
    }

    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }
}