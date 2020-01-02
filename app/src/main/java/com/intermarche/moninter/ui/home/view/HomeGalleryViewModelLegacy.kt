package com.intermarche.moninter.ui.home.view

import android.view.View
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries

class HomeGalleryViewModelLegacy(
        val interactor: GetHomeGalleriesInteractor
) : HomeGalleryViewModel(interactor) {

    override val onSubscribeAction: () -> Unit
        get() = {
            loading.set(true)
        }

    override fun onSuccess(galleries: HomeGalleries) {
        // this.galleries = galleries
        //Set Promo
        loading.set(false)
        galleries?.promoGallery?.let {
            promoTitle.set(it.title)
            promoImage.set(it.imageUrl)
            displayPromoGallery.set(true)
        } ?: let {
            displayPromoGallery.set(false)
        }

        //Set list Home
        homeGalleryList.clear()
        galleries?.homeGallery?.let {
            displayHomeGallery.set(true)
            homeGalleryList.addAll(it.shops.map {
                HomeGalleryItemViewModel(gallery = it, layout = R.layout.home_galleries_item_legacy, onItemClick = ::onShopSelected)
            })
        } ?: let {
            displayHomeGallery.set(false)
        }
        error.set(!displayHomeGallery.get() && !displayPromoGallery.get())
    }

    /* *****************************************************
     * All
     * *****************************************************/
    var loading = ObservableBoolean(false)

    fun onPromoClick(v: View) {
        listener?.onGallerySelected(promoTitle.get())
    }

}