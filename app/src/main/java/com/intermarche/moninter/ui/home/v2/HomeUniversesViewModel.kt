package com.intermarche.moninter.ui.home.v2

import android.annotation.SuppressLint
import androidx.databinding.ObservableArrayList
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_PROMO_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.home.view.*
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Observable
import timber.log.Timber

class HomeUniversesViewModel(private val getUniverses: GetUniversesUseCase,
                             private val getDynamicUiUseCase: GetDynamicUiUseCase) {

    var listener: HomeCategoryClickListener? = null
    var visibilityInHomeListener: VisibilityInHomeListener? = null

    val homeUniverseItemViewModels = ObservableArrayList<AutobindedViewModel>()

    @SuppressLint("CheckResult")
    fun setHomeUniverse(onSuccessHomeGalleries: ((HomeGalleries) -> Unit)? = null, onFailureHomeGalleries: ((Throwable) -> Unit)? = null) {
        getUniverses.execute(forceLoad = true, onSuccessHomeGalleries = onSuccessHomeGalleries, onFailureHomeGalleries = onFailureHomeGalleries)
                .subscribeOn(ItmSchedulers.io())
                .map {
                    val listOfItem: MutableList<BaseHomeItem> = mutableListOf()
                    val promoGallery = it.first
                    if (promoGallery is Gallery) {
                        listOfItem.add(HomeGalleyItem(promoGallery, DYNAMIC_UI_PROMO_ID))
                    }
                    listOfItem.addAll(it.second.map { item -> HomeCategory(item) })
                    listOfItem.toList()
                }
                .flatMapObservable {
                    Observable.fromIterable(it)
                            .concatMap { homeItem ->
                                getDynamicUiUseCase.getCategoryDynamicUi(homeItem.idDynamicUi, DYNAMIC_UI_TYPE.HOME)
                                        .toObservable()
                                        .map {
                                            when (homeItem) {
                                                is HomeCategory -> HomeUniverseItemViewHolder(homeItem.productCategory, listener = listener, dynamicUiItem = it.safeGet())
                                                is HomeGalleyItem -> HomePromoGalleryItemViewHolder(gallery = homeItem.gallery, listener = listener, dynamicUiItem = it.safeGet())
                                            }
                                        }
                            }
                }
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    homeUniverseItemViewModels.clear()
                }
                .subscribe({
                    homeUniverseItemViewModels.add(it)
                }, {
                    homeUniverseItemViewModels.clear()
                    Timber.e(it.toString())
                    visibilityInHomeListener?.hide()
                }, {
                    if (homeUniverseItemViewModels.isNotEmpty()) {
                        visibilityInHomeListener?.show()
                    } else {
                        visibilityInHomeListener?.hide()
                    }
                })


    }

    interface HomeCategoryClickListener {
        fun onCategoryClicked(productCategory: ProductCategory)
        fun onPromoGalleryClicked(gallery: Gallery)
    }

    interface VisibilityInHomeListener {
        fun show()
        fun hide()
    }

}
