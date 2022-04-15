package com.intermarche.moninter.ui.mkpSellerInfo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.mkpSellerInfo.GetMkpSellerInfoUseCase
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import kotlinx.coroutines.launch

class MkpSellerInfoViewModel(
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase,
) : ViewModel() {

    private val _state: MutableLiveData<MkpSellerInfoState> = MutableLiveData(MkpSellerInfoState())
    val state: LiveData<MkpSellerInfoState> = _state

    fun getMkpSellerInfo(sellerId: String) {
        viewModelScope.launch {
            _state.value = MkpSellerInfoState(isLoading = true)
            getMkpSellerInfoUseCase.getMkpSellerInfo(sellerId)
                .onSuccess {
                    _state.value =
                        MkpSellerInfoState(
                            isLoading = false,
                            it,
                            null
                        )
                }.onFailure {
                    _state.value =
                        MkpSellerInfoState(
                            isLoading = false,
                            null,
                            it.toCommonErrorStringRes()
                        )
                }
        }
    }
}

@Suppress("UNCHECKED_CAST")
class MkpSellerInfoViewModelFactory(
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpSellerInfoViewModel(getMkpSellerInfoUseCase) as T
    }
}
