package com.intermarche.moninter.ui.home.view

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.home.HomeItemViewModel
import com.intermarche.moninter.ui.home.v2.BaseHomeSliderViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import timber.log.Timber

class HomeGalleryViewModel(
    override val variable: Int = BR.model,
    override val keyCustomisation: KeyHomeItems = GALLERIES
) : BaseHomeSliderViewModel(
    title = R.string.home_gallerys_title
),
    HomeItemViewModel {
    val onHomeGalleryLoaded: MutableLiveData<List<HomeShop>> = MutableLiveData()
    val onHomeGalleryFailed: MutableLiveData<Throwable> = MutableLiveData()
    private val _onShopSelected: MutableSharedFlow<HomeShop> =
        MutableSharedFlow(0, 1, BufferOverflow.DROP_OLDEST)
    val onShopSelected: SharedFlow<HomeShop> = _onShopSelected

    fun setGalleries(galleries: List<HomeShop>?) {
        models.clear()
        galleries?.let {
            models.addAll(
                galleries.map {
                    HomeShopItemViewHolder(
                        it.title,
                        it.images.mainImageUrl,
                        onItemClick = {
                            onShopSelected(it)
                        }
                    )
                }
            )
            onHomeGalleryLoaded.value = galleries
        }
    }

    fun onError(t: Throwable) {
        models.clear()
        Timber.e(t)
    }

    fun onSuccess(galleries: HomeGalleries) {
        models.clear()
        // Set list Home
        galleries.homeGallery?.let {
            displayHomeGallery.set(true)
            models.addAll(
                it.shops.map { shop ->
                    HomeShopItemViewHolder(
                        title = shop.title,
                        imageUrl = shop.images.mainImageUrl.orEmpty(),
                        onItemClick = {
                            onShopSelected(shop)
                        }
                    )
                }
            )
        } ?: let {
            displayHomeGallery.set(false)
        }
    }

    private fun onShopSelected(homeShop: HomeShop) {
        _onShopSelected.tryEmit(homeShop)
    }

    /* *****************************************************
     * HomeGallery
     * *****************************************************/

    var displayHomeGallery = ObservableBoolean(false)
}
