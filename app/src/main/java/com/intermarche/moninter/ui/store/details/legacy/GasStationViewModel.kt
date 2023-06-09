package com.intermarche.moninter.ui.store.details.legacy

import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.countryLocale
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GasStationViewModel(
    private val store: Store,
    private val gasStationUseCase: GasStationUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val locale: Locale = countryLocale
) : ViewModel() {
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

    private fun refreshGasPrices() {
        gasPrices.clear()
        hasGasPrices.set(false)
        gasPrices.add(LoaderAutobindedViewModel())
        viewModelScope.launch(backgroundDispatcher) {
            gasStationUseCase.getPrices(store)
                .map {
                    it.lastPriceUpdate?.let { date ->
                        val formatter = SimpleDateFormat("dd/MM/yyyy", locale)
                        updateDate.set(formatter.format(date))
                    }
                    it
                }
                .onSuccess {
                    gasPrices.clear()
                    hasGasPrices.set(true)
                    gasPrices.addAll(
                        it.gasPrices?.map { GasPriceViewModel(it) }
                            ?: emptyList()
                    )
                }
                .onFailure {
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
                }
        }
    }

    // Lifecycle

    init {
        if (
            gasStationUseCase.isPresent(store) && FeatureFlippingConfig.isGasStationStoreEnabled()
        ) {
            isShown.set(true)
            isOpen247.set(gasStationUseCase.getHours(store))
            refreshGasPrices()
        }
    }
}
