package com.intermarche.moninter.data.network.store.prospectus

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface ProspectusApi {

    @GET("services/1ecfe476d4d17baf30175f1d0647b3e3ec824672/catalog_shop/{storeId}")
    fun getProspectuses(@Path("storeId") version: Int): Single<ProspectusResponseJson>
}
