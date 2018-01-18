package com.intermarche.moninter.domain.store.prospectus

import org.threeten.bp.ZonedDateTime

data class Prospectus(val name: String,
                      val thumbnailUrl: String,
                      val validityStartDate: ZonedDateTime,
                      val validityEndDate: ZonedDateTime,
                      val catalogUrl: String)