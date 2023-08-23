package com.intermarche.moninter.domain.store.prospectus

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZonedDateTime

@Parcelize
@Keep
data class ProspectusSummary(
    val name: String,
    val thumbnailUrl: String,
    val validityStartDate: ZonedDateTime,
    val validityEndDate: ZonedDateTime,
    val catalogUrl: String,
    val catalogId: Long,
    val campaignDesignation: String? = null,
) : Parcelable
