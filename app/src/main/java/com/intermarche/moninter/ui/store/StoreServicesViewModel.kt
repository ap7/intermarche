package com.intermarche.moninter.ui.store

import com.intermarche.moninter.domain.store.Store.Service

/**
 * View Model describing a store service
 */
class StoreServicesViewModel(modelServices: List<Service>) {
    val isShown = modelServices.isNotEmpty()
    val services = modelServices.map { StoreServiceViewModel(it) }
}


class StoreServiceViewModel(service: Service) {
    val serviceName = service.serviceName
    val icon = service.getIcon()
}

