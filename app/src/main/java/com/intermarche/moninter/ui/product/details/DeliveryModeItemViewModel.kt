package com.intermarche.moninter.ui.product.details

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Mode
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.product.STORE_MKP_CODE_PDV_DELIVERY_MODE
import com.intermarche.moninter.ui.shared.views.product.formattedStandardDeliveryDate
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.countryLocale

class DeliveryModeItemViewModel(
    val mode: Mode,
    val androidResources: AndroidResources,
    override val layout: Int = R.layout.delivery_mode_item_layout,

    override val variable: Int = BR.model,
) : AutobindedViewModel {
    var picto =
        if (mode.code == STORE_MKP_CODE_PDV_DELIVERY_MODE) {
            R.drawable.ic_drive
        } else {
            R.drawable.ic_mode_de_livraison
        }

    val isFree: Boolean = mode.isFree()
    val shouldShowFreeDeliveryThresholdAmount = mode.shouldShowFreeDeliveryThresholdAmount()

    val freeDeliveryThresholdAmountFormatted = mode.freeDeliveryThresholdAmount?.let {
        PriceFormatter.format(
            locale = countryLocale,
            price = it,
        ).toHtmlSpanned()
    } ?: ""

    var shouldShowTotalDeliveryMinDays = mode.totalDeliveryMinDays != null

    val allDeliveryMode = mode.totalDeliveryMinDays?.let {
        mode.formattedStandardDeliveryDate(it)
    }

    val shouldShowFeeDelivery: Boolean by lazy {
        !mode.shouldShowFreeDeliveryThresholdAmount() && (mode.price ?: 0.0) > 0.0
    }
    val feeDeliveryFormatted by lazy {
        mode.price?.let {
            PriceFormatter.format(
                locale = countryLocale,
                price = it,
            )
        }
    }
}

fun Mode.isFree(): Boolean {
    return freeDeliveryThresholdAmount == 0.0 && (price == 0.0 || price == null)
}

fun Mode.shouldShowFreeDeliveryThresholdAmount(): Boolean {
    return (freeDeliveryThresholdAmount ?: 0.0) > 0.0
}
