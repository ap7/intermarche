package com.intermarche.moninter.domain.search

import java.sql.Timestamp

data class LastSearchQuery(val id: Long, val query: String, val timestamp: Long)