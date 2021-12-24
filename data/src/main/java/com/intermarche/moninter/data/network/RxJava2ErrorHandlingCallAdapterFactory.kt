package com.intermarche.moninter.data.network

import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2
import com.intermarche.moninter.data.network.cart.newcart.toSynchronizedItems
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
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
import com.intermarche.moninter.domain.ValidationShoppingCartConflictFoundException
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Maybe
import io.reactivex.Single
import java.lang.reflect.Type
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory

class RxJava2ErrorHandlingCallAdapterFactory private constructor(
    private val original: RxJava2CallAdapterFactory
) :
    CallAdapter.Factory() {

    companion object {
        fun create(): CallAdapter.Factory {
            return RxJava2ErrorHandlingCallAdapterFactory(RxJava2CallAdapterFactory.create())
        }
    }

    override fun get(
        returnType: Type?,
        annotations: Array<out Annotation>?,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        val wrappedCallAdapter =
            original.get(returnType, annotations, retrofit) as CallAdapter<out Any, Any>?
        return wrappedCallAdapter?.let { RxCallAdapterWrapper(it) }
    }

    class RxCallAdapterWrapper<R>(private val wrapped: CallAdapter<R, Any>) : CallAdapter<R, Any?> {
        override fun adapt(call: Call<R>?): Any {
            val result = wrapped.adapt(call)
            return when (result) {
                is Flowable<*> -> result.onErrorResumeNext { t: Throwable ->
                    Flowable.error(
                        handleError(t)
                    )
                }
                is Single<*> -> result.onErrorResumeNext { t: Throwable ->
                    Single.error(
                        handleError(
                            t
                        )
                    )
                }
                is Maybe<*> -> result.onErrorResumeNext { t: Throwable -> Maybe.error(handleError(t)) }
                is Completable -> result.onErrorResumeNext { t: Throwable ->
                    Completable.error(
                        handleError(t)
                    )
                }
                else -> throw IllegalStateException("RxJavaCallAdapter should always return an RxJava2 type ")
            }
        }

        private fun handleError(t: Throwable): Throwable = when (t) {
            is SocketTimeoutException, is ConnectException -> NetworkUnavailableException(t)
            is HttpException -> {
                val traceId = t.response()?.headers()?.get(ItmInterceptor.TRACE_ID)
                val errorBody = t.response()?.errorBody()?.string()
                val errorCode = getErrorCode(errorBody)
                when (t.code()) {
                    500 -> BusinessException(
                        formatErrorCode(
                            t.code(),
                            getErrorCode(errorBody),
                            traceId
                        )
                    )
                    400 -> BadRequestException(
                        errorBody,
                        t,
                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId),
                        errorCode
                    )
                    401, 403 -> UnauthorizedException(
                        errorBody,
                        t,
                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId)
                    )
                    404 -> ServiceNotFoundException(
                        errorBody,
                        t,
                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId)
                    )
                    409 -> {
                        try {
                            val error =
                                buildGson().fromJson<ErrorJson>(errorBody, ErrorJson::class.java)
                            error?.errors?.firstOrNull { it.code == ConflictNameSoppingListException.CODE }
                                ?.let {

                                    ConflictNameSoppingListException(
                                        it.message?.getErrorTextValues()
                                            ?.get(ConflictNameSoppingListException.NAME_SHOPPING_LIST_KEY)
                                    )
                                }
                                ?: throw t
                        } catch (e: Exception) {
                            if (FeatureFlippingConfig.isMkpV2Enabled()) {
                                try {
                                    // New Cart 409 management
                                    val error = buildGson().fromJson(
                                        errorBody,
                                        ShoppingCartJsonV2::class.java
                                    )
                                    ShoppingCartConflictFoundException(
                                        error.toSynchronizedItems(),
                                        errorBody,
                                        t,
                                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId)
                                    )
                                } catch (e: Exception) {
                                    CommonConflictFoundException(
                                        errorBody,
                                        t,
                                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId)
                                    )
                                }
                            } else {
                                try {
                                    val error = buildGson().fromJson(
                                        errorBody,
                                        ShoppingCartJson::class.java
                                    )
                                    ShoppingCartConflictFoundException(
                                        error.toSynchronizedItems(),
                                        errorBody,
                                        t,
                                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId)
                                    )
                                } catch (e: Exception) {
                                    try {
                                        val error = buildGson().fromJson(
                                            errorBody,
                                            StoreDeliveryJson::class.java
                                        )
                                        ValidationShoppingCartConflictFoundException(
                                            error.toCheckoutMethods(),
                                            errorBody,
                                            t,
                                            formatErrorCode(
                                                t.code(),
                                                getErrorCode(errorBody),
                                                traceId
                                            )
                                        )
                                    } catch (e: Exception) {
                                        CommonConflictFoundException(
                                            errorBody,
                                            t,
                                            formatErrorCode(
                                                t.code(),
                                                getErrorCode(errorBody),
                                                traceId
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    503, 504 -> UnavailableServiceException(
                        errorBody,
                        t,
                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId)
                    )
                    else -> UnexpectedHttpException(
                        errorBody,
                        t,
                        formatErrorCode(t.code(), getErrorCode(errorBody), traceId)
                    )
                }
            }
            is UnknownHostException -> ServiceUnavailableException(t)
            else -> UnexpectedException(t)
        }

        private fun getErrorCode(errorBody: String?): String? {
            return errorBody?.let {
                var mainObj: JSONObject? = null
                try {
                    mainObj = JSONObject(it)
                    // Try with old json format
                    mainObj.getString("code")
                } catch (e: JSONException) {
                    // Try with new Json format
                    try {
                        mainObj?.let {
                            val errorList = mainObj.getJSONArray("errors")
                            (errorList.get(0) as JSONObject).getString("code")
                        }
                    } catch (e2: Exception) {
                        null
                    }
                }
            }
        }

        private fun formatErrorCode(code: Int, message: String?, traceId: String?): String =
            "(code $code" +
                ":${message ?: "Unknown Error"}" +
                "${traceId?.let { ":$it" } ?: ""})"

        override fun responseType(): Type {
            return wrapped.responseType()
        }
    }
}
