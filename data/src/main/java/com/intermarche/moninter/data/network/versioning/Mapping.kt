package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.data.network.versioning.VersionResponseJson.ApplicationJson
import com.intermarche.moninter.domain.versioning.AppVersionInfos

internal fun ApplicationJson.toVersionInfos() = AppVersionInfos(status = toStatus(),
                                                                lastAppVersion = lastAvailableVersion,
                                                                lastAppUrl = lastAvailableVersionUrl,
                                                                message = update?.let { AppVersionInfos.Message(it.title, it.message) })

private fun ApplicationJson.toStatus() = when (status) {
    STATUS_BLOCKED -> if (installedVersion == lastAvailableVersion) AppVersionInfos.Status.BLOCKED else AppVersionInfos.Status.MANDATORY_UPDATE
    STATUS_DEPRECATED -> AppVersionInfos.Status.OPTIONAL_UPDATE
    STATUS_NOT_FOUND -> AppVersionInfos.Status.NOT_FOUND
    else -> AppVersionInfos.Status.UP_TO_DATE
}

private const val STATUS_DEPRECATED = "deprecated"
private const val STATUS_UP_TO_DATE = "validated"
private const val STATUS_BLOCKED = "blocked"
private const val STATUS_NOT_FOUND = "not_found"