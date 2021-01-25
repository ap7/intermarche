package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.remoteconfig.PilotPdv
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.featureflipping.PILOT_PDV_REMOTE_KEY
import io.reactivex.Single

class RemotePilotPdvRepoImpl(val remoteConfigContract: RemoteConfigContract) : RemotePilotPdvRepo {

    override fun getPilotPdvList(): Single<PilotPdv> {
        return remoteConfigContract.getRemoteConfigString(PILOT_PDV_REMOTE_KEY)
                .map {
                    GsonBuilder().create().fromJson(it, PilotPdv::class.java)
                }.firstOrError()
    }
}