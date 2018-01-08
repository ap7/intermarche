package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.domain.versioning.AppVersionInfos

fun VersionResponseJson.ApplicationJson.toVersionInfos() = AppVersionInfos(lastAvailableVersion = lastAvailableVersion,
                                                                           updateInfos = if (status in arrayOf(STATUS_DEPRECATED, STATUS_BLOCKED)) {
                                                                               AppVersionInfos.UpdateInfos(isMandatory = status == STATUS_BLOCKED,
                                                                                                           title = update!!.title,
                                                                                                           message = update.message,
                                                                                                           appUrl = lastAvailableVersionUrl)
                                                                           } else {
                                                                               null
                                                                           })

private const val STATUS_DEPRECATED = "deprecated"
private const val STATUS_UP_TO_DATE = "validated"
private const val STATUS_BLOCKED = "blocked"