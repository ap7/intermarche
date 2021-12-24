package com.intermarche.moninter.data.network.mobileLanding

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.MOBILE_LANDING_REMOTE_KEY
import io.reactivex.Single

class MobileLandingImp(private val remoteConfigContract: RemoteConfigContract) :
    MobileLandingRepository {

    override fun getMobileLanding(): Single<Map<String, List<MobileLandingItem>>> {
        return remoteConfigContract.getRemoteConfigString(MOBILE_LANDING_REMOTE_KEY).map {
            val type = object : TypeToken<Map<String, List<MobileLandingItem>>>() {}.type
            GsonBuilder().create().fromJson<Map<String, List<MobileLandingItem>>>(it, type)
        }.firstOrError()
    }
}
