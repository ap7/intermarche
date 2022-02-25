package com.intermarche.moninter.ui.recommendation

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.FragmentRecommendationProductListBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.recommendation.RecommendationScope
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.toJavaArrayList
import javax.inject.Inject

class RecommendationProductListFragment : BaseFragment() {
    companion object {
        private const val PRODUCT_ID_KEY = "product_id"
        private const val PRODUCTS_KEY = "products_key"
        private const val SCOPE_KEY = "scope"
        private const val IS_REPLACE_SCOPE = "isReplaceScope"
        private const val SCREEN_NAME_KEY = "screen_name_key"

        @JvmStatic
        fun newInstance(
            productId: String,
            scope: RecommendationScope,
            isReplaceScope: Boolean,
            screenName: String
        ) =
            RecommendationProductListFragment().apply {
                arguments = Bundle().apply {
                    putString(PRODUCT_ID_KEY, productId)
                    putSerializable(SCOPE_KEY, scope)
                    putSerializable(IS_REPLACE_SCOPE, isReplaceScope)
                    if (screenName.isNotBlank()) {
                        putString(SCREEN_NAME_KEY, screenName)
                    }
                }
            }

        fun newInstance(
            productList: List<Product>,
            scope: RecommendationScope,
            screenName: String
        ) =
            RecommendationProductListFragment().apply {
                arguments = Bundle().apply {
                    putParcelableArrayList(PRODUCTS_KEY, productList.toJavaArrayList())
                    putSerializable(SCOPE_KEY, scope)
                    putSerializable(IS_REPLACE_SCOPE, false)
                    if (screenName.isNotBlank()) {
                        putString(SCREEN_NAME_KEY, screenName)
                    }
                }
            }
    }

    lateinit var binding: FragmentRecommendationProductListBinding
    private var productId: String? = null
    private lateinit var scope: RecommendationScope
    private var productList: List<Product>? = null

    @Inject
    lateinit var viewModelFactoryBuilder: RecommendationListViewModelFactoryBuilder

    var isReplaceScope = false
    val viewModel: RecommendationListViewModel by viewModels {
        viewModelFactoryBuilder.build(isReplaceScope)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            arguments?.let {
                isReplaceScope = it.getBoolean(IS_REPLACE_SCOPE, false)

                it.getString(PRODUCT_ID_KEY)?.let { id ->
                    productId = id
                }
                it.getParcelableArrayList<Product>(PRODUCTS_KEY)?.let { list ->
                    productList = list
                }
                scope = it.getSerializable(SCOPE_KEY) as RecommendationScope
            }
        } catch (e: Exception) {
            activity?.finish()
        }
    }

    override fun setupScreenName(): String {
        return arguments?.getString(SCREEN_NAME_KEY) ?: kotlin.run {
            super.setupScreenName()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_recommendation_product_list,
            container,
            false
        )
        return binding.root
    }

    @Suppress("ComplexMethod", "LongMethod")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.model = viewModel
        productId?.let {
            viewModel.setRecommendationByProductId(it, scope)
        } ?: kotlin.run {
            productList?.let {
                viewModel.bindRecommendation(it, scope)
            } ?: kotlin.run {
                activity?.finish()
            }
        }
        viewModel.onAddToCart.observe(
            viewLifecycleOwner,
            Observer { addToCartParams ->
                addToShoppingCart(
                    addToCartParams.product,
                    tagManager = tagManager,
                    isInDetails = true,
                    productNutrition = addToCartParams.productNutrition,
                    action = { quantity ->
                        viewModel.updateItemQuantity(
                            addToCartParams.product,
                            quantity,
                            offerId = addToCartParams.offerId
                        )
                    },
                    isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                        listOf(addToCartParams.product)
                    ),
                    from = if (scope == RecommendationScope.CART)
                        TagManager.ADD_TO_CART_FROM.RECOMMENDATION_STEP_1 else
                        TagManager.ADD_TO_CART_FROM.RECOMMENDATION_UNAVAILABLE
                )
                tagManager.sendAddToCartFromProductDetails(addToCartParams.product)
            }
        )
        viewModel.onShowDetails.observe(
            viewLifecycleOwner,
            Observer { productLocal ->
                activity?.let { context ->
                    productLocal?.let {
                        goTo(ProductDetailsActivity.createIntent(context, productLocal, null))
                    }
                }
            }
        )
        viewModel.onOpenQuantityPicker.observe(
            viewLifecycleOwner,
            Observer { quantityUpdateParams ->
                activity?.let { context ->
                    quantityUpdateParams?.let { paramas ->
                        QuantityPickerDialog.show(
                            context,
                            paramas.product,
                            viewModel.shoppingCart.lotListProducts?.firstOrNull { paramas.product.idProduit == it.productId }?.quantity
                                ?: paramas.quantityIncrementCount,
                            isProductReplace = isReplaceScope,
                            offerId = paramas.offerId,
                            stoFormat = null
                        )
                    }
                }
            }
        )
        viewModel.onAddToShoppingListClick.observe(
            viewLifecycleOwner,
            Observer { params ->
                (activity as? BaseActivity)?.let { context ->
                    params?.let {
                        context.addToShoppingCartList(it.product)
                    }
                }
            }
        )
    }
}

enum class RecommendationScreenTag(val screenName: String) {
    STEP1("screen_recommendation_step_1"),
    CART("screen_recommendation_cart"),
    SHOP("screen_recommendation_shop"),
    SHOPPING_LIST("screen_recommendation_shopping_list"),
    RAYON("screen_recommendation_rayon"),
    SEARCH("screen_recommendation_search"),
    MEMO("screen_recommendation_memo"),
    SCAN("screen_recommendation_scan"),
    AUTOCOMPLET("screen_recommendation_search_autocomplet")
}
