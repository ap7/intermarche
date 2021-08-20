package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Single

interface RemotePilotPdvRepo {
    fun getPilotPdvList(type: PilotPdvListType): Single<List<String>>

    enum class PilotPdvListType {
        PILOT_CACOM,
        PILOT_STICKERS,
        PILOT_BAG_MANAGEMENT,
        PILOT_BILAN_CONSO
    }
}
