package com.intermarche.moninter.domain.datalayer

import io.reactivex.Single

interface DataLayerRepository {
    fun getDataLayer():Single<DataLayer>
 }
