package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

interface ProspectusRepository {
    fun getProspectuses(storeId: String): Single<List<Prospectus>>
}