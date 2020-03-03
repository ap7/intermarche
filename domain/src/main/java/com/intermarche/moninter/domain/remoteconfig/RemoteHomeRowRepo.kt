package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Observable

interface RemoteHomeRowRepo {
    fun fetchRemoteHomeRowModel(): Observable<List<HomeRemoteRowModel>>
}