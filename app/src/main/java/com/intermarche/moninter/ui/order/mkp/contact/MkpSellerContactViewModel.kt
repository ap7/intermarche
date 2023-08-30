package com.intermarche.moninter.ui.order.mkp.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.order.marketplace.contact.MkpSellerContactUseCases
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.order.mkp.contact.ui.MkpSellerContactUiMapper
import com.intermarche.moninter.ui.order.mkp.contact.ui.UiMkpSellerScreen
import com.intermarche.moninter.ui.toState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MkpSellerContactViewModel(
    private val orderId: String,
    private val useCases: MkpSellerContactUseCases,
    private val mapper: MkpSellerContactUiMapper,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val tagManager: TagManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow<State<UiMkpSellerScreen>>(loading())
    val uiState: StateFlow<State<UiMkpSellerScreen>> = _uiState

    init {
        fetchCommandDiscussion()
    }

    fun refresh() {
        val currentState = _uiState.value
        if (currentState is State.Success) {
            _uiState.update {
                currentState.copy(data = currentState.data.copy(isRefreshing = true))
            }
            fetchCommandDiscussion()
        } else {
            load()
        }
    }

    fun load() {
        _uiState.update { loading() }
        fetchCommandDiscussion()
    }

    private fun fetchCommandDiscussion() {
        viewModelScope.launch(backgroundDispatcher) {
            useCases.fetchUserDiscussionForOrder(orderId = orderId).onFailure { error ->
                tagManager.tagErrorFetchDiscussions()
                _uiState.update { error.toState() }
            }.onSuccess { discussions ->
                _uiState.update {
                    State.Success(
                        UiMkpSellerScreen(
                            discussions = discussions.filter { it.messages.isNotEmpty() }
                                .map { mapper.map(it) },
                        ),
                    )
                }
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
class MkpSellerContactViewModelFactory @AssistedInject constructor(
    @Assisted private val orderId: String,
    private val mkpSellerContactUseCases: MkpSellerContactUseCases,
    private val mapper: MkpSellerContactUiMapper,
    private val tagManager: TagManager,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpSellerContactViewModel(
            orderId = orderId,
            useCases = mkpSellerContactUseCases,
            mapper = mapper,
            tagManager = tagManager,
        ) as T
    }
}

@AssistedFactory
interface MkpSellerContactViewModelFactoryProvider {
    fun create(orderId: String): MkpSellerContactViewModelFactory
}
