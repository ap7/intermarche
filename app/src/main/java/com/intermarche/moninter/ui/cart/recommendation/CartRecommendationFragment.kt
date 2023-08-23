package com.intermarche.moninter.ui.cart.recommendation

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.Toolbar
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartViewModelFactory
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.toJavaArrayList
import kotlinx.coroutines.launch
import javax.inject.Inject

class CartRecommendationFragment : BaseFragment() {

    companion object {
        const val PRODUCTS_KEY = "products_key"

        fun newInstance(productList: List<Product>) =
            CartRecommendationFragment().apply {
                arguments = Bundle().apply {
                    putParcelableArrayList(PRODUCTS_KEY, productList.toJavaArrayList())
                }
            }
    }

    @Inject
    lateinit var cartRecommendationViewModelFactory: CartRecommendationViewModelFactory

    private val viewModel: CartRecommendationViewModel by viewModels {
        cartRecommendationViewModelFactory
    }

    @Inject
    lateinit var activityViewModelFactory: ShoppingCartViewModelFactory
    private val activityViewModel: ShoppingCartViewModel by activityViewModels {
        activityViewModelFactory
    }

    override suspend fun setupScreenName(): String {
        return RecommendationScreenTag.STEP1.screenName
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(R.layout.generic_activity_nocart_compose, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.mapShoppingCartFooter(activityViewModel.state)

        (activity as? ShoppingCartActivity)?.let { shoppingCartActivity ->
            with(view.findViewById<Toolbar>(R.id.toolbar)) {
                title = shoppingCartActivity.getString(R.string.cart_recommendation_title)
                setNavigationOnClickListener { viewModel.onClickBack() }
            }

            view.findViewById<ComposeView>(R.id.generic_compose_view).setContent {
                MonInterTheme {
                    CartRecommendationsScreen(
                        viewModel = viewModel,
                        itemListener = shoppingCartActivity.listenerCellActions,
                        onClickValidate = {
                            activityViewModel.validate(forceSync = viewModel.isDirty)
                        },
                    )
                }
            }

            lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.singleEvent.collect { event ->
                        when (event) {
                            CartRecommendationViewModel.SingleEvent.Dismiss ->
                                shoppingCartActivity.onBackPressed()
                        }
                    }
                }
            }
        }
    }
}
