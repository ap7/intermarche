package com.intermarche.moninter.data.local

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import timber.log.Timber

class UserCacheService (val productSearchRepository: ProductSearchRepository, val favouriteListsRepository: FavouriteListsRepository,val onlinePreference : OnlinePreferences,val storesManager: UserStoresManager){
    /*DROP APP LIST PRODUCT CACHE WHEN :
    -singout
    -signin
    -change in preference smart conso
    */
    fun dropUserCache(accountId:String?=null){
        productSearchRepository.inValidateSearchProductCache()
        favouriteListsRepository.dropFavouriteShoppingListsCache()
        accountId?:onlinePreference.getAuthProfile()?.accountId?.let { id->
            storesManager.getStoreSafe()
                    .flatMapObservable {  productSearchRepository.invalidateCacheUsualProducts(id,it) }
                    .subscribe({
                        Timber.i("invalidateCacheUsualProducts Done")
                               },{
                        Timber.e(it.toString())
                    })
        }


    }
}