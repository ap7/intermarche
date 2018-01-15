package com.intermarche.moninter.domain.versioning

import org.parceler.Parcel
import org.parceler.ParcelConstructor

data class AppVersionInfos(val status: Status,
                           val lastAppVersion: String,
                           val lastAppUrl: String,
                           val message: Message?) {

    @Parcel(Parcel.Serialization.BEAN)
    data class Message @ParcelConstructor constructor(val title: String,
                                                      val text: String)

    enum class Status { UP_TO_DATE, BLOCKED, OPTIONAL_UPDATE, MANDATORY_UPDATE, NOT_FOUND }
}

