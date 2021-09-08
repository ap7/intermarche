package com.intermarche.moninter.ui.scan

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ScanHistoryActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.compose.ScanHistoryCellProductList
import com.intermarche.moninter.ui.compose.ScanHistoryCellProductListener
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class ScanHistoryActivity : BaseShoppingCartToolbarActivity(R.layout.scan_history_activity),
    QuantityPickerDialog.OnDialogInteractionListener, ScanHistoryCellProductListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ScanHistoryActivity>()
    }

    @Inject
    lateinit var factory: ScanHistoryViewModelFactory
    private val viewModel by viewModels<ScanHistoryViewModel> { factory }

    override val bindings by bind<ScanHistoryActivityBinding>(R.id.scan_history_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel


        viewModel.listCellProductsScanned.observe(this, {
            bindings.composeScanHistory.setContent {
                ScanHistoryCellProductList(it, viewModel.isUserSignedIn(), false, this)
            }
        })

        onStartRequest()
    }

    private fun onStartRequest() {
        bindings.composeScanHistory.setContent {
            ScanHistoryCellProductList(viewModel.listCellProductsScanned.value , viewModel.isUserSignedIn(), true, this)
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

    override fun onTileClicked(cellProductModel: CellProductModel) {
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

    override fun onDeleteClicked(cellProductModel: CellProductModel) {
        viewModel.deleteEan(cellProductModel.product.idProduit)
    }

    override fun onDeleteAll() {
        showAlertDialog {
            setIcon(R.drawable.img_delete)
            setMessage(getString(R.string.scan_history_delete_confirm))
            setNegativeButton(getString(R.string.cancel)) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            setPositiveButton(getString(R.string.ok)) { dialogInterface, _ ->
                dialogInterface.dismiss()
                viewModel.deleteAllEans()
            }
        }
    }

    override fun onRetry() {
        onStartRequest()
    }

    override fun onShoppingListClicked(cellProductModel: CellProductModel) {
        tagManager.sendAddToSHoppingListInteractionEvent(
            this@ScanHistoryActivity,
            cellProductModel.product.idProduit
        )
        ChooseBetweenShoppingListsDialogFragment.newInstance(
            product = cellProductModel.product,
            fragmentManager = supportFragmentManager
        )
    }

    override fun onAddToCartClicked(cellProductModel: CellProductModel) {
        addToShoppingCart(
            cellProductModel.product,
            tagManager = tagManager,
            action = { quantity ->
                viewModel.updateItemQuantity(cellProductModel.product, quantity)
                viewModel.updateCellList()
            })
    }

    override fun onAddToCartQuantityClicked(cellProductModel: CellProductModel) {
        QuantityPickerDialog.show(
            activity = this@ScanHistoryActivity,
            product = cellProductModel.product,
            quantityIncrementCount = cellProductModel.quantity,
            offerId = null, stoFormat = null
        )
    }

    override fun onAlternativesClicked(cellProductModel: CellProductModel) {
    }
}
