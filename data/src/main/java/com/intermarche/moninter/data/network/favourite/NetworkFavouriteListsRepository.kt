package com.intermarche.moninter.data.network.favourite

import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.CommonConflictFoundException
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.product.search.toJson
import com.intermarche.moninter.data.network.product.shops.toProductList
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.NameShoppingListRequest
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import io.reactivex.Completable
import io.reactivex.Single
import timber.log.Timber

class NetworkFavouriteListsRepository(private val favouriteListsApi: FavouriteListsApi, val onlinePreferences: OnlinePreferences, private val storesManager: UserStoresManager, val cache: Cache<Array<ShoppingListItem>>, val gson: Gson, val scoreLevelsRepository: ScoreLevelsRepository) : FavouriteListsRepository {

    companion object {
        const val FAVOURITE_SHOPPING_LISTS_CACHE_KEY = "FAVOURITE_SHOPPING_LISTS_CACHE_KEY"
    }

    override fun getFavouriteShoppingLists(force: Boolean): Single<List<ShoppingListItem>> {
        val favouriteLists = cache.get(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return if (favouriteLists != null && !force) {
            Single.just(favouriteLists.toList())
        } else favouriteListsApi.getShoppingList(rcId)
                .map { it.toDomain().shoppingList }
                .doOnSubscribe {
                    dropFavouriteShoppingListsCache()
                }
                .doOnSuccess {
                    cache.put(FAVOURITE_SHOPPING_LISTS_CACHE_KEY, it.toTypedArray())
                }
    }

    override fun getFavouriteShoppingListDetails(listId: String, query: Query): Single<List<Product>> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return if (LocalFeatureFlipping.isScoreInitEnabled()) {
            scoreLevelsRepository.getScoreLevels()
        } else {
            Single.just(emptyList())
        }
                .flatMap { scoreLevels ->
                    storesManager.getStoreOrError()
                            .flatMap {
                                favouriteListsApi.getShoppingListDetails(rcId = rcId, listId = listId, pdvId = it.id, body = query.toJson(true))
                            }.map { category ->
                                category.toProductList(withFilter = false, isCurrentBenefitEnabled = LocalFeatureFlipping.isCurrentlyBenefitEnabled(), isGoodDealEnabled = LocalFeatureFlipping.isGoodDealBenefitEnabled(), scoreLevels = scoreLevels).products
                            }
                }

    }

    override fun updateProductsInList(listId: String, productList: List<Product>, isAddCall: Boolean): Completable {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return storesManager.getStoreOrError()
                .flatMapCompletable {
                    favouriteListsApi.updateShoppingListProducts(rcId = rcId, listId = listId, pdvId = it.id, request = ProductListRequestJson(products = productList.map { currentProduct ->
                        currentProduct.toProductItemJson(quantity = if (isAddCall) 1 else 0)
                    }.toList()))
                }.doOnComplete {
                    dropFavouriteShoppingListsCache()
                }
    }

    override fun dropFavouriteShoppingListsCache() {
        cache.drop(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)
    }

    override fun createNewFavouriteShoppingList(name: String): Completable {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return favouriteListsApi.createNewShoppingList(rcId,
                                                       NameShoppingListRequest(name).toJson())
                .flatMapCompletable { itemJson ->
                    val newListElement = itemJson.toDomain()
                    val favouriteLists = cache.get(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)?.toMutableList()
                    favouriteLists?.let {
                        it.add(0, newListElement)
                        cache.drop(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)
                        cache.put(FAVOURITE_SHOPPING_LISTS_CACHE_KEY, it.toTypedArray())
                    }
                    return@flatMapCompletable Completable.complete()
                }.onErrorResumeNext {
                    handleError(it)
                }
    }

    private fun handleError(throwable: Throwable): Completable {
        if (throwable is CommonConflictFoundException) {
            throwable.errorBody?.let { errorBody ->
                try {
                    gson.fromJson(errorBody, ErrorJson::class.java).message.let { apiMessage ->
                        apiMessage?.let {
                            return Completable.error(CommonConflictFoundException(message = it, throwable = throwable, errorBody = errorBody))
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e)
                }
            }
        }
        return Completable.error(throwable)
    }

    override fun updateNameFavouriteShoppingList(name: String, listId: Int): Completable {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""

        return favouriteListsApi.updateShoppingListName(rcId = rcId,
                                                        listId = listId.toString(),
                                                        request = NameShoppingListRequest(name).toJson())
                .onErrorResumeNext { handleError(throwable = it) }
                .doOnComplete {
                    val favouriteLists = cache.get(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)?.toMutableList()
                    favouriteLists?.let { cacheList ->
                        val indexedValue = cacheList.indexOfFirst {
                            it.listId == listId
                        }
                        if (indexedValue != -1) {
                            val oldItem = cacheList[indexedValue]
                            cacheList[indexedValue] = oldItem.copy(libelle = name)
                        }
                        cache.drop(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)
                        cache.put(FAVOURITE_SHOPPING_LISTS_CACHE_KEY, cacheList.toTypedArray())
                    }
                }
    }

    override fun deleteFavouriteShoppingList(listId: Int): Completable {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""

        return favouriteListsApi.deleteShoppingList(rcId = rcId,
                                                    listId = listId.toString())
                .onErrorResumeNext { handleError(throwable = it) }
                .doOnComplete {
                    val favouriteLists = cache.get(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)?.toMutableList()
                    favouriteLists?.let { cacheList ->
                        val indexedValue = cacheList.indexOfFirst {
                            it.listId == listId
                        }
                        if (indexedValue != -1) {
                            cacheList.removeAt(indexedValue)
                        }
                        cache.drop(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)
                        cache.put(FAVOURITE_SHOPPING_LISTS_CACHE_KEY, cacheList.toTypedArray())
                    }
                }
    }
}
