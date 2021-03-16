package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.remoteconfig.Banner
import com.intermarche.moninter.domain.remoteconfig.Banner.Type
import com.intermarche.moninter.domain.remoteconfig.RemoteBannersRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.BANNER_REMOTE_KEY
import io.reactivex.Single

class RemoteBannersRepositoryImpl(val remoteConfigContract: RemoteConfigContract) : RemoteBannersRepository {

    override fun getBanners(): Single<List<Banner>> {
        return remoteConfigContract.getRemoteConfigString(BANNER_REMOTE_KEY)
                .map {
                    val type = object : TypeToken<List<Banner>>() {}.type
                    GsonBuilder().create().fromJson<List<Banner>>(it, type)
                }.firstOrError()
    }

    override fun getBannerById(bannerId: Type): Single<Banner> {
        return getBanners().map {
            it.find { it.id == bannerId } ?: throw NoDataAvailableException()
        }
    }
}
