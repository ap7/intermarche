package com.intermarche.moninter.domain.remoteconfig

import android.os.Parcelable
import io.reactivex.Single
import kotlinx.android.parcel.Parcelize

interface RemotePilotPdvRepo {
    fun getPilotPdvList(): Single<PilotPdv>
}

@Parcelize
data class PilotPdv(
        val cacomPilotPdvList: List<String>,
        val fullInvestiPilotPdvList: List<String>,
        val bagManagementPilotPdvList: List<String>,
        val bilanConsoPdvList: List<String>
) : Parcelable
