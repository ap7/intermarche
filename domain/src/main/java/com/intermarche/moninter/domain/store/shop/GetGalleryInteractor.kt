package com.intermarche.moninter.domain.store.shop

import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.rx2.await

class GetGalleryInteractor(
    private val shopRepository: ShopRepository,
    private val storesManager: UserStoresManager,
) {
    fun execute(type: GalleryType, force: Boolean = false): Observable<Gallery> {
        return storesManager.observeStoreStatus()
            .switchMapSingle {
                when (it) {
                    is StorePresent -> shopRepository.getShopGallery(it.store.id, type.name, force)
                    else -> Single.error(Throwable("A store should be present at that Point"))
                }
            }
    }

    @Keep
    enum class GalleryType(val idName: String) {
        PROMOTIONS("PROMOTIONS"),
        HOME("HOME"),
    }
}

class GetHomeGalleriesInteractor(
    private val shopRepository: ShopRepository,
    private val storesManager: UserStoresManager,
) {
    fun execute(force: Boolean = false): Observable<HomeGalleries> {
        return storesManager.observeStoreStatusSafe()
            .distinctUntilChanged()
            .filter {
                it.isPresent
            }
            .flatMapSingle {
                val store = it.get().store
                if (store.eCommerceIsAvailable()) {
                    shopRepository.getShopGalleries(storeId = store.id, force)
                } else {
                    Single.just(HomeGalleries(null, null))
                }
            }
    }

    suspend fun getHomeShopByShopId(shopId: String): Result<Shop> {
        val storeResult = storesManager.getStoreOrError().map { Result.success(it) }
            .onErrorReturn { Result.failure(it) }.await()
        if (storeResult.isFailure) {
            return Result.failure(
                storeResult.exceptionOrNull()!!,
            )
        }
        return storeResult.getOrNull()!!.let {
            shopRepository.getShop(it.id, shopId).map { Result.success(it) }
                .onErrorReturn { Result.failure(it) }.await()
        }
    }
}
