package com.intermarche.moninter.data.network.remoteParams

import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.REMOTE_PARAMS
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Single
import kotlinx.coroutines.rx2.await
import org.json.JSONObject

@Suppress("TooManyFunctions")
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

    override fun getRemoteHomeOrderDisplayDaysNumber(): Int = runCatching {
        val jsonObject = getRemoteParams().blockingGet()
        jsonObject.getInt(HOME_PAGE_SHOW_ORDER_DELAY_KEY)
    }.getOrDefault(DEFAULT_HOME_ORDER_DELAY)

    override suspend fun getBudgetAttachmentUrl(): String? {
        return kotlin.runCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getString(COMMUNITIES_BUDGET_ATTACHMENT_URL)
        }.getOrDefault(null)
    }

    override suspend fun getFamilyAttachmentUrl(): String? {
        return kotlin.runCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getString(COMMUNITIES_FAMILY_ATTACHMENT_URL)
        }.getOrDefault(null)
    }

    override suspend fun getWinningChallengesUrl(): String? {
        return runSuspendCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getString(WINNING_CHALLENGES_URL)
        }.getOrDefault(null)
    }

    override suspend fun getInstantWinGameUrl(): String? {
        return runSuspendCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getString(INSTANT_WIN_URL)
        }.getOrDefault(null)
    }

    override suspend fun getEVouchersUrl(): String? {
        return runSuspendCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getString(E_VOUCHERS_URL)
        }.getOrDefault(null)
    }

    override suspend fun getInstantGameRulesUrl(): String? {
        return runSuspendCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getString(GAME_RULES_URL)
        }.getOrDefault(null)
    }

    override suspend fun getInstantGameHowToPlayUrl(): String? {
        return runSuspendCatching {
            val jsonObject = getRemoteParams().await()
            jsonObject.getString(GAME_HOW_TO_PLAY_URL)
        }.getOrDefault(null)
    }

    companion object {
        const val CART_FREE_DELIVERY_THRESHOLD_DIFF = "cartFreeDeliveryThresholdDiff"
        const val ADD_TO_CART_COUNT_KEY = "add_to_cart_count"
        const val COMMUNITIES_BUDGET_ATTACHMENT_URL = "communities_budget_attachment_url"
        const val COMMUNITIES_FAMILY_ATTACHMENT_URL = "communities_family_attachment_url"
        const val WINNING_CHALLENGES_URL = "winning_challenges_url"
        const val INSTANT_WIN_URL = "instant_win_url"
        const val E_VOUCHERS_URL = "e-coupons_url"
        const val GAME_RULES_URL = "game_of_the_moment_rules_url"
        const val GAME_HOW_TO_PLAY_URL = "game_of_the_moment_how_to_play_url"
        private const val DEFAULT_HOME_ORDER_DELAY = 1
        private const val HOME_PAGE_SHOW_ORDER_DELAY_KEY = "home_page_show_order_delay"
    }
}
