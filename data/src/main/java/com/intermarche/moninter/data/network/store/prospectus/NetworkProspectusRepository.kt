package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import io.reactivex.Single

class NetworkProspectusRepository(private val prospectusApi: ProspectusApi) : ProspectusRepository {

    override fun getProspectuses(storeId: String): Single<List<Prospectus>> {
        return prospectusApi.getProspectuses(storeId.toInt())
                .flatMap { response ->
                    if (response.code == 200) Single.create<List<Prospectus>> { emitter -> emitter.onSuccess(response.prospectuses.map { it.toProspectus() }) }
                    else Single.error(BusinessException())
                }
    }
}
