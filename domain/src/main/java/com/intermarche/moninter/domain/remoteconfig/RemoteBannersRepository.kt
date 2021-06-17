package com.intermarche.moninter.domain.remoteconfig

import com.intermarche.moninter.domain.remoteconfig.Banner.Type
import io.reactivex.Single

interface RemoteBannersRepository {
    fun getBanners(): Single<List<Banner>>

    fun getBannerById(bannerId: Type): Single<Banner>
}
