package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.product.universes.view.UiCategory
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject

class ProductUniversesViewModel(private val getUniverses: GetUniversesUseCase,
                                private val storesManager: UserStoresManager,
                                private val shoppingCart: ShoppingCart) {

    val universesReload = BehaviorSubject.create<Boolean>()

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

    fun reloadUniverses(): Unit = universesReload.onNext(true)

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)
}



