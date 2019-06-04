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
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.bindable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class HomeGalleryViewModelLegacy(
        val interactor: GetHomeGalleriesInteractor
) : HomeGalleryViewModel(interactor) {

    override val onSubscribeAction: () -> Unit
        get() = {
            loading = true
        }

    override fun onSuccess(galleries: HomeGalleries) {
        // this.galleries = galleries
        //Set Promo
        loading = false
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
                HomeGalleryItemViewModel(gallery = it, layout = R.layout.home_galleries_item_legacy, onItemClick = ::onShopSelected)
            })
        } ?: let {
            displayHomeGallery = false
        }

        error.set(!displayHomeGallery && !displayPromoGallery)
        notifyChange()
    }

    /* *****************************************************
     * All
     * *****************************************************/
    @get:Bindable
    var loading: Boolean by bindable(false, BR.loading)
        private set

    fun onPromoClick(v: View) {
        listener?.onGallerySelected(promoTitle)
    }

}