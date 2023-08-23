package com.intermarche.moninter.data.retailmedia

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface XanderApi {
    @POST("/ut/v3")
    fun fetchAdds(
        @Body request: XanderAdsRequestJson,
        @Header("User-Agent") userAgents: String = "",
    ): Single<XanderAdsResponse>
}
