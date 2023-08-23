package com.intermarche.moninter.data.incidents

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsFrequency
import com.intermarche.moninter.domain.incidents.IncidentsType
import com.intermarche.moninter.domain.incidents.StatusIncidents

@Keep
data class IncidentJson(
    @SerializedName("frequency") val frequency: String,
    @SerializedName("type") val type: String,
    @SerializedName("status") val status: String,
)

fun IncidentJson.toDomain(): Incident {
    return Incident(
        frequency = IncidentsFrequency.values().first { it.key == frequency },
        incidentsType = IncidentsType.values().first { it.key == type },
        statusIncidents = StatusIncidents.values().first { it.key == status },
    )
}
