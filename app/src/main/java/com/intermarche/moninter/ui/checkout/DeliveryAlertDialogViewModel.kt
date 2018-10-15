package com.intermarche.moninter.ui.checkout

import android.content.Context
import androidx.recyclerview.widget.DividerItemDecoration
import android.text.Spanned
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.plurals
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.DeliveryAlertDialogViewModel.OnDialogClickListener
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale


class DeliveryAlertDialogViewModelFactory(val resources: AndroidResources, val context: Context) {
    fun supply(loyaltyBenefitExpirationItemList: List<ShoppingCart.Item>,
               loyaltyBenefitAmountExpired: Double,
               selectedSlot: TimeSlot,
               onDialogClickListener: OnDialogClickListener) =
            DeliveryAlertDialogViewModel(resources, context, loyaltyBenefitExpirationItemList, loyaltyBenefitAmountExpired, selectedSlot, onDialogClickListener)
}

class DeliveryAlertDialogViewModel(val resources: AndroidResources,
                                   val context: Context,
                                   private val loyaltyBenefitExpirationItemList: List<ShoppingCart.Item>,
                                   private val loyaltyBenefitAmountExpired: Double,
                                   private val selectedSlot: TimeSlot,
                                   private val onDialogClickListener: OnDialogClickListener) {


    interface OnDialogClickListener {
        fun onConfirm(timeSlot: TimeSlot)
        fun onCancel()
    }

    //================================================
    // Exposed data
    //================================================

    val itemsViewModel = loyaltyBenefitExpirationItemList.map { DeliveryAlertDialogItemViewModel(it, resources) }
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))

    val loyaltyWarningMessage: Spanned
        get() {
            val loyaltyBenefitAmountExpired = PriceFormatter.format(Locale.getDefault(), currency, loyaltyBenefitAmountExpired, round = true)
            return resources.getPluralString(plurals.delivery_slot_picker_loyalty_warning_info, loyaltyBenefitExpirationItemList.size, loyaltyBenefitExpirationItemList.size, loyaltyBenefitAmountExpired, selectedSlot.formatDayAndSlotHour()).toHtmlSpanned()
        }

    val productListTitle: String = resources.getPluralString(R.plurals.delivery_slot_picker_dialog_product_title, loyaltyBenefitExpirationItemList.size)

    fun onConfirm() {
        onDialogClickListener.onConfirm(selectedSlot)
    }

    fun onCancel() {
        onDialogClickListener.onCancel()
    }

    //================================================
    // Private
    //================================================

    private fun TimeSlot.formatDayAndSlotHour() = "${formatSlotDate()} (${formatSlotHour()})"

    private fun TimeSlot.formatSlotDate() = start.format(DateTimeFormatter.ofPattern("EEEE dd/MM", Locale.FRANCE)).capitalize()

    private fun TimeSlot.formatSlotHour(): String {
        val slotHourFormat = DateTimeFormatter.ofPattern("H'h'")
        return "${start.format(slotHourFormat)}-${end.format(slotHourFormat)}"
    }
}

class DeliveryAlertDialogItemViewModel(val item: ShoppingCart.Item, resources: AndroidResources, override val layout: Int = R.layout.delivery_benefit_warning_dialog_product_item, override val variable: Int = BR.model) : AutobindedViewModel {
    val productTitle =
            if (!item.product.brand.isNullOrEmpty()) resources.getString(R.string.delivery_slot_picker_warning_product_title, item.product.brand!!, item.product.label).toHtmlSpanned()
            else item.product.label
    val conditioning = item.product.conditioning
}
