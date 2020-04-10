package com.intermarche.moninter.data.network.home

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import io.reactivex.Observable

class RemoteHomeRowRepoImpl(val remoteConfigContract: RemoteConfigContract) : RemoteHomeRowRepo {

    override fun fetchRemoteHomeRowModel(): Observable<List<HomeRemoteRowModel>> {
        return remoteConfigContract.getRemoteConfigString("edito").map {
            GsonBuilder().create().fromJson(it, EditoResponse::class.java).home
        }
    }

}