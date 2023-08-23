package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface LuckyCartApi {

    @GET("{account_id}/banners/mobile/list?device=mobile")
    fun getEmplacements(
        @Path("account_id") accountId: String,
        @Query("store") pdvId: String,
        @Query("optin") optIn: Boolean,
    ): Single<AdsEmplacements>

    @GET("{account_id}/banner/mobile/{page_type}/{banner_id}")
    fun getAd(
        @Path("account_id") accountId: String,
        @Path("page_type") pageType: String,
        @Path("banner_id") bannerId: String,
    ): Single<LuckyCartAd>

    @GET("{account_id}/click/{campaign}/{space}/{store}/?device=mobile")
    fun trackClick(
        @Path("account_id") accountId: String,
        @Path("campaign") compain: String,
        @Path("space") space: String,
        @Path("store") pdvId: String,
    ): Single<List<String>>
}
