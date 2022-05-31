package com.intermarche.moninter.ui.galleries

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor.GalleryType.PROMOTIONS
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.ObservableViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class GalleriesViewModel(
    private val interactor: GetGalleryInteractor,
) : ObservableViewModel(), DefaultLifecycleObserver {

    val shopList: MutableLiveData<List<HomeShop>> = MutableLiveData()
    val loadingShoplist: MutableLiveData<Boolean> = MutableLiveData()
    val error: MutableLiveData<Throwable?> = MutableLiveData()

    interface Listener {
        fun onLoadFinished(shops: List<HomeShop>)
    }

    var listener: Listener? = null

    private val disposables = CompositeDisposable()

    // fetch galleriesItems

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        refreshData()
    }

    fun refreshData() {
        disposables.clear()
        disposables += interactor.execute(PROMOTIONS, false)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                loadingShoplist.value = true
            }
            .subscribe(::onResult, ::onError)
    }

    private fun onResult(gallery: Gallery) {
        error.value = null
        shopList.value = gallery.shops
        listener?.onLoadFinished(gallery.shops)

        loadingShoplist.value = false
    }

    private fun onError(t: Throwable) {
        shopList.value = emptyList()
        loadingShoplist.value = false
        error.value = t
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

/* *********************************************
 * Factory
 * *********************************************/

    class GalleriesViewModelFactory(
        private val interactor: GetGalleryInteractor,
    ) {
        fun supply() = GalleriesViewModel(
            interactor = interactor,
        )
    }
}
