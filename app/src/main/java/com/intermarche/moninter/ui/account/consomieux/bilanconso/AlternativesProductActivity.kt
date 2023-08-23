package com.intermarche.moninter.ui.account.consomieux.bilanconso

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AlternativesProductActivityBinding
import com.intermarche.moninter.domain.bilanconso.AlternativesProductSource
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AlternativesProductActivity :
    BaseShoppingCartToolbarActivity(R.layout.alternatives_product_activity),
    QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        private const val SOURCE_PRODUCT_KEY = "source_products"
        private const val ORIGIN_PRODUCT_KEY = "origin_product"
        private const val TITLE_PAGE = "title_page"

        fun createIntent(
            source: Activity,
            sourceProducts: AlternativesProductSource,
            originProduct: Product,
            title: String,
        ) = source.intentFor<AlternativesProductActivity>().apply {
            putExtra(SOURCE_PRODUCT_KEY, sourceProducts)
            putExtra(ORIGIN_PRODUCT_KEY, originProduct)
            putExtra(TITLE_PAGE, title)
        }
    }

    @Inject
    lateinit var factory: AlternativesProductViewModelFactory
    private val viewModel by viewModels<AlternativesProductViewModel> { factory }

    val bindings by bind<AlternativesProductActivityBinding>(R.id.alternative_product_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        bindings.composeAlternativesProduct.setContent {
            AlternativesActivityProductList(viewModel, listenerRetry, listenerCellActions)
        }
        setTitleInToolbar(intent.getStringExtra(TITLE_PAGE) ?: "")
        onStartRequest()
        viewModel.trackingScreen.observe(this) {
            tagManager.tagScreenView(it)
        }
    }

    override fun sendScreenTag() {
        // Let the viewModel handles the screen view logic
    }

    private fun onStartRequest() {
        viewModel.getAlternativesFromProduct(
            intent.getParcelableExtra(ORIGIN_PRODUCT_KEY),
            (intent.getSerializableExtra(SOURCE_PRODUCT_KEY) as? AlternativesProductSource),
        )
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    //region Listener Cell
    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?,
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
    }

    private val listenerRetry: () -> Unit = {
        onStartRequest()
    }

    private val listenerCellActions: (
        actions: CellProductActions,
        cellProductModel: CellProductModel,
    ) -> Unit =
        { action, cellProductModel ->
            when (action) {
                CellProductActions.PRODUCT -> {
                    startActivity(
                        ProductDetailsActivity.createIntent(
                            this,
                            cellProductModel.product,
                            null,
                            null,
                            null,
                            null,
                            "",
                        ),
                    )
                }
                CellProductActions.SHOPPING_LIST -> {
                    addToShoppingCartList(product = cellProductModel.product)
                }
                CellProductActions.ADD_CART -> {
                    addToShoppingCart(
                        cellProductModel.product,
                        tagManager = tagManager,
                        action = { quantity ->
                            viewModel.updateItemQuantity(cellProductModel.product, quantity)
                        },
                    )
                }
                CellProductActions.ADD_CART_QUANTITY -> {
                    QuantityPickerDialog.show(
                        activity = this@AlternativesProductActivity,
                        product = cellProductModel.product,
                        quantityIncrementCount = cellProductModel.quantity,
                        offerId = null,
                    )
                }
                CellProductActions.ALTERNATIVES -> {
                    goTo(
                        RecommendationActivity.createIntent(
                            this@AlternativesProductActivity,
                            cellProductModel.product,
                            screenName = null,
                        ),
                    )
                }
                else -> Unit
            }
        }
    //endregion
}
