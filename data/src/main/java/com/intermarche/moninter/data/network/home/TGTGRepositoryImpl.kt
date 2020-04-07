package com.intermarche.moninter.data.network.home

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.home.TGTGLink
import com.intermarche.moninter.domain.home.TGTGRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Observable

class TGTGRepositoryImpl(val remoteConfigContract: RemoteConfigContract) : TGTGRepository {


    override fun getTGTGLinks(pdvId: String): Observable<TGTGLink> {
        return remoteConfigContract.getRemoteConfigString("tooGoodToGo").map { tgtgJson ->

            val tgtgList = GsonBuilder().create().fromJson(tgtgJson, Array<TGTGLink>::class.java)
            tgtgList.find { it.itmId == pdvId } ?: error("No link found for $pdvId")

        }
    }

}