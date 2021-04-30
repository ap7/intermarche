package com.intermarche.moninter.domain.remoteconfig

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import io.reactivex.Single
import kotlinx.android.parcel.Parcelize

interface RemotePilotPdvRepo {
    fun getPilotPdvList(): Single<PilotPdv>
}

@Parcelize
data class PilotPdv(
    val cacomPilotPdvList: List<String>,
    val fullInvestiPilotPdvList: List<String>): Parcelable
