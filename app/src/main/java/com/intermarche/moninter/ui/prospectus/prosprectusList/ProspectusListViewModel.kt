package com.intermarche.moninter.ui.prospectus.prosprectusList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.home.toUiHomeProspectus
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProspectusListViewModel(
    private val useCase: ProspectusProviderUseCase,
    val storeManager: UserStoresManager
) : ViewModel() {

    private val _state = MutableStateFlow<State<List<UiHomeProspectus>>>(loading())
    val state: StateFlow<State<List<UiHomeProspectus>>> = _state

    private val disposables = CompositeDisposable()

    init {
        getProspectus()
    }

    fun getProspectus() {
        _state.value = loading()

        disposables += storeManager.getStoreOrError().flatMap {
            val storeId = it.id
            useCase.getHomeProspectuses(storeId, false)
                .map { prospectusList -> prospectusList.map { item -> item.toUiHomeProspectus() } }
        }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ listOfUiHomeProspectus ->
                _state.value = listOfUiHomeProspectus.toState()
            }, {
                _state.value = State.Error(it)
            })
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

class ProspectusListViewModelFactory(
    private val getProspectusUseCase: ProspectusProviderUseCase,
    private val storeManager: UserStoresManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProspectusListViewModel(getProspectusUseCase, storeManager) as T
    }
}
