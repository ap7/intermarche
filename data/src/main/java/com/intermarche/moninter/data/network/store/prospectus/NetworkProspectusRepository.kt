package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.nullIfEmpty
import io.reactivex.Single

class NetworkProspectusRepository(
    private val prospectusApi: ProspectusApi,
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

        return if (FeatureFlippingConfig.isProspectusItmEnabled()) {
            prospectusWsApi.getProspectuses(storeId)
        } else {
            prospectusApi.getProspectuses(storeId).map {
                if (it.isSuccessful) {
                    // 204 no pros for pdv
                    if (it.code() == 204) {
                        emptyList()
                    } else {
                        it.body()?.homeProspectuses
                    }
                } else throw Throwable(it.message())
            }
        }
            .map { list -> list.map { it.toHomeProspectus(FeatureFlippingConfig.isProspectusItmEnabled()) } }
            .doOnSuccess { cacheHomeProspectus.put(storeId, it.toTypedArray()) }
            .onErrorResumeNext {
                val cachedValue = cacheHomeProspectus.get(storeId)?.toList()
                if (cachedValue != null) Single.just(cachedValue) else Single.error(it)
            }
    }

    override fun getProspectus(
        prospectusId: Int,
        forceLoad: Boolean,
        storeId: String
    ): Single<Prospectus> {
        if (!forceLoad) {
            cacheProspectus.get(prospectusId.toString())?.let {
                return Single.just(it)
            }
        }
        return if (FeatureFlippingConfig.isProspectusItmEnabled()) {
            prospectusWsApi.getProspectus(prospectusId, storeId)
        } else {
            prospectusApi.getProspectus(prospectusId).map { it.catalog }
        }.map { it.toProspectus() }
            .doOnSuccess { cacheProspectus.put(prospectusId.toString(), it) }
            .onErrorResumeNext {
                cacheProspectus.get(prospectusId.toString())?.let { Single.just(it) }
                    ?: Single.error(it)
            }
    }

    override fun getProspectusProductsAndFilters(
        prospectusId: Int,
        forceLoad: Boolean,
        query: String?,
        universes: List<Int>,
        brands: List<String>,
        storeId: String
    ): Single<ProspectusProducts> {
        val key =
            "$prospectusId:${query.orEmpty()}:${universes.joinToString("+")}:${brands.joinToString("+")}:$storeId:${if (FeatureFlippingConfig.isProspectusItmEnabled()) 2 else 1}"

        val fromCache = if (!forceLoad) {
            cacheProductList.get(key)?.let {
                Single.just(it)
            }
        } else null

        val queryBrands = brands.joinToString(",").nullIfEmpty()
        val queryUniverses = universes.joinToString(",").nullIfEmpty()
        val finalCall = fromCache
            ?: kotlin.run {
                if (FeatureFlippingConfig.isProspectusItmEnabled()) {
                    prospectusWsApi.getProspectusProducts(
                        prospectusCode = prospectusId,
                        storeId = storeId,
                        brands = queryBrands,
                        searchTerm = query,
                        universes = queryUniverses
                    )
                } else {
                    prospectusApi.getCatalog(prospectusId, query, queryBrands, queryUniverses)
                }
                    .doOnSuccess { cacheProductList.put(key, it) }
            }

        return finalCall.map { it.toProspectusProducts() }
    }
}
