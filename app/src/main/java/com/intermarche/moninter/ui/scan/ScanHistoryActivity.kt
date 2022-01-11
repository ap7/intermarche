package com.intermarche.moninter.ui.scan

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ScanHistoryActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ScanHistoryActivity :
    NavigableShoppingCartToolbarActivity(R.layout.generic_activity_compose, Type.FAVOURITES),
    QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ScanHistoryActivity>()
    }

    @Inject
    lateinit var factory: ScanHistoryViewModelFactory
    private val viewModel by viewModels<ScanHistoryViewModel> { factory }

    override val bindings by bind<ScanHistoryActivityBinding>(R.id.generic_layout_compose)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        onStartRequest()
        lifecycle.addObserver(viewModel)
    }

    private fun onStartRequest() {
        bindings.composeScanHistory.setContent {
            ScanHistoryActivityList(viewModel, listenerDeleteAll, listenerCellActions)
        }
        viewModel.getAllProductDetailsFromLastScanned()
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        viewModel.updateCellList()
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
        cellProductModel: CellProductModel
    ) -> Unit =
        { action, cellProductModel ->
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
                        this@ScanHistoryActivity,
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
                            viewModel.updateCellList()
                        }
                    )
                }
                CellProductActions.ADD_CART_QUANTITY -> {
                    QuantityPickerDialog.show(
                        activity = this@ScanHistoryActivity,
                        product = cellProductModel.product,
                        quantityIncrementCount = cellProductModel.quantity,
                        offerId = null, stoFormat = null
                    )
                }
                CellProductActions.DELETE -> {
                    viewModel.deleteEan(cellProductModel.product.idProduit)
                }
                else -> {
                }
            }
        }
}
