package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import io.reactivex.Single

class GetGalleryInteractor(private val shopRepository: ShopRepository,
                           private val storesManager: UserStoresManager) {
    fun execute(type: GalleryType, force: Boolean = false): Observable<Gallery> {

        return storesManager.observeStoreStatus()
                .switchMapSingle {
                    when (it) {
                        is StorePresent -> shopRepository.getShopGallery(it.store.id, type.name, force)
                        else -> Single.error(Throwable("A store should be present at that Point"))
                    }
                }
    }

    enum class GalleryType(val idName: String) {
        PROMOTIONS("PROMOTIONS"),
        HOME("HOME")
    }
}

class GetHomeGalleriesInteractor(private val shopRepository: ShopRepository,
                                 private val storesManager: UserStoresManager) {
    fun execute(force: Boolean = false): Observable<HomeGalleries> {
        return storesManager.observeStoreStatus()
                .filter {
                    it is StorePresent
                }
                .flatMapSingle {
                    return@flatMapSingle when (it) {
                        is StorePresent -> shopRepository.getShopGalleries(it.store.id, force)
                        else -> Single.just(HomeGalleries(null,null))
                    }
                }
    }


}