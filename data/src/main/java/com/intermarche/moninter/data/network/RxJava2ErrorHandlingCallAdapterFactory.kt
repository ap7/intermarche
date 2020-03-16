package com.intermarche.moninter.data.network

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.data.util.buildGson
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Maybe
import io.reactivex.Single
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import java.lang.reflect.Type
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class RxJava2ErrorHandlingCallAdapterFactory private constructor(private val original: RxJava2CallAdapterFactory) : CallAdapter.Factory() {


    companion object {
        fun create(): CallAdapter.Factory {
            return RxJava2ErrorHandlingCallAdapterFactory(RxJava2CallAdapterFactory.create())
        }

    }

    override fun get(returnType: Type?, annotations: Array<out Annotation>?, retrofit: Retrofit): CallAdapter<*, *>? {
        val wrappedCallAdapter = original.get(returnType, annotations, retrofit) as CallAdapter<out Any, Any>?
        return wrappedCallAdapter?.let { RxCallAdapterWrapper(it) }
    }

    class RxCallAdapterWrapper<R>(private val wrapped: CallAdapter<R, Any>) : CallAdapter<R, Any?> {
        override fun adapt(call: Call<R>?): Any {
            val result = wrapped.adapt(call)
            return when (result) {
                is Flowable<*> -> result.onErrorResumeNext { t: Throwable -> Flowable.error(handleError(t)) }
                is Single<*> -> result.onErrorResumeNext { t: Throwable -> Single.error(handleError(t)) }
                is Maybe<*> -> result.onErrorResumeNext { t: Throwable -> Maybe.error(handleError(t)) }
                is Completable -> result.onErrorResumeNext { t: Throwable -> Completable.error(handleError(t)) }
                else -> throw IllegalStateException("RxJavaCallAdapter should always return an RxJava2 type ")
            }
        }

        private fun handleError(t: Throwable): Throwable = when (t) {
            is SocketTimeoutException, is ConnectException -> NetworkUnavailableException(t)
            is HttpException -> when (t.code()) {
                500 -> {
                    try {
                        val error = Gson().fromJson(t.response().errorBody()!!.charStream(), HttpErrorJson::class.java)
                        BusinessException(error.response.errorMessage)
                    } catch (e: Exception) {
                        UnexpectedHttpException(t.response().errorBody()?.string(), t, "Unknown error code ${t.code()}")
                    }
                }
                400 -> BadRequestException(t.response().errorBody()?.string(), t, "Bad Request")
                401, 403 -> UnauthorizedException(t.response().errorBody()?.string(), t, "Unauthorized")
                404 -> ServiceNotFoundException(t.response().errorBody()?.string(), t, "Not Found")
                409 -> {
                    val errorBody = t.response().errorBody()?.string()
                    try {
                        val error = buildGson().fromJson(errorBody, ShoppingCartJson::class.java)
                        ShoppingCartConflictFoundException(error.toSynchronizedItems(), errorBody, t, "Conflict")
                    } catch (e: Exception) {
                        try {
                            val error = buildGson().fromJson(errorBody, StoreDeliveryJson::class.java)
                            ValidationShoppingCartConflictFoundException(error.toCheckoutMethods(), errorBody, t, "Conflict")
                        } catch (e: Exception) {
                            CommonConflictFoundException(errorBody, t, t.message())

                        }
                    }
                }
                else -> UnexpectedHttpException(t.response().errorBody()?.string(), t, "Unknown error code ${t.code()}")
            }
            is UnknownHostException -> ServiceUnavailableException(t)
            else -> UnexpectedException(t)
        }

        override fun responseType(): Type {
            return wrapped.responseType()
        }

    }
}

