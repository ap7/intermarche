package com.intermarche.moninter.ui.mkp.sellerinfo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerEvaluationsUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerInfoUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluationResult
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerInfo
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoItemConst.NUMBER_OF_REVIEW_MAX
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class MkpSellerInfoViewModel(
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase,
    private val getMkpSellerEvaluationsUseCase: GetMkpSellerEvaluationsUseCase
) : ViewModel() {

    private val _state: MutableLiveData<MkpSellerInfoState> = MutableLiveData(MkpSellerInfoState())
    val state: LiveData<MkpSellerInfoState> = _state

    fun getMkpSellerInfo(sellerId: String) {
        viewModelScope.launch {
            _state.value = MkpSellerInfoState(isLoading = true)

            val infoJob = async {
                getMkpSellerInfoUseCase.getMkpSellerInfo(sellerId)
            }
            val evaluationsJob = async {
                getMkpSellerEvaluationsUseCase.getMkpSellerEvaluations(sellerId, 0).recover {
                    MkpSellerEvaluationResult(0, 0, emptyList())
                }
            }
            val result = listOf(infoJob, evaluationsJob).awaitAll()

            result.forEach {
                it.onSuccess { succes ->
                    when (succes) {
                        is MkpSellerInfo -> {
                            _state.value = _state.value?.copy(
                                isLoading = false,
                                mkpSellerInfo = succes,
                                error = null
                            )
                        }
                        is MkpSellerEvaluationResult -> {
                            _state.value = _state.value?.copy(
                                evaluationList = succes.evaluations.take(NUMBER_OF_REVIEW_MAX)
                            )
                        }
                    }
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
}

@Suppress("UNCHECKED_CAST")
class MkpSellerInfoViewModelFactory(
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase,
    private val getMkpSellerEvaluationsUseCase: GetMkpSellerEvaluationsUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpSellerInfoViewModel(getMkpSellerInfoUseCase, getMkpSellerEvaluationsUseCase) as T
    }
}
