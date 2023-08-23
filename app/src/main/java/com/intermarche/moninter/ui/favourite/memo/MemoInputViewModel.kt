package com.intermarche.moninter.ui.favourite.memo

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.AutoCompleteUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModel
import com.intermarche.moninter.ui.search.SearchSuggestionPropositionsViewHolder
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.concurrent.TimeUnit

class MemoInputViewModelFactory(
    private val autoCompleteUseCase: AutoCompleteUseCase,
    private val storesManager: UserStoresManager,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MemoInputViewModel(autoCompleteUseCase, storesManager) as T
    }
}

class MemoInputViewModel(
    private val autoCompleteUseCase: AutoCompleteUseCase,
    private val storesManager: UserStoresManager,
) : ViewModel() {
    private var currentStoreId: String? = null

    private val _state = MutableLiveData<State>()
    val state: LiveData<State> = _state

    private val _event = MutableLiveData<UserEvent>()
    val event: LiveData<UserEvent> = _event

    val compositeDisposable = CompositeDisposable()

    private val currentTermsBehavior = BehaviorSubject.createDefault<String>("")

    fun getDecorations(context: Context): Collection<RecyclerView.ItemDecoration> = listOf(
        DividerItemDecoration(context, RecyclerView.VERTICAL).apply {
            ContextCompat.getDrawable(context, R.drawable.recyclerview_memo_horizontal_divider)
                ?.let {
                    setDrawable(it)
                }
        },
    )

    init {
        compositeDisposable += currentTermsBehavior
            .debounce(
                ProductSearchAutocompleteViewModel.debounceAutoComplete,
                TimeUnit.MILLISECONDS,
            )
            .subscribe({ keyWord ->
                if (keyWord.length > 2) {
                    compositeDisposable += observerStoreId()
                        .flatMap { storeId ->
                            autoCompleteUseCase.execute(storeId = storeId, keyWord = keyWord)
                        }
                        .map { results ->
                            results.map {
                                SearchSuggestionPropositionsViewHolder(
                                    suggestion = it,
                                    searchTerm = keyWord,
                                    onChoose = ::onChooseProposition,
                                )
                            }
                        }
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .doOnSubscribe {
                            _state.postValue(
                                State.Loading(
                                    _state.value?.suggestionsLoaded
                                        ?: emptyList(),
                                ),
                            )
                        }.subscribe({
                            _state.value = State.SuggestionsState(it)
                        }, {
                            Timber.e(it.toString())
                            _state.value = State.SuggestionsState(
                                _state.value?.suggestionsLoaded
                                    ?: emptyList(),
                            )
                        })
                }
            }, {
            })
    }

    fun dispatchUserIntent(userIntent: UserIntent) {
        when (userIntent) {
            is UserIntent.AutoComlepteRequest -> {
                dispatchKeyWord(keyword = userIntent.keyword)
            }
        }
    }

    private fun observerStoreId(): Single<String> {
        return if (currentStoreId != null) {
            Single.just(currentStoreId)
        } else {
            storesManager.getStoreOrError()
                .map {
                    currentStoreId = it.id
                    it.id
                }
        }
    }

    private fun dispatchKeyWord(keyword: String) {
        currentTermsBehavior.onNext(keyword)
    }

    private fun onChooseProposition(suggestion: String) {
        _event.value = UserEvent.ClickAutoComlepteItem(suggestion)
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }

    sealed class State(
        val isLoading: Boolean,
        open val suggestionsLoaded: List<SearchSuggestionPropositionsViewHolder>,
    ) {
        data class Loading(
            override val suggestionsLoaded: List<SearchSuggestionPropositionsViewHolder>,
        ) :
            State(isLoading = true, suggestionsLoaded = suggestionsLoaded)

        data class SuggestionsState(
            override val suggestionsLoaded: List<SearchSuggestionPropositionsViewHolder>,
        ) :
            State(isLoading = false, suggestionsLoaded = suggestionsLoaded)

        object Empty : State(false, emptyList())
    }

    sealed class UserIntent {
        data class AutoComlepteRequest(val keyword: String) : UserIntent()
    }

    sealed class UserEvent {
        data class ClickAutoComlepteItem(val text: String) : UserEvent()
    }
}
