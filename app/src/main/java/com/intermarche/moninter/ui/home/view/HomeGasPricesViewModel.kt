package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.graphics.Color
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import androidx.recyclerview.widget.SnapHelper
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_GAS_PRICES_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_PROMO_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.store.details.GasPriceViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.text.SimpleDateFormat
import java.util.Date

class HomeGasPricesViewModel(
        private val gasStationUseCase: GasStationUseCase,
        private val getDynamicUiUseCase: GetDynamicUiUseCase) {
    val isShown = ObservableBoolean(false)
    val gasPrices = ObservableArrayList<AutobindedViewModel>()
    val updateDate = ObservableString("")
    val isOpen247 = ObservableBoolean(false)

    val isBold = ObservableBoolean(false)
    val textAlignment = ObservableString("center")
    val textSize = ObservableInt(13)
    val textColor = ObservableInt(Color.parseColor("#FFFFFF"))

    val imageUrl = ObservableString("")

    val defaultImageRes = R.drawable.bg_home_gas_prices

    fun getLayoutManager(context: Context, recyclerView: RecyclerView): LayoutManager {
        if (recyclerView.onFlingListener == null) {
            val snapHelper: SnapHelper = LinearSnapHelper()
            snapHelper.attachToRecyclerView(recyclerView)
        }

        return LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
    }


    private val compositeDisposable = CompositeDisposable()
    private fun refreshGasPrices() {
        isOpen247.set(gasStationUseCase.getHours())
        gasPrices.clear()
        gasPrices.add(LoaderAutobindedViewModel())
        compositeDisposable += gasStationUseCase.getPrices()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ prices ->
                               gasPrices.clear()
                               // All items have the same updateDate, so just take the first.
                               prices.firstOrNull()?.updateDate?.let {
                                   val formatter = SimpleDateFormat("d MMMM yyyy")
                                   updateDate.set(formatter.format(it))
                               }
                               gasPrices.addAll(prices.map { GasPriceViewModel(it, R.layout.home_gas_prices_item) })
                               isShown.set(prices.isNotEmpty())
                           }, {
                               gasPrices.clear()
                               isShown.set(false)
                           })
    }

    init {
        compositeDisposable += getDynamicUiUseCase.getCategoryDynamicUi(DYNAMIC_UI_GAS_PRICES_ID, DYNAMIC_UI_TYPE.HOME)
            .subscribe({ it.value?.let { dynamicUiItem ->
                isBold.set(dynamicUiItem.isBold)
                textAlignment.set(dynamicUiItem.textAlignment)
                textSize.set(dynamicUiItem.fontSize)
                textColor.set(dynamicUiItem.textColor)

                if (dynamicUiItem.backgroundImage?.isNotBlank() == true) {
                    imageUrl.set("${BuildConfig.CDN_URL}${dynamicUiItem.backgroundImage}")
                }
            } }, {})
    }

    fun onResume() {
        refreshGasPrices()
    }

    fun onCleared() {
        compositeDisposable.dispose()
    }
}