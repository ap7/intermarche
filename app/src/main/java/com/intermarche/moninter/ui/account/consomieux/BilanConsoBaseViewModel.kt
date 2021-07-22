package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.view.View
import android.widget.AdapterView
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.*
import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavings
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.*
import kotlin.collections.ArrayList

abstract class BilanConsoBaseViewModel(private val savingsUseCase: SavingsUseCase? = null, private val reportsUseCase: ReportsUseCase? = null,
                                       private val storesManager: UserStoresManager? = null) : ViewModel(), LifecycleObserver {

    var disposable = CompositeDisposable()

    val detailsLoaded = ObservableBoolean(false)
    val histoEnabled = ObservableBoolean(FeatureFlippingConfig.isConsomieuxTemporalityEnabled())
    val isEcommerce = ObservableBoolean(false)

    val emptyState = ObservableField<EmptyStateViewModel>()

    val livedataRedirection = MutableLiveData<SavingsRedirection>()
    val trackingScreen = MutableLiveData<String>()
    val trackingInteraction = MutableLiveData<Pair<Int, String>>()

    var savingsTotal: BilanConsoSavings? = null
    var hasCard = ObservableBoolean(false)

    val dateSelected = MutableLiveData(BilanConsoDateSelected.CURRENT_MONTH)
    var lastDateRequested: BilanConsoDateSelected? = null

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    abstract fun loadInfos()

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

    fun getSavingsRequestForDate(date: BilanConsoDateSelected?): Single<BilanConsoSavings>? {
        return date?.let {
            lastDateRequested = date
            when (date) {
                BilanConsoDateSelected.CURRENT_MONTH -> savingsUseCase?.getSavingsForMonth()
                BilanConsoDateSelected.LAST_THREE_MONTHS -> savingsUseCase?.getSavingsForTrimester()
                BilanConsoDateSelected.CURRENT_YEAR -> savingsUseCase?.getSavingsForYear()
                BilanConsoDateSelected.LAST_YEAR -> savingsUseCase?.getSavingsForLastYear()
            }
        }
    }

    fun getReportsRequestForDate(date: BilanConsoDateSelected?): Single<BilanConsoReports>? {
        return date?.let {
            lastDateRequested = date
            when (date) {
                BilanConsoDateSelected.CURRENT_MONTH -> reportsUseCase?.getReportsForMonth()
                BilanConsoDateSelected.LAST_THREE_MONTHS -> reportsUseCase?.getReportsForTrimester()
                BilanConsoDateSelected.CURRENT_YEAR -> reportsUseCase?.getReportsForYear()
                else -> null
            }
        }
    }

    protected fun isEcommerce() {
        storesManager?.let { store ->
            disposable += observeSearchType(store)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe({
                        isEcommerce.set(it == SearchType.TEXT_AND_SCAN)
                    }, { error -> Timber.w(error) })
        }
    }

    //region Date region
    /**
     * Construct spinner adapter entries based off the Enum BilanConsoDateSelected
     */
    fun getDateSpinnerEntries(context: Context, previousYearEnabled: Boolean): ArrayList<String> {
        return arrayListOf<String>().apply {
            BilanConsoDateSelected.values()
                    .filter {
                        if (it == BilanConsoDateSelected.LAST_YEAR) {
                            previousYearEnabled && FeatureFlippingConfig.isSavingsLastYearEnabled()
                        } else {
                            true
                        }
                    }.forEach {
                        if (it == BilanConsoDateSelected.LAST_YEAR) {
                            add(context.getString(it.wording, it.dateAssociated.get(Calendar.YEAR)))
                        } else {
                            add(context.getString(it.wording))
                        }
                    }
        }
    }
    //endregion
}



