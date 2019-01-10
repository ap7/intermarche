package com.intermarche.moninter.ui.home.view

import android.view.View
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_DESTROY
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.intermarche.moninter.BR
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.bindable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class HomeGalleryViewModel(
        private val interactor: GetHomeGalleriesInteractor
) : BaseObservable(), LifecycleObserver {

    var listener: Listener? = null

    interface Listener {
        fun onGallerySelected(galleryTitle: String)
        fun onShopSelected(homeShop: HomeShop)
    }

    private val disposables = CompositeDisposable()

    @OnLifecycleEvent(ON_CREATE)
    fun loadGalleries() {
        disposables.clear()
        disposables += interactor.execute(true)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { loading = true }
                .doOnNext { loading = false }
                .subscribe(::onSuccess, ::onError)

    }

    @OnLifecycleEvent(ON_DESTROY)
    fun clear() {
        disposables.clear()
    }

    fun onError(t: Throwable) {
        error = true
        Timber.e(t)
    }

    fun onSuccess(galleries: HomeGalleries) {
        // this.galleries = galleries
        //Set Promo
        galleries?.promoGallery?.let {
            promoTitle = it.title
            promoImage = it.imageUrl
            displayPromoGallery = true
        } ?: let {
            displayPromoGallery = false
        }

        //Set list Home
        homeGalleryList.clear()
        galleries?.homeGallery?.let {
            displayHomeGallery = true
            homeGalleryList.addAll(it.shops.map {
                HomeGalleryItemViewModel(gallery = it, onItemClick = ::onShopSelected)
            })
        } ?: let {
            displayHomeGallery = false
        }

        error = !displayHomeGallery && !displayPromoGallery
        notifyChange()
    }

    /* *****************************************************
     * All
     * *****************************************************/
    @get:Bindable
    var loading: Boolean by bindable(false, BR.loading)
        private set

    @get:Bindable
    var error: Boolean? by bindable(false, BR.error)
        private set

    /* *****************************************************
     * PROMO Gallery
     * *****************************************************/
    @get:Bindable
    var promoImage: String  by bindable("", BR.promoImage)
        private set

    @get:Bindable
    var displayPromoGallery: Boolean by bindable(false, BR.displayPromoGallery)
        private set

    @get:Bindable
    var promoTitle: String by bindable("", BR.promoTitle)


    fun onPromoClick(v: View) {
        listener?.onGallerySelected(promoTitle)
    }


    /* *****************************************************
     * HomeGallery
     * *****************************************************/

    val homeGalleryList = ObservableArrayList<AutobindedViewModel>()

    fun onShopSelected(homeShop: HomeShop) {
        listener?.onShopSelected(homeShop)
    }

    @get:Bindable
    var displayHomeGallery: Boolean by bindable(false, BR.displayHomeGallery)
        private set
}