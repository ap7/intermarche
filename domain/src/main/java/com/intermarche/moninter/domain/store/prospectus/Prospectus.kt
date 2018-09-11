package com.intermarche.moninter.domain.store.prospectus

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Prospectus(val pages: List<ProspectusPage>) : Parcelable {
    @Parcelize
    data class ProspectusPage(val pageImageUrl: String, val position: Int) : Parcelable
}
