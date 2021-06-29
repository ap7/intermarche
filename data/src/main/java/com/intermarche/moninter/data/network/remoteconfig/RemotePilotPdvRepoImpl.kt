package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.remoteconfig.PilotPdv
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.featureflipping.PILOT_PDV_REMOTE_KEY
import io.reactivex.Single

class RemotePilotPdvRepoImpl(val remoteConfigContract: RemoteConfigContract) : RemotePilotPdvRepo {

    override fun getPilotPdvList(): Single<PilotPdv> {
        return remoteConfigContract.getRemoteConfigString(PILOT_PDV_REMOTE_KEY)
                .map {
                    GsonBuilder().create().fromJson(it, PilotPdvJson::class.java).toDomain()
                }.firstOrError()
    }
}

data class PilotPdvJson(
        @SerializedName("cacom") val cacomPilotPdvList: List<String>?,
        @SerializedName("full_investi") val fullInvestiPilotPdvList: List<String>?,
        @SerializedName("consigne_sac") val bagManagementPilotPdvList: List<String>?,
        @SerializedName("bilan_conso") val bilanConsoPdvList: List<String>?
) {
    fun toDomain() = PilotPdv(
            cacomPilotPdvList = cacomPilotPdvList ?: emptyList(),
            fullInvestiPilotPdvList = fullInvestiPilotPdvList ?: emptyList(),
            bagManagementPilotPdvList = bagManagementPilotPdvList ?: emptyList(),
            bilanConsoPdvList = bilanConsoPdvList ?: emptyList())
}
