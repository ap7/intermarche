package com.intermarche.moninter.domain.incidents

data class Incident(
    val frequency: IncidentsFrequency,
    val incidentsType: IncidentsType,
    val statusIncidents: StatusIncidents
)

enum class IncidentsFrequency(val key: String) {
    ALWAYS(key = "always"), ONCE("once")
}

enum class StatusIncidents(val key: String) {
    LIVE("live"), CLOSED("closed")
}

enum class IncidentsType(val key: String) {
    PEL("PEL")
}
