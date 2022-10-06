package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.utils.nullIfEmpty
import io.reactivex.Single

class NetworkProspectusRepository(
    private val prospectusWsApi: ProspectusITMApi,
    private val cacheHomeProspectus: Cache<Array<HomeProspectus>>,
    private val cacheProspectus: Cache<Prospectus>,
    private val cacheProductList: Cache<ProspectusProductListResponseJson>
) : ProspectusRepository {

    override fun getHomeProspectuses(
        storeId: String,
        forceLoad: Boolean
    ): Single<List<HomeProspectus>> {
        if (!forceLoad) {
            cacheHomeProspectus.get(storeId)?.let {
                return Single.just(it.toList())
            }
        }

        return prospectusWsApi.getProspectuses(storeId)
            .map { list -> list.map { it.toHomeProspectus() } }
            .doOnSuccess { cacheHomeProspectus.put(storeId, it.toTypedArray()) }
            .onErrorResumeNext {
                val cachedValue = cacheHomeProspectus.get(storeId)?.toList()
                if (cachedValue != null) Single.just(cachedValue) else Single.error(it)
            }
    }

    override fun getProspectus(
        prospectusId: Long,
        forceLoad: Boolean,
        storeId: String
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
        storeId: String
    ): Single<ProspectusProducts> {
        val key =
            "$prospectusId:${query.orEmpty()}:${universes.joinToString("+")}:" +
                "${brands.joinToString("+")}:$storeId:2"

        val fromCache = if (!forceLoad) {
            cacheProductList.get(key)?.let {
                Single.just(it)
            }
        } else null

        val queryBrands = brands.joinToString(",").nullIfEmpty()
        val queryUniverses = universes.joinToString(",").nullIfEmpty()
        val finalCall = fromCache
            ?: kotlin.run {
                prospectusWsApi.getProspectusProducts(
                    prospectusCode = prospectusId,
                    storeId = storeId,
                    brands = queryBrands,
                    searchTerm = query,
                    universes = queryUniverses
                )
                    .doOnSuccess { cacheProductList.put(key, it) }
            }

        return finalCall.map { it.toProspectusProducts() }
    }
}
