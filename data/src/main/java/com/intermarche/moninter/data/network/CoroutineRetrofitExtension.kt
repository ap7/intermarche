package com.intermarche.moninter.data.network

import com.intermarche.moninter.data.network.utils.GlobalNetworkErrorMapper
import com.intermarche.moninter.tools.network.executeRetrofitNoBodyApiResponse
import com.intermarche.moninter.tools.network.executeSafeRetrofitApiCall
import com.intermarche.moninter.tools.network.executeSafeRetrofitApiResponse
import com.intermarche.moninter.utils.recoverSuspendCatching
import retrofit2.Response
import kotlin.contracts.ExperimentalContracts

@OptIn(ExperimentalContracts::class)
suspend inline fun <T> executeSafeApiResponse(
    crossinline apiResponse: suspend () -> Response<T>,
): Result<T> =
    executeSafeRetrofitApiResponse(apiResponse).recoverSuspendCatching {
        throw GlobalNetworkErrorMapper.handleError(it)
    }

@OptIn(ExperimentalContracts::class)
suspend inline fun <T> executeSafeApiCall(crossinline apiCall: suspend () -> T): Result<T> =
    executeSafeRetrofitApiCall(apiCall).recoverSuspendCatching {
        throw GlobalNetworkErrorMapper.handleError(it)
    }

@OptIn(ExperimentalContracts::class)
suspend inline fun executeNoBodyApiResponse(
    crossinline apiResponse: suspend () -> Response<Unit>,
): Result<Unit> = executeRetrofitNoBodyApiResponse(apiResponse).recoverSuspendCatching {
    throw GlobalNetworkErrorMapper.handleError(it)
}
