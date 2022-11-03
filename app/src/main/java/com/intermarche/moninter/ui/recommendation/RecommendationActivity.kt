package com.intermarche.moninter.ui.recommendation

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.ActivityRecommendationBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.recommendation.RecommendationScope.PRODUCT
import com.intermarche.moninter.domain.recommendation.RecommendationScope.PRODUCT_CART
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.cart.view.ProductReplacementLegacyFragment
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.recommendation.RecommendationMainViewModel.SingleEvent.AddToShoppingList
import com.intermarche.moninter.ui.recommendation.RecommendationMainViewModel.SingleEvent.FinishReplaceProduct
import com.intermarche.moninter.ui.recommendation.RecommendationMainViewModel.SingleEvent.ShowDetailsProduct
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.coroutines.launch

class RecommendationActivity :
    BaseShoppingCartToolbarActivity(R.layout.activity_recommendation),
    OnDialogInteractionListener,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback,
    BaseListProductFragment.Delegate {

    class ResultContract(
        private val isReplaceScope: Boolean,
        private val screenName: RecommendationScreenTag?
    ) : ActivityResultContract<Product, Product?>() {
        override fun createIntent(
            context: Context,
            input: Product
        ): Intent {
            return Companion.createIntent(
                source = context,
                product = input,
                isReplaceScope = isReplaceScope,
                screenName = screenName
            )
        }

        override fun parseResult(resultCode: Int, intent: Intent?): Product? {
            return if (resultCode == Activity.RESULT_OK) {
                intent?.getParcelableExtra<Product>(
                    ProductReplacementLegacyFragment.ARG_NEW_PRODUCT
                )
            } else null
        }
    }

    companion object {
        private const val PRODUCT_KEY = "product"
        private const val IS_REPLACE_SCOPE_KEY = "is_replace_scope_key"
        private const val SCREEN_TAG_NAME_KEY = "screen_tag_name_key"
        fun createIntent(
            source: Context,
            product: Product,
            isReplaceScope: Boolean = false,
            screenName: RecommendationScreenTag?
        ): Intent {
            return source.intentFor<RecommendationActivity>().apply {
                putExtra(PRODUCT_KEY, product)
                putExtra(IS_REPLACE_SCOPE_KEY, isReplaceScope)
                screenName?.let {
                    putExtra(SCREEN_TAG_NAME_KEY, screenName)
                }
            }
        }
    }

    @Inject
    lateinit var viewModelFactory: RecommendationMainViewModelFactoryBuilder
    val viewModel by viewModels<RecommendationMainViewModel> {
        viewModelFactory.build(
            intent.getParcelableExtra(PRODUCT_KEY),
            intent.getBooleanExtra(IS_REPLACE_SCOPE_KEY, false)
        )
    }

    override val bindings: ActivityRecommendationBinding by bind(R.id.recommendation_root)

    var isReplaceScope: Boolean = false
    lateinit var productUnavailable: Product

    @Suppress("LongMethod")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        initToolbar()
        displayUpAsBack(true)
        showTitle(true)
        intent.getParcelableExtra<Product>(PRODUCT_KEY)?.let {
            productUnavailable = it
        } ?: kotlin.run {
            finish()
        }
        bindings.model = viewModel
        bindings.lifecycleOwner = this
        isReplaceScope = intent.getBooleanExtra(IS_REPLACE_SCOPE_KEY, false)
        val screenName = (
            intent.getSerializableExtra(SCREEN_TAG_NAME_KEY) as? RecommendationScreenTag
            )?.screenName
            ?: ""
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.list_recommendation_fragment,
                if (isReplaceScope) {
                    if (!FeatureFlippingConfig.isT2sFluxIndispoEnabled()) {
                        ProductReplacementLegacyFragment.newInstance(
                            productUnavailable
                        )
                    } else RecommendationProductListFragment.newInstance(
                        viewModel.productId
                            ?: "",
                        PRODUCT_CART,
                        isReplaceScope,
                        screenName
                    )
                } else {
                    RecommendationProductListFragment.newInstance(
                        viewModel.productId
                            ?: "",
                        PRODUCT,
                        isReplaceScope,
                        screenName
                    )
                }
            )
            .commit()
        toolbar?.setNavigationOnClickListener { finish() }

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect { event ->
                    when (event) {
                        is FinishReplaceProduct -> {
                            setResult(
                                RESULT_OK,
                                intent.apply {
                                    putExtra(
                                        ProductReplacementLegacyFragment.ARG_NEW_PRODUCT,
                                        event.product
                                    )
                                }
                            )
                            finish()
                        }
                        is AddToShoppingList -> {
                            addToShoppingCartList(productUnavailable)
                        }
                        is ShowDetailsProduct -> {
                            goTo(
                                ProductDetailsActivity.createIntent(
                                    this@RecommendationActivity,
                                    event.product,
                                    null
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        tagManager.tagAddToCart(
            product,
            newQuantity = newQuantity,
            oldQuantity = oldQuantity,
            TagManager.ADD_TO_CART_FROM.RECOMMENDATION_UNAVAILABLE
        )
        if (isReplaceScope) {
            viewModel.replaceItmProduct(
                newProduct = product,
                oldProduct = productUnavailable,
                newQuantity = newQuantity
            )
        } else {
            viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        }
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

    override fun showQuantityPicker(product: Product, offerId: String?, auctionId: String?) {
        QuantityPickerDialog.show(
            this,
            product,
            viewModel.getShoppingCartItemQuantity(product = product, offerId = offerId),
            offerId = offerId,
            isProductReplace = true
        )
    }
}
