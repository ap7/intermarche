package com.intermarche.moninter.ui.store.details

import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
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
    val gasStationUseCase: GasStationUseCase
) {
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
                gasPrices.add(
                    EmptyStateViewModel(
                        titleRes = it.toCommonErrorStringRes(false),
                        infoRes = R.string.store_detail_gas_prices_error_desc,
                        actions = listOf(
                            ActionViewModel(
                                actionRes = R.string.retry,
                                isPrimary = true,
                                onClick = ::refreshGasPrices
                            )
                        )
                    )
                )
            })
    }

    // Lifecycle

    init {
        if (gasStationUseCase.isPresent(store)) {
            isShown.set(true)
            isOpen247.set(gasStationUseCase.getHours(store))
            refreshGasPrices()
        }
    }

    fun onCleared() {
        compositeDisposable.clear()
    }
}
