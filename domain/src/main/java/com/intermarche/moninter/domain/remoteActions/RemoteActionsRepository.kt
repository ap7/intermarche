package com.intermarche.moninter.domain.remoteActions

import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

interface RemoteActionsRepository {
    fun getRemoteActions(storeId: String): Single<Optional<RemoteActions>>
}

