package com.intermarche.moninter.ui.scan

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.databinding.GenericActivityComposeBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ScanHistoryActivity :
    BaseShoppingCartToolbarActivity(R.layout.generic_activity_compose),
    QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ScanHistoryActivity>()
    }

    @Inject
    lateinit var factory: ScanHistoryViewModelFactory
    private val viewModel by viewModels<ScanHistoryViewModel> { factory }

    val bindings by bind<GenericActivityComposeBinding>(R.id.generic_layout_compose)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        shoppingCartToolbarViewModel.setUpSearchToolbar(isEnabled = false)
        bindings.genericComposeView.setContent {
            ScanHistoryActivityList(viewModel, listenerDeleteAll, listenerCellActions)
        }
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        from: AddToCartFrom?,
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
    }

    private val listenerDeleteAll: () -> Unit = {
        showAlertDialog {
            setIcon(R.drawable.img_delete)
            setMessage(getString(R.string.scan_history_delete_confirm))
            setNegativeButton(getString(R.string.cancel)) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            setPositiveButton(getString(R.string.delete_notification)) { dialogInterface, _ ->
                dialogInterface.dismiss()
                viewModel.deleteAllEans()
            }
        }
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
                            context = this,
                            product = cellProductModel.product,
                            from = null,
                            universeName = null,
                            shelfName = null,
                            familyName = null,
                        ),
                    )
                }
                CellProductActions.SHOPPING_LIST -> {
                    addToShoppingCartList(cellProductModel.product)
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
                        activity = this@ScanHistoryActivity,
                        product = cellProductModel.product,
                        quantityIncrementCount = cellProductModel.quantity,
                        offerId = null,
                    )
                }
                CellProductActions.DELETE -> {
                    viewModel.deleteEan(cellProductModel.product.idProduit)
                }
                CellProductActions.ALTERNATIVES -> {
                    goTo(
                        RecommendationActivity.createIntent(
                            this@ScanHistoryActivity,
                            cellProductModel.product,
                            false,
                            null,
                        ),
                    )
                }
                CellProductActions.COMMENT -> Unit
            }
        }
}
