package com.intermarche.moninter.data.network.remoteconfig

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.remoteconfig.Banner
import com.intermarche.moninter.domain.remoteconfig.Banner.Type
import com.intermarche.moninter.domain.remoteconfig.RemoteBannersRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.BANNER_REMOTE_KEY
import io.reactivex.Single
import org.threeten.bp.LocalDate
import java.lang.Exception
import java.util.Date

class RemoteBannersRepositoryImpl(
    private val remoteConfigContract: RemoteConfigContract,
    private val gson: Gson
) : RemoteBannersRepository {

    override fun getBanners(): Single<List<Banner>> {
        return remoteConfigContract.getRemoteConfigString(BANNER_REMOTE_KEY)
                .map { jsonStr ->
                    gson.fromJson<List<BannerJson>>(jsonStr, object : TypeToken<List<BannerJson>>() {}.type)
                        .mapNotNull { it.toDomain() }
                }.firstOrError()
    }

    override fun getBannerById(bannerId: Type): Single<Banner> {
        return getBanners().map {
            it.find { it.id == bannerId } ?: throw NoDataAvailableException()
        }
    }
}

data class BannerJson(
    @SerializedName("id") val id: Type?,
    @SerializedName("screen") val screen: String?,
    @SerializedName("url") val url: String?,
    @SerializedName("target") val target: String?,
    @SerializedName("startDate") val startDate: LocalDate?,
    @SerializedName("endDate") val endDate: LocalDate?
) {
    fun toDomain(): Banner? {
        return if (id != null && screen != null && url != null) {
            Banner(
                id = id,
                screen = screen,
                url = url,
                target = target,
                startDate = startDate,
                endDate = endDate
            )
        } else {
            null
        }
    }
}
