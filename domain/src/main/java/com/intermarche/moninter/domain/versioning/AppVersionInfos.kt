package com.intermarche.moninter.domain.versioning

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

data class AppVersionInfos(val status: Status,
                           val lastAppVersion: String?,
                           val lastAppUrl: String,
                           val message: Message?) {

    @Parcelize
    data class Message(val title: String,
                       val text: String) : Parcelable

    enum class Status { UP_TO_DATE, BLOCKED, OPTIONAL_UPDATE, MANDATORY_UPDATE, NOT_FOUND }
}

