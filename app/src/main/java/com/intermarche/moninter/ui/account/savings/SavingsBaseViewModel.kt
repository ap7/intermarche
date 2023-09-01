package com.intermarche.moninter.ui.account.savings

import android.content.Context
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.savings.LoyaltySavings
import com.intermarche.moninter.domain.savings.SavingsUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Calendar

abstract class SavingsBaseViewModel(
    private val savingsUseCase: SavingsUseCase? = null,
    private val storesManager: UserStoresManager? = null,
) : ViewModel(), DefaultLifecycleObserver {

    var disposable = CompositeDisposable()

    val detailsLoaded = ObservableBoolean(false)
    val isEcommerce = ObservableBoolean(false)

    val emptyState = ObservableField<EmptyStateViewModel>()

    val livedataRedirection = MutableLiveData<SavingsRedirection>()
    val trackingScreen = MutableLiveData<String>()
    val trackingInteraction = MutableLiveData<Pair<Int, String>>()

    var savingsTotal: LoyaltySavings? = null
    var hasCard = ObservableBoolean(false)

    val dateSelected = MutableLiveData(getDefaultDateSelected())
    var lastDateRequested: SavingsDateSelected? = null

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        loadInfos()
    }

    abstract fun loadInfos()

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

    protected fun getDefaultDateSelected(): SavingsDateSelected {
        return if (savingsUseCase?.canRequestYearSavings() == true) {
            SavingsDateSelected.CURRENT_YEAR
        } else {
            SavingsDateSelected.LAST_THREE_MONTHS
        }
    }

    fun getSavingsRequestForDate(date: SavingsDateSelected?): Single<LoyaltySavings>? {
        return date?.let {
            lastDateRequested = date
            when (date) {
                SavingsDateSelected.CURRENT_MONTH -> savingsUseCase?.getSavingsForMonth()
                SavingsDateSelected.LAST_THREE_MONTHS -> savingsUseCase?.getSavingsForTrimester()
                SavingsDateSelected.CURRENT_YEAR -> savingsUseCase?.getSavingsForYear()
                SavingsDateSelected.LAST_YEAR -> savingsUseCase?.getSavingsForLastYear()
            }
        }
    }

    protected fun getEcommerceStatus() {
        storesManager?.let { store ->
            disposable += observeSearchType(store)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    isEcommerce.set(it.safeGet() == SearchType.TEXT_AND_SCAN)
                }, { error -> Timber.w(error) })
        }
    }

    //region Date region
    /**
     * Construct spinner adapter entries based off the Enum SavingsDateSelected
     */
    fun getDateSpinnerEntries(context: Context, previousYearEnabled: Boolean): ArrayList<String> {
        return arrayListOf<String>().apply {
            SavingsDateSelected.values()
                .filter {
                    if (it == SavingsDateSelected.LAST_YEAR) {
                        previousYearEnabled
                    } else {
                        true
                    }
                }.forEach {
                    if (it == SavingsDateSelected.LAST_YEAR) {
                        add(context.getString(it.wording, it.dateAssociated.get(Calendar.YEAR)))
                    } else {
                        add(context.getString(it.wording))
                    }
                }
        }
    }
    //endregion
}
