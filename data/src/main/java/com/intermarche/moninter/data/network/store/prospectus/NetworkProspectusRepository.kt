package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.prospectus.ProspectusSummary
import com.intermarche.moninter.utils.nullIfEmpty
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NetworkProspectusRepository(
    private val prospectusWsApi: ProspectusITMApi,
    private val cacheProspectusSummary: Cache<Array<ProspectusSummary>>,
    private val cacheProspectus: Cache<Prospectus>,
    private val cacheProductList: Cache<ProspectusProductListResponseJson>,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ProspectusRepository {
    companion object {
        private const val IPAPER_PROSPECTUS_LIST_CACHE_KEY = "ipaper_prospectus_list_cache"
    }

    override suspend fun getProspectusSummaryListByStore(
        storeId: String,
        forceLoad: Boolean,
    ): Result<List<ProspectusSummary>> {
        return withContext(backgroundDispatcher) {
            if (!forceLoad) {
                return@withContext getCachedProspectusList(key = storeId, fallBack = {
                    getProspectusListByStoreFromApi(storeId)
                })
            }
            return@withContext getProspectusListByStoreFromApi(storeId)
        }
    }

    override suspend fun getProspectusIpaperSummaryList(forceLoad: Boolean): Result<List<ProspectusSummary>> {
        return withContext(backgroundDispatcher) {
            if (!forceLoad) {
                return@withContext getCachedProspectusList(
                    key = IPAPER_PROSPECTUS_LIST_CACHE_KEY,
                    fallBack = {
                        getProspectusIpaperListFromApi()
                    },
                )
            }
            return@withContext getProspectusIpaperListFromApi()
        }
    }

    private inline fun getCachedProspectusList(
        key: String,
        fallBack: () -> Result<List<ProspectusSummary>>,
    ): Result<List<ProspectusSummary>> {
        return runSuspendCatching {
            cacheProspectusSummary.get(key)?.asList() ?: fallBack.invoke().getOrThrow()
        }
    }

    private suspend fun getProspectusIpaperListFromApi(): Result<List<ProspectusSummary>> {
        return withContext(backgroundDispatcher) {
            executeSafeApiCall {
                prospectusWsApi.getProspectusesIpaper().toProspectusList()
            }
        }.onSuccess {
            runSuspendCatching {
                cacheProspectusSummary.put(IPAPER_PROSPECTUS_LIST_CACHE_KEY, it.toTypedArray())
            }
        }.recover {
            cacheProspectusSummary.get(IPAPER_PROSPECTUS_LIST_CACHE_KEY)?.asList() ?: throw it
        }
    }

    private suspend fun getProspectusListByStoreFromApi(storeId: String): Result<List<ProspectusSummary>> {
        return withContext(backgroundDispatcher) {
            executeSafeApiCall {
                prospectusWsApi.getProspectusesByStoreId(storeId).map {
                    it.toDomain()
                }
            }
        }.onSuccess {
            runSuspendCatching {
                cacheProspectusSummary.put(storeId, it.toTypedArray())
            }
        }.recover {
            cacheProspectusSummary.get(storeId)?.asList() ?: throw it
        }
    }

    override fun getProspectus(
        prospectusId: Long,
        forceLoad: Boolean,
        storeId: String,
    ): Single<Prospectus> {
        if (!forceLoad) {
            cacheProspectus.get(prospectusId.toString())?.let {
                return Single.just(it)
            }
        }
        return prospectusWsApi.getProspectus(prospectusId, storeId).map { it.toProspectus() }
            .doOnSuccess { cacheProspectus.put(prospectusId.toString(), it) }
            .onErrorResumeNext {
                cacheProspectus.get(prospectusId.toString())?.let { Single.just(it) }
                    ?: Single.error(it)
            }
    }

    override fun getProspectusProductsAndFilters(
        prospectusId: Long,
        forceLoad: Boolean,
        query: String?,
        universes: List<Int>,
        brands: List<String>,
        storeId: String,
    ): Single<ProspectusProducts> {
        val key =
            "$prospectusId:${query.orEmpty()}:${universes.joinToString("+")}:" +
                "${brands.joinToString("+")}:$storeId:2"

        val fromCache = if (!forceLoad) {
            cacheProductList.get(key)?.let {
                Single.just(it)
            }
        } else {
            null
        }

        val queryBrands = brands.joinToString(",").nullIfEmpty()
        val queryUniverses = universes.joinToString(",").nullIfEmpty()
        val finalCall = fromCache
            ?: kotlin.run {
                prospectusWsApi.getProspectusProducts(
                    prospectusCode = prospectusId,
                    storeId = storeId,
                    brands = queryBrands,
                    searchTerm = query,
                    universes = queryUniverses,
                )
                    .doOnSuccess { cacheProductList.put(key, it) }
            }

        return finalCall.map { it.toProspectusProducts() }
    }
}
