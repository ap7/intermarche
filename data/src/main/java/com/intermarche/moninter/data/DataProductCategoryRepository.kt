package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.network.product.category.NetworkProductCategoryRepository
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import io.reactivex.Completable
import io.reactivex.Observable
import timber.log.Timber

class DataProductCategoryRepository(
    private val networkRepository: NetworkProductCategoryRepository,
    private val localRepository: LocalProductCategoryRepository,
) : ProductCategoryRepository {

    override fun refresh(storeId: String, forceLoad: Boolean): Completable {
        return networkRepository.getCategories(
            localRepository.getLastHash(),
            storeId,
            forceLoad = forceLoad,
        )
            .flatMapCompletable { (hash, categories) ->
                Completable.create { emitter ->
                    try {
                        localRepository.saveCategories(
                            hash,
                            categories.filter { it.name != "Promotions" },
                        )
                        emitter.onComplete()
                    } catch (exception: Exception) {
                        Timber.w(exception)
                        emitter.onError(exception)
                    }
                }
            }
    }

    fun clear() {
        localRepository.clear()
    }

    override fun observeUniverses(): Observable<List<ProductCategory>> =
        localRepository.observeRootCategories()

    override fun observeCategories(parent: ProductCategory): Observable<List<ProductCategory>> =
        localRepository.observeCategories(parent)

    override fun observeCategories(): Observable<List<ProductCategory>> =
        localRepository.observeCategories()
}
