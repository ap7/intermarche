package com.intermarche.moninter.ui.store.shop.defaultList

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelFactory
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ShopProductDefaultListFragment : BaseFragment() {
    @Inject
    lateinit var shopViewModelFactory: ShopViewModelFactory

    @Inject
    lateinit var userSession: UserSession

    @Inject
    lateinit var shoppingCart: ShoppingCart
    private val activityViewModel by activityViewModels<ShopViewModel> { shopViewModelFactory }
    private val shopDefaultListViewModel by viewModels<ProductDefaultListViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProductDefaultListViewModel(
                    activityViewModel.defaultList,
                    application = requireActivity().application,
                    userSession = userSession,
                    shoppingCart = shoppingCart,
                ) as T
            }
        }
    }
    private var delegate: BaseListProductFragment.Delegate? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        delegate = activity as BaseListProductFragment.Delegate
    }

    override fun onDetach() {
        super.onDetach()
        delegate = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.generic_compose_view, container, false)
    }

    private val cellListener: (CellProductActions, CellProductModel) -> Unit =
        { action, productCell ->
            when (action) {
                CellProductActions.PRODUCT -> {
                    goTo(
                        ProductDetailsActivity.createIntent(
                            context = requireActivity(),
                            product = productCell.product,
                            null,
                        ),
                    )
                }

                CellProductActions.SHOPPING_LIST -> {
                    (activity as? BaseActivity)?.addToShoppingCartList(
                        product = productCell.product,
                    )
                }

                CellProductActions.ADD_CART -> {
                    requireActivity().addToShoppingCart(
                        productCell.product,
                        tagManager = tagManager,
                        action = { quantity ->
                            activityViewModel.updateItemQuantity(
                                productCell.product,
                                quantity,
                            )
                        },
                    )
                }

                CellProductActions.ADD_CART_QUANTITY -> {
                    delegate?.showQuantityPicker(
                        productCell.product,
                        productCell.offerId,
                        null,
                    )
                }

                CellProductActions.ALTERNATIVES -> {
                    goTo(
                        RecommendationActivity.createIntent(
                            requireActivity(),
                            productCell.product,
                            screenName = RecommendationScreenTag.SHOP,
                        ),
                    )
                }

                CellProductActions.DELETE -> {
                    // Nothing to do
                }

                CellProductActions.COMMENT -> {
                    // Nothing to do
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                val listProductCell =
                    shopDefaultListViewModel.productListData.collectAsStateWithLifecycle(
                        initialValue = null,
                    )
                val lazyListState = rememberLazyListState()
                listProductCell.value?.let { productListData ->
                    DefaultProductListScreen(
                        list = productListData.list,
                        shoppingListAllowed = listProductCell.value?.isUserSignIn ?: false,
                        isAlcoholPresent = productListData.isPresentAlcoholProduct,
                        listener = cellListener,
                        listState = lazyListState,
                    )
                }

                LaunchedEffect(lazyListState) {
                    snapshotFlow { lazyListState.firstVisibleItemIndex }
                        .map {
                            it == 0
                        }
                        .distinctUntilChanged()
                        .collectLatest {
                            activityViewModel.updateExpandToolbar(it)
                        }
                }
            }
        }
    }
}
