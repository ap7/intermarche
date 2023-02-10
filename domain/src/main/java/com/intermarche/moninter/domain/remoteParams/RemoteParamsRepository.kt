package com.intermarche.moninter.domain.remoteParams

import io.reactivex.Single
import org.json.JSONObject

interface RemoteParamsRepository {
    fun getRemoteParams(): Single<JSONObject>

    suspend fun getCartFreeDeliveryThresholdDiff(): Double?

    suspend fun getAddToCartCountToAlert(): Int

    suspend fun getBudgetAttachmentUrl(): String?

    suspend fun getFamilyAttachmentUrl(): String?

    suspend fun getWinningChallengesUrl(): String?
}
