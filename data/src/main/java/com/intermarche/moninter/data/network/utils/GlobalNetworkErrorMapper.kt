package com.intermarche.moninter.data.network.utils

import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.getErrorTextValues
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.ConflictNameSoppingListException
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.UnexpectedHttpException
import com.intermarche.moninter.domain.utils.buildGson
import java.net.ConnectException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_FORBIDDEN
import java.net.HttpURLConnection.HTTP_GATEWAY_TIMEOUT
import java.net.HttpURLConnection.HTTP_INTERNAL_ERROR
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED
import java.net.HttpURLConnection.HTTP_UNAVAILABLE
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.json.JSONException
import org.json.JSONObject
import retrofit2.HttpException

object GlobalNetworkErrorMapper {

    fun handleError(t: Throwable): Throwable = when (t) {
        is SocketTimeoutException, is ConnectException -> NetworkUnavailableException(t)
        is HttpException -> handleApiResponseError(t)
        is UnknownHostException -> ServiceUnavailableException(t)
        else -> UnexpectedException(t)
    }

    private fun handleApiResponseError(t: HttpException): Throwable {
        val traceId = t.response()?.headers()?.get(ItmInterceptor.TRACE_ID)
        val errorBody = t.response()?.errorBody()?.string()
        val errorCode = getErrorCode(errorBody)
        return when (t.code()) {
            HTTP_INTERNAL_ERROR -> BusinessException(
                formatErrorCode(t.code(), errorCode, traceId)
            )
            HTTP_BAD_REQUEST -> BadRequestException(
                errorBody,
                t,
                formatErrorCode(t.code(), errorCode, traceId),
                errorCode,
                traceId
            )
            HTTP_UNAUTHORIZED, HTTP_FORBIDDEN -> UnauthorizedException(
                errorBody,
                t,
                formatErrorCode(t.code(), errorCode, traceId)
            )
            HTTP_NOT_FOUND -> ServiceNotFoundException(
                errorBody,
                t,
                formatErrorCode(t.code(), errorCode, traceId)
            )
            HTTP_CONFLICT -> handleConflictError(errorBody, t, errorCode, traceId)
            HTTP_UNAVAILABLE, HTTP_GATEWAY_TIMEOUT -> UnavailableServiceException(
                errorBody,
                t,
                formatErrorCode(t.code(), errorCode, traceId)
            )
            else -> UnexpectedHttpException(
                errorBody,
                t,
                formatErrorCode(t.code(), errorCode, traceId)
            )
        }
    }

    private fun handleConflictError(
        errorBody: String?,
        t: HttpException,
        errorCode: String?,
        traceId: String?
    ): Throwable = runCatching {
        val error = buildGson().fromJson(errorBody, ErrorJson::class.java)
        error?.errors?.firstOrNull { it.code == ConflictNameSoppingListException.CODE }
            ?.let {
                ConflictNameSoppingListException(
                    it.message?.getErrorTextValues()
                        ?.get(ConflictNameSoppingListException.NAME_SHOPPING_LIST_KEY)
                )
            } ?: throw t
    }.recoverCatching {
        // New Cart 409 management
        val error =
            buildGson().fromJson(
                errorBody,
                SynchronizeCartResponseJson.ShoppingCartJson::class.java
            )
        ShoppingCartConflictFoundException(
            error.toSynchronizedItems(),
            errorBody,
            t,
            formatErrorCode(t.code(), errorCode, traceId)
        )
    }.getOrElse {
        CommonConflictFoundException(
            errorBody,
            t,
            formatErrorCode(t.code(), errorCode, traceId)
        )
    }

    private fun formatErrorCode(code: Int, message: String?, traceId: String?): String =
        "(code $code" +
            ":${message ?: "Unknown Error"}" +
            "${traceId?.let { ":$it" } ?: ""})"
}

private fun getErrorCode(errorBody: String?): String? = runCatching {
    errorBody?.let { errorRawBody ->
        val mainObj = JSONObject(errorRawBody)
        // Try with old json format
        mainObj.getString("code")
    }
}.recoverCatching {
    if (it is JSONException) {
        val mainObj = JSONObject(errorBody!!)
        val errorList = mainObj.getJSONArray("errors")
        (errorList.get(0) as JSONObject).getString("code")
    } else {
        throw it
    }
}.getOrNull()
