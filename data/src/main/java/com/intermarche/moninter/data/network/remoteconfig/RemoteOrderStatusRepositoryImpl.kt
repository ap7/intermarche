package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusRepository
import com.intermarche.moninter.featureflipping.REMOTE_ORDER_STATUS_KEY
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RemoteOrderStatusRepositoryImpl(
    private val remoteConfigContract: RemoteConfigContract,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : RemoteOrderStatusRepository {
    override suspend fun fetchRemoteOrderStatusConfig(): Result<RemoteOrderStatusConfig> {
        return withContext(backgroundDispatcher) {
            remoteConfigContract.getRemoteConfigStringSuspend(REMOTE_ORDER_STATUS_KEY).mapCatching {
                GsonBuilder().create().fromJson(it, RemoteOrderStatusConfig::class.java)
            }
        }
    }
}
