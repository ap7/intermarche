package com.intermarche.moninter.domain.home

import io.reactivex.Observable

interface TGTGRepository {
    fun getTGTGLinks(pdvId: String): Observable<TGTGLink>
}
