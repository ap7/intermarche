package com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus

import android.annotation.SuppressLint
import com.intermarche.moninter.ext.rx.ItmSchedulers
import timber.log.Timber

class GetRemoteOrderStatusConfigUseCase(private val remoteOrderStatusRepository: RemoteOrderStatusRepository) {

    var remoteOrderStatusConfig: RemoteOrderStatusConfig? = null

    @SuppressLint("CheckResult")
    fun execute() {
        remoteOrderStatusRepository.fetchRemoteOrderStatusConfig()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({
                               remoteOrderStatusConfig = it
                           }, {
                               Timber.e(it)
                           })
    }
}