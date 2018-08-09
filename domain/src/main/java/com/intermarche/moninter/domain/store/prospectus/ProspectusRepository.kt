package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

interface ProspectusRepository {
    fun getProspectuses(storeId: String, forceLoad: Boolean = false): Single<List<Prospectus>>
}