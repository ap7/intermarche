package com.intermarche.moninter.network.account

import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.http.Body

interface AccountApi {

    fun validateFields(@Body fields: Map<String, Any?>): Single<ResponseBody>
}