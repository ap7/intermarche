package com.intermarche.moninter.ui.product.universes

import android.annotation.SuppressLint
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.home.view.HomePromoGalleryItemViewModel
import com.intermarche.moninter.ui.home.view.HomeUniverseItemViewModel
import com.intermarche.moninter.ui.product.universes.view.UiCategory
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

open class ProductUniversesViewModel(private val getUniverses: GetUniversesUseCase,
                                     private val storesManager: UserStoresManager,
                                     private val shoppingCart: ShoppingCart) {
    val compositeSubscription = CompositeDisposable()
    val universesReload = BehaviorSubject.create<Boolean>()
    var listener: HomeCategoryClickListener? = null
    var visibilityInHomeListener: VisibilityInHomeListener? = null

    fun observeCategories(): Observable<Pair<List<MixedDelegate.Item>, Boolean>> {
        return universesReload.switchMap { forceLoad ->
            getUniverses.execute(forceLoad = forceLoad)
                    .subscribeOn(ItmSchedulers.io())
                    .map { (shop, categories, failedToRefresh) ->
                        Pair(mutableListOf<MixedDelegate.Item>().apply {
                            shop?.toUiShop()?.let { add(it) }
                            addAll(categories.map { UiCategory(it) })
                        }.toList(), failedToRefresh)
                    }
        }.doOnSubscribe { universesReload.onNext(false) }
    }

    interface HomeCategoryClickListener {
        fun onCategoryClicked(productCategory: ProductCategory)
        fun onPromoGalleryClicked(gallery: Gallery)
    }

    interface VisibilityInHomeListener {
        fun show()
        fun hide()
    }

    @SuppressLint("CheckResult")
    fun setHomeUniverse() {
        if (homeUniverseItemViewModels.isEmpty()) {
            getUniverses.execute(forceLoad = true)
                    .subscribeOn(ItmSchedulers.io())
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe {
                        homeUniverseItemViewModels.clear()
                    }
                    .first(Triple(null, emptyList(), false))
                    .subscribe({ triple ->
                                   triple.first?.let { gallery ->
                                       homeUniverseItemViewModels.add(HomePromoGalleryItemViewModel(gallery = gallery, listener = listener))
                                   }
                                   homeUniverseItemViewModels.addAll(triple.second.map {
                                       HomeUniverseItemViewModel(productCategory = it, listener = listener)
                                   })
                                   if (homeUniverseItemViewModels.isNotEmpty()) {
                                       visibilityInHomeListener?.show()
                                   } else {
                                       visibilityInHomeListener?.hide()
                                   }


                               }, {
                                   Timber.e(it.toString())
                                   visibilityInHomeListener?.hide()

                               }

                    )
        }
    }

    fun hideHomeUniverse() {
        homeUniverseItemViewModels.clear()
    }

    fun reloadUniverses(): Unit = universesReload.onNext(true)

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)

    val homeUniverseItemViewModels = ObservableArrayList<AutobindedViewModel>()

    fun dropHomeUniverseSubscription() {
        compositeSubscription.clear()
    }

}


