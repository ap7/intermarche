package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface LuckyCartApi {

    @GET("banners/mobile/list?device=mobile")
    fun getEmplacements(@Query("store") pdvId: String, @Query("optin") optIn: Boolean): Single<AdsEmplacements>

    @GET("banner/mobile/{page_type}/{banner_id}")
    fun getAd(@Path("page_type") pageType: String, @Path("banner_id") bannerId: String): Single<LuckyCartAd>

    @GET("click/{campaign}/{space}/{store}/?device=mobile")
    fun trackClick(@Path("campaign") compain: String, @Path("space") space: String, @Path("store") pdvId: String): Single<List<String>>
}