package com.intermarche.moninter.data.network

import androidx.annotation.Keep
import com.intermarche.moninter.data.network.utils.GlobalNetworkErrorMapper.handleError
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Maybe
import io.reactivex.Single
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import java.lang.reflect.Type

@Keep
class RxJava2ErrorHandlingCallAdapterFactory private constructor(
    private val original: RxJava2CallAdapterFactory,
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
        retrofit: Retrofit,
    ): CallAdapter<*, *>? {
        return (
            original.get(
                returnType,
                annotations,
                retrofit,
            ) as? CallAdapter<out Any, Any>
            )
            ?.let {
                RxCallAdapterWrapper(it)
            }
    }

    class RxCallAdapterWrapper<R>(private val wrapped: CallAdapter<R, Any>) : CallAdapter<R, Any?> {
        override fun adapt(call: Call<R>?): Any {
            val result = wrapped.adapt(call)
            return when (result) {
                is Flowable<*> -> result.onErrorResumeNext { t: Throwable ->
                    Flowable.error(
                        handleError(t),
                    )
                }

                is Single<*> -> result.onErrorResumeNext { t: Throwable ->
                    Single.error(
                        handleError(
                            t,
                        ),
                    )
                }

                is Maybe<*> -> result.onErrorResumeNext { t: Throwable -> Maybe.error(handleError(t)) }
                is Completable -> result.onErrorResumeNext { t: Throwable ->
                    Completable.error(
                        handleError(t),
                    )
                }

                else -> throw IllegalStateException("RxJavaCallAdapter should always return an RxJava2 type ")
            }
        }

        override fun responseType(): Type {
            return wrapped.responseType()
        }
    }
}
