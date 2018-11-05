package com.intermarche.moninter.ui.home

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.defaultZone
import com.intermarche.moninter.utils.format
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

data class UiHomeProspectus(val homeProspectus: HomeProspectus,
                            val name: String,
                            val thumbnailUrl: String,
                            val validity: String,
                            val catalogUrl: String,
                            val catalogId: Int)

fun HomeProspectus.toUiHomeProspectus(androidResources: AndroidResources,
                                      zoneId: ZoneId = defaultZone) = UiHomeProspectus(
        homeProspectus = this,
        name = name,
        thumbnailUrl = thumbnailUrl,
        validity = androidResources.getString(R.string.home_prospectus_list_item_validity,
                                              validityStartDate.toLabel(zoneId),
                                              validityEndDate.toLabel(zoneId)),
        catalogUrl = catalogUrl,
        catalogId = catalogId)

internal fun ZonedDateTime.toLabel(zoneId: ZoneId): String = format(DAY_MONTH_FORMATTER, zoneId)

internal val DAY_MONTH_FORMATTER = DateTimeFormatter.ofPattern("dd/MM")