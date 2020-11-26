package com.intermarche.moninter.data.network

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.DynamicPositionsRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class DynamicPositionsRepositoryImp(private val remoteConfigContract: RemoteConfigContract, private val gson: Gson) : DynamicPositionsRepository {
    companion object {
        const val INCENTIVE_SMART_CONSO_PRODUCT_DETAILS_ID = "incentive_smart_conso_product_details"
        const val INCETIVES_SMART_CONSO_PRODUCT_DETAILS_DEFAULT_POSITION = 1
        const val DYNAMIC_POSITIONS_KEY = "DynamicPositions"

    }

    var blockPositions: List<BlockPositionJson> = emptyList()

    override fun getSmartConsoIncentiveBlockPortion(): Single<Int> {
        return if (blockPositions.isEmpty()) {
            remoteConfigContract.getRemoteConfigString(DYNAMIC_POSITIONS_KEY)
                    .subscribeOn(Schedulers.io())
                    .map {
                        gson.fromJson(it, DynamicPositionJson::class.java)
                    }.firstOrError()
                    .map {
                        blockPositions = it.blocks ?: emptyList()
                        blockPositions
                    }
        } else {
            Single.just(blockPositions)
        }
                .map {
                    it.firstOrNull { it.id == INCENTIVE_SMART_CONSO_PRODUCT_DETAILS_ID }?.position
                            ?: INCETIVES_SMART_CONSO_PRODUCT_DETAILS_DEFAULT_POSITION
                }
                .onErrorReturn {
                    Timber.e("$it")
                    INCETIVES_SMART_CONSO_PRODUCT_DETAILS_DEFAULT_POSITION
                }
                .observeOn(AndroidSchedulers.mainThread())
    }
}


data class BlockPositionJson(@SerializedName("id") val id: String, @SerializedName("position") val position: Int)
data class DynamicPositionJson(@SerializedName("blocks") val blocks: List<BlockPositionJson>? = emptyList())
