package com.intermarche.moninter.ui.home.v2

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_PROMO_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.RAYONS
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.StoreStatusExceptionResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.SuccessResult
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.home.HomeItemViewModel
import com.intermarche.moninter.ui.home.view.HomeUniverseItemViewHolder
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import timber.log.Timber

class HomeUniversesViewModel(
        private val getUniverses: GetUniversesUseCase,
        private val getDynamicUiUseCase: GetDynamicUiUseCase, override val layout: Int = R.layout.home_universes_layout, override val variable: Int = BR.productUniversesViewModel,
        override val keyCustomisation: KeyHomeItems = RAYONS,
) : HomeItemViewModel {

    val actionGoToUniverse = LiveEvent<ProductCategory>()
    val actionGoToPromoGallery = EmptyLiveEvent()
    val homeUniverseItemViewModels = ObservableArrayList<AutobindedViewModel>()

    fun getLayoutManager(context: Context): RecyclerView.LayoutManager {
        return LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
    }

    fun setHomeUniverse(onSuccessHomeGalleries: ((HomeGalleries) -> Unit)? = null, onFailureHomeGalleries: ((Throwable) -> Unit)? = null): Disposable {
        return getUniverses.execute(
                forceLoad = true,
                onSuccessHomeGalleries = onSuccessHomeGalleries,
                onFailureHomeGalleries = onFailureHomeGalleries)
                .subscribeOn(ItmSchedulers.io())
                .flatMap {
                    val listOfItem: MutableList<Any> = mutableListOf()
                    when (it) {
                        NoEcommerceStoreResult -> Observable.just(emptyList())
                        is StoreStatusExceptionResult -> {
                            Observable.just(emptyList())
                        }
                        is SuccessResult -> {
                            val promoGallery = it.promotionShop
                            if (promoGallery is Gallery) {
                                listOfItem.add(promoGallery)
                            }
                            listOfItem.addAll(it.productCategories)

                            Observable.fromIterable(listOfItem)
                                    .concatMap { homeItem ->
                                        when (homeItem) {
                                            is Gallery -> buildGalleryViewModel(homeItem)
                                            is ProductCategory -> buildProductCategoryViewModel(homeItem)
                                            else -> throw TypeCastException()
                                        }
                                    }.toList().toObservable()
                        }
                    }


                }
                .onErrorReturn { t: Throwable ->
                    Timber.e("onErrorReturn ${t.toString()}")
                    emptyList<HomeUniverseItemViewHolder>()
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({

                               homeUniverseItemViewModels.clear()
                               homeUniverseItemViewModels.addAll(it)
                           }, { t ->
                               homeUniverseItemViewModels.clear()
                               Timber.e(t.toString())
                           })
    }

    fun onItemClick(model: AutobindedViewModel) {
        (model as? HomeUniverseItemViewHolder)?.let { item ->
            item.productCategory?.let {
                actionGoToUniverse.pushEvent(it)
            } ?: run {
                actionGoToPromoGallery.pushEvent()
            }
        }
    }


    private fun buildGalleryViewModel(gallery: Gallery): Observable<HomeUniverseItemViewHolder> {
        return getDynamicUiUseCase.getCategoryDynamicUi(DYNAMIC_UI_PROMO_ID, DYNAMIC_UI_TYPE.HOME)
                .map {
                    HomeUniverseItemViewHolder(gallery = gallery, dynamicUiItem = it.safeGet())
                }.toObservable()
    }

    private fun buildProductCategoryViewModel(cat: ProductCategory): Observable<HomeUniverseItemViewHolder> {
        return getDynamicUiUseCase.getCategoryDynamicUi(cat.id.toString(), DYNAMIC_UI_TYPE.HOME)
                .map {
                    HomeUniverseItemViewHolder(cat, dynamicUiItem = it.safeGet())
                }.toObservable()
    }

}
