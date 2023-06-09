package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.graphics.Color
import android.view.MotionEvent
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.recyclerview.widget.SnapHelper
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_GAS_PRICES_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.home.HomeItemViewModel
import com.intermarche.moninter.ui.home.HomeItemViewModel.HomeItems
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.store.details.legacy.GasItemViewModel
import com.intermarche.moninter.ui.store.details.legacy.GasPriceViewModel
import com.intermarche.moninter.ui.store.details.legacy.GasTypeViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.text.SimpleDateFormat
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeGasPricesViewModel(
    private val gasStationUseCase: GasStationUseCase,
    getDynamicUiUseCase: GetDynamicUiUseCase,
    override val layout: Int = R.layout.home_gas_prices,
    override val variable: Int = BR.model,
    override val key: HomeItems = HomeItems.GasPrices,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : HomeItemViewModel, ViewModel() {
    val isShown = ObservableBoolean(false)
    val gasPrices = ObservableArrayList<AutobindedViewModel>()
    val updateDate = ObservableString("")
    val isOpen247 = ObservableBoolean(false)

    val isBold = ObservableBoolean(false)
    val textAlignment = ObservableString("center")
    val textSize = ObservableInt(12)
    val textColor = ObservableInt(Color.parseColor("#FFFFFF"))

    val imageUrl = ObservableString("")

    val defaultImageRes = R.drawable.bg_home_gas_prices

    val isDragNDropActive = ObservableBoolean(false)
    val itemsAnimation = ObservableInt(0)
    val editOrderRes = ObservableInt(R.drawable.ic_edit)

    // When not null, View should call onTouchOutside when user touch outside of the given view id.
    val touchOutsideViewId: Int?
        get() = if (isDragNDropActive.get()) R.id.gas_prices_container else null

    fun getLayoutManager(context: Context, recyclerView: RecyclerView): LayoutManager {
        if (recyclerView.onFlingListener == null) {
            val snapHelper: SnapHelper = LinearSnapHelper()
            snapHelper.attachToRecyclerView(recyclerView)
        }

        return LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
    }

    val dragNDropHelper = ItemTouchHelper(
        object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: ViewHolder,
                target: ViewHolder
            ): Boolean {
                onSwipeItem(viewHolder.absoluteAdapterPosition, target.absoluteAdapterPosition)
                return true
            }

            override fun onSwiped(viewHolder: ViewHolder, direction: Int) {}
        }
    )

    fun onClickEditOrder(view: View) {
        val context = view.context
        if (isDragNDropActive.get()) {
            quitEditMode()
        } else {
            val currentGasPrices = gasPrices.toList()
            gasPrices.clear()
            gasPrices.addAll(
                gasStationUseCase.getPersonalizedOrder().map { type ->
                    currentGasPrices.find { (it as? GasPriceViewModel)?.type == type }
                        ?: GasTypeViewModel(type, context)
                }
            )
            isDragNDropActive.set(true)
            editOrderRes.set(R.drawable.ic_check_checked)
            itemsAnimation.set(R.anim.wobble)
        }
    }

    fun onTouchOutside(event: MotionEvent): Boolean {
        if (isDragNDropActive.get()) {
            quitEditMode()
            return true
        }
        return false
    }

    // Private

    private val compositeDisposable = CompositeDisposable()
    private fun refreshGasPrices() {
        // Reset edit mode
        isDragNDropActive.set(false)
        editOrderRes.set(R.drawable.ic_edit)
        itemsAnimation.set(0)

        // Reset prices
        isOpen247.set(gasStationUseCase.getHours())
        gasPrices.clear()
        gasPrices.add(LoaderAutobindedViewModel(backgroundRes = R.color.transparent))
        viewModelScope.launch(backgroundDispatcher) {
            gasStationUseCase.getSortedPrices()
                .map {
                    it.lastPriceUpdate?.let { date ->
                        val formatter = SimpleDateFormat("dd/MM/yyyy", countryLocale)
                        updateDate.set(formatter.format(date))
                    }
                    it
                }.onSuccess { prices ->
                    gasPrices.clear()
                    gasPrices.addAll(
                        prices.gasPrices?.map {
                            GasPriceViewModel(
                                it,
                                R.layout.home_gas_prices_item
                            )
                        } ?: emptyList()
                    )
                    isShown.set(prices.gasPrices?.isNotEmpty() ?: false)
                }.onFailure {
                    gasPrices.clear()
                    isShown.set(false)
                }
        }
    }

    private fun onSwipeItem(from: Int, to: Int) {
        val toItem = gasPrices[to]
        val fromItem = gasPrices[from]
        gasPrices[from] = toItem
        gasPrices[to] = fromItem
    }

    private fun quitEditMode() {
        gasStationUseCase.savePersonalizedOrder(
            gasPrices.mapNotNull {
                (it as? GasItemViewModel)?.type
            }
        )
        refreshGasPrices()
    }

    // Lifecycle

    init {
        compositeDisposable += getDynamicUiUseCase.getCategoryDynamicUi(
            DYNAMIC_UI_GAS_PRICES_ID,
            DYNAMIC_UI_TYPE.HOME
        )
            .subscribe({
                it.value?.let { dynamicUiItem ->
                    isBold.set(dynamicUiItem.isBold)
                    textAlignment.set(dynamicUiItem.textAlignment)
                    textSize.set(dynamicUiItem.fontSize)
                    textColor.set(dynamicUiItem.textColor)

                    if (dynamicUiItem.backgroundImage?.isNotBlank() == true) {
                        imageUrl.set("${BuildConfig.CDN_URL}${dynamicUiItem.backgroundImage}")
                    }
                }
            }, {})
    }

    fun refresh() {
        refreshGasPrices()
    }

    override fun onCleared() {
        super<HomeItemViewModel>.onCleared()
    }
}
