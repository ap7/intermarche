package com.intermarche.moninter.ui.recommendation

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.recommendation.RecommendationScope
import com.intermarche.moninter.domain.recommendation.RecommendationScope.CART
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.productList.ErrorStateProductListViewModel
import com.intermarche.moninter.ui.search.scanResult.BaseProductInteractionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class RecommendationListViewModelFactoryBuilder(
    private val recommendationUseCase: RecommendationUseCase,
    private val shoppingCart: ShoppingCart,
    private val androidResources: AndroidResources,
    private val userSession: UserSession,
    private val tagContext: TagContext
) {
    fun build(isReplaceScope: Boolean = false): Factory {
        return object : Factory {
            override fun <T : ViewModel?> create(modelClass: Class<T>): T {
                return RecommendationListViewModel(
                    recommendationUseCase,
                    shoppingCart,
                    androidResources,
                    userSession,
                    tagContext,
                    isReplaceScope
                ) as T
            }
        }
    }
}

class RecommendationListViewModel(
    private val recommendationUseCase: RecommendationUseCase,
    shoppingCart: ShoppingCart,
    private val androidResources: AndroidResources,
    userSession: UserSession,
    tagContext: TagContext,
    val isReplaceScope: Boolean = false
) : BaseProductInteractionViewModel(shoppingCart, userSession, tagContext) {
    var viewModels: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    lateinit var productsList: List<Product>
    val loading: ObservableBoolean = ObservableBoolean(false)
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val disposable = CompositeDisposable()
    lateinit var scope: RecommendationScope
    val errorStateViewModel: ObservableField<ErrorStateProductListViewModel?> = ObservableField()

    fun getLayoutManager(context: Context): LinearLayoutManager {
        return LinearLayoutManager(context, RecyclerView.VERTICAL, false)
    }

    init {
        disposable += shoppingCart.observeChanges(ALL)
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ items ->
                bindRecommendation(productsList, scope, items)
            }, {
                Timber.e(it.toString())
            })
    }

    fun getDecorations(context: Context): Collection<ItemDecoration> = listOf(
        DividerItemDecoration(context, RecyclerView.VERTICAL).apply {
            ContextCompat.getDrawable(context, R.drawable.recyclerview_horizontal_divider)?.let {
                setDrawable(it)
            }
        }
    )

    fun bindRecommendation(
        productsList: List<Product>,
        recommendationScope: RecommendationScope,
        cartItems: Collection<Item> = shoppingCart.getItems(ALL)
    ) {
        scope = recommendationScope
        if (scope == CART) recommendationUseCase.updateShouldShowCartRecommendation(false)
        this.productsList = productsList
        viewModels.clear()
        if (recommendationScope == CART) {
            viewModels.add(CartRecommendationHelpViewModel())
        }
        if (productsList.isNotEmpty()) {
            viewModels.addAll(
                productsList.map {
                    ProductItemViewModel(
                        it.toCellModel(
                            item = cartItems.firstOrNull { item -> item.product.idProduit == it.idProduit },
                            locale = countryLocale,
                            resources = androidResources
                        ),
                        expandedViews = mutableSetOf(),
                        resources = androidResources,
                        listener = this,
                        isUserConnected = userSession.isSignedIn(),
                        isProductReplace = isReplaceScope
                    )
                }
            )
        } else {
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    titleRes = R.string.unavailable_similar_product_list_empty,
                    imageRes = R.drawable.img_cart
                )
            )
        }
    }

    fun setRecommendationByProductId(productId: String, recommendationScope: RecommendationScope) {
        disposable += recommendationUseCase.getRecommendationByProduct(
            listOf(productId),
            recommendationScope,
            DidomiFeatureFlipping.contentPersonalizedEnabled
        )
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe { loading.set(true) }
            .subscribe({
                bindRecommendation(it, recommendationScope)
                errorStateViewModel.set(null)
                loading.set(false)
            }, {
                errorStateViewModel.set(
                    ErrorStateProductListViewModel(onErrorAction = {
                        setRecommendationByProductId(productId, recommendationScope)
                    }, errorMessage = it.toCommonErrorString(androidResources.resources))
                    )
                    Timber.e(it.toString())
                    loading.set(false)
                })
        }

        override fun onCleared() {
            super.onCleared()
            disposable.clear()
        }
    }

    data class CartRecommendationHelpViewModel(
        override val layout: Int = R.layout.cart_recommendation_help_layout,
        override val variable: Int = BR.model
    ) : AutobindedViewModel
    