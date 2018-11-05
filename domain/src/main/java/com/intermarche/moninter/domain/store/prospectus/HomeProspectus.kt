package com.intermarche.moninter.domain.store.prospectus

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.ZonedDateTime

@Parcelize
data class HomeProspectus(val name: String,
                          val thumbnailUrl: String,
                          val validityStartDate: ZonedDateTime,
                          val validityEndDate: ZonedDateTime,
                          val catalogUrl: String,
                          val catalogId: Int) : Parcelable
