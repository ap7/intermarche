package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Observable

interface RemoteHomeRowRepo {
    fun fetchRemoteHomeRowModel(userProperties: MutableMap<String, Any?>): Observable<List<HomeRemoteRowModel>>
}
