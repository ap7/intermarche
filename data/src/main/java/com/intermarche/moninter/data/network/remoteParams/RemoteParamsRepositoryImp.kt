package com.intermarche.moninter.data.network.remoteParams

import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.REMOTE_PARAMS
import io.reactivex.Single
import java.lang.Exception
import kotlinx.coroutines.rx2.await
import org.json.JSONObject

class RemoteParamsRepositoryImp(val remoteConfigContract: RemoteConfigContract) :
    RemoteParamsRepository {
    override fun getRemoteParams(): Single<JSONObject> {
        return remoteConfigContract.getRemoteConfigString(REMOTE_PARAMS)
            .firstOrError()
            .map {
                JSONObject(it)
            }
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    override suspend fun getCartFreeDeliveryThresholdDiff(): Double? {
        return try {
            val jsonObject = getRemoteParams().await()
            jsonObject.getDouble(CART_FREE_DELIVERY_THRESHOLD_DIFF)
        } catch (e: Exception) {
            null
        }
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    override suspend fun getAddToCartCountToAlert(): Int {
        return kotlin.runCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getInt(RemoteParamsUseCase.ADD_TO_CART_COUNT_KEY)
        }.getOrDefault(Int.MAX_VALUE)
    }

    companion object {
        const val CART_FREE_DELIVERY_THRESHOLD_DIFF = "cartFreeDeliveryThresholdDiff"
        const val ADD_TO_CART_COUNT_KEY = "add_to_cart_count"
    }
}
