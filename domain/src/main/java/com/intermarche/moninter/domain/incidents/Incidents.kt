package com.intermarche.moninter.domain.incidents

import androidx.annotation.Keep

@Keep
data class Incident(
    val frequency: IncidentsFrequency,
    val incidentsType: IncidentsType,
    val statusIncidents: StatusIncidents,
)

@Keep
enum class IncidentsFrequency(val key: String) {
    ALWAYS(key = "always"), ONCE("once")
}

@Keep
enum class StatusIncidents(val key: String) {
    LIVE("live"), CLOSED("closed")
}

@Keep
enum class IncidentsType(val key: String) {
    PEL("PEL"),
}

@Keep
data class GlobalIncident(
    val message: String,
    val id: String,
    val title: String?,
    val severity: GlobalIncidentSeverity,
    val specificStores: List<String>? = emptyList(),
)

enum class GlobalIncidentSeverity {
    CRITICAL, WARNING
}
