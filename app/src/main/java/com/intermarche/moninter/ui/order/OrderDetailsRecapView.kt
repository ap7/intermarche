package com.intermarche.moninter.ui.order

import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.Group
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.shared.views.BarcodeView
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.tint

class OrderDetailsRecapView(override val view: View,
                            private val isEcommerceAvailable: Boolean,
                            private val onCancelOrderClicked: (orderNumber: String) -> Unit,
                            private val onAddReminderClicked: (order: OrderPlaced) -> Unit,
                            private val onDownloadInvoiceClicked: (invoiceUrl: String) -> Unit,
                            private val onRelaunchButtonClicked: () -> Unit) : ViewHolderDelegate<UiOrderDetailsRecap> {

    private val statusView = view.findViewById<TextView>(R.id.order_detail_status)
    private val pickupDateTimeView = view.findViewById<TextView>(R.id.order_detail_slot)
    private val accessModeImageView = view.findViewById<ImageView>(R.id.order_detail_access_mode_img)
    private val accessModeLabelView = view.findViewById<TextView>(R.id.order_detail_access_mode_label)
    private val cancelButtonView = view.findViewById<LoadingButton>(R.id.order_details_cancel_button)

    private val storeLabelView = view.findViewById<TextView>(R.id.order_detail_store_label)
    private val storeAddressView = view.findViewById<TextView>(R.id.order_detail_store_address)

    private val paymentLabelView = view.findViewById<TextView>(R.id.order_detail_cart_payment)
    private val cartRecapView = view.findViewById<TextView>(R.id.order_detail_cart_recap)
    private val nonCancellableMsg = view.findViewById<Group>(R.id.order_details_non_cancellable_group)
    private val addReminderButton = view.findViewById<Button>(R.id.order_details_add_reminder_button)
    private val downloadInvoiceButton = view.findViewById<Button>(R.id.order_details_display_invoice)
    private val barcodeGroup = view.findViewById<Group>(R.id.order_detail_barcode_group)
    private val barcodeView = view.findViewById<BarcodeView>(R.id.order_detail_barcode)
    private val codeView = view.findViewById<TextView>(R.id.order_detail_code)
    private val relaunchOrderButton = view.findViewById<Button>(R.id.order_details_relaunch_order)
    private val storeIcon = view.findViewById<ImageView>(R.id.order_detail_store_ic)

    override fun bindItem(item: UiOrderDetailsRecap) {
        pickupDateTimeView.wording = item.pickUpDateTime
        accessModeImageView.setImageResource(item.accessModeImageRes)
        accessModeLabelView.wording = item.accessModeLabel
        storeLabelView.apply {
            if (item.storeLabel.trim().isEmpty()) {
                go()
                storeAddressView.go()
                storeIcon.go()
            } else wording = item.storeLabel
        }
        storeAddressView.wording = item.storeAddress
        paymentLabelView.wording = item.paymentLabel
        cartRecapView.wording = item.cartDetails
        if (item.canDisplayBarcode) {
            barcodeGroup.show()
            barcodeView.code = item.orderNumber
            codeView.wording = item.orderNumber
        } else {
            barcodeGroup.go()
        }
        statusView.apply {
            compoundDrawablesRelative[0].tint(view.context.getColorCompat(R.color.white))
            setBackgroundResource(item.statusColorRes)
            wording = item.statusLabel
        }
        if (item.shouldShowCancellationStatus) {
            if (item.isCancelable) {
                nonCancellableMsg.go()
                cancelButtonView.setOnClickListener { onCancelOrderClicked(item.recapItem.orderNumber) }
                cancelButtonView.show()
            } else {
                cancelButtonView.go()
                nonCancellableMsg.show()

            }
        } else {
            cancelButtonView.go()
            nonCancellableMsg.go()
        }
        addReminderButton.apply {
            if (item.canHaveEventReminder) {
                setOnClickListener { onAddReminderClicked(item.recapItem) }
                show()
            } else {
                go()
            }
        }

        downloadInvoiceButton.apply {
            //            if (item.canDisplayInvoice) {
//                setOnClickListener { (onDownloadInvoiceClicked(item.invoiceUrl!!)) }
//                show()
//            } else {
//                go()
//            }
            //Hide the invoice button momentarily till we reactivate the feature.
            go()
        }

        relaunchOrderButton.apply {
            if (item.canDisplayRelaunchOrder) {
                if (isEcommerceAvailable) {
                    setOnClickListener { onRelaunchButtonClicked() }
                } else {
                    isEnabled = false
                    background.alpha = 70
                }
                show()
            } else {
                go()
            }
        }
    }
}
