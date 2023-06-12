package com.intermarche.moninter.ui.store.details

import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.store.ChangeStoreManager
import com.intermarche.moninter.ui.store.ChangeStoreManagerImp
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_TYPE
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

@Suppress("LongParameterList")
class StoreDetailViewModel(
    val store: Store,
    val storeType: StoreType,
    private val mapper: StoreDetailUiMapper,
    private val localStoreRepository: UserLocalStoreRepository,
    private val locationSource: LocationSource,
    private val storesManager: UserStoresManager,
    private val userProfile: UserProfile,
    private val saveDriveStore: SaveUserDriveStoreInteractor,
    private val saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
    private val shoppingCart: ShoppingCart,
    private val usualProductsRepository: ProductSearchRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(),
    ChangeStoreManager by ChangeStoreManagerImp(
        userProfile,
        storesManager,
        shoppingCart,
        saveLoyaltyStore,
        saveDriveStore,
        usualProductsRepository
    ) {
    private val _state = MutableStateFlow(StoreDetailUiState(store))
    val state: StateFlow<StoreDetailUiState> = _state

    private val _event = MutableSharedFlow<StoreDetailUiEvent>()
    val event: SharedFlow<StoreDetailUiEvent> = _event

    private val _bottomSheetState = MutableSharedFlow<Boolean>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply {
        tryEmit(false)
    }
    val bottomSheetState: SharedFlow<Boolean> = _bottomSheetState

    init {
        viewModelScope.launch(backgroundDispatcher) {
            _state.update {
                it.copy(isLoading = true)
            }
            val isLocalStore = localStoreRepository.getLocalStore()?.let {
                it.id == store.id
            } ?: false
            val state = mapper.map(store)
            _state.update {
                state.copy(
                    isLoading = false,
                    canChangeStore = !isLocalStore
                )
            }
        }
    }

    fun getLastKnownLocation() {
        viewModelScope.launch(backgroundDispatcher) {
            val location = locationSource.getLastLocation().getOrNull()
            _event.emit(StoreDetailUiEvent.LastKnownLocationFetch(location))
        }
    }

    fun changeStore(force: Boolean) {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch(backgroundDispatcher) {
            runSuspendCatching {
                saveStore(store, storeType, force).await()
            }.onSuccess {
                _state.update { it.copy(isLoading = false) }
                _event.emit(StoreDetailUiEvent.ChangeStoreSuccess)
            }.onFailure {
                _state.update { it.copy(isLoading = false) }
                _event.emit(StoreDetailUiEvent.ChangeStoreFailure(it))
            }
        }
    }

    fun changeOpeningDaysBottomSheetState(isExpanded: Boolean) {
        viewModelScope.launch {
            _bottomSheetState.emit(isExpanded)
        }
    }
}

@Suppress("LongParameterList")
class StoreDetailViewModelFactory(
    private val mapper: StoreDetailUiMapper,
    private val localStoreRepository: UserLocalStoreRepository,
    private val locationSource: LocationSource,
    private val storesManager: UserStoresManager,
    private val userProfile: UserProfile,
    private val saveDriveStore: SaveUserDriveStoreInteractor,
    private val saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
    private val shoppingCart: ShoppingCart,
    private val usualProductsRepository: ProductSearchRepository
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val store = extras[DEFAULT_ARGS_KEY]?.parcelable<Store>(EXTRA_STORE)!!
        val storeType = StoreType.fromInt(
            extras[DEFAULT_ARGS_KEY]?.getInt(EXTRA_STORE_TYPE, StoreType.DRIVE.value)
                ?: StoreType.DRIVE.value
        )!!
        return StoreDetailViewModel(
            store, storeType, mapper, localStoreRepository, locationSource,
            storesManager,
            userProfile,
            saveDriveStore,
            saveLoyaltyStore,
            shoppingCart,
            usualProductsRepository
        ) as T
    }
}
