package com.intermarche.moninter.ui.checkout.drive24

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.delivery.DeliverySlotsFragment
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.drive24.cumbersome.CumbersomeViewManager
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.PagerAware
import org.threeten.bp.ZonedDateTime

class DeliverySlotsDrive24Fragment : DeliverySlotsFragment(), PagerAware {

    interface Callbacks : DeliverySlotsFragment.Callbacks {
        fun onCumbersomeDeletionClicked()
    }

    private var callbacks: Callbacks? = null

    private var alertDialog: AlertDialog? = null

    companion object {
        private const val CUMBERSOME_LIST_ARG = "CUMBERSOME_LIST_ARG"

        fun newInstance(deliveryMethod: DeliveryMethod,
                        isInSingleMode: Boolean,
                        cumbersome: List<ShoppingCart.Item>,
                        benefitExpirationDate: ZonedDateTime?): DeliverySlotsDrive24Fragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode, benefitExpirationDate).apply {
                putParcelableArray(CUMBERSOME_LIST_ARG, cumbersome.toTypedArray())
            }
            return DeliverySlotsDrive24Fragment().apply { arguments = bundle }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is Callbacks) callbacks = context
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requiredArguments {
            val cumbersome: List<ShoppingCart.Item> = getParcelableArray(CUMBERSOME_LIST_ARG)!!.map { it as ShoppingCart.Item }

            if (!isInEmptyState) initCumbersomeView(cumbersome, activityViewModel?.getProductCount()?: 0, view)
        }
    }

    private fun initCumbersomeView(cumbersomeProducts: List<ShoppingCart.Item>, totalProductCount: Int, view: View) {
        if (cumbersomeProducts.isNotEmpty()) {
            viewManager.cumbersomeViewManager = CumbersomeViewManager(rootView = view,
                                                                      products = cumbersomeProducts,
                                                                      productCount = totalProductCount,
                                                                      onDeleteProductsClicked = { showCumbersomeDeletionDialog() })

            viewManager.showCumbersomeView()
            tagManager.sendCumbersomeNotAvailableForDrive24()

        } else {
            viewManager.hideCumbersomeView()
        }
    }

    private fun showCumbersomeDeletionDialog() {
        alertDialog = context?.showAlertDialog {
            setTitle(R.string.delivery_drive24_cumbersome_recap_delete_dialog_title)
            setMessage(R.string.delivery_drive24_cumbersome_recap_delete_dialog_msg)
            setCancelable(false)
            setPositiveButton(R.string.delete) { dialog, _ ->
                callbacks?.onCumbersomeDeletionClicked()
                dialog.dismiss()

            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }
}
