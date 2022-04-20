package com.intermarche.moninter.ui.product.universes

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_PROMO_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.StoreStatusExceptionResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.SuccessResult
import com.intermarche.moninter.domain.product.category.GetUniversesWithPromoShopUseCase
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.NoEcommerceViewHolder
import com.intermarche.moninter.ui.product.universes.view.ListViewTypeChooserViewHolder
import com.intermarche.moninter.ui.product.universes.view.UniverseItemViewHolder
import com.intermarche.moninter.ui.product.universes.view.localGridImageResId
import com.intermarche.moninter.ui.product.universes.view.localImageResId
import com.intermarche.moninter.ui.utils.databinding.LayoutManagerTypes.GridLayoutManagerType
import com.intermarche.moninter.ui.utils.databinding.LayoutManagerTypes.LinearLayoutManagerType
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class ProductUniversesViewModelFactory(
    private val getUniverses: GetUniversesWithPromoShopUseCase,
    private val getDynamicUiUseCase: GetDynamicUiUseCase,
    private val storesManager: UserStoresManager,
    private val localPreferences: LocalPreferences,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProductUniversesViewModel(
            getUniverses,
            getDynamicUiUseCase,
            storesManager,
            localPreferences
        ) as T
    }
}

class ProductUniversesViewModel(
    private val getUniverses: GetUniversesWithPromoShopUseCase,
    private val getDynamicUiUseCase: GetDynamicUiUseCase,
    storesManager: UserStoresManager,
    private val localPreferences: LocalPreferences,
) : ViewModel() {

    var forceRefresh = false
    private val storeSubscription = CompositeDisposable()
    private val universeSubscription = CompositeDisposable()
    val isLoading: ObservableBoolean = ObservableBoolean(false)
    val changeStore: EmptyLiveEvent = EmptyLiveEvent()
    val onGalleryClick: EmptyLiveEvent = EmptyLiveEvent()
    val onProductCategoryClick: LiveEvent<ProductCategory> = LiveEvent()
    val onFaildToRefresh: EmptyLiveEvent = EmptyLiveEvent()
    val handelStoreStatus: LiveEvent<StoreStatusException> = LiveEvent()
    val noEcommerceViewHolder = NoEcommerceViewHolder(onChangeStoreClicked = {
        forceRefresh = true
        changeStore.pushEvent()
    })
    val models: ObservableArrayList<UniverseItemViewHolder> = ObservableArrayList()
    val empty: ObservableBoolean = ObservableBoolean(false)

    var viewTypeChooserModel = ObservableField<ListViewTypeChooserViewHolder>()
    private var isGridView = localPreferences.isGridDisplayChosen()

    init {
        storeSubscription += storesManager.getStoreOrError()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                initChangeViewSection(it.fullStoreName)
            }, {
                Timber.e(it)
                initChangeViewSection()
            })
    }

    private fun initChangeViewSection(pdvName: String? = null) {
        viewTypeChooserModel.set(
            ListViewTypeChooserViewHolder(
                pdvName
                    ?: "",
                isGrid = isGridView, onChange = { isGrid: Boolean ->
                    localPreferences.setShelvesDisplayChoice(isGrid)
                    isGridView = isGrid
                    val newModels = mutableListOf<UniverseItemViewHolder>()
                    newModels.addAll(models)
                    newModels.forEach { items ->
                        items.isGrid = isGridView
                        items.layout =
                            if (isGridView) R.layout.product_universes_grid_item else R.layout.product_universes_item
                    }
                    models.clear()
                    models.addAll(newModels)
                    getLayoutManagerForUniverses()
                }
            )
        )
    }

    fun observeCategories(forceLoad: Boolean = false) {
        isLoading.set(true)
        universeSubscription.clear()
        universeSubscription += getUniverses.execute(forceLoad = forceLoad)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                isLoading.set(true)
            }
            .subscribe({
                when (it) {
                    NoEcommerceStoreResult -> {
                        isLoading.set(false)
                        noEcommerceViewHolder.visible.set(true)
                    }
                    is StoreStatusExceptionResult -> {
                        isLoading.set(false)
                        noEcommerceViewHolder.visible.set(false)
                        handelStoreStatus.pushEvent(it.storeStatusException)
                    }
                    is SuccessResult -> {
                        universeSubscription += setupUniverse(it)
                    }
                }
            }, {
                isLoading.set(false)
            })
    }

    private fun setupUniverse(successResult: SuccessResult): Disposable {
        return Observable.just(successResult)
            .map { (shop, categories, failedToRefresh) ->

                val mutableList = mutableListOf<UniverseItemViewHolder>()
                if (shop != null) {
                    mutableList.add(
                        UniverseItemViewHolder(
                            name = shop.title,
                            productCategory = null,
                            isGrid = isGridView,
                            imagePlaceHolder = R.drawable.l_toutes_nos_promos,
                            imageGridPlaceHolder = R.drawable.bg_rayon_promo_grille,
                            imageUrl = shop.imageUrl,
                            dynamicUiId = DYNAMIC_UI_PROMO_ID,
                            onClick = {
                                onGalleryClick.pushEvent()
                            }
                        )
                    )
                }
                mutableList.addAll(
                    categories.map { productCategory ->
                        UniverseItemViewHolder(
                            name = productCategory.name,
                            imageUrl = productCategory.imageUrl,
                            gridImageUrl = productCategory.gridImageUrl,
                            imagePlaceHolder = productCategory.localImageResId,
                            imageGridPlaceHolder = productCategory.localGridImageResId,
                            isGrid = isGridView,
                            productCategory = productCategory,
                            dynamicUiId = productCategory.id.toString(),
                            onClick = {
                                onProductCategoryClick.pushEvent(productCategory)
                            }
                        )
                    }
                )
                Pair(mutableList.toList(), failedToRefresh)
            }
            .flatMap { result ->
                Observable.fromIterable(result.first)
                    .concatMap { universeItemViewHolder ->
                        getDynamicUiUseCase.getCategoryDynamicUi(
                            universeItemViewHolder.dynamicUiId,
                            DYNAMIC_UI_TYPE.RAYON
                        )
                            .map { optional ->
                                UniverseItemViewHolder(
                                    name = universeItemViewHolder.name,
                                    dynamicUiItem = optional.safeGet(),
                                    imagePlaceHolder = universeItemViewHolder.imagePlaceHolder,
                                    imageGridPlaceHolder = universeItemViewHolder.imageGridPlaceHolder,
                                    productCategory = universeItemViewHolder.productCategory,
                                    isGrid = isGridView,
                                    onClick = universeItemViewHolder.onClick,
                                    imageUrl = universeItemViewHolder.imageUrl,
                                    gridImageUrl = getGridImageFromDynamicUi(
                                        universeItemViewHolder.dynamicUiId,
                                        optional.safeGet(),
                                        universeItemViewHolder.gridImageUrl
                                    ),
                                    dynamicUiId = universeItemViewHolder.dynamicUiId
                                )
                            }.toObservable()
                    }.toList().toObservable()
                    .map {
                        Pair(it.toList().filterNotNull(), result.second)
                    }
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    isLoading.set(false)
                    empty.set(it.first.isEmpty())
                    if (noEcommerceViewHolder.visible.get()) {
                        noEcommerceViewHolder.visible.set(false)
                    }
                    models.clear()
                    models.addAll(it.first)
                    if (it.second) {
                        onFaildToRefresh.pushEvent()
                    }
                    forceRefresh = false
                },
                {
                    isLoading.set(false)
                    when (it) {
                        is NotECommerceStoreException -> noEcommerceViewHolder.visible.set(true)
                        is StoreStatusException -> {
                            noEcommerceViewHolder.visible.set(false)
                            handelStoreStatus.pushEvent(it)
                        }
                        else -> onFaildToRefresh.pushEvent()
                    }
                }
            )
    }

    private fun getGridImageFromDynamicUi(
        dynamicId: String,
        item: DynamicUiItem?,
        gridImageUrl: String?
    ): String? {
        return if (dynamicId == DYNAMIC_UI_PROMO_ID && !item?.gridImage.isNullOrBlank()) {
            "${BuildConfig.CDN_URL}${item?.gridImage}"
        } else gridImageUrl
    }

    fun getLayoutManagerForUniverses() = if (isGridView) GridLayoutManagerType(2)
    else LinearLayoutManagerType(RecyclerView.VERTICAL)

    fun reloadUniverses() {
        observeCategories(true)
    }

    override fun onCleared() {
        universeSubscription.clear()
        super.onCleared()
    }
}
