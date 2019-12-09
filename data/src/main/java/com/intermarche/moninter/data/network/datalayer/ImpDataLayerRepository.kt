package com.intermarche.moninter.data.network.datalayer

import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.datalayer.DataLayerRepository
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers

class ImpDataLayerRepository(private val dataLayerApi: DataLayerApi) : DataLayerRepository {

    override fun getDataLayer(pdvId: String): Single<DataLayer> {
        return dataLayerApi.getDataLayerUser(pdvId)
                .map {
                    it.toDomain()
                }
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())


    }
}