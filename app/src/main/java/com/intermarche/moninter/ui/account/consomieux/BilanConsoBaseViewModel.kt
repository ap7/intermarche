package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.view.View
import android.widget.AdapterView
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.*
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavings
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import java.util.*
import kotlin.collections.ArrayList


abstract class BilanConsoBaseViewModel(private val savingsUseCase: SavingsUseCase) : ViewModel(), LifecycleObserver {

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

    fun getRequestForDate(date: BilanConsoDateSelected): Single<BilanConsoSavings> {
        return when (date) {
            BilanConsoDateSelected.CURRENT_MONTH -> savingsUseCase.getSavingsForMonth()
            BilanConsoDateSelected.LAST_THREE_MONTHS -> savingsUseCase.getSavingsForTrimester()
            BilanConsoDateSelected.CURRENT_YEAR -> savingsUseCase.getSavingsForYear()
            BilanConsoDateSelected.LAST_YEAR -> savingsUseCase.getSavingsForLastYear()
        }
    }

    //region Date region
    /**
     * Construct spinner adapter entries based off the Enum BilanConsoDateSelected
     */
    fun getDateSpinnerEntries(context: Context): ArrayList<String> {
        return arrayListOf<String>().apply {
            BilanConsoDateSelected.values().forEach {
                val suffix = if (it == BilanConsoDateSelected.LAST_YEAR) {
                    it.dateAssociated.get(Calendar.YEAR).toString()
                } else {
                    formatReadableDate(it.dateAssociated)
                }
                add(context.getString(it.readablePrefix, suffix))
            }
        }
    }

    private fun formatReadableDate(calendar: Calendar): String {
        val day = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))
        val month = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
        val year = String.format("%02d", calendar.get(Calendar.YEAR))
        return "$day/$month/$year"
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



