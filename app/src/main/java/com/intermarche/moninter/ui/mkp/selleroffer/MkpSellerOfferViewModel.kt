package com.intermarche.moninter.ui.mkp.selleroffer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerInfoUseCase
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow<State<MkpSellerOfferState>>(loading())
    val state: StateFlow<State<MkpSellerOfferState>> = _state
    private var fetchSellerInfoJob: Job? = null

    init { getSellerInfo() }

    private fun getSellerInfo() {
        fetchSellerInfoJob?.cancel()
        fetchSellerInfoJob = viewModelScope.launch(backgroundDispatcher) {
            getMkpSellerInfoUseCase.getMkpSellerInfo(sellerId).map { item -> item.toSellerOfferUiData() }
                .onSuccess {
                    _state.value = State.Success(
                        MkpSellerOfferState(it)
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
    @Assisted private val sellerId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpSellerOfferViewModel(getMkpSellerInfoUseCase, sellerId = sellerId) as T
    }
}

@AssistedFactory
interface MkpSellerOfferViewModelFactoryProvider {
    fun create(sellerId: String): MkpSellerOfferViewModelFactory
}
