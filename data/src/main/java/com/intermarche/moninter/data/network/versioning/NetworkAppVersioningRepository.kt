package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.data.network.NotFoundException
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import io.reactivex.Single
import java.net.HttpURLConnection.HTTP_NOT_FOUND


class NetworkAppVersioningRepository(private val appVersioningApi: AppVersioningApi) : AppVersioningRepository {
    override fun getVersionInfos(version: String): Single<AppVersionInfos> {
        return appVersioningApi.getInfos(version)
                .map { response ->
                    when {
                        response.isSuccessful -> response.body()!!.application.toVersionInfos()
                        response.code() == HTTP_NOT_FOUND -> throw NotFoundException()
                        else -> throw Exception(response.errorBody()?.string())
                    }
                }
    }
}
