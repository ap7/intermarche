package com.intermarche.moninter.domain.versioning

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
data class AppVersionInfos(
    val status: Status,
    val lastAppVersion: String?,
    val lastAppUrl: String,
    val message: Message?,
) {

    @Parcelize
    @Keep
    data class Message(
        val title: String,
        val text: String,
    ) : Parcelable

    @Keep
    enum class Status { UP_TO_DATE, BLOCKED, OPTIONAL_UPDATE, MANDATORY_UPDATE, NOT_FOUND }
}
