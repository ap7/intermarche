package com.intermarche.moninter.domain.remoteActions

import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

class RemoteActionUseCase (private val remoteActionsRepository: RemoteActionsRepository) {
    fun execute(storeId:String): Single<Optional<RemoteActions>> {
        return remoteActionsRepository.getRemoteActions(storeId)
                .subscribeOn(ItmSchedulers.io())

    }
}