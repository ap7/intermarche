package com.intermarche.moninter.ui.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.store.data.StoreType
import io.reactivex.Completable
import timber.log.Timber

interface ChangeStoreManager {
    fun saveStore(store: Store, storeType: StoreType, force: Boolean = false): Completable
    fun hasLocalStore(): Boolean
}

class ChangeStoreManagerImp(
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val shoppingCart: ShoppingCart,
    private val saveUserLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor,
    private val saveUserDriveStoreInteractor: SaveUserDriveStoreInteractor,
    private val usualProductsRepository: ProductSearchRepository
) : ChangeStoreManager {
    override fun saveStore(store: Store, storeType: StoreType, force: Boolean): Completable {
        return when (storeType) {
            StoreType.DRIVE -> {
                val isITMCartEmpty = shoppingCart.getItems(ITM).isEmpty()
                if (isITMCartEmpty || force) {
                    saveStoreDriveObservable(store)
                } else {
                    Completable.error(SaveStoreITMCartNotEmptyException())
                }
            }
            StoreType.LOYALTY -> saveUserLoyaltyStoreInteractor.execute(store)
        }
    }

    override fun hasLocalStore() = storesManager.hasLocalStore()

    private fun saveStoreDriveObservable(store: Store): Completable {
        return saveUserDriveStoreInteractor.execute(store, onComplete = {
            storesManager.getStoreSafe()
                .toObservable()
                .flatMap {
                    return@flatMap usualProductsRepository.invalidateCacheUsualProducts(
                        accountId = userProfile.getAuthProfile()?.accountId
                            ?: "",
                        store = it
                    )
                }
                .subscribeOn(ItmSchedulers.io())
                .subscribe({
                    Timber.e("Entry deleted")
                }, {
                    Timber.e(it.toString())
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${StoreLocatorViewModel::class.java.simpleName}saveStore"
                    )
                })
        })
    }
}
