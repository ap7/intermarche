package com.intermarche.moninter.ui.checkout.drive24

import android.content.Context
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.DeliverySlotsFragment
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.drive24.cumbersome.CumbersomeViewManager
import com.intermarche.moninter.ui.showAlertDialog
import org.threeten.bp.ZonedDateTime

class DeliverySlotsDrive24Fragment : DeliverySlotsFragment() {

    interface Callbacks : DeliverySlotsFragment.Callbacks {
        fun onCumbersomeDeletionClicked()
    }

    private var callbacks: Callbacks? = null

    private var alertDialog: AlertDialog? = null

    companion object {
        private const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        private const val IS_SINGLE_ARG = "IS_SINGLE_ARG"
        private const val CART_SUMMARY_ARG = "CART_SUMMARY_ARG"
        private const val BENEFIT_EXPIRATION_DATE_ARG = "BENEFIT_EXPIRATION_DATE_ARG"
        private const val CUMBERSOME_LIST_ARG = "CUMBERSOME_LIST_ARG"

        fun newInstance(deliveryMethod: DeliveryMethod,
                        isInSingleMode: Boolean,
                        cartSummary: ShoppingCartSummary,
                        cumbersome: List<ShoppingCart.Item>,
                        benefitExpirationDate: ZonedDateTime?): DeliverySlotsDrive24Fragment {
            val bundle = Bundle().apply {
                putParcelable(DELIVERY_METHOD_ARG, deliveryMethod)
                putBoolean(IS_SINGLE_ARG, isInSingleMode)
                putParcelable(CART_SUMMARY_ARG, cartSummary)
                putParcelableArray(CUMBERSOME_LIST_ARG, cumbersome.toTypedArray())
                putSerializable(BENEFIT_EXPIRATION_DATE_ARG, benefitExpirationDate)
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

        val cartSummary: ShoppingCartSummary = arguments.getParcelable(CART_SUMMARY_ARG)
        val cumbersome: List<ShoppingCart.Item> = arguments.getParcelableArray(CUMBERSOME_LIST_ARG).map { it as ShoppingCart.Item }

        if (!isInEmptyState) initCumbersomeView(cumbersome, cartSummary.itemCount, view)
    }

    private fun initCumbersomeView(cumbersomeProducts: List<ShoppingCart.Item>, totalProductCount: Int, view: View) {
        if (cumbersomeProducts.isNotEmpty()) {
            viewManager.cumbersomeViewManager = CumbersomeViewManager(rootView = view,
                                                                      products = cumbersomeProducts,
                                                                      productCount = totalProductCount,
                                                                      onDeleteProductsClicked = { showCumbersomeDeletionDialog() })

            viewManager.showCumbersomeView()
        } else {
            viewManager.hideCumbersomeView()
        }
    }

    private fun showCumbersomeDeletionDialog() {
        alertDialog = context.showAlertDialog {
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