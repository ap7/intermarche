package com.intermarche.moninter.tools.network

import com.intermarche.moninter.utils.runSuspendCatching
import retrofit2.HttpException
import retrofit2.Response

suspend inline fun <T> executeSafeRetrofitApiResponse(
    crossinline apiResponse: suspend () -> Response<T>,
): Result<T> = runSuspendCatching {
    val response = apiResponse()
    if (response.isSuccessful) {
        response.body()!!
    } else {
        throw HttpException(response)
    }
}

suspend inline fun <T> executeSafeRetrofitApiCall(crossinline apiCall: suspend () -> T): Result<T> =
    runSuspendCatching {
        apiCall()
    }

suspend inline fun executeRetrofitNoBodyApiResponse(
    crossinline apiResponse: suspend () -> Response<Unit>,
): Result<Unit> = runSuspendCatching {
    val response = apiResponse()
    if (!response.isSuccessful) {
        throw HttpException(response)
    }
}
