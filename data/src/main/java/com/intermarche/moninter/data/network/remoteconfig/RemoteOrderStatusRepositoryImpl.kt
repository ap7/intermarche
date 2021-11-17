package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusRepository
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.featureflipping.REMOTE_ORDER_STATUS_KEY
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Single

class RemoteOrderStatusRepositoryImpl(val remoteConfigContract: RemoteConfigContract) : RemoteOrderStatusRepository {

    override fun fetchRemoteOrderStatusConfig(): Single<RemoteOrderStatusConfig> {
       return remoteConfigContract.getRemoteConfigString(REMOTE_ORDER_STATUS_KEY)
                .map {
                    GsonBuilder().create().fromJson(it, RemoteOrderStatusConfig::class.java)
                }.firstOrError()
    }
}