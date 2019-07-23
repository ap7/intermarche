package com.intermarche.moninter.ui.checkout

import android.content.Context
import androidx.recyclerview.widget.DividerItemDecoration
import android.text.Spanned
import android.util.Log
import androidx.annotation.VisibleForTesting
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.plurals
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.BaseDeliveryAlertDialogViewModel.OnDialogClickListener
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale


class DeliveryAlertDialogViewModelFactory(val resources: AndroidResources, val context: Context) {
    fun supplyLoyaltyBenefitExpirationViewModel(loyaltyBenefitExpirationItemList: List<ShoppingCart.Item>,
                                                loyaltyBenefitAmountExpired: Double,
                                                selectedSlot: TimeSlot?,
                                                onDialogClickListener: OnDialogClickListener) =
            LoyaltyBenefitExpirationViewModel(resources, context, loyaltyBenefitExpirationItemList, loyaltyBenefitAmountExpired, selectedSlot, onDialogClickListener)

    fun supplyClosedRayonAlertDialogViewModel(items: List<ShoppingCart.Item>,
                                              selectedSlot: TimeSlot?,
                                              rayonsLabel: List<String>,
                                              onDialogClickListener: OnDialogClickListener) =
            ClosedRayonAlertDialogViewModel(resources, context, items, rayonsLabel, selectedSlot, onDialogClickListener)

}

abstract class BaseDeliveryAlertDialogViewModel(val resources: AndroidResources,
                                                val context: Context,
                                                val items: List<ShoppingCart.Item>,
                                                val selectedSlot: TimeSlot?,
                                                val onDialogClickListener: OnDialogClickListener) {
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    val itemsViewModel = items.map { DeliveryAlertDialogItemViewModel(it, resources) }
    abstract val titleDialogAlert: String
    abstract val drawableDialogAlert: Boolean
    abstract val dialogOkButon: String
    abstract val warningMessage: Spanned
    val labelProductListTitle: String = resources.getPluralString(R.plurals.delivery_slot_picker_dialog_product_title, items.size)
    val nbrProducts = items.size
    val productListTitle: String = "$labelProductListTitle ($nbrProducts)"
    abstract fun onConfirm()
    abstract fun onCancel()
    interface OnDialogClickListener {
        fun onConfirm(timeSlot: TimeSlot, items: List<ShoppingCart.Item>, isClosedRyaon: Boolean = false, accessMode: AccessMode? = null)
        fun onCancel()
    }
}

class ClosedRayonAlertDialogViewModel(resources: AndroidResources,
                                      context: Context,
                                      items: List<ShoppingCart.Item>,
                                      val rayonsLabel: List<String>,
                                      selectedSlot: TimeSlot?,
                                      onDialogClickListener: OnDialogClickListener) : BaseDeliveryAlertDialogViewModel(resources = resources, context = context, items = items, selectedSlot = selectedSlot, onDialogClickListener = onDialogClickListener) {
    override val titleDialogAlert: String
        get() = resources.getString(R.string.closed_rayon_popu_title)
    override val drawableDialogAlert: Boolean
        get() = false
    override val dialogOkButon: String
        get() = if (items.size == 1) resources.getString(R.string.closed_rayon_popu_ok_one) else resources.getString(R.string.closed_rayon_popu_ok_many)

    override val warningMessage: Spanned
        get() {
            return setupTitle().toHtmlSpanned()
        }

    fun setupTitle() =
            if (items.size == 1) {
                resources.getString(R.string.closed_rayon_popup_message_one_product, rayonsLabel[0], if (selectedSlot?.start?.toLocalDate() == null) "" else selectedSlot.start.formatDay(),true)
            } else {
                if (rayonsLabel.size == 1) {
                    resources.getString(R.string.closed_rayon_popup_message_many_products_one_rayon, rayonsLabel[0], if (selectedSlot?.start?.toLocalDate() == null) "" else  selectedSlot.start.formatDay())
                } else {
                    val rayonSize = rayonsLabel.size
                    resources.getString(R.string.closed_rayon_popup_message_many_products_many_rayon, if (rayonsLabel.isEmpty()) "" else rayonsLabel.subList(0, rayonSize - 1).joinToString(" , ") + " et " + rayonsLabel[rayonSize - 1], if (selectedSlot?.start?.toLocalDate() == null) "" else selectedSlot.start.formatDay())
                }
            }

    override fun onConfirm() {
        selectedSlot?.let {
            onDialogClickListener.onConfirm(selectedSlot, items, true)
        }
    }

    override fun onCancel() {
        onDialogClickListener.onCancel()
    }
}

class LoyaltyBenefitExpirationViewModel(resources: AndroidResources,
                                        context: Context,
                                        private val loyaltyBenefitExpirationItemList: List<ShoppingCart.Item>,
                                        private val loyaltyBenefitAmountExpired: Double,
                                        selectedSlot: TimeSlot?,
                                        onDialogClickListener: OnDialogClickListener) : BaseDeliveryAlertDialogViewModel(resources = resources, context = context, items = loyaltyBenefitExpirationItemList, selectedSlot = selectedSlot, onDialogClickListener = onDialogClickListener) {
    override val dialogOkButon: String
        get() = resources.getString(R.string.delivery_slot_picker_warning_continue)
    override val titleDialogAlert: String
        get() = resources.getString(R.string.delivery_slot_picker_loyalty_warning)
    override val drawableDialogAlert: Boolean
        get() = true

    //================================================
    // Exposed data
    //================================================


    override val warningMessage: Spanned
        get() {
            val loyaltyBenefitAmountExpired = PriceFormatter.format(Locale.getDefault(), currency, loyaltyBenefitAmountExpired, round = true)
            return resources.getPluralString(plurals.delivery_slot_picker_loyalty_warning_info, loyaltyBenefitExpirationItemList.size, loyaltyBenefitExpirationItemList.size, loyaltyBenefitAmountExpired, selectedSlot?.formatDayAndSlotHour()
                    ?: "").toHtmlSpanned()
        }


    override fun onConfirm() {
        selectedSlot?.let {
            onDialogClickListener.onConfirm(it, loyaltyBenefitExpirationItemList)

        }
    }

    override fun onCancel() {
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
