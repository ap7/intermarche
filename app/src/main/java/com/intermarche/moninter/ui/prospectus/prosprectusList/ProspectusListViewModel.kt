package com.intermarche.moninter.ui.prospectus.prosprectusList

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.home.toUiHomeProspectus
import com.intermarche.moninter.ui.toState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class ProspectusListViewModel(
    private val useCase: ProspectusProviderUseCase,
    private val storeManager: UserStoresManager,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), DefaultLifecycleObserver {

    private var reload = MutableSharedFlow<Boolean>()
    val state: StateFlow<State<ProspectusGridUiState>> = reload.map { forceLoad ->
        val store = storeManager.getStoreOrError().await()
        ProspectusGridUiState(
            useCase.getHomeProspectuses(store.id, forceLoad).getOrThrow()
                .map { it.toUiHomeProspectus() }
        ).toState()
    }.catch {
        emit(it.toState())
    }.flowOn(backgroundDispatcher)
        .stateIn(viewModelScope, SharingStarted.Eagerly, State.Loading(null))

    fun reloadProspectus() {
        viewModelScope.launch {
            reload.emit(true)
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        viewModelScope.launch {
            reload.emit(false)
        }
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

data class ProspectusGridUiState(
    val uiHomeProspectusList: List<UiHomeProspectus>
)
