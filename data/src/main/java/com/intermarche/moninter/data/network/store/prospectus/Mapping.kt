package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

internal fun HomeProspectusResponseJson.HomeProspectusJson.toHomeProspectus() = HomeProspectus(name = name,
                                                                                               thumbnailUrl = thumbnailUrl,
                                                                                               validityStartDate = validityStartDate.toDate(),
                                                                                               validityEndDate = validityEndDate.toDate(),
                                                                                               catalogUrl = catalogUrl,
                                                                                               catalogId = catalogId)

private fun String.toDate() = toZonedDateTime(DATE_FORMATTER)
private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssZ")


internal fun ProspectusResponseJson.toProspectus() = Prospectus(catalog.pages.flatMap { it.doublepage }
                                                                        .distinctBy { it.prospectusPageUrl }
                                                                        .mapIndexed { index: Int, prospectusPageJson: ProspectusPageJson -> ProspectusPage(prospectusPageJson.prospectusPageUrl, index) })

