package com.intermarche.moninter.ui.store.details

import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R

import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E85
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GPL
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.UNKNOWN
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.domain.store.delivery.formatToSimpleDate
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.home.DAY_MONTH_FORMATTER
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.text.SimpleDateFormat

class GasStationViewModel(
        val store: Store,
        val gasStationUseCase: GasStationUseCase) {
    val isShown = ObservableBoolean(false)
    val isOpen247 = ObservableBoolean(false)
    val hasGasPrices = ObservableBoolean(false)
    val gasPrices = ObservableArrayList<AutobindedViewModel>()
    val updateDate = ObservableString("")

    fun onTogglePrices(view: View?, isOpen: Boolean) {
        if (isOpen && !hasGasPrices.get()) {
            refreshGasPrices()
        }
    }

    // Private

    private val compositeDisposable = CompositeDisposable()
    private fun refreshGasPrices() {
        gasPrices.clear()
        hasGasPrices.set(false)
        gasPrices.add(LoaderAutobindedViewModel())
        compositeDisposable += gasStationUseCase.getPrices(store)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ prices ->
                    gasPrices.clear()
                    hasGasPrices.set(true)
                    // All items have the same updateDate, so just take the first.
                    prices.firstOrNull()?.updateDate?.let {
                        val formatter = SimpleDateFormat("d MMMM yyyy")
                        updateDate.set(formatter.format(it))
                    }
                    gasPrices.addAll(prices.map { GasPriceViewModel(it) })
                }, {
                    gasPrices.clear()
                    gasPrices.add(EmptyStateViewModel(
                            titleRes = it.toCommonErrorStringRes(false),
                            infoRes = R.string.store_detail_gas_prices_error_desc,
                            actions = listOf(
                                ActionViewModel(actionRes = R.string.retry,
                                                isPrimary = true,
                                                onClick = ::refreshGasPrices))
                    ))
                })
    }

    // Lifecycle

    init {
        if (FeatureFlippingConfig.isFicheCarburantEnabled() && gasStationUseCase.isPresent(store)) {
            isShown.set(true)
            isOpen247.set(gasStationUseCase.getHours(store))
            refreshGasPrices()
        }
    }

    fun onCleared() {
        compositeDisposable.clear()
    }

}

class GasPriceViewModel(gasPrice: GasPrice): AutobindedViewModel {
    override val layout = R.layout.store_detail_gas_price_item
    override val variable = BR.model
    val colorRes: Int = when(gasPrice.type) {
        E10 -> R.color.gas_SP95_E10
        SP98 -> R.color.gas_SP98
        SP95 -> R.color.gas_SP95
        E85 -> R.color.gas_E85
        GAZOLE -> R.color.gas_GAZOLE
        GPL -> R.color.gas_GPL
        UNKNOWN -> R.color.black
    }
    val name = gasPrice.name
    val price: String = String.format("%.3f", gasPrice.price)
}