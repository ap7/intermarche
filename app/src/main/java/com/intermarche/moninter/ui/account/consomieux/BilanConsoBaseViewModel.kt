package com.intermarche.moninter.ui.account.consomieux

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.*
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavings
import io.reactivex.disposables.CompositeDisposable
import java.util.*

abstract class BilanConsoBaseViewModel: ViewModel(), LifecycleObserver {

    var disposable = CompositeDisposable()

    val detailsLoaded = ObservableBoolean(false)

    val livedataRedirection = MutableLiveData<SavingsRedirection>()

    var savingsTotal: BilanConsoSavings? = null
    var hasCard = ObservableBoolean(false)

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    abstract fun loadInfos()

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }
}



