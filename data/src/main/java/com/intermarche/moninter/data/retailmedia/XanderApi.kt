package com.intermarche.moninter.data.retailmedia

import com.google.gson.annotations.SerializedName
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST

interface XanderApi {
    @POST("/ut/v3")
    fun fetchAdds(@Body request: XanderAdsRequestJson): Single<XanderAdsResponse>
}

