package com.intermarche.moninter.ui.home

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.system.StringResource
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

data class UiProspectus(val name: String,
                        val thumbnailUrl: String,
                        val validity: String,
                        val catalogUrl: String)

fun Prospectus.toUiProspectus(stringResource: StringResource) = UiProspectus(
        name = name,
        thumbnailUrl = thumbnailUrl,
        validity = stringResource.getValue(R.string.home_prospectus_list_item_validity,
                                           validityStartDate.toLabel(),
                                           validityEndDate.toLabel()),
        catalogUrl = catalogUrl)

internal fun ZonedDateTime.toLabel(): String = withZoneSameInstant(ZoneId.systemDefault()).format(DAY_MONTH_FORMATTER)

internal val DAY_MONTH_FORMATTER = DateTimeFormatter.ofPattern("dd/MM")