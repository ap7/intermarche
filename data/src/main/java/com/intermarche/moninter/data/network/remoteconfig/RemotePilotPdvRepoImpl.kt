package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo.PilotPdvListType.*
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.featureflipping.PILOT_PDV_REMOTE_KEY
import io.reactivex.Single
import com.google.gson.reflect.TypeToken

class RemotePilotPdvRepoImpl(val remoteConfigContract: RemoteConfigContract) : RemotePilotPdvRepo {
    override fun getPilotPdvList(key: String): Single<List<String>> {
        val type = object : TypeToken<Map<String, List<String>?>>() {}.type
        return remoteConfigContract.getRemoteConfigString(PILOT_PDV_REMOTE_KEY)
                .map {
                    val map = GsonBuilder().create().fromJson<Map<String, List<String>?>>(it, type)
                    map.get(key) ?: emptyList()
                }.firstOrError()
    }
}
