package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.content.res.Resources
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toHtmlSpanned

class DeliveryAlertDialogViewModelFactory(
    private val mainViewModel: DeliveryMethodsMainViewModel,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ClosedRayonAlertDialogViewModel(mainViewModel) as T
    }
}

class ClosedRayonAlertDialogViewModel(
    private val mainViewModel: DeliveryMethodsMainViewModel,
) : ViewModel() {
    private val selectedSlot = mainViewModel.selectedSlot
    private val items = mainViewModel.getClosedRayonItems()

    val actionDismiss = MutableLiveData<Boolean>()
    fun getItemDecoration(context: Context) =
        listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))

    fun getItemsViewModel(context: Context) =
        items.map { DeliveryAlertDialogItemViewModel(it, context.resources) }

    fun getDialogOkButton(context: Context) = if (items.size == 1) {
        context.getString(R.string.closed_rayon_popu_ok_one)
    } else {
        context.getString(R.string.closed_rayon_popu_ok_many)
    }

    fun getWarningMessage(context: Context) = setupTitle(context)

    fun getProductListTitle(context: Context) = "${
        context.resources.getQuantityString(
            R.plurals.delivery_slot_picker_dialog_product_title,
            items.size,
        )
    } (${items.size})"

    fun onConfirm() {
        mainViewModel.removeUnavailableItemsAndReselect(items)
        actionDismiss.value = true
    }

    fun onCancel() {
        mainViewModel.deselectTimeSlot()
        actionDismiss.value = true
    }

    val rayonsLabel: List<String> = selectedSlot?.rayonTimeSlots
        ?.map { it.labelRayon ?: "" }
        ?.distinct() ?: emptyList()

    fun setupTitle(context: Context) =
        if (items.size == 1) {
            context.resources.getString(
                R.string.closed_rayon_popup_message_one_product,
                rayonsLabel[0],
                if (selectedSlot?.start?.toLocalDate() == null) "" else selectedSlot.start.formatDay(),
            )
        } else {
            if (rayonsLabel.size == 1) {
                context.resources.getString(
                    R.string.closed_rayon_popup_message_many_products_one_rayon,
                    rayonsLabel[0],
                    if (selectedSlot?.start?.toLocalDate() == null) "" else selectedSlot.start.formatDay(),
                )
            } else {
                val rayonSize = rayonsLabel.size
                context.resources.getString(
                    R.string.closed_rayon_popup_message_many_products_many_rayon,
                    if (rayonsLabel.isEmpty()) {
                        ""
                    } else {
                        rayonsLabel.subList(0, rayonSize - 1)
                            .joinToString(", ") + " et " + rayonsLabel[rayonSize - 1]
                    },
                    if (selectedSlot?.start?.toLocalDate() == null) "" else selectedSlot.start.formatDay(),
                )
            }
        }
}

class DeliveryAlertDialogItemViewModel(
    val item: ShoppingCart.Item,
    resources: Resources,
    override val layout: Int = R.layout.delivery_benefit_warning_dialog_product_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val productTitle =
        if (!item.product.brand.isNullOrEmpty()) {
            resources.getString(
                R.string.delivery_slot_picker_warning_product_title,
                item.product.brand!!,
                item.product.label,
            ).toHtmlSpanned()
        } else {
            item.product.label
        }
    val conditioning = item.product.conditioning
}
