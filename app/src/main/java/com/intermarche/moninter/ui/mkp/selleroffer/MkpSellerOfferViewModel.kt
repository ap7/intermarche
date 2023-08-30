package com.intermarche.moninter.ui.mkp.selleroffer

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerInfoUseCase
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.RefineFABState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MkpSellerOfferViewModel(
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase,
    private val sellerId: String,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    tagContext: TagContext,
) : QuantityUpdateViewModel(
    quantityUpdateUseCase = quantityUpdateUseCase,
    tagContext = tagContext,
    backgroundDispatcher = backgroundDispatcher,
) {

    private val _state = MutableStateFlow<State<MkpSellerOfferState>>(loading())
    val state: StateFlow<State<MkpSellerOfferState>> = _state
    private var fetchSellerInfoJob: Job? = null

    val filtersFabState = MediatorLiveData<RefineFABState>()

    init {
        getSellerInfo()
    }

    private fun getSellerInfo() {
        fetchSellerInfoJob?.cancel()
        fetchSellerInfoJob = viewModelScope.launch(backgroundDispatcher) {
            getMkpSellerInfoUseCase.getMkpSellerInfo(sellerId)
                .map { item -> item.toSellerOfferUiData() }
                .onSuccess {
                    _state.value = State.Success(
                        MkpSellerOfferState(it),
                    )
                }.onFailure {
                    _state.value = State.Error(it)
                }
        }
    }

    fun retrySellerInfo() = getSellerInfo()
}

@Suppress("UNCHECKED_CAST")
class MkpSellerOfferViewModelFactory @AssistedInject constructor(
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagContext: TagContext,
    @Assisted private val sellerId: String,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpSellerOfferViewModel(
            getMkpSellerInfoUseCase = getMkpSellerInfoUseCase,
            sellerId = sellerId,
            quantityUpdateUseCase = quantityUpdateUseCase,
            tagContext = tagContext,
        ) as T
    }
}

@AssistedFactory
interface MkpSellerOfferViewModelFactoryProvider {
    fun create(sellerId: String): MkpSellerOfferViewModelFactory
}
