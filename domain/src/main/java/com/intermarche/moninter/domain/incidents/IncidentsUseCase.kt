package com.intermarche.moninter.domain.incidents

import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ALWAYS
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ONCE
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import io.reactivex.Single

class IncidentsUseCase(private val repository: IncidentsRepository) {
    fun fetchIncidentByType(type: IncidentsType): Single<Incident> {
        return repository.getIncidentByType(type)
                .map {
                    when (it.statusIncidents) {
                        LIVE -> {
                            when (it.frequency) {
                                ALWAYS -> {
                                    repository.setIncidentHandledByType(type)
                                    it
                                }
                                ONCE -> {
                                    if (!repository.isIncidentHandledByType(type)) {
                                        repository.setIncidentHandledByType(type)
                                        it
                                    } else {
                                        throw Throwable("Incident already handled ")
                                    }
                                }
                            }
                        }
                        CLOSED -> {
                            if (repository.isIncidentHandledByType(type)) {
                                repository.clearIncidentHandledByType(type)
                                it
                            } else {
                                throw Throwable("Incident already handled ")
                            }
                        }
                    }
                }
    }
}
