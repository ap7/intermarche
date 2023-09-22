package com.intermarche.moninter.domain.remoteParams

import io.reactivex.Single
import org.json.JSONObject

@Suppress("TooManyFunctions")
interface RemoteParamsRepository {
    fun getRemoteParams(): Single<JSONObject>
    fun getRemoteHomeOrderDisplayDaysNumber(): Int

    suspend fun getCartFreeDeliveryThresholdDiff(): Double?

    suspend fun getAddToCartCountToAlert(): Int

    suspend fun getBudgetAttachmentUrl(): String?

    suspend fun getFamilyAttachmentUrl(): String?

    suspend fun getWinningChallengesUrl(): String?
    suspend fun getInstantWinGameUrl(): String?

    suspend fun getEVouchersUrl(): String?

    suspend fun getInstantGameRulesUrl(): String?

    suspend fun getInstantGameHowToPlayUrl(): String?
}
