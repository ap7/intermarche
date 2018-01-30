package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.utils.toZonedDateTime
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import org.threeten.bp.format.DateTimeFormatter

internal fun ProspectusResponseJson.ProspectusJson.toProspectus() = Prospectus(name = name,
                                                                               thumbnailUrl = thumbnailUrl,
                                                                               validityStartDate = validityStartDate.toDate(),
                                                                               validityEndDate = validityEndDate.toDate(),
                                                                               catalogUrl = catalogUrl)

private fun String.toDate() = toZonedDateTime(DATE_FORMATTER)
private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssZ")


