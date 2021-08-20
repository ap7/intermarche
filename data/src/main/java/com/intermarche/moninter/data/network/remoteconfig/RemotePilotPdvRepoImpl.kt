package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo.PilotPdvListType.*
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.featureflipping.PILOT_PDV_REMOTE_KEY
import io.reactivex.Single

class RemotePilotPdvRepoImpl(val remoteConfigContract: RemoteConfigContract) : RemotePilotPdvRepo {

    override fun getPilotPdvList(type: RemotePilotPdvRepo.PilotPdvListType): Single<List<String>> {
        return remoteConfigContract.getRemoteConfigString(PILOT_PDV_REMOTE_KEY)
                .map {
                    val lists = GsonBuilder().create().fromJson(it, PilotPdvJson::class.java)
                    when(type) {
                        PILOT_CACOM -> lists.cacomPilotPdvList
                        PILOT_STICKERS -> lists.fullInvestiPilotPdvList
                        PILOT_BAG_MANAGEMENT -> lists.bagManagementPilotPdvList
                        PILOT_BILAN_CONSO -> lists.bilanConsoPdvList
                    }?: emptyList()
                }.firstOrError()
    }
}

data class PilotPdvJson(
        @SerializedName("cacom") val cacomPilotPdvList: List<String>?,
        @SerializedName("full_investi") val fullInvestiPilotPdvList: List<String>?,
        @SerializedName("consigne_sac") val bagManagementPilotPdvList: List<String>?,
        @SerializedName("bilan_conso") val bilanConsoPdvList: List<String>?
)
