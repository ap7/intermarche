package com.intermarche.moninter.domain.search

import androidx.annotation.Keep

@Keep
data class LastSearchQuery(val id: Long, val query: String, val timestamp: Long)
