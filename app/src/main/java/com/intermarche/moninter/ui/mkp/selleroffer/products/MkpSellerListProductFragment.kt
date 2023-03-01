package com.intermarche.moninter.ui.mkp.selleroffer.products

import android.os.Bundle
import androidx.fragment.app.activityViewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.network.mkp.seller.offer.MkpSellerOfferRepository
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.mkp.selleroffer.MkpSellerOfferViewModel
import com.intermarche.moninter.ui.mkp.selleroffer.MkpSellerOfferViewModelFactoryProvider
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import com.intermarche.moninter.utils.injector
import java.util.Locale
import javax.inject.Inject

class MkpSellerListProductFragment :
    BaseListProductFragment<MkpSellerListProductViewModelFactory>(
        R.layout.mkp_seller_product_list_fragment
    ) {

    companion object {
        private const val SELLER_EXTRA_KEY = "seller_key_extra"

        fun newInstance(seller: Seller) =
            MkpSellerListProductFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(SELLER_EXTRA_KEY, seller)
                }
            }
    }

    @Inject
    override lateinit var viewModelFactory: MkpSellerListProductViewModelFactory

    @Inject
    lateinit var viewModelFactoryProvider: MkpSellerOfferViewModelFactoryProvider
    private val activityViewModel by activityViewModels<MkpSellerOfferViewModel> {
        val seller: Seller? = arguments?.getParcelable(SELLER_EXTRA_KEY)
        viewModelFactoryProvider.create(seller?.id.orEmpty())
    }
    override val luckyCartPosition: Int
        get() = -1
    override val luckyCartRepeatAfter: Int
        get() = -1

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun getIdLuckyCart(): String {
        return ""
    }

    override suspend fun shouldAddLuckyCart(): Boolean {
        return false
    }

    override fun setCategory() {
        val seller: Seller? = arguments?.getParcelable(SELLER_EXTRA_KEY)
        seller?.let {
            viewModel.setCategory(shopId = it.id.orEmpty(), categoryId = "")
        }
    }

    override fun sendAddToCart(product: Product) {
        // Nothing to do
    }

    override fun onResume() {
        super.onResume()
        activityViewModel.filtersFabState.addSource(viewModel.filtersFabState) {
            activityViewModel.filtersFabState.value = it
        }
        viewModel.onFiltersFabExpanded(true)
    }

    override fun onPause() {
        super.onPause()
        activityViewModel.filtersFabState.removeSource(viewModel.filtersFabState)
    }

    override val recommendationScreenTag: RecommendationScreenTag?
        get() = null
}

@Suppress("LongParameterList")
class MkpSellerListProductViewModelFactory(
    private val sellerOfferRepository: MkpSellerOfferRepository,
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
            productListRepository = sellerOfferRepository,
            shoppingCart = shoppingCart,
            locale = locale,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            initialFilterMode = Mode.SearchMkp,
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager
        )
    }
}
