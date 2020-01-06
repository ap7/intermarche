package com.intermarche.moninter.ui.home.view

import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel.Listener
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

abstract class HomeGalleryViewModel(private val interactor: GetHomeGalleriesInteractor) : LifecycleObserver {
    var listener: Listener? = null
    val error = ObservableBoolean(false)

    interface Listener {
        fun onGallerySelected(galleryTitle: String)
        fun onShopSelected(homeShop: HomeShop)
    }

    val homeGalleryList = ObservableArrayList<AutobindedViewModel>()

    private val disposables = CompositeDisposable()
    abstract val onSubscribeAction: () -> Unit
    fun loadGalleries(onSuccessListener: ((HomeGalleries) -> Unit)? = null, onErrorAction: ((Throwable) -> Unit)? = null, isForCheck: Boolean = false, forceLoad: Boolean = false) {
        disposables += interactor.execute(force = forceLoad)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    onSubscribeAction.invoke()
                }
                .subscribe({
                               homeGalleryList.clear()
                               if (!isForCheck) {
                                   onSuccess(it)
                               }
                               onSuccessListener?.invoke(it)

                           }, {
                               if (!isForCheck) {
                                   onError(it)
                               }
                               onErrorAction?.invoke(it)

                           })

    }


    @OnLifecycleEvent(ON_PAUSE)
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

    /* *****************************************************
     * PROMO Gallery
     * *****************************************************/
    var promoImage = ObservableString("")
    var displayPromoGallery = ObservableBoolean(false)
    var promoTitle = ObservableString("")


    /* *****************************************************
     * HomeGallery
     * *****************************************************/

    var displayHomeGallery = ObservableBoolean(false)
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
            displayHomeGallery.set(true)
            homeGalleryList.isNotEmpty()
            homeGalleryList.addAll(it.shops.map {
                HomeGalleryItemViewModel(gallery = it, layout = R.layout.home_galleries_item, onItemClick = ::onShopSelected)
            })
        } ?: let {
            displayHomeGallery.set(false)
        }
    }


}

class HomeShopGalleriesViewModel(val promoTitle: String, val promoImage: String, val listener: Listener?) : AutobindedViewModel {
    override val layout = R.layout.home_shop_galleries_item
    override val variable = BR.model
    fun onPromoClick(v: View) {
        listener?.onGallerySelected(promoTitle)
    }

}