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
import com.intermarche.moninter.ui.compose.CellProductActions
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AlternativesProductActivity : BaseShoppingCartToolbarActivity(R.layout.alternatives_product_activity),
        QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        private const val SOURCE_PRODUCT_KEY = "source_products"
        private const val ORIGIN_PRODUCT_KEY = "origin_product"

        fun createIntent(source: Activity, sourceProducts: AlternativesProductSource, originProduct: Product) = source.intentFor<AlternativesProductActivity>().apply {
            putExtra(SOURCE_PRODUCT_KEY, sourceProducts)
            putExtra(ORIGIN_PRODUCT_KEY, originProduct)
        }
    }

    @Inject
    lateinit var factory: AlternativesProductViewModelFactory
    private val viewModel by viewModels<AlternativesProductViewModel> { factory }

    override val bindings by bind<AlternativesProductActivityBinding>(R.id.alternative_product_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        onStartRequest()
    }

    private fun onStartRequest() {
        viewModel.getAlternativesFromProduct(intent.getParcelableExtra(ORIGIN_PRODUCT_KEY), (intent.getSerializableExtra(SOURCE_PRODUCT_KEY) as? AlternativesProductSource))
        bindings.composeAlternativesProduct.setContent {
            AlternativesActivityProductList(viewModel, listenerCellActions)
        }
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
            offerId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        viewModel.updateCellModel(product.idProduit)
    }

    private val listenerCellActions: (actions: CellProductActions, cellProductModel: CellProductModel) -> Unit = { action, cellProductModel ->
        when (action) {
            CellProductActions.PRODUCT -> {
                startActivity(
                        ProductDetailsActivity.createIntent(
                                this,
                                cellProductModel.product,
                                null, null,
                                null, null,
                                "", null
                        )
                )
            }
            CellProductActions.SHOPPING_LIST -> {
                tagManager.sendAddToSHoppingListInteractionEvent(
                        this@AlternativesProductActivity,
                        cellProductModel.product.idProduit
                )
                ChooseBetweenShoppingListsDialogFragment.newInstance(
                        product = cellProductModel.product,
                        fragmentManager = supportFragmentManager
                )
            }
            CellProductActions.ADD_CART -> {
                addToShoppingCart(
                        cellProductModel.product,
                        tagManager = tagManager,
                        action = { quantity ->
                            viewModel.updateItemQuantity(cellProductModel.product, quantity)
                            viewModel.updateCellModel(cellProductModel.product.idProduit)
                        })
            }
            CellProductActions.ADD_CART_QUANTITY -> {
                QuantityPickerDialog.show(
                        activity = this@AlternativesProductActivity,
                        product = cellProductModel.product,
                        quantityIncrementCount = cellProductModel.quantity,
                        offerId = null, stoFormat = null
                )
            }
            else -> {

            }
        }
    }
    //endregion
}

