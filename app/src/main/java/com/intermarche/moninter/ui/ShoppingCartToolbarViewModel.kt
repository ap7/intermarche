package com.intermarche.moninter.ui

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.domain.cart.CartsState
import com.intermarche.moninter.domain.cart.CartsStateUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.CartSummaryUiState
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.ToolbarSearchUiState
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.safeGet
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class ShoppingCartToolbarViewModelFactory(
    private val storesManager: UserStoresManager,
    private val cartsStateUseCase: CartsStateUseCase,
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ShoppingCartToolbarViewModel(storesManager, cartsStateUseCase) as T
    }
}

class ShoppingCartToolbarViewModel(
    private val storesManager: UserStoresManager,
    private val cartsStateUseCase: CartsStateUseCase,
) : ViewModel(), DefaultLifecycleObserver {
    private val disposables = CompositeDisposable()
    private var updateCartsStateJob: Job? = null
    private val _cartSummaryState = MutableStateFlow(CartSummaryUiState())
    val cartSummaryUiState: StateFlow<CartSummaryUiState> = _cartSummaryState

    val searchClicked = MutableLiveData<SearchType>()

    private val _searchUiStateFlow = MutableStateFlow(ToolbarSearchUiState())
    val searchUiStateFlow: StateFlow<ToolbarSearchUiState> = _searchUiStateFlow

    fun onSearchClicked() {
        searchUiStateFlow.value.type?.let {
            searchClicked.value = it
        }
    }

    fun onScanClicked() {
        searchClicked.value = SCAN_ONLY
    }

    fun setUpSearchToolbar(isExpanded: Boolean = false, isEnabled: Boolean = true) {
        _searchUiStateFlow.update { it.copy(isExpanded = isExpanded, isEnabled = isEnabled) }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        updateToolbar()
    }

    fun updateToolbar() {
        updateCartsStateJob = viewModelScope.launch {
            cartsStateUseCase.cartsState.map { it.toUiModel() }.onEach { model ->
                _cartSummaryState.update { model }
            }.launchIn(viewModelScope)
        }

        disposables += observeSearchAvailability().subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ response ->
                response.safeGet()?.let { type ->
                    _searchUiStateFlow.update { it.copy(type = type) }
                }
            }, { error ->
                Timber.w(error)
            })
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        clearDisposables()
        updateCartsStateJob?.cancel()
        updateCartsStateJob = null
    }

    private fun clearDisposables() {
        disposables.clear()
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

    private fun observeSearchAvailability() = observeSearchType(storesManager)
}

fun CartsState.toUiModel(): CartSummaryUiState {
    return when (this) {
        is CartsState.EmptyCart -> CartSummaryUiState()
        is CartsState.UnavailableCart -> CartSummaryUiState(cartIcon = drawable.ic_cart_summary_unavailable)
        is CartsState.FilledCart -> CartSummaryUiState(
            amount = PriceFormatter.itmPriceFormat(price = balance),
            badgeText = "$itemsCount",
        )
    }
}
