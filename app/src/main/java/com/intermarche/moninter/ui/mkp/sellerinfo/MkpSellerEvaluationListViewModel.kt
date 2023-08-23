package com.intermarche.moninter.ui.mkp.sellerinfo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerEvaluationsUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluation
import kotlinx.coroutines.launch

class MkpSellerEvaluationListViewModelFactoryBuilder(
    val getMkpSellerEvaluationsUseCase: GetMkpSellerEvaluationsUseCase,
) {
    fun buildFactory(sellerId: String): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MkpSellerEvaluationListViewModel(
                    sellerId,
                    getMkpSellerEvaluationsUseCase,
                ) as T
            }
        }
    }
}

class MkpSellerEvaluationListViewModel(
    val sellerId: String,
    private val getMkpSellerEvaluationsUseCase: GetMkpSellerEvaluationsUseCase,
) : ViewModel() {
    private val _state: MutableLiveData<MkpSellerEvaluationListState> = MutableLiveData(
        MkpSellerEvaluationListState.Init,
    )
    val state: LiveData<MkpSellerEvaluationListState> = _state

    private var lastPage: Int = 0
    private var evaluationLoaded = 0
    private var totalCount = 0

    init {
        loadEvaluation()
    }

    fun loadEvaluation() {
        if (state.value?.allEvaluationLoaded == true) return
        viewModelScope.launch {
            if (_state.value != MkpSellerEvaluationListState.Init) {
                _state.value = MkpSellerEvaluationListState.Loading(
                    reviews = _state.value?.evaluations ?: emptyList(),
                )
            }
            getMkpSellerEvaluationsUseCase.getMkpSellerEvaluations(
                sellerId = sellerId,
                lastPage,
            )
                .onSuccess {
                    val lastEvaluation = _state.value?.evaluations ?: emptyList()
                    evaluationLoaded += it.pageCount
                    _state.value =
                        if (it.evaluations.isEmpty() && lastEvaluation.isEmpty()) {
                            MkpSellerEvaluationListState.EmptyState
                        } else {
                            MkpSellerEvaluationListState.ReviewList(
                                reviews = lastEvaluation + it.evaluations,
                                allLoaded = evaluationLoaded == it.totalCount || it.evaluations.isEmpty(),
                            )
                        }
                    lastPage += 1
                    totalCount = it.totalCount
                }.onFailure {
                    val lastEvaluation = _state.value?.evaluations ?: emptyList()
                    _state.value = MkpSellerEvaluationListState.Error(it, lastEvaluation)
                }
        }
    }
}

sealed class MkpSellerEvaluationListState(
    val evaluations: List<MkpSellerEvaluation> = emptyList(),
    val isLoading: Boolean,
    val error: Throwable? = null,
    val allEvaluationLoaded: Boolean = false,
) {
    object Init : MkpSellerEvaluationListState(isLoading = true)

    data class Loading(val reviews: List<MkpSellerEvaluation>) :
        MkpSellerEvaluationListState(evaluations = reviews, true, null, false)

    object EmptyState : MkpSellerEvaluationListState(
        emptyList(),
        false,
        null,
        true,
    )

    data class ReviewList(val reviews: List<MkpSellerEvaluation>, val allLoaded: Boolean) :
        MkpSellerEvaluationListState(reviews, false, null, allLoaded)

    data class Error(val throwable: Throwable, val reviews: List<MkpSellerEvaluation>) :
        MkpSellerEvaluationListState(reviews, isLoading = false, throwable)
}
