package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.view.View
import android.widget.AdapterView
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.*
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavings
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import java.util.*
import kotlin.collections.ArrayList


abstract class BilanConsoBaseViewModel(private val savingsUseCase: SavingsUseCase? = null, private val reportsUseCase: ReportsUseCase? = null) : ViewModel(), LifecycleObserver {

    var disposable = CompositeDisposable()

    val detailsLoaded = ObservableBoolean(false)

    val livedataRedirection = MutableLiveData<SavingsRedirection>()

    var savingsTotal: BilanConsoSavings? = null
    var hasCard = ObservableBoolean(false)

    var dateSelected: BilanConsoDateSelected = BilanConsoDateSelected.CURRENT_MONTH

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    abstract fun loadInfos()

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

    fun getSavingsRequestForDate(date: BilanConsoDateSelected): Single<BilanConsoSavings>? {
        return when (date) {
            BilanConsoDateSelected.CURRENT_MONTH -> savingsUseCase?.getSavingsForMonth()
            BilanConsoDateSelected.LAST_THREE_MONTHS -> savingsUseCase?.getSavingsForTrimester()
            BilanConsoDateSelected.CURRENT_YEAR -> savingsUseCase?.getSavingsForYear()
            BilanConsoDateSelected.LAST_YEAR -> savingsUseCase?.getSavingsForLastYear()
        }
    }

    fun getReportsRequestForDate(date: BilanConsoDateSelected): Single<BilanConsoReports>? {
        return when (date) {
            BilanConsoDateSelected.CURRENT_MONTH -> reportsUseCase?.getReportsForMonth()
            BilanConsoDateSelected.LAST_THREE_MONTHS -> reportsUseCase?.getReportsForTrimester()
            BilanConsoDateSelected.CURRENT_YEAR -> reportsUseCase?.getReportsForYear()
            BilanConsoDateSelected.LAST_YEAR -> reportsUseCase?.getReportsForLastYear()
        }
    }

    //region Date region
    /**
     * Construct spinner adapter entries based off the Enum BilanConsoDateSelected
     */
    fun getDateSpinnerEntries(context: Context): ArrayList<String> {
        return arrayListOf<String>().apply {
            BilanConsoDateSelected.values().forEach {
                add(context.getString(it.wording))
            }
        }
    }

    val clicksListener = object : AdapterView.OnItemSelectedListener {
        override fun onNothingSelected(parent: AdapterView<*>?) {}

        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            dateChanged(position)
        }
    }

    private fun dateChanged(position: Int) {
        val newDate = BilanConsoDateSelected.values()[position]
        if (dateSelected != newDate) {
            dateSelected = newDate
            loadInfos()
        }
    }
    //endregion
}



