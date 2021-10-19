package com.intermarche.moninter.domain.remoteParams

import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single

class RemoteParamsUseCase(private val remoteParamsRepository: RemoteParamsRepository) {
    companion object {
        const val REDO_ORDER_DAYS_NUMBER = "redo_order_days_number"
        const val ADD_TO_CART_COUNT_KEY = "add_to_cart_count"
        const val VISIT_COUNT_BEFORE_BONUS_KEY = "loyalty_visits_needed_for_bonus"
        const val CART_SUBSTITUTION_COUNT_KEY = "cart_substitution_count"
    }


    fun getRemoteAddToCartCountToAlert(): Single<Int> {
        return remoteParamsRepository.getRemoteParams()
                .map {
                    it.getInt(ADD_TO_CART_COUNT_KEY)
                }
    }

    fun getRemoteRedoOrderDaysNumber(): Single<Long> {
        return remoteParamsRepository.getRemoteParams()
                .map {
                    it.getLong(REDO_ORDER_DAYS_NUMBER)
                }
    }

    fun getRemoteNumberVisitToBonus(): Single<Int> {
        return if (FeatureFlippingConfig.isOptimFidEnabled()) remoteParamsRepository.getRemoteParams()
                .map {
                    it.getInt(VISIT_COUNT_BEFORE_BONUS_KEY)
                }.onErrorReturn {
                    3
                } else Single.just(3)
    }

    fun getRemoteCartSubstitutionCount(): Single<Int> {
        return remoteParamsRepository.getRemoteParams()
                .map {
                    it.getInt(CART_SUBSTITUTION_COUNT_KEY)
                }.onErrorReturn {
                    3
                }
    }
}
