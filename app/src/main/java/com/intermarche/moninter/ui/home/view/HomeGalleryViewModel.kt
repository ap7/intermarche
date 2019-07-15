package com.intermarche.moninter.ui.home.view

import android.view.View
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_DESTROY
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.google.android.gms.tasks.OnSuccessListener
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel.Listener
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.bindable
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

abstract class HomeGalleryViewModel(private val interactor: GetHomeGalleriesInteractor) : BaseObservable(), LifecycleObserver {
    var listener: Listener? = null
    val error = ObservableBoolean(false)

    interface Listener {
        fun onGallerySelected(galleryTitle: String)
        fun onShopSelected(homeShop: HomeShop)
    }

    val homeGalleryList = ObservableArrayList<AutobindedViewModel>()

    private val disposables = CompositeDisposable()
    abstract val onSubscribeAction: () -> Unit
    fun loadGalleries(onSuccessListener: ((HomeGalleries) -> Unit)? = null, onErrorAction: ((Throwable) -> Unit)? = null) {
        disposables.clear()
        disposables += interactor.execute(true)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    homeGalleryList.clear()
                    onSubscribeAction.invoke()
                }
                .subscribe({
                               if (onSuccessListener == null) {
                                   onSuccess(it)
                               } else {
                                   onSuccessListener.invoke(it)
                               }
                           }, {
                               if (onErrorAction == null) {
                                   onError(it)
                               } else {
                                   onErrorAction.invoke(it)
                               }
                           })

    }


    @OnLifecycleEvent(ON_DESTROY)
    fun clear() {
        disposables.clear()
    }

    fun onError(t: Throwable) {
        error.set(true)
        Timber.e(t)
    }

    abstract fun onSuccess(galleries: HomeGalleries)
    fun onShopSelected(homeShop: HomeShop) {
        listener?.onShopSelected(homeShop)
    }

    fun hideGalleries(hide: Boolean) {
        if (hide) {
            homeGalleryList.clear()
        } else {
            if (homeGalleryList.isNullOrEmpty()) {
                loadGalleries()
            }
        }

    }

    /* *****************************************************
     * PROMO Gallery
     * *****************************************************/
    @get:Bindable
    var promoImage: String  by bindable("", BR.promoImage)
        protected set

    @get:Bindable
    var displayPromoGallery: Boolean by bindable(false, BR.displayPromoGallery)
        protected set

    @get:Bindable
    var promoTitle: String by bindable("", BR.promoTitle)


    /* *****************************************************
     * HomeGallery
     * *****************************************************/


    @get:Bindable
    var displayHomeGallery: Boolean by bindable(false, BR.displayHomeGallery)
        set
}

class HomeGalleryViewModelV2(
        val interactor: GetHomeGalleriesInteractor
) : HomeGalleryViewModel(interactor) {
    override val onSubscribeAction: () -> Unit
        get() = {

        }


    override fun onSuccess(galleries: HomeGalleries) {

        //Set list Home
        galleries.homeGallery?.let {
            displayHomeGallery = true
            homeGalleryList.isNotEmpty()
            homeGalleryList.addAll(it.shops.map {
                HomeGalleryItemViewModel(gallery = it, layout = R.layout.home_galleries_item, onItemClick = ::onShopSelected)
            })
        } ?: let {
            displayHomeGallery = false
        }

        notifyChange()
    }


}

class HomeShopGalleriesViewModel(val promoTitle: String, val promoImage: String, val listener: Listener?) : AutobindedViewModel {
    override val layout = R.layout.home_shop_galleries_item
    override val variable = BR.model
    fun onPromoClick(v: View) {
        listener?.onGallerySelected(promoTitle)
    }

}