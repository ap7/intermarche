package com.intermarche.moninter.data.local

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import timber.log.Timber

class UserCacheService (val productSearchRepository: ProductSearchRepository, val favouriteListsRepository: FavouriteListsRepository,val onlinePreference : OnlinePreferences,val storesManager: UserStoresManager){
    fun dropUserCache(){
        productSearchRepository.inValidateSearchProductCache()
        favouriteListsRepository.dropFavouriteShoppingListsCache()
        onlinePreference.getAuthProfile()?.accountId?.let { accountId->
            storesManager.getStoreSafe()
                    .flatMapObservable {  productSearchRepository.invalidateCacheUsualProducts(accountId,it) }
                    .subscribe({
                        Timber.i("invalidateCacheUsualProducts Done")
                               },{
                        Timber.e(it.toString())
                    })
        }


    }
}