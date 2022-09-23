package com.intermarche.moninter.domain.remoteconfig

import androidx.annotation.Keep
import io.reactivex.Single

interface RemotePilotPdvRepo {
    fun getPilotPdvList(key: String): Single<List<String>>

    @Keep
    enum class PilotPdvListType(val key: String) {
        PILOT_STICKERS("full_investi"),
        PILOT_BAG_MANAGEMENT("consigne_sac"),
        PILOT_BILAN_CONSO("bilan_conso")
    }
}
