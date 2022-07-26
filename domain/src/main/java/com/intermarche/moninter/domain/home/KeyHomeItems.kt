package com.intermarche.moninter.domain.home

import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.GAS_PRICES
import com.intermarche.moninter.domain.home.KeyHomeItems.LOYALTY
import com.intermarche.moninter.domain.home.KeyHomeItems.PROMO_SHOPS
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.subjects.BehaviorSubject

object HomeCustomisation {
    val items: MutableList<KeyHomeItems> = firstState()

    fun firstState(): MutableList<KeyHomeItems> {
        val mutableList = mutableListOf<KeyHomeItems>()
        if (FeatureFlippingConfig.isOptimFidEnabled() && !FeatureFlippingConfig.isFidHomeVisitComposeEnabled()) {
            mutableList.add(LOYALTY)
        }
        mutableList.add(PROMO_SHOPS)
        mutableList.add(GALLERIES)
        if (FeatureFlippingConfig.isFicheCarburantEnabled()) {
            mutableList.add(GAS_PRICES)
        }
        mutableList.add(SHOPANIMATION)
        return mutableList
    }

    val onChange: BehaviorSubject<Boolean> = BehaviorSubject.createDefault(true)
}

enum class KeyHomeItems {
    PROMO_SHOPS, GALLERIES, SHOPANIMATION, LOYALTY, GAS_PRICES
}
