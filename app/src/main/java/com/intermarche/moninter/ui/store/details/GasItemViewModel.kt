package com.intermarche.moninter.ui.store.details

import android.content.Context
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E85
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GPL
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.UNKNOWN
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter

abstract class GasItemViewModel(type: GasPrice.Type): AutobindedViewModel {
    abstract val name: String
    abstract val price: String
    override val variable = BR.model
    val colorRes: Int =  when(type) {
        E10 -> R.color.gas_SP95_E10
        SP98 -> R.color.gas_SP98
        SP95 -> R.color.gas_SP95
        E85 -> R.color.gas_E85
        GAZOLE -> R.color.gas_GAZOLE
        GPL -> R.color.gas_GPL
        UNKNOWN -> R.color.black
    }
}

class GasPriceViewModel(
    gasPrice: GasPrice,
    override val layout: Int = R.layout.store_detail_gas_price_item): GasItemViewModel(gasPrice.type) {
    override val name = gasPrice.name
    override val price: String = "${PriceFormatter.itmPriceFormat(price = gasPrice.price, fractionDigits = 3)}/L"
}

class GasTypeViewModel(val type: GasPrice.Type, context: Context): GasItemViewModel(type) {
    override val layout: Int = R.layout.home_gas_prices_item
    override val name = context.getString(when(type) {
                                              E10 -> R.string.home_gas_price_name_E10
                                              SP98 -> R.string.home_gas_price_name_SP98
                                              SP95 -> R.string.home_gas_price_name_SP95
                                              E85 -> R.string.home_gas_price_name_E85
                                              GAZOLE -> R.string.home_gas_price_name_GAZOLE
                                              GPL -> R.string.home_gas_price_name_GPL
                                              UNKNOWN -> R.string.empty
                                          })
    override val price = "-"
}
