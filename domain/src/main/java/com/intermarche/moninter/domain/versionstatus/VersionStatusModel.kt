package com.intermarche.moninter.domain.versionstatus

import androidx.annotation.Keep

@Keep
data class VersionStatusModel(
    val blockedVersions: List<String?>?,
    val deprecatedVersions: List<String?>?,
    val maintenance: String?,
)
