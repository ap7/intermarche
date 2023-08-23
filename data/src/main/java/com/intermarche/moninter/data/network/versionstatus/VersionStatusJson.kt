package com.intermarche.moninter.data.network.versionstatus

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.versionstatus.VersionStatusModel

@Keep
data class VersionStatusJson(
    @SerializedName("android")
    val androidVersion: AndroidVersion?,
)

@Keep
data class AndroidVersion(
    @SerializedName("blockedVersions")
    val blockedVersions: List<String?>?,
    @SerializedName("deprecatedVersions")
    val deprecatedVersions: List<String?>?,
    @SerializedName("maintenance")
    val maintenance: String?,
)

fun VersionStatusJson.toVersionStatusModel(): VersionStatusModel {
    return VersionStatusModel(
        androidVersion?.blockedVersions,
        androidVersion?.deprecatedVersions,
        androidVersion?.maintenance,
    )
}
