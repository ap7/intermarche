package com.intermarche.moninter.data.advertisement.luckycartshopperexperience

import retrofit2.http.GET
import retrofit2.http.Query

interface LuckyCartShopperExperienceApi {
    @GET("/v1/experiences?experienceType=lastCall")
    suspend fun getLastCallExperiences(
        @Query("siteKey") siteKey: String,
        @Query("shopperId") userId: String,
    ): List<LuckyCartExperiencesJson>
}
