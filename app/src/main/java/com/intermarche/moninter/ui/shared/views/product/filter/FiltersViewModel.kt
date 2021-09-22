package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class FiltersViewModel(
): ViewModel() {
    private var availableFilters = emptyList<Query.Filter>()
    private var expandedGroups = mutableMapOf<Query.Filter.Type?, Boolean>()
    private var currentSort = Sort.DEFAULT

    sealed class Action {
        data class Init(val parentViewModel: BaseViewModelProductList): Action()
        object ClearFilters: Action()
        object ShowProducts: Action()
        object Back: Action()
        data class ToggleFilter(val item: ChipsModel): Action()
        data class ExpandGroup(val group: ChipsGroupModel): Action()
        object Retry: Action()
    }

    sealed class State(open val filters: List<ChipsGroupModel>, open val hasSelectedFilter: Boolean) {
        object Init : State(emptyList(), hasSelectedFilter = false)
        data class Loading(
            override val filters: List<ChipsGroupModel>
                ) : State(filters = filters, hasSelectedFilter = false)
        data class Ready(
            override val filters: List<ChipsGroupModel>,
            override val hasSelectedFilter: Boolean,
            val productCount: Int): State(filters = filters, hasSelectedFilter = hasSelectedFilter)
        data class Error(val message: String): State(emptyList(), false)
    }

    sealed class SingleEvent {
        object Close: SingleEvent()
    }

    private val _state = MutableLiveData<State>(State.Init)
    val state: LiveData<State> = _state

    val singleEvent = LiveEvent<SingleEvent>()

    lateinit var parentViewModel: BaseViewModelProductList

    fun submitAction(userAction: Action) {
        if (userAction is Action.Back) {
            singleEvent.pushEvent(SingleEvent.Close)
        }
        val currentState = state.value
        when(currentState) {
            is State.Init -> when (userAction) {
                is Action.Init -> {
                    compositeDisposable += actionInit(userAction.parentViewModel)
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe { _state.value = it }
                }
                else -> { _state.value = State.Error("Internal error") }
            }
            is State.Loading -> when (userAction) {
                is Action.ToggleFilter -> {
                    // Do nothing, we may get there if user tap quickly on many filters.
                }
                else -> {
                    _state.value = State.Error("Internal error")
                }
            }
            is State.Ready -> {
                when (userAction) {
                    is Action.ToggleFilter -> {
                        when (val item = userAction.item) {
                            is SortChipsModel -> {
                                if (item.state != ChipsState.SELECTED) {
                                    currentSort = item.sort
                                    parentViewModel.setSort(item.sort)
                                }
                            }
                            is FilterChipsModel -> toggleFilter(item)
                        }
                    }
                    is Action.ExpandGroup -> {
                        toggleExpanded(userAction.group)
                        _state.value = currentState.copy(filters = buildFilters())
                    }

                    is Action.ClearFilters -> {
                        parentViewModel.clearFilters()
                    }

                    is Action.ShowProducts -> {
                        singleEvent.pushEvent(SingleEvent.Close)
                    }

                    else -> { _state.value = State.Error("Internal error") }
                }
            }
            is State.Error -> when (userAction) {
                is Action.Retry -> {
                    parentViewModel.retry()
                }
                else -> { _state.value = State.Error("Internal error") }
            }
        }
    }


    private val compositeDisposable = CompositeDisposable()
    private fun actionInit(parentViewModel: BaseViewModelProductList): Observable<State> {
        this.parentViewModel = parentViewModel
        return parentViewModel.productList
            .map {
                when {
                    it.success -> {
                        val productListResult = it.asSuccess().data
                        this.availableFilters = productListResult.availableFilters
                        State.Ready(
                            filters = buildFilters(),
                            hasSelectedFilter = parentViewModel.selectedFilters.isNotEmpty(),
                            productCount = productListResult.totalProductCount
                        )
                    }
                    it.loading -> State.Loading(_state.value?.filters?: emptyList())
                    it.error -> State.Error(it.asError().throwable.message ?: "")
                    else -> State.Error("")
                }
            }
    }

    override fun onCleared() {
        compositeDisposable.dispose()
        super.onCleared()

    }

    private fun buildFilters(): List<ChipsGroupModel> {
        val mutableListFilterGroupViewModel = mutableListOf<ChipsGroupModel>()
        val sortGroup = ChipsGroupModel(
                getStringI18N(R.string.productsfilters_sort_title),
                null,
                expanded = expandedGroups[null] ?: false,
                filters = listOf(Sort.DEFAULT,
                        Sort.PRICE_ASCENDING, Sort.PRICE_DESCENDING,
                        Sort.PRICE_PER_KILO_ASCENDING, Sort.PRICE_PER_KILO_DESCENDING).map {
                    SortChipsModel(it, it.toLabel(),
                            if (it == currentSort) ChipsState.SELECTED else ChipsState.ENABLED)
                }.sortedBy { filterViewModel -> filterViewModel.state.order }
        )
        mutableListFilterGroupViewModel.add(sortGroup)
        val filtersGroup = parentViewModel.allFilters?.groupBy { it.type }?.map { entry ->
            val filters = entry.value.map { filter ->
                val stateChips: ChipsState = when {
                    filter.productCount == 0 -> ChipsState.DISABLED
                    filter in parentViewModel.selectedFilters -> ChipsState.SELECTED
                    else -> ChipsState.ENABLED
                }
                FilterChipsModel(
                    filter,
                    if (stateChips == ChipsState.DISABLED) filter.name
                    else getStringI18N(R.string.productsfilters_filter_label, filter.name, filter.productCount),
                    state = stateChips)
                }.sortedBy { filterViewModel -> filterViewModel.state.order }

            ChipsGroupModel(
                label = getStringI18N(entry.key.toName(parentViewModel.modeFilter)),
                expanded = expandedGroups[entry.key] ?: false,
                filters = filters,
                type = entry.key)
        }
        mutableListFilterGroupViewModel.addAll(filtersGroup?: emptyList())
        return mutableListFilterGroupViewModel.toList()
    }

    private fun toggleFilter(item: FilterChipsModel) {
        parentViewModel.toggleFilter(item.filter, item.state == ChipsState.ENABLED)
    }

    private fun toggleExpanded(group: ChipsGroupModel) {
        expandedGroups[group.type] = !group.expanded
    }
}

data class ChipsGroupModel(
    val label: String,
    val type: Query.Filter.Type?,
    val expanded: Boolean,
    val filters: List<ChipsModel>
)

abstract class ChipsModel(val label: String, val state: ChipsState)

class FilterChipsModel(
        val filter: Query.Filter,
        label: String,
        state: ChipsState
    ): ChipsModel(label, state)

class SortChipsModel(
    val sort: Sort,
    label: String,
    state: ChipsState
): ChipsModel(label, state)


enum class ChipsState(val order :Int) {
    ENABLED(1), DISABLED(2), SELECTED(0)
}

fun Sort.toLabel() = getStringI18N(when(this) {
    Sort.DEFAULT -> R.string.productsfilters_sort_default
    Sort.PRICE_ASCENDING -> R.string.productsfilters_sort_price_asc
    Sort.PRICE_DESCENDING -> R.string.productsfilters_sort_price_desc
    Sort.PRICE_PER_KILO_ASCENDING -> R.string.productsfilters_sort_price_cap_asc
    Sort.PRICE_PER_KILO_DESCENDING -> R.string.productsfilters_sort_price_cap_desc
})

