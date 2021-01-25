package com.intermarche.moninter.ui.galleries

import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event
import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_DESTROY
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor.GalleryType.PROMOTIONS
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.ObservableViewModel
import com.intermarche.moninter.utils.bindable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale

class GalleriesViewModel(
        private val interactor: GetGalleryInteractor,
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val locale: Locale = Locale.getDefault()
) : ObservableViewModel(), LifecycleObserver {


    //================================================
    // LifeCycle
    //================================================
    private val disposables = CompositeDisposable()

    //fetch galleriesItems
    @OnLifecycleEvent(Event.ON_CREATE)
    fun refreshData() {
        disposables.clear()
        disposables += interactor.execute(PROMOTIONS, false)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { loading = true }
                .subscribe(::onResult, ::onError)


    }

    @OnLifecycleEvent(ON_DESTROY)
    fun clearData() {
        disposables.clear()
        compositeDisposable.clear()
    }

    @get:Bindable
    var title: String by bindable("", BR.title)
        private set

    @get:Bindable
    var galleriesItems: List<GalleryItemViewModel> by bindable(emptyList(), BR.galleriesItems)
        private set

    @get:Bindable
    var loading: Boolean by bindable(false, BR.loading)
        private set

    @get:Bindable
    var emptyState: EmptyStateViewModel? by bindable(null, BR.emptyState)
        private set


    /* *****************************************************
     *  Internal
     * *****************************************************/
    interface Listener {
        fun onSearch()
        fun openNewShop(shop: HomeShop)
        fun onLoadFinished(shops: List<HomeShop>)
    }

    var listener: Listener? = null
    private fun onResult(gallery: Gallery) {
        listener?.onLoadFinished(gallery.shops)
        emptyState = if (gallery.shops.isEmpty()) {
            EmptyStateViewModel(
                    titleRes = R.string.home_prospectus_empty,
                    infoRes = R.string.home_prospectus_empty)

        } else {
            null
        }
        galleriesItems = gallery.shops.map { GalleryItemViewModel(gallery = it, onItemClick = ::clickOnShop) }
        title = gallery.title
        loading = false

    }

    private fun clickOnShop(shop: HomeShop) {
        listener?.openNewShop(shop)
    }

    private fun onError(t: Throwable) {
        loading = false
        emptyState = EmptyStateViewModel(
                titleRes = t.toCommonErrorStringRes(false),
                actions = listOf(
                        ActionViewModel(
                                actionRes = string.retry,
                                isPrimary = false,
                                onClick = ::refreshData
                        )
                )
        )
    }
    /* *****************************************************
     * AppBar Management
     * *****************************************************/

    @OnLifecycleEvent(ON_CREATE)
    fun initAppBar() {
        observeShoppingCart()
        observeSearchAvailability()
    }


    val isSearchAvailable = ObservableBoolean(true)
    var shoppingCartInfo = ObservableField<ToolbarShoppingCartSummary.Model>()

    val compositeDisposable = CompositeDisposable()
    private fun observeSearchAvailability() {
        compositeDisposable += com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               isSearchAvailable.set(it)
                           },
                           { error ->
                               Timber.w(error)
                           })
    }

    private fun observeShoppingCart() {
        compositeDisposable += observeShoppingCartForToolbar(storesManager, shoppingCart, locale)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ cart -> shoppingCartInfo.set(cart) },
                           Timber::w)
    }

    fun onSearch() = listener?.onSearch()

/* *********************************************
 * Factory
 * *********************************************/

    class GalleriesViewModelFactory(private val interactor: GetGalleryInteractor,
                                    private val shoppingCart: ShoppingCart,
                                    private val storesManager: UserStoresManager,
                                    private val locale: Locale = Locale.getDefault()) {
        fun supply() = GalleriesViewModel(interactor = interactor,
                                          shoppingCart = shoppingCart,
                                          storesManager = storesManager,
                                          locale = locale)
    }
}