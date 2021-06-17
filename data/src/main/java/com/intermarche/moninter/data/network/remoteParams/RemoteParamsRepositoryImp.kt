package com.intermarche.moninter.data.network.remoteParams

import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.REMOTE_PARAMS
import io.reactivex.Single
import org.json.JSONObject

class RemoteParamsRepositoryImp(val remoteConfigContract: RemoteConfigContract) : RemoteParamsRepository {
    override fun getRemoteParams(): Single<JSONObject> {
        return remoteConfigContract.getRemoteConfigString(REMOTE_PARAMS)
                .firstOrError()
                .map {
                    JSONObject(it)
                }
    }
}