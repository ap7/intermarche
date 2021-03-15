package com.intermarche.moninter.ui.product.universes

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_PROMO_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.NoEcommerceViewHolder
import com.intermarche.moninter.ui.product.universes.view.UniverseItemViewHolder
import com.intermarche.moninter.ui.product.universes.view.localImageResId
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber


class ProductUniversesViewModelFactory(private val getUniverses: GetUniversesUseCase,
                                       private val getDynamicUiUseCase: GetDynamicUiUseCase) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return ProductUniversesViewModel(getUniverses, getDynamicUiUseCase) as T
    }

}

class ProductUniversesViewModel(private val getUniverses: GetUniversesUseCase,
                                private val getDynamicUiUseCase: GetDynamicUiUseCase) : ViewModel() {

    var forceRefresh = false
    private val compositeSubscription = CompositeDisposable()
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


    fun observeCategories(forceLoad: Boolean = false) {
        isLoading.set(true)
        compositeSubscription += getUniverses.execute(forceLoad = forceLoad || forceRefresh)
                .map { (shop, categories, failedToRefresh) ->
                    val mutableList = mutableListOf<UniverseItemViewHolder>()
                    if (shop != null) {
                        mutableList.add(UniverseItemViewHolder(name = shop.title, productCategory = null, imagePlaceHolder = R.drawable.bg_universe_promotions, imageUrl = shop.imageUrl, dynamicUiId = DYNAMIC_UI_PROMO_ID, onClick = {
                            onGalleryClick.pushEvent()
                        }))
                    }
                    mutableList.addAll(categories.map { productCategory ->
                        UniverseItemViewHolder(name = productCategory.name, imageUrl = productCategory.imageUrl, imagePlaceHolder = productCategory.localImageResId, productCategory = productCategory, dynamicUiId = productCategory.id.toString(), onClick = {
                            onProductCategoryClick.pushEvent(productCategory)
                        })
                    })
                    Pair(mutableList.toList(), failedToRefresh)
                }

                .flatMap { result ->
                    Observable.fromIterable(result.first)
                            .concatMap { universeItemViewHolder ->
                                getDynamicUiUseCase.getCategoryDynamicUi(universeItemViewHolder.dynamicUiId, DYNAMIC_UI_TYPE.RAYON)
                                        .map { optional ->
                                            UniverseItemViewHolder(name = universeItemViewHolder.name, dynamicUiItem = optional.safeGet(), imagePlaceHolder = universeItemViewHolder.imagePlaceHolder, productCategory = universeItemViewHolder.productCategory, onClick = universeItemViewHolder.onClick, imageUrl = universeItemViewHolder.imageUrl, dynamicUiId = universeItemViewHolder.dynamicUiId)
                                        }.toObservable()
                            }.toList()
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
                        })

    }

    fun reloadUniverses() {
        observeCategories(true)
    }


    override fun onCleared() {
        compositeSubscription.clear()
        super.onCleared()
    }
}


