package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import io.reactivex.Single

class NetworkProspectusRepository(private val prospectusApi: ProspectusApi, private val cache: Cache<Array<Prospectus>>) : ProspectusRepository {

    override fun getProspectuses(storeId: String, forceLoad: Boolean): Single<List<Prospectus>> {

        if (!forceLoad) {
            cache.get(storeId)?.let {
                return Single.just(it.toList())
            }
        }

        return prospectusApi.getProspectuses(storeId.toInt())
                .flatMap { response ->
                    if (response.code == 200) Single.create<List<Prospectus>> { emitter -> emitter.onSuccess(response.prospectuses.map { it.toProspectus() }) }
                    else Single.error(BusinessException())
                }
                .doOnSuccess { cache.put(storeId, it.toTypedArray()) }
                .onErrorReturn { cache.get(storeId)?.let { it.toList() } ?: emptyList() }
    }
}
