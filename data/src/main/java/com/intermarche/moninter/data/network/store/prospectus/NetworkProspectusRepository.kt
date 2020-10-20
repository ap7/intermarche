package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.utils.nullIfEmpty
import io.reactivex.Single

class NetworkProspectusRepository(private val prospectusApi: ProspectusApi,
                                  private val prospectusApiLegacy: ProspectusApiLegacy,
                                  private val cacheHomeProspectus: Cache<Array<HomeProspectus>>,
                                  private val cacheProspectus: Cache<Prospectus>,
                                  private val cacheProductList: Cache<ProspectusProductListResponseJson>) : ProspectusRepository {


    override fun getHomeProspectuses(storeId: String, forceLoad: Boolean): Single<List<HomeProspectus>> {

        if (!forceLoad) {
            cacheHomeProspectus.get(storeId)?.let {
                return Single.just(it.toList())
            }
        }

        return (if (LocalFeatureFlipping.isCacomEnabled()) prospectusApi.getProspectuses(storeId) else prospectusApiLegacy.getProspectusesLegacy(storeId))
                .flatMap { response ->
                    if (response.code == 200) Single.create<List<HomeProspectus>> { emitter -> emitter.onSuccess(response.homeProspectuses.map { it.toHomeProspectus() }) }
                    else Single.error(BusinessException())
                }
                .doOnSuccess { cacheHomeProspectus.put(storeId, it.toTypedArray()) }
                .onErrorReturn { cacheHomeProspectus.get(storeId)?.toList() ?: emptyList() }
    }

    override fun getProspectus(prospectusId: Int, forceLoad: Boolean): Single<Prospectus> {
        if (!forceLoad) {
            cacheProspectus.get(prospectusId.toString())?.let {
                return Single.just(it)
            }
        }

        return (if (LocalFeatureFlipping.isCacomEnabled()) prospectusApi.getProspectus(prospectusId) else prospectusApiLegacy.getProspectusLegacy(prospectusId))
                .map { it.toProspectus() }
                .doOnSuccess { cacheProspectus.put(prospectusId.toString(), it) }
                .onErrorResumeNext {
                    cacheProspectus.get(prospectusId.toString())?.let { Single.just(it) }
                            ?: Single.error(it)
                }
    }

    override fun getProspectusProductsAndFilters(prospectusId: Int, forceLoad: Boolean, query: String?, universes: List<Int>, brands: List<String>): Single<ProspectusProducts> {
        val key = "$prospectusId:${query.orEmpty()}:${universes.joinToString("+")}:${brands.joinToString("+")}"

        val fromCache = if (!forceLoad) {
            cacheProductList.get(key)?.let {
                Single.just(it)
            }
        } else null

        val queryBrands = brands.joinToString(",").nullIfEmpty()
        val queryUniverses = universes.joinToString(",").nullIfEmpty()
        val finalCall = fromCache
                ?: (if (LocalFeatureFlipping.isCacomEnabled()) prospectusApi.getCatalog(prospectusId, query, queryBrands, queryUniverses) else prospectusApiLegacy.getCatalogLegacy(prospectusId, query, queryBrands, queryUniverses))
                        .doOnSuccess { cacheProductList.put(key, it) }

        return finalCall.map { it.toProspectusProducts() }
    }
}
