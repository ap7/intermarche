package com.intermarche.moninter.ui.favourite.memo.search

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import com.intermarche.moninter.utils.injector
import java.util.Locale
import javax.inject.Inject

class MemoSearchFragment :
    BaseListProductFragment<MemoSearchListViewModelFactory>(R.layout.product_families_fragment) {

    companion object {
        const val MEMO_KEY = "memo_key"

        @JvmStatic
        fun newInstance(memoValue: String) =
            MemoSearchFragment().apply {
                arguments = Bundle().apply {
                    putString(MEMO_KEY, memoValue)
                }
            }
    }

    @Inject
    override lateinit var viewModelFactory: MemoSearchListViewModelFactory

    override val luckyCartPosition: Int
        get() = -1
    override val luckyCartRepeatAfter: Int
        get() = -1

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override val recommendationScreenTag: RecommendationScreenTag = RecommendationScreenTag.MEMO

    override fun getIdLuckyCart(): String {
        return ""
    }

    override suspend fun shouldAddLuckyCart(): Boolean {
        return false
    }

    override fun setCategory() {
        arguments?.getString(MEMO_KEY, "")?.let {
            viewModel.setSearchQuery(it)
        }
    }

    override fun sendAddToCart(product: Product) {
        // Nothing to do
    }
}

@Suppress("LongParameterList")
class MemoSearchListViewModelFactory(
    private val productSearchRepository: ProductSearchRepository,
    val shoppingCart: ShoppingCart,
    private val locale: Locale,
    private val resources: AndroidResources,
    private val exceptionReporter: ExceptionReporter,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val storesManager: UserStoresManager,
    private val luckyCartUseCase: LuckyCartUseCase,
    val localPreferences: LocalPreferences,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    val tagManager: TagManager,
    private val getShopUseCase: GetShopUseCase,
    private val consentManager: ConsentManager
) : ProductListViewModelFactory {
    override fun supply(): BaseViewModelProductList {
        return BaseViewModelProductList(
            productListRepository = productSearchRepository,
            shoppingCart = shoppingCart,
            locale = locale,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            initialFilterMode = Mode.Search,
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager
        )
    }
}
