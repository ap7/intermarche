package com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus

import android.annotation.SuppressLint

class GetRemoteOrderStatusConfigUseCase(
    private val remoteOrderStatusRepository: RemoteOrderStatusRepository,
) {

    var remoteOrderStatusConfig: RemoteOrderStatusConfig? = null

    @SuppressLint("CheckResult")
    suspend fun execute(): Result<RemoteOrderStatusConfig> {
        return remoteOrderStatusConfig?.let {
            Result.success(it)
        } ?: kotlin.run {
            val orderStatusConfigResult = remoteOrderStatusRepository.fetchRemoteOrderStatusConfig()
            remoteOrderStatusConfig = orderStatusConfigResult.getOrNull()
            orderStatusConfigResult
        }
    }
}
