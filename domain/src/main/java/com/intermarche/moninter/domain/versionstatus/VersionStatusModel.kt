package com.intermarche.moninter.domain.versionstatus


data class VersionStatusModel(
        val blockedVersions: List<String?>?,
        val deprecatedVersions: List<String?>?,
        val maintenance: String?
)