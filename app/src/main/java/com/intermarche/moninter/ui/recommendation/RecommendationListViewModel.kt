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
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.recommendation.RecommendationScope
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Purposes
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

@Suppress("LongParameterList")
class RecommendationListViewModelFactoryBuilder(
    private val recommendationUseCase: RecommendationUseCase,
    private val shoppingCart: ShoppingCart,
    private val androidResources: AndroidResources,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val consentManager: ConsentManager,
) {
    fun build(isReplaceScope: Boolean = false): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RecommendationListViewModel(
                    recommendationUseCase,
                    shoppingCart,
                    androidResources,
                    userSession,
                    tagContext,
                    quantityUpdateUseCase,
                    isReplaceScope,
                    consentManager,
                ) as T
            }
        }
    }
}

@Suppress("LongParameterList")
class RecommendationListViewModel(
    private val recommendationUseCase: RecommendationUseCase,
    shoppingCart: ShoppingCart,
    private val androidResources: AndroidResources,
    private val userSession: UserSession,
    tagContext: TagContext,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    val isReplaceScope: Boolean = false,
    val consentManager: ConsentManager,
) : BaseProductInteractionViewModel(shoppingCart, quantityUpdateUseCase, tagContext) {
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
        },
    )

    private fun bindRecommendation(
        productsList: List<Product>,
        recommendationScope: RecommendationScope,
        cartItems: Collection<Item> = shoppingCart.getItems(ALL),
    ) {
        scope = recommendationScope
        this.productsList = productsList
        viewModels.clear()
        if (productsList.isNotEmpty()) {
            viewModels.addAll(
                productsList.map {
                    ProductItemViewModel(
                        it.toCellModel(
                            item = cartItems.firstOrNull { item -> item.product.idProduit == it.idProduit },
                            locale = countryLocale,
                            resources = androidResources,
                        ),
                        resources = androidResources,
                        listener = this,
                        isUserConnected = userSession.isSignedIn(),
                        isProductReplace = isReplaceScope,
                    )
                },
            )
        } else {
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    titleRes = R.string.unavailable_similar_product_list_empty,
                    imageRes = R.drawable.img_cart,
                ),
            )
        }
    }

    fun setRecommendationByProductId(productId: String, recommendationScope: RecommendationScope) {
        disposable += recommendationUseCase.getRecommendationByProduct(
            listOf(productId),
            recommendationScope,
            consent = consentManager.checkPurposes(Purposes.CONTENT_PERSONALIZED),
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
                    }, errorMessage = it.toCommonErrorString(androidResources.resources)),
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
