package com.intermarche.moninter.data.network

import com.intermarche.moninter.data.network.utils.GlobalNetworkErrorMapper
import com.intermarche.moninter.data.util.recoverSuspendCatching
import com.intermarche.moninter.data.util.runSuspendCatching
import kotlin.contracts.ExperimentalContracts
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalContracts::class)
suspend inline fun <T> executeSafeApiResponse(crossinline apiResponse: suspend () -> Response<T>):
    Result<T> = runSuspendCatching {
    val response = apiResponse()
    if (response.isSuccessful) {
        response.body()!!
    } else {
        throw HttpException(response)
    }
}.recoverSuspendCatching {
    throw GlobalNetworkErrorMapper.handleError(it)
}

@OptIn(ExperimentalContracts::class)
suspend inline fun <T> executeSafeApiCall(crossinline apiCall: suspend () -> T): Result<T> =
    runSuspendCatching {
        apiCall()
    }.recoverSuspendCatching {
        throw GlobalNetworkErrorMapper.handleError(it)
    }

@OptIn(ExperimentalContracts::class)
suspend inline fun executeNoBodyApiResponse(crossinline apiResponse: suspend () -> Response<Unit>):
    Result<Unit> = runSuspendCatching {
    val response = apiResponse()
    if (!response.isSuccessful) {
        throw HttpException(response)
    }
}.recoverSuspendCatching {
    throw GlobalNetworkErrorMapper.handleError(it)
}
