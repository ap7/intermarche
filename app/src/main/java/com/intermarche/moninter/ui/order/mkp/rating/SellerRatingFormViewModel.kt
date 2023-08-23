package com.intermarche.moninter.ui.order.mkp.rating

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.order.marketplace.rating.MkpSellerRatingUseCase
import com.intermarche.moninter.domain.order.marketplace.rating.RatingAlreadyExistsException
import com.intermarche.moninter.domain.order.marketplace.rating.RatingToSend
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class SellerRatingFormViewModel(
    private val orderId: String,
    private val mkpSellerRatingUseCase: MkpSellerRatingUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _formUiState = MutableStateFlow(UiRatingFormState())
    val formUiState: StateFlow<UiRatingFormState> = _formUiState

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    init {
        fetchForm()
    }

    fun fetchForm() {
        _formUiState.update {
            it.copy(
                ratingFormList = null,
                error = null,
                isLoading = true,
            )
        }
        viewModelScope.launch(backgroundDispatcher) {
            mkpSellerRatingUseCase.fetchRatingForm()
                .onSuccess { list ->
                    val mappedList = list.map {
                        UiRatingSubject(
                            it.code,
                            it.label,
                            it.type,
                        )
                    }
                    _formUiState.update {
                        it.copy(
                            ratingFormList = mappedList,
                            isLoading = false,
                            error = null,
                        )
                    }
                }
                .onFailure { throwable ->
                    Timber.e(throwable)
                    _formUiState.update {
                        it.copy(
                            ratingFormList = null,
                            isLoading = false,
                            error = throwable,
                        )
                    }
                }
        }
    }

    fun updateGlobalRating(rating: Float) {
        _formUiState.update {
            it.copy(
                globalRating = rating.toInt(),
            )
        }
    }

    fun updateFormSubjectRating(uiRatingSubject: UiRatingSubject) {
        val ratingsFormList = _formUiState.value.ratingFormList?.map {
            val subject = if (it.code == uiRatingSubject.code) uiRatingSubject else it
            subject
        }
        _formUiState.update {
            it.copy(
                ratingFormList = ratingsFormList,
            )
        }
    }

    fun sendRating() {
        viewModelScope.launch(backgroundDispatcher) {
            _formUiState.update { state ->
                state.copy(
                    isValidationLoading = true,
                )
            }
            val request = prepareRequest()
            request?.let {
                mkpSellerRatingUseCase.rateSeller(
                    orderId,
                    it,
                ).onSuccess {
                    _formUiState.update { state ->
                        state.copy(
                            isValidationLoading = false,
                        )
                    }
                    _singleEvent.emit(SingleEvent.FinishWithSuccess)
                }.onFailure { throwable ->
                    Timber.e(throwable)
                    _formUiState.update { state ->
                        state.copy(
                            isValidationLoading = false,
                        )
                    }
                    if (throwable is RatingAlreadyExistsException) {
                        _singleEvent.emit(SingleEvent.FinishWithSuccess)
                    } else {
                        _singleEvent.emit(SingleEvent.ShowValidationError)
                    }
                }
            } ?: kotlin.run {
                _formUiState.update {
                    it.copy(
                        isValidationLoading = false,
                    )
                }
                _singleEvent.emit(SingleEvent.ShowValidationError)
            }
        }
    }

    private fun prepareRequest(): RatingToSend? {
        val state = _formUiState.value
        val responseList = mutableListOf<RatingToSend.FormResponse>()
        state.ratingFormList?.map {
            it.chosenValue?.let { value ->
                responseList.add(
                    RatingToSend.FormResponse(
                        code = it.code,
                        response = value,
                    ),
                )
            } ?: return null
        }
        return state.globalRating?.let {
            RatingToSend(it, responseList)
        }
    }

    @Keep
    sealed class SingleEvent {
        @Keep
        object FinishWithSuccess : SingleEvent()

        @Keep
        object ShowValidationError : SingleEvent()
    }
}

class SellerRatingFormViewModelFactory @AssistedInject constructor(
    @Assisted private val orderId: String,
    private val mkpSellerRatingUseCase: MkpSellerRatingUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SellerRatingFormViewModel(orderId, mkpSellerRatingUseCase) as T
    }
}

@AssistedFactory
interface SellerRatingFormViewModelFactoryProvider {
    fun create(orderId: String): SellerRatingFormViewModelFactory
}
