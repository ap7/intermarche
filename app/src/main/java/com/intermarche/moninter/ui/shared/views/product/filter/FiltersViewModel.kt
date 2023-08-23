package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.Sort.DEFAULT
import com.intermarche.moninter.domain.product.Sort.PRICE_ASCENDING
import com.intermarche.moninter.domain.product.Sort.PRICE_DESCENDING
import com.intermarche.moninter.domain.product.Sort.PRICE_PER_KILO_ASCENDING
import com.intermarche.moninter.domain.product.Sort.PRICE_PER_KILO_DESCENDING
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.FilterState.ENABLED
import com.intermarche.moninter.domain.product.search.Query.FilterState.SELECTED
import com.intermarche.moninter.domain.utils.RequestState
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FiltersViewModel(
    private val parentViewModel: FiltrableProductListUseCase,
    private val modeFilter: Mode,
    private val backgroundDispatech: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private var expandedGroups = mutableMapOf<FilterType?, Boolean>()

    companion object {
        const val FRANCE_ORIGIN_FILTER_ID = "513"
        const val LOCAL_PRODUCER_FILTER_ID = 34
    }

    sealed class Action {
        object Init : Action()
        object ClearFilters : Action()
        object ShowProducts : Action()
        object Back : Action()
        data class ToggleFilter(val item: ChipsModel) : Action()
        data class ExpandGroup(val group: ChipsGroupModel) : Action()
        object Retry : Action()
        data class FilterInfoAction(val filterInfo: FilterInfoViewModel) : Action()
    }

    sealed class State(
        open val filters: List<BaseFilterSortListItem>,
        open val hasSelectedFilter: Boolean,
    ) {
        object Init : State(emptyList(), hasSelectedFilter = false)
        data class Loading(
            override val filters: List<BaseFilterSortListItem>,
        ) : State(filters = filters, hasSelectedFilter = false)

        data class Ready(
            override val filters: List<BaseFilterSortListItem>,
            override val hasSelectedFilter: Boolean,
            val productCount: Int,
        ) : State(filters = filters, hasSelectedFilter = hasSelectedFilter)

        data class Error(val message: String) : State(emptyList(), false)
    }

    sealed class SingleEvent {
        object Close : SingleEvent()
        object TagSendFilterButtonPressed : SingleEvent()
        data class FilterInfoEvent(val filterInfo: FilterInfoViewModel) : SingleEvent()
    }

    private val _state = MutableLiveData<State>(State.Init)
    val state: LiveData<State> = _state

    val singleEvent = LiveEvent<SingleEvent>()

    fun submitAction(userAction: Action) {
        if (userAction is Action.Back) {
            singleEvent.pushEvent(SingleEvent.Close)
        }
        when (val currentState = state.value) {
            is State.Init -> when (userAction) {
                is Action.Init -> {
                    parentViewModel.forceUpdate = false
                    compositeDisposable += actionInit()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe { _state.value = it }
                }
                else -> {
                    _state.value = State.Error("Internal error")
                }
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
                        parentViewModel.forceUpdate = true
                        when (val item = userAction.item) {
                            is SortChipsModel -> {
                                if (item.state != Query.FilterState.SELECTED) {
                                    parentViewModel.setSort(item.sort)
                                }
                            }
                            is FilterTypeDisplay -> toggleFilter(item)
                        }
                    }
                    is Action.ExpandGroup -> {
                        toggleExpanded(userAction.group)
                        viewModelScope.launch(backgroundDispatech) {
                            _state.postValue(
                                currentState.copy(filters = buildFilters(parentViewModel.filters)),
                            )
                        }
                    }

                    is Action.ClearFilters -> {
                        parentViewModel.forceUpdate = !parentViewModel.forceUpdate
                        compositeDisposable += parentViewModel.resetFilterAndSort()
                            .subscribeOn(ItmSchedulers.io())
                            .observeOn(ItmSchedulers.mainThread())
                            .subscribe({
                            }, {
                            })
                    }

                    is Action.ShowProducts -> {
                        singleEvent.pushEvent(SingleEvent.TagSendFilterButtonPressed)
                        singleEvent.pushEvent(SingleEvent.Close)
                    }
                    is Action.FilterInfoAction -> {
                        singleEvent.pushEvent(SingleEvent.FilterInfoEvent(userAction.filterInfo))
                    }

                    else -> {
                        _state.value = State.Error("Internal error")
                    }
                }
            }
            is State.Error -> when (userAction) {
                is Action.Retry -> {
                    compositeDisposable += parentViewModel.retry()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe()
                }
                else -> {
                    _state.value = State.Error("Internal error")
                }
            }
            null -> Unit
        }
    }

    private val compositeDisposable = CompositeDisposable()
    private fun actionInit(): Observable<State> {
        return parentViewModel.filtersState
            .map {
                when (it) {
                    is RequestState.Success -> {
                        val filtersResult = it.data
                        State.Ready(
                            filters = buildFilters(filtersResult.filters),
                            hasSelectedFilter = filtersResult.filters.any {
                                it.state == Query.FilterState.SELECTED
                            } ||
                                parentViewModel.currentSort != Sort.DEFAULT,
                            productCount = filtersResult.totalProductCount,
                        )
                    }
                    is RequestState.Loading -> State.Loading(
                        _state.value?.filters
                            ?: emptyList(),
                    )
                    is RequestState.Error -> State.Error(it.throwable.message ?: "")
                    else -> State.Error("")
                }
            }
    }

    override fun onCleared() {
        compositeDisposable.dispose()
        super.onCleared()
    }

    private fun buildOriginFranceFilter(filters: List<Query.Filter>): FilterSwitchViewModel? {
        return if (FeatureFlippingConfig.isOriginFranceEnabled()) {
            filters.firstOrNull {
                it.id == FRANCE_ORIGIN_FILTER_ID &&
                    it.type == FilterType.CRITERIA
            }?.let {
                FilterSwitchViewModel(
                    filter = it,
                    state = it.state,
                    label = getStringI18N(R.string.productsfilters_france_origin),
                )
            }
        } else {
            null
        }
    }

    private fun buildLocalProducerFilter(filters: List<Query.Filter>): FilterSwitchViewModel? {
        return filters.firstOrNull()?.let {
            FilterSwitchViewModel(
                filter = it,
                state = it.state,
                label = getStringI18N(R.string.productsfilters_local_producer),
                filterInfo = FilterInfoViewModel(
                    ctaTitle = R.string.productsfilters_local_producer_cta,
                    titleInfo = R.string.productsfilters_local_producer_title_info,
                    descriptionText = R.string.productsfilters_local_producer_desription_info,
                ),
            )
        }
    }

    @Suppress("LongMethod")
    private fun buildFilters(filters: List<Query.Filter>): List<BaseFilterSortListItem> {
        val mutableListFilterGroupViewModel = mutableListOf<BaseFilterSortListItem>()
        generateSortSection()?.let { mutableListFilterGroupViewModel.add(it) }
        val originFranceFilter = buildOriginFranceFilter(filters)
        val filtersWithoutOriginFrance = if (FeatureFlippingConfig.isOriginFranceEnabled()) {
            filters.filterNot {
                it.id == FRANCE_ORIGIN_FILTER_ID
            }
        } else {
            filters
        }
        val filtersGroup = filtersWithoutOriginFrance.groupBy { it.type }
            .mapNotNull { entry ->
                val entryKey = entry.key
                if (entryKey.isLocalProducer()) {
                    buildLocalProducerFilter(entry.value)
                } else {
                    val filtersModels = entry.value.map { filter ->
                        FilterChipsModel(
                            filter,
                            if (filter.state == Query.FilterState.DISABLED) {
                                filter.name
                            } else {
                                val filterProductCount = filter.productCount
                                if (filterProductCount != null) {
                                    getStringI18N(
                                        R.string.productsfilters_filter_label,
                                        filter.name,
                                        filterProductCount,
                                    )
                                } else {
                                    filter.name
                                }
                            },
                            // override state of filter in case of enabled only
                            state = when (filter.state) {
                                Query.FilterState.ENABLED -> {
                                    if (filter in parentViewModel.userSelectedFilters) {
                                        Query.FilterState.SELECTED
                                    } else {
                                        filter.state
                                    }
                                }
                                else -> filter.state
                            },
                        )
                    }.sortedBy { filterViewModel -> filterViewModel.state.order }

                    ChipsGroupModel(
                        label = entry.key.toName(modeFilter),
                        expanded = expandedGroups[entry.key] ?: false,
                        filters = filtersModels,
                        type = entry.key,
                    )
                }
            }
        mutableListFilterGroupViewModel.addAll(filtersGroup)
        if (originFranceFilter != null) {
            mutableListFilterGroupViewModel.add(originFranceFilter)
        }
        if (parentViewModel is BaseViewModelProductList && modeFilter.showItmOnlyProductFilter) {
            mutableListFilterGroupViewModel.add(
                OptinFilterViewModel(
                    label = getStringI18N(R.string.productsfilters_itm_only),
                    checked = parentViewModel.getOnlyItmProductOptin(),
                    onCheckAction = {
                        parentViewModel.toggleOnlyItmProductsOptin(it)
                    },
                ),
            )
        }
        return mutableListFilterGroupViewModel.toList()
    }

    /**
     * Select the appropriate sort criteria based on
     * the value of modeFilter.sortCriteria
     */
    private fun selectSortCriteria(): List<Sort> {
        return when (modeFilter.sortCriteria) {
            SortCriteria.ALL -> {
                listOf(
                    DEFAULT,
                    PRICE_ASCENDING,
                    PRICE_DESCENDING,
                    PRICE_PER_KILO_ASCENDING,
                    PRICE_PER_KILO_DESCENDING,
                )
            }
            SortCriteria.PRICE -> {
                listOf(
                    DEFAULT,
                    PRICE_ASCENDING,
                    PRICE_DESCENDING,
                )
            }
            SortCriteria.NONE -> {
                emptyList()
            }
        }
    }

    private fun generateSortSection(): ChipsGroupModel? =
        selectSortCriteria().takeIf {
            it.isNotEmpty()
        }?.let {
            ChipsGroupModel(
                getStringI18N(string.productsfilters_sort_title),
                type = null,
                expanded = expandedGroups[null] ?: false,
                filters = it.map {
                    SortChipsModel(
                        it,
                        it.toLabel(),
                        if (it == parentViewModel.currentSort) {
                            SELECTED
                        } else {
                            ENABLED
                        },
                    )
                }.sortedBy { filterViewModel -> filterViewModel.state.order },
            )
        }

    private fun toggleFilter(item: FilterTypeDisplay) {
        compositeDisposable += parentViewModel.toggleFilter(item.filter)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe()
    }

    private fun toggleExpanded(group: ChipsGroupModel) {
        expandedGroups[group.type] = !group.expanded
    }
}

fun FilterType.isLocalProducer(): Boolean {
    return this is FilterType.CustomType &&
        this.id == FiltersViewModel.LOCAL_PRODUCER_FILTER_ID &&
        this.parentType == 2
}

class FiltersViewModelFactory(
    private val filtrableProductListUseCase: FiltrableProductListUseCase,
    private val mode: Mode,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FiltersViewModel(filtrableProductListUseCase, mode) as T
    }
}

interface BaseFilterSortListItem

data class ChipsGroupModel(
    val label: String,
    val type: FilterType?,
    val expanded: Boolean,
    val filters: List<ChipsModel>,
) : BaseFilterSortListItem

sealed class FilterTypeDisplay(
    open val filter: Query.Filter,
    label: String,
    state: Query.FilterState = filter.state,
) : ChipsModel(label = label, state = state)

data class FilterSwitchViewModel(
    override val filter: Query.Filter,
    override val label: String,
    override val state: Query.FilterState = filter.state,
    val filterInfo: FilterInfoViewModel? = null,
) : BaseFilterSortListItem, FilterTypeDisplay(label = label, state = state, filter = filter)

data class FilterInfoViewModel(
    @StringRes val ctaTitle: Int,
    @StringRes val titleInfo: Int,
    @StringRes val descriptionText: Int,
)

data class OptinFilterViewModel(
    val label: String,
    val checked: Boolean,
    val onCheckAction: (checked: Boolean) -> Unit,
) : BaseFilterSortListItem

open class ChipsModel(open val label: String, open val state: Query.FilterState)

data class FilterChipsModel(
    override val filter: Query.Filter,
    override val label: String,
    override val state: Query.FilterState = filter.state,
) : FilterTypeDisplay(label = label, state = state, filter = filter)

data class SortChipsModel(
    val sort: Sort,
    override val label: String,
    override val state: Query.FilterState,
) : ChipsModel(label, state)

fun Sort.toLabel() = getStringI18N(
    when (this) {
        Sort.DEFAULT -> R.string.productsfilters_sort_default
        Sort.PRICE_ASCENDING -> R.string.productsfilters_sort_price_asc
        Sort.PRICE_DESCENDING -> R.string.productsfilters_sort_price_desc
        Sort.PRICE_PER_KILO_ASCENDING -> R.string.productsfilters_sort_price_cap_asc
        Sort.PRICE_PER_KILO_DESCENDING -> R.string.productsfilters_sort_price_cap_desc
    },
)
