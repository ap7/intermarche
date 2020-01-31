package com.intermarche.moninter.domain.home

import io.reactivex.Single

interface TGTGRepository {
    fun getTGTGLinks(pdvId: String): Single<TGTGLink>
}
