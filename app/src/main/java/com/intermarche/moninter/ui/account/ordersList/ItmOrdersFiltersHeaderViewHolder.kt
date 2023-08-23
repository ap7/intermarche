package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import androidx.databinding.ObservableField
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.CURRENT_YEAR
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_SIX_MONTHS
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_THREE_MONTHS
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_YEAR
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.YEAR_N_MINUS_2
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.YEAR_N_MINUS_3
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.values
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.setSpinnerListener
import timber.log.Timber
import java.util.Calendar

class ItmOrdersFiltersHeaderViewHolder(
    override val layout: Int = R.layout.account_orders_filter,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    companion object {
        private const val THREE = 3
        private const val SIX = 6
    }

    val selectedFilter = ObservableField(LAST_THREE_MONTHS)
    fun filtersList(): List<AccountOrdersFilters> {
        return AccountOrdersFilters.values().toList()
    }

    enum class AccountOrdersFilters(
        val value: Int,
        val textRes: Int,
        val isMonth: Boolean = false,
    ) {
        LAST_THREE_MONTHS(THREE, R.string.orders_list_filter_three_months, true),
        LAST_SIX_MONTHS(SIX, R.string.orders_list_filter_six_months, true),
        CURRENT_YEAR(
            Calendar.getInstance().get(Calendar.YEAR),
            R.string.orders_list_filter_current_year,
        ),
        LAST_YEAR(
            Calendar.getInstance().get(Calendar.YEAR) - 1,
            R.string.orders_list_filter_year,
        ),
        YEAR_N_MINUS_2(
            Calendar.getInstance().get(Calendar.YEAR) - 2,
            R.string.orders_list_filter_year,
        ),
        YEAR_N_MINUS_3(
            Calendar.getInstance().get(Calendar.YEAR) - THREE,
            R.string.orders_list_filter_year,
        ),
    }
}

@BindingAdapter(
    value = ["orderHistoryDates", "selectedHistoryDate", "selectedHistoryDateAttrChanged"],
    requireAll = false,
)
fun setOrdersFilterDates(
    spinner: Spinner,
    orderHistoryDates: List<ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters>,
    selectedHistoryDate: ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters,
    selectedHistoryDateAttrChanged: InverseBindingListener,
) {
    val possibleDates = getFilterValues(spinner.context, orderHistoryDates)
    val adapter = ArrayAdapter(
        spinner.context,
        android.R.layout.simple_spinner_item,
        possibleDates,
    )
    spinner.adapter = adapter
    spinner.setSelection(selectedHistoryDate.ordinal)
    setSpinnerListener(spinner, selectedHistoryDateAttrChanged)
}

@Suppress("TooGenericExceptionCaught")
@InverseBindingAdapter(attribute = "selectedHistoryDate")
fun getSelectedDate(spinner: Spinner): ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters {
    return try {
        values()[spinner.selectedItemPosition]
    } catch (e: IndexOutOfBoundsException) {
        Timber.e(e)
        LAST_THREE_MONTHS
    }
}

private fun getFilterValues(
    context: Context,
    orderHistoryDates: List<ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters>,
) = orderHistoryDates.map {
    when (it) {
        LAST_THREE_MONTHS, LAST_SIX_MONTHS, CURRENT_YEAR -> context.getString(it.textRes)
        LAST_YEAR, YEAR_N_MINUS_2, YEAR_N_MINUS_3 -> context.getString(it.textRes, it.value)
    }
}
