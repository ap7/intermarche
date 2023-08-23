package com.intermarche.moninter.ui.checkout.drive24

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.delivery.DeliverySlotsFragment
import com.intermarche.moninter.ui.checkout.drive24.cumbersome.CumbersomeView
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.PagerAware
import kotlinx.coroutines.launch

class DeliverySlotsDrive24Fragment : DeliverySlotsFragment(), PagerAware {

    private var alertDialog: AlertDialog? = null

    companion object {
        private const val CUMBERSOME_LIST_ARG = "CUMBERSOME_LIST_ARG"

        fun newInstance(
            deliveryMethod: DeliveryMethod,
            isInSingleMode: Boolean,
            cumbersome: List<ShoppingCart.Item>,
        ): DeliverySlotsDrive24Fragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode).apply {
                putParcelableArray(CUMBERSOME_LIST_ARG, cumbersome.toTypedArray())
            }
            return DeliverySlotsDrive24Fragment().apply { arguments = bundle }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requiredArguments {
            val cumbersome: List<ShoppingCart.Item> =
                getParcelableArray(CUMBERSOME_LIST_ARG)!!.map { it as ShoppingCart.Item }

            if (!isInEmptyState) {
                initCumbersomeView(
                    cumbersome,
                    activityViewModel?.getProductCount()
                        ?: 0,
                    view,
                )
            }
        }
    }

    private fun initCumbersomeView(
        cumbersomeProducts: List<ShoppingCart.Item>,
        totalProductCount: Int,
        view: View,
    ) {
        if (cumbersomeProducts.isNotEmpty()) {
            view.findViewById<ComposeView>(R.id.delivery_empty_view).apply {
                setContent {
                    MonInterTheme {
                        CumbersomeView(
                            cumbersomeProducts,
                            totalProductCount,
                            ::showCumbersomeDeletionDialog,
                        )
                    }
                }
            }

            isInEmptyState = true
            viewManager?.showEmptyView()
            tagManager.sendCumbersomeNotAvailableForDrive24()
            lifecycleScope.launch {
                activityViewModel.setCartFooterVisible(!isInEmptyState)
            }
        }
    }

    private fun showCumbersomeDeletionDialog() {
        alertDialog = context?.showAlertDialog {
            setTitle(R.string.delivery_drive24_cumbersome_recap_delete_dialog_title)
            setMessage(R.string.delivery_drive24_cumbersome_recap_delete_dialog_msg)
            setCancelable(false)
            setPositiveButton(R.string.delete) { dialog, _ ->
                activityViewModel.deleteCumbersomeProducts()
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }
}
