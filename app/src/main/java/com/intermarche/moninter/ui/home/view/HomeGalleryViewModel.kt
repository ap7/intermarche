package com.intermarche.moninter.ui.home.view

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.OnLifecycleEvent
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.home.HomeItemViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class HomeGalleryViewModel(private val interactor: GetHomeGalleriesInteractor, override val layout: Int = R.layout.home_galleries, override val variable: Int = BR.model, override val keyCustomisation: KeyHomeItems = GALLERIES) : DefaultLifecycleObserver, HomeItemViewModel {
    var listener: Listener? = null

    interface Listener {
        fun onGallerySelected(galleryTitle: String)
        fun onShopSelected(homeShop: HomeShop)
    }

    val homeGalleryList = ObservableArrayList<AutobindedViewModel>()

    private val disposables = CompositeDisposable()

    fun getLayoutManager(context: Context): LayoutManager {
        return LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
    }

    fun loadGalleries(onSuccessListener: ((HomeGalleries) -> Unit)? = null, onErrorAction: ((Throwable) -> Unit)? = null, isForCheck: Boolean = false, forceLoad: Boolean = false) {
        disposables += interactor.execute(force = forceLoad)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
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

    fun onError(t: Throwable) {
        homeGalleryList.clear()
        Timber.e(t)
    }

    fun onSuccess(galleries: HomeGalleries) {
        homeGalleryList.clear()
        //Set list Home
        galleries.homeGallery?.let {
            displayHomeGallery.set(true)
            homeGalleryList.addAll(it.shops.map {
                HomeGalleryItemViewModel(gallery = it, layout = R.layout.home_galleries_item, onItemClick = ::onShopSelected)
            })
        } ?: let {
            displayHomeGallery.set(false)
        }
    }

    fun onShopSelected(homeShop: HomeShop) {
        listener?.onShopSelected(homeShop)
    }


    /* *****************************************************
     * HomeGallery
     * *****************************************************/

    var displayHomeGallery = ObservableBoolean(false)
    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        disposables.clear()
    }
}