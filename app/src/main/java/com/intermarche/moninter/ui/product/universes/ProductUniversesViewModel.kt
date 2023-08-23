package com.intermarche.moninter.ui.product.universes

import androidx.annotation.StringRes
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_PROMO_ID
import com.intermarche.moninter.domain.dynamicui.DynamicUiType
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.StoreStatusExceptionResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.SuccessResult
import com.intermarche.moninter.domain.product.category.NEWS_SHOP_IDS
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.product.universes.view.UniverseItemViewHolder
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

@Suppress("UNCHECKED_CAST")
class ProductUniversesViewModelFactory(
    private val getUniverses: GetUniversesUseCase,
    private val getDynamicUiUseCase: GetDynamicUiUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProductUniversesViewModel(
            getUniverses,
            getDynamicUiUseCase,
        ) as T
    }
}

class ProductUniversesViewModel(
    private val getUniverses: GetUniversesUseCase,
    private val getDynamicUiUseCase: GetDynamicUiUseCase,
) : ViewModel(), DefaultLifecycleObserver {
    companion object {
        const val NUMBER_OF_UNMISSABLE = 4
    }

    private val universeSubscription = CompositeDisposable()
    val onFailedToRefresh: EmptyLiveEvent = EmptyLiveEvent()
    val handleStoreStatus: LiveEvent<StoreStatusException> = LiveEvent()
    private var isRequestOngoing: Boolean = false

    private val _state: MutableStateFlow<UniversesListViewState> =
        MutableStateFlow(UniversesListViewState.Init)
    val state: StateFlow<UniversesListViewState> = _state
    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        observeCategories()
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        universeSubscription.clear()
        isRequestOngoing = false
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        observeCategories()
    }

    fun observeCategories(forceLoad: Boolean = false) {
        if (isRequestOngoing) return
        universeSubscription.clear()
        universeSubscription += getUniverses.execute(forceLoad = forceLoad)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                isRequestOngoing = true
                when (val currentState = _state.value) {
                    is UniversesListViewState.EmptyState -> {
                        _state.update {
                            currentState.copy(true)
                        }
                    }
                    is UniversesListViewState.ListState -> {
                        _state.update {
                            currentState.copy(isLoading = true)
                        }
                    }
                    UniversesListViewState.Init -> {
                        // Nothing to do
                    }
                    UniversesListViewState.NoEcommerce -> {
                        // Nothing to do
                    }
                    is UniversesListViewState.SplitListState -> {
                        _state.update {
                            currentState.copy(isLoading = true)
                        }
                    }
                }
            }
            .subscribe({
                when (it) {
                    NoEcommerceStoreResult -> {
                        _state.value = UniversesListViewState.NoEcommerce
                    }
                    is StoreStatusExceptionResult -> {
                        _state.value = UniversesListViewState.EmptyState(false)
                        handleStoreStatus.pushEvent(it.storeStatusException)
                    }
                    is SuccessResult -> {
                        universeSubscription += setupUniverse(it)
                    }
                }
                isRequestOngoing = false
            }, {
                _state.value = UniversesListViewState.EmptyState(false)
                isRequestOngoing = false
            })
    }

    @Suppress("LongMethod")
    private fun setupUniverse(successResult: SuccessResult): Disposable {
        return Observable.just(successResult)
            .map { (shop, categories, failedToRefresh) ->

                val mutableList = mutableListOf<UniverseItemViewHolder>()
                if (shop != null) {
                    mutableList.add(
                        UniverseItemViewHolder(
                            name = shop.title,
                            productCategory = null,
                            imageRes = R.drawable.bg_rayon_promo_grille,
                            dynamicUiId = DYNAMIC_UI_PROMO_ID,
                            isBold = true,
                            textColor = ItmColors.defaultTextColor,
                            showHighLightText = true,
                        ),
                    )
                }

                mutableList.addAll(
                    categories.map { productCategory ->
                        UniverseItemViewHolder(
                            name = productCategory.name,
                            imageUrl = productCategory.imageSquareUrl,
                            productCategory = productCategory,
                            dynamicUiId = productCategory.id.toString(),
                            isBold = productCategory.shopId in NEWS_SHOP_IDS,
                        )
                    },
                )
                Pair(mutableList.toList(), failedToRefresh)
            }
            .flatMap { result ->
                Observable.fromIterable(result.first)
                    .concatMap { universeItemViewHolder ->
                        getDynamicUiUseCase.getCategoryDynamicUi(
                            universeItemViewHolder.dynamicUiId,
                            DynamicUiType.RAYON,
                        )
                            .map { optional ->
                                universeItemViewHolder.copy(dynamicUiItem = optional.safeGet())
                            }.toObservable()
                    }.toList().toObservable()
                    .map {
                        Pair(it.toList().filterNotNull(), result.second)
                    }
            }.map {
                if (it.first.isEmpty()) {
                    Pair(UniversesListViewState.EmptyState(false), it.second)
                } else {
                    if (FeatureFlippingConfig.isSplitedUniversEnabled()) {
                        val mutableMap: MutableMap<UniversesItemType, List<UniverseItemViewHolder>> =
                            mutableMapOf()
                        mutableMap[UniversesItemType.Unmissable] =
                            it.first.take(NUMBER_OF_UNMISSABLE)
                        mutableMap[UniversesItemType.Universes] =
                            it.first.drop(NUMBER_OF_UNMISSABLE)
                        Pair(UniversesListViewState.SplitListState(false, mutableMap), it.second)
                    } else {
                        Pair(UniversesListViewState.ListState(false, it.first), it.second)
                    }
                }
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    _state.value = it.first
                    if (it.second) {
                        onFailedToRefresh.pushEvent()
                    }
                },
                {
                    when (it) {
                        is NotECommerceStoreException ->
                            _state.value =
                                UniversesListViewState.NoEcommerce
                        is StoreStatusException -> {
                            _state.value = UniversesListViewState.EmptyState(false)
                            handleStoreStatus.pushEvent(it)
                        }
                        else -> onFailedToRefresh.pushEvent()
                    }
                },
            )
    }

    override fun onCleared() {
        universeSubscription.clear()
        super.onCleared()
    }
}

enum class UniversesItemType(@StringRes val title: Int) {
    Unmissable(title = R.string.universes_unmissables_items_header),
    Universes(R.string.universes_items_header),
}
