package com.intermarche.moninter.data.remoteActions

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.remoteActions.RemoteActions
import com.intermarche.moninter.domain.remoteActions.RemoteActionsRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.REMOTE_ACTIONS
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Single

class RemoteActionsRepositoryImp(val remoteConfigContract: RemoteConfigContract) :
    RemoteActionsRepository {
    override fun getRemoteActions(storeId: String): Single<Optional<RemoteActions>> {
        return remoteConfigContract.getRemoteConfigString(REMOTE_ACTIONS)
            .map {
                GsonBuilder().create().fromJson(it, RemoteActionJson::class.java)
            }
            .firstOrError()
            .map {
                val actionJson = it.actions
                if (storeId in it.storeIds && actionJson != null) {
                    Optional(
                        RemoteActions(
                            restData = actionJson.restData,
                            logout = actionJson.logout,
                        ),
                    )
                } else {
                    empty()
                }
            }
    }
}
