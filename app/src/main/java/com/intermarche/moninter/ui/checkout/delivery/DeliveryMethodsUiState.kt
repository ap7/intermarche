package com.intermarche.moninter.ui.checkout.delivery

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.TotalCommand

data class DeliveryMethodsUiState(
    val footerUiState: CheckoutFooterUiState = CheckoutFooterUiState(),
    val isCartFooterVisible: Boolean = false,
    val shouldShowLegalNoticeDialog: Boolean = false,
)

data class CheckoutFooterUiState(
    val balance: Double = 0.0,

    val isPaymentStep: Boolean = false,
    val actionLabelRes: Int = R.string.common_continue,
    val isLoading: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit = {},

    val itemsCount: Int = 0,
    val total: Double = 0.0,
    val savings: Double? = null,

    val preparationCost: Double? = null,
    val shippingCost: Double? = null,
    val housingCost: Double? = null,

    val volumeCost: Double? = null,
    val vouchers: Double? = null,
    val discount: Double? = null,
    val cashback: Double? = null,
) {

    fun copyTotalCommand(totalCommand: TotalCommand): CheckoutFooterUiState {
        return copy(
            balance = totalCommand.balance,
            itemsCount = totalCommand.itemsCount,
            total = totalCommand.total,
            savings = totalCommand.savings,
            shippingCost = totalCommand.shippingCost,
            preparationCost = totalCommand.preparationCost,
            housingCost = totalCommand.housingCost,
            volumeCost = totalCommand.volumeCost,
            vouchers = totalCommand.vouchers,
            discount = totalCommand.discount,
            cashback = totalCommand.cashback,
        )
    }
}
